package com.example.bdc

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bdc.databinding.ActivityRequestDetailsBinding

class RequestDetailsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRequestDetailsBinding
    private lateinit var request: BloodRequest

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        request = intent.getSerializableExtra("blood_request") as BloodRequest

        populateDetails()
        setupButtons()
    }

    private fun populateDetails() {
        binding.apply {
            bloodGroupLarge.text = request.bloodGroup
            patientNameDetail.text = request.patientName
            hospitalNameDetail.text = request.hospitalName
            contactNumberDetail.text = request.contactNumber
            
            urgencyBadgeDetail.apply {
                text = request.urgency
                setBackgroundColor(
                    if (request.urgency == "Emergency")
                        getColor(android.R.color.holo_red_dark)
                    else
                        getColor(android.R.color.holo_orange_light)
                )
            }
        }
    }

    private fun setupButtons() {
        binding.callNowButton.setOnClickListener {
            callNow()
        }

        binding.shareRequestButton.setOnClickListener {
            shareRequest()
        }
    }

    private fun callNow() {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${request.contactNumber}")
        }
        startActivity(intent)
    }

    private fun shareRequest() {
        val shareText = """
            Blood Request - URGENT!
            
            Patient Name: ${request.patientName}
            Blood Group: ${request.bloodGroup}
            Hospital: ${request.hospitalName}
            Contact: ${request.contactNumber}
            Urgency: ${request.urgency}
            
            Please help save a life!
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Share Blood Request"))
    }
}
