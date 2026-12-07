package com.aashir.universe

const val OWNER = "Aashir-Rajpoot"

data class Project(
    val repo: String,
    val name: String,
    val description: String,
    val category: String,
    val tech: List<String>,
    val status: String,
) {
    val githubUrl get() = "https://github.com/$OWNER/$repo"
}

val CATEGORIES = listOf("Portfolio", "Web", "Security", "Tools", "Games", "Education", "Desktop", "Android")

/** Facts below come from each repository's README / file tree / releases feed (checked Dec 2026). */
val PROJECTS = listOf(
    Project("muhammadaashirabbas", "Aashir X — Digital Universe",
        "Living interface for Muhammad Aashir Abbas: local time, live weather and approximate location drive a shifting atmosphere; six projects are presented as experiences.",
        "Portfolio", listOf("HTML", "CSS", "JavaScript", "PWA"), "Release published (APK + Windows)"),
    Project("Aashirrajpootdictionary", "Aashir Rajpoot Dictionary",
        "Static word-collection site with category pages (academic, advanced, beautiful, emotional words) backed by JSON word lists. No README in the repo.",
        "Education", listOf("HTML", "JavaScript", "JSON"), "Source only"),
    Project("Aashir-Portfolio", "Aashir Portfolio",
        "Static portfolio containing skill-certificate PDFs (Amazon FBA, PPC, Meta Ads, SEO, Graphic Design, Branding, UI/UX, AI Tools, Frontend). No README.",
        "Portfolio", listOf("HTML", "CSS", "PDF assets"), "Source only"),
    Project("SOC-Analyst-By-Aashir-Rajpoot", "SOC Operations Training Platform",
        "Defensive-only SOC analyst training: thirty sequential investigations on fictional telemetry, a master assessment and an unlockable analyst book. Runs fully in the browser.",
        "Security", listOf("HTML", "JavaScript", "Python (build script)"), "Source only"),
    Project("goodmornig", "Good Morning",
        "Static web project (index, app.js, styles, images list). No README, so no further description is claimed.",
        "Web", listOf("HTML", "CSS", "JavaScript"), "Source only"),
    Project("Apk", "Apk (Android build starter)",
        "Kotlin Android source (MainActivity, SprinkleView) with a GitHub Actions workflow that builds a debug APK; README is in Roman Urdu.",
        "Android", listOf("Kotlin", "Gradle", "GitHub Actions"), "Source only (build via Actions)"),
    Project("Hacker", "CIPHERLOCK",
        "Fullscreen Electron app that makes your screen look like a hacker command center. Visual simulation only: no real attacks, no system changes.",
        "Desktop", listOf("Electron", "JavaScript"), "Release published (desktop zip)"),
    Project("Tourch", "Tourch", "Single-page HTML project. No README.", "Tools", listOf("HTML"), "Source only"),
    Project("Iloveyou", "I Love You", "Single-page HTML project. No README.", "Web", listOf("HTML"), "Source only"),
    Project("DropCode-P2P", "DropCode — P2P File Transfer",
        "Send a file, get a 5-digit code; the receiver enters it and the file streams directly between browsers over WebRTC, never touching a server.",
        "Tools", listOf("WebRTC", "JavaScript", "Cloudflare Worker"), "Source only"),
    Project("Ghost-in-the-PC", "Ghost in the PC", "Static web project (HTML, CSS, JS). No README.",
        "Web", listOf("HTML", "CSS", "JavaScript"), "Source only"),
    Project("hack", "hack", "Single-page HTML project. No README.", "Web", listOf("HTML"), "Source only"),
    Project("8ballpool", "8 Ball Pool",
        "JavaScript game project organised in modules (avatars, cues, daily bonus, game screen). Fix notes in README-FIXES.md.",
        "Games", listOf("HTML", "CSS", "JavaScript"), "Source only"),
    Project("Happy-Birthday-Dear", "Happy Birthday Dear", "Single-page HTML project. No README.",
        "Web", listOf("HTML"), "Source only"),
    Project("aashir-expense-tracker", "Aashir Expense Tracker",
        "Expense tracker web app with a web manifest and service worker (installable/offline-capable PWA files present). No README.",
        "Tools", listOf("HTML", "CSS", "JavaScript", "PWA"), "Source only"),
    Project("quranread", "QuranRead",
        "Peaceful, distraction-free Qur'an reading web app in pure HTML/CSS/JavaScript with ES modules and a service worker; no build step.",
        "Education", listOf("HTML", "CSS", "JavaScript (ES modules)"), "Source only"),
    Project("gct-lms", "GCT College LMS",
        "Learning Management System for a college with separate admin and student portals, bulk Excel/CSV import with automatic roll numbers, subjects and class announcements.",
        "Education", listOf("Next.js 16", "TypeScript", "Tailwind 4", "Supabase"), "Source only"),
    Project("Record-by-aashir", "Record by Aashir",
        "Screen-recording desktop app (Recordly branding) for macOS, Windows and Linux; AGPL-3.0 licensed.",
        "Desktop", listOf("Electron", "TypeScript"), "Source only"),
    Project("muhammad-arish-portfolio", "Muhammad Arish Portfolio",
        "Static portfolio site for Muhammad Arish, a freelance lead-generation, data-entry and virtual-assistant specialist.",
        "Portfolio", listOf("HTML", "CSS", "JavaScript"), "Source only"),
    Project("AashirRajpoot-Weather", "AashirRajpoot Weather",
        "Cinematic weather dashboard: current conditions, hourly and 7-day forecasts, geolocation, favorites, unit switching, theming and an offline-ready PWA.",
        "Tools", listOf("HTML", "CSS", "JavaScript", "PWA"), "Source only"),
    Project("aashirgallery", "Aashir Gallery", "Static image gallery (HTML, CSS, JS, images). README is a plain text file.",
        "Portfolio", listOf("HTML", "CSS", "JavaScript"), "Source only"),
)

fun filterProjects(list: List<Project>, query: String, category: String?): List<Project> {
    val q = query.trim().lowercase()
    return list.filter { p ->
        (category == null || p.category == category) &&
            (q.isEmpty() || p.name.lowercase().contains(q) || p.repo.lowercase().contains(q) ||
                p.description.lowercase().contains(q) || p.tech.any { it.lowercase().contains(q) })
    }
}

data class ApkAsset(
    val app: String, val repo: String, val version: String,
    val size: String, val date: String, val url: String,
)

/** Only github.com release downloads of a known repo ending in .apk are trusted. */
fun isTrustedApkUrl(repo: String, url: String): Boolean =
    url.startsWith("https://github.com/$OWNER/$repo/releases/download/") && url.endsWith(".apk") &&
        PROJECTS.any { it.repo == repo }

/** Verified at build time from the repo's releases page (v1.0.0, 4.8 MB). Used as offline fallback. */
val KNOWN_APKS = listOf(
    ApkAsset("AASHIR Portfolio", "muhammadaashirabbas", "v1.0.0", "4.8 MB", "2026-08-24",
        "https://github.com/$OWNER/muhammadaashirabbas/releases/download/v1.0.0/AASHIR-Portfolio.apk")
)

private val TRUSTED_HOSTS = setOf("github.com", "raw.githubusercontent.com")
fun isTrustedLink(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    return try {
        val u = java.net.URI(url)
        u.scheme == "https" && u.host != null && (u.host in TRUSTED_HOSTS || u.host.endsWith(".github.io"))
    } catch (e: Exception) { false }
}
