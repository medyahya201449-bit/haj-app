package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY timestamp DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice)

    @Delete
    suspend fun deleteInvoice(invoice: Invoice)

    @Query("DELETE FROM invoices")
    suspend fun deleteAllInvoices()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY name ASC")
    fun getAllEmployees(): Flow<List<Employee>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee)

    @Delete
    suspend fun deleteEmployee(employee: Employee)

    @Query("DELETE FROM employees")
    suspend fun deleteAllEmployees()
}

@Dao
interface SalaryPayoutDao {
    @Query("SELECT * FROM salary_payouts ORDER BY timestamp DESC")
    fun getAllPayouts(): Flow<List<SalaryPayout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayout(payout: SalaryPayout)

    @Delete
    suspend fun deletePayout(payout: SalaryPayout)

    @Query("DELETE FROM salary_payouts")
    suspend fun deleteAllPayouts()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<BusinessSettings?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: BusinessSettings)

    @Query("DELETE FROM settings")
    suspend fun deleteSettings()
}

@Database(
    entities = [Invoice::class, Expense::class, Employee::class, SalaryPayout::class, BusinessSettings::class],
    version = 1,
    exportSchema = false
)
abstract class FinancialDatabase : RoomDatabase() {
    abstract val invoiceDao: InvoiceDao
    abstract val expenseDao: ExpenseDao
    abstract val employeeDao: EmployeeDao
    abstract val salaryPayoutDao: SalaryPayoutDao
    abstract val settingsDao: SettingsDao
}
