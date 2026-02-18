package com.example.bdc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView

class ProjectDescriptionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_project_description)

        val projectTitle = findViewById<TextView>(R.id.projectTitle)
        val shortDesc = findViewById<TextView>(R.id.shortDesc)
        val fullDesc = findViewById<TextView>(R.id.fullDesc)
        val featuresLabel = findViewById<TextView>(R.id.featuresLabel)
        val featuresList = findViewById<TextView>(R.id.featuresList)
        val techLabel = findViewById<TextView>(R.id.techLabel)
        val techList = findViewById<TextView>(R.id.techList)
        val objectivesLabel = findViewById<TextView>(R.id.objectivesLabel)
        val objectivesList = findViewById<TextView>(R.id.objectivesList)

        projectTitle.text = "Blood Donation Center (BDC)"
        shortDesc.text = "A comprehensive blood donation management platform"
        fullDesc.text = "Blood Donation Center (BDC) is an innovative mobile and web application designed to revolutionize the blood donation process. Our platform connects blood donors with recipients, healthcare facilities, and blood banks in real-time."

        featuresLabel.text = "Features"
        featuresList.text = "• Real-time blood request matching\n" +
                "• Donor registration and management\n" +
                "• Push notifications for urgent requests\n" +
                "• Blood inventory tracking\n" +
                "• Request history and statistics\n" +
                "• Community-driven donation initiatives"

        techLabel.text = "Technologies"
        techList.text = "• Android (Native)\n" +
                "• Node.js Backend\n" +
                "• Firebase Notifications\n" +
                "• REST APIs"

        objectivesLabel.text = "Objectives"
        objectivesList.text = "• Reduce blood shortage and wastage\n" +
                "• Facilitate quick emergency responses\n" +
                "• Build a community of regular donors\n" +
                "• Streamline blood bank operations\n" +
                "• Save lives through efficient distribution"

        // Set up back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Project Description"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
