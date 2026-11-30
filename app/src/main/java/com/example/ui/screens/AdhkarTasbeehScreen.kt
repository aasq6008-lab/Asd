package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarCatalog
import com.example.domain.ArabicFormatting
import com.example.model.AdhkarCategory
import com.example.model.DhikrItem
import com.example.ui.MainUiState
import com.example.ui.theme.LocalAppFontFamily

@Composable
fun AdhkarTasbeehScreen(
    state: MainUiState,
    onTapTasbeeh: () -> Unit,
    onDecrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onResetTasbeehCumulative: () -> Unit,
    onSelectTasbeehPhrase: (String) -> Unit,
    onSetTasbeehTargetOverride: (Int) -> Unit,
    onSetCustomTasbeehText: (String) -> Unit,
    onToggleTasbeehVibration: (Boolean) -> Unit,
    onDecrementDhikr: (String) -> Unit,
    onResetAdhkarCategory: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Adhkar, 1 = Tasbeeh

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("adhkar_tasbeeh_switcher")
            ) {
                SegmentedButton(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text("أذكار المسلم")
                }
                SegmentedButton(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text("السبحة الإلكترونية")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedSection == 0) {
                AdhkarSection(
                    state = state,
                    onDecrementDhikr = onDecrementDhikr,
                    onResetCategory = onResetAdhkarCategory
                )
            } else {
                TasbeehScreen(
                    state = state,
                    onTapTasbeeh = onTapTasbeeh,
                    onDecrementTasbeeh = onDecrementTasbeeh,
                    onResetTasbeeh = onResetTasbeeh,
                    onResetTasbeehCumulative = onResetTasbeehCumulative,
                    onSelectPhrase = onSelectTasbeehPhrase,
                    onSetTargetOverride = onSetTasbeehTargetOverride,
                    onSetCustomText = onSetCustomTasbeehText,
                    onToggleVibration = onToggleTasbeehVibration
                )
            }
        }
    }
}

@Composable
private fun AdhkarSection(
    state: MainUiState,
    onDecrementDhikr: (String) -> Unit,
    onResetCategory: (List<String>) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(AdhkarCategory.MORNING) }
    val items = remember(selectedCategory) {
        AdhkarCatalog.adhkarItems.filter { it.category == selectedCategory }
    }
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AdhkarCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category.arabicTitle) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "اضغط على الذكر للعد التنازلي",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { onResetCategory(items.map { it.id }) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("إعادة تعيين", style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(items, key = { it.id }) { item ->
                val remaining = state.adhkarRemainingCounts[item.id] ?: item.repeatCount
                DhikrCard(
                    item = item,
                    remaining = remaining,
                    useArabicDigits = state.settings.useArabicDigits,
                    onClick = {
                        if (remaining > 0) {
                            haptic.performHapticFeedback(
                                if (remaining == 1) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                            )
                            onDecrementDhikr(item.id)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    remaining: Int,
    useArabicDigits: Boolean,
    onClick: () -> Unit
) {
    val completed = remaining <= 0
    val bgColor by animateColorAsState(
        targetValue = if (completed) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        label = "dhikr_bg"
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = if (completed) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        } else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = !completed, onClick = onClick)
            .testTag("dhikr_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = item.text,
                fontFamily = LocalAppFontFamily.current,
                fontSize = 21.sp,
                lineHeight = 36.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.reference,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (completed) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (completed) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "تم",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "مكتمل",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = ArabicFormatting.localizeDigits(
                                    "المتبقي: $remaining",
                                    useArabicDigits
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
