package com.seenfix.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seenfix.app.ui.theme.Accent
import com.seenfix.app.ui.theme.Background
import com.seenfix.app.ui.theme.CardBackground
import com.seenfix.app.ui.theme.Great
import com.seenfix.app.ui.theme.PrimaryText
import com.seenfix.app.ui.theme.SecondaryText

enum class AnalysisState {
    IDLE, RUNNING, PAUSED
}

@Composable
fun LiveScreen() {
    var state by remember { mutableStateOf(AnalysisState.IDLE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Live Analysis",
            color = PrimaryText,
            fontWeight = FontWeight.Bold,
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
        )

        // Status card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Capture Status",
                    color = SecondaryText,
                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (state) {
                        AnalysisState.IDLE -> "Idle — not capturing"
                        AnalysisState.RUNNING -> "Active — analyzing screen"
                        AnalysisState.PAUSED -> "Paused"
                    },
                    color = when (state) {
                        AnalysisState.RUNNING -> Great
                        AnalysisState.PAUSED -> Accent
                        AnalysisState.IDLE -> PrimaryText
                    },
                    fontWeight = FontWeight.SemiBold,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Messages detected: 0\nEvaluated: 0\nLatest rating: —",
                    color = SecondaryText,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state) {
                AnalysisState.IDLE -> {
                    Button(
                        onClick = { state = AnalysisState.RUNNING },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) {
                        Text("Start", fontWeight = FontWeight.SemiBold)
                    }
                }
                AnalysisState.RUNNING -> {
                    OutlinedButton(
                        onClick = { state = AnalysisState.PAUSED },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Pause")
                    }
                    Button(
                        onClick = { state = AnalysisState.IDLE },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = com.seenfix.app.ui.theme.Blunder)
                    ) {
                        Text("Stop", fontWeight = FontWeight.SemiBold)
                    }
                }
                AnalysisState.PAUSED -> {
                    Button(
                        onClick = { state = AnalysisState.RUNNING },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) {
                        Text("Resume", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { state = AnalysisState.IDLE },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = com.seenfix.app.ui.theme.Blunder)
                    ) {
                        Text("Stop", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Phase 1 note",
                    color = PrimaryText,
                    fontWeight = FontWeight.SemiBold,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "UI controls are wired. Real MediaProjection, OCR, AI analysis, and the floating overlay will be implemented in Phases 3–6. Starting analysis will request screen-capture and overlay permissions in later phases.",
                    color = SecondaryText,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
