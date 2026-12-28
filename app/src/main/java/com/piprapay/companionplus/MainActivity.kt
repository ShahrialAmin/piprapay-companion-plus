package com.piprapay.companionplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.piprapay.companionplus.ui.MainTabs
import com.piprapay.companionplus.ui.PairScreen
import com.piprapay.companionplus.ui.theme.PipraPayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppRoot() }
    }
}

@Composable
fun AppRoot(viewModel: MainViewModel = viewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    PipraPayTheme(mode = themeMode) {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        Surface(modifier = Modifier.fillMaxSize()) {
            when (val s = state) {
                UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                UiState.Unpaired -> PairScreen(
                    pairUi = viewModel.pairUi.collectAsStateWithLifecycle().value,
                    onPair = viewModel::pair
                )
                is UiState.Paired -> MainTabs(viewModel)
            }
        }
    }
}
