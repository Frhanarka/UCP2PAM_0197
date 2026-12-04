package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ternakku.ui.ViewModelFactory
import com.example.ternakku.ui.navigation.AppNavGraph
import com.example.ternakku.ui.theme.TernakKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakApp).container
        val factory = ViewModelFactory(container)

        setContent {
            TernakKuTheme {
                AppNavGraph(factory = factory)
            }
        }
    }
}