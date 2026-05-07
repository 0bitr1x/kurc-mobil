package ru.kbk.autoservice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.kbk.autoservice.data.local.EmployeeEntity
import ru.kbk.autoservice.data.local.OrderEntity
import ru.kbk.autoservice.data.local.PartEntity
import ru.kbk.autoservice.data.repository.AutoServiceRepository

class AppViewModel(
    private val repository: AutoServiceRepository
) : ViewModel() {

    val orders = repository.orders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val employees = repository.employees.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val parts = repository.parts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            runCatching { repository.syncAll() }
                .onFailure { _message.value = "Не удалось получить данные с сервера" }
        }
    }

    fun addOrder(
        title: String,
        clientName: String,
        carModel: String,
        priority: String,
        employeeId: Int,
        plannedDate: String
    ) {
        viewModelScope.launch {
            runCatching {
                repository.addOrder(title, clientName, carModel, priority, employeeId, plannedDate)
            }.onSuccess {
                _message.value = "Наряд добавлен"
            }.onFailure {
                _message.value = "Ошибка при добавлении наряда"
            }
        }
    }

    fun updateOrderStatus(order: OrderEntity, status: String) {
        viewModelScope.launch {
            runCatching { repository.updateOrderStatus(order.id, status) }
                .onFailure { _message.value = "Не удалось обновить статус" }
        }
    }
}

class AppViewModelFactory(
    private val repository: AutoServiceRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AppViewModel(repository) as T
    }
}
