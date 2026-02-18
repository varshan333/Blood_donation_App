package com.example.bdc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView

class TeamMemberDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_team_member_details)

        // Get intent extras
        val memberId = intent.getStringExtra("member_id")
        val memberName = intent.getStringExtra("member_name")
        val memberDescription = intent.getStringExtra("member_description")
        val memberExpertise = intent.getStringExtra("member_expertise")

        // Set up layout elements
        val nameView = findViewById<TextView>(R.id.memberDetailName)
        val idView = findViewById<TextView>(R.id.memberId)
        val expertiseView = findViewById<TextView>(R.id.memberDetailExpertise)
        val descriptionView = findViewById<TextView>(R.id.memberDetailDescription)

        nameView.text = memberName ?: "Team Member"
        idView.text = "ID: $memberId"
        expertiseView.text = "Expertise: $memberExpertise"
        descriptionView.text = memberDescription

        // Set up back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = memberName ?: "Team Member"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
