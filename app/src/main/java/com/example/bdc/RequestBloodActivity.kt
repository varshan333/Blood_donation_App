package com.example.bdc

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.bdc.databinding.ActivityRequestBloodBinding
import java.util.UUID

class RequestBloodActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRequestBloodBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestBloodBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBloodGroupSpinner()
        setupSubmitButton()
    }

    private fun setupBloodGroupSpinner() {
        val bloodGroups = resources.getStringArray(R.array.blood_groups)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            bloodGroups
        )
        binding.bloodGroupSpinner.adapter = adapter
    }

    private fun setupSubmitButton() {
        binding.submitButton.setOnClickListener {
            if (validateForm()) {
                showConfirmDialog()
            }
        }
    }

    private fun validateForm(): Boolean {
        val patientName = binding.patientNameInput.text.toString().trim()
        val hospitalName = binding.hospitalNameInput.text.toString().trim()
        val contactNumber = binding.contactNumberInput.text.toString().trim()

        return when {
            patientName.isEmpty() -> {
                binding.patientNameInput.error = "Please enter patient name"
                false
            }
            hospitalName.isEmpty() -> {
                binding.hospitalNameInput.error = "Please enter hospital name"
                false
            }
            contactNumber.isEmpty() -> {
                binding.contactNumberInput.error = "Please enter contact number"
                false
            }
            else -> true
        }
    }

    private fun showConfirmDialog() {
        AlertDialog.Builder(this)
            .setTitle("Confirm Request")
            .setMessage(getString(R.string.confirm_post))
            .setPositiveButton("Yes") { _, _ ->
                submitRequest()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun submitRequest() {
        val request = BloodRequest(
            id = UUID.randomUUID().toString(),
            patientName = binding.patientNameInput.text.toString().trim(),
            bloodGroup = binding.bloodGroupSpinner.selectedItem.toString(),
            hospitalName = binding.hospitalNameInput.text.toString().trim(),
            contactNumber = binding.contactNumberInput.text.toString().trim(),
            urgency = getSelectedUrgency()
        )

        // Show notification
        val notificationHelper = NotificationHelper(this)
        notificationHelper.showNotification(
            "Blood Request Posted",
            getString(R.string.post_success),
            2
        )

        // Store in MainActivity's list (using Intent)
        val resultIntent = Intent()
        resultIntent.putExtra("new_request", request)
        setResult(RESULT_OK, resultIntent)

        // Show success toast and finish
        Toast.makeText(this, getString(R.string.post_success), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun getSelectedUrgency(): String {
        return if (binding.emergencyRadio.isChecked) {
            getString(R.string.emergency)
        } else {
            getString(R.string.normal)
        }
    }
}