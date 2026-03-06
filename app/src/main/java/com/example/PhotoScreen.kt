package com.example.a8zadaniekotlin.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.WorkInfo
import androidx.work.WorkManager
import java.util.*

@Composable
fun PhotoScreen() {

    val context = LocalContext.current
    val workManager = WorkManager.getInstance(context)

    var workId by remember { mutableStateOf<UUID?>(null) }

    val workInfo = workId?.let {
        workManager.getWorkInfoByIdLiveData(it).observeAsState()
    }

    val progress = workInfo?.value?.progress?.getInt("progress", 0) ?: 0
    val status = workInfo?.value?.progress?.getString("status") ?: "Ожидание"

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = status,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        LinearProgressIndicator(
            progress = progress / 100f,
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                workId = startPhotoWork(context)
            },
            enabled = workInfo?.value?.state != WorkInfo.State.RUNNING
        ) {
            Text("Начать обработку и загрузку фото")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (workInfo?.value?.state == WorkInfo.State.SUCCEEDED) {

            val url = workInfo.value?.outputData?.getString("url")

            Text("Готово! Фото загружено")
            Text("Файл: $url")
        }

        if (workInfo?.value?.state == WorkInfo.State.FAILED) {
            Text("Ошибка обработки")
        }
    }
}