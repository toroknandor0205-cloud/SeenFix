package com.seenfix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.seenfix.app.ui.navigation.SeenFixNavHost
import com.seenfix.app.ui.theme.SeenFixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SeenFixTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SeenFixNavHost()
                }
            }
        }
    }
}
