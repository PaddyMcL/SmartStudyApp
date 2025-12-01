package com.example.smartstudy.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// List of available color names and their Color values
val flashcardColors = listOf(
    "Red" to Color(0xFFE57373),
    "Blue" to Color(0xFF64B5F6),
    "Green" to Color(0xFF81C784),
    "Yellow" to Color(0xFFFFF176),
    "Purple" to Color(0xFFBA68C8),
    "Gray" to Color(0xFFB0BEC5)
)

@Composable
fun ColorPicker(
    selectedColor: String,
    onColorSelected: (String) -> Unit
) {
    Column {
        Text(
            text = "Flashcard color",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            flashcardColors.forEach { (name, color) ->
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { onColorSelected(name) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (selectedColor == name) 36.dp else 32.dp)
                            .background(color, CircleShape)
                    )
                }
            }
        }
    }
}

fun colorFromName(name: String): Color {
    return flashcardColors.firstOrNull { it.first == name }?.second ?: Color(0xFF64B5F6) // default Blue
}
