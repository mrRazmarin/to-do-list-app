package ru.netology.to_do_list_app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import kotlinx.coroutines.launch
import ru.netology.to_do_list_app.databinding.FragmentMainBinding
import ru.netology.to_do_list_app.databinding.ItemDayBinding
import ru.netology.to_do_list_app.viewmodel.MainViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by viewModels()
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCalendar()
        observeSelectedDate() // Подписываемся на изменения даты
    }

    private fun setupCalendar() {
        val currentMonth = YearMonth.now()

        binding.calendarView.setup(
            startMonth = currentMonth.minusMonths(120),
            endMonth = currentMonth.plusMonths(120),
            firstDayOfWeek = java.time.temporal.WeekFields.of(Locale.getDefault()).firstDayOfWeek
        )

        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View): DayViewContainer = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data

                // Сравниваем день ячейки с текущей датой из ViewModel
                val isSelected = data.date == viewModel.selectedDate.value && data.position == DayPosition.MonthDate

                val dayOfWeek = data.date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                val dayNumber = data.date.dayOfMonth.toString()

                // Заполняем оба состояния (выбранное и невыбранное)
                container.itemBinding.tvDayOfWeek.text = dayOfWeek
                container.itemBinding.tvDayNumber.text = dayNumber
                container.itemBinding.tvDayOfWeekSelected.text = dayOfWeek
                container.itemBinding.tvDayNumberSelected.text = dayNumber

                // Переключаем видимость слоев
                container.itemBinding.layoutSelected.visibility = if (isSelected) View.VISIBLE else View.GONE
                container.itemBinding.layoutUnselected.visibility = if (isSelected) View.GONE else View.VISIBLE
            }
        }
    }


    private fun observeSelectedDate() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.selectedDate.collect { date ->
                    // 1. Обновляем текст в верхней панели (text_date)
                    binding.textDate.text = date.format(dateFormatter)

                    // 2. Перерисовываем ячейку календаря
                    binding.calendarView.notifyDateChanged(date)

                    // В будущем здесь будем обновлять текст в text_date
                    // и загружать список задач из БД
                }
            }
        }
    }

    inner class DayViewContainer(view: View) : ViewContainer(view = view) {
        val itemBinding = ItemDayBinding.bind(view)
        var day: CalendarDay? = null

        init {
            view.setOnClickListener {
                val clickedDay = day ?: return@setOnClickListener
                if (clickedDay.position == DayPosition.MonthDate) {
                    viewModel.selectDate(clickedDay.date)
                }
            }
        }
    }
}