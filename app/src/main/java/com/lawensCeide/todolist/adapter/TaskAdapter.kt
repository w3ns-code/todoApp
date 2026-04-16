/**
 * Code généré à l'aide de claude.ai
 *
 * Adapter du RecyclerView pour afficher les tâches.
 * Gère l'affichage du nom, de la description, de la barre de priorité
 * colorée, des badges catégorie/priorité, du texte barré pour les
 * tâches terminées, et des actions cocher/supprimer.
 */

package com.lawensCeide.todolist.adapter

import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lawensCeide.todolist.R
import com.lawensCeide.todolist.model.Category
import com.lawensCeide.todolist.model.Priority
import com.lawensCeide.todolist.model.Task

class TaskAdapter(
    private var tasks: List<Task>,
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onTaskDeleted: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        val tvTaskName: TextView = itemView.findViewById(R.id.tvTaskName)
        val tvTaskDetails: TextView = itemView.findViewById(R.id.tvTaskDetails)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        val viewPriority: View = itemView.findViewById(R.id.viewPriority)

        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)

        val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)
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

        holder.tvTaskName.text = task.taskName
        if (task.isCompleted) {
            holder.tvTaskName.paintFlags = holder.tvTaskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvTaskName.setTextColor(Color.parseColor("#9E9E9E"))
        } else {
            holder.tvTaskName.paintFlags = holder.tvTaskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvTaskName.setTextColor(Color.parseColor("#212121"))
        }

        holder.cbCompleted.setOnCheckedChangeListener(null)
        holder.cbCompleted.isChecked = task.isCompleted
        holder.cbCompleted.setOnCheckedChangeListener { _, isChecked ->
            onTaskChecked(task, isChecked)
        }

        holder.btnDelete.setOnClickListener {
            onTaskDeleted(task)
        }

        val priorityColor = when (task.taskLevel) {
            Priority.HAUTE -> "#F44336"
            Priority.MOYENNE -> "#FF9800"
            Priority.BASSE -> "#4CAF50"
        }
        holder.viewPriority.setBackgroundColor(Color.parseColor(priorityColor))

        val categoryText = when (task.taskType) {
            Category.WORK -> "Travail"
            Category.SCHOOL -> "École"
            Category.PERSONAL -> "Personnel"
            Category.OTHER -> "Autre"
        }
        val categoryColor = when (task.taskType) {
            Category.WORK -> "#1565C0"
            Category.SCHOOL -> "#6A1B9A"
            Category.PERSONAL -> "#2E7D32"
            Category.OTHER -> "#546E7A"
        }
        holder.tvCategory.text = categoryText
        (holder.tvCategory.background.mutate() as GradientDrawable)
            .setColor(Color.parseColor(categoryColor))

        val priorityText = when (task.taskLevel) {
            Priority.HAUTE -> "Haute"
            Priority.MOYENNE -> "Moyenne"
            Priority.BASSE -> "Basse"
        }
        holder.tvPriority.text = priorityText
        (holder.tvPriority.background.mutate() as GradientDrawable)
            .setColor(Color.parseColor(priorityColor))
    }

    override fun getItemCount(): Int = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}