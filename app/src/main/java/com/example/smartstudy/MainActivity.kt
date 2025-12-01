package com.example.smartstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.smartstudy.navigation.NavGraph
import com.example.smartstudy.ui.theme.SmartStudyTheme
import com.example.smartstudy.viewmodel.FlashcardViewModel
import com.example.smartstudy.viewmodel.FlashcardViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkMode by remember { mutableStateOf(false) }

            SmartStudyTheme(darkTheme = isDarkMode) {
                AppContent(
                    onToggleDarkMode = { isDarkMode = !isDarkMode }
                )
            }
        }
    }
}

@Composable
fun AppContent(onToggleDarkMode: () -> Unit) {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext
    val flashcardViewModel: FlashcardViewModel = viewModel(
        factory = FlashcardViewModelFactory(context as android.app.Application)
    )

    Surface(color = MaterialTheme.colorScheme.background) {
        NavGraph(
            navController = navController,
            viewModel = flashcardViewModel
        )
    }
}
