package com.seenfix.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seenfix.app.ui.theme.Accent
import com.seenfix.app.ui.theme.Background
import com.seenfix.app.ui.theme.CardBackground
import com.seenfix.app.ui.theme.PrimaryText
import com.seenfix.app.ui.theme.SecondaryText

@Composable
fun HomeScreen(
    onStartLiveAnalysis: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Branding
        Column {
            Text(
                text = "SeenFix",
                color = PrimaryText,
                fontWeight = FontWeight.Bold,
                style = androidx.compose.material3.MaterialTheme.typography.displayLarge
            )
            Text(
                text = "AI communication analysis",
                color = SecondaryText,
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge
            )
        }

        // Primary CTA
        Button(
            onClick = onStartLiveAnalysis,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                contentColor = PrimaryText
            )
        ) {
            Text(
                text = "Start Live Analysis",
                fontWeight = FontWeight.SemiBold,
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
            )
        }

        // Quick stats placeholder card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Quick Stats",
                    color = PrimaryText,
                    fontWeight = FontWeight.SemiBold,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No analyses yet. Start a live session or paste a message to begin.",
                    color = SecondaryText,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Manual analysis shortcut
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Manual Message Analysis",
                    color = PrimaryText,
                    fontWeight = FontWeight.SemiBold,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Paste a message to analyze without screen capture. Coming in later phases.",
                    color = SecondaryText,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Recent activity
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Recent Activity",
                    color = PrimaryText,
                    fontWeight = FontWeight.SemiBold,
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your latest ratings will appear here.",
                    color = SecondaryText,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Phase 1 foundation · Build via GitHub Actions",
            color = SecondaryText.copy(alpha = 0.6f),
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
