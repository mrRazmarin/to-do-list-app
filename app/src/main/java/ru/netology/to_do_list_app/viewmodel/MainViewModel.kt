package ru.netology.to_do_list_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.to_do_list_app.dto.TaskDto
import ru.netology.to_do_list_app.repository.TaskRepository
import ru.netology.to_do_list_app.utils.today
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    private val _edited = MutableStateFlow<TaskDto?>(null)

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

            dtoList.collect { _listTasks.value = it }
        }
    }

    fun edit(task: TaskDto) {
        _edited.value = task
        _isEditMode.value = true
    }

    fun saveTask(label: String) {
        viewModelScope.launch {
            val newTask = TaskDto(
                label = label,
                atCreated = today(),
                atCompleted = null
            )
            repository.addTask(newTask)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
        }
    }

    fun isDoneOrNotTask(id: Long) {
        viewModelScope.launch {
            val element = _listTasks.value.find { it.id == id } ?: return@launch

            val updatedTask = if (element.isDone) {
                element.copy(
                    isDone = false,
                    atCompleted = ""
                )
            } else {
                element.copy(
                    isDone = true,
                    atCompleted = getCurrentDateTime()
                )
            }

            repository.updateTask(updatedTask)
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

            resetEditState()
        }
    }

    private fun getCurrentDateTime(): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return dateFormat.format(Date())
    }
}