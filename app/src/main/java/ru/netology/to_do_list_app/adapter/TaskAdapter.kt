package ru.netology.to_do_list_app.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.netology.to_do_list_app.R
import ru.netology.to_do_list_app.databinding.ItemTaskBinding

import ru.netology.to_do_list_app.dto.TaskDto

/**
 * TaskAdapter — адаптер, который связывает список задач (List<TaskDto>)
 * с RecyclerView.
 *
 * Наследуется от ListAdapter<TaskDto, TaskViewHolder>:
 * - TaskDto — тип данных в списке.
 * - TaskViewHolder — тип ViewHolder'а (обёртка над одной ячейкой).
 *
 * В конструктор принимает лямбду onCheckboxClick —
 * это callback, который срабатывает при клике на чекбокс задачи.
 * Так адаптер не знает о ViewModel и остаётся переиспользуемым.
 */
class TaskAdapter(
    private val onCheckboxClick: (Long) -> Unit
) : ListAdapter<TaskDto, TaskViewHolder>(TaskDiffCallback) {

    /**
     * onCreateViewHolder вызывается, когда RecyclerView нужно создать
     * НОВУЮ ячейку (ViewHolder).
     *
     * @param parent — родительский ViewGroup (сам RecyclerView).
     * @param viewType — тип ячейки (если в списке разные типы view).
     *                  У нас один тип, поэтому не используем.
     *
     * @return новый TaskViewHolder.
     */
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {
        // inflate — "раздуваем" XML-разметку item_task.xml в реальный View-объект.
        // attachToRoot = false — не добавляем сразу в parent,
        // это сделает сам RecyclerView.
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        // Создаём ViewHolder, передавая binding и callback для чекбокса.
        return TaskViewHolder(binding, onCheckboxClick)
    }

    /**
     * onBindViewHolder вызывается, когда нужно ЗАПОЛНИТЬ ячейку данными.
     * RecyclerView переиспользует ViewHolder'ы: когда ячейка уезжает за экран,
     * её ViewHolder не уничтожается, а переиспользуется для новой позиции.
     *
     * @param holder — ViewHolder, который нужно заполнить.
     * @param position — позиция элемента в списке.
     */
    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {
        // getItem(position) — метод ListAdapter, возвращает элемент по позиции.
        // Внутри уже учтены все изменения из submitList().
        val item = getItem(position)
        // Делегируем заполнение самому ViewHolder'у.
        holder.bind(item, onCheckboxClick)
    }
}

/**
 * TaskViewHolder — обёртка над одной ячейкой списка.
 * Хранит ссылки на View внутри ячейки (через binding),
 * чтобы не искать их каждый раз заново (это дорого).
 *
 * @param binding — ViewBinding для item_task.xml.
 * @param onCheckboxClick — callback клика на чекбокс.
 */
class TaskViewHolder(
    private val binding: ItemTaskBinding,
    onCheckboxClick: (Long) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    /**
     * bind() — заполняет ячейку данными конкретной задачи.
     *
     * @param item — задача, которую нужно отобразить.
     * @param onCheckboxClick — callback для чекбокса.
     */
    fun bind(item: TaskDto, onCheckboxClick: (Long) -> Unit) {
        // with(binding) { ... } — scope-функция.
        // Внутри блока можно обращаться к полям binding напрямую,
        // без префикса binding. (textLabel вместо binding.textLabel).
        with(binding) {

            // Устанавливаем текст задачи.
            textLabel.text = item.label

            // Устанавливаем дату выполнения.
            textCompleted.text = item.completedDate

            // Показываем дату ТОЛЬКО если задача выполнена.
            // isVisible = true -> View.VISIBLE, isVisible = false -> View.GONE.
            textCompleted.isVisible = item.isDone

            // Визуальная индикация состояния "выполнена/не выполнена".
            if (item.isDone) {
                // Добавляем флаг зачёркивания к уже существующим флагам шрифта.
                // Оператор "or" (|) комбинирует флаги.
                textLabel.paintFlags = textLabel.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                // Меняем цвет текста на "зачёркнутый" (серый).
                // ContextCompat.getColor корректно работает на всех версиях Android.
                textLabel.setTextColor(
                    ContextCompat.getColor(itemView.context, R.color.text_crossed)
                )
            } else {
                // Убираем флаг зачёркивания.
                // .inv() — инверсия битов, "and" с инверсией = сброс бита.
                textLabel.paintFlags = textLabel.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                // Возвращаем обычный цвет текста.
                textLabel.setTextColor(
                    ContextCompat.getColor(itemView.context, R.color.black_c)
                )
            }

            // Меняем иконку чекбокса в зависимости от состояния.
            checkbox.setImageResource(
                if (item.isDone) {
                    R.drawable.is_done_check_box   // "галочка"
                } else {
                    R.drawable.not_done_check_box  // пустой квадрат
                }
            )

            // Вешаем обработчик клика на чекбокс.
            // При клике вызываем callback, передавая id задачи.
            // Fragment/ViewModel по этому id переключит состояние задачи.
            checkbox.setOnClickListener {
                onCheckboxClick(item.id)
            }
        }
    }
}

/**
 * TaskDiffCallback — объект (singleton), реализующий логику сравнения
 * двух элементов списка для DiffUtil.
 *
 * object в Kotlin — это и объявление класса, и создание единственного экземпляра.
 *
 * DiffUtil вызывает эти методы при каждом submitList(),
 * чтобы понять, что изменилось.
 */
object TaskDiffCallback : DiffUtil.ItemCallback<TaskDto>() {

    /**
     * areItemsTheSame — проверяет, refers ли речь об ОДНОЙ И ТОЙ ЖЕ задаче.
     * Сравниваем по id — уникальный идентификатор.
     * Если id совпадают, значит это одна и та же задача (возможно, с изменёнными данными).
     */
    override fun areItemsTheSame(
        oldItem: TaskDto,
        newItem: TaskDto
    ): Boolean = oldItem.id == newItem.id

    /**
     * areContentsTheSame — если это одна и та же задача (id совпали),
     * проверяем, изменилось ли её СОДЕРЖИМОЕ.
     *
     * Так как TaskDto — data class, у него автоматически сгенерирован equals(),
     * который сравнивает ВСЕ поля. Поэтому достаточно обычного ==.
     * Если содержимое одинаковое — RecyclerView не будет перерисовывать ячейку.
     */
    override fun areContentsTheSame(
        oldItem: TaskDto,
        newItem: TaskDto
    ): Boolean = oldItem == newItem
}