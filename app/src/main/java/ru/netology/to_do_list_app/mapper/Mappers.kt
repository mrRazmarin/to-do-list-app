package ru.netology.to_do_list_app.mapper

import ru.netology.to_do_list_app.dao.entity.Tasks
import ru.netology.to_do_list_app.dto.TaskDto
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Tasks.toDto(): TaskDto = TaskDto(
    id = id,
    isDone = isDone,
    label = label,
    atCreated = longToDate(atCreated),
    atCompleted = longToDate(atCompleted)
)

fun TaskDto.toEntity(): Tasks = Tasks(
    id = id,
    userId = null,
    label = label,
    isDone = isDone,
    atCreated = dateToLong(atCreated),
    atCompleted = dateToLong(atCompleted)
)

fun longToDate(dateLong: Long?): String {
    if (dateLong == null || dateLong == 0L) {
        return ""
    } else {
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        val moscowZone = ZoneId.systemDefault()

        return Instant.ofEpochMilli(dateLong)
            .atZone(moscowZone)
            .toLocalDate() // Отбрасываем время, оставляем только дату
            .format(formatter)
    }
}

fun dateToLong(date: String?): Long {
    if (date.isNullOrBlank()){
        return 0L
    } else {
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

        val localDate = LocalDate.parse(date, formatter)

        val moscowZone = ZoneId.systemDefault()

        return localDate
            .atStartOfDay(moscowZone)
            .toInstant()
            .toEpochMilli()
    }
}

fun List<Tasks>.toDto(): List<TaskDto> = map { it.toDto() }
fun List<TaskDto>.toEntity(): List<Tasks> = map { it.toEntity() }