
package com.dbu.campusmaintenance.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class BackendAuthService {

    companion object {
        // Replace this with your computer's LAN IP address
        // when testing on a physical Android phone.
        private const val BASE_URL = "http://192.168.137.186:3000"
    }

    private val firebaseAuth = FirebaseAuth.getInstance()

    suspend fun completeFirstLogin(newPassword: String) =
        withContext(Dispatchers.IO) {

            val user = firebaseAuth.currentUser
                ?: throw Exception("User is not logged in")

            val idToken = user.getIdToken(false).await().token
                ?: throw Exception("Could not retrieve authentication token")

            val connection = URL(
                "$BASE_URL/api/auth/complete-first-login"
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

                val requestBody = JSONObject().apply {
                    put("newPassword", newPassword)
                }

                connection.outputStream.use { output ->
                    output.write(requestBody.toString().toByteArray())
                }

                val responseCode = connection.responseCode

                val responseStream =
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }

                val responseText = responseStream
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    ?: ""

                val response = JSONObject(responseText)

                if (responseCode !in 200..299) {
                    throw Exception(
                        response.optString(
                            "message",
                            "Account activation failed"
                        )
                    )
                }

                response.optString(
                    "message",
                    "Account activated successfully"
                )

            } finally {
                connection.disconnect()
            }
        }
}
