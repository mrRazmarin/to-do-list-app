package ru.netology.to_do_list_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.to_do_list_app.dto.TaskDto
import ru.netology.to_do_list_app.repository.TaskRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val emptyTask = TaskDto()

class MainViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _edited = MutableStateFlow<TaskDto?>(null)
    val edited = _edited.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _listTasks = MutableStateFlow<List<TaskDto>>(emptyList())

    val listTasks: StateFlow<List<TaskDto>> = _listTasks.asStateFlow()

    init {
        loadTasks()
    }
    fun resetEditState() {
        _edited.value = null
        _isEditMode.value = false
    }
    fun updateEditedLabel(label: String) {
        val current = _edited.value ?: return
        _edited.value = current.copy(label = label)
    }

    fun loadTasks() {
        viewModelScope.launch {
            val dtoList = repository.getAll()

            _listTasks.value = dtoList
        }
    }

    fun edit(task: TaskDto) {
        _edited.value = task
        _isEditMode.value = true
    }

    fun saveTask(label: String) {
        viewModelScope.launch {
            val lastId = _listTasks.value.maxOfOrNull { it.id } ?: 0L
            val newTask = TaskDto(
                id = lastId + 1L,
                label = label
            )
            repository.addTask(newTask)
            _listTasks.value += newTask
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)

            _listTasks.value = _listTasks.value.filter { it.id != id }
        }
    }

    fun isDoneOrNotTask(id: Long) {
        viewModelScope.launch {
            val element = _listTasks.value.find { it.id == id } ?: return@launch

            val updatedTask = if (element.isDone) {
                element.copy(
                    isDone = false,
                    completedDate = ""
                )
            } else {
                element.copy(
                    isDone = true,
                    completedDate = getCurrentDateTime()
                )
            }

            repository.updateTask(updatedTask)

            _listTasks.value = _listTasks.value.map { task ->
                if (task.id == id) updatedTask else task
            }
        }
    }

    fun saveEditedTask() {
        viewModelScope.launch {
            val editedTask = _edited.value ?: return@launch

            val originalTask = _listTasks.value.find { it.id == editedTask.id }
            if (originalTask == editedTask) {
                resetEditState()
                return@launch
            }

            repository.updateTask(editedTask)

            _listTasks.value = _listTasks.value.map { task ->
                if (task.id == editedTask.id) editedTask else task
            }

            resetEditState()
        }
    }

    private fun getCurrentDateTime(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return "Completed at ${dateFormat.format(Date())}"
    }
}