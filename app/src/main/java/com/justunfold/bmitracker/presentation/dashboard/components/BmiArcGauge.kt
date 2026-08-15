package com.justunfold.bmitracker.presentation.dashboard.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.justunfold.bmitracker.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BmiArcGauge(
    bmiValue: Double,
    categoryName: String,
    categoryColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedBmi = remember { Animatable(0f) }

    LaunchedEffect(bmiValue) {
        animatedBmi.animateTo(
            targetValue = bmiValue.toFloat().coerceIn(10f, 45f),
            animationSpec = tween(durationMillis = 1000)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val strokeWidth = 20.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

            // 1. Background Track Arc (260 degrees total sweep)
            drawArc(
                color = Color(0xFFE2E8F0),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 2. Color-Coded Health Range Segments
            // Blue Arc: Underweight (< 18.5)
            drawArc(
                color = BmiUnderweight,
                startAngle = 140f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )
            // Green Arc: Normal (18.5 - 24.9)
            drawArc(
                color = BmiNormal,
                startAngle = 200f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )
            // Orange Arc: Overweight (25.0 - 29.9)
            drawArc(
                color = BmiOverweight,
                startAngle = 270f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )
            // Red Arc: Obese (>= 30.0)
            drawArc(
                color = BmiObeseII,
                startAngle = 330f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 3. Pointer Pin Marker Calculation
            val normalizedProgress = ((animatedBmi.value - 10f) / 35f).coerceIn(0f, 1f)
            val needleAngleRad = Math.toRadians((140f + (normalizedProgress * 260f)).toDouble())
            val radius = (size.width - strokeWidth) / 2
            val center = Offset(size.width / 2, size.height / 2)

            val indicatorPos = Offset(
                x = (center.x + radius * cos(needleAngleRad)).toFloat(),
                y = (center.y + radius * sin(needleAngleRad)).toFloat()
            )

            // Outer white ring
            drawCircle(
                color = Color.White,
                radius = 11.dp.toPx(),
                center = indicatorPos
            )
            // Inner category-colored indicator
            drawCircle(
                color = categoryColor,
                radius = 7.dp.toPx(),
                center = indicatorPos
            )
        }

        // Center BMI Readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 20.dp)
        ) {
            Text(
                text = String.format("%.1f", animatedBmi.value),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "BMI (kg/m²)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = categoryColor.copy(alpha = 0.15f),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.labelLarge,
                    color = categoryColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
        }
    }
}
