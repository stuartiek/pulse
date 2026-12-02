package com.example.pulse.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pulse.model.ServiceStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onBackClick: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSubmitReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val service = uiState.service
    val categories = listOf("Server", "Login", "App", "API")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = service?.name ?: "Service Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (service != null) {
                // Service Summary Card
                ServiceStatusCard(
                    service = service,
                    OnPinToggle = {}
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Canvas Outage Spike Chart
                OutageChart(outageHistory = service.outageHistory)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Outage Reporter Section
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Report an Outage / Issue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { category ->
                            FilterChip(
                                selected = uiState.selectedCategory == category,
                                onClick = { onCategorySelected(category) },
                                label = { Text(category) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onSubmitReport,
                        enabled = uiState.selectedCategory != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (uiState.isReportSubmitted) "Report Submitted!" else "Submit Report"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Offline Notes Section
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Personal Notes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.notes,
                        onValueChange = onNotesChanged,
                        placeholder = { Text("Add notes about this service...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    DetailScreen(
        uiState = DetailUiState(
            service = ServiceStatus(
                id = "1",
                name = "Authentication API",
                description = "Handles logins and OAuth2 tokens",
                status = "OPERATIONAL",
                isPinned = true,
                outageHistory = listOf(0, 0, 1, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
            ),
            notes = "Checked at 9am - working fine."
        ),
        onBackClick = {},
        onCategorySelected = {},
        onNotesChanged = {},
        onSubmitReport = {}
    )
}