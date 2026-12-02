package com.example.pulse

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pulse.db.AppDatabase
import com.example.pulse.model.ServiceStatus
import com.example.pulse.ui.DashboardScreen
import com.example.pulse.ui.DashboardViewModel
import com.example.pulse.ui.DetailScreen
import com.example.pulse.ui.DetailViewModel

class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val detailViewModel: DetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            val database = AppDatabase.getDatabase(applicationContext)
            Log.d("MainActivity", "Database initialized: ${database.openHelper.databaseName}")
        } catch (e: Exception) {
            Log.e("MainActivity", "Database init error", e)
        }

        setContent {
            var selectedService by remember { mutableStateOf<ServiceStatus?>(null) }

            val dashboardUiState by dashboardViewModel.uiState.collectAsStateWithLifecycle()
            val detailUiState by detailViewModel.uiState.collectAsStateWithLifecycle()

            if (selectedService == null) {
                DashboardScreen(
                    uiState = dashboardUiState,
                    onSearchQueryChanged = dashboardViewModel::onSearchQueryChanged,
                    onFilterSelected = dashboardViewModel::onFilterSelected,
                    onPinToggle = dashboardViewModel::onPinToggle,
                    onServiceClick = { service ->
                        detailViewModel.loadService(service)
                        selectedService = service
                    },
                    onRefresh = dashboardViewModel::refreshData,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                DetailScreen(
                    uiState = detailUiState,
                    onBackClick = { selectedService = null },
                    onCategorySelected = detailViewModel::onCategorySelected,
                    onNotesChanged = detailViewModel::onNotesChanged,
                    onSubmitReport = detailViewModel::onSubmitReport,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
