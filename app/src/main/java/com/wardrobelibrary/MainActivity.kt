package com.wardrobelibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.wardrobelibrary.ui.WardrobeNavHost
import com.wardrobelibrary.ui.theme.WardrobeLibraryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WardrobeLibraryTheme {
                WardrobeNavHost(application as WardrobeApp)
            }
        }
    }
}
