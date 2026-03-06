package com.example.a8zadaniekotlin.ui.theme

import android.content.Context
import androidx.work.*
import androidx.work.WorkerParameters

class CompressWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        try {

            for (i in 1..10) {

                Thread.sleep(10)

                setProgress(
                    workDataOf(
                        "progress" to i,
                        "status" to "Сжимаем фото..."
                    )
                )
            }

            val result = workDataOf(
                "photoPath" to "compressed_photo.jpg"
            )

            return Result.success(result)

        } catch (e: Exception) {
            return Result.failure()
        }
    }

}