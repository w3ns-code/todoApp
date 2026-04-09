package com.lawensCeide.todolist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.lawensCeide.todolist.adapter.TaskAdapter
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

        adapter = TaskAdapter(repository.fetchAllTasks())
        recyclerTasks.layoutManager = LinearLayoutManager(this)
        recyclerTasks.adapter = adapter
    }
}