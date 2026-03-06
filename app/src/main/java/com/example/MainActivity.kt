package com.example.clientserver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.clientserver.ui.theme.RandomNumberService
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    private var bound = false
    private var service: RandomNumberService? = null
    private var collectJob: Job? = null

    private val latestNumberState = mutableIntStateOf(-1) // -1 = "—"

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val localBinder = binder as RandomNumberService.LocalBinder
            service = localBinder.getService()
            bound = true

            collectJob?.cancel()
            collectJob = lifecycleScope.launch {
                service!!.latestNumber.collect { value ->
                    latestNumberState.intValue = value
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            bound = false
            service = null
            collectJob?.cancel()
            collectJob = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                RandomNumberScreen(
                    number = latestNumberState.intValue,
                    isBound = bound,
                    onConnect = { connect() },
                    onDisconnect = { disconnect() }
                )
            }
        }
    }

    private fun connect() {
        if (bound) return
        val intent = Intent(this, RandomNumberService::class.java)
        bindService(intent, connection, BIND_AUTO_CREATE)
    }

    private fun disconnect() {
        if (!bound) return
        unbindService(connection)
        bound = false
        service = null
        collectJob?.cancel()
        collectJob = null
        latestNumberState.intValue = -1
    }

    override fun onStop() {
        super.onStop()
        // чтобы не было утечек: Activity ушла — отвязываемся
        if (bound) disconnect()
    }
}

@Composable
private fun RandomNumberScreen(
    number: Int,
    isBound: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val text = if (number < 0) "—" else number.toString()
    val statusText = if (isBound) "Подключено" else "Не подключено"

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Random Number Service",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(12.dp))

            // Статус
            Row(verticalAlignment = Alignment.CenterVertically) {
                val color = if (isBound) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                Surface(
                    modifier = Modifier.size(10.dp),
                    shape = MaterialTheme.shapes.small,
                    color = color
                ) {}
                Spacer(Modifier.width(8.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(Modifier.height(20.dp))

            // Карточка с числом
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Последнее число",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = text,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Одна кнопка вместо двух
            if (!isBound) {
                Button(
                    onClick = onConnect,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text("Подключиться")
                }
            } else {
                OutlinedButton(
                    onClick = onDisconnect,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text("Отключиться")
                }
            }
        }
    }
}