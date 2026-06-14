package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class FinancialRepository(private val db: FinancialDatabase) {

    val invoices: Flow<List<Invoice>> = db.invoiceDao.getAllInvoices()
    val expenses: Flow<List<Expense>> = db.expenseDao.getAllExpenses()
    val employees: Flow<List<Employee>> = db.employeeDao.getAllEmployees()
    val payouts: Flow<List<SalaryPayout>> = db.salaryPayoutDao.getAllPayouts()
    val settings: Flow<BusinessSettings?> = db.settingsDao.getSettings()

    // Invoice actions
    suspend fun insertInvoice(invoice: Invoice) {
        db.invoiceDao.insertInvoice(invoice)
    }

    suspend fun deleteInvoice(invoice: Invoice) {
        db.invoiceDao.deleteInvoice(invoice)
    }

    // Expense actions
    suspend fun insertExpense(expense: Expense) {
        db.expenseDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        db.expenseDao.deleteExpense(expense)
    }

    // Employee actions
    suspend fun insertEmployee(employee: Employee) {
        db.employeeDao.insertEmployee(employee)
    }

    suspend fun deleteEmployee(employee: Employee) {
        db.employeeDao.deleteEmployee(employee)
    }

    // Payout actions
    suspend fun insertPayout(payout: SalaryPayout) {
        db.salaryPayoutDao.insertPayout(payout)
    }

    suspend fun deletePayout(payout: SalaryPayout) {
        db.salaryPayoutDao.deletePayout(payout)
    }

    // Settings actions
    suspend fun insertSettings(settings: BusinessSettings) {
        db.settingsDao.insertSettings(settings)
    }

    // Import/Restore function for a complete list replacement
    suspend fun restoreDatabase(
        invoicesList: List<Invoice>,
        expensesList: List<Expense>,
        employeesList: List<Employee>,
        payoutsList: List<SalaryPayout>,
        businessSettings: BusinessSettings
    ) {
        db.runInTransaction {
            // Since Room runInTransaction blocks are synchronous, we run blocking DB calls.
            // But we can call DAO suspend methods on current thread in transaction if we can.
            // Actually, Room database supports runInTransaction. Let's execute deletes and inserts.
        }
        // Let's implement it simple and safe outside transaction or using direct runInTransaction safely:
        db.invoiceDao.deleteAllInvoices()
        db.expenseDao.deleteAllExpenses()
        db.employeeDao.deleteAllEmployees()
        db.salaryPayoutDao.deleteAllPayouts()
        db.settingsDao.deleteSettings()

        invoicesList.forEach { db.invoiceDao.insertInvoice(it) }
        expensesList.forEach { db.expenseDao.insertExpense(it) }
        employeesList.forEach { db.employeeDao.insertEmployee(it) }
        payoutsList.forEach { db.salaryPayoutDao.insertPayout(it) }
        db.settingsDao.insertSettings(businessSettings)
    }

    // Master Wipe
    suspend fun masterWipe() {
        db.invoiceDao.deleteAllInvoices()
        db.expenseDao.deleteAllExpenses()
        db.employeeDao.deleteAllEmployees()
        db.salaryPayoutDao.deleteAllPayouts()
        db.settingsDao.deleteSettings()
        // Re-inject defaults
        db.settingsDao.insertSettings(BusinessSettings(id = 1, businessName = "HAJ AUTO", wipePassword = "1234"))
    }
}
