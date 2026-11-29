package ru.netology.to_do_list_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import ru.netology.to_do_list_app.repository.TaskRepositoryImpl

/**
 * MainViewModelFactory — фабрика ViewModel.
 *
 * Реализует интерфейс ViewModelProvider.Factory,
 * переопределяя единственный метод create().
 *
 * ЗАЧЕМ НУЖНА ФАБРИКА:
 * ---------------------
 * Когда мы пишем `by viewModels { MainViewModelFactory() }`,
 * Android использует эту фабрику для создания экземпляра MainViewModel.
 * Фабрика знает, что нужно передать в конструктор (TaskRepositoryImpl),
 * и создаёт готовый объект.
 *
 * Без фабрики Android смог бы создать только ViewModel с пустым конструктором.
 */
class MainViewModelFactory : ViewModelProvider.Factory {

    /**
     * create() — метод, который вызывается, когда нужно создать ViewModel.
     *
     * @param modelClass — класс ViewModel, которую просят создать.
     *                   generic <T : ViewModel> означает, что T — любой наследник ViewModel.
     *
     * @return экземпляр нужной ViewModel.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // isAssignableFrom проверяет: является ли modelClass
        // нашим MainViewModel (или его наследником).
        // Это защита: если кто-то попросит создать "не ту" ViewModel,
        // мы не упадём, а корректно обработаем ситуацию.
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {

            // @Suppress("UNCHECKED_CAST") — подавляем предупреждение компилятора.
            // Дело в том, что мы возвращаем MainViewModel,
            // а компилятор ожидает T. Мы ЗНАЕМ, что T = MainViewModel,
            // но компилятор этого statically проверить не может.
            // Поэтому говорим: "я знаю, что делаю, не ругайся".
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(
                // Создаём конкретную реализацию репозитория.
                // В реальном проекте сюда можно было бы передать, например,
                // Room-DAO или Retrofit-клиент.
                repository = TaskRepositoryImpl()
            ) as T
        }

        // Если запрошенный класс — не MainViewModel, бросаем исключение.
        // Это защитная реакция: фабрика должна уметь создавать только те ViewModel,
        // для которых она предназначена.
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}