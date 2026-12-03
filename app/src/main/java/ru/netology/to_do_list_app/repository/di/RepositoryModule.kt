package ru.netology.to_do_list_app.repository.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ru.netology.to_do_list_app.repository.TaskRepository
import ru.netology.to_do_list_app.repository.TaskRepositoryImpl
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
interface RepositoryModule {

    @Singleton
    @Binds
    fun bindsTaskRepository(impl: TaskRepositoryImpl): TaskRepository

}