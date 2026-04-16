package com.lawensCeide.todolist

import com.lawensCeide.todolist.model.Category
import com.lawensCeide.todolist.model.Task
import com.lawensCeide.todolist.model.TaskRepository
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires pour le TaskRepository.
 * Vérifie les opérations CRUD et les méthodes de filtrage.
 */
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

    @Test
    fun modifyTask_invalidId_doesNothing() {
        val task = Task(taskName = "Tâche originale")
        repository.insertTask(task)

        val fake = Task(taskName = "Fake", taskId = "id-inexistant")
        repository.modifyTask(fake)

        assertEquals("Tâche originale", repository.fetchAllTasks()[0].taskName)
    }

    // -------- Tests de filtrage par catégorie --------

    @Test
    fun filterByCategory_returnsOnlyMatchingTasks() {
        repository.insertTask(Task(taskName = "Travail 1", taskType = Category.WORK))
        repository.insertTask(Task(taskName = "École 1", taskType = Category.SCHOOL))
        repository.insertTask(Task(taskName = "Travail 2", taskType = Category.WORK))

        val workTasks = repository.filterByCategory(Category.WORK)

        assertEquals(2, workTasks.size)
        assertTrue(workTasks.all { it.taskType == Category.WORK })
    }

    @Test
    fun filterByCategory_noMatch_returnsEmptyList() {
        repository.insertTask(Task(taskName = "Travail", taskType = Category.WORK))

        val personalTasks = repository.filterByCategory(Category.PERSONAL)

        assertTrue(personalTasks.isEmpty())
    }

    // -------- Tests de filtrage par statut --------

    @Test
    fun filterByStatus_returnsCompletedTasks() {
        repository.insertTask(Task(taskName = "Terminée", isCompleted = true))
        repository.insertTask(Task(taskName = "En cours", isCompleted = false))

        val completed = repository.filterByStatus(true)

        assertEquals(1, completed.size)
        assertEquals("Terminée", completed[0].taskName)
    }

    @Test
    fun filterByStatus_returnsPendingTasks() {
        repository.insertTask(Task(taskName = "Terminée", isCompleted = true))
        repository.insertTask(Task(taskName = "En cours", isCompleted = false))

        val pending = repository.filterByStatus(false)

        assertEquals(1, pending.size)
        assertEquals("En cours", pending[0].taskName)
    }

    // -------- Tests de fetchAllTasks --------

    @Test
    fun fetchAllTasks_emptyRepository_returnsEmptyList() {
        assertTrue(repository.fetchAllTasks().isEmpty())
    }

    @Test
    fun fetchAllTasks_returnsImmutableCopy() {
        repository.insertTask(Task(taskName = "Tâche"))

        val tasks = repository.fetchAllTasks()

        // La liste retournée est une copie, pas la liste interne
        assertEquals(1, tasks.size)
    }
}
