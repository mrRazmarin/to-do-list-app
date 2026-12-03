package ru.netology.to_do_list_app.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter

fun today(): String {
    val localDate = LocalDate.now()

    val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    return localDate.format(formatter)
}