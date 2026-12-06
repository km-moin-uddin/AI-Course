package com.aipath.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aipath.app.navigation.AppNavHost
import com.aipath.app.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

/** AppCompatActivity so per-app language switching works on Android 12 and older. */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                val startRoute by viewModel.startRoute.collectAsStateWithLifecycle()
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.bg),
                ) {
                    // Settings load in a few ms; show the plain background until then (no spinner).
                    startRoute?.let { AppNavHost(startDestination = it) }
                }
            }
        }
    }
}
