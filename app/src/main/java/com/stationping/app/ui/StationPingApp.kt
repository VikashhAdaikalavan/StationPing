package com.stationping.app.ui

import android.app.NotificationManager
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import kotlinx.coroutines.launch
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.media.RingtoneManager
import android.app.Activity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.stationping.app.BuildConfig
import com.stationping.app.R
import com.stationping.app.alarm.AlarmPlayer
import com.stationping.app.data.Preferences
import com.stationping.app.journey.*
import com.stationping.app.service.*
import kotlinx.coroutines.delay
import java.util.Locale

private val Cream = Color(0xFFFFF3D4)
private val Ink = Color(0xFF142448)
private val Brick = Color(0xFF923F39)
private val Rosewood = Color(0xFF803C49)
private val Apricot = Color(0xFFFFB28E)
private val Peach = Color(0xFFFFD6BC)
private val FieldShape = RoundedCornerShape(4.dp)
private val Teal = Color(0xFF167568)
internal val Editorial = FontFamily(
    Font(R.font.instrument_serif),
    Font(R.font.instrument_serif_italic, style = FontStyle.Italic)
)

@Composable
fun StationPingApp(start: (Destination, Int, Boolean, Double, Float, Boolean, Long) -> Unit) {
    var backup by rememberSaveable { mutableLongStateOf(0L) }
    val updates: UpdateModel = viewModel()
    val model: AppViewModel = viewModel()
    val settings by model.preferences.collectAsStateWithLifecycle()
    val stations by model.destinations.collectAsStateWithLifecycle()
    val databaseError by model.databaseError.collectAsStateWithLifecycle()
    val journey by JourneySession.state.collectAsStateWithLifecycle()
    val running by JourneySession.running.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableStateOf("home") }
    var tab by rememberSaveable { mutableStateOf("Train") }
    val searchState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val placeSaver = listSaver<Destination?, String>(
        save = { if (it == null) emptyList() else listOf(it.name, it.latitude.toString(), it.longitude.toString(), it.code) },
        restore = { if (it.isEmpty()) null else Destination(it[0], it[1].toDouble(), it[2].toDouble(), it[3]) }
    )
    val train = rememberSaveable(stateSaver = placeSaver) { mutableStateOf<Destination?>(null) }
    val bus = rememberSaveable(stateSaver = placeSaver) { mutableStateOf<Destination?>(null) }
    val custom = rememberSaveable(stateSaver = placeSaver) { mutableStateOf<Destination?>(null) }
    var destination by when (tab) {
        "Train" -> train
        "Bus" -> bus
        else -> custom
    }
    var radius by rememberSaveable { mutableIntStateOf(5) }
    LaunchedEffect(settings.radiusKm) { radius = settings.radiusKm }
    val dark = settings.theme == "Dark" || (settings.theme == "System" && isSystemInDarkTheme())
    val colors = if (dark) darkColorScheme(
        background = Color(0xFF100F17), surface = Color(0xFF100F17),
        onBackground = Cream, onSurface = Cream, onSurfaceVariant = Color(0xFFDBC8C3),
        primary = Apricot, onPrimary = Color(0xFF321B20),
        primaryContainer = Color(0xFF34212E), onPrimaryContainer = Cream,
        secondary = Apricot, secondaryContainer = Rosewood, onSecondaryContainer = Cream,
        tertiary = Color(0xFF81D8C4), outline = Color(0xFFC48D84),
        outlineVariant = Color(0xFF64424B), surfaceVariant = Color(0xFF382831),
        surfaceContainer = Color(0xFF241924), surfaceContainerHighest = Color(0xFF49323C)
    ) else lightColorScheme(
        background = Cream, surface = Cream, onBackground = Ink, onSurface = Ink,
        primary = Brick, onPrimary = Cream, primaryContainer = Peach, onPrimaryContainer = Ink,
        secondaryContainer = Brick, onSecondaryContainer = Cream, tertiary = Teal
    )
    val context = LocalContext.current
    val view = LocalView.current
    SideEffect {
        (context as? Activity)?.window?.let { window ->
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    val testPlayer = remember { AlarmPlayer(context) }
    var testing by remember { mutableStateOf(false) }
    LaunchedEffect(page, tab) { testPlayer.stop(); testing = false }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) { testPlayer.stop(); testing = false }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    DisposableEffect(Unit) { onDispose { testPlayer.stop() } }
    BackHandler(page != "home") { page = "home" }
    val scroll = rememberScrollState()
    val screenScope = rememberCoroutineScope()
    androidx.lifecycle.compose.LifecycleResumeEffect(running) {
        if (!running) updates.checkOnOpen()
        onPauseOrDispose { }
    }
    val screenKey = when {
        journey.state == TripState.ALARM_TRIGGERED && running -> "alarm"
        page == "settings" -> "settings"
        journey.active && running -> "active"
        else -> page
    }
    LaunchedEffect(screenKey, tab, destination) { scroll.scrollTo(0) }
    MaterialTheme(colorScheme = colors) {
        Surface(Modifier.fillMaxSize(), color = colors.background) {
            Box(Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .imePadding()) {
            // Let content scroll behind the gesture handle, keeping controls above it.
            val bottomInset = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
            val showBar = screenKey in listOf("home", "settings", "active") &&
                WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current) == 0
            val barHeight = 56.dp
            val bottomGap = 12.dp
            val clearance = if (showBar) barHeight + bottomGap else 0.dp
            val backdrop = if (showBar && android.os.Build.VERSION.SDK_INT >= 31) rememberGraphicsLayer() else null
            val capture = if (backdrop == null) Modifier else Modifier.drawWithContent {
                backdrop.record { this@drawWithContent.drawContent() }
                drawLayer(backdrop)
            }
            Column(Modifier.fillMaxSize().then(capture).verticalScroll(scroll).windowInsetsPadding(bottomInset)
                .padding(horizontal = 24.dp).padding(bottom = 24.dp + clearance), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (page == "timetable") IconButton(onClick = { page = "home" }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back")
                    }
                    Text("Station", fontFamily = Editorial, fontWeight = FontWeight.Bold, fontSize = 25.sp)
                    Text("Ping", color = colors.primary, fontFamily = Editorial, fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold, fontSize = 25.sp)
                }
                HorizontalDivider(color = colors.onSurface.copy(alpha = .35f))
                when {
                    journey.state == TripState.ALARM_TRIGGERED && running -> {
                        Heading(if (journey.timed) "Scheduled wake-up" else "Approaching your destination")
                        Text(journey.destination?.displayName.orEmpty(), fontFamily = Editorial, fontSize = 38.sp)
                        if (journey.timed) Text("Your chosen time has arrived. Check your location before getting off.")
                        else Text("Alarm triggered at " + distance(journey.distanceMeters, settings.miles), fontSize = 20.sp)
                        if (journey.message.isNotBlank()) Text(journey.message)
                        Spacer(Modifier.height(48.dp))
                        Primary("Stop alarm") { context.startService(Intent(context, JourneyService::class.java).setAction("STOP")) }
                    }
                    page == "timetable" -> TimetablePage()
                    page == "settings" -> {
                        SettingsScreen(settings, model::save)
                        UpdateSettings(updates, running)
                    }
                    journey.active && running -> ActiveJourney(journey, settings.miles) {
                        context.startService(Intent(context, JourneyService::class.java).setAction("CANCEL"))
                    }
                    else -> {
                        val saved = remember(running, journey.state) {
                            if (!running) com.stationping.app.service.Recovery(context).read() else null
                        }
                        if (saved != null || journey.state == TripState.INTERRUPTED || (settings.interrupted && !running)) {
                            Text(journey.message.ifBlank { "Your previous journey was interrupted. Start again when ready." },
                                color = colors.primary)
                        }
                        if (saved != null) {
                            val place = Destination(saved.getStringExtra("name").orEmpty(), saved.getDoubleExtra("lat", 0.0),
                                saved.getDoubleExtra("lon", 0.0), saved.getStringExtra("code").orEmpty())
                            val time = saved.getLongExtra("backup", 0).takeIf { it > System.currentTimeMillis() } ?: 0L
                            Text(if (time > 0) "Wake me by " + clockLabel(time) else "No wake-up time set. Start a new journey to choose one.")
                            TravelAction("Resume · " + place.displayName) {
                                start(place, (saved.getDoubleExtra("radius", 5000.0) / 1000).toInt(), false, 600.0, 18f, false, time)
                            }
                            TravelAction("Discard interrupted journey") {
                                context.startService(Intent(context, com.stationping.app.service.JourneyService::class.java).setAction("CANCEL"))
                            }
                        }
                        if (journey.state == TripState.COMPLETED || journey.state == TripState.CANCELLED) {
                            Text("Where to next?")
                        }
                        if (updates.automatic && updates.available != null) {
                            TravelAction("Update available · " + updates.available) { page = "settings" }
                        }
                        val selected = destination
                        if (selected == null) {
                            searchState.SaveableStateProvider(tab) {
                                when (tab) {
                                    "Train" -> DestinationSearch(stations, databaseError, false, { page = "timetable" }) { train.value = it }
                                    "Bus" -> BusPage { bus.value = it }
                                    else -> DestinationSearch(stations, databaseError, true) { custom.value = it }
                                }
                            }
                        } else {
                            Column(Modifier.fillMaxWidth().background(colors.primaryContainer, FieldShape).padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)) {
                                Text(when (tab) {
                                    "Train" -> "Train destination"
                                    "Bus" -> "Bus destination"
                                    else -> "Custom destination"
                                })
                                Heading(selected.displayName)
                                if (tab == "Bus") Text(selected.code)
                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = colors.primary.copy(alpha = .32f))
                                TextButton(
                                    onClick = { destination = null },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    shape = FieldShape,
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) {
                                    Text("Change destination", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    Icon(Icons.Outlined.Edit, null, Modifier.size(19.dp))
                                }
                            }
                        }
                        if (selected != null && tab == "Train") FindStops { page = "timetable" }
                        Surface(Modifier.fillMaxWidth(), shape = FieldShape, color = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline)) {
                        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text("Alert radius", color = colors.onSecondaryContainer)
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                IconButton(onClick = { radius-- }, enabled = radius > 1) { Icon(Icons.Outlined.Remove, "Decrease radius") }
                                Text(distance(radius * 1000.0, settings.miles), fontFamily = Editorial, fontSize = 30.sp)
                                IconButton(onClick = { radius++ }, enabled = radius < 20) { Icon(Icons.Outlined.Add, "Increase radius") }
                            }
                        }
                        }
                        val recents = settings.recents.filter {
                            when {
                                it.code.startsWith("Bus area") -> tab == "Bus"
                                it.code.isBlank() -> tab == "Anywhere"
                                else -> tab == "Train"
                            }
                        }
                        if (recents.isNotEmpty()) {
                            RecentTrips(recents.take(3)) {
                                destination = it
                                screenScope.launch { scroll.animateScrollTo(0) }
                            }
                        }

                        TravelAction(
                            if (testing) "Stop test alarm" else "Test alarm",
                            active = testing
                        ) {
                            if (testing) testPlayer.stop() else testPlayer.start(settings.sound, settings.vibration)
                            testing = !testing
                        }
                        Readiness()
                        Primary("Start journey", destination != null) {
                            testPlayer.stop(); testing = false
                            destination?.let { start(it, radius, false, 600.0, 18f, false, backup); backup = 0L }
                        }
                        if (BuildConfig.DEBUG) {
                            SimulatorControls(destination != null) { speed, accuracy, outage ->
                                testPlayer.stop(); testing = false
                                destination?.let { start(it, radius, true, speed, accuracy, outage, 0L) }
                            }
                        }
                        Text("Location stays on your device.", fontSize = 13.sp, color = colors.onSurface.copy(alpha = .7f))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BackupPicker(backup) { backup = it }
                        }
                    }
                }
            }
            if (showBar) {
                val pill = RoundedCornerShape(50)
                val itemColors = NavigationBarItemDefaults.colors()
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                        .windowInsetsPadding(bottomInset)
                        .padding(horizontal = 20.dp).padding(bottom = bottomGap).height(barHeight),
                    shape = pill,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, if (dark) colors.outlineVariant else colors.primary),
                    shadowElevation = 8.dp
                ) {
                    // Blur only the slice of the scrolling page behind the pill.
                    if (backdrop != null) {
                        Box(Modifier.fillMaxSize().graphicsLayer {
                            renderEffect = BlurEffect(10.dp.toPx(), 10.dp.toPx(), TileMode.Clamp)
                        }.drawBehind {
                            drawRect(colors.background)
                            val top = backdrop.size.height - size.height - bottomGap.toPx() - bottomInset.getBottom(this)
                            translate((size.width - backdrop.size.width) / 2f, -top) {
                                drawLayer(backdrop)
                            }
                        })
                    }
                    Box(Modifier.fillMaxSize().background(colors.background.copy(alpha = if (backdrop == null) .90f else .58f)))
                    Row(Modifier.selectableGroup().padding(horizontal = 8.dp, vertical = 4.dp)) {
                        val modes = if (journey.active && running) listOf(tab, "Settings")
                            else listOf("Train", "Bus", "Anywhere", "Settings")
                        modes.forEach { mode ->
                            val selected = if (page == "settings") mode == "Settings" else tab == mode
                            Box(
                                Modifier.weight(1f).height(48.dp).clip(pill)
                                    .selectable(selected, role = androidx.compose.ui.semantics.Role.Tab) {
                                        if (mode == "Settings") page = "settings"
                                        else {
                                            tab = mode
                                            page = "home"
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) Box(
                                    Modifier.size(58.dp, 36.dp).background(itemColors.selectedIndicatorColor, pill)
                                        .then(if (dark) Modifier else Modifier.border(1.dp, colors.primary, pill))
                                )
                                Icon(when (mode) {
                                    "Train" -> ImageVector.vectorResource(R.drawable.ic_train_side)
                                    "Bus" -> ImageVector.vectorResource(R.drawable.ic_bus_side)
                                    "Settings" -> Icons.Outlined.Settings
                                    else -> Icons.Outlined.Place
                                }, contentDescription = mode, modifier = Modifier.size(24.dp),
                                    tint = if (selected) itemColors.selectedIconColor else itemColors.unselectedIconColor)
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable internal fun Heading(text: String) {
    Text(text, fontFamily = Editorial, fontStyle = FontStyle.Italic,
        fontSize = 42.sp, lineHeight = 46.sp)
}
@Composable private fun Primary(text: String, enabled: Boolean = true, action: () -> Unit) {
    val palette = MaterialTheme.colorScheme
    Button(onClick = action, enabled = enabled, shape = FieldShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.secondaryContainer, contentColor = palette.onSecondaryContainer,
            disabledContainerColor = palette.secondaryContainer.copy(alpha = .18f),
            disabledContentColor = palette.onSurface.copy(alpha = .62f)
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp)) { Text(text, fontSize = 19.sp) }
}
private fun distance(meters: Double?, miles: Boolean): String {
    if (meters == null) return "—"
    return String.format(Locale.getDefault(), "%.1f %s", meters / if (miles) 1609.344 else 1000.0, if (miles) "mi" else "km")
}

@Composable private fun ActiveJourney(journey: Journey, miles: Boolean, cancel: () -> Unit) {
    var now by remember { mutableLongStateOf(android.os.SystemClock.elapsedRealtime()) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = android.os.SystemClock.elapsedRealtime() } }
    if (journey.simulated) Text("Simulated journey", color = MaterialTheme.colorScheme.primary)
    Heading(journey.destination?.displayName.orEmpty())
    Text("Tracking service active", fontWeight = FontWeight.Bold)
    if (journey.backupAt > 0) Text("Wake me by " + clockLabel(journey.backupAt))
    Readiness()
    HorizontalDivider()
    Text(distance(journey.distanceMeters, miles), fontFamily = Editorial, fontSize = 64.sp, lineHeight = 70.sp)
    val stale = journey.fix?.let { now - it.elapsedMillis > 30_000 } ?: false
    Text(if (stale) "Last known straight-line distance" else "Straight-line distance", fontSize = 16.sp)
    Text("Alarm at " + distance(journey.radiusMeters, miles), fontWeight = FontWeight.Bold)
    val initial = maxOf(journey.initialDistanceMeters ?: journey.radiusMeters * 2, journey.radiusMeters * 1.2)
    val fraction = (1 - (journey.distanceMeters ?: initial) / initial).toFloat().coerceIn(0f, 1f)
    val threshold = (1 - journey.radiusMeters / initial).toFloat().coerceIn(0f, 1f)
    val progress = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = .25f)
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(32.dp).semantics {
        contentDescription = "Distance progress. Alarm at " + distance(journey.radiusMeters, miles)
    }) {
        val inset = 10.dp.toPx()
        val width = size.width - inset * 2
        val center = size.height / 2
        drawLine(trackColor, Offset(inset, center), Offset(inset + width, center), 5.dp.toPx(), StrokeCap.Round)
        drawLine(progress, Offset(inset, center), Offset(inset + width * fraction, center), 5.dp.toPx(), StrokeCap.Round)
        drawCircle(progress, 7.dp.toPx(), Offset(inset + width * fraction, center))
        drawLine(accent, Offset(inset + width * threshold, center - 10.dp.toPx()),
            Offset(inset + width * threshold, center + 10.dp.toPx()), 3.dp.toPx())
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Current")
        Text("Alarm boundary")
        Text("0")
    }
    HorizontalDivider()
    Text(when (journey.state) {
        TripState.ACQUIRING_LOCATION -> "Finding your location"
        TripState.LOCATION_UNAVAILABLE -> journey.message
        else -> if (stale) "Waiting for the next fresh location" else "Location available"
    }, color = if (journey.state == TripState.LOCATION_UNAVAILABLE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
    journey.fix?.let {
        Text("Accuracy ±" + it.accuracyMeters.toInt() + " m")
        Text("Updated " + ((now - it.elapsedMillis).coerceAtLeast(0) / 1000) + " seconds ago")
    }
    Spacer(Modifier.height(16.dp))
    OutlinedButton(onClick = cancel, modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
        shape = RoundedCornerShape(12.dp)) { Text("Cancel journey", fontSize = 18.sp) }
}

@Composable private fun DestinationSearch(stations: List<Destination>, error: String, initialManual: Boolean, timetable: () -> Unit = {}, select: (Destination) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var latitude by rememberSaveable { mutableStateOf("") }
    var longitude by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    val manual = initialManual
    Heading(if (manual) "Coordinates" else "Where should we wake you?")
    if (manual) {
        OutlinedTextField(name, { name = it }, label = { Text("Destination name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(latitude, { latitude = it }, label = { Text("Latitude (−90 to 90)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(longitude, { longitude = it }, label = { Text("Longitude (−180 to 180)") }, modifier = Modifier.fillMaxWidth())
        val lat = latitude.toDoubleOrNull()
        val lon = longitude.toDoubleOrNull()
        val valid = lat != null && lon != null && validCoordinates(lat, lon) && name.isNotBlank()
        if ((latitude.isNotBlank() || longitude.isNotBlank()) && !valid) Text("Enter a name and valid latitude and longitude.")
        Primary("Use destination", valid) { select(Destination(name.trim(), lat!!, lon!!)) }
    } else {
        OutlinedTextField(query, { query = it }, label = { Text("Station name or code") }, shape = FieldShape, singleLine = true,
            modifier = Modifier.fillMaxWidth())
        FindStops(timetable)
        if (error.isNotBlank()) Text(error)
        val matches by key(query, stations) {
            produceState<List<Destination>?>(null) {
                value = if (query.isBlank()) emptyList() else {
                    delay(100)
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        com.stationping.app.data.rankedStations(query, stations, { it.code }, { it.name }).take(25)
                    }
                }
            }
        }
        if (query.isNotBlank() && error.isBlank()) {
            when {
                stations.isEmpty() -> Text("Loading station list…")
                matches == null -> Text("Searching…")
                matches.isNullOrEmpty() -> Text("No matching stations. Try another station name or code.")
            }
        }
        if (!matches.isNullOrEmpty()) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.primary)
                matches.orEmpty().forEach { station ->
                    TravelResult(station.code, station.name) { select(station) }
                }
            }
        }
        Text("Offline station list for quick checks only. Confirm your train stops at your destination on IRCTC. Station coordinates from DataMeet (CC0).", fontSize = 13.sp)
    }
}

private fun clockLabel(time: Long) = java.text.SimpleDateFormat("EEE, d MMM · h:mm a", java.util.Locale.getDefault())
    .format(java.util.Date(time))

@Composable private fun BackupPicker(time: Long, change: (Long) -> Unit) {
    val context = LocalContext.current
    val recovery = remember { com.stationping.app.service.Recovery(context) }
    fun pick() {
        val now = java.util.Calendar.getInstance()
        android.app.TimePickerDialog(context, { _, hour, minute ->
            val next = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, hour)
                set(java.util.Calendar.MINUTE, minute)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(java.util.Calendar.DAY_OF_MONTH, 1)
            }
            change(next.timeInMillis)
        }, now.get(java.util.Calendar.HOUR_OF_DAY), now.get(java.util.Calendar.MINUTE),
            android.text.format.DateFormat.is24HourFormat(context)).show()
    }
    val access = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (recovery.allowed()) pick()
    }
    TravelAction(if (time == 0L) "Set a wake-up time" else "Wake me by " + clockLabel(time)) {
        if (recovery.allowed()) pick()
        else if (android.os.Build.VERSION.SDK_INT >= 31) {
            access.launch(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName)))
        }
    }
    if (time == 0L) {
        Text("Optional. Set a time before starting your journey. The alarm rings at that time only if your location alarm hasn't already rung.", fontSize = 14.sp)
    } else {
        Text("The alarm rings near your destination or at this time, whichever comes first. Tracking then stops.")
        TextButton(onClick = { change(0) }) { Text("Remove wake-up time") }
    }
}

@Composable private fun Readiness() {
    val context = LocalContext.current
    val audio = context.getSystemService(AudioManager::class.java)
    val notifications = context.getSystemService(NotificationManager::class.java)
    if (audio.getStreamVolume(AudioManager.STREAM_ALARM) == 0) Text("Alarm volume is zero. Raise it in system sound settings.")
    if (!notifications.areNotificationsEnabled() || listOf("alarm", "journey", "health").any {
            notifications.getNotificationChannel(it)?.importance == NotificationManager.IMPORTANCE_NONE
        }) Text("Allow notifications for journey status and alarm controls.")
    if (notifications.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL) Text("Do Not Disturb is enabled. Test the alarm before travelling.")
    val power = context.getSystemService(android.os.PowerManager::class.java)
    val restricted = context.getSystemService(android.app.ActivityManager::class.java).isBackgroundRestricted
    val precise = context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    val enabled = context.getSystemService(android.location.LocationManager::class.java).isLocationEnabled
    Text(when {
        !enabled -> "Location is off. Turn it on before travelling."
        !precise -> "Allow precise location when starting your journey."
        else -> "Precise location enabled · Alarm volume " + audio.getStreamVolume(AudioManager.STREAM_ALARM) +
            "/" + audio.getStreamMaxVolume(AudioManager.STREAM_ALARM)
    }, fontSize = 14.sp)
    if (restricted || power.isPowerSaveMode) {
        Text(if (restricted) "Background activity is restricted. Tracking may stop." else "Battery Saver may delay location checks.")
        TravelAction("Review battery settings") {
            context.startActivity(if (restricted) Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
                else Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
        }
    }
}

@Composable private fun SettingsScreen(settings: Preferences, save: (Preferences) -> Unit) {
    val context = LocalContext.current
    val soundPicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            save(settings.copy(sound = uri?.toString().orEmpty()))
        }
    }
    Heading("Settings")
    Text("Appearance", fontWeight = FontWeight.Bold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("System", "Light", "Dark").forEach { theme ->
            FilterChip(selected = settings.theme == theme, onClick = { save(settings.copy(theme = theme)) }, label = { Text(theme) })
        }
    }
    HorizontalDivider()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Location checks", fontWeight = FontWeight.Bold)
        Text("Choose how often to request your location. Saver checks less often to conserve battery.",
            style = MaterialTheme.typography.bodyMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CheckMode.entries.forEach { mode ->
                FilterChip(selected = settings.checkMode == mode,
                    onClick = { save(settings.copy(checkMode = mode)) },
                    label = { Text(mode.label) })
            }
        }
        val mode = settings.checkMode
        val threshold = if (settings.miles) "31 mi" else "50 km"
        val near = if (settings.miles) "6.2 mi" else "10 km"
        Text("Every ${mode.farSeconds} seconds at $threshold or farther. Checks speed up as you approach.",
            style = MaterialTheme.typography.bodyMedium)
        Text("All modes request 5-second checks within $near of the alarm boundary. Android may vary delivery.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    HorizontalDivider()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Vibration", Modifier.weight(1f))
        Switch(settings.vibration, { save(settings.copy(vibration = it)) })
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Use miles", Modifier.weight(1f))
        Switch(settings.miles, { save(settings.copy(miles = it)) })
    }
    Text("Default radius")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { save(settings.copy(radiusKm = settings.radiusKm - 1)) }, enabled = settings.radiusKm > 1) { Icon(Icons.Outlined.Remove, "Decrease default radius") }
        Text(distance(settings.radiusKm * 1000.0, settings.miles))
        IconButton(onClick = { save(settings.copy(radiusKm = settings.radiusKm + 1)) }, enabled = settings.radiusKm < 20) { Icon(Icons.Outlined.Add, "Increase default radius") }
    }
    Column {
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .22f))
        TravelAction("Choose alarm sound", settingsRow = true) {
            soundPicker.launch(Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                    if (settings.sound.isBlank()) RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) else Uri.parse(settings.sound)))
        }
        TravelAction("Alarm volume settings", settingsRow = true) {
            context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS))
        }
        TravelAction("Permissions and app settings", settingsRow = true) {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName)))
        }
    }
    val locationAllowed = androidx.core.content.ContextCompat.checkSelfPermission(context,
        android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    Text("Precise location · " + if (locationAllowed) "Allowed" else "Not allowed")
    Text("Notifications · " + if (context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()) "Allowed" else "Not allowed")
    Column {
        TravelAction("Battery optimization settings", settingsRow = true) {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }
    Text("If your device interrupts journeys, review its battery restrictions. Tracking requires location access and an active foreground service.")
    HorizontalDivider()
    Text("Privacy", fontWeight = FontWeight.Bold)
    Text("Journeys and coordinates stay on this device. StationPing has no account, advertisements or analytics. Recent destinations are stored locally. Removing the app deletes its data.")
    Text("Station database · DataMeet · CC0", fontSize = 14.sp)
    Text("StationPing " + BuildConfig.VERSION_NAME, fontSize = 14.sp)
}

@Composable private fun SimulatorControls(enabled: Boolean, start: (Double, Float, Boolean) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var speed by rememberSaveable { mutableStateOf("600") }
    var accuracy by rememberSaveable { mutableStateOf("18") }
    var outage by rememberSaveable { mutableStateOf(false) }
    var startLatitude by rememberSaveable { mutableStateOf("") }
    var startLongitude by rememberSaveable { mutableStateOf("") }
    var returnTrip by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) { Text("Developer journey simulator") }
    if (expanded) {
        Text("Leave coordinates blank to start 12 km north of the destination.")
        OutlinedTextField(startLatitude, { startLatitude = it }, label = { Text("Starting latitude") })
        OutlinedTextField(startLongitude, { startLongitude = it }, label = { Text("Starting longitude") })
        OutlinedTextField(speed, { speed = it }, label = { Text("Speed in metres per second") })
        OutlinedTextField(accuracy, { accuracy = it }, label = { Text("Accuracy in metres") })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(outage, { outage = it })
            Text("Interrupt signal for 40 seconds")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(returnTrip, { returnTrip = it })
            Text("Return after reaching destination")
        }
        val lat = startLatitude.toDoubleOrNull()
        val lon = startLongitude.toDoubleOrNull()
        val validStart = (startLatitude.isBlank() && startLongitude.isBlank()) ||
            (lat != null && lon != null && validCoordinates(lat, lon))
        val speedValue = speed.toDoubleOrNull()
        val accuracyValue = accuracy.toFloatOrNull()
        Primary("Start simulation", enabled && validStart && speedValue != null && speedValue.isFinite() &&
            speedValue > 0 && accuracyValue != null && accuracyValue.isFinite() && accuracyValue >= 0) {
            JourneySession.simulationLatitude = lat
            JourneySession.simulationLongitude = lon
            JourneySession.simulationReturn = returnTrip
            start(speed.toDouble(), accuracy.toFloat(), outage)
        }
    }
}



@Composable private fun RecentTrips(items: List<Destination>, choose: (Destination) -> Unit) {
    Column {
        Text("Recent destinations", fontFamily = Editorial, fontSize = 28.sp)
        Spacer(Modifier.height(10.dp))
        items.forEach { place ->
            val bus = place.code.startsWith("Bus area")
            val rail = !bus && place.code.isNotBlank()
            val accent = if (bus) Peach else if (rail) Apricot else Color(0xFFABE1CE)
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().clickable { choose(place) }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.size(46.dp).background(accent, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Icon(when {
                        bus -> ImageVector.vectorResource(R.drawable.ic_bus_side)
                        rail -> ImageVector.vectorResource(R.drawable.ic_train_side)
                        else -> Icons.Outlined.Place
                    }, null, tint = Color(0xFF142448))
                }
                Column(Modifier.weight(1f)) {
                    Text(place.name, fontFamily = Editorial, fontSize = 23.sp)
                    Text(when {
                        bus -> place.code.substringBeforeLast(" · ")
                        rail -> "Train · " + place.code
                        else -> "Coordinates · %.4f, %.4f".format(place.latitude, place.longitude)
                    }, style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Outlined.NorthEast, "Use destination", tint = MaterialTheme.colorScheme.primary)
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun FindStops(open: () -> Unit) {
    val palette = MaterialTheme.colorScheme
    OutlinedButton(onClick = open, shape = FieldShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (palette.background == Cream) Color.Black else palette.outline),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 14.dp)) {
        Icon(ImageVector.vectorResource(R.drawable.ic_train_side), null)
        Spacer(Modifier.width(12.dp))
        Text("Find your train stops", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
        Icon(Icons.Outlined.ChevronRight, null)
    }
}



@Composable
internal fun TravelAction(
    label: String,
    enabled: Boolean = true,
    active: Boolean = false,
    settingsRow: Boolean = false,
    action: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    if (settingsRow) {
        Row(
            Modifier.fillMaxWidth().clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = action)
                .heightIn(min = 56.dp).padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, Modifier.weight(1f), fontFamily = Editorial, fontSize = 23.sp, lineHeight = 28.sp)
            Icon(Icons.Outlined.ChevronRight, null, tint = colors.primary, modifier = Modifier.size(20.dp))
        }
        HorizontalDivider(color = colors.onSurface.copy(alpha = .22f))
    } else {
        TextButton(
            onClick = action, enabled = enabled, shape = FieldShape,
            modifier = Modifier.heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = if (active) 16.dp else 0.dp, vertical = 6.dp),
            colors = ButtonDefaults.textButtonColors(
                containerColor = if (active) colors.secondaryContainer else Color.Transparent,
                contentColor = if (active) colors.onSecondaryContainer else colors.primary
            )
        ) {
            Column(Modifier.width(IntrinsicSize.Max)) {
                Text(label, fontFamily = Editorial, fontStyle = FontStyle.Italic, fontSize = 23.sp, lineHeight = 28.sp)
                if (!active) HorizontalDivider(color = LocalContentColor.current.copy(alpha = .72f))
            }
        }
    }
}
