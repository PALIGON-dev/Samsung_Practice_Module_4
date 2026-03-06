package com.example.clientserver.ui.theme

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

class RandomNumberService : Service() {
    inner class LocalBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    private val binder = LocalBinder()

    private val _latestNumber = MutableStateFlow(0)
    val latestNumber: StateFlow<Int> = _latestNumber

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    override fun onBind(intent: Intent): IBinder {
        startGenerating()
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        stopGenerating()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        stopGenerating()
        scope.cancel()
        super.onDestroy()
    }

    private fun startGenerating() {
        if (job?.isActive == true) return
        job = scope.launch {
            while (isActive) {
                _latestNumber.value = Random.nextInt(0, 101) // 0..100
                delay(1000)
            }
        }
    }

    private fun stopGenerating() {
        job?.cancel()
        job = null
    }
}