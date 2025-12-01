package com.example.smartstudy.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartstudy.data.Flashcard
import com.example.smartstudy.viewmodel.FlashcardViewModel
import com.example.smartstudy.ui.component.ColorPicker
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditFlashcardScreen(
    flashcardId: Int,
    viewModel: FlashcardViewModel,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var flashcard by remember { mutableStateOf<Flashcard?>(null) }
    var frontText by remember { mutableStateOf("") }
    var backText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("Blue") }

    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(flashcardId) {
        val card = viewModel.getFlashcardByIdSync(flashcardId)
        flashcard = card
        frontText = card?.front.orEmpty()
        backText = card?.back.orEmpty()
        selectedColor = card?.color ?: "Blue"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Flashcard") },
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
                        flashcard?.let {
                            scope.launch {
                                viewModel.updateFlashcardWithColor(it, frontText, backText, selectedColor)
                                onSave()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save")
                }

                Button(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.onError)
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Flashcard") },
                    text = { Text("Are you sure you want to delete this flashcard?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                flashcard?.let {
                                    scope.launch {
                                        viewModel.deleteFlashcard(it)
                                        showDeleteDialog = false
                                        onBack()
                                    }
                                }
                            }
                        ) { Text("Yes") }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showDeleteDialog = false }
                        ) { Text("Cancel") }
                    }
                )
            }
        }
    )
}
