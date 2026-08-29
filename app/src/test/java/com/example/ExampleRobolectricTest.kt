package com.example

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.ReminderRepository
import com.example.model.Category
import com.example.model.Priority
import com.example.model.Reminder
import com.example.model.SubTask
import com.example.viewmodel.ReminderViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Application
    private lateinit var database: AppDatabase
    private lateinit var repository: ReminderRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext<Application>()
        // In-memory Room database for testing
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ReminderRepository(database.reminderDao(), context)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read string from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("Memora", appName)
    }

    @Test
    fun `create new category with custom color and verify persistence`() {
        val customColor = Category.PRESET_PALETTE_COLORS[2] // Cyan
        val newCategory = Category(
            id = "travel_trips",
            name = "Travel & Trips",
            colorHex = customColor,
            iconKey = "travel"
        )
        repository.addCategory(newCategory)

        val allCategories = repository.getAllCategories()
        val found = allCategories.find { it.id == "travel_trips" }
        assertNotNull("Category should be created", found)
        assertEquals("Travel & Trips", found?.name)
        assertEquals(customColor, found?.colorHex)
        assertEquals("travel", found?.iconKey)
    }

    @Test
    fun `rename existing category and assign custom color from preset palette`() {
        // First add category
        val initialCategory = Category(
            id = "hobby_art",
            name = "Art & Drawing",
            colorHex = Category.PRESET_PALETTE_COLORS[0],
            iconKey = "ideas"
        )
        repository.addCategory(initialCategory)

        // Rename and change color
        val newColor = Category.PRESET_PALETTE_COLORS[4] // Emerald
        val updatedCategory = initialCategory.copy(
            name = "Digital Painting",
            colorHex = newColor,
            iconKey = "star"
        )
        repository.updateCategory(updatedCategory)

        val allCategories = repository.getAllCategories()
        val found = allCategories.find { it.id == "hobby_art" }
        assertNotNull("Category should exist", found)
        assertEquals("Digital Painting", found?.name)
        assertEquals(newColor, found?.colorHex)
        assertEquals("star", found?.iconKey)
    }

    @Test
    fun `delete category and reassign reminders to fallback category`() = runBlocking {
        val tempCat = Category(id = "temporary_cat", name = "Temporary", colorHex = 0xFF123456, iconKey = "folder")
        repository.addCategory(tempCat)

        val reminder = Reminder(
            id = 101L,
            title = "Task in temp category",
            categoryId = "temporary_cat"
        )
        repository.insertReminder(reminder)

        // Delete temporary category and reassign to personal
        repository.deleteCategoryAndReassign("temporary_cat", fallbackId = "personal")

        val categoriesAfter = repository.getAllCategories()
        assertFalse("Category should be deleted", categoriesAfter.any { it.id == "temporary_cat" })

        val updatedReminder = repository.getReminderById(101L)
        assertNotNull(updatedReminder)
        assertEquals("personal", updatedReminder?.categoryId)
    }

    @Test
    fun `reset streak to 0 and verify value`() {
        repository.setStreakDays(7)
        assertEquals(7, repository.streakDays.value)

        repository.resetStreakToZero()
        assertEquals(0, repository.streakDays.value)
    }

    @Test
    fun `reset all reminders as new uncompletes all tasks and subtasks`() = runBlocking {
        val completedReminder = Reminder(
            id = 201L,
            title = "Completed Project Task",
            isCompleted = true,
            completedAtMillis = System.currentTimeMillis(),
            snoozeCount = 3,
            subtasks = listOf(
                SubTask(id = "s1", title = "Step 1", isCompleted = true),
                SubTask(id = "s2", title = "Step 2", isCompleted = true)
            )
        )
        repository.insertReminder(completedReminder)

        // Reset all reminders as new
        repository.resetAllRemindersAsNew()

        val resetReminder = repository.getReminderById(201L)
        assertNotNull(resetReminder)
        assertFalse("Reminder should not be completed", resetReminder!!.isCompleted)
        assertEquals(null, resetReminder.completedAtMillis)
        assertEquals(0, resetReminder.snoozeCount)
        assertFalse("Subtask 1 should be uncompleted", resetReminder.subtasks[0].isCompleted)
        assertFalse("Subtask 2 should be uncompleted", resetReminder.subtasks[1].isCompleted)
    }

    @Test
    fun `clearAllRemindersAndResetStreak completely wipes reminders and zeroes streak`() = runBlocking {
        repository.resetDemoReminders()
        assertTrue(repository.allReminders.first().isNotEmpty())

        repository.clearAllRemindersAndResetStreak()
        assertTrue("Reminders should be empty after full clear", repository.allReminders.first().isEmpty())
        assertEquals(0, repository.streakDays.value)
    }

    @Test
    fun `resetDemoReminders seeds rich active and completed reminders`() = runBlocking {
        repository.resetDemoReminders()
        val allReminders = repository.allReminders.first()
        assertTrue("Should have initial demo reminders", allReminders.isNotEmpty())
        assertTrue("Should have active tasks", allReminders.any { !it.isCompleted })
        assertTrue("Should have completed tasks for analytics", allReminders.any { it.isCompleted })
        assertEquals(0, repository.streakDays.value)
    }

    @Test
    fun `calendar date reminder creation stores exact start of day millis`() = runBlocking {
        val testDateCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.AUGUST, 24, 0, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val expectedDayStart = testDateCal.timeInMillis

        val reminder = Reminder(
            id = 555L,
            title = "Doctor Appointment",
            dueDateMillis = expectedDayStart,
            dueTimeMinutes = 14 * 60 + 30 // 2:30 PM
        )
        repository.insertReminder(reminder)

        val retrieved = repository.getReminderById(555L)
        assertNotNull(retrieved)
        assertEquals(expectedDayStart, retrieved?.dueDateMillis)
        assertEquals(14 * 60 + 30, retrieved?.dueTimeMinutes)
    }

    @Test
    fun `user experience mode switches between Breeze, Flow and Orbit and persists`() {
        val currentSettings = repository.settings.value
        assertEquals(com.example.model.UserExperienceMode.FLOW, currentSettings.experienceMode)

        // Switch to Breeze Mode
        repository.updateSettings(currentSettings.copy(experienceMode = com.example.model.UserExperienceMode.BREEZE))
        assertEquals(com.example.model.UserExperienceMode.BREEZE, repository.settings.value.experienceMode)

        // Switch to Orbit Mode
        repository.updateSettings(currentSettings.copy(experienceMode = com.example.model.UserExperienceMode.ORBIT))
        assertEquals(com.example.model.UserExperienceMode.ORBIT, repository.settings.value.experienceMode)
    }

    @Test
    fun `smart prebuilt routines contain valid titles and default schedule times`() {
        val routines = com.example.model.SmartRoutine.PREBUILT_ROUTINES
        assertTrue(routines.isNotEmpty())
        val nightRoutine = routines.find { it.id == "routine_night_wind_down" }
        assertNotNull(nightRoutine)
        assertEquals("Night Routine", nightRoutine?.title)
        assertEquals(21, nightRoutine?.hour)
        assertEquals(0, nightRoutine?.minute)
        assertEquals("🌙", nightRoutine?.emoji)
    }
}


