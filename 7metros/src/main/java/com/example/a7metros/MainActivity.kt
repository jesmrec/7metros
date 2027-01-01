package com.example.a7metros

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.a7metros.presentation.MainScreen
import com.example.a7metros.presentation.ScoresViewModel
import com.example.a7metros.presentation.theme._7metrosTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {

    private val scoresViewModel: ScoresViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Keep the splash screen (and its ball-into-goal animation) on
        // screen for at least splash_icon_animated.xml's animation
        // duration, so fast app init can't cut the animation short.
        val splashAnimationDurationMs = resources.getInteger(R.integer.splash_animation_duration_ms)
        val splashStartElapsedMs = SystemClock.elapsedRealtime()
        splashScreen.setKeepOnScreenCondition {
            SystemClock.elapsedRealtime() - splashStartElapsedMs < splashAnimationDurationMs
        }

        setContent {
            _7metrosTheme {
                MainScreen(scoresViewModel)
            }
        }
    }
}
