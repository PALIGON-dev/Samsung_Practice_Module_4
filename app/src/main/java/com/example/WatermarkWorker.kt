package com.example.a8zadaniekotlin.ui.theme

import android.content.Context
import androidx.work.*
import kotlinx.coroutines.delay

class WatermarkWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        val path = inputData.getString("photoPath")

        if (path == null) {
            return Result.failure()
        }

        try {

            for (i in 1..100) {

                delay(40)

                setProgress(
                    workDataOf(
                        "progress" to i,
                        "status" to "Добавляем водяной знак..."
                    )
                )
            }

            val result = workDataOf(
                "photoPath" to "watermarked_photo.jpg"
            )

            return Result.success(result)

        } catch (e: Exception) {
            return Result.failure()
        }
    }
}