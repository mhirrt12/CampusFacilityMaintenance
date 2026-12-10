package com.dbu.campusmaintenance.data.repository

import android.content.Context
import android.net.Uri
import com.dbu.campusmaintenance.data.remote.ImageUploadService
import com.dbu.campusmaintenance.domain.repository.ImageUploadRepository

class ImageUploadRepositoryImpl(
    context: Context
) : ImageUploadRepository {

    private val service = ImageUploadService(
        context.applicationContext
    )

    override suspend fun uploadImages(uris: List<Uri>): List<String> {
        return service.uploadImages(uris)
    }
}