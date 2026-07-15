package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.CRMRepository
import com.example.ui.CRMScreen
import com.example.ui.CRMViewModel
import com.example.ui.CRMViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Room Database, DAOs, and repository directly
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = CRMRepository(database.leadDao(), database.dailyLogDao())

        val viewModel: CRMViewModel by viewModels {
            CRMViewModelFactory(repository)
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    CRMScreen(viewModel = viewModel)
                }
            }
        }
    }
}
