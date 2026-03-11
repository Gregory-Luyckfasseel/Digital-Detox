package com.prog7313.digitaldetox.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prog7313.digitaldetox.util.Formatters
import com.prog7313.digitaldetox.viewmodel.DetoxUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: DetoxUiState,
    onStartSessionClick: (String) -> Unit,
    onEndSessionClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onExit: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Focus") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Digital Detox") },
                actions = {
                    TextButton(onClick = onHistoryClick) {
                        Text("History")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Digital Detox Home", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.padding(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                InfoCard(
                    categoryName = "Focus",
                    isSelected = selectedCategory == "Focus",
                    onClick = { selectedCategory = "Focus" },
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    categoryName = "Study",
                    isSelected = selectedCategory == "Study",
                    onClick = { selectedCategory = "Study" },
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    categoryName = "Screen free",
                    isSelected = selectedCategory == "Screen free",
                    onClick = { selectedCategory = "Screen free" },
                    modifier = Modifier.weight(1f)
                )
                InfoCard(
                    categoryName = "Phone free",
                    isSelected = selectedCategory == "Phone free",
                    onClick = { selectedCategory = "Phone free" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.padding(32.dp))

            QuickStatsCard(uiState)

            Spacer(modifier = Modifier.padding(16.dp))

            if (uiState.activeSessionTitle == null) {
                // No active session: Show categories and Start button
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "New Session",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.padding(8.dp))

                        Text(
                            text = "Ready?",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )

                        Spacer(modifier = Modifier.padding(16.dp))

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onStartSessionClick(selectedCategory) }
                        ) {
                            Text("Start $selectedCategory")
                        }
                    }
                }
            } else {
                
                // Active session: Show timer
                ActiveSessionCard(
                    title = uiState.activeSessionTitle,
                    startTime = uiState.activeSessionStartTime ?: System.currentTimeMillis(),
                    onEndSessionClick = onEndSessionClick
                )
            }
        }
    }
}

@Composable
private fun QuickStatsCard(uiState: DetoxUiState) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Quick stats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text("Today: ${uiState.dailyMinutes} minutes")
            Text("This week: ${uiState.weeklyMinutes} minutes")
            Text("Current streak: ${uiState.currentStreak} days (${uiState.bestStreak})")
        }
    }
}

@Composable
private fun ActiveSessionCard(
    title: String,
    startTime: Long,
    onEndSessionClick: () -> Unit
) {
    var secondsPassed by remember(startTime) { 
        mutableLongStateOf((System.currentTimeMillis() - startTime) / 1000) 
    }

    LaunchedEffect(startTime) {
        while (true) {
            secondsPassed = (System.currentTimeMillis() - startTime) / 1000
            delay(1000L)
        }
    }

    val timeFormatted = Formatters.formatDuration(secondsPassed)

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Running: $title",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.padding(8.dp))

            Text(
                text = timeFormatted,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.padding(16.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onEndSessionClick
            ) {
                Text("End Session")
            }
        }
    }
}

@Composable
private fun InfoCard(
    categoryName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = if (isSelected) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = categoryName,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
