package com.drklo.pomodoro.ui.reports

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drklo.pomodoro.R
import com.drklo.pomodoro.data.model.Project
import com.drklo.pomodoro.data.repository.HistoryItem
import com.drklo.pomodoro.data.repository.HistoryKind
import com.drklo.pomodoro.data.repository.HistoryTime
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val DAY_MS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryCard(viewModel: ReportsViewModel, today: LocalDate, projects: List<Project>) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    var day by remember { mutableStateOf(today) }
    var chooseDate by remember { mutableStateOf(false) }
    var edit by remember { mutableStateOf<HistoryItem?>(null) }
    var editorOpen by remember { mutableStateOf(false) }
    val rows = remember(history, day) { history.filter { it.dayKey == day.toString() } }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.history_title), modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = {
                    edit = null
                    viewModel.clearHistoryError()
                    editorOpen = true
                }) {
                    Icon(Icons.Filled.Add, stringResource(R.string.history_add))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { day = day.minusDays(1) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.history_prev))
                }
                TextButton(onClick = { chooseDate = true }, modifier = Modifier.weight(1f)) {
                    Text(day.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                }
                IconButton(onClick = { day = day.plusDays(1) }, enabled = day < today) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.history_next))
                }
            }
            if (rows.isEmpty()) {
                Text(stringResource(R.string.history_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            rows.forEach { item ->
                HorizontalDivider()
                val name = item.name ?: projects.firstOrNull { it.id == item.projectId }?.name
                    ?: stringResource(R.string.history_unknown)
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = !item.ambiguous) {
                        edit = item
                        viewModel.clearHistoryError()
                        editorOpen = true
                    }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(name, fontWeight = FontWeight.Medium)
                        Text(
                            stringResource(kindLabel(item.kind)) + " · " + HistoryTime.formatEnd(item.endMs),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (item.ambiguous) {
                            Text(stringResource(R.string.history_ambiguous), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Text(HistoryTime.formatDuration(item.seconds), style = MaterialTheme.typography.bodyMedium)
                    if (!item.ambiguous) {
                        Icon(Icons.Filled.Edit, stringResource(R.string.history_edit),
                            modifier = Modifier.padding(start = 10.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (chooseDate) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = day.toEpochDay() * DAY_MS)
        DatePickerDialog(
            onDismissRequest = { chooseDate = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { day = LocalDate.ofEpochDay(it / DAY_MS).coerceAtMost(today) }
                    chooseDate = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { chooseDate = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) { DatePicker(state = picker) }
    }

    if (editorOpen) {
        HistoryEditor(
            viewModel, edit, day, projects,
            onClose = { editorOpen = false },
            onSaved = { newDay -> day = newDay; editorOpen = false }
        )
    }
}

private fun kindLabel(kind: HistoryKind): Int = when (kind) {
    HistoryKind.FOCUS -> R.string.history_focus
    HistoryKind.WORK -> R.string.history_work
    HistoryKind.BREAK -> R.string.history_break
    HistoryKind.FREE -> R.string.history_free
}

@Composable
private fun HistoryEditor(
    viewModel: ReportsViewModel,
    original: HistoryItem?,
    day: LocalDate,
    projects: List<Project>,
    onClose: () -> Unit,
    onSaved: (LocalDate) -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val busy by viewModel.editing.collectAsStateWithLifecycle()
    val error by viewModel.historyError.collectAsStateWithLifecycle()
    val choices = projects.filter { !it.isArchived || it.id == original?.projectId }
    val now = remember { LocalDateTime.now() }
    // A logical day can end after midnight. Use a valid calendar end time for that day.
    val defaultEndMs = remember(day, settings, now) {
        val onDay = LocalDateTime.of(day, now.toLocalTime())
        val logicalDate = com.drklo.pomodoro.data.LogicalDay.dateFor(onDay, settings.dayEndHour, settings.dayEndMinute)
        val end = if (logicalDate < day) onDay.plusDays(1) else onDay
        end.coerceAtMost(now).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    var kind by remember { mutableStateOf(original?.kind ?: HistoryKind.FOCUS) }
    var projectId by remember { mutableStateOf(original?.projectId ?: choices.firstOrNull()?.id) }
    var name by remember { mutableStateOf(original?.name.orEmpty()) }
    var end by remember { mutableStateOf(HistoryTime.formatEnd(original?.endMs ?: defaultEndMs)) }
    var duration by remember { mutableStateOf(HistoryTime.formatDuration(original?.seconds ?: 1500)) }
    var confirmDelete by remember { mutableStateOf(false) }
    val projectKind = kind == HistoryKind.FOCUS || kind == HistoryKind.WORK
    val selectedProject = choices.firstOrNull { it.id == projectId }
    val input = HistoryTime.parse(
        kind = kind,
        projectId = if (projectKind) selectedProject?.id
            else original?.takeIf { kind == HistoryKind.BREAK && it.kind == HistoryKind.BREAK }?.projectId,
        name = if (projectKind) selectedProject?.name.orEmpty() else name,
        end = end,
        duration = duration,
        settings = settings,
        original = original
    )

    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        title = { Text(stringResource(if (original == null) R.string.history_add else R.string.history_edit)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.history_type), style = MaterialTheme.typography.labelMedium)
                HistoryMenu(stringResource(kindLabel(kind)), HistoryKind.entries.map { stringResource(kindLabel(it)) },
                    enabled = !busy) { index -> kind = HistoryKind.entries[index] }
                if (projectKind) {
                    Text(stringResource(R.string.history_activity), style = MaterialTheme.typography.labelMedium)
                    HistoryMenu(selectedProject?.name ?: stringResource(R.string.history_select),
                        choices.map { it.name }, enabled = !busy) { index -> projectId = choices[index].id }
                } else {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it.take(120) },
                        label = { Text(stringResource(R.string.history_activity)) },
                        singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = end, onValueChange = { end = it.take(25) },
                    label = { Text(stringResource(R.string.history_end)) },
                    supportingText = { Text("DD.MM.YYYY HH:MM:SS") },
                    singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = duration, onValueChange = { duration = it.take(12) },
                    label = { Text(stringResource(R.string.history_duration)) },
                    supportingText = { Text(stringResource(R.string.history_duration_hint)) },
                    singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth()
                )
                if (kind == HistoryKind.FOCUS) {
                    Text(stringResource(R.string.history_focus_hint),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (input == null) {
                    Text(stringResource(R.string.history_invalid),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                error?.let {
                    Text(stringResource(if (it == ReportsViewModel.HistoryError.TIMER_BUSY)
                        R.string.history_stop_timer else R.string.history_failed),
                        color = MaterialTheme.colorScheme.error)
                }
                if (original != null) {
                    TextButton(onClick = { confirmDelete = true }, enabled = !busy) {
                        Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                input?.let { valid ->
                    viewModel.saveHistory(valid, original) { onSaved(LocalDate.parse(valid.dayKey)) }
                }
            }, enabled = input != null && !busy) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            TextButton(onClick = onClose, enabled = !busy) { Text(stringResource(R.string.action_cancel)) }
        }
    )
    if (confirmDelete && original != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) confirmDelete = false },
            title = { Text(stringResource(R.string.history_delete_title)) },
            text = { Text(stringResource(R.string.history_delete_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deleteHistory(original, onClose)
                }, enabled = !busy) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }, enabled = !busy) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun HistoryMenu(label: String, options: List<String>, enabled: Boolean, onChoose: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        OutlinedButton(onClick = { open = true }, enabled = enabled && options.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()) { Text(label) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { index, text ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onChoose(index); open = false })
            }
        }
    }
}
