package ru.netology.to_do_list_app.repository

import kotlinx.coroutines.flow.Flow
import ru.netology.to_do_list_app.dto.TaskDto

interface TaskRepository {
    suspend fun addTask(task: TaskDto)
    suspend fun deleteTask(taskId: Long)
    suspend fun updateTask(task: TaskDto)
    suspend fun getAll(): Flow<List<TaskDto>>
    suspend fun getAllByDate(date: String): Flow<List<TaskDto>>
}