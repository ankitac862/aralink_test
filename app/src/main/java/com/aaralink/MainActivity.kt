package com.aaralink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.presentation.AaralinkViewModelFactory
import com.aaralink.navigation.AaralinkNavHost
import com.aaralink.ui.theme.AaralinkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AaralinkTheme {
                val viewModel: AaralinkViewModel = viewModel(factory = AaralinkViewModelFactory())
                Surface(color = MaterialTheme.colorScheme.background) {
                    AaralinkNavHost(viewModel = viewModel)
                }
            }
        }
    }
}
