package com.example.ucp2pam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2pam.ui.navigation.AppNavGraph
import com.example.ucp2pam.ui.theme.Ucp2pamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ucp2pamTheme {
                AppNavGraph()
            }
        }
    }
}