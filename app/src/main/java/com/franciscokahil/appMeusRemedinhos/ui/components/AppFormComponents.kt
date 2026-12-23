package com.franciscokahil.appMeusRemedinhos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object AppShapes {
    val Card = RoundedCornerShape(16.dp)
    val ExpandedCard = RoundedCornerShape(20.dp)
    val FormSection = RoundedCornerShape(14.dp)
    val Input = RoundedCornerShape(12.dp)
    val Button = RoundedCornerShape(12.dp)
    val IconBadge = RoundedCornerShape(12.dp)
    val EditableChip = RoundedCornerShape(10.dp)
    val CompactChip = RoundedCornerShape(8.dp)
    val CheckBox = RoundedCornerShape(10.dp)
}

@Composable
fun appCardTakenContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceVariant
        .copy(alpha = 0.45f)
        .compositeOver(MaterialTheme.colorScheme.surface)

@Composable
fun appCardLowStockContainerColor(): Color =
    MaterialTheme.colorScheme.errorContainer
        .copy(alpha = 0.35f)
        .compositeOver(MaterialTheme.colorScheme.surface)

@Composable
fun appFormSectionContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceVariant
        .copy(alpha = 0.35f)
        .compositeOver(MaterialTheme.colorScheme.surface)

@Composable
fun appCardHeaderContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceVariant
        .copy(alpha = 0.35f)
        .compositeOver(MaterialTheme.colorScheme.surface)

@Composable
fun AppFieldLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun AppFormSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.FormSection,
        color = appFormSectionContainerColor(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun AppOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    supportingText: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    shape: Shape = AppShapes.Input,
    interactionSource: MutableInteractionSource? = null,
) {
    val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteractionSource.collectIsFocusedAsState()

    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (isFocused || isError) 1.5.dp else 1.dp

    val mergedTextStyle = textStyle.merge(
        TextStyle(
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            },
        ),
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = mergedTextStyle,
        cursorBrush = SolidColor(
            if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        interactionSource = resolvedInteractionSource,
        decorationBox = { innerTextField ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(width = borderWidth, color = borderColor, shape = shape)
                        .padding(
                            start = if (leadingIcon != null) 8.dp else 12.dp,
                            end = if (trailingIcon != null) 8.dp else 12.dp,
                            top = 8.dp,
                            bottom = 8.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingIcon != null) {
                        Box(
                            modifier = Modifier.padding(end = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            leadingIcon()
                        }
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty() && placeholder != null) {
                            CompositionLocalProvider(
                                LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
                                LocalTextStyle provides textStyle,
                            ) {
                                placeholder()
                            }
                        }
                        innerTextField()
                    }
                    if (trailingIcon != null) {
                        Box(
                            modifier = Modifier.padding(start = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            trailingIcon()
                        }
                    }
                }
                if (supportingText != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = 4.dp),
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides if (isError) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            LocalTextStyle provides MaterialTheme.typography.bodySmall,
                        ) {
                            supportingText()
                        }
                    }
                }
            }
        },
    )
}

@Composable
fun AppDeleteIcon(
    modifier: Modifier = Modifier,
    size: Dp = 21.dp,
    strokeColor: Color = MaterialTheme.colorScheme.error,
    fillColor: Color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
) {
    Canvas(modifier = modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val sw = 1.65f * sx

        val bodyPath = Path().apply {
            moveTo(6.3f * sx, 6.5f * sy)
            lineTo(7.25f * sx, 18.6f * sy)
            cubicTo(7.35f * sx, 19.95f * sy, 8.45f * sx, 21f * sy, 9.8f * sx, 21f * sy)
            lineTo(14.2f * sx, 21f * sy)
            cubicTo(15.55f * sx, 21f * sy, 16.65f * sx, 19.95f * sy, 16.75f * sx, 18.6f * sy)
            lineTo(17.7f * sx, 6.5f * sy)
            close()
        }
        drawPath(path = bodyPath, color = fillColor)
        drawPath(
            path = bodyPath,
            color = strokeColor,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val handlePath = Path().apply {
            moveTo(9.2f * sx, 6.3f * sy)
            lineTo(9.2f * sx, 4.5f * sy)
            cubicTo(9.2f * sx, 3.65f * sy, 9.85f * sx, 3f * sy, 10.7f * sx, 3f * sy)
            lineTo(13.3f * sx, 3f * sy)
            cubicTo(14.15f * sx, 3f * sy, 14.8f * sx, 3.65f * sy, 14.8f * sx, 4.5f * sy)
            lineTo(14.8f * sx, 6.3f * sy)
        }
        drawPath(
            path = handlePath,
            color = strokeColor,
            style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        drawLine(
            color = strokeColor,
            start = Offset(4.2f * sx, 6.5f * sy),
            end = Offset(19.8f * sx, 6.5f * sy),
            strokeWidth = sw,
            cap = StrokeCap.Round,
        )

        val ribStroke = 1.45f * sx
        val ribColor = strokeColor.copy(alpha = 0.75f)
        drawLine(
            color = ribColor,
            start = Offset(10.1f * sx, 10.2f * sy),
            end = Offset(10.4f * sx, 17.2f * sy),
            strokeWidth = ribStroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = ribColor,
            start = Offset(13.9f * sx, 10.2f * sy),
            end = Offset(13.6f * sx, 17.2f * sy),
            strokeWidth = ribStroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun AppDeleteIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val containerColor = MaterialTheme.colorScheme.error
        .copy(alpha = 0.12f)
        .compositeOver(MaterialTheme.colorScheme.surface)

    Surface(
        onClick = onClick,
        shape = AppShapes.Button,
        color = containerColor,
        modifier = modifier
            .size(40.dp)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            AppDeleteIcon(size = 21.dp)
        }
    }
}
