package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

val ApexGold = Color(0xFFFBAF3C)
val ApexDarkBg = Color(0xFF070709)

@Composable
fun SplashScreen(
    onLaunch: () -> Unit
) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Run entry animations
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
        // Delay 1.8 seconds then automatically launch
        delay(1800)
        onLaunch()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF261A05),
                        ApexDarkBg,
                        ApexDarkBg
                    ),
                    center = Offset.Unspecified,
                    radius = 1200f
                )
            )
            .clickable { onLaunch() }
            .testTag("launching_interface_splash"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(24.dp)
                .scale(scale.value)
                .alpha(alpha.value)
        ) {
            // Apex Logo Graphic Card
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                ApexLogoGraphic(modifier = Modifier.fillMaxSize())
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Brand Title
            Text(
                text = "APEX",
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ApexGold,
                letterSpacing = 6.sp,
                modifier = Modifier.testTag("splash_title")
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "CAREER & SKILL ACCELERATION",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFD4D4D8),
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Launch Action Button
            Button(
                onClick = onLaunch,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ApexGold,
                    contentColor = Color.Black
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .height(52.dp)
                    .widthIn(min = 220.dp)
                    .testTag("launch_app_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "ENTER LAUNCHPAD",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Enter",
                        tint = Color.Black,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ApexLogoGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)
        val radius = w / 2f - 4f

        // Outer Pitch Black Circle
        drawCircle(
            color = Color(0xFF070707),
            radius = radius,
            center = center
        )

        // Thin Outer Golden Circular Line
        drawCircle(
            color = ApexGold,
            radius = radius,
            center = center,
            style = Stroke(width = 3f)
        )

        // Center APEX Chevron / Arrowhead Shape
        val arrowPath = Path().apply {
            val topX = center.x
            val topY = center.y - radius * 0.45f

            val rightOuterX = center.x + radius * 0.52f
            val rightOuterY = center.y + radius * 0.15f

            val rightInnerX = center.x + radius * 0.22f
            val rightInnerY = center.y + radius * 0.15f

            val innerPeakX = center.x
            val innerPeakY = center.y - radius * 0.10f

            val leftInnerX = center.x - radius * 0.22f
            val leftInnerY = center.y + radius * 0.15f

            val leftOuterX = center.x - radius * 0.52f
            val leftOuterY = center.y + radius * 0.15f

            moveTo(topX, topY)
            lineTo(rightOuterX, rightOuterY)
            lineTo(rightInnerX, rightInnerY)
            lineTo(innerPeakX, innerPeakY)
            lineTo(leftInnerX, leftInnerY)
            lineTo(leftOuterX, leftOuterY)
            close()
        }

        drawPath(
            path = arrowPath,
            color = ApexGold
        )

        // Wordmark "APEX" Bar Underneath
        val textY = center.y + radius * 0.48f
        val textWidth = radius * 0.95f
        val textHeight = radius * 0.26f

        // Render 'A', 'P', 'E', 'X' Letter Vector Paths
        drawApexWordmark(
            center = Offset(center.x, textY),
            width = textWidth,
            height = textHeight,
            color = ApexGold
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawApexWordmark(
    center: Offset,
    width: Float,
    height: Float,
    color: Color
) {
    val startX = center.x - width / 2f
    val letterSpacing = width / 4.2f

    // Letter 'A'
    val pathA = Path().apply {
        val x0 = startX
        val yTop = center.y - height / 2f
        val yBot = center.y + height / 2f

        moveTo(x0, yBot)
        lineTo(x0 + letterSpacing * 0.35f, yTop)
        lineTo(x0 + letterSpacing * 0.65f, yTop)
        lineTo(x0 + letterSpacing, yBot)
        lineTo(x0 + letterSpacing * 0.78f, yBot)
        lineTo(x0 + letterSpacing * 0.68f, yBot - height * 0.3f)
        lineTo(x0 + letterSpacing * 0.32f, yBot - height * 0.3f)
        lineTo(x0 + letterSpacing * 0.22f, yBot)
        close()

        moveTo(x0 + letterSpacing * 0.38f, yTop + height * 0.4f)
        lineTo(x0 + letterSpacing * 0.62f, yTop + height * 0.4f)
        lineTo(x0 + letterSpacing * 0.5f, yTop + height * 0.15f)
        close()
    }
    drawPath(pathA, color = color)

    // Letter 'P'
    val xP = startX + letterSpacing * 1.15f
    val pathP = Path().apply {
        val yTop = center.y - height / 2f
        val yBot = center.y + height / 2f
        val yMid = center.y

        moveTo(xP, yBot)
        lineTo(xP, yTop)
        lineTo(xP + letterSpacing * 0.65f, yTop)
        quadraticTo(xP + letterSpacing * 0.9f, yTop, xP + letterSpacing * 0.9f, yTop + height * 0.25f)
        quadraticTo(xP + letterSpacing * 0.9f, yMid, xP + letterSpacing * 0.65f, yMid)
        lineTo(xP + letterSpacing * 0.28f, yMid)
        lineTo(xP + letterSpacing * 0.28f, yBot)
        close()

        moveTo(xP + letterSpacing * 0.28f, yTop + height * 0.15f)
        lineTo(xP + letterSpacing * 0.6f, yTop + height * 0.15f)
        quadraticTo(xP + letterSpacing * 0.7f, yTop + height * 0.15f, xP + letterSpacing * 0.7f, yTop + height * 0.28f)
        quadraticTo(xP + letterSpacing * 0.7f, yMid - height * 0.12f, xP + letterSpacing * 0.6f, yMid - height * 0.12f)
        lineTo(xP + letterSpacing * 0.28f, yMid - height * 0.12f)
        close()
    }
    drawPath(pathP, color = color)

    // Letter 'E'
    val xE = startX + letterSpacing * 2.25f
    val pathE = Path().apply {
        val yTop = center.y - height / 2f
        val yBot = center.y + height / 2f
        val yMid = center.y

        moveTo(xE, yBot)
        lineTo(xE, yTop)
        lineTo(xE + letterSpacing * 0.8f, yTop)
        lineTo(xE + letterSpacing * 0.8f, yTop + height * 0.18f)
        lineTo(xE + letterSpacing * 0.28f, yTop + height * 0.18f)
        lineTo(xE + letterSpacing * 0.28f, yMid - height * 0.09f)
        lineTo(xE + letterSpacing * 0.72f, yMid - height * 0.09f)
        lineTo(xE + letterSpacing * 0.72f, yMid + height * 0.09f)
        lineTo(xE + letterSpacing * 0.28f, yMid + height * 0.09f)
        lineTo(xE + letterSpacing * 0.28f, yBot - height * 0.18f)
        lineTo(xE + letterSpacing * 0.85f, yBot - height * 0.18f)
        lineTo(xE + letterSpacing * 0.85f, yBot)
        close()
    }
    drawPath(pathE, color = color)

    // Letter 'X'
    val xX = startX + letterSpacing * 3.3f
    val pathX = Path().apply {
        val yTop = center.y - height / 2f
        val yBot = center.y + height / 2f

        moveTo(xX, yBot)
        lineTo(xX + letterSpacing * 0.38f, center.y)
        lineTo(xX, yTop)
        lineTo(xX + letterSpacing * 0.3f, yTop)
        lineTo(xX + letterSpacing * 0.52f, center.y - height * 0.18f)
        lineTo(xX + letterSpacing * 0.74f, yTop)
        lineTo(xX + letterSpacing * 1.04f, yTop)
        lineTo(xX + letterSpacing * 0.66f, center.y)
        lineTo(xX + letterSpacing * 1.08f, yBot)
        lineTo(xX + letterSpacing * 0.76f, yBot)
        lineTo(xX + letterSpacing * 0.52f, center.y + height * 0.18f)
        lineTo(xX + letterSpacing * 0.28f, yBot)
        close()
    }
    drawPath(pathX, color = color)
}
