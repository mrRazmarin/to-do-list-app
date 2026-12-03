package ru.netology.to_do_list_app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import ru.netology.to_do_list_app.databinding.FragmentNewTaskBinding
import ru.netology.to_do_list_app.viewmodel.MainViewModel


@AndroidEntryPoint
class NewTaskFragment : Fragment() {

    private var _binding: FragmentNewTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()

    private var taskId: Long = -1L // -1 означает создание новой задачи

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewTaskBinding.inflate(inflater, container, false)
        arguments?.getLong("task_id", -1L) ?: -1L
        arguments?.getString("textArg").let(binding.taskEditText::setText)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        observeViewModel()
        swipeBack()
    }

    private fun swipeBack() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                comebackOnCommonFragment()
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }


    private fun comebackOnCommonFragment() {
        if (viewModel.isEditMode.value) {
            viewModel.resetEditState()
            findNavController().navigateUp()
        }
    }

    private fun setupUI() {
        // Кнопка сохранения
        binding.saveThisTask.setOnClickListener {
            val label = binding.taskEditText.text.toString().trim()
            if (label.isNotEmpty()) {
                if (viewModel.isEditMode.value) {
                    viewModel.updateEditedLabel(label)
                    viewModel.saveEditedTask()
                } else {
                    // Режим создания - создаем новую задачу
                    viewModel.saveTask(label)
                }
                findNavController().navigateUp()
            }
        }

        // Кнопка отмены
        binding.cancelButton.setOnClickListener {
            viewModel.resetEditState()
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.isEditMode.collect { isEditMode ->
                    binding.textDate.text = if (isEditMode) {
                        "Edit task"
                    } else {
                        "New task"
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}