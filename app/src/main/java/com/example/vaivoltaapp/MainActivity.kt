package com.example.vaivoltaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.vaivoltaapp.designsystem.VaiEVoltaTheme
import com.example.vaivoltaapp.ui.AppViewModel
import com.example.vaivoltaapp.ui.SessionState
import com.example.vaivoltaapp.ui.VaiEVoltaApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Segura a splash do sistema até saber se há sessão (sem tela de splash própria, como em 2021).
        splash.setKeepOnScreenCondition { appViewModel.session.value == SessionState.Loading }
        setContent {
            VaiEVoltaTheme { VaiEVoltaApp(appViewModel) }
        }
    }
}
