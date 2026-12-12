
package com.dbu.campusmaintenance.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.DataOutputStream
import java.io.File
import java.util.UUID
data class CreatedAccount(
    val username: String,
    val temporaryPassword: String,
    val role: String
)
data class ManagedUser(
    val uid: String,
    val username: String,
    val fullName: String,
    val department: String,
    val role: String,
    val studentId: String?,
    val year: Int?,
    val accountStatus: String
)
data class ImportedAccount(
    val username: String,
    val temporaryPassword: String,
    val role: String
)

data class ExcelImportResult(
    val importedCount: Int,
    val imported: List<ImportedAccount>,
    val errors: List<String>
)
class BackendUserService {

    companion object {
        private const val BASE_URL = "http://192.168.173.14:3000"
    }
    suspend fun getManagedUsers(): List<ManagedUser> =
        withContext(Dispatchers.IO) {
            val user = FirebaseAuth.getInstance().currentUser
                ?: throw Exception("Administrator is not logged in")

            val token = user.getIdToken(false).await().token
                ?: throw Exception("Could not retrieve authentication token")

            val connection = URL("$BASE_URL/api/users").openConnection()
                    as HttpURLConnection

            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty("Authorization", "Bearer $token")

                val code = connection.responseCode
                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = JSONObject(
                    stream?.bufferedReader()?.use { it.readText() } ?: ""
                )

                if (code !in 200..299 || !response.optBoolean("success")) {
                    throw Exception(response.optString("message", "Failed to load accounts"))
                }

                val users = response.getJSONArray("users")

                (0 until users.length()).map { index ->
                    val item = users.getJSONObject(index)

                    ManagedUser(
                        uid = item.getString("uid"),
                        username = item.getString("username"),
                        fullName = item.getString("fullName"),
                        department = item.getString("department"),
                        role = item.getString("role"),
                        studentId = item.optString("studentId")
                            .takeIf { it.isNotBlank() && it != "null" },
                        year = if (item.isNull("year")) null
                        else item.optInt("year"),
                        accountStatus = item.optString("accountStatus")
                    )
                }
            } finally {
                connection.disconnect()
            }
        }

    suspend fun updateManagedUserStatus(
        uid: String,
        status: String
    ): String = withContext(Dispatchers.IO) {

        require(status == "ACTIVE" || status == "DISABLED") {
            "Invalid account status."
        }

        val user = FirebaseAuth.getInstance().currentUser
            ?: throw Exception("Administrator is not logged in")

        val token = user.getIdToken(false).await().token
            ?: throw Exception("Could not retrieve authentication token")

        val connection = URL("$BASE_URL/api/users/$uid/status")
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "PATCH"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )
            connection.setRequestProperty(
                "Authorization",
                "Bearer $token"
            )

            val body = JSONObject().apply {
                put("status", status)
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
                        "Failed to update account status."
                    )
                )
            }

            response.optString(
                "message",
                "Account status updated successfully."
            )

        } finally {
            connection.disconnect()
        }
    }

    suspend fun resetManagedUserPassword(uid: String): CreatedAccount =
        withContext(Dispatchers.IO) {
            val user = FirebaseAuth.getInstance().currentUser
                ?: throw Exception("Administrator is not logged in")

            val token = user.getIdToken(false).await().token
                ?: throw Exception("Could not retrieve authentication token")

            val connection = URL("$BASE_URL/api/users/$uid/reset-password")
                .openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $token"
                )
                connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
                )

                connection.outputStream.use {
                    it.write("{}".toByteArray())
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
                            "Failed to reset password."
                        )
                    )
                }

                CreatedAccount(
                    username = response.getString("username"),
                    temporaryPassword = response.getString("temporaryPassword"),
                    role = ""
                )
            } finally {
                connection.disconnect()
            }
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
    suspend fun importStudentsFromExcel(file: File): ExcelImportResult =
        withContext(Dispatchers.IO) {

            require(file.exists() && file.isFile) {
                "Please select a valid Excel file."
            }

            require(file.extension.equals("xlsx", ignoreCase = true)) {
                "Only .xlsx Excel files are supported."
            }

            val user = FirebaseAuth.getInstance().currentUser
                ?: throw Exception("Administrator is not logged in")

            val token = user.getIdToken(false).await().token
                ?: throw Exception("Could not retrieve authentication token")

            val boundary = "----CampusExcel${UUID.randomUUID()}"

            val connection = URL(
                "$BASE_URL/api/users/import-excel"
            ).openConnection() as HttpURLConnection

            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 30000
                connection.readTimeout = 120000
                connection.doOutput = true

                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $token"
                )

                connection.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )

                DataOutputStream(connection.outputStream).use { output ->

                    output.writeBytes("--$boundary\r\n")
                    output.writeBytes(
                        "Content-Disposition: form-data; name=\"file\"; filename=\"${file.name}\"\r\n"
                    )
                    output.writeBytes(
                        "Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet\r\n\r\n"
                    )

                    file.inputStream().use { input ->
                        input.copyTo(output)
                    }

                    output.writeBytes("\r\n--$boundary--\r\n")
                    output.flush()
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

                if (code !in 200..299) {
                    val errors = response.optJSONArray("errors")
                    val details = errors?.let {
                        (0 until it.length()).joinToString("\n") {
                                index -> it.optString(index)
                        }
                    }

                    throw Exception(
                        details?.takeIf { it.isNotBlank() }
                            ?: response.optString(
                                "message",
                                "Excel import failed."
                            )
                    )
                }

                val importedArray = response.optJSONArray("imported")
                val importedAccounts = mutableListOf<ImportedAccount>()

                if (importedArray != null) {
                    for (index in 0 until importedArray.length()) {
                        val item = importedArray.getJSONObject(index)

                        importedAccounts.add(
                            ImportedAccount(
                                username = item.getString("username"),
                                temporaryPassword = item.getString("temporaryPassword"),
                                role = item.getString("role")
                            )
                        )
                    }
                }

                val errorArray = response.optJSONArray("errors")
                val importErrors = mutableListOf<String>()

                if (errorArray != null) {
                    for (index in 0 until errorArray.length()) {
                        val item = errorArray.opt(index)

                        importErrors.add(
                            if (item is JSONObject) {
                                "Row ${item.optInt("row")}: ${item.optString("message")}"
                            } else {
                                item.toString()
                            }
                        )
                    }
                }

                ExcelImportResult(
                    importedCount = response.optInt(
                        "importedCount",
                        importedAccounts.size
                    ),
                    imported = importedAccounts,
                    errors = importErrors
                )

            } finally {
                connection.disconnect()
            }
        }
}
