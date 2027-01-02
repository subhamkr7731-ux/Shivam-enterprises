package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.reminder.ReminderScheduler
import com.example.ui.SolarApp
import com.example.ui.theme.SolarSafaiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderScheduler.ensureChannel(this)
        setContent {
            SolarSafaiTheme {
                SolarApp()
            }
        }
    }
}
