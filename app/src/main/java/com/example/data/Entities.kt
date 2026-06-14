package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val clientName: String,
    val totalAmount: Double,
    val status: String, // PAID, CREDIT, PARTIAL
    val paymentChannel: String, // CASH, BANK, NONE (for pure credit)
    val amountPaid: Double = 0.0,
    val remainingDebt: Double = 0.0,
    val dueDate: String? = null, // Maturity date (e.g., YYYY-MM-DD)
    val timestamp: String // System date time: YYYY-MM-DD HH:MM:SS
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // RENT, ELECTRICITY, WATER, OTHER
    val customName: String? = null, // Custom name if category is OTHER
    val amount: Double,
    val paymentMethod: String, // CASH, BANK
    val timestamp: String // System date time: YYYY-MM-DD HH:MM:SS
)

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val monthlySalary: Double
)

@Entity(tableName = "salary_payouts")
data class SalaryPayout(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeName: String,
    val amount: Double,
    val paymentChannel: String, // CASH, BANK
    val timestamp: String // System date time: YYYY-MM-DD HH:MM:SS
)

@Entity(tableName = "settings")
data class BusinessSettings(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "HAJ AUTO",
    val wipePassword: String = "1234"
)
