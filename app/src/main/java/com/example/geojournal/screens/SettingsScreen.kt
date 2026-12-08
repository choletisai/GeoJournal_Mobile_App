package com.example.geojournal.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.geojournal.util.BiometricHelper
import com.example.geojournal.viewmodel.LockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    lockViewModel: LockViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    // MainActivity is a FragmentActivity, so this is safe
    val activity = context as FragmentActivity

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            // ---------- app lock row with a switch ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "App lock", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Unlock with fingerprint, face or phone PIN",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Switch(
                    checked = lockViewModel.lockEnabled,
                    onCheckedChange = { wantsOn ->
                        val helper = BiometricHelper(activity)

                        if (wantsOn) {
                            // turning ON needs a screen lock on the phone
                            if (helper.canAuthenticate()) {
                                lockViewModel.changeLockSetting(true)
                                Toast.makeText(context, "App lock turned on", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Please set a screen lock or fingerprint in the phone settings first.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } else {
                            // turning OFF needs the user to prove it is them
                            if (helper.canAuthenticate()) {
                                helper.authenticate(
                                    onSuccess = { lockViewModel.changeLockSetting(false) },
                                    onError = { message ->
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                lockViewModel.changeLockSetting(false)
                            }
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingRow(
                title = "Backup",
                description = "Online backup of memories (coming in Sprint 5)"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingRow(
                title = "Export and delete data",
                description = "Control your own data (coming in Sprint 5)"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingRow(
                title = "About",
                description = "GeoJournal version 0.4 (Sprint 4). Weather data by Open-Meteo.com"
            )
        }
    }
}

@Composable
fun SettingRow(title: String, description: String) {
    Column {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Text(text = description, style = MaterialTheme.typography.bodyMedium)
    }
}