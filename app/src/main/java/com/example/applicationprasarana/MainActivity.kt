package com.example.applicationprasarana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.applicationprasarana.data.local.UserPreferences
import com.example.applicationprasarana.ui.navigation.AppNavGraph
import com.example.applicationprasarana.ui.theme.ApplicationPrasaranaTheme

class MainActivity : ComponentActivity() {
    private lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userPreferences = UserPreferences(applicationContext)
        enableEdgeToEdge()

        setContent {
            ApplicationPrasaranaTheme {
                AppNavGraph(userPreferences = userPreferences)
            }
        }
    }
}
