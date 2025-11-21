package com.example.mc_assignmet_team77

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var taskDao: TaskDao
    private val filterDate = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        taskDao = AppDatabase.getDatabase(applicationContext).taskDao()

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerTasks)
        val adapter = TaskAdapter { task ->
            val shareText = "Task: ${task.taskName}\nDate: ${task.createdDate}"
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, null)
            startActivity(shareIntent)
        }
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            filterDate.flatMapLatest { date ->
                if (date == null) {
                    taskDao.getAllTasks()
                } else {
                    taskDao.getTasksByDate(date)
                }
            }.collect { tasks ->
                adapter.submitList(tasks)
            }
        }

        val datePicker = findViewById<DatePicker>(R.id.datePicker)
        val addTaskButton = findViewById<Button>(R.id.btnAdd)
        val taskNameEditText = findViewById<EditText>(R.id.editTaskName)

        addTaskButton.setOnClickListener {
            val day = datePicker.dayOfMonth
            val month = datePicker.month + 1
            val year = datePicker.year
            val date = "$year-$month-$day"
            val taskName = taskNameEditText.text.toString()
            if (taskName.isNotEmpty()) {
                val task = Task(
                    taskName = taskName,
                    createdDate = date
                )
                lifecycleScope.launch {
                    taskDao.insertTask(task)
                }
                taskNameEditText.text.clear()
            }
        }

        val showAllTasksButton = findViewById<Button>(R.id.btnShowAll)
        showAllTasksButton.setOnClickListener {
            filterDate.value = null
        }

        val btnFilter = findViewById<Button>(R.id.btnFilter)
        btnFilter.setOnClickListener {
            val day = datePicker.dayOfMonth
            val month = datePicker.month + 1
            val year = datePicker.year
            val date = "$year-$month-$day"
            filterDate.value = date
        }
    }
}
