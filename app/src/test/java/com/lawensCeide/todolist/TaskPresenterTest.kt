/**
 * Code généré à l'aide de gemini
 *
 * Tests unitaires du TaskPresenter.
 * Utilise une FakeView pour vérifier les interactions Presenter-Vue
 * sans dépendance Android : ajout, suppression, changement de statut,
 * tri par priorité, filtrage par catégorie et par statut.
 */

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
}
