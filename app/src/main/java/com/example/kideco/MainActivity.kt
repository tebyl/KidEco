package com.example.kideco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.kideco.ui.navigation.KidEcoApp
import com.example.kideco.ui.navigation.LocalAppContainer
import com.example.kideco.ui.theme.KidEcoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as KidEcoApplication).container
        setContent {
            val preferences by container.preferencesRepository.preferences.collectAsState(
                initial = com.example.kideco.domain.model.UserPreferences()
            )
            CompositionLocalProvider(LocalAppContainer provides container) {
                KidEcoTheme(darkTheme = preferences.darkMode) {
                    KidEcoApp(container)
                }
            }
        }
    }
}
