package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private enum class BreathingPattern(
    val label: String,
    val subtitle: String,
    val phases: List<Pair<String, Int>>,
) {
    BOX(
        label = "Box (4-4-4-4)",
        subtitle = "Steady calm & focus",
        phases = listOf(
            "Inhale" to 4,
            "Hold" to 4,
            "Exhale" to 4,
            "Rest" to 4,
        ),
    ),
    RELAX(
        label = "Calm (4-7-8)",
        subtitle = "Wind down for sleep",
        phases = listOf(
            "Inhale" to 4,
            "Hold" to 7,
            "Exhale" to 8,
        ),
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingGuideBottomSheet(
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pattern by remember { mutableStateOf(BreathingPattern.BOX) }
    var isRunning by remember { mutableStateOf(false) }
    var phaseIndex by remember { mutableIntStateOf(0) }
    var secondsLeft by remember(pattern) { mutableIntStateOf(pattern.phases.first().second) }
    var completedCycles by remember { mutableIntStateOf(0) }

    LaunchedEffect(isRunning, pattern, phaseIndex) {
        if (!isRunning) return@LaunchedEffect
        val phaseDuration = pattern.phases[phaseIndex].second
        var remaining = secondsLeft.coerceIn(1, phaseDuration)
        while (remaining > 0 && isRunning) {
            secondsLeft = remaining
            delay(1000L)
            remaining--
        }
        if (isRunning) {
            val nextIndex = (phaseIndex + 1) % pattern.phases.size
            if (nextIndex == 0) {
                completedCycles++
            }
            phaseIndex = nextIndex
            secondsLeft = pattern.phases[nextIndex].second
        }
    }

    val currentPhaseName = pattern.phases[phaseIndex].first
    val targetScale = when {
        !isRunning -> 0.62f
        currentPhaseName == "Inhale" || currentPhaseName == "Hold" -> 1.0f
        else -> 0.56f
    }
    val animationMs = if (!isRunning) 450 else (pattern.phases[phaseIndex].second * 950).coerceAtLeast(800)
    val orbScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = animationMs, easing = FastOutSlowInEasing),
        label = "breathing_orb_scale",
    )

    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiary = MaterialTheme.colorScheme.tertiary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Text(
                        text = "Guided Breathing",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = pattern.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_breathing_sheet"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close breathing guide",
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                BreathingPattern.entries.forEach { option ->
                    FilterChip(
                        selected = pattern == option,
                        onClick = {
                            pattern = option
                            isRunning = false
                            phaseIndex = 0
                            secondsLeft = option.phases.first().second
                            completedCycles = 0
                        },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("breathing_pattern_${option.name.lowercase()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(220.dp),
            ) {
                Canvas(modifier = Modifier.size(220.dp)) {
                    val maxRadius = size.minDimension / 2f
                    // Outer soft ambient ring
                    drawCircle(
                        color = primaryContainer.copy(alpha = 0.45f),
                        radius = maxRadius * 0.96f,
                    )
                    // Mid animated ring
                    drawCircle(
                        color = primary.copy(alpha = 0.16f),
                        radius = maxRadius * (0.48f + orbScale * 0.44f),
                    )
                    // Core botanical gradient orb
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                tertiary.copy(alpha = 0.35f),
                                primary.copy(alpha = 0.85f),
                            ),
                        ),
                        radius = maxRadius * (0.34f + orbScale * 0.34f),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isRunning) currentPhaseName else "Ready",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isRunning) "$secondsLeft s" else "Tap Start",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (completedCycles == 0) {
                    "Sit comfortably, relax your shoulders, and breathe through your nose."
                } else {
                    "$completedCycles calm ${if (completedCycles == 1) "cycle" else "cycles"} completed"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = {
                        isRunning = false
                        phaseIndex = 0
                        secondsLeft = pattern.phases.first().second
                        completedCycles = 0
                    },
                    modifier = Modifier.testTag("breathing_reset_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset breathing timer",
                    )
                }

                Button(
                    onClick = { isRunning = !isRunning },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("breathing_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRunning) "Pause" else "Start Breathing",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
