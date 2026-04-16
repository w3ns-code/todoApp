package com.lawensCeide.todolist

import com.lawensCeide.todolist.model.Category
import com.lawensCeide.todolist.model.Priority
import com.lawensCeide.todolist.model.Task
import com.lawensCeide.todolist.model.TaskRepository
import com.lawensCeide.todolist.presenter.TaskContract
import com.lawensCeide.todolist.presenter.TaskPresenter
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Tests unitaires pour le TaskPresenter.
 * Utilise une FakeView pour vérifier les appels du Presenter vers la Vue.
 * C'est l'avantage du MVP : on peut tester la logique métier sans Android.
 */
class TaskPresenterTest {

    private lateinit var presenter: TaskContract.Presenter
    private lateinit var repository: TaskRepository
    private lateinit var fakeView: FakeView

    class FakeView : TaskContract.View {
        var displayedTasks: List<Task> = emptyList()
        var lastError: String? = null
        var taskAddedCount: Int = 0

        override fun showTasks(tasks: List<Task>) {
            displayedTasks = tasks
        }

        override fun showError(message: String) {
            lastError = message
        }

        override fun onTaskAdded() {
            taskAddedCount++
        }
    }

    @Before
    fun setup() {
        repository = TaskRepository()
        fakeView = FakeView()
        presenter = TaskPresenter(fakeView, repository)
    }

    // -------- Tests d'ajout de tâche --------

    @Test
    fun addTask_validName_taskIsAddedAndDisplayed() {
        presenter.addTask("Ma tâche", "Détails", Category.WORK, Priority.HAUTE)

        assertEquals(1, fakeView.displayedTasks.size)
        assertEquals("Ma tâche", fakeView.displayedTasks[0].taskName)
        assertEquals(1, fakeView.taskAddedCount)
    }

    @Test
    fun addTask_emptyName_showsError() {
        presenter.addTask("", "Détails", Category.WORK, Priority.HAUTE)

        assertEquals("Le nom de la tâche est obligatoire", fakeView.lastError)
        assertTrue(fakeView.displayedTasks.isEmpty())
        assertEquals(0, fakeView.taskAddedCount)
    }

    @Test
    fun addTask_blankName_showsError() {
        presenter.addTask("   ", "Détails", Category.WORK, Priority.HAUTE)

        assertEquals("Le nom de la tâche est obligatoire", fakeView.lastError)
        assertTrue(fakeView.displayedTasks.isEmpty())
    }

    @Test
    fun addTask_noDetails_taskIsAddedWithEmptyDetails() {
        presenter.addTask("Tâche", "", Category.OTHER, Priority.BASSE)

        assertEquals(1, fakeView.displayedTasks.size)
        assertEquals("", fakeView.displayedTasks[0].taskDetails)
    }

    // -------- Tests de suppression --------

    @Test
    fun deleteTask_removesTaskFromList() {
        presenter.addTask("Tâche 1", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("Tâche 2", "", Category.WORK, Priority.HAUTE)
        val taskToDelete = fakeView.displayedTasks[0]

        presenter.deleteTask(taskToDelete)

        assertEquals(1, fakeView.displayedTasks.size)
        assertEquals("Tâche 2", fakeView.displayedTasks[0].taskName)
    }

    // -------- Tests de changement de statut --------

    @Test
    fun toggleTaskStatus_markAsCompleted() {
        presenter.addTask("Tâche", "", Category.WORK, Priority.HAUTE)
        val task = fakeView.displayedTasks[0]

        presenter.toggleTaskStatus(task, true)

        assertTrue(fakeView.displayedTasks[0].isCompleted)
    }

    @Test
    fun toggleTaskStatus_markAsNotCompleted() {
        presenter.addTask("Tâche", "", Category.WORK, Priority.HAUTE)
        val task = fakeView.displayedTasks[0]
        presenter.toggleTaskStatus(task, true)

        presenter.toggleTaskStatus(fakeView.displayedTasks[0], false)

        assertFalse(fakeView.displayedTasks[0].isCompleted)
    }

    // -------- Tests de tri par priorité --------

    @Test
    fun loadTasks_sortedByPriority_highFirst() {
        presenter.addTask("Basse", "", Category.WORK, Priority.BASSE)
        presenter.addTask("Haute", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("Moyenne", "", Category.WORK, Priority.MOYENNE)

        presenter.loadTasks()

        assertEquals(Priority.HAUTE, fakeView.displayedTasks[0].taskLevel)
        assertEquals(Priority.MOYENNE, fakeView.displayedTasks[1].taskLevel)
        assertEquals(Priority.BASSE, fakeView.displayedTasks[2].taskLevel)
    }

    // -------- Tests de filtre par catégorie --------

    @Test
    fun setCategoryFilter_showsOnlyMatchingCategory() {
        presenter.addTask("Travail", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("École", "", Category.SCHOOL, Priority.HAUTE)
        presenter.addTask("Travail 2", "", Category.WORK, Priority.MOYENNE)

        presenter.setCategoryFilter(Category.WORK)

        assertEquals(2, fakeView.displayedTasks.size)
        assertTrue(fakeView.displayedTasks.all { it.taskType == Category.WORK })
    }

    @Test
    fun setCategoryFilter_null_showsAllTasks() {
        presenter.addTask("Travail", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("École", "", Category.SCHOOL, Priority.HAUTE)

        presenter.setCategoryFilter(Category.WORK)
        assertEquals(1, fakeView.displayedTasks.size)

        presenter.setCategoryFilter(null)
        assertEquals(2, fakeView.displayedTasks.size)
    }

    @Test
    fun setCategoryFilter_noMatch_showsEmptyList() {
        presenter.addTask("Travail", "", Category.WORK, Priority.HAUTE)

        presenter.setCategoryFilter(Category.PERSONAL)

        assertTrue(fakeView.displayedTasks.isEmpty())
    }

    // -------- Tests de filtre par statut --------

    @Test
    fun setStatusFilter_completedOnly() {
        presenter.addTask("Tâche 1", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("Tâche 2", "", Category.WORK, Priority.HAUTE)
        presenter.toggleTaskStatus(fakeView.displayedTasks[0], true)

        presenter.setStatusFilter(true)

        assertEquals(1, fakeView.displayedTasks.size)
        assertTrue(fakeView.displayedTasks[0].isCompleted)
    }

    @Test
    fun setStatusFilter_pendingOnly() {
        presenter.addTask("Tâche 1", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("Tâche 2", "", Category.WORK, Priority.HAUTE)
        presenter.toggleTaskStatus(fakeView.displayedTasks[0], true)

        presenter.setStatusFilter(false)

        assertEquals(1, fakeView.displayedTasks.size)
        assertFalse(fakeView.displayedTasks[0].isCompleted)
    }

    @Test
    fun setStatusFilter_null_showsAll() {
        presenter.addTask("Tâche 1", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("Tâche 2", "", Category.WORK, Priority.HAUTE)
        presenter.toggleTaskStatus(fakeView.displayedTasks[0], true)

        presenter.setStatusFilter(null)

        assertEquals(2, fakeView.displayedTasks.size)
    }

    // -------- Tests de combinaison de filtres --------

    @Test
    fun combinedFilters_categoryAndStatus() {
        presenter.addTask("Travail terminé", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("Travail en cours", "", Category.WORK, Priority.MOYENNE)
        presenter.addTask("École terminée", "", Category.SCHOOL, Priority.HAUTE)
        presenter.toggleTaskStatus(fakeView.displayedTasks[0], true)
        presenter.toggleTaskStatus(fakeView.displayedTasks[2], true)

        // Filtre : catégorie WORK + statut terminé
        presenter.setCategoryFilter(Category.WORK)
        presenter.setStatusFilter(true)

        assertEquals(1, fakeView.displayedTasks.size)
        assertEquals("Travail terminé", fakeView.displayedTasks[0].taskName)
    }

    @Test
    fun combinedFilters_categoryAndPrioritySorting() {
        presenter.addTask("Basse travail", "", Category.WORK, Priority.BASSE)
        presenter.addTask("Haute travail", "", Category.WORK, Priority.HAUTE)
        presenter.addTask("Haute école", "", Category.SCHOOL, Priority.HAUTE)

        presenter.setCategoryFilter(Category.WORK)

        assertEquals(2, fakeView.displayedTasks.size)
        assertEquals(Priority.HAUTE, fakeView.displayedTasks[0].taskLevel)
        assertEquals(Priority.BASSE, fakeView.displayedTasks[1].taskLevel)
    }
}
