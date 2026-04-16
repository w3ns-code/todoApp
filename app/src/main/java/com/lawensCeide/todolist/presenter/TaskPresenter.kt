/**
 * Code généré à l'aide de claude.ai
 *
 * Presenter de l'architecture MVP.
 * Contient toute la logique métier : ajout avec validation,
 * suppression, changement de statut, filtrage par catégorie
 * et par statut, et tri par priorité. Aucune dépendance Android.
 */

package com.lawensCeide.todolist.presenter

import com.lawensCeide.todolist.model.Category
import com.lawensCeide.todolist.model.Priority
import com.lawensCeide.todolist.model.Task
import com.lawensCeide.todolist.model.TaskRepository

class TaskPresenter(
    private val view: TaskContract.View,
    private val repository: TaskRepository
) : TaskContract.Presenter {

    private var currentCategoryFilter: Category? = null
    private var currentStatusFilter: Boolean? = null

    override fun loadTasks() {
        var tasks = repository.fetchAllTasks()

        if (currentCategoryFilter != null) {
            tasks = tasks.filter { it.taskType == currentCategoryFilter }
        }

        if (currentStatusFilter != null) {
            tasks = tasks.filter { it.isCompleted == currentStatusFilter }
        }

        tasks = tasks.sortedBy {
            when (it.taskLevel) {
                Priority.HAUTE -> 0
                Priority.MOYENNE -> 1
                Priority.BASSE -> 2
            }
        }

        view.showTasks(tasks)
    }

    override fun addTask(name: String, details: String, category: Category, priority: Priority) {
        if (name.isBlank()) {
            view.showError("Le nom de la tâche est obligatoire")
            return
        }

        val task = Task(
            taskName = name,
            taskDetails = details,
            taskType = category,
            taskLevel = priority
        )
        repository.insertTask(task)
        view.onTaskAdded()
        loadTasks()
    }

    override fun toggleTaskStatus(task: Task, isCompleted: Boolean) {
        val updated = task.copy(isCompleted = isCompleted)
        repository.modifyTask(updated)
        loadTasks()
    }

    override fun deleteTask(task: Task) {
        repository.removeByTaskId(task.taskId)
        loadTasks()
    }

    override fun setCategoryFilter(category: Category?) {
        currentCategoryFilter = category
        loadTasks()
    }

    override fun setStatusFilter(status: Boolean?) {
        currentStatusFilter = status
        loadTasks()
    }
}
