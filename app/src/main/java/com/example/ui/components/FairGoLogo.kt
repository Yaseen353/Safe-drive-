package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoSlate

/**
 * Original FairGo Brand Logo: stylized letter "F" shaped like a curving road/shield
 * in Vibrant Mint Teal (#00BFA6) paired with crisp Midnight Slate (#1E293B) wordmark.
 */
@Composable
fun FairGoShieldMark(
    size: Dp = 32.dp,
    tint: Color = FairGoMint,
    surfaceColor: Color = FairGoSlate,
    showBadgeBackground: Boolean = true,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        if (showBadgeBackground) {
            val bgShield = Path().apply {
                moveTo(w * 0.50f, h * 0.04f)
                lineTo(w * 0.90f, h * 0.18f)
                quadraticTo(w * 0.90f, h * 0.64f, w * 0.50f, h * 0.96f)
                quadraticTo(w * 0.10f, h * 0.64f, w * 0.10f, h * 0.18f)
                close()
            }
            drawPath(path = bgShield, color = surfaceColor)
        }

        // Stylized "F" sweeping road path inside shield
        val roadSpine = Path().apply {
            moveTo(w * 0.34f, h * 0.75f)
            cubicTo(
                w * 0.34f, h * 0.50f,
                w * 0.40f, h * 0.32f,
                w * 0.69f, h * 0.28f
            )
        }
        drawPath(
            path = roadSpine,
            color = tint,
            style = Stroke(
                width = w * 0.12f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Middle crossbar of "F" shaped like a lane dash
        drawLine(
            color = tint,
            start = Offset(w * 0.37f, h * 0.53f),
            end = Offset(w * 0.64f, h * 0.53f),
            strokeWidth = w * 0.105f,
            cap = StrokeCap.Round
        )

        // Inner road stripe highlight (subtle safety lane cue)
        val laneAccent = Path().apply {
            moveTo(w * 0.24f, h * 0.52f)
            quadraticTo(w * 0.26f, h * 0.26f, w * 0.50f, h * 0.19f)
        }
        drawPath(
            path = laneAccent,
            color = tint.copy(alpha = 0.45f),
            style = Stroke(
                width = w * 0.045f,
                cap = StrokeCap.Round
            )
        )
    }
}

@Composable
fun FairGoLogo(
    markSize: Dp = 34.dp,
    fontSize: TextUnit = 22.sp,
    darkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val fairColor = if (darkSurface) Color.White else FairGoSlate
    val goColor = FairGoMint
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FairGoShieldMark(
            size = markSize,
            tint = FairGoMint,
            surfaceColor = if (darkSurface) Color.White.copy(alpha = 0.14f) else FairGoSlate,
            showBadgeBackground = true
        )
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = fairColor,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                ) {
                    append("Fair")
                }
                withStyle(
                    SpanStyle(
                        color = goColor,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )
                ) {
                    append("Go")
                }
            },
            fontSize = fontSize
        )
    }
}
