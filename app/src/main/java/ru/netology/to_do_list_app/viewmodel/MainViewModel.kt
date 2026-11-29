package ru.netology.to_do_list_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.netology.to_do_list_app.dto.TaskDto
import ru.netology.to_do_list_app.repository.TaskRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * MainViewModel — класс, который хранит состояние списка задач
 * и содержит бизнес-логику приложения.
 *
 * Конструктор принимает репозиторий (внедрение зависимости — DI в простейшем виде).
 * Это позволяет легко подменить репозиторий на мок при тестировании.
 */
class MainViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    /**
     * init-блок — это "конструктор" в Kotlin.
     * Выполняется сразу после создания объекта ViewModel.
     * Здесь мы сразу подгружаем задачи из репозитория,
     * чтобы при открытии экрана пользователь увидел актуальный список.
     */
    init {
        loadTasks()
    }

    /**
     * _listTasks — ВНУТРЕННИЙ (private), изменяемый StateFlow.
     * MutableStateFlow позволяет и ЧИТАТЬ, и МЕНЯТЬ значение (.value = ...).
     * Начальное значение — пустой список.
     *
     * По соглашению такие поля именуют с подчёркивания (_) в начале,
     * чтобы подчеркнуть, что они внутренние.
     */
    private val _listTasks = MutableStateFlow<List<TaskDto>>(emptyList())

    /**
     * listTasks — ВНЕШНИЙ (публичный), ТОЛЬКО ДЛЯ ЧТЕНИЯ StateFlow.
     * asStateFlow() "прячет" возможность изменения, так что извне
     * (например, из Fragment) можно только наблюдать за изменениями,
     * но нельзя случайно поменять значение.
     *
     * Это принцип инкапсуляции: меняем внутри, читаем снаружи.
     */
    val listTasks: StateFlow<List<TaskDto>> = _listTasks.asStateFlow()

    /**
     * loadTasks() — функция загрузки всех задач из репозитория.
     *
     * viewModelScope.launch { ... } запускает корутину,
     * привязанную к жизненному циклу ViewModel.
     * Если ViewModel будет уничтожена — корутина отменится автоматически,
     * и мы избежим утечек памяти.
     */
    fun loadTasks() {
        viewModelScope.launch {
            // repository.getAll() — suspending-функция (suspend fun).
            // Она асинхронная: пока идёт чтение из БД/сети, поток не блокируется.
            val dtoList = repository.getAll()

            // Записываем полученный список в StateFlow.
            // Все наблюдатели (Fragment) мгновенно получат обновление.
            _listTasks.value = dtoList
        }
    }

    /**
     * addTask() — добавление новой задачи.
     *
     * @param label — текст (название) задачи, который ввёл пользователь.
     */
    fun addTask(label: String) {
        viewModelScope.launch {
            // Находим максимальный id среди текущих задач.
            // maxOfOrNull вернёт null, если список пуст — тогда берём 0L.
            // Это нужно, чтобы у новой задачи был уникальный id.
            val lastId = _listTasks.value.maxOfOrNull { it.id } ?: 0L

            // Создаём новый объект TaskDto.
            // id = предыдущий максимальный + 1.
            // isDone по умолчанию false (задаётся в data class).
            val newTask = TaskDto(
                id = lastId + 1L,
                label = label
            )

            // Сохраняем задачу в репозиторий (в БД/сеть).
            repository.addTask(newTask)

            // Добавляем задачу в локальный список StateFlow,
            // чтобы UI сразу отобразил новую задачу, не дожидаясь
            // повторной загрузки всего списка.
            // Оператор += для списка создаёт НОВЫЙ список
            // (старый + новый элемент) — это важно для StateFlow,
            // который реагирует только на изменение ссылки.
            _listTasks.value += newTask
        }
    }

    /**
     * deleteTask() — удаление задачи по её id.
     *
     * @param id — идентификатор задачи, которую нужно удалить.
     */
    fun deleteTask(id: Long) {
        viewModelScope.launch {
            // Сначала удаляем из репозитория (персистентное хранилище).
            repository.deleteTask(id)

            // Затем фильтруем локальный список: оставляем только те задачи,
            // у которых id НЕ равен удаляемому.
            // filter возвращает НОВЫЙ список — снова важно для StateFlow.
            _listTasks.value = _listTasks.value.filter { it.id != id }
        }
    }

    /**
     * isDoneOrNotTask() — переключение статуса "выполнено/не выполнено".
     *
     * @param id — id задачи, у которой переключаем чекбокс.
     */
    fun isDoneOrNotTask(id: Long) {
        viewModelScope.launch {
            // Ищем задачу по id. Если не нашли — выходим из корутины
            // (return@launch возвращает именно из лямбды launch).
            val element = _listTasks.value.find { it.id == id } ?: return@launch

            // copy() — функция data class'а, которая создаёт КОПИЮ объекта,
            // изменяя только указанные поля. Остальные поля остаются прежними.
            // Это важно: мы не мутируем старый объект, а создаём новый,
            // что позволяет DiffUtil в RecyclerView заметить изменение.
            val updatedTask = if (element.isDone) {
                // Если задача была выполнена — снимаем выполнение
                // и очищаем дату завершения.
                element.copy(
                    isDone = false,
                    completedDate = ""
                )
            } else {
                // Если не была выполнена — помечаем как выполненную
                // и записываем текущую дату/время.
                element.copy(
                    isDone = true,
                    completedDate = getCurrentDateTime()
                )
            }

            // Сохраняем обновлённую задачу в репозиторий.
            repository.updateTask(updatedTask)

            // Обновляем локальный список: проходим по всем задачам,
            // и если id совпадает — подменяем на обновлённую версию.
            // map возвращает НОВЫЙ список — StateFlow снова заметит изменение.
            _listTasks.value = _listTasks.value.map { task ->
                if (task.id == id) updatedTask else task
            }
        }
    }

    /**
     * getCurrentDateTime() — приватная вспомогательная функция.
     * Возвращает строку вида "Completed at 29/11/2026 14:30".
     *
     * SimpleDateFormat — класс для форматирования даты.
     * "dd/MM/yyyy HH:mm" — шаблон: день/месяц/год часы:минуты.
     * Locale.getDefault() — берём локаль устройства,
     * чтобы, например, названия месяцев (если будут) были на нужном языке.
     * Date() — текущий момент времени.
     */
    private fun getCurrentDateTime(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return "Completed at ${dateFormat.format(Date())}"
    }
}