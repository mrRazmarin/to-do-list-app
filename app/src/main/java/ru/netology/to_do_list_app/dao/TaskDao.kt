package ru.netology.to_do_list_app.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import ru.netology.to_do_list_app.dao.entity.Tasks

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks as t WHERE t.at_created = :date")
    suspend fun getTasks(date: Long): List<Tasks>

    @Insert
    suspend fun insertTask(task: Tasks)
}