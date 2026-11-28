package ru.netology.to_do_list_app.dto

data class DayItem(
    val dayOfWeek: String,  // "Mon", "Tue", "Thu"
    val dayNumber: Int,     // 27, 28, 30
    val month: Int,         // 1-12
    val year: Int,
    var isSelected: Boolean = false
)
