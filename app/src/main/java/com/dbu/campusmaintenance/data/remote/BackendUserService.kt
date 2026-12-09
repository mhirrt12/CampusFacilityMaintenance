
package com.dbu.campusmaintenance.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CreatedAccount(
    val username: String,
    val temporaryPassword: String,
    val role: String
)

class BackendUserService {

    companion object {
        private const val BASE_URL = "http://192.168.137.103:3000"
    }

    suspend fun createAccount(
        fullName: String,
        department: String,
        role: String,
        studentId: String?,
        year: Int?
    ): CreatedAccount = withContext(Dispatchers.IO) {

        val user = FirebaseAuth.getInstance().currentUser
            ?: throw Exception("Administrator is not logged in")

        val token = user.getIdToken(false).await().token
            ?: throw Exception("Could not retrieve authentication token")

        val connection = URL("$BASE_URL/api/users").openConnection()
                as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type", "application/json"
            )
            connection.setRequestProperty(
                "Authorization", "Bearer $token"
            )

            val body = JSONObject().apply {
                put("fullName", fullName.trim())
                put("department", department.trim())
                put("role", role)

                if (role == "STUDENT") {
                    put("studentId", studentId?.trim())
                    put("year", year)
                }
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

            val response = JSONObject(responseText)

            if (code !in 200..299 || !response.optBoolean("success")) {
                throw Exception(
                    response.optString(
                        "message",
                        "Account creation failed"
                    )
                )
            }

            val account = response.getJSONObject("account")

            CreatedAccount(
                username = account.getString("username"),
                temporaryPassword = account.getString("temporaryPassword"),
                role = account.getString("role")
            )

        } finally {
            connection.disconnect()
        }
    }
}
