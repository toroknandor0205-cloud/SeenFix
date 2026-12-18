package com.seenfix.app.ui.screens.profile

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seenfix.app.SeenFixApp
import com.seenfix.app.ui.theme.Accent
import com.seenfix.app.ui.theme.Background
import com.seenfix.app.ui.theme.CardBackground
import com.seenfix.app.ui.theme.PrimaryText
import com.seenfix.app.ui.theme.SecondaryText
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as SeenFixApp
    val scope = rememberCoroutineScope()
    val overlayEnabled by app.settingsRepository.overlayEnabled.collectAsState(initial = true)
    val overlayMode by app.settingsRepository.overlayMode.collectAsState(initial = "EXPANDED")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Profile & Settings",
            color = PrimaryText,
            fontWeight = FontWeight.Bold,
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Floating overlay", color = PrimaryText, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable floating ratings", color = SecondaryText)
                    Switch(
                        checked = overlayEnabled,
                        onCheckedChange = {
                            scope.launch { app.settingsRepository.setOverlayEnabled(it) }
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = Accent)
                    )
                }
                Text("Mode: $overlayMode", color = SecondaryText)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                ) {
                    Text("Grant overlay permission")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AI Provider", color = PrimaryText, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Active: Local heuristic analyzer (offline).\n" +
                        "Cloud providers can be configured later via secure API key storage — keys are never embedded in the APK.",
                    color = SecondaryText
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Privacy", color = PrimaryText, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Screen capture only after explicit consent\n" +
                        "• Frames processed temporarily, not saved by default\n" +
                        "• History stored locally on device",
                    color = SecondaryText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { app.analysisRepository.clearHistory() },
                    colors = ButtonDefaults.buttonColors(containerColor = CardBackground)
                ) {
                    Text("Clear analysis history", color = PrimaryText)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("About", color = PrimaryText, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("SeenFix 0.2.0-phase5", color = SecondaryText)
                Text("Package: com.seenfix.app", color = SecondaryText)
                Text("Min SDK 29 · Target SDK 35", color = SecondaryText)
            }
        }
    }
}
