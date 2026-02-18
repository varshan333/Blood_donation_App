package com.example.bdc

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView

class AboutUsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_us)

        val aboutTitle = findViewById<TextView>(R.id.aboutTitle)
        val aboutContent = findViewById<TextView>(R.id.aboutContent)
        val visionLabel = findViewById<TextView>(R.id.visionLabel)
        val visionContent = findViewById<TextView>(R.id.visionContent)
        val missionLabel = findViewById<TextView>(R.id.missionLabel)
        val missionContent = findViewById<TextView>(R.id.missionContent)

        // Set content
        aboutTitle.text = "About BDC"
        aboutContent.text = "Blood Donation Center (BDC) is a community-driven platform dedicated to connecting blood donors with those in need. Our mission is to streamline the blood donation process and ensure that critical blood supplies are available when needed."
        visionLabel.text = "Vision"
        visionContent.text = "To create a world where no one suffers from blood shortage"
        missionLabel.text = "Mission"
        missionContent.text = "To provide a seamless, efficient, and accessible platform for blood donation and procurement"

        // Set up back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "About Us"
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
