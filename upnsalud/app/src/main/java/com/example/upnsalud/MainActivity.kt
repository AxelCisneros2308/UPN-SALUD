package com.example.upnsalud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.upnsalud.data.worker.WorkerScheduler
import com.example.upnsalud.presentation.navigation.UpnNavGraph
import com.example.upnsalud.ui.theme.UpnTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        super.onCreate(savedInstanceState)

        WorkerScheduler.start(this)

        setContent {
            UpnTheme {
                UpnNavGraph()
            }
        }
    }
}