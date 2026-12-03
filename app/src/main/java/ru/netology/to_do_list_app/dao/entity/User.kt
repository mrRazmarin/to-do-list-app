package ru.netology.to_do_list_app.dao.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    @ColumnInfo(
        name = "username"
    )
    val userName: String,
    @ColumnInfo(
        name = "password"
    )
    val password: String
)
