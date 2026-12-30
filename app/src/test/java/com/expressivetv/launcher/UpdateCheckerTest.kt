package com.expressivetv.launcher

import com.expressivetv.launcher.system.GitHubReleaseParser
import com.expressivetv.launcher.system.SemanticVersionComparator
import com.expressivetv.launcher.ui.LauncherViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun comparesSemanticVersionsCorrectly() {
        assertTrue(SemanticVersionComparator.isNewer("v1.0.1", "1.0.0"))
        assertTrue(SemanticVersionComparator.isNewer("v1.0.10", "1.0.2"))
        assertTrue(SemanticVersionComparator.isNewer("v1.1.0", "1.0.99"))
        assertTrue(SemanticVersionComparator.isNewer("v2.0.0", "1.9.9"))
        assertFalse(SemanticVersionComparator.isNewer("v1.0.0", "1.0.0"))
        assertFalse(SemanticVersionComparator.isNewer("v1.0.0", "1.0.1"))
        assertFalse(SemanticVersionComparator.isNewer("invalid", "1.0.0"))
    }

    @Test
    fun parsesGitHubReleaseJsonAndExtractsApkAsset() {
        val sampleJson = """
            {
              "tag_name": "v1.0.2",
              "name": "ExpressiveTV Launcher v1.0.2",
              "body": "- Added in-app updates\n- Added onboarding",
              "html_url": "https://github.com/dipfas18899-hash/ExpressiveTV-Launcher/releases/tag/v1.0.2",
              "assets": [
                {
                  "name": "checksums.txt",
                  "browser_download_url": "https://github.com/example/checksums.txt",
                  "size": 128
                },
                {
                  "name": "app-debug.apk",
                  "browser_download_url": "https://github.com/dipfas18899-hash/ExpressiveTV-Launcher/releases/download/v1.0.2/app-debug.apk",
                  "size": 18377227,
                  "digest": "sha256:3ab5987ccc7ce3406f6d733b2e53a33992fa69f832c2a4bcfe086ec47388542e"
                }
              ]
            }
        """.trimIndent()

        val release = GitHubReleaseParser.parseLatestRelease(sampleJson).getOrThrow()
        assertEquals("v1.0.2", release.tagName)
        assertEquals("1.0.2", release.versionName)
        assertNotNull(release.apkAsset)
        assertEquals("app-debug.apk", release.apkAsset?.name)
        assertEquals(18377227L, release.apkAsset?.sizeBytes)
        assertEquals(
            "3ab5987ccc7ce3406f6d733b2e53a33992fa69f832c2a4bcfe086ec47388542e",
            release.apkAsset?.sha256Digest
        )
    }

    @Test
    fun snoozeTimerSuppressesUntilExpiryThenReshows() {
        val sampleJson = """{"tag_name":"v1.0.2","name":"v1.0.2","body":"","html_url":"","assets":[]}"""
        val release = GitHubReleaseParser.parseLatestRelease(sampleJson).getOrThrow()
        val now = 1_000_000L
        val tenMinLater = now + 10L * 60_000L

        assertFalse(
            LauncherViewModel.shouldShowUpdateModal(
                release = release,
                snoozedTag = "v1.0.2",
                snoozeUntilMillis = tenMinLater,
                nowMillis = now + 5L * 60_000L,
                manualRequest = false
            )
        )
        assertTrue(
            LauncherViewModel.shouldShowUpdateModal(
                release = release,
                snoozedTag = "v1.0.2",
                snoozeUntilMillis = tenMinLater,
                nowMillis = tenMinLater,
                manualRequest = false
            )
        )
        // Manual check always shows modal even during snooze
        assertTrue(
            LauncherViewModel.shouldShowUpdateModal(
                release = release,
                snoozedTag = "v1.0.2",
                snoozeUntilMillis = tenMinLater,
                nowMillis = now + 1_000L,
                manualRequest = true
            )
        )
        // Newer release breaks snooze for older tag
        val newer = release.copy(tagName = "v1.0.3", versionName = "1.0.3")
        assertTrue(
            LauncherViewModel.shouldShowUpdateModal(
                release = newer,
                snoozedTag = "v1.0.2",
                snoozeUntilMillis = tenMinLater,
                nowMillis = now + 1_000L,
                manualRequest = false
            )
        )
    }
}
