package com.fajri.accesable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fajri.accesable.ui.screens.AccessAbleApp
import com.fajri.accesable.ui.theme.MyApplicationTheme
import com.fajri.accesable.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: MainViewModel = viewModel()
        AccessAbleApp(viewModel = viewModel)
      }
    }
  }
}
