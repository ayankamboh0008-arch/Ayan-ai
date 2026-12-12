package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AyanRootApp
import com.example.ui.viewmodel.AyanViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val ayanViewModel: AyanViewModel = viewModel(
        factory = AyanViewModel.provideFactory(applicationContext),
      )
      AyanRootApp(viewModel = ayanViewModel)
    }
  }
}
