package com.mewnest.pet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mewnest.pet.ui.PetScreen
import com.mewnest.pet.ui.theme.MewnestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MewnestTheme {
                PetScreen()
            }
        }
    }
}
