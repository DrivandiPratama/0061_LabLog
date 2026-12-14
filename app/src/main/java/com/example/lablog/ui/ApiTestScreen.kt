package com.example.lablog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lablog.viewmodel.ApiTestViewModel

@Composable
fun ApiTestScreen(
    apiTestViewModel: ApiTestViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tes Koneksi API LabLog",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = apiTestViewModel.hasilTes)

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { apiTestViewModel.tesKoneksi() }
        ) {
            Text("Tes Koneksi")
        }
    }
}