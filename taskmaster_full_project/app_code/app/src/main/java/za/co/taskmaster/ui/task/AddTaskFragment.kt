package za.co.taskmaster.ui.task

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import za.co.taskmaster.databinding.FragmentAddTaskBinding
import za.co.taskmaster.R
import java.util.*

binding.btnSave.setOnClickListener {
    val title = binding.etTitle.text.toString().trim()
    if (title.isEmpty()) {
        Toast.makeText(requireContext(),"Title required", Toast.LENGTH_SHORT).show()
        return@setOnClickListener
    }
    
    lifecycleScope.launch {
        try {
            val task = TaskRequest(
                title = title,
                description = binding.etDescription.text.toString(),
                priority = binding.spPriority.selectedItem.toString(),
                dueDate = pickedDate,
                status = false,
                points = 0,
                category = null
            )
            
            val response = RetrofitClient.apiService.createTask(task)
            if (response.isSuccessful) {
                Toast.makeText(requireContext(), "Task saved!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}