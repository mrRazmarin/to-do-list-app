package ru.netology.to_do_list_app.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ru.netology.to_do_list_app.dao.entity.Tasks

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks as t WHERE t.at_created = :date")
    fun getTasks(date: Long): Flow<List<Tasks>>

    @Query("SELECT * FROM tasks as t")
    fun getTasks(): Flow<List<Tasks>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Tasks)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Update
    suspend fun updateTask(task: Tasks)
}