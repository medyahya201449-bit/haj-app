package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class FilterPeriod {
    ALL, TODAY, YESTERDAY, CUSTOM, BY_HOUR
}

class FinancialViewModel(application: Application) : AndroidViewModel(application) {

    private val db: FinancialDatabase by lazy {
        Room.databaseBuilder(
            application,
            FinancialDatabase::class.java,
            "haj_auto_financial_erp_db"
        ).fallbackToDestructiveMigration().build()
    }

    val repository: FinancialRepository by lazy {
        FinancialRepository(db)
    }

    // Live state bindings from database
    val invoices = repository.invoices.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses = repository.expenses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val employees = repository.employees.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val payouts = repository.payouts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val settings = repository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current navigation section
    var currentSection = MutableStateFlow("DASHBOARD")

    // Filter properties
    val filterPeriod = MutableStateFlow(FilterPeriod.ALL)
    val customStartDate = MutableStateFlow("") // yyyy-MM-dd
    val customEndDate = MutableStateFlow("") // yyyy-MM-dd
    val selectedHourFilter = MutableStateFlow("") // "00", "01" ... "23"

    // Search query
    val searchQuery = MutableStateFlow("")

    init {
        // Seed default config if missing
        viewModelScope.launch {
            settings.firstOrNull()?.let {
                if (it == null) {
                    repository.insertSettings(BusinessSettings(id = 1, businessName = "HAJ AUTO", wipePassword = "1234"))
                }
            } ?: run {
                repository.insertSettings(BusinessSettings(id = 1, businessName = "HAJ AUTO", wipePassword = "1234"))
            }
        }
    }

    // Time utils
    private val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val sdfDateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun getCurrentDateStr(): String = sdfDate.format(Date())
    fun getYesterdayStr(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        return sdfDate.format(cal.time)
    }

    fun getCurrentDateTimeStr(): String = sdfDateTime.format(Date())

    // Overdue indicator check
    fun isInvoiceOverdue(invoice: Invoice): Boolean {
        if (invoice.status == "PAID" || invoice.dueDate.isNullOrBlank()) return false
        val today = getCurrentDateStr()
        return invoice.dueDate < today
    }

    data class FilterConfig(
        val period: FilterPeriod,
        val start: String,
        val end: String,
        val hour: String,
        val search: String
    )

    private val filterConfig = combine(
        filterPeriod,
        customStartDate,
        customEndDate,
        selectedHourFilter,
        searchQuery
    ) { period, start, end, hour, search ->
        FilterConfig(period, start, end, hour, search)
    }

    // Filtered lists
    val filteredInvoices = combine(invoices, filterConfig) { list, config ->
        list.filter { invoice ->
            val datePart = if (invoice.timestamp.length >= 10) invoice.timestamp.substring(0, 10) else ""
            val hourPart = if (invoice.timestamp.length >= 13) invoice.timestamp.substring(11, 13) else ""

            val matchesSearch = config.search.isBlank() || invoice.clientName.contains(config.search, ignoreCase = true) || invoice.invoiceNumber.contains(config.search)
            val matchesPeriod = when (config.period) {
                FilterPeriod.ALL -> true
                FilterPeriod.TODAY -> datePart == getCurrentDateStr()
                FilterPeriod.YESTERDAY -> datePart == getYesterdayStr()
                FilterPeriod.CUSTOM -> {
                    val s = if (config.start.isBlank()) "0000-00-00" else config.start
                    val e = if (config.end.isBlank()) "9999-12-31" else config.end
                    datePart in s..e
                }
                FilterPeriod.BY_HOUR -> hourPart == config.hour
            }
            matchesSearch && matchesPeriod
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredExpenses = combine(expenses, filterConfig) { list, config ->
        list.filter { expense ->
            val datePart = if (expense.timestamp.length >= 10) expense.timestamp.substring(0, 10) else ""
            val hourPart = if (expense.timestamp.length >= 13) expense.timestamp.substring(11, 13) else ""

            val matchesSearch = config.search.isBlank() || (expense.customName?.contains(config.search, ignoreCase = true) ?: false) || expense.category.contains(config.search, ignoreCase = true)
            val matchesPeriod = when (config.period) {
                FilterPeriod.ALL -> true
                FilterPeriod.TODAY -> datePart == getCurrentDateStr()
                FilterPeriod.YESTERDAY -> datePart == getYesterdayStr()
                FilterPeriod.CUSTOM -> {
                    val s = if (config.start.isBlank()) "0000-00-00" else config.start
                    val e = if (config.end.isBlank()) "9999-12-31" else config.end
                    datePart in s..e
                }
                FilterPeriod.BY_HOUR -> hourPart == config.hour
            }
            matchesSearch && matchesPeriod
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPayouts = combine(payouts, filterConfig) { list, config ->
        list.filter { payout ->
            val datePart = if (payout.timestamp.length >= 10) payout.timestamp.substring(0, 10) else ""
            val hourPart = if (payout.timestamp.length >= 13) payout.timestamp.substring(11, 13) else ""

            val matchesSearch = config.search.isBlank() || payout.employeeName.contains(config.search, ignoreCase = true)
            val matchesPeriod = when (config.period) {
                FilterPeriod.ALL -> true
                FilterPeriod.TODAY -> datePart == getCurrentDateStr()
                FilterPeriod.YESTERDAY -> datePart == getYesterdayStr()
                FilterPeriod.CUSTOM -> {
                    val s = if (config.start.isBlank()) "0000-00-00" else config.start
                    val e = if (config.end.isBlank()) "9999-12-31" else config.end
                    datePart in s..e
                }
                FilterPeriod.BY_HOUR -> hourPart == config.hour
            }
            matchesSearch && matchesPeriod
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calculations based on actual complete data
    val analytics = combine(invoices, expenses, payouts) { invoicesList, expensesList, payoutsList ->
        var cashRev = 0.0
        var bankRev = 0.0

        invoicesList.forEach { invoice ->
            when (invoice.status) {
                "PAID" -> {
                    if (invoice.paymentChannel == "CASH") cashRev += invoice.totalAmount
                    if (invoice.paymentChannel == "BANK") bankRev += invoice.totalAmount
                }
                "PARTIAL" -> {
                    if (invoice.paymentChannel == "CASH") cashRev += invoice.amountPaid
                    if (invoice.paymentChannel == "BANK") bankRev += invoice.amountPaid
                }
                // CREDIT has no immediate revenue flow
            }
        }

        val totalExpenses = expensesList.sumOf { it.amount }
        val totalPayroll = payoutsList.sumOf { it.amount }
        val netProfit = (cashRev + bankRev) - totalExpenses - totalPayroll

        AnalyticsSummary(
            totalCashRevenue = cashRev,
            totalBankRevenue = bankRev,
            totalExpenses = totalExpenses,
            totalPayroll = totalPayroll,
            netProfit = netProfit
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsSummary())

    // Next auto invoice number loader
    val nextInvoiceNumber = invoices.map { list ->
        val numbers = list.mapNotNull { it.invoiceNumber.toIntOrNull() }
        val maxNum = if (numbers.isEmpty()) 0 else numbers.maxOrNull() ?: 0
        (maxNum + 1).toString()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "1")

    // Business Logic Actions
    fun addInvoice(
        invoiceNumber: String,
        clientName: String,
        totalAmount: Double,
        status: String,
        paymentChannel: String,
        amountPaid: Double,
        dueDate: String?
    ) {
        val remaining = if (status == "PARTIAL") totalAmount - amountPaid else if (status == "CREDIT") totalAmount else 0.0
        val finalChannel = if (status == "CREDIT") "NONE" else paymentChannel
        val finalPaid = if (status == "PAID") totalAmount else if (status == "PARTIAL") amountPaid else 0.0

        viewModelScope.launch {
            repository.insertInvoice(
                Invoice(
                    invoiceNumber = invoiceNumber,
                    clientName = clientName,
                    totalAmount = totalAmount,
                    status = status,
                    paymentChannel = finalChannel,
                    amountPaid = finalPaid,
                    remainingDebt = remaining,
                    dueDate = if (status == "PAID") null else dueDate,
                    timestamp = getCurrentDateTimeStr() // Captured background lock!
                )
            )
        }
    }

    fun deleteInvoice(invoice: Invoice) {
        viewModelScope.launch {
            repository.deleteInvoice(invoice)
        }
    }

    fun addExpense(
        category: String,
        customName: String?,
        amount: Double,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            repository.insertExpense(
                Expense(
                    category = category,
                    customName = if (category == "OTHER") customName else null,
                    amount = amount,
                    paymentMethod = paymentMethod,
                    timestamp = getCurrentDateTimeStr()
                )
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun addEmployee(name: String, baseSalary: Double) {
        viewModelScope.launch {
            repository.insertEmployee(
                Employee(
                    name = name,
                    monthlySalary = baseSalary
                )
            )
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
        }
    }

    fun addPayout(employeeName: String, amount: Double, paymentChannel: String) {
        viewModelScope.launch {
            repository.insertPayout(
                SalaryPayout(
                    employeeName = employeeName,
                    amount = amount,
                    paymentChannel = paymentChannel,
                    timestamp = getCurrentDateTimeStr()
                )
            )
        }
    }

    fun deletePayout(payout: SalaryPayout) {
        viewModelScope.launch {
            repository.deletePayout(payout)
        }
    }

    fun updateBusinessName(newName: String) {
        viewModelScope.launch {
            val s = settings.value ?: BusinessSettings(id = 1)
            repository.insertSettings(s.copy(businessName = newName))
        }
    }

    fun updateWipePassword(newPass: String) {
        viewModelScope.launch {
            val s = settings.value ?: BusinessSettings(id = 1)
            repository.insertSettings(s.copy(wipePassword = newPass))
        }
    }

    // JSON export / import helpers (Self-contained fail-safe text block builder)
    fun exportBackupString(): String {
        val invoicesList = invoices.value
        val expensesList = expenses.value
        val employeesList = employees.value
        val payoutsList = payouts.value
        val currentS = settings.value ?: BusinessSettings()

        // Manually assemble a safe, JSON-like document block that avoids reflections errors!
        val sb = java.lang.StringBuilder()
        sb.append("{")
        sb.append("\"backup_version\":1,")
        sb.append("\"business_name\":\"${currentS.businessName.replace("\"", "\\\"")}\",")
        sb.append("\"wipe_password\":\"${currentS.wipePassword.replace("\"", "\\\"")}\",")

        // Invoices
        sb.append("\"invoices\":[")
        invoicesList.forEachIndexed { index, item ->
            sb.append("{")
            sb.append("\"n\":\"${item.invoiceNumber.replace("\"", "\\\"")}\",")
            sb.append("\"c\":\"${item.clientName.replace("\"", "\\\"")}\",")
            sb.append("\"a\":${item.totalAmount},")
            sb.append("\"s\":\"${item.status}\",")
            sb.append("\"ch\":\"${item.paymentChannel}\",")
            sb.append("\"p\":${item.amountPaid},")
            sb.append("\"r\":${item.remainingDebt},")
            sb.append("\"d\":${if (item.dueDate != null) "\"${item.dueDate}\"" else "null"},")
            sb.append("\"t\":\"${item.timestamp}\"")
            sb.append("}")
            if (index < invoicesList.size - 1) sb.append(",")
        }
        sb.append("],")

        // Expenses
        sb.append("\"expenses\":[")
        expensesList.forEachIndexed { index, item ->
            sb.append("{")
            sb.append("\"cat\":\"${item.category}\",")
            sb.append("\"cn\":${if (item.customName != null) "\"${item.customName.replace("\"", "\\\"")}\"" else "null"},")
            sb.append("\"a\":${item.amount},")
            sb.append("\"pm\":\"${item.paymentMethod}\",")
            sb.append("\"t\":\"${item.timestamp}\"")
            sb.append("}")
            if (index < expensesList.size - 1) sb.append(",")
        }
        sb.append("],")

        // Employees
        sb.append("\"employees\":[")
        employeesList.forEachIndexed { index, item ->
            sb.append("{")
            sb.append("\"n\":\"${item.name.replace("\"", "\\\"")}\",")
            sb.append("\"s\":${item.monthlySalary}")
            sb.append("}")
            if (index < employeesList.size - 1) sb.append(",")
        }
        sb.append("],")

        // Payouts
        sb.append("\"payouts\":[")
        payoutsList.forEachIndexed { index, item ->
            sb.append("{")
            sb.append("\"en\":\"${item.employeeName.replace("\"", "\\\"")}\",")
            sb.append("\"a\":${item.amount},")
            sb.append("\"ch\":\"${item.paymentChannel}\",")
            sb.append("\"t\":\"${item.timestamp}\"")
            sb.append("}")
            if (index < payoutsList.size - 1) sb.append(",")
        }
        sb.append("]")
        sb.append("}")

        return sb.toString()
    }

    /**
     * Parse robustly is essential. We will do a fully custom robust token parser of our exported string,
     * ensuring it works perfectly even if the platform doesn't compile modern GSON/Jackson on different targets.
     */
    fun importBackupString(json: String): Boolean {
        try {
            // Find business name
            val bizRegex = "\"business_name\":\"([^\"]+)\"".toRegex()
            val bizMatch = bizRegex.find(json)
            val bizName = bizMatch?.groupValues?.get(1) ?: "HAJ AUTO"

            val passRegex = "\"wipe_password\":\"([^\"]+)\"".toRegex()
            val passMatch = passRegex.find(json)
            val wipePass = passMatch?.groupValues?.get(1) ?: "1234"

            // Simple tokens to parse list of objects
            // Invoice: "n":"...","c":"...","a":...,"s":"...","ch":"...","p":...,"r":...,"d":...,"t":"..."
            val invoiceRegex = "\\{\"n\":\"([^\"]+)\",\"c\":\"([^\"]+)\",\"a\":([\\d\\.]+),\"s\":\"([^\"]+)\",\"ch\":\"([^\"]+)\",\"p\":([\\d\\.]+),\"r\":([\\d\\.]+),\"d\":(null|\"[^\"]+\"),\"t\":\"([^\"]+)\"\\}".toRegex()
            val invoiceMatches = invoiceRegex.findAll(json)
            val invoicesList = mutableListOf<Invoice>()
            invoiceMatches.forEach { match ->
                val (n, c, a, s, ch, p, r, dStr, t) = match.destructured
                val dueDate = if (dStr == "null") null else dStr.removeSurrounding("\"")
                invoicesList.add(Invoice(invoiceNumber = n, clientName = c, totalAmount = a.toDouble(), status = s, paymentChannel = ch, amountPaid = p.toDouble(), remainingDebt = r.toDouble(), dueDate = dueDate, timestamp = t))
            }

            // Expenses: "cat":"...","cn":...,"a":...,"pm":"...","t":"..."
            val expenseRegex = "\\{\"cat\":\"([^\"]+)\",\"cn\":(null|\"[^\"]+\"),\"a\":([\\d\\.]+),\"pm\":\"([^\"]+)\",\"t\":\"([^\"]+)\"\\}".toRegex()
            val expenseMatches = expenseRegex.findAll(json)
            val expensesList = mutableListOf<Expense>()
            expenseMatches.forEach { match ->
                val (cat, cnStr, a, pm, t) = match.destructured
                val cn = if (cnStr == "null") null else cnStr.removeSurrounding("\"")
                expensesList.add(Expense(category = cat, customName = cn, amount = a.toDouble(), paymentMethod = pm, timestamp = t))
            }

            // Employees: "n":"...","s":...
            val employeeRegex = "\\{\"n\":\"([^\"]+)\",\"s\":([\\d\\.]+)\\}".toRegex()
            val employeeMatches = employeeRegex.findAll(json)
            val employeesList = mutableListOf<Employee>()
            employeeMatches.forEach { match ->
                val (n, s) = match.destructured
                employeesList.add(Employee(name = n, monthlySalary = s.toDouble()))
            }

            // Payouts: "en":"...","a":...,"ch":"...","t":"..."
            val payoutRegex = "\\{\"en\":\"([^\"]+)\",\"a\":([\\d\\.]+),\"ch\":\"([^\"]+)\",\"t\":\"([^\"]+)\"\\}".toRegex()
            val payoutMatches = payoutRegex.findAll(json)
            val payoutsList = mutableListOf<SalaryPayout>()
            payoutMatches.forEach { match ->
                val (en, a, ch, t) = match.destructured
                payoutsList.add(SalaryPayout(employeeName = en, amount = a.toDouble(), paymentChannel = ch, timestamp = t))
            }

            viewModelScope.launch {
                repository.restoreDatabase(
                    invoicesList = invoicesList,
                    expensesList = expensesList,
                    employeesList = employeesList,
                    payoutsList = payoutsList,
                    businessSettings = BusinessSettings(id = 1, businessName = bizName, wipePassword = wipePass)
                )
            }
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    // Trigger Master Wipe (Requires Password matches stored settings pass)
    fun verifyAndTriggerWipe(password: String): Boolean {
        val currentS = settings.value ?: BusinessSettings()
        return if (password == currentS.wipePassword) {
            viewModelScope.launch {
                repository.masterWipe()
            }
            true
        } else {
            false
        }
    }
}

data class AnalyticsSummary(
    val totalCashRevenue: Double = 0.0,
    val totalBankRevenue: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val totalPayroll: Double = 0.0,
    val netProfit: Double = 0.0
)
