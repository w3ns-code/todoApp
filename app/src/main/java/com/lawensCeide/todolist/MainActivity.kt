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
import com.google.android.material.floatingactionbutton.FloatingActionButton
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

        adapter = TaskAdapter(
            tasks = repository.fetchAllTasks(),
            onTaskChecked = { task, isChecked ->
                val updated = task.copy(isCompleted = isChecked)
                repository.modifyTask(updated)
                adapter.updateTasks(repository.fetchAllTasks())
            },
            onTaskDeleted = { task ->
                repository.removeByTaskId(task.taskId)
                adapter.updateTasks(repository.fetchAllTasks())
            }
        )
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
                    adapter.updateTasks(repository.fetchAllTasks())
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}