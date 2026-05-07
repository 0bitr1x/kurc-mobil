package ru.kbk.autoservice.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import ru.kbk.autoservice.data.local.EmployeeDao
import ru.kbk.autoservice.data.local.EmployeeEntity
import ru.kbk.autoservice.data.local.OrderDao
import ru.kbk.autoservice.data.local.OrderEntity
import ru.kbk.autoservice.data.local.PartDao
import ru.kbk.autoservice.data.local.PartEntity
import ru.kbk.autoservice.data.remote.AutoServiceApi
import ru.kbk.autoservice.data.remote.CreateOrderRequest

class AutoServiceRepository(
    private val orderDao: OrderDao,
    private val employeeDao: EmployeeDao,
    private val partDao: PartDao,
    private val api: AutoServiceApi
) {
    val orders: Flow<List<OrderEntity>> = orderDao.getAll()
    val employees: Flow<List<EmployeeEntity>> = employeeDao.getAll()
    val parts: Flow<List<PartEntity>> = partDao.getAll()

    suspend fun syncAll() {
        employeeDao.insertAll(api.getEmployees().map {
            EmployeeEntity(it.id, it.name, it.position, it.workload)
        })
        orderDao.insertAll(api.getOrders().map {
            OrderEntity(
                id = it.id,
                title = it.title,
                clientName = it.clientName,
                carModel = it.carModel,
                status = it.status,
                priority = it.priority,
                employeeId = it.employeeId,
                plannedDate = it.plannedDate
            )
        })
        partDao.insertAll(api.getParts().map {
            PartEntity(it.id, it.name, it.quantity, it.minQuantity)
        })
    }

    suspend fun addOrder(
        title: String,
        clientName: String,
        carModel: String,
        priority: String,
        employeeId: Int,
        plannedDate: String
    ) {
        val created = api.createOrder(
            CreateOrderRequest(
                title = title,
                clientName = clientName,
                carModel = carModel,
                priority = priority,
                employeeId = employeeId,
                plannedDate = plannedDate
            )
        )
        orderDao.insert(
            OrderEntity(
                id = created.id,
                title = created.title,
                clientName = created.clientName,
                carModel = created.carModel,
                status = created.status,
                priority = created.priority,
                employeeId = created.employeeId,
                plannedDate = created.plannedDate
            )
        )
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        val updated = api.updateOrderStatus(orderId, mapOf("status" to status))
        orderDao.insert(
            OrderEntity(
                id = updated.id,
                title = updated.title,
                clientName = updated.clientName,
                carModel = updated.carModel,
                status = updated.status,
                priority = updated.priority,
                employeeId = updated.employeeId,
                plannedDate = updated.plannedDate
            )
        )
    }

    suspend fun getEmployeeName(employeeId: Int): String {
        return employees.first().firstOrNull { it.id == employeeId }?.name ?: "Не назначен"
    }
}
