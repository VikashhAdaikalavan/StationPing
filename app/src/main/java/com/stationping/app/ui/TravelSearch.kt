package com.stationping.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.stationping.app.journey.Destination
import kotlinx.coroutines.*

@Composable
internal fun TimetablePage() {
    Heading("Train timetable")
    val context = LocalContext.current
    var unavailable by remember { mutableStateOf(false) }
    OutlinedButton(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), onClick = {
        val url = android.net.Uri.parse("https://www.indianrail.gov.in/enquiry/SCHEDULE/TrainSchedule.html")
        try {
            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, url))
        } catch (_: android.content.ActivityNotFoundException) {
            unavailable = true
        }
    }) { Text("Check Indian Railways · reserved trains") }
    if (unavailable) Text("Open indianrail.gov.in in a browser to check the schedule.")
    TravelSearch()
}

@Composable
internal fun BusPage(select: (Destination) -> Unit) {
    Heading("Bus destination")
    TravelSearch(select)
}

@Composable
private fun TravelSearch(selectArea: ((Destination) -> Unit)? = null) {
    val bus = selectArea != null
    val assets = LocalContext.current.assets
    var query by rememberSaveable { mutableStateOf("") }
    var number by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("") }
    val term = query.trim()

    Text(if (bus) "Tamil Nadu and Karnataka · Alarm distance is measured from an approximate area centre. Check the district and coordinates."
        else "Historical timetable. Indian Railways may change stops and times. Confirm with IRCTC before travel.")
    if (!bus) {
        var reporting by rememberSaveable { mutableStateOf(false) }
        TravelAction("Report a mistake") { reporting = true }
        if (reporting) MistakeDialog(number.ifBlank { term.take(60) }) { reporting = false }
    }
    if (number.isEmpty()) {
        OutlinedTextField(query, { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            label = { Text(if (bus) "Area, village or town" else "Train number or name") })
    }
    if (term.length < 2) {
        Text(if (bus) "Try Koramangala or Madurai" else "Try Shatabdi or a five-digit train number")
    } else {
        val rows by produceState<List<String>?>(null, term, bus, number) {
            value = null
            delay(180)
            value = withContext(Dispatchers.IO) {
                try {
                    assets.open(if (bus) "areas.tsv" else "rail.tsv").bufferedReader().useLines { lines ->
                        val records = lines.onEach { ensureActive() }
                        when {
                            number.isNotEmpty() -> records.filter { it.substringBefore('\t') == number }.take(1).toList()
                            !bus -> com.stationping.app.data.rankedTrains(term, records)
                            else -> records.filter { it.substringBefore('\t').contains(term, true) }
                                .sortedBy { !it.substringBefore('\t').equals(term, true) }.take(30).toList()
                        }
                    }
                } catch (_: java.io.IOException) { emptyList() }
            }
        }
        val results = rows?.takeIf { number.isEmpty() || it.isEmpty() || it.first().count { c -> c == '\t' } > 1 }
        when {
            results == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
            results.isEmpty() -> Text("No matches in this offline list. Try another spelling.")
            number.isEmpty() -> {
                if (results.size == 30) Text("Showing 30 matches. Type more to narrow your search.")
                results.forEach { row ->
                    val fields = row.split('\t', limit = 5)
                    TextButton(onClick = {
                        if (selectArea != null) selectArea(Destination(fields[0], fields[2].toDouble(), fields[3].toDouble(),
                            "Bus area · " + fields[1] + " · " + fields[2] + ", " + fields[3]))
                        else number = fields[0]
                    }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text(fields[0], style = MaterialTheme.typography.titleMedium)
                            Text(fields[1])
                            if (bus) Text(fields[2] + ", " + fields[3])
                        }
                    }
                    HorizontalDivider()
                }
            }
            else -> {
                val route = remember(results) { results.first().split('\t') }
                Text(route[0] + " · " + route[1], style = MaterialTheme.typography.titleLarge)
                TravelAction("Change train") { number = ""; filter = "" }
                OutlinedTextField(filter, { filter = it }, singleLine = true, label = { Text("Station name or code") })
                Text("Scheduled halts · IST")

                val points = remember(route) { route.drop(2).map { it.split('|') } }
                val stops = remember(points, filter) {
                    val halts = points.filterIndexed { index, point ->
                        index == 0 || index == points.lastIndex ||
                            (point[2] != "-" && point[3] != "-" && point[2] != point[3])
                    }
                    if (filter.isBlank()) halts else com.stationping.app.data.rankedStations(
                        filter, halts, { it[0] }, { it[4] }
                    )
                }
                if (stops.isEmpty()) Text("No matching station on this route.")
                stops.forEach { stop ->
                    Column(Modifier.fillMaxWidth()) {
                        Text(stop[0] + " · " + stop[4], style = MaterialTheme.typography.titleMedium)
                        val timing = when {
                            stop === points.first() -> "Origin · Dep " + stop[3]
                            stop === points.last() -> "Terminus · Arr " + stop[2]
                            else -> "Arr " + stop[2] + "   Dep " + stop[3]
                        }
                        Text("Day " + stop[1] + "   " + timing)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
    Text(if (bus) "Adapted from GeoNames · geonames.org · CC BY 4.0" else "DataMeet Railways · CC0")
}

@Composable
private fun MistakeDialog(initialTrain: String, close: () -> Unit) {
    val context = LocalContext.current
    var train by rememberSaveable { mutableStateOf(initialTrain) }
    var category by rememberSaveable { mutableStateOf("") }
    var details by rememberSaveable { mutableStateOf("") }
    var unavailable by remember { mutableStateOf(false) }
    val formId = com.stationping.app.BuildConfig.FORM_ID
    val scope = rememberCoroutineScope()
    var sending by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val valid = !sending && train.isNotBlank() && category.isNotEmpty() && details.isNotBlank()
    val title = "Timetable · " + train.trim() + " · " + category
    AlertDialog(
        onDismissRequest = { if (!sending) close() },
        containerColor = MaterialTheme.colorScheme.background,
        title = { Text("Report a mistake") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("We do our best to keep timetables accurate. If something has changed, your correction helps other travellers.")
                OutlinedTextField(train, { train = it.take(60) }, singleLine = true,
                    label = { Text("Train number or name") })
                Text("What needs correcting?")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Times", "Stops", "Route", "Missing train", "Other").forEach { type ->
                        FilterChip(selected = category == type, onClick = { category = type }, label = { Text(type) })
                    }
                }
                OutlinedTextField(details, { details = it.take(400) }, minLines = 2, maxLines = 4,
                    label = { Text("Suggested correction") },
                    placeholder = { Text("Include the station code and correct details.") })
                Text(if (formId.isNotEmpty()) "Send the train, category and correction privately via Formspree. Leave out personal details and ticket numbers." else "GitHub reports are public and require sign-in. Leave out ticket numbers and personal details. Review your draft before posting.",
                    style = MaterialTheme.typography.bodySmall)
                if (failed) Text("Delivery unconfirmed. Check your connection or copy the report.")
                if (unavailable) Text("No browser available. Copy the report instead.")
                TravelAction("Copy report", enabled = valid) {
                    context.getSystemService(android.content.ClipboardManager::class.java)
                        .setPrimaryClip(android.content.ClipData.newPlainText("Timetable report", title + "\n" + details.trim()))
                    android.widget.Toast.makeText(context, "Report copied", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        },
        dismissButton = { TextButton(enabled = !sending, onClick = close) { Text("Cancel") } },
        confirmButton = {
            if (formId.isNotEmpty()) Button(enabled = valid, onClick = {
                sending = true
                failed = false
                val body = org.json.JSONObject().put("train", train.trim()).put("category", category)
                    .put("correction", details.trim()).toString()
                scope.launch {
                    val accepted = sendCorrection(formId, body)
                    sending = false
                    if (accepted) {
                        android.widget.Toast.makeText(context, "Report sent. Thank you!", android.widget.Toast.LENGTH_LONG).show()
                        close()
                    } else failed = true
                }
            }) { Text(if (sending) "Sending…" else "Send report") }
            else Button(enabled = valid, onClick = {
                val uri = android.net.Uri.parse("https://github.com/VikashhAdaikalavan/StationPing/issues/new")
                    .buildUpon().appendQueryParameter("title", title)
                    .appendQueryParameter("body", details.trim()).build()
                try {
                    context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri))
                } catch (_: android.content.ActivityNotFoundException) {
                    unavailable = true
                }
            }) { Text("Review on GitHub") }
        }
    )
}

private suspend fun sendCorrection(formId: String, body: String): Boolean = withContext(Dispatchers.IO) {
    val connection = java.net.URL("https://formspree.io/f/$formId").openConnection() as java.net.HttpURLConnection
    try {
        connection.apply {
            requestMethod = "POST"
            instanceFollowRedirects = false
            connectTimeout = 8000
            readTimeout = 10000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        connection.outputStream.use { it.write(body.toByteArray()) }
        connection.responseCode in 200..299 && connection.contentType.orEmpty().contains("application/json")
    } catch (_: java.io.IOException) {
        false
    } finally {
        connection.disconnect()
    }
}
