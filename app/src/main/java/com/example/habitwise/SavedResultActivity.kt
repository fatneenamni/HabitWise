package com.example.habitwise

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SavedResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_result)

        val txtSavedScore = findViewById<TextView>(R.id.txtSavedScore)
        val txtSavedCompleted = findViewById<TextView>(R.id.txtSavedCompleted)
        val txtSavedConsistency = findViewById<TextView>(R.id.txtSavedConsistency)
        val txtSavedWorkload = findViewById<TextView>(R.id.txtSavedWorkload)
        val txtSavedRecommendation = findViewById<TextView>(R.id.txtSavedRecommendation)
        val txtSavedDate = findViewById<TextView>(R.id.txtSavedDate)

        val btnRetrieveResult = findViewById<Button>(R.id.btnRetrieveResult)
        val btnShareResult = findViewById<Button>(R.id.btnShareResult)

        val prefs = getSharedPreferences("HabitWisePrefs", MODE_PRIVATE)

        fun loadSavedResult(): String? {

            val hasResult = prefs.getBoolean("hasSavedResult", false)

            if (!hasResult) {
                txtSavedScore.text = "No result yet"
                txtSavedCompleted.text = "No result yet"
                txtSavedConsistency.text = "No result yet"
                txtSavedWorkload.text = "No result yet"
                txtSavedRecommendation.text = "No result yet"
                txtSavedDate.text = "No saved date"

                return null
            }

            val score = prefs.getInt("score", 0)
            val completed = prefs.getInt("completed", 0)
            val total = prefs.getInt("total", 0)
            val consistency = prefs.getString("consistency", "")
            val workload = prefs.getInt("workload", 0)
            val recommendation = prefs.getString("recommendation", "")
            val date = prefs.getString("date", "")

            txtSavedScore.text = "$score%"
            txtSavedCompleted.text = "$completed / $total habits"
            txtSavedConsistency.text = consistency
            txtSavedWorkload.text = "$workload minutes"
            txtSavedRecommendation.text = recommendation
            txtSavedDate.text = date

            return """
                HabitWise - My Daily Result

                Completion: $score%
                Completed Habits: $completed / $total
                Consistency: $consistency
                Remaining Workload: $workload minutes
                Recommended Habit: $recommendation
                Date: $date
            """.trimIndent()
        }

        loadSavedResult()

        btnRetrieveResult.setOnClickListener {
            loadSavedResult()
            Toast.makeText(
                this,
                "Saved result retrieved!",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnShareResult.setOnClickListener {

            val result = loadSavedResult()

            if (result == null) {
                Toast.makeText(
                    this,
                    "There is no saved result to share yet.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val shareIntent = Intent(Intent.ACTION_SEND)
                shareIntent.type = "text/plain"
                shareIntent.putExtra(Intent.EXTRA_TEXT, result)

                startActivity(
                    Intent.createChooser(shareIntent, "Share your result")
                )
            }
        }
    }
}