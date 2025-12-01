package com.example.smartstudy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartstudy.viewmodel.FlashcardViewModel
import com.example.smartstudy.ui.component.ColorPicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFlashcardScreen(
    subjectName: String,
    viewModel: FlashcardViewModel,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    var frontText by remember { mutableStateOf("") }
    var backText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("Blue") } // default

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Flashcard") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = frontText,
                    onValueChange = { frontText = it },
                    label = { Text("Front Text") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = backText,
                    onValueChange = { backText = it },
                    label = { Text("Back Text") },
                    modifier = Modifier.fillMaxWidth()
                )

                ColorPicker(
                    selectedColor = selectedColor,
                    onColorSelected = { selectedColor = it }
                )

                Button(
                    onClick = {
                        if (frontText.isNotBlank() && backText.isNotBlank()) {
                            viewModel.addFlashcardWithColor(subjectName, frontText, backText, selectedColor)
                            onSave()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save")
                }
            }
        }
    )
}
