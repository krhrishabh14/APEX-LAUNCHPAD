package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.ApexNavGraph
import com.example.ui.theme.ApexLaunchpadTheme
import com.example.ui.viewmodel.ApexViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApexLaunchpadTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: ApexViewModel = viewModel()
                    ApexNavGraph(viewModel = viewModel)
                }
            }
        }
    }
}

