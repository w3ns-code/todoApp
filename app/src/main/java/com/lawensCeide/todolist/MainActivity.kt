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

class MainActivity : AppCompatActivity() {

    private val repository = TaskRepository()

    private lateinit var recyclerTasks: RecyclerView
    private lateinit var fabAdd: FloatingActionButton

    private lateinit var adapter: TaskAdapter

    private var currentFilter: Category? = null

    private lateinit var allFilter: MaterialButton

    private lateinit var workFilter: MaterialButton

    private lateinit var schoolFilter: MaterialButton

    private lateinit var personalFilter: MaterialButton

    private lateinit var otherFilter: MaterialButton

    private var currentStatusFilter: Boolean? = null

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

        recyclerTasks = findViewById(R.id.recyclerTasks)

        fabAdd = findViewById(R.id.fabAdd)

        allFilter = findViewById(R.id.allFilter)

        workFilter = findViewById(R.id.workFilter)

        schoolFilter = findViewById(R.id.schoolFilter)

        personalFilter = findViewById(R.id.personalFilter)

        otherFilter = findViewById(R.id.otherFilter)
        setupFilters()


        filterStatusAll = findViewById(R.id.filterStatusAll)

        filterStatusPending = findViewById(R.id.filterStatusPending)

        filterStatusDone = findViewById(R.id.filterStatusDone)

        setupStatusFilters()

        adapter = TaskAdapter(
            tasks = repository.fetchAllTasks(),
            onTaskChecked = { task, isChecked ->
                val updated = task.copy(isCompleted = isChecked)
                repository.modifyTask(updated)
                refreshTasks()
            },
            onTaskDeleted = { task ->
                repository.removeByTaskId(task.taskId)
                refreshTasks()
            }
        )

        recyclerTasks.layoutManager = LinearLayoutManager(this)
        recyclerTasks.adapter = adapter

        setupFilters()
        setupStatusFilters()

        fabAdd.setOnClickListener {
            showAddTaskDialog()
        }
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
                if (name.isEmpty()) {
                    Snackbar.make(recyclerTasks, "Le nom de la tâche est obligatoire", Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (name.isNotEmpty()) {
                    val priority = when (rgPriority.checkedRadioButtonId) {
                        R.id.rbBasse -> Priority.BASSE
                        R.id.rbHaute -> Priority.HAUTE
                        else -> Priority.MOYENNE
                    }
                    val category = categoryValues[spinnerCategory.selectedItemPosition]

                    val task = Task(
                        taskName = name,
                        taskDetails = etDetails.text.toString().trim(),
                        taskLevel = priority,
                        taskType = category
                    )
                    repository.insertTask(task)
                    refreshTasks()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
    private fun setupFilters() {
        val filters = listOf(allFilter, workFilter, schoolFilter, personalFilter, otherFilter)

        fun selectFilter(selected: MaterialButton) {
            filters.forEach { it.setStyle(if (it == selected) "tonal" else "outlined") }
        }

        allFilter.setOnClickListener { currentFilter = null; selectFilter(allFilter); refreshTasks() }
        workFilter.setOnClickListener { currentFilter = Category.WORK; selectFilter(workFilter); refreshTasks() }
        schoolFilter.setOnClickListener { currentFilter = Category.SCHOOL; selectFilter(schoolFilter); refreshTasks() }
        personalFilter.setOnClickListener { currentFilter = Category.PERSONAL; selectFilter(personalFilter); refreshTasks() }
        otherFilter.setOnClickListener { currentFilter = Category.OTHER; selectFilter(otherFilter); refreshTasks() }
    }

    private fun refreshTasks() {
        var tasks = repository.fetchAllTasks()

        if (currentFilter != null) {
            tasks = tasks.filter { it.taskType == currentFilter }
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

        adapter.updateTasks(tasks)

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

    private fun setupStatusFilters() {
        val allStatusChips = listOf(filterStatusAll, filterStatusPending, filterStatusDone)

        fun selectStatusChip(selected: MaterialButton) {
            allStatusChips.forEach { it.setStyle(if (it == selected) "tonal" else "outlined") }
        }

        filterStatusAll.setOnClickListener {
            currentStatusFilter = null
            selectStatusChip(filterStatusAll)
            refreshTasks()
        }
        filterStatusPending.setOnClickListener {
            currentStatusFilter = false
            selectStatusChip(filterStatusPending)
            refreshTasks()
        }
        filterStatusDone.setOnClickListener {
            currentStatusFilter = true
            selectStatusChip(filterStatusDone)
            refreshTasks()
        }
    }
}