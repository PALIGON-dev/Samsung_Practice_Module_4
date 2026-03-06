package com.example.a8zadaniekotlin.ui.theme

import android.content.Context
import androidx.work.*
import java.util.UUID

fun startPhotoWork(context: Context): UUID {

    val compress = OneTimeWorkRequestBuilder<CompressWorker>().build()

    val watermark = OneTimeWorkRequestBuilder<WatermarkWorker>().build()

    val upload = OneTimeWorkRequestBuilder<UploadWorker>().build()

    WorkManager.getInstance(context)
        .beginWith(compress)
        .then(watermark)
        .then(upload)
        .enqueue()

    return upload.id
}