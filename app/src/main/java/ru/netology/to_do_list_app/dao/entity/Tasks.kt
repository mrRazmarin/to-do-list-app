package ru.netology.to_do_list_app.dao.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["user_id"])]
)
data class Tasks(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(
        name = "user_id"
    )
    val userId: Long?,
    val label: String,
    @ColumnInfo(
        name = "is_done"
    )
    val isDone: Boolean,
    @ColumnInfo(
        name = "at_created"
    )
    val atCreated: Long,
    @ColumnInfo(
        name = "at_completed"
    )
    val atCompleted: Long?
)
