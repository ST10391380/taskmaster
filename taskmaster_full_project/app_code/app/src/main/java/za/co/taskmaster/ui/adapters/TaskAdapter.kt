package za.co.taskmaster.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import za.co.taskmaster.databinding.ItemTaskBinding
import za.co.taskmaster.data.local.TaskEntity
import java.text.DateFormat

class TaskAdapter(private val onAction: (Long, String) -> Unit) :
    ListAdapter<TaskEntity, TaskAdapter.TaskVH>(DIFF) {

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<TaskEntity>() {
            override fun areItemsTheSame(oldItem: TaskEntity, newItem: TaskEntity) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: TaskEntity, newItem: TaskEntity) = oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskVH(binding)
    }

    override fun onBindViewHolder(holder: TaskVH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskVH(private val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: TaskEntity) {
            b.tvTaskTitle.text = item.title
            b.tvTaskPriority.text = item.priority
            b.tvTaskDue.text = "Due: " + (item.dueDate?.let { DateFormat.getDateInstance().format(it) } ?: "—")
            b.btnComplete.setOnClickListener { onAction(item.id, "complete") }
            b.btnView.setOnClickListener { onAction(item.id, "view") }
        }
    }
}
