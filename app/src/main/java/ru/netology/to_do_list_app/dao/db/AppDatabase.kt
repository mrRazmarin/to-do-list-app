package ru.netology.to_do_list_app.dao.db

import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import ru.netology.to_do_list_app.dao.TaskDao
import ru.netology.to_do_list_app.dao.entity.Tasks
import ru.netology.to_do_list_app.dao.entity.User
import javax.inject.Singleton

@Database(entities = [Tasks::class, User::class], version = 3)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}