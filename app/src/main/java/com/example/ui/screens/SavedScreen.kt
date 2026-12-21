package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.HealthTipEntity
import com.example.ui.SavedTab
import com.example.ui.VitalLeafUiState
import com.example.ui.components.HealthTipCard
import com.example.ui.components.WellnessDisclaimerCard

@Composable
fun SavedScreen(
    uiState: VitalLeafUiState,
    onSelectTab: (SavedTab) -> Unit,
    onOpenTip: (String) -> Unit,
    onToggleBookmark: (HealthTipEntity) -> Unit,
    onGoToExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeList = when (uiState.savedTab) {
        SavedTab.BOOKMARKED -> uiState.bookmarkedTips
        SavedTab.COMPLETED -> uiState.completedTips
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            item(key = "saved_header") {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "Your Wellness",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bookmarked guides and habits you've practiced.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Stats Strip
            item(key = "stats_strip") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    WellnessStatTile(
                        icon = Icons.Rounded.CheckCircle,
                        value = "${uiState.totalCompletedCount}",
                        label = "Practiced",
                        modifier = Modifier.weight(1f),
                    )
                    WellnessStatTile(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${uiState.currentStreak}d",
                        label = "Streak",
                        modifier = Modifier.weight(1f),
                    )
                    WellnessStatTile(
                        icon = Icons.Rounded.Bookmark,
                        value = "${uiState.bookmarkedTips.size}",
                        label = "Saved",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Segmented Switcher
            item(key = "segmented_tabs") {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    SavedTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = SavedTab.entries.size,
                            ),
                            selected = uiState.savedTab == tab,
                            onClick = { onSelectTab(tab) },
                            modifier = Modifier.testTag("saved_tab_${tab.name.lowercase()}"),
                        ) {
                            Text(tab.label)
                        }
                    }
                }
            }

            if (activeList.isEmpty()) {
                item(key = "saved_empty") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 34.dp),
                        ) {
                            Icon(
                                imageVector = if (uiState.savedTab == SavedTab.BOOKMARKED) {
                                    Icons.Outlined.BookmarkBorder
                                } else {
                                    Icons.Rounded.CheckCircle
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (uiState.savedTab == SavedTab.BOOKMARKED) {
                                    "No saved tips yet"
                                } else {
                                    "No completed habits yet"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (uiState.savedTab == SavedTab.BOOKMARKED) {
                                    "Tap the bookmark icon on any guide to keep it handy here."
                                } else {
                                    "Open any health tip and mark it done today to track your rhythm."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = onGoToExplore,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("saved_explore_cta"),
                            ) {
                                Text("Browse Health Tips")
                            }
                        }
                    }
                }
            } else {
                items(activeList, key = { it.id }) { tip ->
                    HealthTipCard(
                        tip = tip,
                        todayEpochDay = uiState.todayEpochDay,
                        onOpen = { onOpenTip(tip.id) },
                        onToggleBookmark = { onToggleBookmark(tip) },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }

            item(key = "disclaimer") {
                WellnessDisclaimerCard(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun WellnessStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
