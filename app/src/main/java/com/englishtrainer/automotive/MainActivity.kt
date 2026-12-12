package com.englishtrainer.automotive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.englishtrainer.automotive.ui.AppNavHost
import com.englishtrainer.automotive.ui.theme.EnglishTrainerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var ready by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !ready }
        enableEdgeToEdge()
        val container = (application as EnglishTrainerApp).container

        setContent {
            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    container.seedLoader.ensureSeeded()
                }
                ready = true
            }
            EnglishTrainerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (ready) AppNavHost()
                }
            }
        }
    }
}
