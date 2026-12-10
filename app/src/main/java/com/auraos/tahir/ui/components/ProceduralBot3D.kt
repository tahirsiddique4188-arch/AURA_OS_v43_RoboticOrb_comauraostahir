package com.auraos.tahir.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

data class BotVisualPalette(
    val accent: Color,
    val accentGlow: Color,
    val shellTint: Color
)

fun botPaletteFor(agentId: String): BotVisualPalette = when (agentId) {
    "ui_navigator" -> BotVisualPalette(Color(0xFF06B6D4), Color(0xFF67E8F9), Color(0xFFE0F7FA))
    "comms_agent" -> BotVisualPalette(Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFFE6FAF3))
    "pc_commander" -> BotVisualPalette(Color(0xFF6366F1), Color(0xFFA5B4FC), Color(0xFFECEEFF))
    "vision_sense" -> BotVisualPalette(Color(0xFF3B82F6), Color(0xFF93C5FD), Color(0xFFE8F2FF))
    "web_research" -> BotVisualPalette(Color(0xFFF59E0B), Color(0xFFFCD34D), Color(0xFFFFF8E6))
    "file_media" -> BotVisualPalette(Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFFFDECF5))
    "scheduler" -> BotVisualPalette(Color(0xFF8B5CF6), Color(0xFFC4B5FD), Color(0xFFF3EEFF))
    "system_guard" -> BotVisualPalette(Color(0xFF14B8A6), Color(0xFF5EEAD4), Color(0xFFE6FBF8))
    else -> BotVisualPalette(Color(0xFF6366F1), Color(0xFF67E8F9), Color(0xFFEEF2FF))
}

/**
 * 100% Pure Kotlin + Jetpack Compose 3D-shaded procedural robot.
 * Zero PNG assets. All geometry scales proportionally to Canvas size so it renders
 * large, crisp, and sharp on every Android screen density.
 */
@Composable
fun ProceduralBot3D(
    agentId: String,
    isActive: Boolean,
    animPhase: Float,
    modifier: Modifier = Modifier,
    phaseOffset: Float = 0f,
    showWalkingLegs: Boolean = true
) {
    val palette = botPaletteFor(agentId)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val unit = min(w, h)
        if (unit <= 1f) return@Canvas

        val t = animPhase + phaseOffset
        val bob = sin(t * 1.4f) * (unit * 0.042f)
        val stride = sin(t * 2.2f)
        val lookX = cos(t * 0.8f) * (unit * 0.025f)

        // Smooth natural eye blink once per cycle
        val blinkWave = sin(t * 0.5f)
        val eyeHeightFactor = if (blinkWave > 0.94f) 0.16f else 1f

        val cx = w * 0.5f
        val bodyRadius = unit * 0.31f
        val bodyCy = h * 0.48f + bob

        // 1. Soft 3D Ground Contact Shadow
        val shadowScale = 1f - (bob / (unit * 0.25f))
        val shadowW = bodyRadius * 1.45f * shadowScale
        val shadowH = bodyRadius * 0.34f * shadowScale
        val shadowCy = h * 0.90f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x401E293B), Color(0x141E293B), Color.Transparent),
                center = Offset(cx, shadowCy),
                radius = shadowW * 0.65f
            ),
            topLeft = Offset(cx - shadowW * 0.5f, shadowCy - shadowH * 0.5f),
            size = Size(shadowW, shadowH)
        )

        // 2. Active Aura Halo behind body
        if (isActive) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accentGlow.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx, bodyCy),
                    radius = bodyRadius * 1.65f
                ),
                radius = bodyRadius * 1.65f,
                center = Offset(cx, bodyCy)
            )
        }

        // 3. Animated 3D Hover Legs / Feet
        if (showWalkingLegs) {
            val footW = bodyRadius * 0.42f
            val footH = bodyRadius * 0.28f
            val leftFootY = bodyCy + bodyRadius * 0.92f + stride * (unit * 0.03f)
            val rightFootY = bodyCy + bodyRadius * 0.92f - stride * (unit * 0.03f)
            val leftFootX = cx - bodyRadius * 0.38f
            val rightFootX = cx + bodyRadius * 0.38f

            // Thruster glow under active feet
            val glowAlpha = if (isActive) 0.72f else 0.35f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(palette.accentGlow.copy(alpha = glowAlpha), Color.Transparent),
                    center = Offset(leftFootX, leftFootY + footH * 0.45f),
                    radius = footW * 0.7f
                ),
                radius = footW * 0.7f,
                center = Offset(leftFootX, leftFootY + footH * 0.45f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(palette.accentGlow.copy(alpha = glowAlpha), Color.Transparent),
                    center = Offset(rightFootX, rightFootY + footH * 0.45f),
                    radius = footW * 0.7f
                ),
                radius = footW * 0.7f,
                center = Offset(rightFootX, rightFootY + footH * 0.45f)
            )

            // Left & Right 3D Metallic Capsule Feet
            listOf(Offset(leftFootX, leftFootY), Offset(rightFootX, rightFootY)).forEach { fCenter ->
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF64748B)),
                        startY = fCenter.y - footH * 0.5f,
                        endY = fCenter.y + footH * 0.5f
                    ),
                    topLeft = Offset(fCenter.x - footW * 0.5f, fCenter.y - footH * 0.5f),
                    size = Size(footW, footH),
                    cornerRadius = CornerRadius(footH * 0.5f, footH * 0.5f)
                )
            }
        }

        // 4. Side 3D Ear-Pods / Shoulder Boosters
        val podW = bodyRadius * 0.24f
        val podH = bodyRadius * 0.52f
        val leftPodX = cx - bodyRadius * 1.03f
        val rightPodX = cx + bodyRadius * 0.79f
        val podY = bodyCy - podH * 0.5f
        listOf(leftPodX, rightPodX).forEach { px ->
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(palette.accentGlow, palette.accent, Color(0xFF1E293B)),
                    startY = podY,
                    endY = podY + podH
                ),
                topLeft = Offset(px, podY),
                size = Size(podW, podH),
                cornerRadius = CornerRadius(podW * 0.5f, podW * 0.5f)
            )
        }

        // 5. Top 3D Antenna + Pulsing Beacon Tip
        val antBase = Offset(cx, bodyCy - bodyRadius * 0.94f)
        val antTip = Offset(cx + lookX * 0.5f, bodyCy - bodyRadius * 1.32f)
        drawLine(
            color = Color(0xFF94A3B8),
            start = antBase,
            end = antTip,
            strokeWidth = (unit * 0.032f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color.White, palette.accentGlow, palette.accent),
                center = Offset(antTip.x - unit * 0.015f, antTip.y - unit * 0.015f),
                radius = unit * 0.09f
            ),
            radius = unit * (if (isActive) 0.068f else 0.055f),
            center = antTip
        )

        // 6. Main 3D Glossy Spherical Pearl Shell
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color.White,
                    0.35f to palette.shellTint,
                    0.78f to Color(0xFFC8D6EA),
                    1.0f to Color(0xFF7A8BA8)
                ),
                center = Offset(cx - bodyRadius * 0.30f, bodyCy - bodyRadius * 0.34f),
                radius = bodyRadius * 1.38f
            ),
            radius = bodyRadius,
            center = Offset(cx, bodyCy)
        )

        // Subtle colored metallic rim stroke
        drawCircle(
            color = palette.accent.copy(alpha = if (isActive) 0.65f else 0.32f),
            radius = bodyRadius,
            center = Offset(cx, bodyCy),
            style = Stroke(width = (unit * 0.025f).coerceAtLeast(1.2f))
        )

        // Top-left glossy specular glass highlight
        drawOval(
            brush = Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.05f)),
                startY = bodyCy - bodyRadius * 0.86f,
                endY = bodyCy - bodyRadius * 0.36f
            ),
            topLeft = Offset(cx - bodyRadius * 0.54f, bodyCy - bodyRadius * 0.82f),
            size = Size(bodyRadius * 0.72f, bodyRadius * 0.34f)
        )

        // 7. Curved Dark Obsidian Glass Face Visor
        val visorW = bodyRadius * 1.46f
        val visorH = bodyRadius * 0.74f
        val visorLeft = cx - visorW * 0.5f + lookX * 0.4f
        val visorTop = bodyCy - visorH * 0.42f
        val visorCorner = visorH * 0.48f

        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0B1120), Color(0xFF172554), Color(0xFF0F172A)),
                startY = visorTop,
                endY = visorTop + visorH
            ),
            topLeft = Offset(visorLeft, visorTop),
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(visorCorner, visorCorner)
        )
        drawRoundRect(
            color = palette.accentGlow.copy(alpha = 0.48f),
            topLeft = Offset(visorLeft, visorTop),
            size = Size(visorW, visorH),
            cornerRadius = CornerRadius(visorCorner, visorCorner),
            style = Stroke(width = (unit * 0.018f).coerceAtLeast(1f))
        )

        // 8. Glowing Blinking Neon LED Eyes inside Visor
        val eyeW = visorW * 0.19f
        val eyeH = (visorH * 0.38f * eyeHeightFactor).coerceAtLeast(unit * 0.022f)
        val eyeCy = visorTop + visorH * 0.48f
        val leftEyeCx = visorLeft + visorW * 0.32f + lookX * 0.5f
        val rightEyeCx = visorLeft + visorW * 0.68f + lookX * 0.5f

        listOf(leftEyeCx, rightEyeCx).forEach { ecx ->
            // Outer neon bloom
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(palette.accentGlow.copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(ecx, eyeCy),
                    radius = eyeW * 1.15f
                ),
                radius = eyeW * 1.15f,
                center = Offset(ecx, eyeCy)
            )
            // Bright LED pill eye
            drawRoundRect(
                color = palette.accentGlow,
                topLeft = Offset(ecx - eyeW * 0.5f, eyeCy - eyeH * 0.5f),
                size = Size(eyeW, eyeH),
                cornerRadius = CornerRadius(eyeW * 0.5f, eyeW * 0.5f)
            )
            // Crisp white hot core
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(ecx - eyeW * 0.28f, eyeCy - eyeH * 0.28f),
                size = Size(eyeW * 0.56f, eyeH * 0.56f),
                cornerRadius = CornerRadius(eyeW * 0.3f, eyeW * 0.3f)
            )
        }
    }
}
