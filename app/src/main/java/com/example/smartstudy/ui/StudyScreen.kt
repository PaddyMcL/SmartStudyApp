package com.example.smartstudy.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.smartstudy.viewmodel.FlashcardViewModel
import com.example.smartstudy.ui.component.flashcardColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    subjectName: String,
    viewModel: FlashcardViewModel,
    onBack: () -> Unit
) {
    val flashcards by viewModel.currentSubjectFlashcards.collectAsState()
    var index by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    LaunchedEffect(subjectName) {
        viewModel.setCurrentSubject(subjectName)
        index = 0
        isFlipped = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study: $subjectName") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (flashcards.isEmpty()) {
                Text("No flashcards available.")
            } else {
                val safeIndex = index.coerceIn(0, flashcards.size - 1)
                val card = flashcards[safeIndex]

                val bg: Color = flashcardColors.firstOrNull { it.first == card.color }?.second
                    ?: MaterialTheme.colorScheme.surface

                val scale by animateFloatAsState(if (isFlipped) -1f else 1f)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable { isFlipped = !isFlipped }
                            .graphicsLayer {
                                scaleX = scale
                            },
                        colors = CardDefaults.cardColors(containerColor = bg),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isFlipped) {
                                Text(card.front, style = MaterialTheme.typography.titleLarge)
                            } else {
                                Text(
                                    card.back,
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.graphicsLayer { scaleX = -1f }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                if (index > 0) {
                                    index--
                                    isFlipped = false
                                }
                            },
                            enabled = index > 0
                        ) { Text("Previous") }

                        Button(
                            onClick = {
                                if (index < flashcards.size - 1) {
                                    index++
                                    isFlipped = false
                                }
                            },
                            enabled = index < flashcards.size - 1
                        ) { Text("Next") }
                    }
                }
            }
        }
    }
}
