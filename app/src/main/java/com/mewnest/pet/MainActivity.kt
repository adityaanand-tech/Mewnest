package com.mewnest.pet

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mewnest.pet.ui.PetScreen
import com.mewnest.pet.ui.theme.MewnestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Prevent third-party overlays from obscuring confirmation or permission dialogs
            window.setHideOverlayWindows(true)
        }
        enableEdgeToEdge()
        setContent {
            MewnestTheme {
                PetScreen()
            }
        }
    }
}
