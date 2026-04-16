package com.lawensCeide.todolist.presenter

import com.lawensCeide.todolist.model.Category
import com.lawensCeide.todolist.model.Priority
import com.lawensCeide.todolist.model.Task
interface TaskContract {
    interface View {
        fun showTasks(tasks: List<Task>)

        fun showError(message: String)

        fun onTaskAdded()
    }

    interface Presenter {
        fun loadTasks()

        fun addTask(name: String, details: String, category: Category, priority: Priority)

        fun toggleTaskStatus(task: Task, isCompleted: Boolean)

        fun deleteTask(task: Task)

        fun setCategoryFilter(category: Category?)

        fun setStatusFilter(status: Boolean?)
    }
}
