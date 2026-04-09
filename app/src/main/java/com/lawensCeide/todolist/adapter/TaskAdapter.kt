package com.lawensCeide.todolist.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lawensCeide.todolist.R
import com.lawensCeide.todolist.model.Task

class TaskAdapter(
    private var tasks: List<Task>
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        val tvTaskName: TextView = itemView.findViewById(R.id.tvTaskName)
        val tvTaskDetails: TextView = itemView.findViewById(R.id.tvTaskDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTaskName.text = task.taskName
        holder.cbCompleted.isChecked = task.isCompleted

        if (task.taskDetails.isNotBlank()) {
            holder.tvTaskDetails.text = task.taskDetails
            holder.tvTaskDetails.visibility = View.VISIBLE
        } else {
            holder.tvTaskDetails.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}