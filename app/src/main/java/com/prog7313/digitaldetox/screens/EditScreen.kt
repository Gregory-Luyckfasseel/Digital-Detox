package com.prog7313.digitaldetox.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prog7313.digitaldetox.data.DetoxSessionEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    session: DetoxSessionEntity,
    onSaveClick: (DetoxSessionEntity) -> Unit,
    onBackClick: () -> Unit
) {
    var notes by remember { mutableStateOf(session.notes ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Session") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Session: ${session.title}", style = MaterialTheme.typography.headlineSmall)
            Text(text = "Duration: ${session.minutes} minutes", style = MaterialTheme.typography.bodyLarge)

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Add Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = { onSaveClick(session.copy(notes = notes)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Notes")
            }
        }
    }
}
