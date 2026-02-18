package com.example.bdc

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging

object FCMHelper {
    
    fun getFCMToken(context: Context, callback: (token: String?) -> Unit) {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result
                saveToken(context, token)
                callback(token)
            } else {
                callback(null)
            }
        }
    }

    fun saveToken(context: Context, token: String) {
        val sharedPref = context.getSharedPreferences("fcm_token", Context.MODE_PRIVATE)
        sharedPref.edit().putString("token", token).apply()
    }

    fun getToken(context: Context): String? {
        val sharedPref = context.getSharedPreferences("fcm_token", Context.MODE_PRIVATE)
        return sharedPref.getString("token", null)
    }
}
