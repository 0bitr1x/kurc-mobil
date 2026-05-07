package ru.kbk.autoservice.data.remote

data class EmployeeDto(
    val id: Int,
    val name: String,
    val position: String,
    val workload: Int
)

data class OrderDto(
    val id: Int,
    val title: String,
    val clientName: String,
    val carModel: String,
    val status: String,
    val priority: String,
    val employeeId: Int,
    val plannedDate: String
)

data class PartDto(
    val id: Int,
    val name: String,
    val quantity: Int,
    val minQuantity: Int
)

data class DashboardDto(
    val activeOrders: Int,
    val doneOrders: Int,
    val employees: Int
)

data class CreateOrderRequest(
    val title: String,
    val clientName: String,
    val carModel: String,
    val priority: String,
    val employeeId: Int,
    val plannedDate: String
)
