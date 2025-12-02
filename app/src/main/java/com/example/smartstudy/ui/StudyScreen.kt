package com.example.smartstudy.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.smartstudy.data.Flashcard
import com.example.smartstudy.ui.component.flashcardColors
import com.example.smartstudy.viewmodel.FlashcardViewModel
import kotlin.math.sqrt
import kotlin.random.Random
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    subjectName: String,
    viewModel: FlashcardViewModel,
    onBack: () -> Unit
) {
    val flashcards by viewModel.currentSubjectFlashcards.collectAsState()

    val displayedFlashcards = remember { mutableStateListOf<Flashcard>() }

    var index by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    LaunchedEffect(subjectName, flashcards) {
        viewModel.setCurrentSubject(subjectName)
        displayedFlashcards.clear()
        displayedFlashcards.addAll(flashcards)
        index = 0
        isFlipped = false
    }

// ---- SENSORS: SHAKE + GYROSCOPE ----
    val context = LocalContext.current

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        var lastShakeTime = 0L
        var lastFlipTime = 0L

        val SHAKE_THRESHOLD = 12f
        val FLIP_THRESHOLD = 6.5f
        val SHAKE_SLOP_MS = 800L
        val FLIP_SLOP_MS = 800L

        var lastX = 0f
        var lastY = 0f
        var lastZ = 0f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                val now = System.currentTimeMillis()

                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]

                        val delta = sqrt((x - lastX).pow(2) + (y - lastY).pow(2) + (z - lastZ).pow(2))
                        val deltaX = x - lastX

                        if (delta > SHAKE_THRESHOLD && kotlin.math.abs(deltaX) > kotlin.math.abs(y - lastY)
                            && now - lastShakeTime > SHAKE_SLOP_MS
                        ) {
                            lastShakeTime = now
                            if (displayedFlashcards.isNotEmpty()) {
                                val shuffled = displayedFlashcards.toList().shuffled(Random(System.nanoTime()))
                                displayedFlashcards.clear()
                                displayedFlashcards.addAll(shuffled)
                                index = 0
                                isFlipped = false
                            }
                        }

                        lastX = x
                        lastY = y
                        lastZ = z
                    }

                    Sensor.TYPE_GYROSCOPE -> {
                        val rotationX = event.values[0]

                        if (kotlin.math.abs(rotationX) > FLIP_THRESHOLD && now - lastFlipTime > FLIP_SLOP_MS) {
                            lastFlipTime = now
                            isFlipped = !isFlipped
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(listener, gyroSensor, SensorManager.SENSOR_DELAY_UI)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
// ---- END SENSORS ----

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

            if (displayedFlashcards.isEmpty()) {
                Text("No flashcards available.")
            } else {
                val safeIndex = index.coerceIn(0, displayedFlashcards.size - 1)
                val card = displayedFlashcards[safeIndex]

                val bg: Color =
                    flashcardColors.firstOrNull { it.first == card.color }?.second
                        ?: MaterialTheme.colorScheme.surface

                val scale by animateFloatAsState(if (isFlipped) -1f else 1f)

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable { isFlipped = !isFlipped }
                            .graphicsLayer { scaleX = scale },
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

                        Spacer(Modifier.width(16.dp))

                        Button(
                            onClick = {
                                if (index < displayedFlashcards.size - 1) {
                                    index++
                                    isFlipped = false
                                }
                            },
                            enabled = index < displayedFlashcards.size - 1
                        ) { Text("Next") }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tip: shake your phone to shuffle the cards",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}
