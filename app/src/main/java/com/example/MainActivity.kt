package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SharedPrefsHighScoreRepository
import com.example.game.GameViewModel
import com.example.ui.MochiBlocksScreen
import com.example.ui.theme.MochiBlocksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val highScoreRepository = SharedPrefsHighScoreRepository(applicationContext)

        setContent {
            MochiBlocksTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.factory(highScoreRepository)
                )
                MochiBlocksScreen(viewModel = gameViewModel)
            }
        }
    }
}
