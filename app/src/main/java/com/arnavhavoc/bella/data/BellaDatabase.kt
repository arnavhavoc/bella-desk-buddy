package com.arnavhavoc.bella.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "action_logs")
data class ActionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMs: Long,
    val toolName: String,
    val summary: String,
    val target: String,
    val status: String,
    val latencyMs: Long
)

@Entity(tableName = "memory_notes")
data class MemoryNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAtMs: Long,
    val category: String,
    val content: String
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dueAtMs: Long,
    val createdAtMs: Long,
    val label: String,
    val kind: String,
    val completed: Boolean = false
)

@Dao
interface ActionLogDao {
    @Insert
    suspend fun insert(entry: ActionLogEntity)

    @Query("SELECT * FROM action_logs ORDER BY timestampMs DESC LIMIT :limit")
    fun recent(limit: Int = 50): Flow<List<ActionLogEntity>>
}

@Dao
interface MemoryNoteDao {
    @Insert
    suspend fun insert(note: MemoryNoteEntity)

    @Query("SELECT * FROM memory_notes ORDER BY createdAtMs DESC")
    fun all(): Flow<List<MemoryNoteEntity>>

    @Query("DELETE FROM memory_notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ReminderDao {
    @Insert
    suspend fun insert(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders WHERE completed = 0 ORDER BY dueAtMs ASC")
    fun upcoming(): Flow<List<ReminderEntity>>

    @Query("UPDATE reminders SET completed = 1 WHERE id = :id")
    suspend fun markCompleted(id: Long)
}

@Database(
    entities = [ActionLogEntity::class, MemoryNoteEntity::class, ReminderEntity::class],
    version = 1,
    exportSchema = true
)
abstract class BellaDatabase : RoomDatabase() {
    abstract fun actionLogDao(): ActionLogDao
    abstract fun memoryNoteDao(): MemoryNoteDao
    abstract fun reminderDao(): ReminderDao
}
