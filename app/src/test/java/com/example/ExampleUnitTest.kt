package com.example

import com.example.data.GitHubUpdateRepository
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun githubRepoSlugNormalization_handlesFormatsSafely() {
        assertEquals(
            "openai/win11-launcher",
            GitHubUpdateRepository.normalizeGitHubRepoSlug("openai/win11-launcher")
        )
        assertEquals(
            "openai/win11-launcher",
            GitHubUpdateRepository.normalizeGitHubRepoSlug("https://github.com/openai/win11-launcher.git")
        )
        assertEquals(
            "openai/win11-launcher",
            GitHubUpdateRepository.normalizeGitHubRepoSlug("github.com/openai/win11-launcher/")
        )
        assertNull(GitHubUpdateRepository.normalizeGitHubRepoSlug("invalid-repo"))
        assertNull(GitHubUpdateRepository.normalizeGitHubRepoSlug("   "))
    }

    @Test
    fun semanticVersionComparison_detectsNewerReleases() {
        assertTrue(GitHubUpdateRepository.compareSemanticVersions("1.0", "v1.1.0") > 0)
        assertTrue(GitHubUpdateRepository.compareSemanticVersions("1.2.3", "v2.0") > 0)
        assertEquals(0, GitHubUpdateRepository.compareSemanticVersions("1.0.0", "v1.0"))
        assertTrue(GitHubUpdateRepository.compareSemanticVersions("2.0.0", "v1.9.9") < 0)
    }

    @Test
    fun workProfileAppKey_isUniqueAndBackwardCompatible() {
        val personal = com.example.model.InstalledApp(
            packageName = "com.example.mail",
            activityName = ".MainActivity",
            label = "Mail",
            icon = null,
            isWorkProfile = false,
            userSerialNumber = 0L
        )
        val work = com.example.model.InstalledApp(
            packageName = "com.example.mail",
            activityName = ".MainActivity",
            label = "Mail",
            icon = null,
            isWorkProfile = true,
            userSerialNumber = 10L
        )
        val secondWorkProfile = work.copy(userSerialNumber = 11L)

        assertEquals("com.example.mail", personal.appKey)
        assertEquals("work:10:com.example.mail", work.appKey)
        assertNotEquals(personal.appKey, work.appKey)
        assertNotEquals(work.appKey, secondWorkProfile.appKey)

        val map = listOf(personal, work, secondWorkProfile).associateBy { it.appKey }
        assertEquals(3, map.size)
        assertSame(personal, map["com.example.mail"])
        assertSame(work, map["work:10:com.example.mail"])
    }
}

