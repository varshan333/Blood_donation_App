package com.example.bdc

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button

class MenuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val btnAboutUs = findViewById<Button>(R.id.btnAboutUs)
        val btnTeamDetails = findViewById<Button>(R.id.btnTeamDetails)
        val btnTeamMembers = findViewById<Button>(R.id.btnTeamMembers)
        val btnProjectDescription = findViewById<Button>(R.id.btnProjectDescription)

        btnAboutUs.setOnClickListener {
            startActivity(Intent(this, AboutUsActivity::class.java))
        }

        btnTeamDetails.setOnClickListener {
            startActivity(Intent(this, TeamDetailsActivity::class.java))
        }

        btnTeamMembers.setOnClickListener {
            startActivity(Intent(this, TeamMembersActivity::class.java))
        }

        btnProjectDescription.setOnClickListener {
            startActivity(Intent(this, ProjectDescriptionActivity::class.java))
        }
    }
}
