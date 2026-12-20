package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CivicRepository
import com.example.data.SessionStore
import com.example.data.local.CivicDatabase
import com.example.ui.CivicViewModel
import com.example.ui.NammaSivakasiApp
import com.example.ui.theme.NammaSivakasiTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      NammaSivakasiTheme {
        val viewModel: CivicViewModel =
          viewModel(
            factory =
              viewModelFactory {
                initializer {
                  val app = checkNotNull(this[APPLICATION_KEY])
                  val db = CivicDatabase.getInstance(app)
                  val sessionStore = SessionStore(app)
                  CivicViewModel(CivicRepository(db.civicDao(), sessionStore))
                }
              }
          )
        NammaSivakasiApp(viewModel = viewModel)
      }
    }
  }
}
