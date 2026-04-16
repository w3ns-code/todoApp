/**
 * Code généré à l'aide de claude.ai
 *
 * Vue principale de l'architecture MVP. Gère uniquement l'affichage :
 * RecyclerView, filtres par catégorie et statut, dialog d'ajout de
 * tâche et Snackbar de feedback. Toute la logique métier est déléguée
 * au TaskPresenter via le contrat TaskContract.
 */

package com.lawensCeide.todolist

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.RadioGroup
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.lawensCeide.todolist.adapter.TaskAdapter
import com.lawensCeide.todolist.model.Category
import com.lawensCeide.todolist.model.Priority
import com.lawensCeide.todolist.model.Task
import com.lawensCeide.todolist.model.TaskRepository
import com.lawensCeide.todolist.presenter.TaskContract
import com.lawensCeide.todolist.presenter.TaskPresenter

class MainActivity : AppCompatActivity(), TaskContract.View {

    private lateinit var presenter: TaskContract.Presenter

    private lateinit var recyclerTasks: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var adapter: TaskAdapter

    private lateinit var allFilter: MaterialButton
    private lateinit var workFilter: MaterialButton
    private lateinit var schoolFilter: MaterialButton
    private lateinit var personalFilter: MaterialButton
    private lateinit var otherFilter: MaterialButton

    private lateinit var filterStatusAll: MaterialButton
    private lateinit var filterStatusPending: MaterialButton
    private lateinit var filterStatusDone: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupRecyclerView()
        setupCategoryFilters()
        setupStatusFilters()

        presenter = TaskPresenter(this, TaskRepository())

        fabAdd.setOnClickListener { showAddTaskDialog() }

        presenter.loadTasks()
    }

    private fun bindViews() {
        recyclerTasks = findViewById(R.id.recyclerTasks)
        fabAdd = findViewById(R.id.fabAdd)

        allFilter = findViewById(R.id.allFilter)
        workFilter = findViewById(R.id.workFilter)
        schoolFilter = findViewById(R.id.schoolFilter)
        personalFilter = findViewById(R.id.personalFilter)
        otherFilter = findViewById(R.id.otherFilter)

        filterStatusAll = findViewById(R.id.filterStatusAll)
        filterStatusPending = findViewById(R.id.filterStatusPending)
        filterStatusDone = findViewById(R.id.filterStatusDone)
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            tasks = emptyList(),
            onTaskChecked = { task, isChecked ->
                presenter.toggleTaskStatus(task, isChecked)
            },
            onTaskDeleted = { task ->
                presenter.deleteTask(task)
            }
        )
        recyclerTasks.layoutManager = LinearLayoutManager(this)
        recyclerTasks.adapter = adapter
    }

    private fun setupCategoryFilters() {
        val filters = listOf(allFilter, workFilter, schoolFilter, personalFilter, otherFilter)

        fun selectFilter(selected: MaterialButton) {
            filters.forEach { it.setStyle(if (it == selected) "tonal" else "outlined") }
        }

        allFilter.setOnClickListener { selectFilter(allFilter); presenter.setCategoryFilter(null) }
        workFilter.setOnClickListener { selectFilter(workFilter); presenter.setCategoryFilter(Category.WORK) }
        schoolFilter.setOnClickListener { selectFilter(schoolFilter); presenter.setCategoryFilter(Category.SCHOOL) }
        personalFilter.setOnClickListener { selectFilter(personalFilter); presenter.setCategoryFilter(Category.PERSONAL) }
        otherFilter.setOnClickListener { selectFilter(otherFilter); presenter.setCategoryFilter(Category.OTHER) }
    }

    private fun setupStatusFilters() {
        val statusFilters = listOf(filterStatusAll, filterStatusPending, filterStatusDone)

        fun selectStatusFilter(selected: MaterialButton) {
            statusFilters.forEach { it.setStyle(if (it == selected) "tonal" else "outlined") }
        }

        filterStatusAll.setOnClickListener { selectStatusFilter(filterStatusAll); presenter.setStatusFilter(null) }
        filterStatusPending.setOnClickListener { selectStatusFilter(filterStatusPending); presenter.setStatusFilter(false) }
        filterStatusDone.setOnClickListener { selectStatusFilter(filterStatusDone); presenter.setStatusFilter(true) }
    }

    override fun showTasks(tasks: List<Task>) {
        adapter.updateTasks(tasks)
    }

    override fun showError(message: String) {
        Snackbar.make(recyclerTasks, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onTaskAdded() {
        Snackbar.make(recyclerTasks, "Tâche ajoutée !", Snackbar.LENGTH_SHORT).show()
    }

    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.create_task_dialog, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etTaskName)
        val etDetails = dialogView.findViewById<TextInputEditText>(R.id.etTaskDetails)
        val spinnerCategory = dialogView.findViewById<Spinner>(R.id.spinnerCategory)
        val rgPriority = dialogView.findViewById<RadioGroup>(R.id.rgPriority)

        val categoryLabels = listOf("Autre", "Travail", "École", "Personnel")
        val categoryValues = listOf(Category.OTHER, Category.WORK, Category.SCHOOL, Category.PERSONAL)
        spinnerCategory.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categoryLabels)

        AlertDialog.Builder(this)
            .setTitle("Nouvelle tâche")
            .setView(dialogView)
            .setPositiveButton("Ajouter") { _, _ ->
                val name = etName.text.toString().trim()
                val details = etDetails.text.toString().trim()
                val priority = when (rgPriority.checkedRadioButtonId) {
                    R.id.rbBasse -> Priority.BASSE
                    R.id.rbHaute -> Priority.HAUTE
                    else -> Priority.MOYENNE
                }
                val category = categoryValues[spinnerCategory.selectedItemPosition]

                presenter.addTask(name, details, category, priority)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun MaterialButton.setStyle(style: String) {
        if (style == "tonal") {
            setBackgroundColor(android.graphics.Color.parseColor("#E8DEF8"))
            setTextColor(android.graphics.Color.parseColor("#6200EE"))
            strokeWidth = 0
        } else {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            setTextColor(android.graphics.Color.parseColor("#6200EE"))
            strokeWidth = 2
            strokeColor = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#6200EE")
            )
        }
    }
}
