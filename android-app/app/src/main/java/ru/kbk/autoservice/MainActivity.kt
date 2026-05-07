package ru.kbk.autoservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.kbk.autoservice.ui.AppViewModel
import ru.kbk.autoservice.ui.AppViewModelFactory
import ru.kbk.autoservice.ui.AutoServiceRoot
import ru.kbk.autoservice.ui.theme.AutoServiceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as AutoServiceApp).repository
        setContent {
            AutoServiceTheme {
                val viewModel: AppViewModel = viewModel(
                    factory = AppViewModelFactory(repository)
                )
                AutoServiceRoot(viewModel = viewModel)
            }
        }
    }
}
