
package com.example.splitmate

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var tvTotalBills: TextView
    private lateinit var layoutEmptyHistory: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        tvTotalBills = findViewById(R.id.tvTotalBills)
        layoutEmptyHistory = findViewById(R.id.layoutEmptyHistory)

        // Home Navigation
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        navHome.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        // History Navigation
        val navHistory = findViewById<LinearLayout>(R.id.navHistory)
        navHistory.setOnClickListener {
            loadBills()
        }

        // About Navigation
        val navAbout = findViewById<LinearLayout>(R.id.navAbout)
        navAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
            finish()
        }

        loadBills()
    }

    override fun onResume() {
        super.onResume()

        if (::layoutEmptyHistory.isInitialized) {
            loadBills()
        }
    }

    private fun loadBills() {

        // Retrieve saved bills
        val sharedPreferences = getSharedPreferences(
            "SplitMateBills",
            MODE_PRIVATE
        )

        val savedBills = sharedPreferences.getString("bills", "")

        // Convert saved data into a mutable list
        val bills = savedBills
            ?.lines()
            ?.filter { it.contains("|") }
            ?.toMutableList()
            ?: mutableListOf()

        // Update total number of bills
        tvTotalBills.text = bills.size.toString()

        // Clear previous records
        layoutEmptyHistory.removeAllViews()

        if (bills.isEmpty()) {

            // Empty history message
            val emptyText = TextView(this)
            emptyText.text = "No bill history yet."
            emptyText.textSize = 17f
            emptyText.setTextColor(Color.rgb(23, 33, 59))
            emptyText.setTypeface(null, Typeface.BOLD)
            emptyText.gravity = Gravity.CENTER
            emptyText.setPadding(0, 20, 0, 5)

            layoutEmptyHistory.addView(emptyText)

            val description = TextView(this)
            description.text = "Your saved bills will appear here."
            description.textSize = 13f
            description.setTextColor(Color.rgb(102, 112, 133))
            description.gravity = Gravity.CENTER

            layoutEmptyHistory.addView(description)

        } else {

            // Display every saved bill
            for ((index, bill) in bills.withIndex()) {

                val details = bill.split("|")

                if (details.size == 2) {

                    val title = details[0]
                    val amount = details[1].toDoubleOrNull() ?: 0.0

                    // Create individual bill card
                    val billRow = LinearLayout(this)
                    billRow.orientation = LinearLayout.HORIZONTAL
                    billRow.gravity = Gravity.CENTER_VERTICAL
                    billRow.setPadding(18, 16, 14, 16)

                    // Rounded white card background
                    val cardBackground = GradientDrawable()
                    cardBackground.setColor(Color.WHITE)
                    cardBackground.cornerRadius = 20f
                    cardBackground.setStroke(
                        1,
                        Color.rgb(230, 235, 245)
                    )

                    billRow.background = cardBackground

                    // Card spacing
                    val cardParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    cardParams.setMargins(0, 8, 0, 8)
                    billRow.layoutParams = cardParams

                    // Bill information section
                    val infoLayout = LinearLayout(this)
                    infoLayout.orientation = LinearLayout.VERTICAL

                    val infoParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )

                    infoLayout.layoutParams = infoParams

                    // Bill title
                    val billTitle = TextView(this)
                    billTitle.text = title
                    billTitle.textSize = 16f
                    billTitle.setTextColor(Color.rgb(23, 33, 59))
                    billTitle.setTypeface(null, Typeface.BOLD)

                    // Bill amount
                    val billAmount = TextView(this)
                    billAmount.text = "RM %.2f".format(amount)
                    billAmount.textSize = 15f
                    billAmount.setTextColor(Color.rgb(36, 87, 255))
                    billAmount.setPadding(0, 5, 0, 0)

                    infoLayout.addView(billTitle)
                    infoLayout.addView(billAmount)

                    // Delete button
                    val btnDelete = ImageButton(this)

                    btnDelete.setImageResource(
                        R.drawable.ic_delete_modern
                    )

                    btnDelete.contentDescription = "Delete bill"
                    btnDelete.setBackgroundColor(Color.TRANSPARENT)
                    btnDelete.setPadding(8, 8, 8, 8)

                    btnDelete.layoutParams = LinearLayout.LayoutParams(
                        48,
                        48
                    )

                    // Delete confirmation
                    btnDelete.setOnClickListener {

                        AlertDialog.Builder(this)
                            .setTitle("Delete Bill")
                            .setMessage(
                                "Are you sure you want to delete \"$title\"?"
                            )
                            .setPositiveButton("Delete") { _, _ ->

                                // Remove selected bill
                                bills.removeAt(index)

                                // Save updated bill list
                                sharedPreferences.edit()
                                    .putString(
                                        "bills",
                                        bills.joinToString("\n")
                                    )
                                    .apply()

                                // Refresh History
                                loadBills()
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }

                    // Add information and button to card
                    billRow.addView(infoLayout)
                    billRow.addView(btnDelete)

                    // Display card
                    layoutEmptyHistory.addView(billRow)
                }
            }
        }
    }
}
