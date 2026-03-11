package com.prog7313.digitaldetox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.prog7313.digitaldetox.navigation.AppNavGraph
import com.prog7313.digitaldetox.ui.theme.DigitalDetoxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DigitalDetoxTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // The AppNavGraph handles all screen transitions and data state
                    AppNavGraph(
                        onExit = { finish() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
