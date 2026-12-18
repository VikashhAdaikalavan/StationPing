package com.stationping.app.ui

import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.stationping.app.BuildConfig
import com.stationping.app.service.JourneySession
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

internal fun newerVersion(candidate: String, current: String): Boolean {
    fun parts(v: String) = v.split('.').map { it.toIntOrNull() ?: -1 }
    val a = parts(candidate)
    val b = parts(current)
    if (a.size != 3 || b.size != 3 || a.any { it < 0 }) return false
    return a.indices.firstOrNull { a[it] != b[it] }?.let { a[it] > b[it] } ?: false
}

private const val repo = "VikashhAdaikalavan/StationPing"
private data class Release(val version: String, val digest: String)
private fun <T> fetch(url: String, read: (java.io.InputStream) -> T): T {
    val connection = URL(url).openConnection() as HttpURLConnection
    return try {
        connection.connectTimeout = 10000
        connection.readTimeout = 20000
        connection.setRequestProperty("User-Agent", "StationPing/" + BuildConfig.VERSION_NAME)
        check(connection.responseCode == 200)
        connection.inputStream.use(read)
    } finally {
        connection.disconnect()
    }
}

private fun latest(): Release? = fetch("https://api.github.com/repos/$repo/releases/latest") { input ->
    val json = JSONObject(input.bufferedReader().readText())
    val tag = json.getString("tag_name")
    require(tag.matches(Regex("v[0-9]+[.][0-9]+[.][0-9]+")) && !json.getBoolean("prerelease") && !json.getBoolean("draft"))
    val version = tag.drop(1)
    if (!newerVersion(version, BuildConfig.VERSION_NAME)) return@fetch null
    val assets = json.getJSONArray("assets")
    val apk = (0 until assets.length()).map { assets.getJSONObject(it) }
        .single { it.getString("name") == "StationPing-$version.apk" }
    val digest = apk.getString("digest")
    require(digest.matches(Regex("sha256:[0-9a-f]{64}")))
    Release(version, digest.drop(7))
}

class UpdateModel(private val app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("updates", 0)
    var automatic by mutableStateOf(prefs.getBoolean("auto", false))
        private set
    private var release by mutableStateOf<Release?>(null)
    val available get() = release?.version
    var busy by mutableStateOf(false)
        private set
    var status by mutableStateOf("")
        private set
    var ready by mutableStateOf(false)
        private set
    private val file = File(app.cacheDir, "updates/StationPing.apk")

    fun toggle(value: Boolean) {
        automatic = value
        prefs.edit().putBoolean("auto", value).apply()
        if (value) checkOnOpen()
    }

    fun checkOnOpen() {
        val age = System.currentTimeMillis() - prefs.getLong("checked", 0)
        if (automatic && age !in 0L until 86_400_000L) refresh()
    }

    fun refresh() {
        if (busy || JourneySession.running.value) return
        busy = true
        status = "Checking GitHub…"
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { latest() }
                if (release != result) ready = false
                release = result
                prefs.edit().putLong("checked", System.currentTimeMillis())
                    .putString("version", result?.version).putString("digest", result?.digest).apply()
                status = if (result == null) "You’re up to date." else "Update available"
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                status = "Couldn’t check GitHub. Try again later."
            } finally { busy = false }
        }
    }

    init {
        val cached = prefs.getString("version", null)
        if (cached != null && newerVersion(cached, BuildConfig.VERSION_NAME)) {
            release = Release(cached, prefs.getString("digest", null).orEmpty())
        }
    }

    fun download() {
        val update = release ?: return
        if (busy || JourneySession.running.value) return
        busy = true
        status = "Downloading and verifying…"
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    file.parentFile?.mkdirs()
                    val hash = MessageDigest.getInstance("SHA-256")
                    fetch("https://github.com/$repo/releases/download/v${update.version}/StationPing-${update.version}.apk") { input ->
                        file.outputStream().use { output ->
                            val buffer = ByteArray(32768)
                            var total = 0
                            while (true) {
                                ensureActive()
                                val count = input.read(buffer)
                                if (count < 0) break
                                total += count
                                require(total <= 100_000_000)
                                hash.update(buffer, 0, count)
                                output.write(buffer, 0, count)
                            }
                        }
                    }
                    require(hash.digest().joinToString("") { "%02x".format(it) } == update.digest)
                    val pm = app.packageManager
                    val flags = PackageManager.GET_SIGNING_CERTIFICATES
                    val archive = requireNotNull(pm.getPackageArchiveInfo(file.path, flags))
                    val installed = pm.getPackageInfo(app.packageName, flags)
                    require(archive.packageName == app.packageName && archive.versionName == update.version)
                    require(archive.longVersionCode > installed.longVersionCode)
                    require(archive.signingInfo!!.apkContentsSigners.toSet() == installed.signingInfo!!.apkContentsSigners.toSet())
                }
                ready = true
                status = "Verified. Install when you’re ready."
            } catch (e: Exception) {
                file.delete()
                if (e is CancellationException) throw e
                status = "Download or verification failed. Keep your current version and retry."
            } finally { busy = false }
        }
    }

    fun install(context: android.content.Context) {
        if (!ready || JourneySession.running.value) return
        if (!file.exists()) {
            ready = false
            status = "Download expired. Please download again."
            return
        }
        try {
            if (!app.packageManager.canRequestPackageInstalls()) {
                status = "Allow installs from StationPing, then return and tap Install."
                context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + app.packageName)))
                return
            }
            val uri = FileProvider.getUriForFile(app, app.packageName + ".updates", file)
            context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        } catch (_: RuntimeException) { status = "Android couldn’t open the installer." }
    }
}

@Composable
internal fun UpdateSettings(model: UpdateModel, running: Boolean) {
    val context = LocalContext.current
    HorizontalDivider()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Check for updates automatically", Modifier.weight(1f))
        Switch(model.automatic, model::toggle)
    }
    Text("Checks GitHub when you open the app, once a day. Downloads start only when you choose.", style = MaterialTheme.typography.bodySmall)
    if (running) Text("Finish your journey before updating.")
    else {
        if (model.status.isNotBlank()) Text(model.status)
        TravelAction("Check for updates", enabled = !model.busy) { model.refresh() }
        model.available?.let { version ->
            if (model.ready) Button(enabled = !model.busy, onClick = { model.install(context) }) { Text("Install $version") }
            else Button(enabled = !model.busy, onClick = model::download) { Text("Download $version") }
        }
    }
}
