package com.example.bdc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView

class TeamDetailsActivity : AppCompatActivity() {

    private val teamMembers = listOf(
        TeamMember(
            id = "2303917720521010",
            name = "Akash Arjun",
            description = "Akash Arjun is an enthusiastic developer who works in Android Studio and also focuses on building optimal solutions",
            expertise = "Android Development",
            image = "akash.jpg"
        ),
        TeamMember(
            id = "2303917720521166",
            name = "Varshan AVK",
            description = "Varshan is a passionate developer who loves challenges and is interested in solving real world problems",
            expertise = "Full Stack Development",
            image = "varshan.jpg"
        ),
        TeamMember(
            id = "2303917720521126",
            name = "Sampath Ram",
            description = "Sampath is an IT professional who works in major projects and is interested in doing frontend and UI parts",
            expertise = "Frontend & UI Development",
            image = "sampath.jpg"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_team_details)

        val teamDetailsTitle = findViewById<TextView>(R.id.teamDetailsTitle)
        val teamDescription = findViewById<TextView>(R.id.teamDescription)
        val recyclerView = findViewById<RecyclerView>(R.id.teamMembersRecycler)

        teamDetailsTitle.text = "Our Team"
        teamDescription.text = "We are a dedicated team of professionals committed to making blood donation accessible and efficient for everyone."

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = TeamMembersAdapter(this, teamMembers)

        // Set up back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Team Details"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
