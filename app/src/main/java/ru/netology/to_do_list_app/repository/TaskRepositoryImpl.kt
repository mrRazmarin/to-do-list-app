package ru.netology.to_do_list_app.repository

import ru.netology.to_do_list_app.dto.TaskDto

class TaskRepositoryImpl : TaskRepository {

    private val inMemoryTasks = mutableListOf(
        TaskDto(
            id = 1L,
            isDone = false,
            label = "Подстричь газон",
            completedDate = ""
        ),
        TaskDto(
            id = 2L,
            isDone = true,
            label = "Подстричь газон",
            completedDate = "Completed at 30/01/2025 21:22"
        )
    )

    override suspend fun addTask(task: TaskDto) {
        inMemoryTasks.add(task)
    }

    override suspend fun deleteTask(taskId: Long) {
        inMemoryTasks.removeAll { it.id == taskId }
    }

    override suspend fun updateTask(task: TaskDto) {
        val index = inMemoryTasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            inMemoryTasks[index] = task
        } else {
            error("Элемент с id = ${task.id} не найден")
        }
    }

    override suspend fun getAll(): List<TaskDto> {
        return inMemoryTasks.toList()
    }
}