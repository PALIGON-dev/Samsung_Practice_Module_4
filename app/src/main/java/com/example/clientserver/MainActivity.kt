package com.example.clientserver

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.clientserver.ui.theme.ClientServerTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private var service: RandomNumberService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val localBinder = binder as RandomNumberService.LocalBinder
            service = localBinder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RandomScreen()
        }
    }

    @Composable
    fun RandomScreen() {
        val context = LocalContext.current
        var number by remember { mutableStateOf(0) }

        LaunchedEffect(isBound) {
            while (isBound) {
                delay(1000)
                number = service?.currentNumber ?: 0
            }
        }

        Column {

            Text(
                text = "$number",
                style = MaterialTheme.typography.displayLarge
            )

            Button(onClick = {
                val intent = Intent(context, RandomNumberService::class.java)
                context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
            }) {
                Text("Подключиться")
            }
            Button(onClick = {
                if (isBound) {
                    unbindService(connection)
                    isBound = false
                }
            }) {
                Text("Отключиться")
            }
        }
    }
}