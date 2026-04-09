package com.lawensCeide.todolist

import android.os.Bundle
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

        AlertDialog.Builder(this)
            .setTitle("Nouvelle tâche")
            .setView(dialogView)
            .setPositiveButton("Ajouter") { _, _ ->
                val name = etName.text.toString().trim()
                if (name.isNotEmpty()) {
                    val task = Task(
                        taskName = name,
                        taskDetails = etDetails.text.toString().trim()
                    )
                    repository.insertTask(task)
                    adapter.updateTasks(repository.fetchAllTasks())
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}