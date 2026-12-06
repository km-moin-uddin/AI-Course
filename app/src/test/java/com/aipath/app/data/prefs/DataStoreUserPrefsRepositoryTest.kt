package com.aipath.app.data.prefs

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataStoreUserPrefsRepositoryTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val repo by lazy {
        DataStoreUserPrefsRepository(
            PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(tmp.root, "user_prefs.preferences_pb") },
            ),
        )
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun firstRunHasDefaults() = runBlocking {
        val prefs = repo.prefs.first()
        assertFalse(prefs.onboardingDone)
        assertEquals("earn", prefs.goal)
        assertEquals(10, prefs.dailyMinutes)
        assertEquals(20 * 60, prefs.reminderTimeMinutes)
        assertTrue(prefs.reminderEnabled)
        assertTrue(prefs.interests.isEmpty())
    }

    @Test
    fun savesOnboardingChoices() = runBlocking {
        repo.update { it.copy(goal = "study") }
        repo.update {
            it.copy(
                interests = setOf("video", "english"),
                dailyMinutes = 15,
                reminderEnabled = false,
                onboardingDone = true,
            )
        }
        val prefs = repo.prefs.first()
        assertTrue(prefs.onboardingDone)
        assertEquals("study", prefs.goal)
        assertEquals(setOf("video", "english"), prefs.interests)
        assertEquals(15, prefs.dailyMinutes)
        assertFalse(prefs.reminderEnabled)
    }

    @Test
    fun invalidStoredValuesFallBackToDefaults() = runBlocking {
        repo.update { it.copy(dailyMinutes = 7, reminderTimeMinutes = 99_999) }
        val prefs = repo.prefs.first()
        assertEquals(10, prefs.dailyMinutes)
        assertEquals(20 * 60, prefs.reminderTimeMinutes)
    }
}
