package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ArabicFormatting
import com.example.ui.MainUiState
import com.example.ui.theme.LocalAppFontFamily
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    state: MainUiState,
    onOpenCityPicker: () -> Unit,
    onRequestGpsLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reading = state.compassReading
    val qiblaDeg = state.qiblaAngleDegrees.toFloat()
    val useArabicDigits = state.settings.useArabicDigits
    val city = state.settings.city

    val relativeDelta = remember(reading.azimuthDegrees, qiblaDeg) {
        var d = qiblaDeg - reading.azimuthDegrees
        while (d > 180f) d -= 360f
        while (d < -180f) d += 360f
        d
    }
    val isAligned = reading.isSensorAvailable && abs(relativeDelta) <= 4f
    val isPhoneLevel = abs(reading.pitchDegrees) <= 20f && abs(reading.rollDegrees) <= 20f

    val haptic = LocalHapticFeedback.current
    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val dialRotation by animateFloatAsState(
        targetValue = -reading.azimuthDegrees,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "compass_dial"
    )

    val alignmentColor by animateColorAsState(
        targetValue = if (isAligned) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "qibla_align_color"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Location Bar tied to Qibla calculation
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenCityPicker,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("qibla_location_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${city.arabicName}، ${city.countryArabic}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val coordsStr = "%.2f°, %.2f°".format(Locale.US, city.latitude, city.longitude)
                            Text(
                                text = ArabicFormatting.localizeDigits("الإحداثيات: $coordsStr", useArabicDigits),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "تغيير الموقع",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    onClick = onRequestGpsLocation,
                    enabled = !state.isDetectingGps,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("qibla_gps_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (state.isDetectingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = "تحديد موقعي الحالي",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            Text(
                text = "بوصلة القبلة المشرفة",
                style = MaterialTheme.typography.headlineLarge,
                fontFamily = LocalAppFontFamily.current,
                color = MaterialTheme.colorScheme.primary
            )

            // Alignment Status Pill
            Surface(
                color = if (isAligned) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                shape = RoundedCornerShape(16.dp),
                border = if (isAligned) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
                } else null,
                modifier = Modifier.testTag("qibla_alignment_status")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Default.Verified else Icons.Default.Explore,
                        contentDescription = null,
                        tint = if (isAligned) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            !reading.isSensorAvailable -> "حساس البوصلة غير متوفر على هذا الجهاز"
                            isAligned -> "أنت الآن باتجاه الكعبة المشرفة"
                            relativeDelta > 0 -> ArabicFormatting.localizeDigits(
                                "أدر الهاتف لليمين بمقدار ${abs(relativeDelta).toInt()}°",
                                useArabicDigits
                            )
                            else -> ArabicFormatting.localizeDigits(
                                "أدر الهاتف لليسار بمقدار ${abs(relativeDelta).toInt()}°",
                                useArabicDigits
                            )
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Custom Compass Rose Canvas with Magnetometer + Accelerometer Tilt Level
            val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
            val primaryColor = MaterialTheme.colorScheme.primary
            val goldColor = MaterialTheme.colorScheme.secondary
            val outlineColor = MaterialTheme.colorScheme.outline
            val onSurfaceColor = MaterialTheme.colorScheme.onSurface
            val cardinalTextSizePx = with(LocalDensity.current) { 15.dp.toPx() }

            val cardinalPaint = remember(onSurfaceColor, cardinalTextSizePx) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textAlign = Paint.Align.CENTER
                    textSize = cardinalTextSizePx
                    typeface = Typeface.DEFAULT_BOLD
                    color = onSurfaceColor.toArgb()
                }
            }
            val northPaint = remember(cardinalTextSizePx) {
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textAlign = Paint.Align.CENTER
                    textSize = cardinalTextSizePx
                    typeface = Typeface.DEFAULT_BOLD
                    color = android.graphics.Color.parseColor("#D32F2F")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .widthIn(max = 320.dp)
                    .aspectRatio(1f)
                    .testTag("qibla_compass_canvas"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 14.dp.toPx()

                    // Outer bezel
                    drawCircle(color = surfaceColor, radius = radius, center = center)
                    drawCircle(
                        color = alignmentColor.copy(alpha = if (isAligned) 0.95f else 0.35f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = if (isAligned) 5.dp.toPx() else 2.dp.toPx())
                    )

                    // Fixed top phone-heading marker
                    drawLine(
                        color = goldColor,
                        start = Offset(center.x, center.y - radius - 10.dp.toPx()),
                        end = Offset(center.x, center.y - radius + 12.dp.toPx()),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Rotating compass rose + Qibla arrow
                    rotate(degrees = if (reading.isSensorAvailable) dialRotation else 0f, pivot = center) {
                        for (deg in 0 until 360 step 5) {
                            val isMajor = deg % 30 == 0
                            val isCardinal = deg % 90 == 0
                            val rad = Math.toRadians((deg - 90).toDouble())
                            val innerR = radius - when {
                                isCardinal -> 18.dp.toPx()
                                isMajor -> 12.dp.toPx()
                                else -> 7.dp.toPx()
                            }
                            val outerR = radius - 3.dp.toPx()
                            drawLine(
                                color = when {
                                    deg == 0 -> Color(0xFFD32F2F)
                                    isMajor -> onSurfaceColor.copy(alpha = 0.65f)
                                    else -> outlineColor.copy(alpha = 0.45f)
                                },
                                start = Offset(
                                    center.x + (innerR * cos(rad)).toFloat(),
                                    center.y + (innerR * sin(rad)).toFloat()
                                ),
                                end = Offset(
                                    center.x + (outerR * cos(rad)).toFloat(),
                                    center.y + (outerR * sin(rad)).toFloat()
                                ),
                                strokeWidth = if (isCardinal) 3.dp.toPx() else if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Arabic Cardinal Labels (ش، ق، ج، غ)
                        val labelRadius = radius - 30.dp.toPx()
                        val cardinals = listOf(
                            0.0 to "ش",
                            90.0 to "ق",
                            180.0 to "ج",
                            270.0 to "غ"
                        )
                        cardinals.forEach { (deg, label) ->
                            val rad = Math.toRadians(deg - 90.0)
                            val x = center.x + (labelRadius * cos(rad)).toFloat()
                            val y = center.y + (labelRadius * sin(rad)).toFloat() + cardinalTextSizePx * 0.35f
                            drawContext.canvas.nativeCanvas.drawText(
                                label,
                                x,
                                y,
                                if (deg == 0.0) northPaint else cardinalPaint
                            )
                        }

                        // Qibla pointer rotated to exact Qibla angle relative to True North
                        rotate(degrees = qiblaDeg, pivot = center) {
                            val needleTip = Offset(center.x, center.y - radius + 24.dp.toPx())
                            val needleLeft = Offset(center.x - 13.dp.toPx(), center.y - 14.dp.toPx())
                            val needleRight = Offset(center.x + 13.dp.toPx(), center.y - 14.dp.toPx())
                            val needleTail = Offset(center.x, center.y + radius * 0.42f)

                            val path = Path().apply {
                                moveTo(needleTip.x, needleTip.y)
                                lineTo(needleRight.x, needleRight.y)
                                lineTo(center.x, center.y)
                                lineTo(needleLeft.x, needleLeft.y)
                                close()
                            }
                            drawPath(path = path, color = goldColor)

                            drawLine(
                                color = primaryColor.copy(alpha = 0.45f),
                                start = center,
                                end = needleTail,
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            // Kaaba emblem near needle tip
                            val kaabaSize = 20.dp.toPx()
                            drawRect(
                                color = Color(0xFF1A1A1A),
                                topLeft = Offset(center.x - kaabaSize / 2f, needleTip.y + 18.dp.toPx()),
                                size = Size(kaabaSize, kaabaSize)
                            )
                            drawLine(
                                color = goldColor,
                                start = Offset(center.x - kaabaSize / 2f, needleTip.y + 24.dp.toPx()),
                                end = Offset(center.x + kaabaSize / 2f, needleTip.y + 24.dp.toPx()),
                                strokeWidth = 2.5.dp.toPx()
                            )
                        }
                    }

                    // Accelerometer Bubble-Level Ring in Center
                    val levelOuterR = 20.dp.toPx()
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.14f),
                        radius = levelOuterR,
                        center = center
                    )
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.4f),
                        radius = levelOuterR,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    val maxBubbleOffset = 10.dp.toPx()
                    val bubbleX = center.x + (reading.rollDegrees.coerceIn(-30f, 30f) / 30f) * maxBubbleOffset
                    val bubbleY = center.y + (reading.pitchDegrees.coerceIn(-30f, 30f) / 30f) * maxBubbleOffset
                    drawCircle(
                        color = if (isPhoneLevel) goldColor else Color(0xFFE65100),
                        radius = 5.5.dp.toPx(),
                        center = Offset(bubbleX, bubbleY)
                    )
                }
            }

            // Metrics Grid (Compass Heading, Qibla Angle, Distance to Kaaba)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QiblaStatCard(
                    title = "اتجاه الهاتف",
                    value = if (reading.isSensorAvailable) {
                        ArabicFormatting.formatDegree(reading.azimuthDegrees.toDouble(), useArabicDigits)
                    } else {
                        "—"
                    },
                    subtitle = "الشمال الحقيقي",
                    modifier = Modifier.weight(1f)
                )
                QiblaStatCard(
                    title = "زاوية القبلة",
                    value = ArabicFormatting.formatDegree(state.qiblaAngleDegrees, useArabicDigits),
                    subtitle = "نحو الكعبة",
                    modifier = Modifier.weight(1f)
                )
                QiblaStatCard(
                    title = "المسافة",
                    value = ArabicFormatting.formatDistanceKm(state.distanceToKaabaKm, useArabicDigits),
                    subtitle = "إلى مكة",
                    modifier = Modifier.weight(1f)
                )
            }

            // Live Magnetometer & Accelerometer Status Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qibla_sensors_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "حالة مستشعرات البوصلة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val accelLabel = if (reading.hasAccelerometer) "متصل" else "غير متوفر"
                    val magnetLabel = if (reading.hasMagnetometer) "متصل" else "غير متوفر"
                    val fieldText = if (reading.magneticFieldMicroTesla > 0f) {
                        ArabicFormatting.localizeDigits(
                            " • شدة المجال: ${reading.magneticFieldMicroTesla.toInt()} µT",
                            useArabicDigits
                        )
                    } else {
                        ""
                    }

                    Text(
                        text = "المغناطيسية (Magnetometer): $magnetLabel$fieldText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "التسارع (Accelerometer): $accelLabel • ${if (isPhoneLevel) "الهاتف متزن أفقياً ✓" else "يرجى إمساك الهاتف بشكل أفقي مستوٍ"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!reading.isSensorAvailable || reading.accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (!reading.isSensorAvailable) {
                                    "لا تتوفر حساسات المغناطيسية والتسارع على هذا الجهاز؛ يمكنك الاسترشاد بزاوية القبلة الدقيقة (${ArabicFormatting.formatDegree(state.qiblaAngleDegrees, useArabicDigits)} من الشمال الحقيقي)."
                                } else {
                                    "دقة الحساس المغناطيسي منخفضة؛ حرّك الهاتف على شكل الرقم 8 بعيداً عن الأجسام المعدنية."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaStatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
