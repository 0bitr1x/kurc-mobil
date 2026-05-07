package ru.kbk.autoservice

import android.app.Application
import ru.kbk.autoservice.data.local.AppDatabase
import ru.kbk.autoservice.data.repository.AutoServiceRepository
import ru.kbk.autoservice.data.remote.NetworkModule

class AutoServiceApp : Application() {

    lateinit var repository: AutoServiceRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = AppDatabase.getDatabase(this)
        val api = NetworkModule.api
        repository = AutoServiceRepository(
            orderDao = database.orderDao(),
            employeeDao = database.employeeDao(),
            partDao = database.partDao(),
            api = api
        )
    }
}
