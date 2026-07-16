package com.gks.koreanvisa.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gks.koreanvisa.R

@Composable
fun HomeScreen(
    hasDraft: Boolean,
    onStartNew: () -> Unit,
    onContinue: () -> Unit,
    onLoadExample: () -> Unit,
    onAbout: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Default.Description,
            contentDescription = null,
            modifier = Modifier.height(72.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.home_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))

        Button(onClick = onStartNew, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Add, contentDescription = null)
            Text("  " + stringResource(R.string.home_start_new))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onContinue,
            enabled = hasDraft,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.Restore, contentDescription = null)
            Text("  " + stringResource(R.string.home_continue))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onLoadExample, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Science, contentDescription = null)
            Text("  " + stringResource(R.string.home_load_example))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onAbout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(),
        ) {
            Icon(Icons.Default.Info, contentDescription = null)
            Text("  " + stringResource(R.string.home_about))
        }
    }
}
