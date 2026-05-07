package ru.kbk.autoservice.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val position: String,
    val workload: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val clientName: String,
    val carModel: String,
    val status: String,
    val priority: String,
    val employeeId: Int,
    val plannedDate: String
)

@Entity(tableName = "parts")
data class PartEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val quantity: Int,
    val minQuantity: Int
)
