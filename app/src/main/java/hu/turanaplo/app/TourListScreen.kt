package hu.turanaplo.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hu.turanaplo.app.data.Tour

@Composable
fun TourListScreen(model: TourViewModel, onLogout: () -> Unit) {
    val state by model.listState.collectAsStateWithLifecycle()
    val saving by model.saving.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    var editId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val completed = state.tours.filter { it.completed }

    LazyColumn(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onLogout, enabled = !saving) { Text("Kijelentkezés") }
                }
                Text("Túranapló", style = MaterialTheme.typography.headlineLarge)
                if (!state.loading && !state.readFailed) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp)) {
                            Text(
                                "Megtett táv",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                "${formatKilometers(completed.sumOf { it.distanceMeters })} km",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text("${completed.size} / ${state.tours.size} túra teljesítve")
                        }
                    }
                    Button(
                        onClick = {
                            model.clearError()
                            editId = 0L
                        },
                        enabled = !saving,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Új túra felvétele") }
                }
            }
        }

        when {
            state.loading -> item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            state.readFailed -> item {
                Text("A túrákat nem sikerült beolvasni.", color = MaterialTheme.colorScheme.error)
            }
            state.tours.isEmpty() -> item { Text("A napló üres. Vedd fel az első túrádat!") }
            else -> items(state.tours, key = { it.id }) { tour ->
                TourCard(
                    tour = tour,
                    enabled = !saving,
                    onEdit = {
                        model.clearError()
                        editId = tour.id
                    },
                    onDelete = {
                        model.clearError()
                        deleteId = tour.id
                    }
                )
            }
        }
    }

    val editing = state.tours.firstOrNull { it.id == editId }
    if (editId == 0L || editing != null) {
        TourEditor(
            tour = editing,
            saving = saving,
            databaseError = error,
            onDismiss = { if (!saving) editId = null },
            onSave = { updated -> model.save(updated) { editId = null } }
        )
    }

    val deleting = state.tours.firstOrNull { it.id == deleteId }
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { if (!saving) deleteId = null },
            title = { Text("Túra törlése") },
            text = { Text(error ?: "Biztosan törlöd ezt a túrát?\n${deleting.name}") },
            confirmButton = {
                Button(
                    enabled = !saving,
                    onClick = { model.delete(deleting) { deleteId = null } }
                ) { Text(if (saving) "Törlés…" else "Törlés") }
            },
            dismissButton = {
                TextButton(enabled = !saving, onClick = { deleteId = null }) { Text("Mégse") }
            }
        )
    }
}

@Composable
private fun TourCard(tour: Tour, enabled: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (tour.completed) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    if (tour.completed) "Teljesítve" else "Tervezett",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(tour.name, style = MaterialTheme.typography.titleLarge)
            Text("${tour.area} · ${formatKilometers(tour.distanceMeters)} km")
            FlowActions(enabled, onEdit, onDelete)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowActions(enabled: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    FlowRow {
        TextButton(onClick = onEdit, enabled = enabled) { Text("Szerkesztés") }
        TextButton(
            onClick = onDelete,
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) { Text("Törlés") }
    }
}

@Composable
private fun TourEditor(
    tour: Tour?,
    saving: Boolean,
    databaseError: String?,
    onDismiss: () -> Unit,
    onSave: (Tour) -> Unit
) {
    var name by rememberSaveable(tour?.id) { mutableStateOf(tour?.name.orEmpty()) }
    var area by rememberSaveable(tour?.id) { mutableStateOf(tour?.area.orEmpty()) }
    var distance by rememberSaveable(tour?.id) {
        mutableStateOf(tour?.let { formatKilometers(it.distanceMeters) }.orEmpty())
    }
    var completed by rememberSaveable(tour?.id) { mutableStateOf(tour?.completed ?: false) }
    var submitted by rememberSaveable(tour?.id) { mutableStateOf(false) }
    val meters = parseDistanceMeters(distance)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (tour == null) "Új túra" else "Túra szerkesztése") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Túra neve") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !saving,
                    isError = submitted && name.isBlank()
                )
                OutlinedTextField(
                    value = area,
                    onValueChange = { if (it.length <= 80) area = it },
                    label = { Text("Helyszín") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !saving,
                    isError = submitted && area.isBlank()
                )
                OutlinedTextField(
                    value = distance,
                    onValueChange = { if (it.length <= 12) distance = it },
                    label = { Text("Táv (km)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !saving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = submitted && meters == null,
                    supportingText = {
                        Text(
                            if (submitted && meters == null) "0,001–1000 km, legfeljebb 3 tizedesjegy."
                            else "Például 8,5"
                        )
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Teljesítve", Modifier.weight(1f).padding(end = 8.dp))
                    Switch(
                        checked = completed,
                        onCheckedChange = { completed = it },
                        modifier = Modifier.semantics { contentDescription = "Teljesítve" },
                        enabled = !saving
                    )
                }
                if (submitted && (name.isBlank() || area.isBlank())) {
                    Text("Add meg a túra nevét és helyszínét.", color = MaterialTheme.colorScheme.error)
                }
                if (databaseError != null) {
                    Text(databaseError, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    submitted = true
                    if (name.isNotBlank() && area.isNotBlank() && meters != null) {
                        onSave(Tour(tour?.id ?: 0L, name.trim(), area.trim(), meters, completed))
                    }
                }
            ) { Text(if (saving) "Mentés…" else "Mentés") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Mégse") }
        }
    )
}
