package com.example.bdc

import java.io.Serializable

data class BloodRequest(
    val id: String = "",
    val patientName: String = "",
    val bloodGroup: String = "",
    val hospitalName: String = "",
    val contactNumber: String = "",
    val urgency: String = "Normal", // Normal or Emergency
    val ownerToken: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
