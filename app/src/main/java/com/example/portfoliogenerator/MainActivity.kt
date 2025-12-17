package com.example.portfoliogenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.portfoliogenerator.ui.theme.PortfolioGeneratorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PortfolioGeneratorTheme {
                Navigation()
            }
        }
    }
}
