package com.adel.pmob8

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.adel.pmob8.databinding.ActivityMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private lateinit var taskAdapter: TaskAdapter
    private val taskList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Firebase
        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        // Setup RecyclerView
        taskAdapter = TaskAdapter(taskList, tasksRef, this)
        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }

        // Load tasks from Firebase
        loadTasks()

        // Setup FAB click listener
        setupAddButton()
    }

    private fun loadTasks() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                taskList.clear()

                for (taskSnapshot in snapshot.children) {
                    val task = taskSnapshot.getValue(Task::class.java)
                    task?.let {
                        it.id = taskSnapshot.key
                        taskList.add(it)
                    }
                }

                // Sort tasks: uncompleted tasks first, then completed tasks
                taskList.sortBy { it.isCompleted }

                // Notify adapter about data changes
                taskAdapter.notifyDataSetChanged()

                // Update empty state visibility
                updateEmptyState()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@MainActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAddTask.setOnClickListener {
            val dialog = AddTaskDialog(this, tasksRef, null)
            dialog.show()
        }
    }

    private fun updateEmptyState() {
        if (taskList.isEmpty()) {
            binding.rvTasks.visibility = View.GONE
            binding.emptyStateView.visibility = View.VISIBLE
        } else {
            binding.rvTasks.visibility = View.VISIBLE
            binding.emptyStateView.visibility = View.GONE
        }
    }
}