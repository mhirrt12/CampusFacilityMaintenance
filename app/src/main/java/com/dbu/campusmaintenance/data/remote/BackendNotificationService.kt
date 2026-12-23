package com.dbu.campusmaintenance.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class BackendNotificationService {

    companion object {
        private const val BASE_URL = "http://192.168.137.41:3000"
    }

    suspend fun registerDeviceToken(token: String) =
        withContext(Dispatchers.IO) {

            require(token.isNotBlank()) {
                "FCM token cannot be empty."
            }

            val user = FirebaseAuth.getInstance().currentUser
                ?: throw Exception("Please log in first.")

            val idToken = user.getIdToken(false).await().token
                ?: throw Exception("Could not retrieve authentication token.")

            val connection = URL(
                "$BASE_URL/api/notifications/register-token"
            ).openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $idToken"
                )

                val body = JSONObject().apply {
                    put("token", token)
                }

                connection.outputStream.use {
                    it.write(body.toString().toByteArray())
                }

                val code = connection.responseCode

                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = JSONObject(
                    stream?.bufferedReader()?.use { it.readText() } ?: ""
                )

                if (code !in 200..299 ||
                    !response.optBoolean("success")
                ) {
                    throw Exception(
                        response.optString(
                            "message",
                            "Device registration failed."
                        )
                    )
                }

            } finally {
                connection.disconnect()
            }
        }
    suspend fun sendMaintenanceEvent(
        requestId: String,
        eventType: String
    ) = withContext(Dispatchers.IO) {
        android.util.Log.d(
            "FCM_DEBUG",
            "Sending event: $eventType, request: $requestId"
        )
        val user = FirebaseAuth.getInstance().currentUser
            ?: throw Exception("Please log in first.")

        val idToken = user.getIdToken(false).await().token
            ?: throw Exception("Could not retrieve authentication token.")

        val connection = URL("$BASE_URL/api/notifications/send-event")
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $idToken")

            val body = JSONObject().apply {
                put("requestId", requestId)
                put("eventType", eventType)
            }

            connection.outputStream.use {
                it.write(body.toString().toByteArray())
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseText = stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (!responseText.trim().startsWith("{")) {
                throw Exception("Backend returned HTTP $code: ${responseText.take(300)}")
            }

            val response = JSONObject(responseText)

            if (code !in 200..299 || !response.optBoolean("success")) {
                throw Exception(
                    response.optString("message", "Notification failed.")
                )
            }
        } finally {
            connection.disconnect()
        }
    }

}
