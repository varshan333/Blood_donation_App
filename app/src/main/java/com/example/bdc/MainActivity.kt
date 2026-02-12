package com.example.bdc

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bdc.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: BloodRequestAdapter
    private val bloodRequests = mutableListOf<BloodRequest>()
    private lateinit var notificationHelper: NotificationHelper

    private val addRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val newRequest = result.data?.getSerializableExtra("new_request") as? BloodRequest
            if (newRequest != null) {
                adapter.addRequest(newRequest)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        notificationHelper = NotificationHelper(this)
        
        setupRecyclerView()
        setupFAB()
        addSampleData()
    }

    private fun setupRecyclerView() {
        adapter = BloodRequestAdapter(
            context = this,
            requests = bloodRequests,
            onCardClick = { request ->
                openRequestDetails(request)
            },
            onRespondClick = { request ->
                showRespondDialog(request)
            }
        )

        binding.bloodRequestsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupFAB() {
        binding.addFab.setOnClickListener {
            val intent = Intent(this, RequestBloodActivity::class.java)
            addRequestLauncher.launch(intent)
        }
    }

    private fun openRequestDetails(request: BloodRequest) {
        val intent = Intent(this, RequestDetailsActivity::class.java).apply {
            putExtra("blood_request", request)
        }
        startActivity(intent)
    }

    private fun showRespondDialog(request: BloodRequest) {
        AlertDialog.Builder(this)
            .setTitle("Respond to Request")
            .setMessage(getString(R.string.confirm_respond))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                respondToRequest(request)
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    private fun respondToRequest(request: BloodRequest) {
        // Show notification
        notificationHelper.showNotification(
            "Response Confirmed",
            String.format(getString(R.string.responded), request.bloodGroup),
            1
        )

        // Show toast
        Toast.makeText(
            this,
            getString(R.string.thank_you),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun addSampleData() {
        bloodRequests.add(
            BloodRequest(
                id = "1",
                patientName = "John Doe",
                bloodGroup = "B+",
                hospitalName = "City General Hospital",
                contactNumber = "+91 9876543210",
                urgency = "Emergency"
            )
        )
        bloodRequests.add(
            BloodRequest(
                id = "2",
                patientName = "Jane Smith",
                bloodGroup = "O-",
                hospitalName = "Apollo Hospital",
                contactNumber = "+91 9123456789",
                urgency = "Normal"
            )
        )
        bloodRequests.add(
            BloodRequest(
                id = "3",
                patientName = "Robert Wilson",
                bloodGroup = "A+",
                hospitalName = "Max Hospital",
                contactNumber = "+91 8765432109",
                urgency = "Emergency"
            )
        )
        adapter.notifyDataSetChanged()
    }
}