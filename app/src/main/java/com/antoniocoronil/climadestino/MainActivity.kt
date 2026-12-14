package com.antoniocoronil.climadestino

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.antoniocoronil.climadestino.presentation.ui.navigation.ClimaDestinoNavHost
import com.antoniocoronil.climadestino.presentation.ui.theme.ClimaDestinoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClimaDestinoTheme {
                ClimaDestinoNavHost()
            }
        }
    }
}
