package ru.kbk.autoservice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.kbk.autoservice.data.local.EmployeeEntity
import ru.kbk.autoservice.data.local.OrderEntity
import ru.kbk.autoservice.data.local.PartEntity

private enum class Tab(val title: String) {
    Orders("Наряды"),
    Employees("Сотрудники"),
    Parts("Склад")
}

@Composable
fun AutoServiceRoot(viewModel: AppViewModel) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val employees by viewModel.employees.collectAsStateWithLifecycle()
    val parts by viewModel.parts.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableStateOf(Tab.Orders) }

    LaunchedEffect(message) {
        if (message.isNotBlank()) {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (selectedTab == Tab.Orders) {
                AddOrderButton(employees = employees, onAdd = viewModel::addOrder)
            }
        },
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            when (tab) {
                                Tab.Orders -> Icon(Icons.Default.Build, contentDescription = null)
                                Tab.Employees -> Icon(Icons.Default.Engineering, contentDescription = null)
                                Tab.Parts -> Icon(Icons.Default.Inventory2, contentDescription = null)
                            }
                        },
                        label = { Text(tab.title) }
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            Tab.Orders -> OrdersScreen(
                padding = padding,
                orders = orders,
                employees = employees,
                onRefresh = viewModel::refresh,
                onUpdateStatus = viewModel::updateOrderStatus
            )
            Tab.Employees -> EmployeesScreen(padding = padding, employees = employees)
            Tab.Parts -> PartsScreen(padding = padding, parts = parts)
        }
    }
}

@Composable
private fun OrdersScreen(
    padding: PaddingValues,
    orders: List<OrderEntity>,
    employees: List<EmployeeEntity>,
    onRefresh: () -> Unit,
    onUpdateStatus: (OrderEntity, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf("Все") }
    val filtered = if (selectedStatus == "Все") {
        orders
    } else {
        orders.filter { it.status == selectedStatus }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Все", "Новый", "В работе", "Готово").forEach { status ->
                AssistChip(
                    onClick = { selectedStatus = status },
                    label = { Text(status) }
                )
            }
        }
        Button(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Text(" Обновить")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { order ->
                val employeeName = employees.firstOrNull { it.id == order.employeeId }?.name ?: "Не назначен"
                OrderCard(order = order, employeeName = employeeName, onUpdateStatus = onUpdateStatus)
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: OrderEntity,
    employeeName: String,
    onUpdateStatus: (OrderEntity, String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(order.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Клиент: ${order.clientName}")
            Text("Автомобиль: ${order.carModel}")
            Text("Исполнитель: $employeeName")
            Text("Статус: ${order.status}")
            Text("Приоритет: ${order.priority}")
            Text("Дата: ${order.plannedDate}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onUpdateStatus(order, "В работе") },
                    label = { Text("В работу") }
                )
                AssistChip(
                    onClick = { onUpdateStatus(order, "Готово") },
                    label = { Text("Завершить") }
                )
            }
        }
    }
}

@Composable
private fun EmployeesScreen(
    padding: PaddingValues,
    employees: List<EmployeeEntity>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(employees, key = { it.id }) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Должность: ${item.position}")
                    Text("Загрузка: ${item.workload}%")
                }
            }
        }
    }
}

@Composable
private fun PartsScreen(
    padding: PaddingValues,
    parts: List<PartEntity>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(parts, key = { it.id }) { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Количество: ${item.quantity}")
                    Text("Минимальный остаток: ${item.minQuantity}")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddOrderButton(
    employees: List<EmployeeEntity>,
    onAdd: (String, String, String, String, Int, String) -> Unit
) {
    var opened by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var client by remember { mutableStateOf("") }
    var car by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Средний") }
    var employeeId by remember { mutableIntStateOf(1) }
    var plannedDate by remember { mutableStateOf("2026-05-15") }

    if (opened) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { opened = false },
            title = { Text("Новый наряд") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Работа") })
                    OutlinedTextField(value = client, onValueChange = { client = it }, label = { Text("Клиент") })
                    OutlinedTextField(value = car, onValueChange = { car = it }, label = { Text("Автомобиль") })
                    OutlinedTextField(value = priority, onValueChange = { priority = it }, label = { Text("Приоритет") })
                    OutlinedTextField(
                        value = plannedDate,
                        onValueChange = { plannedDate = it },
                        label = { Text("Дата") }
                    )
                    OutlinedTextField(
                        value = employeeId.toString(),
                        onValueChange = { employeeId = it.toIntOrNull() ?: 1 },
                        label = { Text("ID сотрудника") }
                    )
                    Text("Доступно сотрудников: ${employees.size}")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAdd(title, client, car, priority, employeeId, plannedDate)
                        opened = false
                        title = ""
                        client = ""
                        car = ""
                    }
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                Button(onClick = { opened = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    FloatingActionButton(onClick = { opened = true }) {
        Text("+")
    }
}
