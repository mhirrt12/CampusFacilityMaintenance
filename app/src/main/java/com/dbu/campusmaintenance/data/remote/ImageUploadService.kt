
package com.dbu.campusmaintenance.data.remote

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ImageUploadService(
    private val context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
) {
    companion object {
        private const val BASE_URL = "http://192.168.137.41:3000"
    }

    suspend fun uploadImages(uris: List<Uri>): List<String> =
        withContext(Dispatchers.IO) {

            require(uris.size <= 5) {
                "You can upload a maximum of 5 images."
            }

            if (uris.isEmpty()) return@withContext emptyList()

            val user = auth.currentUser
                ?: throw Exception("Please log in before uploading images.")

            val token = user.getIdToken(true).await().token
                ?: throw Exception("Unable to retrieve authentication token.")

            val multipartBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)

            uris.forEachIndexed { index, uri ->
                val mimeType = context.contentResolver.getType(uri)
                    ?: "image/jpeg"

                require(mimeType in listOf("image/jpeg", "image/png", "image/webp")) {
                    "Only JPG, PNG, and WebP images are allowed."
                }

                val bytes = context.contentResolver
                    .openInputStream(uri)
                    ?.use { it.readBytes() }
                    ?: throw Exception("Unable to read selected image.")

                require(bytes.size <= 5 * 1024 * 1024) {
                    "Each image must be 5 MB or smaller."
                }

                val extension = when (mimeType) {
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    else -> "jpg"
                }

                multipartBuilder.addFormDataPart(
                    "images",
                    "image_$index.$extension",
                    bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                )
            }

            val request = Request.Builder()
                .url("$BASE_URL/api/images/upload")
                .header("Authorization", "Bearer $token")
                .post(multipartBuilder.build())
                .build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                    ?: throw Exception("Empty server response.")

                if (!response.isSuccessful) {
                    val message = try {
                        JSONObject(responseBody).optString(
                            "message",
                            "Image upload failed."
                        )
                    } catch (_: Exception) {
                        "Image upload failed."
                    }

                    throw Exception(message)
                }

                val json = JSONObject(responseBody)

                if (!json.optBoolean("success")) {
                    throw Exception(
                        json.optString("message", "Image upload failed.")
                    )
                }

                val urls = json.getJSONArray("imageUrls")

                List(urls.length()) { index ->
                    urls.getString(index)
                }
            }
        }
}
