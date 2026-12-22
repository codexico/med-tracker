package com.franciscokahil.appMeusRemedinhos.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.franciscokahil.appMeusRemedinhos.R
import com.franciscokahil.appMeusRemedinhos.data.local.EventEntity
import com.franciscokahil.appMeusRemedinhos.data.local.EventType
import com.franciscokahil.appMeusRemedinhos.data.local.EventMedicationEntity
import com.franciscokahil.appMeusRemedinhos.data.local.EventWithMedications
import com.franciscokahil.appMeusRemedinhos.data.local.Medication
import com.franciscokahil.appMeusRemedinhos.data.local.MedicationUnit
import com.franciscokahil.appMeusRemedinhos.data.local.MedicationWithDosage
import com.franciscokahil.appMeusRemedinhos.ui.components.CombinedPreviews
import com.franciscokahil.appMeusRemedinhos.ui.components.M3TimePickerDialog
import com.franciscokahil.appMeusRemedinhos.ui.components.MedicationDosageLabel
import com.franciscokahil.appMeusRemedinhos.ui.components.MedicationUnitIcon
import com.franciscokahil.appMeusRemedinhos.ui.components.MedicationUnitPlaceholder
import com.franciscokahil.appMeusRemedinhos.ui.theme.MeusRemedinhosTheme
import java.util.Locale
import java.util.UUID

private sealed interface UnitSelection {
    data object None : UnitSelection
    data class Predefined(val unit: MedicationUnit) : UnitSelection
    data object Custom : UnitSelection
}

private fun restoreUnitSelection(storedUnit: String): Pair<UnitSelection, String> {
    val trimmed = storedUnit.trim()
    if (trimmed.isEmpty()) return UnitSelection.None to ""
    val resolved = MedicationUnit.fromStoredValue(trimmed)
    return if (resolved != null) {
        UnitSelection.Predefined(resolved) to ""
    } else {
        UnitSelection.Custom to trimmed
    }
}

private fun resolveDosageUnitToStore(selection: UnitSelection, customUnit: String): String =
    when (selection) {
        UnitSelection.None -> ""
        is UnitSelection.Predefined -> selection.unit.storageId
        UnitSelection.Custom -> customUnit.trim()
    }

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EventCard(
    event: EventWithMedications,
    allMedications: List<Medication>,
    isTakenToday: Boolean,
    isExpanded: Boolean,
    onExpandClick: () -> Unit,
    onSave: (EventEntity, List<Medication>) -> Unit,
    onDelete: () -> Unit,
    onToggleTaken: (Boolean) -> Unit,
    onManageStock: (EventEntity, List<Medication>, String?) -> Unit,
    modifier: Modifier = Modifier,
    highlightColor: Color = Color.Transparent,
    isNewEvent: Boolean = false,
) {
    // Local state for editing - we keep medications local so we can add them instantly
    var editTitle by remember(event.event.title, isExpanded) { mutableStateOf(event.event.title) }
    var editTime by remember(event.event.time, isExpanded) { mutableStateOf(event.event.time) }
    var editIcon by remember(event.event.icon, isExpanded) { mutableStateOf(event.event.icon) }
    
    // Convert MedicationWithDosage to a flat Medication entity with dosage for local editing
    // This is a bridge between the link table and the main medication table
    val initialMeds = remember(event.medications, isExpanded) {
        event.medications.map { medWithDosage ->
            medWithDosage.medication.copy(
                dosageValue = medWithDosage.crossRef.dosageValue,
                dosageUnit = medWithDosage.crossRef.dosageUnit,
            )
        }
    }
    var localMedications by remember(initialMeds, isExpanded) { mutableStateOf(initialMeds) }
    
    // New medication input state
    var newMedName by remember(isExpanded) { mutableStateOf("") }
    var newMedQuantity by remember(isExpanded) { mutableStateOf("") }
    var selectedUnit by remember(isExpanded) { mutableStateOf<UnitSelection>(UnitSelection.None) }
    var customUnit by remember(isExpanded) { mutableStateOf("") }
    var unitExpanded by remember { mutableStateOf(value = false) }
    var medNameError by remember { mutableStateOf(value = false) }
    var medNameExpanded by remember { mutableStateOf(false) }
    var selectedMedicationId by remember(isExpanded) { mutableStateOf<String?>(null) }
    
    // Editing medication state
    var editingMedicationIndex by remember(isExpanded) { mutableStateOf<Int?>(null) }
    
    var titleError by remember { mutableStateOf(false) }

    val timeParts = editTime.split(":")
    val initialHour = timeParts.getOrNull(0)?.toIntOrNull() ?: 12
    val initialMinute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        M3TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            onConfirm = { state ->
                editTime = String.format(Locale.getDefault(), "%02d:%02d", state.hour, state.minute)
                showTimePicker = false
            },
            initialHour = initialHour,
            initialMinute = initialMinute
        )
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text(stringResource(R.string.remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    var showMedDeleteConfirm by remember { mutableStateOf(false) }

    if (showMedDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showMedDeleteConfirm = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMedDeleteConfirm = false
                        editingMedicationIndex?.let { index ->
                            localMedications = localMedications.toMutableList().apply { removeAt(index) }
                            editingMedicationIndex = null
                            newMedName = ""
                            newMedQuantity = ""
                            selectedUnit = UnitSelection.None
                            customUnit = ""
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { showMedDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    val statusText = if (isTakenToday) stringResource(R.string.status_taken) else stringResource(R.string.status_pending)
    val cdEventIcon = stringResource(R.string.cd_event_icon)
    val cdMedList = stringResource(R.string.cd_medications_list, event.event.title)
    val cdMarkTaken = stringResource(R.string.cd_mark_taken, event.event.title)

    val medicationsCountText = stringResource(R.string.medications_count, event.medications.size)
    val expandedText = stringResource(R.string.status_expanded)
    val collapsedText = stringResource(R.string.status_collapsed)

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isExpanded) Modifier.fillMaxHeight() else Modifier)
            .animateContentSize()
            .then(
                if (!isExpanded) Modifier.border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = MaterialTheme.shapes.medium
                ) else Modifier
            )
            .clickable(
                enabled = !isExpanded,
                onClickLabel = stringResource(R.string.cd_edit_event, event.event.title)
            ) { onExpandClick() }
            .semantics(mergeDescendants = true) {
                contentDescription =
                    "${event.event.title}, ${event.event.time}, $statusText. $medicationsCountText"
                stateDescription = if (isExpanded) expandedText else collapsedText
            },
        shape = if (isExpanded) RectangleShape else MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (highlightColor != Color.Transparent) highlightColor 
                             else if (isExpanded) MaterialTheme.colorScheme.surface
                             else if (isTakenToday) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) 
                             else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (isExpanded) 0.dp else 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isExpanded) Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()) else Modifier
                )
        ) {
            // HEADER (Always visible)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isExpanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else Color.Transparent)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Icon/Emoji Box
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                shape = MaterialTheme.shapes.small
                            )
                            .semantics { contentDescription = cdEventIcon },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = if (isExpanded) editIcon else event.event.icon, fontSize = 24.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isExpanded) editTitle.ifBlank { stringResource(R.string.new_time) } else event.event.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (!isExpanded && isTakenToday) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (!isExpanded && isTakenToday) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (isExpanded) editTime else event.event.time,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (!isExpanded && isTakenToday) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                        
                        // COMPACT MEDICATION LIST (Chips) - Always visible in compact state
                        if (!isExpanded && event.medications.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { contentDescription = cdMedList },
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                event.medications.forEach { medWithDosage ->
                                    AssistChip(
                                        onClick = { },
                                        label = {
                                            MedicationDosageLabel(
                                                name = medWithDosage.medication.name,
                                                dosageValue = medWithDosage.crossRef.dosageValue,
                                                dosageUnit = medWithDosage.crossRef.dosageUnit,
                                                textStyle = MaterialTheme.typography.labelSmall,
                                                iconSize = 14.dp,
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        border = null,
                                        shape = MaterialTheme.shapes.extraSmall,
                                        modifier = Modifier.height(24.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (!isExpanded) {
                        IconButton(
                            onClick = onExpandClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("edit_event_button")
                        ) {
                            Icon(
                                Icons.Default.Edit, 
                                contentDescription = stringResource(R.string.cd_edit_event, event.event.title), 
                                modifier = Modifier.size(20.dp), 
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Checkbox(
                            checked = isTakenToday,
                            onCheckedChange = onToggleTaken,
                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("event_checkbox")
                                .semantics {
                                    contentDescription = cdMarkTaken
                                }
                        )
                    }
                }
            }

            // EXPANDED CONTENT
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(16.dp)) {
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Edit Title
                    val isOtherEvent = event.event.type == EventType.OTHER
                    if (isOtherEvent) {
                        Text(
                            text = stringResource(R.string.time_name_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        OutlinedTextField(
                            value = editTitle,
                            onValueChange = {
                                if (it.length <= 25) {
                                    editTitle = it
                                    if (it.isNotBlank()) titleError = false
                                }
                            },
                            placeholder = { Text(stringResource(R.string.time_name_placeholder)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_event_title_input"),
                            singleLine = true,
                            isError = titleError,
                            supportingText = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    if (titleError) {
                                        Text(
                                            text = stringResource(R.string.name_required_hint),
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                    Text("${editTitle.length}/25")
                                }
                            },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Edit Time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = editTime,
                            style = MaterialTheme.typography.displaySmall
                        )
                        Button(
                            onClick = { showTimePicker = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer, 
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(stringResource(R.string.edit_time))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.medications_label), 
                        style = MaterialTheme.typography.labelLarge, 
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))

                    // Med List (Full version with Chips)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("medications_flow_row"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        localMedications.forEachIndexed { index, med ->
                            val isEditingThis = editingMedicationIndex == index
                            InputChip(
                                selected = isEditingThis,
                                onClick = {
                                    editingMedicationIndex = index
                                    newMedName = med.name
                                    newMedQuantity = med.dosageValue
                                    
                                    // Robust unit detection (ID-based + legacy fallback)
                                    val (restoredSelection, restoredCustom) = restoreUnitSelection(med.dosageUnit)
                                    selectedUnit = restoredSelection
                                    customUnit = restoredCustom
                                    medNameError = false
                                },
                                label = {
                                    MedicationDosageLabel(
                                        name = med.name,
                                        dosageValue = med.dosageValue,
                                        dosageUnit = med.dosageUnit,
                                        iconSize = 16.dp,
                                    )
                                },
                                colors = InputChipDefaults.inputChipColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("medication_chip_$index")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // REFINED ADD/EDIT MED INPUT
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (editingMedicationIndex != null) stringResource(R.string.edit_item_label) else stringResource(R.string.add_item_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            // Line 1: Name with Autocomplete
                            Text(
                                text = stringResource(R.string.med_name_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            ExposedDropdownMenuBox(
                                expanded = medNameExpanded && newMedName.isNotBlank(),
                                onExpandedChange = { medNameExpanded = it },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = newMedName,
                                    onValueChange = { 
                                        if (it.length <= 30) {
                                            newMedName = it
                                            medNameExpanded = true
                                            if (it.isNotBlank()) medNameError = false
                                            
                                            // Check if it matches an existing med EXACTLY to reuse ID
                                            selectedMedicationId = allMedications.find { m -> m.name.equals(it.trim(), ignoreCase = true) }?.id
                                        }
                                    },
                                    placeholder = { Text(stringResource(R.string.med_name_placeholder)) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true)
                                        .testTag("medication_input"),
                                    singleLine = true,
                                    isError = medNameError
                                )

                                val filteredOptions = allMedications.asSequence().filter {
                                    it.name.contains(newMedName, ignoreCase = true) 
                                }.take(5).toList()

                                if (filteredOptions.isNotEmpty()) {
                                    ExposedDropdownMenu(
                                        expanded = medNameExpanded && newMedName.isNotBlank(),
                                        onDismissRequest = { medNameExpanded = false }
                                    ) {
                                        filteredOptions.forEach { selectionOption ->
                                            DropdownMenuItem(
                                                text = { Text(selectionOption.name) },
                                                onClick = {
                                                    selectedMedicationId = selectionOption.id
                                                    newMedName = selectionOption.name
                                                    newMedQuantity = selectionOption.dosageValue
                                                    val (restoredSelection, restoredCustom) = restoreUnitSelection(selectionOption.dosageUnit)
                                                    selectedUnit = restoredSelection
                                                    customUnit = restoredCustom
                                                    medNameExpanded = false
                                                    medNameError = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(0.75f)) {
                                    Text(
                                        text = stringResource(R.string.med_qty_placeholder),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                    OutlinedTextField(
                                        value = newMedQuantity,
                                        onValueChange = { newMedQuantity = it },
                                        placeholder = {
                                            Text(
                                                text = stringResource(R.string.med_qty_input_placeholder),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quantity_input"),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                                    )
                                }
                                
                                Column(modifier = Modifier.weight(1.25f)) {
                                    Text(
                                        text = stringResource(R.string.unit_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(bottom = 2.dp)
                                    )
                                    val unitDisplayValue = when (val current = selectedUnit) {
                                        UnitSelection.None -> ""
                                        is UnitSelection.Predefined -> stringResource(current.unit.labelRes)
                                        UnitSelection.Custom -> stringResource(R.string.unit_other)
                                    }
                                    ExposedDropdownMenuBox(
                                        expanded = unitExpanded,
                                        onExpandedChange = { unitExpanded = !unitExpanded },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = unitDisplayValue,
                                            onValueChange = {},
                                            readOnly = true,
                                            singleLine = true,
                                            leadingIcon = (selectedUnit as? UnitSelection.Predefined)?.let { predefined ->
                                                {
                                                    MedicationUnitIcon(
                                                        unit = predefined.unit,
                                                        size = 20.dp,
                                                    )
                                                }
                                            },
                                            placeholder = {
                                                MedicationUnitPlaceholder()
                                            },
                                            trailingIcon = {
                                                if (selectedUnit != UnitSelection.None) {
                                                    IconButton(
                                                        onClick = {
                                                            selectedUnit = UnitSelection.None
                                                            customUnit = ""
                                                            unitExpanded = false
                                                        },
                                                        modifier = Modifier.testTag("clear_unit_button"),
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = stringResource(R.string.cd_clear_unit),
                                                        )
                                                    }
                                                } else {
                                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded)
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                                                .testTag("unit_dropdown_field"),
                                            textStyle = MaterialTheme.typography.bodyMedium
                                        )
                                        ExposedDropdownMenu(
                                            expanded = unitExpanded,
                                            onDismissRequest = { unitExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                },
                                                text = { Text(stringResource(R.string.unit_none)) },
                                                onClick = {
                                                    selectedUnit = UnitSelection.None
                                                    customUnit = ""
                                                    unitExpanded = false
                                                },
                                                modifier = Modifier.testTag("unit_option_none"),
                                            )
                                            HorizontalDivider()
                                            MedicationUnit.DEFAULT_UNITS.forEach { unit ->
                                                DropdownMenuItem(
                                                    leadingIcon = {
                                                        MedicationUnitIcon(
                                                            unit = unit,
                                                            size = 20.dp,
                                                        )
                                                    },
                                                    text = { Text(stringResource(unit.labelRes)) },
                                                    onClick = {
                                                        selectedUnit = UnitSelection.Predefined(unit)
                                                        customUnit = ""
                                                        unitExpanded = false
                                                    },
                                                    modifier = Modifier.testTag("unit_option_${unit.id}"),
                                                )
                                            }
                                            HorizontalDivider()
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.unit_other)) },
                                                onClick = {
                                                    selectedUnit = UnitSelection.Custom
                                                    unitExpanded = false
                                                },
                                                modifier = Modifier.testTag("unit_option_other"),
                                            )
                                        }
                                    }
                                }
                            }
                            
                            if (selectedUnit == UnitSelection.Custom) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = customUnit,
                                    onValueChange = { customUnit = it },
                                    placeholder = { Text(stringResource(R.string.unit_other)) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("custom_unit_input"),
                                    singleLine = true
                                )
                            }

                            if (medNameError) {
                                Text(
                                    text = stringResource(R.string.med_name_error),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            
                            if (editingMedicationIndex == null) {
                                // ADD MODE
                                Button(
                                    onClick = { 
                                        if (newMedName.isBlank()) {
                                            medNameError = true
                                        } else {
                                            val finalUnit = resolveDosageUnitToStore(selectedUnit, customUnit)
                                        
                                        localMedications = localMedications.toMutableList().apply {
                                            val trimmedName = newMedName.trim()
                                            val existingMed = selectedMedicationId?.let { id ->
                                                allMedications.find { it.id == id }
                                            } ?: allMedications.find { it.name.equals(trimmedName, ignoreCase = true) }
                                            val newMed = existingMed?.copy(
                                                name = trimmedName,
                                                dosageValue = newMedQuantity.trim(),
                                                dosageUnit = finalUnit,
                                            ) ?: Medication(
                                                id = selectedMedicationId ?: UUID.randomUUID().toString(),
                                                name = trimmedName,
                                                dosageValue = newMedQuantity.trim(),
                                                dosageUnit = finalUnit,
                                            )
                                            add(newMed)
                                        }
                                        newMedName = ""
                                        newMedQuantity = ""
                                        selectedUnit = UnitSelection.None
                                        customUnit = ""
                                        selectedMedicationId = null
                                        medNameError = false
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_medication_button"),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.add_medication_hint))
                                }
                            } else {
                                // EDIT MODE
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextButton(
                                        onClick = { showMedDeleteConfirm = true },
                                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.remove), fontSize = 13.sp)
                                    }

                                    TextButton(
                                        onClick = {
                                            editingMedicationIndex = null
                                            newMedName = ""
                                            newMedQuantity = ""
                                            selectedUnit = UnitSelection.None
                                            customUnit = ""
                                            medNameError = false
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(stringResource(R.string.cancel), fontSize = 13.sp)
                                    }

                                    Button(
                                        onClick = {
                                            if (newMedName.isBlank()) {
                                                medNameError = true
                                            } else {
                                                val finalUnit = resolveDosageUnitToStore(selectedUnit, customUnit)
                                                
                                                val updatedMed = localMedications[editingMedicationIndex!!].copy(
                                                    id = selectedMedicationId ?: localMedications[editingMedicationIndex!!].id,
                                                    name = newMedName.trim(),
                                                    dosageValue = newMedQuantity.trim(),
                                                    dosageUnit = finalUnit,
                                                )
                                                localMedications = localMedications.toMutableList().apply {
                                                    set(editingMedicationIndex!!, updatedMed)
                                                }
                                                editingMedicationIndex = null
                                                newMedName = ""
                                                newMedQuantity = ""
                                                selectedUnit = UnitSelection.None
                                                customUnit = ""
                                                selectedMedicationId = null
                                                medNameError = false
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.small,
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text(stringResource(R.string.save), fontSize = 13.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // MANAGE STOCK BUTTON
                            OutlinedButton(
                                onClick = {
                                    if (editTitle.isBlank()) {
                                        titleError = true
                                    } else {
                                        val finalMeds = if (newMedName.isNotBlank()) {
                                            val finalUnit = resolveDosageUnitToStore(selectedUnit, customUnit)
                                            val trimmedName = newMedName.trim()
                                            val existingMed = editingMedicationIndex?.let { localMedications[it] }
                                                ?: selectedMedicationId?.let { id -> allMedications.find { it.id == id } }
                                                ?: allMedications.find { it.name.equals(trimmedName, ignoreCase = true) }
                                            val currentMed = existingMed?.copy(
                                                id = selectedMedicationId ?: existingMed.id,
                                                name = trimmedName,
                                                dosageValue = newMedQuantity.trim(),
                                                dosageUnit = finalUnit,
                                            ) ?: Medication(
                                                id = selectedMedicationId ?: UUID.randomUUID().toString(),
                                                name = trimmedName,
                                                dosageValue = newMedQuantity.trim(),
                                                dosageUnit = finalUnit,
                                            )
                                            localMedications.toMutableList().apply {
                                                if (editingMedicationIndex != null) set(editingMedicationIndex!!, currentMed)
                                                else add(currentMed)
                                            }
                                        } else {
                                            localMedications
                                        }
                                        
                                        val finalEvent = event.event.copy(title = editTitle, time = editTime, icon = editIcon)
                                        val targetMedId = if (editingMedicationIndex != null) {
                                            localMedications[editingMedicationIndex!!].id
                                        } else if (newMedName.isNotBlank()) {
                                            selectedMedicationId ?: finalMeds.last().id
                                        } else null

                                        onManageStock(finalEvent, finalMeds, targetMedId)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("manage_stock_button"),
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text(stringResource(R.string.manage_stock_label))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Footer Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isNewEvent) {
                            IconButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Default.DeleteForever,
                                    contentDescription = stringResource(R.string.cd_delete_event, event.event.title),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(48.dp)) // Maintain alignment
                        }
                        
                        Row {
                            TextButton(
                                onClick = onExpandClick,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(stringResource(R.string.cancel))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { 
                                    if (editTitle.isBlank()) {
                                        titleError = true
                                    } else {
                                        val finalMeds = if (newMedName.isNotBlank()) {
                                            val finalUnit = resolveDosageUnitToStore(selectedUnit, customUnit)
                                            val trimmedName = newMedName.trim()
                                            val existingMed = editingMedicationIndex?.let { localMedications[it] }
                                                ?: selectedMedicationId?.let { id -> allMedications.find { it.id == id } }
                                                ?: allMedications.find { it.name.equals(trimmedName, ignoreCase = true) }
                                            val currentMed = existingMed?.copy(
                                                id = selectedMedicationId ?: existingMed.id,
                                                name = trimmedName,
                                                dosageValue = newMedQuantity.trim(),
                                                dosageUnit = finalUnit,
                                            ) ?: Medication(
                                                id = selectedMedicationId ?: UUID.randomUUID().toString(),
                                                name = trimmedName,
                                                dosageValue = newMedQuantity.trim(),
                                                dosageUnit = finalUnit,
                                            )

                                            localMedications.toMutableList().apply {
                                                if (editingMedicationIndex != null) {
                                                    set(editingMedicationIndex!!, currentMed)
                                                } else {
                                                    add(currentMed)
                                                }
                                            }
                                        } else {
                                            localMedications
                                        }
                                        
                                        val finalEvent = event.event.copy(
                                            title = editTitle,
                                            time = editTime,
                                            icon = editIcon
                                        )
                                        onSave(finalEvent, finalMeds)
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag(if (isNewEvent) "confirm_add_event" else "save_event_button")
                            ) {
                                Text(if (isNewEvent) stringResource(R.string.create) else stringResource(R.string.save))
                            }
                        }
                    }
                }
            }
        }
    }
}

@CombinedPreviews
@Composable
fun EventCardPreview() {
    val sampleEvent = EventWithMedications(
        event = EventEntity(
            id = "1",
            title = stringResource(EventType.BREAKFAST.defaultTitleRes),
            time = "08:00",
            icon = EventType.BREAKFAST.defaultIcon,
            type = EventType.BREAKFAST
        ),
        medications = listOf(
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "1", "1", MedicationUnit.PILL.storageId),
                medication = Medication(id = "1", name = stringResource(R.string.sample_med_aspirin))
            ),
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "2", "1", MedicationUnit.CAPSULE.storageId),
                medication = Medication(id = "2", name = stringResource(R.string.sample_med_vitamin_c))
            )
        )
    )
    
    MeusRemedinhosTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            EventCard(
                event = sampleEvent,
                allMedications = emptyList(),
                isTakenToday = false,
                isExpanded = false,
                onExpandClick = {},
                onSave = { _, _ -> },
                onDelete = {},
                onToggleTaken = {},
                onManageStock = { _, _, _ -> }
            )
        }
    }
}

@CombinedPreviews
@Composable
fun EventCardTakenPreview() {
    val sampleEvent = EventWithMedications(
        event = EventEntity(
            id = "1",
            title = stringResource(EventType.WAKE_UP.defaultTitleRes),
            time = "07:00",
            icon = EventType.WAKE_UP.defaultIcon,
            type = EventType.WAKE_UP
        ),
        medications = listOf(
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "3", "200", MedicationUnit.ML.storageId),
                medication = Medication(id = "3", name = stringResource(R.string.sample_med_water))
            )
        )
    )
    
    MeusRemedinhosTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            EventCard(
                event = sampleEvent,
                allMedications = emptyList(),
                isTakenToday = true,
                isExpanded = false,
                onExpandClick = {},
                onSave = { _, _ -> },
                onDelete = {},
                onToggleTaken = {},
                onManageStock = { _, _, _ -> }
            )
        }
    }
}

@CombinedPreviews
@Composable
fun EventCardExpandedPreview() {
    val sampleEvent = EventWithMedications(
        event = EventEntity(
            id = "1",
            title = stringResource(EventType.BREAKFAST.defaultTitleRes),
            time = "08:00",
            icon = EventType.BREAKFAST.defaultIcon,
            type = EventType.BREAKFAST
        ),
        medications = listOf(
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "1", "100", MedicationUnit.MG.storageId),
                medication = Medication(id = "1", name = stringResource(R.string.sample_med_aspirin), currentStock = 24f, lowStockThreshold = 5f)
            ),
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "2", "1", MedicationUnit.PILL.storageId),
                medication = Medication(id = "2", name = stringResource(R.string.sample_med_vitamin_c_full))
            ),
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "3", "", MedicationUnit.WALK.storageId),
                medication = Medication(id = "3", name = stringResource(R.string.unit_walk).replaceFirstChar { it.uppercase() })
            )
        )
    )

    MeusRemedinhosTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            EventCard(
                event = sampleEvent,
                allMedications = listOf(
                    Medication(id = "1", name = stringResource(R.string.sample_med_aspirin)),
                    Medication(id = "2", name = stringResource(R.string.sample_med_vitamin_c))
                ),
                isTakenToday = false,
                isExpanded = true,
                onExpandClick = {},
                onSave = { _, _ -> },
                onDelete = {},
                onToggleTaken = {},
                onManageStock = { _, _, _ -> }
            )
        }
    }
}

@CombinedPreviews
@Composable
fun EventCardExpandedOtherPreview() {
    val sampleEvent = EventWithMedications(
        event = EventEntity(
            id = "1",
            title = stringResource(EventType.OTHER.defaultTitleRes),
            time = "08:00",
            icon = EventType.OTHER.defaultIcon,
            type = EventType.OTHER
        ),
        medications = listOf(
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "1", "100", MedicationUnit.MG.storageId),
                medication = Medication(id = "1", name = stringResource(R.string.sample_med_aspirin), currentStock = 24f, lowStockThreshold = 5f)
            ),
            MedicationWithDosage(
                crossRef = EventMedicationEntity("1", "2", "1", MedicationUnit.PILL.storageId),
                medication = Medication(id = "2", name = stringResource(R.string.sample_med_vitamin_c_full))
            )
        )
    )

    MeusRemedinhosTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            EventCard(
                event = sampleEvent,
                allMedications = listOf(
                    Medication(id = "1", name = stringResource(R.string.sample_med_aspirin)),
                    Medication(id = "2", name = stringResource(R.string.sample_med_vitamin_c))
                ),
                isTakenToday = false,
                isExpanded = true,
                onExpandClick = {},
                onSave = { _, _ -> },
                onDelete = {},
                onToggleTaken = {},
                onManageStock = { _, _, _ -> }
            )
        }
    }
}
