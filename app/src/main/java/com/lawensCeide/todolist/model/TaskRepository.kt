package com.lawensCeide.todolist.model

class TaskRepository {
    private val taskList = mutableListOf<Task>()

    // Supprime une tache via son identifiant unique
    fun removeByTaskId(taskId: String) {
        taskList.removeIf { it.taskId == taskId }
    }

    // Retourne les taches selon leur statut (completee ou non)
    fun filterByStatus(completed: Boolean): List<Task> {
        return taskList.filter { it.isCompleted == completed }
    }

    // Retourne les taches appartenant a une categorie donnee
    fun filterByCategory(category: Category): List<Task> {
        return taskList.filter { it.taskType == category }
    }

    // Remplace une tache existante par sa version mise a jour
    fun modifyTask(updatedTask: Task) {
        val targetIndex = taskList.indexOfFirst { it.taskId == updatedTask.taskId }
        if (targetIndex != -1) {
            taskList[targetIndex] = updatedTask
        }
    }

    // Ajoute une nouvelle tache a la liste
    fun insertTask(task: Task) {
        taskList.add(task)
    }

    // Retourne une copie immuable de toutes les taches
    fun fetchAllTasks(): List<Task> {
        return taskList.toList()
    }
}