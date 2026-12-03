package ru.netology.to_do_list_app.dto

data class TaskDto(
    val id: Long = 0L,
    val isDone: Boolean = false,
    val label: String = "",
    val atCreated: String = "",
    val atCompleted: String? = ""
)
