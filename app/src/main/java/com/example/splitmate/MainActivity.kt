
package com.example.splitmate

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Create New Bill Button
        val btnCreateBill = findViewById<Button>(R.id.btnCreateBill)

        btnCreateBill.setOnClickListener {
            val intent = Intent(this, CreateBillActivity::class.java)
            startActivity(intent)
        }

        // View Bill History Button
        val btnHistory = findViewById<Button>(R.id.btnHistory)

        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        // Fix bottom navigation bar
        val bottomNavigation =
            findViewById<LinearLayout>(R.id.bottomNavigation)

        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigation) { view, insets ->

            val navigationBarInsets =
                insets.getInsets(WindowInsetsCompat.Type.navigationBars())

            val originalHeight =
                (70 * resources.displayMetrics.density).toInt()

            view.layoutParams = view.layoutParams.apply {
                height = originalHeight + navigationBarInsets.bottom
            }

            view.setPadding(
                view.paddingLeft,
                view.paddingTop,
                view.paddingRight,
                navigationBarInsets.bottom
            )

            insets
        }

        // History Navigation
        val navHistory = findViewById<LinearLayout>(R.id.navHistory)

        navHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        // About Navigation
        val navAbout = findViewById<LinearLayout>(R.id.navAbout)

        navAbout.setOnClickListener {
            val intent = Intent(this, AboutActivity::class.java)
            startActivity(intent)
        }

        // Home Navigation
        val navHome = findViewById<LinearLayout>(R.id.navHome)

        navHome.setOnClickListener {
            // Already on Home screen
        }
    }

    override fun onResume() {
        super.onResume()

        // Refresh homepage whenever the user returns
        loadHomeData()
    }

    private fun loadHomeData() {

        val sharedPreferences = getSharedPreferences(
            "SplitMateBills",
            MODE_PRIVATE
        )

        val savedBills = sharedPreferences.getString("bills", "")

        val bills = savedBills
            ?.lines()
            ?.filter { it.contains("|") }
            ?: emptyList()

        // Calculate total expenses
        var totalExpenses = 0.0

        for (bill in bills) {
            val details = bill.split("|", limit = 2)

            if (details.size == 2) {
                val amount = details[1].toDoubleOrNull() ?: 0.0
                totalExpenses += amount
            }
        }

        // Update total expenses display
        val tvTotalExpenses =
            findViewById<TextView>(R.id.tvTotalExpenses)

        tvTotalExpenses.text =
            String.format(Locale.US, "RM %.2f", totalExpenses)

        // Display Recent Bills
        displayRecentBills(bills)
    }

    private fun displayRecentBills(bills: List<String>) {

        val layoutRecentBills =
            findViewById<LinearLayout>(R.id.layoutRecentBills)

        // Clear previous records before refreshing
        layoutRecentBills.removeAllViews()

        // Get the latest 3 bills
        val recentBills = bills.takeLast(3).reversed()

        if (recentBills.isEmpty()) {

            val emptyMessage = TextView(this).apply {
                text = "No bills recorded yet."
                textSize = 15f
                setTextColor(Color.GRAY)
                gravity = Gravity.CENTER
                setPadding(16, 24, 16, 24)
            }

            layoutRecentBills.addView(emptyMessage)

            return
        }

        for (bill in recentBills) {

            val details = bill.split("|", limit = 2)

            if (details.size == 2) {

                val title = details[0]
                val amount = details[1].toDoubleOrNull() ?: 0.0

                // Bill card
                val billCard = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(16, 12, 16, 12)

                    background = GradientDrawable().apply {
                        setColor(Color.WHITE)
                        cornerRadius = 16f
                        setStroke(1, Color.parseColor("#E8EAF0"))
                    }

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    params.bottomMargin =
                        (10 * resources.displayMetrics.density).toInt()

                    layoutParams = params
                }

                // Bill title
                val tvTitle = TextView(this).apply {
                    text = title
                    textSize = 16f
                    setTextColor(Color.parseColor("#17213B"))
                    setTypeface(null, android.graphics.Typeface.BOLD)
                }

                // Bill amount
                val tvAmount = TextView(this).apply {
                    text = String.format(
                        Locale.US,
                        "RM %.2f",
                        amount
                    )

                    textSize = 14f
                    setTextColor(Color.parseColor("#315DA8"))
                    setPadding(0, 4, 0, 0)
                }

                billCard.addView(tvTitle)
                billCard.addView(tvAmount)

                layoutRecentBills.addView(billCard)
            }
        }
    }
}



