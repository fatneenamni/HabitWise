package com.example.habitwise

import android.view.View
import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.TextView
import android.widget.ProgressBar
import android.widget.EditText
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ImageButton
import android.app.AlertDialog
import android.widget.Spinner
import android.widget.SeekBar
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    // Store the information for each habit
    data class HabitItem(
        var name: String,
        var category: String,
        var duration: Int,
        var priority: String,
        val checkBox: CheckBox
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Find original checkboxes
        val checkDrinkWater = findViewById<CheckBox>(R.id.checkDrinkWater)
        val checkReadBook = findViewById<CheckBox>(R.id.checkReadBook)
        val checkExercise = findViewById<CheckBox>(R.id.checkExercise)

        // Find progress views
        val txtProgress = findViewById<TextView>(R.id.txtProgress)
        val txtCompleted = findViewById<TextView>(R.id.txtCompleted)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        // Find available time views
        val txtAvailableTime =
            findViewById<TextView>(R.id.txtAvailableTime)

        val seekAvailableTime =
            findViewById<SeekBar>(R.id.seekAvailableTime)

        // Update available time when slider moves
        seekAvailableTime.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    val availableTime = progress + 5

                    txtAvailableTime.text =
                        "$availableTime minutes"
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                }
            }
        )

        // Find habit input fields
        val edtHabitName = findViewById<EditText>(R.id.edtHabitName)
        val edtDuration = findViewById<EditText>(R.id.edtDuration)

        // Find dropdowns
        val spnCategory = findViewById<Spinner>(R.id.spnCategory)
        val spnPriority = findViewById<Spinner>(R.id.spnPriority)

        // Find buttons and container
        val btnAddHabit = findViewById<Button>(R.id.btnAddHabit)
        val habitLayout = findViewById<LinearLayout>(R.id.habitContainer)

        // Find Analyse My Day button
        val btnAnalyse = findViewById<Button>(R.id.btnAnalyse)

        val btnSavedResult = findViewById<Button>(R.id.btnSavedResult)

        val btnAbout = findViewById<Button>(R.id.btnAbout)

        // Find analysis results section
        val analysisResults =
            findViewById<LinearLayout>(R.id.analysisResults)

        val txtConsistency =
            findViewById<TextView>(R.id.txtConsistency)

        val txtRemainingWorkload =
            findViewById<TextView>(R.id.txtRemainingWorkload)

        val txtRecommendedHabit =
            findViewById<TextView>(R.id.txtRecommendedHabit)

        val txtRecommendationMessage =
            findViewById<TextView>(R.id.txtRecommendationMessage)

        // Category options
        val categories = listOf(
            "Study",
            "Health",
            "Personal",
            "Others"
        )

        // Priority options
        val priorities = listOf(
            "High",
            "Medium",
            "Low"
        )

        // Set up category dropdown
        val categoryAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        categoryAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spnCategory.adapter = categoryAdapter

        // Set up priority dropdown
        val priorityAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            priorities
        )

        priorityAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spnPriority.adapter = priorityAdapter

        // Store all habits
        val habitList = mutableListOf<HabitItem>()

        // Add original habits with default details
        habitList.add(
            HabitItem("Drink water", "Health", 2, "High", checkDrinkWater)
        )

        habitList.add(
            HabitItem("Read a book", "Personal", 30, "Medium", checkReadBook)
        )

        habitList.add(
            HabitItem("Exercise", "Health", 30, "High", checkExercise)
        )

        // Calculate progress
        fun updateProgress() {

            val total = habitList.size
            var completed = 0

            for (habit in habitList) {
                if (habit.checkBox.isChecked) {
                    completed++
                }
            }

            val percentage = if (total > 0) {
                (completed * 100) / total
            } else {
                0
            }

            txtProgress.text = "$percentage%"
            txtCompleted.text = "$completed of $total completed"
            progressBar.progress = percentage
        }


        // Create a row for each habit
        fun createHabitRow(habit: HabitItem) {

            val row = LinearLayout(this)

            row.orientation = LinearLayout.HORIZONTAL
            row.gravity = android.view.Gravity.TOP

            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            rowParams.topMargin = 8
            row.layoutParams = rowParams

            // Move checkbox into the row
            (habit.checkBox.parent as? LinearLayout)?.removeView(habit.checkBox)

            // Create a vertical layout for habit information
            val habitInfoLayout = LinearLayout(this)
            habitInfoLayout.orientation = LinearLayout.VERTICAL

            // Add checkbox
            habitInfoLayout.addView(
                habit.checkBox,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            // Display category, duration and priority
            val txtDetails = TextView(this)

            txtDetails.text =
                "${habit.category} • ${habit.duration} minutes • ${habit.priority} priority"

            txtDetails.textSize = 12f

            txtDetails.setTextColor(
                android.graphics.Color.parseColor("#668873")
            )

            txtDetails.setPadding(14, 0, 0, 8)

            // Add details underneath checkbox
            habitInfoLayout.addView(txtDetails)

            // Add habit information to the row
            row.addView(
                habitInfoLayout,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            // Edit button
            val btnEdit = Button(this)
            btnEdit.text = "Edit"
            btnEdit.textSize = 12f

            // Edit habit when button is clicked
            btnEdit.setOnClickListener {

                // Create a layout for the edit form
                val editLayout = LinearLayout(this)
                editLayout.orientation = LinearLayout.VERTICAL
                editLayout.setPadding(40, 10, 40, 10)

                // Habit name field
                val editName = EditText(this)
                editName.hint = "Habit name"
                editName.setText(habit.name)

                // Duration field
                val editDuration = EditText(this)
                editDuration.hint = "Duration (minutes)"
                editDuration.inputType =
                    android.text.InputType.TYPE_CLASS_NUMBER
                editDuration.setText(habit.duration.toString())

                // Category dropdown
                val editCategory = Spinner(this)
                editCategory.adapter = categoryAdapter
                editCategory.setSelection(
                    categories.indexOf(habit.category).coerceAtLeast(0)
                )

                // Priority dropdown
                val editPriority = Spinner(this)
                editPriority.adapter = priorityAdapter
                editPriority.setSelection(
                    priorities.indexOf(habit.priority).coerceAtLeast(0)
                )

                // Add fields to the edit layout
                editLayout.addView(editName)
                editLayout.addView(editDuration)
                editLayout.addView(editCategory)
                editLayout.addView(editPriority)

                // Show edit dialog
                AlertDialog.Builder(this)
                    .setTitle("Edit Habit")
                    .setView(editLayout)
                    .setPositiveButton("Save") { _, _ ->

                        val newName = editName.text.toString().trim()
                        val newDuration =
                            editDuration.text.toString().toIntOrNull()

                        if (newName.isEmpty()) {

                            Toast.makeText(
                                this,
                                "Please enter a habit name",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else if (newDuration == null || newDuration <= 0) {

                            Toast.makeText(
                                this,
                                "Please enter a valid duration",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {

                            // Update habit information
                            habit.name = newName
                            habit.duration = newDuration
                            habit.category =
                                editCategory.selectedItem.toString()
                            habit.priority =
                                editPriority.selectedItem.toString()

                            // Update checkbox text
                            habit.checkBox.text = newName

                            // Update habit details
                            txtDetails.text =
                                "${habit.category} • ${habit.duration} minutes • ${habit.priority} priority"

                            Toast.makeText(
                                this,
                                "Habit updated successfully!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }

            // Delete button
            val btnDelete = Button(this)
            btnDelete.text = "Delete"
            btnDelete.textSize = 12f

            // Delete habit when button is clicked
            btnDelete.setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Delete Habit")
                    .setMessage("Are you sure you want to delete ${habit.name}?")
                    .setPositiveButton("Yes") { _, _ ->

                        habitLayout.removeView(row)
                        habitList.remove(habit)

                        updateProgress()

                        Toast.makeText(
                            this,
                            "Habit deleted successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("No", null)
                    .show()
            }

            row.addView(btnEdit)
            row.addView(btnDelete)

            habitLayout.addView(row)
        }

        // Display rows for the original habits
        for (habit in habitList) {
            createHabitRow(habit)
        }

        // Analyse My Day button
        btnAnalyse.setOnClickListener {

            // Calculate completed habits
            val total = habitList.size
            var completed = 0

            for (habit in habitList) {
                if (habit.checkBox.isChecked) {
                    completed++
                }
            }

            // Calculate completion percentage
            val percentage = if (total > 0) {
                (completed * 100) / total
            } else {
                0
            }

            // Determine consistency level
            val consistency = when {
                percentage < 40 -> "Getting Started"
                percentage < 80 -> "Building Consistency"
                else -> "Strong Daily Progress"
            }

            // Find unfinished habits
            val remainingHabits = habitList.filter {
                !it.checkBox.isChecked
            }

            // Calculate remaining workload
            var remainingWorkload = 0

            for (habit in remainingHabits) {
                remainingWorkload += habit.duration
            }

            // Get available time
            val availableTime = seekAvailableTime.progress + 5

            // Display consistency and workload
            txtConsistency.text = "$consistency ($percentage%)"

            txtRemainingWorkload.text =
                "$remainingWorkload minutes"

            // Find the recommended habit
            if (remainingHabits.isEmpty()) {

                txtRecommendedHabit.text = "All habits completed!"

                txtRecommendationMessage.text =
                    "Congratulations! You've completed all your habits today."

            } else {

                // Find habits that fit available time
                val suitableHabits = remainingHabits.filter {
                    it.duration <= availableTime
                }

                // Assign priority values
                fun priorityValue(priority: String): Int {
                    return when (priority) {
                        "High" -> 1
                        "Medium" -> 2
                        "Low" -> 3
                        else -> 4
                    }
                }

                // Select the recommended habit
                val recommendedHabit = if (suitableHabits.isNotEmpty()) {

                    suitableHabits.sortedWith(
                        compareBy<HabitItem> {
                            priorityValue(it.priority)
                        }.thenBy {
                            it.duration
                        }
                    ).first()

                } else {

                    remainingHabits.minByOrNull {
                        it.duration
                    }!!
                }

                // Display recommendation
                txtRecommendedHabit.text =
                    recommendedHabit.name

                if (recommendedHabit.duration > availableTime) {

                    txtRecommendationMessage.text =
                        "This habit requires ${recommendedHabit.duration} minutes, " +
                                "which exceeds your available time of $availableTime minutes."

                } else {

                    txtRecommendationMessage.text =
                        "Priority: ${recommendedHabit.priority}. " +
                                "Estimated time: ${recommendedHabit.duration} minutes. " +
                                "This habit fits your available time."
                }
            }

            // Show analysis results
            analysisResults.visibility = View.VISIBLE

            val prefs = getSharedPreferences("HabitWisePrefs", MODE_PRIVATE)

            val editor = prefs.edit()

            editor.putBoolean("hasSavedResult", true)
            editor.putInt("score", percentage)
            editor.putInt("completed", completed)
            editor.putInt("total", total)
            editor.putString("consistency", consistency)
            editor.putInt("workload", remainingWorkload)
            editor.putString("recommendation", txtRecommendedHabit.text.toString())
            editor.putString(
                "date",
                java.text.SimpleDateFormat(
                    "dd MMMM yyyy, hh:mm a",
                    java.util.Locale.getDefault()
                ).format(java.util.Date())
            )

            editor.apply()
        }

        // Update progress when original checkboxes are clicked
        for (habit in habitList) {
            habit.checkBox.setOnCheckedChangeListener { _, _ ->
                updateProgress()
            }
        }

        // Add Habit button
        btnAddHabit.setOnClickListener {

            val habitName = edtHabitName.text.toString().trim()
            val durationText = edtDuration.text.toString().trim()

            val category = spnCategory.selectedItem.toString()
            val priority = spnPriority.selectedItem.toString()

            val duration = durationText.toIntOrNull()

            if (habitName.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please enter a habit name",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (duration == null || duration <= 0) {

                Toast.makeText(
                    this,
                    "Please enter a valid duration",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (habitList.size >= 5) {

                Toast.makeText(
                    this,
                    "You can only add up to 5 habits",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                // Create a new checkbox
                val newHabit = CheckBox(this)

                newHabit.text = habitName
                newHabit.textSize = 16f

                newHabit.setTextColor(
                    android.graphics.Color.parseColor("#345C46")
                )

                newHabit.buttonTintList =
                    android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#668873")
                    )

                newHabit.setPadding(14, 14, 14, 14)

                // Set checkbox layout
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

                params.topMargin = 10
                newHabit.layoutParams = params

                // Add checkbox to the screen
                habitLayout.addView(newHabit)

                // Store complete habit information
                habitList.add(
                    HabitItem(
                        habitName,
                        category,
                        duration,
                        priority,
                        newHabit
                    )
                )

                // Update progress when new checkbox is clicked
                newHabit.setOnCheckedChangeListener { _, _ ->
                    updateProgress()
                }

                // Display the new habit with its details and buttons
                createHabitRow(habitList.last())

                // Clear input fields
                edtHabitName.text.clear()
                edtDuration.text.clear()

                spnCategory.setSelection(0)
                spnPriority.setSelection(1)

                updateProgress()

                Toast.makeText(
                    this,
                    "Habit added successfully!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        updateProgress()

        btnSavedResult.setOnClickListener {
            val intent = Intent(this, SavedResultActivity::class.java)
            startActivity(intent)
        }

        btnAbout.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }
    }
}