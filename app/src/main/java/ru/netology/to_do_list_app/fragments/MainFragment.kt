package ru.netology.to_do_list_app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ru.netology.to_do_list_app.adapter.TaskAdapter
import ru.netology.to_do_list_app.databinding.FragmentMainBinding
import ru.netology.to_do_list_app.viewmodel.MainViewModel
import ru.netology.to_do_list_app.viewmodel.MainViewModelFactory

/**
 * MainFragment — фрагмент главного экрана со списком задач.
 *
 * Отвечает за:
 * - отображение списка задач (RecyclerView),
 * - отображение "пустого" состояния (картинка, когда задач нет),
 * - связь UI с ViewModel (наблюдение за StateFlow).
 */
class MainFragment : Fragment() {

    /**
     * _binding — nullable ссылка на ViewBinding.
     * Nullable, потому что между onCreateView и onDestroyView
     * View-дерево фрагмента может быть уничтожено,
     * а ссылку нужно обнулить, чтобы избежать утечки памяти.
     */
    private var _binding: FragmentMainBinding? = null

    /**
     * binding — non-null геттер.
     * get() — кастомный геттер в Kotlin.
     * !! (not-null assertion) — говорит компилятору: "я уверен, что тут не null".
     * Если всё-таки null — будет NullPointerException.
     * Но мы гарантируем, что binding используется только между
     * onCreateView и onDestroyView, где он всегда не-null.
     */
    private val binding get() = _binding!!

    /**
     * viewModel — делегат viewModels.
     * При первом обращении создаёт ViewModel через MainViewModelFactory.
     * При повторных обращениях — возвращает ту же самую ViewModel
     * (например, после поворота экрана).
     *
     * ВАЖНО: ViewModel переживает пересоздание Fragment,
     * поэтому данные в ней не теряются при повороте экрана.
     */
    private val viewModel: MainViewModel by viewModels { MainViewModelFactory() }

    /**
     * adapter — адаптер для RecyclerView.
     * lateinit означает "инициализирую позже, но гарантирую до первого использования".
     * Позволяет не делать поле nullable.
     */
    private lateinit var adapter: TaskAdapter

    /**
     * onCreateView — вызывается, когда нужно создать View-дерево фрагмента.
     * Здесь мы "раздуваем" XML-разметку через ViewBinding.
     *
     * @param inflater — фабрика для создания View из XML.
     * @param container — родительский ViewGroup (контейнер Activity).
     * @param savedInstanceState — сохранённое состояние (null при первом запуске).
     *
     * @return корневой View фрагмента.
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Создаём ViewBinding и сохраняем ссылку.
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        // Возвращаем корневой View.
        return binding.root
    }

    /**
     * onViewCreated — вызывается СРАЗУ ПОСЛЕ onCreateView.
     * Здесь View уже созданы, и мы можем настраивать UI:
     * инициализировать RecyclerView, вешать слушатели,
     * начинать наблюдать за ViewModel.
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()      // Настраиваем список.
        observeViewModel()      // Подписываемся на изменения данных.
    }

    /**
     * initRecyclerView — настройка RecyclerView.
     */
    private fun initRecyclerView() {
        // Создаём адаптер, передавая лямбду-обработчик клика на чекбокс.
        // Когда пользователь нажмёт на чекбокс, адаптер вызовет эту лямбду
        // с id задачи, а мы передадим id в ViewModel.
        adapter = TaskAdapter { taskId ->
            viewModel.isDoneOrNotTask(taskId)
        }

        // apply — scope-функция: внутри блока "this" = binding.recyclerView.
        binding.recyclerView.apply {
            // Устанавливаем вертикальный список.
            layoutManager = LinearLayoutManager(requireContext())
            // Привязываем адаптер.
            // this@MainFragment.adapter — явно указываем, что берём adapter
            // из внешнего класса MainFragment (а не из apply-блока).
            adapter = this@MainFragment.adapter
        }
    }

    /**
     * observeViewModel — подписка на изменения StateFlow из ViewModel.
     *
     * Здесь используется ПРАВИЛЬНЫЙ паттерн сбора Flow во Fragment:
     * lifecycleScope + repeatOnLifecycle(STARTED).
     *
     * ПОЧЕМУ ТАК, А НЕ ПРОСТО viewModel.listTasks.collect { ... }:
     * -------------------------------------------------------------
     * Если собирать Flow просто в lifecycleScope.launch,
     * то сбор будет идти, даже когда фрагмент в бэкстеке (не виден).
     * Это тратит ресурсы и может приводить к багам
     * (например, обновление UI, которого уже нет на экране).
     *
     * repeatOnLifecycle(STARTED) запускает блок ТОЛЬКО когда фрагмент
     * в состоянии STARTED или выше (виден пользователю),
     * и ОТМЕНЯЕТ блок, когда фрагмент уходит в STOPPED.
     */
    private fun observeViewModel() {
        // lifecycleScope — scope, привязанный к жизненному циклу фрагмента.
        viewLifecycleOwner.lifecycleScope.launch {
            // repeatOnLifecycle — повторяет блок, пока фрагмент в нужном состоянии.
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                // collect — терминальный оператор Flow.
                // Каждый раз, когда ViewModel эмитит новый список задач,
                // этот блок выполняется с новым значением.
                viewModel.listTasks.collect { tasks ->
                    // Отдаём новый список адаптеру.
                    // ListAdapter внутри через DiffUtil посчитает разницу
                    // и обновит только изменившиеся ячейки.
                    adapter.submitList(tasks)
                    // Обновляем видимость "пустого" состояния.
                    updateEmptyState(tasks.isEmpty())
                }
            }
        }
    }

    /**
     * updateEmptyState — показывает/скрывает картинку "задач нет"
     * и сам список в зависимости от того, пуст ли список.
     *
     * @param isEmpty — true, если задач нет.
     */
    private fun updateEmptyState(isEmpty: Boolean) {
        // Если пусто — показываем картинку-заглушку.
        binding.noToDoImg.isVisible = isEmpty
        // Если не пусто — показываем список.
        binding.recyclerView.isVisible = !isEmpty
    }

    /**
     * onDestroyView — вызывается, когда View-дерево фрагмента уничтожается
     * (например, фрагмент убрали в бэкстек или удалили).
     *
     * ОБЯЗАТЕЛЬНО обнуляем _binding, чтобы:
     * 1. Избежать утечки памяти (binding держит ссылки на View).
     * 2. Получить явный crash, если случайно попытаемся обратиться
     *    к binding после onDestroyView (а не тихий баг).
     */
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}