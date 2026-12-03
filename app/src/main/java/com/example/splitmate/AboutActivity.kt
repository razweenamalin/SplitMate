
package com.example.splitmate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        // Home Navigation
        val navHome = findViewById<LinearLayout>(R.id.navHome)

        navHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        // History Navigation
        val navHistory = findViewById<LinearLayout>(R.id.navHistory)

        navHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
            finish()
        }

        // GitHub Repository Link
        val tvGithubLink = findViewById<TextView>(R.id.tvGithubLink)

        tvGithubLink.setOnClickListener {
            val githubUrl = "https://github.com/razweenamalin/SplitMate"

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl))
            startActivity(intent)
        }
    }
}
