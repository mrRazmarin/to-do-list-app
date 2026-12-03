package ru.netology.to_do_list_app.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.netology.to_do_list_app.dao.TaskDao
import ru.netology.to_do_list_app.dao.db.AppDatabase
import ru.netology.to_do_list_app.dto.TaskDto
import ru.netology.to_do_list_app.mapper.dateToLong
import ru.netology.to_do_list_app.mapper.toDto
import ru.netology.to_do_list_app.mapper.toEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    override suspend fun addTask(task: TaskDto) {
        taskDao.insertTask(task.toEntity())
    }

    override suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTask(taskId)
    }

    override suspend fun updateTask(task: TaskDto) {
        taskDao.updateTask(task.toEntity())
    }

    override suspend fun getAll(): Flow<List<TaskDto>> {
        return taskDao.getTasks().map { entities ->
            entities.toDto()
        }
    }

    override suspend fun getAllByDate(date: String): Flow<List<TaskDto>> {
        return taskDao.getTasks(dateToLong(date)).map { entities ->
            entities.toDto()
        }
    }
}