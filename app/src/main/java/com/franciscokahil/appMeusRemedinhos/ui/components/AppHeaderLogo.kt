package com.franciscokahil.appMeusRemedinhos.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.franciscokahil.appMeusRemedinhos.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SQRT_HALF = 0.70710678f

@Composable
fun PillClockEmblem(
    size: Dp,
    tint: Color,
    capsuleFill: Color,
    clockFaceFill: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension / 48f
        val r = 13.0f * s
        val c1 = Offset(30.2f * s, 17.8f * s)
        val c2 = Offset(17.8f * s, 30.2f * s)
        val d = r * SQRT_HALF

        val capsule = Path().apply {
            moveTo(c1.x - d, c1.y - d)
            arcTo(
                rect = Rect(c1.x - r, c1.y - r, c1.x + r, c1.y + r),
                startAngleDegrees = 225f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false,
            )
            lineTo(c2.x + d, c2.y + d)
            arcTo(
                rect = Rect(c2.x - r, c2.y - r, c2.x + r, c2.y + r),
                startAngleDegrees = 45f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false,
            )
            close()
        }

        drawPath(path = capsule, color = capsuleFill)
        drawPath(
            path = capsule,
            color = tint,
            style = Stroke(width = 2.4f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val clockR = 10.2f * s
        drawCircle(color = clockFaceFill, radius = clockR, center = c1)
        drawCircle(
            color = tint,
            radius = clockR,
            center = c1,
            style = Stroke(width = 2.1f * s),
        )

        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val isCardinal = i % 3 == 0
            val innerR = (if (isCardinal) 7.1f else 7.8f) * s
            val outerR = 8.7f * s
            drawLine(
                color = tint,
                start = Offset(
                    c1.x + (innerR * cos(angle)).toFloat(),
                    c1.y + (innerR * sin(angle)).toFloat(),
                ),
                end = Offset(
                    c1.x + (outerR * cos(angle)).toFloat(),
                    c1.y + (outerR * sin(angle)).toFloat(),
                ),
                strokeWidth = (if (isCardinal) 1.35f else 1.0f) * s,
                cap = StrokeCap.Round,
            )
        }

        drawLine(
            color = tint,
            start = c1,
            end = Offset(c1.x, c1.y - 4.7f * s),
            strokeWidth = 1.9f * s,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = c1,
            end = Offset(c1.x + 5.1f * s, c1.y),
            strokeWidth = 1.9f * s,
            cap = StrokeCap.Round,
        )
        drawCircle(color = tint, radius = 1.4f * s, center = c1)

        val sheenR = 8.6f * s
        val lineLen = 6.2f * s
        val sheenPath = Path().apply {
            arcTo(
                rect = Rect(c2.x - sheenR, c2.y - sheenR, c2.x + sheenR, c2.y + sheenR),
                startAngleDegrees = 115f,
                sweepAngleDegrees = -70f,
                forceMoveTo = true,
            )
            lineTo(
                c2.x + (sheenR + lineLen) * SQRT_HALF,
                c2.y + (sheenR - lineLen) * SQRT_HALF,
            )
        }
        drawPath(
            path = sheenPath,
            color = tint.copy(alpha = 0.8f),
            style = Stroke(width = 1.75f * s, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun AppHeaderLogo(
    modifier: Modifier = Modifier,
    height: Dp = 30.dp,
) {
    val primary = MaterialTheme.colorScheme.primary
    val capsuleFill = MaterialTheme.colorScheme.primaryContainer
        .copy(alpha = 0.55f)
        .compositeOver(MaterialTheme.colorScheme.surface)
    val clockFaceFill = MaterialTheme.colorScheme.surface
    val appName = stringResource(R.string.app_name)
    val wordmarkPainter = painterResource(id = R.drawable.med_logo_wordmark)
    val intrinsicSize = wordmarkPainter.intrinsicSize
    val wordmarkAspect = if (
        intrinsicSize.width.isFinite() &&
        intrinsicSize.height.isFinite() &&
        intrinsicSize.height > 0f
    ) {
        intrinsicSize.width / intrinsicSize.height
    } else {
        3.03f
    }
    val spacingFraction = 0.2f
    val totalAspect = 1f + spacingFraction + wordmarkAspect

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = appName
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val effectiveHeight = minOf(height, maxWidth / totalAspect)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(effectiveHeight * spacingFraction),
        ) {
            PillClockEmblem(
                size = effectiveHeight,
                tint = primary,
                capsuleFill = capsuleFill,
                clockFaceFill = clockFaceFill,
            )
            Image(
                painter = wordmarkPainter,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterStart,
                colorFilter = ColorFilter.tint(primary),
                modifier = Modifier
                    .height(effectiveHeight)
                    .width(effectiveHeight * wordmarkAspect),
            )
        }
    }
}
