package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GanjoorApp
import com.example.ui.theme.GanjoorTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val appContainer: AppContainer
        get() = (application as GanjoorApplication).container

    private val mainViewModel: MainViewModel by viewModels {
        MainViewModel.factory(appContainer)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val readerSettings by mainViewModel.readerSettings.collectAsStateWithLifecycle()
            GanjoorTheme(readingTheme = readerSettings.readingTheme) {
                GanjoorApp(
                    container = appContainer,
                    mainViewModel = mainViewModel,
                    readerSettings = readerSettings
                )
            }
        }
    }
}
