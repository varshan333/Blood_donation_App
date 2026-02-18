package com.example.bdc

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bdc.databinding.ActivityMainBinding
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.FieldValue
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.ktx.firestore
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: BloodRequestAdapter
    private val bloodRequests = mutableListOf<BloodRequest>()
    private lateinit var notificationHelper: NotificationHelper
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val httpClient = OkHttpClient()
    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())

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

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        notificationHelper = NotificationHelper(this)
        
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        // Get FCM Token for debugging
        retrieveFCMToken()
        
        setupRecyclerView()
        setupFAB()
        addSampleData()
    }

    private fun retrieveFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                android.util.Log.d("FCM_TOKEN", "Token: $token")
                // Save token for local use
                val sharedPref = getSharedPreferences("fcm_token", MODE_PRIVATE)
                sharedPref.edit().putString("token", token).apply()
                // Start Firestore listeners using this token
                setupFirestoreListeners(token)
                // Optional: Show token on first run
                val appPrefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
                val isFirstRun = appPrefs.getBoolean("is_first_run", true)
                if (isFirstRun) {
                    Toast.makeText(this, "FCM Ready", Toast.LENGTH_SHORT).show()
                    appPrefs.edit().putBoolean("is_first_run", false).apply()
                }
            } else {
                android.util.Log.d("FCM_TOKEN", "Failed to get token: ${task.exception}")
            }
        }
    }

    private fun setupFirestoreListeners(myToken: String?) {
        // Listen for requests collection and populate UI
        db.collection("requests")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    android.util.Log.e("Firestore", "Listen failed.", e)
                    return@addSnapshotListener
                }

                bloodRequests.clear()
                snapshots?.documents?.forEach { doc ->
                    try {
                        val req = doc.toObject(BloodRequest::class.java)
                        if (req != null) bloodRequests.add(req)
                    } catch (_: Exception) {}
                }
                adapter.notifyDataSetChanged()
            }

        // Listen for responses targeted to this device token
        if (!myToken.isNullOrEmpty()) {
            db.collection("responses")
                .whereEqualTo("targetToken", myToken)
                .addSnapshotListener { snapshots, e ->
                    if (e != null) {
                        android.util.Log.e("Firestore", "Responses listen failed.", e)
                        return@addSnapshotListener
                    }

                    snapshots?.documentChanges?.forEach { change ->
                        if (change.type == com.google.firebase.firestore.DocumentChange.Type.ADDED) {
                            val data = change.document.data
                            val requestId = data["requestId"] as? String ?: ""
                            val responder = data["responderToken"] as? String ?: "Someone"
                            notificationHelper.showNotification(
                                "Response Received",
                                "A responder has offered help for request $requestId",
                                NotificationHelper.NOTIFICATION_ID_RESPOND
                            )

                            // Optionally remove the response doc so it's not reprocessed
                            change.document.reference.delete()
                        }
                    }
                }
        }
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
            "Thanks for saving life",
            "You have responded to the blood request for ${request.bloodGroup} blood group",
            NotificationHelper.NOTIFICATION_ID_RESPOND
        )

        // Show toast
        Toast.makeText(
            this,
            getString(R.string.thank_you),
            Toast.LENGTH_SHORT
        ).show()
        // Write a response document to Firestore so the request owner (listening) gets notified
        val sharedPref = getSharedPreferences("fcm_token", MODE_PRIVATE)
        val responderToken = sharedPref.getString("token", null)

        // If ownerToken is missing or owner is the same device, show local notification immediately
        if (request.ownerToken.isNullOrEmpty() || request.ownerToken == responderToken) {
            notificationHelper.showNotification(
                "Response Received",
                "A responder has offered help for request ${request.id}",
                NotificationHelper.NOTIFICATION_ID_RESPOND
            )
            // Still write a response doc to Firestore for completeness (optional)
            val responseData = hashMapOf(
                "requestId" to request.id,
                "targetToken" to (request.ownerToken ?: ""),
                "responderToken" to (responderToken ?: ""),
                "timestamp" to FieldValue.serverTimestamp()
            )

            db.collection("responses").add(responseData)
                .addOnSuccessListener { android.util.Log.d("Firestore", "Response written (local)") }
                .addOnFailureListener { e -> android.util.Log.e("Firestore", "Failed to write response", e) }
            return
        }

        // Normal cross-device notification: write response doc targeted to owner's token
        val responseData = hashMapOf(
            "requestId" to request.id,
            "targetToken" to request.ownerToken,
            "responderToken" to (responderToken ?: ""),
            "timestamp" to FieldValue.serverTimestamp()
        )

        db.collection("responses").add(responseData)
            .addOnSuccessListener { android.util.Log.d("Firestore", "Response written") }
            .addOnFailureListener { e -> android.util.Log.e("Firestore", "Failed to write response", e) }
        
        // Send push notification to request owner via backend
        sendPushNotificationToOwner(request, responderToken)
    }
    
    private fun sendPushNotificationToOwner(request: BloodRequest, responderToken: String?) {
        coroutineScope.launch {
            try {
                val jsonBody = JSONObject().apply {
                    put("requestId", request.id)
                    put("responderToken", responderToken ?: "")
                    put("bloodGroup", request.bloodGroup)
                    put("patientName", request.patientName)
                    put("targetToken", request.ownerToken ?: "")
                }
                
                val requestBody = jsonBody.toString()
                    .toRequestBody("application/json".toMediaType())
                
                val httpRequest = Request.Builder()
                    .url("http://your-backend-url:3000/api/notify_respond")
                    .post(requestBody)
                    .build()
                
                val response = httpClient.newCall(httpRequest).execute()
                val responseBody = response.body?.string()
                
                if (response.isSuccessful) {
                    android.util.Log.d("PushNotification", "Push notification sent successfully: $responseBody")
                } else {
                    android.util.Log.e("PushNotification", "Failed to send push notification: ${response.code}")
                }
            } catch (e: Exception) {
                android.util.Log.e("PushNotification", "Error sending push notification", e)
            }
        }
    }

    
    private fun addSampleData() {
        val sharedPref = getSharedPreferences("fcm_token", MODE_PRIVATE)
        val myToken = sharedPref.getString("token", null)

        bloodRequests.add(
            BloodRequest(
                id = "1",
                patientName = "John Doe",
                bloodGroup = "B+",
                hospitalName = "City General Hospital",
                contactNumber = "+91 9876543210",
                urgency = "Emergency",
                ownerToken = myToken
            )
        )
        bloodRequests.add(
            BloodRequest(
                id = "2",
                patientName = "Jane Smith",
                bloodGroup = "O-",
                hospitalName = "Apollo Hospital",
                contactNumber = "+91 9123456789",
                urgency = "Normal",
                ownerToken = myToken
            )
        )
        bloodRequests.add(
            BloodRequest(
                id = "3",
                patientName = "Robert Wilson",
                bloodGroup = "A+",
                hospitalName = "Max Hospital",
                contactNumber = "+91 8765432109",
                urgency = "Emergency",
                ownerToken = myToken
            )
        )
        adapter.notifyDataSetChanged()
    }
}