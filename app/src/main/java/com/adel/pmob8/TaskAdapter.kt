package com.adel.pmob8

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.adel.pmob8.databinding.TaskItemBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.database.DatabaseReference

class TaskAdapter(
    private val tasks: List<Task>,
    private val tasksRef: DatabaseReference,
    private val context: MainActivity
) :
    RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(private val binding: TaskItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task){
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            binding.tvDeadline.text = task.deadline
            binding.checkBoxTask.isChecked = task.isCompleted

            // Update appearance based on completion status
            updateTaskAppearance(task.isCompleted)

            binding.checkBoxTask.setOnCheckedChangeListener { _, isChecked ->
                task.id?.let { taskId ->
                    tasksRef.child(taskId).child("completed").setValue(isChecked)
                        .addOnSuccessListener {
                            // Update appearance immediately
                            updateTaskAppearance(isChecked)

                            val message = if (isChecked) "Tugas Selesai! ✓" else "Tugas Belum Selesai"
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener { error ->
                            Toast.makeText(context, "Gagal update: ${error.message}", Toast.LENGTH_SHORT).show()
                            // Revert checkbox if failed
                            binding.checkBoxTask.isChecked = !isChecked
                        }
                }
            }

            binding.btnDelete.setOnClickListener {
                deleteTask(task, adapterPosition)
            }

            binding.btnEdit.setOnClickListener {
                val dialog = AddTaskDialog(context, tasksRef, task)
                dialog.show()
            }
        }

        private fun updateTaskAppearance(isCompleted: Boolean) {
            if (isCompleted) {
                // Apply completed style
                binding.tvTitle.apply {
                    paintFlags = paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    setTextColor(Color.parseColor("#FFCDD5DD"))
                }
                binding.tvDescription.apply {
                    setTextColor(Color.parseColor("#FFE5E9ED"))
                }
                binding.tvDeadline.apply {
                    setTextColor(Color.parseColor("#FFCDD5DD"))
                }

                // Change deadline container background
                binding.deadlineContainer.apply {
                    setBackgroundResource(R.drawable.deadline_background_completed)
                }

                // Change accent bar color
                binding.accentBar.apply {
                    setBackgroundResource(R.drawable.accent_bar_completed)
                }

                // Reduce card opacity
                binding.cardTaskItem.alpha = 0.7f

            } else {
                // Apply normal style
                binding.tvTitle.apply {
                    paintFlags = paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    setTextColor(Color.parseColor("#FF6B7F8E"))
                }
                binding.tvDescription.apply {
                    setTextColor(Color.parseColor("#FF9CA8B3"))
                }
                binding.tvDeadline.apply {
                    setTextColor(Color.parseColor("#FFFF9EB7"))
                }

                // Restore deadline container background
                binding.deadlineContainer.apply {
                    setBackgroundResource(R.drawable.deadline_background_completed)
                }

                // Restore accent bar color
                binding.accentBar.apply {
                    setBackgroundResource(R.drawable.task_accent_bar)
                }

                // Restore card opacity
                binding.cardTaskItem.alpha = 1.0f
            }
        }

        private fun deleteTask(task: Task, position: Int) {
            task.id?.let { taskId ->
                tasksRef.child(taskId).removeValue()
                    .addOnSuccessListener {
                        Snackbar.make(binding.root, "Tugas dihapus", Snackbar.LENGTH_LONG)
                            .setAction("Undo") {
                                tasksRef.child(taskId).setValue(task)
                                Toast.makeText(context, "Tugas dikembalikan", Toast.LENGTH_SHORT).show()
                            }
                            .show()
                    }
                    .addOnFailureListener { error ->
                        Toast.makeText(context, "Gagal hapus: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = TaskItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task)
    }

    override fun getItemCount() = tasks.size
}