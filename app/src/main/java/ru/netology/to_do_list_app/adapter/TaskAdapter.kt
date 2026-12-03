package ru.netology.to_do_list_app.adapter

import android.graphics.Paint
import android.text.SpannableString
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

interface TaskListener {
    fun onCancel()
    fun onSaveTask(task: TaskDto)
    fun onCheckboxClick(id: Long)
    fun onEditClick(task: TaskDto)
}

class TaskAdapter(
    private val taskListener: TaskListener,
) : ListAdapter<TaskDto, TaskViewHolder>(TaskDiffCallback) {

    fun getItemAt(position: Int): TaskDto = getItem(position)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        // Создаём ViewHolder, передавая binding и callback для чекбокса.
        return TaskViewHolder(binding, taskListener)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {
        // getItem(position) — метод ListAdapter, возвращает элемент по позиции.
        // Внутри уже учтены все изменения из submitList().
        val item = getItem(position)
        val context = holder.itemView.context



        // Делегируем заполнение самому ViewHolder'у.
        holder.bind(item)
    }
}
class TaskViewHolder(
    private val binding: ItemTaskBinding,
    private val taskListener: TaskListener
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(item: TaskDto) {
        with(binding) {

            // Устанавливаем текст задачи.
            textLabel.text = item.label

            // Устанавливаем дату выполнения.
            textCompleted.text = itemView.context.getString(R.string.completed_date, item.atCompleted)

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

            checkbox.setOnClickListener {
                taskListener.onCheckboxClick(item.id)
            }

            binding.root.setOnLongClickListener {
                taskListener.onEditClick(item)
                true
            }
        }
    }
}
object TaskDiffCallback : DiffUtil.ItemCallback<TaskDto>() {

    override fun areItemsTheSame(
        oldItem: TaskDto,
        newItem: TaskDto
    ): Boolean = oldItem.id == newItem.id

    override fun areContentsTheSame(
        oldItem: TaskDto,
        newItem: TaskDto
    ): Boolean = oldItem == newItem
}