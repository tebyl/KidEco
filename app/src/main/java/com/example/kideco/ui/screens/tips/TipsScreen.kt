package com.example.kideco.ui.screens.tips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.viewmodel.TipsViewModel

@Composable
fun TipsScreen(viewModel: TipsViewModel) {
    val tips by viewModel.tips.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(title = "Consejos")
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tips) { tip ->
                Card {
                    Column(Modifier.padding(16.dp)) {
                        Text(tip.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(tip.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
