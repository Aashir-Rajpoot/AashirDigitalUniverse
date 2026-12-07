package com.aashir.universe

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { UniverseApp() }
    }
}

private fun isOnline(cm: ConnectivityManager): Boolean =
    cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true

@Composable
fun rememberOnline(): Boolean {
    val cm = LocalContext.current.getSystemService(ConnectivityManager::class.java)
    var on by remember { mutableStateOf(isOnline(cm)) }
    DisposableEffect(cm) {
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { on = true }
            override fun onLost(network: Network) { on = isOnline(cm) }
        }
        cm.registerDefaultNetworkCallback(cb)
        onDispose { cm.unregisterNetworkCallback(cb) }
    }
    return on
}

@Composable
fun UniverseApp() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("settings", 0) }
    val api = remember { GitHubApi(ctx) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
    var splash by remember { mutableStateOf(true) }
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Project?>(null) }
    var apks by remember { mutableStateOf(KNOWN_APKS) }
    val online = rememberOnline()

    UniverseTheme(dark) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (splash) SplashScreen { splash = false }
            else {
                BackHandler(enabled = selected != null || tab != 0) { if (selected != null) selected = null else tab = 0 }
                Scaffold(containerColor = Color.Transparent, bottomBar = {
                    if (selected == null) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        listOf<Pair<String, ImageVector>>("Home" to Icons.Default.Home, "Projects" to Icons.Default.Star,
                            "Downloads" to Icons.Default.KeyboardArrowDown, "About" to Icons.Default.Info,
                            "Settings" to Icons.Default.Settings).forEachIndexed { i, (label, icon) ->
                            NavigationBarItem(tab == i, { tab = i }, { Icon(icon, label) }, label = { Text(label, maxLines = 1) })
                        }
                    }
                }) { pad ->
                    Column(Modifier.padding(pad)) {
                        if (!online) Text("Offline — showing bundled project data", Modifier.fillMaxWidth().background(Color(0xFF7C2D12)).padding(8.dp),
                            color = Color.White)
                        Crossfade(selected?.repo ?: "tab$tab", label = "nav") {
                            val sel = selected
                            if (sel != null) DetailScreen(sel, apks, api) { selected = null }
                            else when (tab) {
                                0 -> HomeScreen({ tab = it }, { selected = it })
                                1 -> ProjectsScreen { selected = it }
                                2 -> DownloadsScreen(online, api, apks) { apks = it }
                                3 -> AboutScreen()
                                else -> SettingsScreen(dark, { dark = it; prefs.edit().putBoolean("dark", it).apply() }, api)
                            }
                        }
                    }
                }
            }
        }
    }
}
