package com.aashir.universe

import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    @Test fun has21UniqueProjects() { assertEquals(21, PROJECTS.size); assertEquals(21, PROJECTS.map { it.repo }.toSet().size) }
    @Test fun everyCategoryIsKnown() { assertTrue(PROJECTS.all { it.category in CATEGORIES }) }
    @Test fun searchByNameAndTech() {
        assertEquals(listOf("gct-lms"), filterProjects(PROJECTS, "supabase", null).map { it.repo })
        assertTrue(filterProjects(PROJECTS, "CIPHER", null).any { it.repo == "Hacker" })
    }
    @Test fun categoryFilter() { assertTrue(filterProjects(PROJECTS, "", "Games").all { it.category == "Games" }) }
    @Test fun emptyQueryReturnsAll() { assertEquals(21, filterProjects(PROJECTS, "  ", null).size) }
    @Test fun githubUrls() { assertEquals("https://github.com/Aashir-Rajpoot/Apk", PROJECTS.first { it.repo == "Apk" }.githubUrl) }
    @Test fun linkAllowlist() {
        assertTrue(isTrustedLink("https://github.com/Aashir-Rajpoot/Apk"))
        assertTrue(isTrustedLink("https://aashir-rajpoot.github.io/x/"))
        assertFalse(isTrustedLink("http://github.com/x"))
        assertFalse(isTrustedLink("https://evil.com/github.com"))
        assertFalse(isTrustedLink("https://github.com.evil.com/"))
        assertFalse(isTrustedLink(null))
    }
    @Test fun apkUrlVerification() {
        val ok = KNOWN_APKS.first()
        assertTrue(isTrustedApkUrl(ok.repo, ok.url))
        assertFalse(isTrustedApkUrl("Hacker", ok.url))
        assertFalse(isTrustedApkUrl("Hacker", "https://github.com/Aashir-Rajpoot/Hacker/releases/download/v0.1.0/x.zip"))
        assertFalse(isTrustedApkUrl("Hacker", "https://evil.com/Aashir-Rajpoot/Hacker/releases/download/v1/x.apk"))
    }
    @Test fun parsesReleaseJsonKeepingOnlyVerifiedApks() {
        val json = """[{"tag_name":"v2","published_at":"2026-01-02T00:00:00Z","draft":false,"assets":[
          {"size":5242880,"browser_download_url":"https://github.com/Aashir-Rajpoot/Apk/releases/download/v2/app.apk"},
          {"size":1,"browser_download_url":"https://github.com/Aashir-Rajpoot/Apk/releases/download/v2/app.zip"},
          {"size":1,"browser_download_url":"https://evil.com/app.apk"}]}]"""
        val r = parseApks("Apk", "Apk", json)
        assertEquals(1, r.size); assertEquals("5.0 MB", r[0].size); assertEquals("2026-01-02", r[0].date)
        assertTrue(parseApks("Apk", "Apk", "not json").isEmpty())
    }
}
