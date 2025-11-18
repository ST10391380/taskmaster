package za.co.taskmaster.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import za.co.taskmaster.databinding.FragmentDashboardBinding
import za.co.taskmaster.ui.adapters.TaskAdapter
import za.co.taskmaster.R

override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    
    adapter = TaskAdapter { taskId, action ->
        when(action) {
            "view" -> findNavController().navigate(R.id.taskDetailFragment)
            "complete" -> markTaskComplete(taskId)
        }
    }
    
    binding.rvTasks.layoutManager = LinearLayoutManager(requireContext())
    binding.rvTasks.adapter = adapter
    
    loadTasks()
    
    binding.btnAdd.setOnClickListener {
        findNavController().navigate(R.id.addTaskFragment)
    }
}

private fun loadTasks() {
    lifecycleScope.launch {
        try {
            val response = RetrofitClient.apiService.getTasks()
            if (response.isSuccessful) {
                // Convert TaskResponse to TaskEntity
                val tasks = response.body()?.map { 
                    TaskEntity(
                        id = it._id.hashCode().toLong(),
                        title = it.title,
                        description = it.description,
                        priority = it.priority,
                        dueDate = it.dueDate,
                        status = it.status,
                        points = it.points,
                        category = it.category
                    )
                } ?: emptyList()
                adapter.submitList(tasks)
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error loading tasks", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun markTaskComplete(taskId: String) {
    lifecycleScope.launch {
        try {
            RetrofitClient.apiService.updateTaskStatus(taskId, StatusUpdate(true))
            loadTasks() // Refresh list
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error updating task", Toast.LENGTH_SHORT).show()
        }
    }
}

    
    private val syncReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
            android.widget.Toast.makeText(requireContext(), getString(za.co.taskmaster.R.string.sync_success), android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onStart() {
        super.onStart()
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(requireContext()).registerReceiver(syncReceiver, android.content.IntentFilter("TASK_SYNC_SUCCESS"))
    }

    override fun onStop() {
        super.onStop()
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(syncReceiver)
    }
