package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarCatalog
import com.example.domain.ArabicFormatting
import com.example.ui.MainUiState
import com.example.ui.theme.LocalAppFontFamily
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasbeehScreen(
    state: MainUiState,
    onTapTasbeeh: () -> Unit,
    onDecrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onResetTasbeehCumulative: () -> Unit,
    onSelectPhrase: (String) -> Unit,
    onSetTargetOverride: (Int) -> Unit,
    onSetCustomText: (String) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val useArabicDigits = settings.useArabicDigits
    val isCustom = settings.tasbeehPhraseId == "custom"
    val selectedPreset = remember(settings.tasbeehPhraseId) {
        AdhkarCatalog.tasbeehPhrases.firstOrNull { it.id == settings.tasbeehPhraseId }
            ?: AdhkarCatalog.tasbeehPhrases.first()
    }
    val activePhraseText = if (isCustom) settings.customTasbeehText else selectedPreset.text
    val defaultTarget = if (isCustom) 33 else selectedPreset.target
    val effectiveTarget = when (settings.tasbeehTargetOverride) {
        0 -> defaultTarget
        else -> settings.tasbeehTargetOverride // -1 means open/unlimited
    }

    val count = settings.tasbeehCount
    val activePhraseCumulative = settings.tasbeehCountsByPhrase[settings.tasbeehPhraseId] ?: 0
    val completedCycles = if (effectiveTarget > 0) count / effectiveTarget else 0
    val cycleRemainder = if (effectiveTarget > 0) count % effectiveTarget else 0
    val cycleProgress = when {
        effectiveTarget <= 0 -> 1f
        count > 0 && cycleRemainder == 0 -> 1f
        else -> cycleRemainder.toFloat() / effectiveTarget.toFloat()
    }

    val animatedProgress by animateFloatAsState(
        targetValue = cycleProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "tasbeeh_ring"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tasbeeh_scale"
    )

    var showCustomDialog by remember { mutableStateOf(false) }
    var showResetCumulativeDialog by remember { mutableStateOf(false) }

    val haptic = LocalHapticFeedback.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "السبحة الإلكترونية",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "اذكر الله يذكرك • العد التراكمي محفوظ تلقائياً",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onToggleVibration(!settings.tasbeehVibrationEnabled) },
                        modifier = Modifier.testTag("tasbeeh_vibration_toggle")
                    ) {
                        Icon(
                            imageVector = if (settings.tasbeehVibrationEnabled) {
                                Icons.Filled.Vibration
                            } else {
                                Icons.Outlined.Vibration
                            },
                            contentDescription = if (settings.tasbeehVibrationEnabled) {
                                "إيقاف الاهتزاز"
                            } else {
                                "تفعيل الاهتزاز"
                            },
                            tint = if (settings.tasbeehVibrationEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    IconButton(
                        onClick = { showCustomDialog = true },
                        modifier = Modifier.testTag("tasbeeh_custom_dhikr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "إضافة أو تعديل ذكر مخصص",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Phrase Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdhkarCatalog.tasbeehPhrases.forEach { phrase ->
                    FilterChip(
                        selected = settings.tasbeehPhraseId == phrase.id,
                        onClick = { onSelectPhrase(phrase.id) },
                        label = {
                            Text(
                                text = if (phrase.text.length > 26) phrase.text.take(26) + "..." else phrase.text,
                                maxLines = 1
                            )
                        }
                    )
                }
                FilterChip(
                    selected = isCustom,
                    onClick = {
                        if (isCustom) {
                            showCustomDialog = true
                        } else {
                            onSelectPhrase("custom")
                        }
                    },
                    label = { Text("ذكر مخصص") }
                )
            }

            // Active Dhikr Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                    MaterialTheme.colorScheme.surfaceContainer
                                )
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activePhraseText,
                        fontFamily = LocalAppFontFamily.current,
                        fontSize = 23.sp,
                        lineHeight = 36.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = ArabicFormatting.localizeDigits(
                            "العدد التراكمي لهذا الذكر: $activePhraseCumulative",
                            useArabicDigits
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Session Target Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الهدف:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val targetOptions = listOf(
                    0 to "الافتراضي ($defaultTarget)",
                    33 to "33",
                    99 to "99",
                    100 to "100",
                    1000 to "1000",
                    -1 to "مفتوح ∞"
                )
                targetOptions.forEach { (value, label) ->
                    FilterChip(
                        selected = settings.tasbeehTargetOverride == value,
                        onClick = { onSetTargetOverride(value) },
                        label = {
                            Text(
                                text = ArabicFormatting.localizeDigits(label, useArabicDigits),
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            // Interactive Electronic Bead Ring Counter
            Box(
                modifier = Modifier
                    .size(244.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(bounded = true),
                        onClick = {
                            if (settings.tasbeehVibrationEnabled) {
                                val nextCount = count + 1
                                val completedTarget = effectiveTarget > 0 && nextCount % effectiveTarget == 0
                                haptic.performHapticFeedback(
                                    if (completedTarget) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                )
                            }
                            onTapTasbeeh()
                        }
                    )
                    .testTag("tasbeeh_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val beadCount = 33
                    val outerRadius = size.minDimension / 2f - 10.dp.toPx()
                    val arcRadius = outerRadius - 18.dp.toPx()
                    val strokeWidth = 12.dp.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Inner soft disc
                    drawCircle(
                        color = trackColor.copy(alpha = 0.55f),
                        radius = arcRadius - strokeWidth / 2f,
                        center = center
                    )

                    // Progress track arc
                    drawArc(
                        color = primaryColor.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                        size = androidx.compose.ui.geometry.Size(arcRadius * 2f, arcRadius * 2f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active progress arc
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                        size = androidx.compose.ui.geometry.Size(arcRadius * 2f, arcRadius * 2f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // 33 Electronic Tasbeeh Beads around the perimeter
                    val activeBeads = if (effectiveTarget <= 0) {
                        if (count == 0) 0 else ((count - 1) % beadCount) + 1
                    } else {
                        (animatedProgress * beadCount).toInt().coerceIn(0, beadCount)
                    }

                    for (i in 0 until beadCount) {
                        val angleRad = Math.toRadians((-90.0 + (360.0 / beadCount) * i))
                        val bx = center.x + (outerRadius * cos(angleRad)).toFloat()
                        val by = center.y + (outerRadius * sin(angleRad)).toFloat()
                        val isLit = i < activeBeads
                        val isLead = i == activeBeads - 1
                        drawCircle(
                            color = when {
                                isLead -> secondaryColor
                                isLit -> primaryColor
                                else -> primaryColor.copy(alpha = 0.18f)
                            },
                            radius = if (isLead) 5.5.dp.toPx() else 3.8.dp.toPx(),
                            center = Offset(bx, by)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = ArabicFormatting.localizeDigits(count.toString(), useArabicDigits),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    val goalText = if (effectiveTarget > 0) {
                        "الهدف: $effectiveTarget • الدورة ${completedCycles + 1}"
                    } else {
                        "تسبيح مفتوح ∞"
                    }
                    Text(
                        text = ArabicFormatting.localizeDigits(goalText, useArabicDigits),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "اضغط للتسبيح",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Session Action Row: Undo (-1) & Reset Current Session Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onDecrementTasbeeh,
                    enabled = count > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tasbeeh_undo_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "إنقاص تسبيحة"
                    )
                }

                OutlinedButton(
                    onClick = onResetTasbeeh,
                    enabled = count > 0,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("tasbeeh_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إعادة تعيين العداد")
                }
            }

            // Cumulative Saved Total & History Breakdown Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.BookmarkAdded,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "العدد التراكمي المحفوظ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = ArabicFormatting.localizeDigits(
                                        "${settings.tasbeehTotalAllTime} تسبيحة",
                                        useArabicDigits
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        TextButton(
                            onClick = { showResetCumulativeDialog = true },
                            enabled = settings.tasbeehTotalAllTime > 0,
                            modifier = Modifier.testTag("tasbeeh_reset_total_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تصفير التراكمي")
                        }
                    }

                    val nonZeroEntries = remember(settings.tasbeehCountsByPhrase, settings.customTasbeehText) {
                        buildList {
                            AdhkarCatalog.tasbeehPhrases.forEach { phrase ->
                                val total = settings.tasbeehCountsByPhrase[phrase.id] ?: 0
                                if (total > 0) add(phrase.text to total)
                            }
                            val customTotal = settings.tasbeehCountsByPhrase["custom"] ?: 0
                            if (customTotal > 0) add(settings.customTasbeehText to customTotal)
                        }
                    }

                    if (nonZeroEntries.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        Text(
                            text = "سجل الأذكار التراكمي",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            nonZeroEntries.forEach { (label, total) ->
                                val shortLabel = if (label.length > 22) label.take(22) + "..." else label
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = ArabicFormatting.localizeDigits(
                                            "$shortLabel: $total",
                                            useArabicDigits
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showCustomDialog) {
        var draftText by remember(settings.customTasbeehText) {
            mutableStateOf(settings.customTasbeehText)
        }
        AlertDialog(
            onDismissRequest = { showCustomDialog = false },
            title = { Text("تخصيص الذكر") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اكتب الذكر أو الدعاء الذي ترغب في تسبيحه وحفظ عدده التراكمي:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        singleLine = false,
                        maxLines = 3,
                        placeholder = { Text("مثال: سبحان الله وبحمده") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_tasbeeh_input")
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDialog = false }) {
                    Text("إلغاء")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetCustomText(draftText)
                        showCustomDialog = false
                    },
                    enabled = draftText.isNotBlank(),
                    modifier = Modifier.testTag("custom_tasbeeh_save_button")
                ) {
                    Text("حفظ واستخدام")
                }
            }
        )
    }

    if (showResetCumulativeDialog) {
        AlertDialog(
            onDismissRequest = { showResetCumulativeDialog = false },
            title = { Text("تصفير العدد التراكمي") },
            text = {
                Text(
                    text = ArabicFormatting.localizeDigits(
                        "سيتم تصفير إجمالي التسبيحات التراكمي المحفوظ (${settings.tasbeehTotalAllTime} تسبيحة) وسجل الأذكار. هل أنت متأكد؟",
                        useArabicDigits
                    )
                )
            },
            dismissButton = {
                TextButton(onClick = { showResetCumulativeDialog = false }) {
                    Text("إلغاء")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetTasbeehCumulative()
                        showResetCumulativeDialog = false
                    },
                    modifier = Modifier.testTag("confirm_reset_cumulative_button")
                ) {
                    Text("تصفير الكل")
                }
            }
        )
    }
}
