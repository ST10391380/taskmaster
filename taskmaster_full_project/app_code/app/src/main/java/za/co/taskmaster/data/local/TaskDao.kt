package za.co.taskmaster.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY updatedAt DESC")
    fun getAll(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity)

    @Query("UPDATE tasks SET synced = :synced WHERE id = :id")
    suspend fun setSynced(id: String, synced: Boolean)

    @Query("SELECT * FROM tasks WHERE synced = 0")
    suspend fun getUnsynced(): List<TaskEntity>
}
