package ru.netology.to_do_list_app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.to_do_list_app.R
import ru.netology.to_do_list_app.adapter.TaskAdapter
import ru.netology.to_do_list_app.adapter.TaskListener
import ru.netology.to_do_list_app.databinding.FragmentMainBinding
import ru.netology.to_do_list_app.dto.TaskDto
import ru.netology.to_do_list_app.viewmodel.MainViewModel

@AndroidEntryPoint
class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null

    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var adapter: TaskAdapter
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

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()      // Настраиваем список.
        clickOnAddTask()
        observeViewModel()      // Подписываемся на изменения данных.
        swipeToDelete()
    }

    private fun swipeToDelete() {
        val swipeToDelete = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val itemToDelete = adapter.getItemAt(position)

                    viewModel.deleteTask(itemToDelete.id)
                }
            }

        }

        val itemTouchHelper = ItemTouchHelper(swipeToDelete)
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun initRecyclerView() {
        adapter = TaskAdapter(command(viewModel))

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
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.listTasks.collect { tasks ->
                    adapter.submitList(tasks)
                    updateEmptyState(tasks.isEmpty())
                }
            }
        }
    }
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.noToDoImg.isVisible = isEmpty
        binding.recyclerView.isVisible = !isEmpty
    }

    private fun clickOnAddTask() {
        binding.addTask.setOnClickListener {
            findNavController().navigate(R.id.action_mainFragment_to_newTaskFragment)
        }
    }

    private fun command(viewModel: MainViewModel): TaskListener {
        return object : TaskListener {
            override fun onCancel() {
                val navController = findNavController()

                when(navController.currentDestination?.id) {
                    R.id.newTaskFragment -> {
                        navController.navigate(R.id.action_newTaskFragment_to_mainFragment)
                    }
                }
            }

            override fun onSaveTask(task: TaskDto) {
                viewModel.saveTask(task.label)
                findNavController().navigate(R.id.action_newTaskFragment_to_mainFragment)
            }

            override fun onCheckboxClick(id: Long) {
                viewModel.isDoneOrNotTask(id)
            }

            override fun onEditClick(task: TaskDto) {
                viewModel.edit(task)

                val bundle = Bundle().apply {
                    putString("textArg", task.label)
                    putLong("task_id", task.id)
                }
                findNavController().navigate(
                    R.id.action_mainFragment_to_newTaskFragment,
                    bundle
                )
            }
        }
    }

    override fun onDestroyView() {
        binding.recyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }
}