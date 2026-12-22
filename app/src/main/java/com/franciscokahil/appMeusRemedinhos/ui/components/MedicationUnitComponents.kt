package com.franciscokahil.appMeusRemedinhos.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.franciscokahil.appMeusRemedinhos.data.local.MedicationUnit
import com.franciscokahil.appMeusRemedinhos.ui.theme.MeusRemedinhosTheme

@Composable
fun MedicationUnitIcon(
    unit: MedicationUnit,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(id = unit.iconRes),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
    )
}

@Composable
fun MedicationDosageLabel(
    name: String,
    dosageValue: String,
    dosageUnit: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    iconSize: Dp = 16.dp,
    maxLines: Int = 1,
) {
    val resolvedUnit = MedicationUnit.fromStoredValue(dosageUnit)
    val trimmedValue = dosageValue.trim()

    if (resolvedUnit != null) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (trimmedValue.isNotEmpty()) {
                Text(
                    text = trimmedValue,
                    style = textStyle,
                    color = color,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            MedicationUnitIcon(
                unit = resolvedUnit,
                size = iconSize,
            )
            Text(
                text = name,
                style = textStyle,
                color = color,
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Text(
            text = MedicationUnit.formatDisplayName(name, trimmedValue, dosageUnit),
            modifier = modifier,
            style = textStyle,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun MedicationUnitPlaceholder(
    modifier: Modifier = Modifier,
    units: List<MedicationUnit> = MedicationUnit.PLACEHOLDER_UNITS,
    iconSize: Dp = 15.dp,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        units.forEachIndexed { index, unit ->
            MedicationUnitIcon(
                unit = unit,
                size = iconSize,
            )
            Text(
                text = if (index < units.lastIndex) ", " else ", …",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@CombinedPreviews
@Composable
fun MedicationUnitsGalleryPreview() {
    MedicationUnitsGalleryContent(darkTheme = false)
}

@androidx.compose.ui.tooling.preview.Preview(name = "Dark", showBackground = true)
@Composable
fun MedicationUnitsGalleryDarkPreview() {
    MedicationUnitsGalleryContent(darkTheme = true)
}

@Composable
private fun MedicationUnitsGalleryContent(darkTheme: Boolean) {
    MeusRemedinhosTheme(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Unidades (${MedicationUnit.DEFAULT_UNITS.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                MedicationUnit.DEFAULT_UNITS.chunked(3).forEach { rowUnits ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowUnits.forEach { unit ->
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    MedicationUnitIcon(unit = unit, size = 20.dp)
                                    Text(
                                        text = stringResource(unit.labelRes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        repeat(3 - rowUnits.size) {
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
