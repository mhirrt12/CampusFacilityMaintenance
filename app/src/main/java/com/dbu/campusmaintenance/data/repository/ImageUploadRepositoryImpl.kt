package com.dbu.campusmaintenance.domain.repository

import android.net.Uri

interface ImageUploadRepository {
    suspend fun uploadImages(uris: List<Uri>): List<String>
}