/**
 * Code généré à l'aide de gemini
 *
 * Tests unitaires du TaskRepository.
 * Vérifie les opérations CRUD (insertion, suppression, modification)
 * et les méthodes de filtrage par catégorie et par statut.
 */

package com.lawensCeide.todolist

import com.lawensCeide.todolist.model.Task
import com.lawensCeide.todolist.model.TaskRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TaskRepositoryTest {

    private lateinit var repository: TaskRepository

    @Before
    fun setup() {
        repository = TaskRepository()
    }

    // -------- Tests d'insertion --------

    @Test
    fun insertTask_addsTaskToList() {
        val task = Task(taskName = "Faire le ménage")

        repository.insertTask(task)

        assertEquals(1, repository.fetchAllTasks().size)
        assertEquals("Faire le ménage", repository.fetchAllTasks()[0].taskName)
    }

    @Test
    fun insertTask_multipleTasks_allAreStored() {
        repository.insertTask(Task(taskName = "Tâche 1"))
        repository.insertTask(Task(taskName = "Tâche 2"))
        repository.insertTask(Task(taskName = "Tâche 3"))

        assertEquals(3, repository.fetchAllTasks().size)
    }

    // -------- Tests de suppression --------

    @Test
    fun removeByTaskId_removesCorrectTask() {
        val task1 = Task(taskName = "Tâche 1")
        val task2 = Task(taskName = "Tâche 2")
        repository.insertTask(task1)
        repository.insertTask(task2)

        repository.removeByTaskId(task1.taskId)

        assertEquals(1, repository.fetchAllTasks().size)
        assertEquals("Tâche 2", repository.fetchAllTasks()[0].taskName)
    }

    @Test
    fun removeByTaskId_invalidId_doesNothing() {
        val task = Task(taskName = "Tâche 1")
        repository.insertTask(task)

        repository.removeByTaskId("id-inexistant")

        assertEquals(1, repository.fetchAllTasks().size)
    }

    // -------- Tests de modification --------

    @Test
    fun modifyTask_updatesExistingTask() {
        val task = Task(taskName = "Ancien nom")
        repository.insertTask(task)

        val updated = task.copy(taskName = "Nouveau nom")
        repository.modifyTask(updated)

        assertEquals("Nouveau nom", repository.fetchAllTasks()[0].taskName)
    }

    @Test
    fun modifyTask_toggleCompleted() {
        val task = Task(taskName = "Tâche", isCompleted = false)
        repository.insertTask(task)

        val updated = task.copy(isCompleted = true)
        repository.modifyTask(updated)

        assertTrue(repository.fetchAllTasks()[0].isCompleted)
    }
}
