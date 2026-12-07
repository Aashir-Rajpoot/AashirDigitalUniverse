package com.aashir.universe

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

fun openSafe(ctx: Context, url: String?) {
    if (!isTrustedLink(url)) {
        Toast.makeText(ctx, "Blocked: link is outside the trusted-domain allowlist", Toast.LENGTH_LONG).show(); return
    }
    try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    catch (e: Exception) { Toast.makeText(ctx, "No app can open this link", Toast.LENGTH_SHORT).show() }
}

fun startDownload(ctx: Context, a: ApkAsset) {
    if (!isTrustedApkUrl(a.repo, a.url)) {
        Toast.makeText(ctx, "Blocked: not a verified APK release URL", Toast.LENGTH_LONG).show(); return
    }
    val req = DownloadManager.Request(Uri.parse(a.url))
        .setTitle("${a.app} ${a.version}")
        .setMimeType("application/vnd.android.package-archive")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "${a.repo}-${a.version}.apk")
    ctx.getSystemService(DownloadManager::class.java).enqueue(req)
    Toast.makeText(ctx, "Download started — tap the notification when done to install", Toast.LENGTH_LONG).show()
}

@Composable
fun Orb(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "orb")
    val a by t.animateFloat(0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart), label = "a")
    Canvas(modifier) {
        val c = center; val r = size.minDimension / 2
        drawCircle(Brush.radialGradient(listOf(Purple.copy(.55f), Blue.copy(.18f), Color.Transparent), c, r), r, c)
        rotate(a, c) {
            drawCircle(Silver.copy(.5f), r * .62f, c, style = Stroke(2f))
            drawCircle(Purple, 6.dp.toPx(), Offset(c.x + r * .62f, c.y))
        }
        rotate(-a * .6f, c) {
            drawCircle(Blue.copy(.5f), r * .85f, c, style = Stroke(1.5f))
            drawCircle(Blue, 4.dp.toPx(), Offset(c.x, c.y - r * .85f))
        }
    }
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { delay(1900); onDone() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Orb(Modifier.size(320.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("AASHIR", fontSize = 40.sp, fontWeight = FontWeight.Black, letterSpacing = 10.sp)
            Text("DIGITAL UNIVERSE", fontSize = 14.sp, letterSpacing = 6.sp, color = Silver)
        }
        Text("One Creator. 21 Projects. One Digital Universe.", fontSize = 12.sp, color = Silver,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp))
    }
}

@Composable
fun Tag(text: String, accent: Boolean = false) {
    Surface(shape = RoundedCornerShape(50), color = if (accent) Purple.copy(.22f) else MaterialTheme.colorScheme.surfaceVariant) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 11.sp,
            color = if (accent) Color(0xFFC4B5FD) else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProjectCard(p: Project, onOpen: (Project) -> Unit) {
    Card(onClick = { onOpen(p) }, Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(.5f))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Tag(p.category, true); Text(p.status, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(p.name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(p.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(p.tech) { Tag(it) } }
        }
    }
}

@Composable
fun HomeScreen(onNav: (Int) -> Unit, onOpen: (Project) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                Orb(Modifier.fillMaxSize())
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${PROJECTS.size}", fontSize = 64.sp, fontWeight = FontWeight.Black)
                    Text("PROJECTS", letterSpacing = 6.sp, color = Silver, fontSize = 12.sp)
                }
            }
        }
        item {
            Text("AASHIR DIGITAL UNIVERSE", fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Spacer(Modifier.height(6.dp))
            Text("Welcome. This is the home of Aashir Rajpoot's work — ${PROJECTS.size} GitHub projects by Muhammad Aashir Abbas, " +
                "from web apps and security training to desktop tools, in one place.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton({ onNav(1) }, Modifier.weight(1f)) { Text("Projects") }
                FilledTonalButton({ onNav(2) }, Modifier.weight(1f)) { Text("Downloads") }
                FilledTonalButton({ onNav(3) }, Modifier.weight(1f)) { Text("About") }
            }
        }
        item { Text("FEATURED", letterSpacing = 4.sp, fontSize = 12.sp, color = Silver) }
        val featured = listOf("muhammadaashirabbas", "Hacker", "gct-lms", "DropCode-P2P")
        items(PROJECTS.filter { it.repo in featured }) { ProjectCard(it, onOpen) }
    }
}

@Composable
fun ProjectsScreen(onOpen: (Project) -> Unit) {
    var query by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf<String?>(null) }
    val list = filterProjects(PROJECTS, query, cat)
    Column {
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            placeholder = { Text("Search projects, tech, keywords") }, singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, null) })
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(cat == null, { cat = null }, { Text("All") }) }
            items(CATEGORIES) { c -> FilterChip(cat == c, { cat = if (cat == c) null else c }, { Text(c) }) }
        }
        Text("${list.size} of ${PROJECTS.size} projects", Modifier.padding(20.dp, 10.dp), fontSize = 12.sp, color = Silver)
        if (list.isEmpty()) Text("No projects match your search.", Modifier.padding(20.dp))
        LazyColumn(contentPadding = PaddingValues(20.dp, 0.dp, 20.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list, key = { it.repo }) { ProjectCard(it, onOpen) }
        }
    }
}

@Composable
fun DetailScreen(p: Project, apks: List<ApkAsset>, api: GitHubApi, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var live by remember(p.repo) { mutableStateOf<RepoLive?>(null) }
    LaunchedEffect(p.repo) {
        live = withContext(Dispatchers.IO) { api.get("/repos/$OWNER/${p.repo}").body?.let(::parseRepo) }
    }
    val myApks = apks.filter { it.repo == p.repo }
    val demo = live?.homepage?.takeIf { isTrustedLink(it) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") }
        Tag(p.category, true)
        Text(p.name, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text(p.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("STATUS", letterSpacing = 4.sp, fontSize = 12.sp, color = Silver); Text(p.status)
        Text("TECH STACK", letterSpacing = 4.sp, fontSize = 12.sp, color = Silver)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(p.tech) { Tag(it) } }
        live?.let {
            Text("LIVE FROM GITHUB", letterSpacing = 4.sp, fontSize = 12.sp, color = Silver)
            Text(listOfNotNull(it.language?.let { l -> "Main language: $l" }, "Last push: ${it.pushed}",
                "Stars: ${it.stars}", it.license?.takeIf { l -> l != "NOASSERTION" }?.let { l -> "License: $l" }).joinToString("\n"))
        }
        Button({ openSafe(ctx, p.githubUrl) }, Modifier.fillMaxWidth()) { Text("Open on GitHub") }
        if (demo != null) OutlinedButton({ openSafe(ctx, demo) }, Modifier.fillMaxWidth()) { Text("Live demo") }
        else Text("Live demo: none listed in the repository's GitHub homepage field.", fontSize = 12.sp, color = Silver)
        myApks.forEach { a ->
            FilledTonalButton({ startDownload(ctx, a) }, Modifier.fillMaxWidth()) { Text("Download APK ${a.version} (${a.size})") }
        }
        if (myApks.isEmpty()) Text("APK: not available — no APK release exists for this repository.", fontSize = 12.sp, color = Silver)
    }
}

@Composable
fun DownloadsScreen(online: Boolean, api: GitHubApi, apks: List<ApkAsset>, onApks: (List<ApkAsset>) -> Unit) {
    val ctx = LocalContext.current
    var loading by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(tick, online) {
        if (!online) { note = "You're offline — showing the last verified list."; return@LaunchedEffect }
        loading = true
        val (l, n) = withContext(Dispatchers.IO) { discoverApks(api) }
        onApks(l); note = n; loading = false
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("DOWNLOADS CENTER", fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("Only APK files published as GitHub Releases in the Aashir-Rajpoot account are listed.", fontSize = 13.sp, color = Silver)
        }
        if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        note?.let { n -> item { Text(n, fontSize = 12.sp, color = Color(0xFFFBBF24)); if (online) TextButton({ tick++ }) { Text("Retry") } } }
        items(apks, key = { it.url }) { a ->
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Purple.copy(.5f))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(a.app, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Version ${a.version}  •  ${a.size}  •  Released ${a.date}", fontSize = 12.sp, color = Silver)
                    Button({ startDownload(ctx, a) }) { Text("Download APK") }
                }
            }
        }
        item {
            val none = PROJECTS.filter { p -> apks.none { it.repo == p.repo } }
            Text("No APK available (${none.size} repositories)", fontWeight = FontWeight.SemiBold)
            Text(none.joinToString(", ") { it.name }, fontSize = 12.sp, color = Silver)
        }
        item {
            Text("INSTALL", letterSpacing = 4.sp, fontSize = 12.sp, color = Silver)
            Text("1. Tap Download APK and wait for the notification.\n2. Tap it to open the installer.\n" +
                "3. If asked, allow installs from your browser/Files app for this one install, then revoke it.\n" +
                "4. Only install APKs you downloaded from this screen.", fontSize = 13.sp)
        }
    }
}

@Composable
fun AboutScreen() {
    val ctx = LocalContext.current
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("ABOUT", fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Text("Muhammad Aashir Abbas", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Brand: Aashir Rajpoot", color = Silver)
        Text("One Creator. 21 Projects. One Digital Universe.", color = Purple)
        Text("This collection spans static and progressive web apps, a Next.js/Supabase college LMS, a WebRTC file-transfer tool, " +
            "a defensive SOC training platform, Electron desktop apps and Android builds — ${PROJECTS.size} repositories in total, " +
            "each listed with the description and stack verified from its own repository.")
        Text("Categories: " + CATEGORIES.joinToString(", ") + ".", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button({ openSafe(ctx, "https://github.com/$OWNER") }) { Text("GitHub profile") }
    }
}

@Composable
fun SettingsScreen(dark: Boolean, onDark: (Boolean) -> Unit, api: GitHubApi) {
    val ctx = LocalContext.current
    val ver = remember { try { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName } catch (e: Exception) { "?" } }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("SETTINGS", fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark theme", Modifier.weight(1f)); Switch(dark, onDark)
        }
        OutlinedButton({ api.clear(); Toast.makeText(ctx, "Cache cleared", Toast.LENGTH_SHORT).show() }) { Text("Clear GitHub cache") }
        Text("App information", fontWeight = FontWeight.SemiBold)
        Text("AASHIR DIGITAL UNIVERSE v$ver\nDeveloper: Muhammad Aashir Abbas\nPermissions: Internet, network state (storage only on Android 8–9 for downloads)\n" +
            "Network: HTTPS only. Links open only for github.com and *.github.io.", fontSize = 13.sp, color = Silver)
    }
}
