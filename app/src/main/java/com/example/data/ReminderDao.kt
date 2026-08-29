package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders ORDER BY isPinned DESC, dueDateMillis ASC, dueTimeMinutes ASC, id DESC")
    fun getAllReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getReminderById(id: Long): Reminder?

    @Query("SELECT * FROM reminders WHERE isCompleted = 0 ORDER BY isPinned DESC, dueDateMillis ASC, dueTimeMinutes ASC")
    fun getActiveReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE isCompleted = 1 ORDER BY completedAtMillis DESC")
    fun getCompletedReminders(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE categoryId = :categoryId ORDER BY isPinned DESC, dueDateMillis ASC")
    fun getRemindersByCategory(categoryId: String): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%'")
    fun searchReminders(query: String): Flow<List<Reminder>>

    @Query("SELECT COUNT(*) FROM reminders")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: Reminder): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<Reminder>)

    @Update
    suspend fun updateReminder(reminder: Reminder)

    @Delete
    suspend fun deleteReminder(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    @Query("DELETE FROM reminders WHERE isCompleted = 1")
    suspend fun deleteCompletedReminders()

    @Query("DELETE FROM reminders")
    suspend fun clearAll()

    @Query("SELECT * FROM reminders")
    suspend fun getAllRemindersList(): List<Reminder>

    @Query("SELECT * FROM reminders WHERE isCompleted = 0")
    suspend fun getActiveRemindersList(): List<Reminder>

    @Query("UPDATE reminders SET isCompleted = 0, completedAtMillis = NULL, snoozeCount = 0, snoozedUntilMillis = NULL")
    suspend fun resetAllCompletionAndSnooze()
}
