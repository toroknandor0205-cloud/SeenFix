package com.seenfix.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seenfix.app.SeenFixApp
import com.seenfix.app.data.model.AnalysisResult
import com.seenfix.app.ui.components.RatingCard
import com.seenfix.app.ui.theme.Accent
import com.seenfix.app.ui.theme.Background
import com.seenfix.app.ui.theme.CardBackground
import com.seenfix.app.ui.theme.PrimaryText
import com.seenfix.app.ui.theme.SecondaryText
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    onStartLiveAnalysis: () -> Unit,
    onManualAnalysis: () -> Unit,
    onOpenDetail: (AnalysisResult) -> Unit
) {
    val context = LocalContext.current
    val app = context.applicationContext as SeenFixApp
    val history by app.analysisRepository.history.collectAsState()
    val stats = app.analysisRepository.stats()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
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

        Button(
            onClick = onStartLiveAnalysis,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            Text("Start Live Analysis", fontWeight = FontWeight.SemiBold)
        }

        OutlinedButton(
            onClick = onManualAnalysis,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Paste message to analyze")
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Quick Stats",
                    color = PrimaryText,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (stats.total == 0) {
                    Text(
                        text = "No analyses yet. Start a live session or paste a message.",
                        color = SecondaryText
                    )
                } else {
                    Text(
                        text = "Total: ${stats.total}  ·  Avg: ${stats.averageScore.roundToInt()}  ·  " +
                            "Brilliant: ${stats.brilliantCount}  ·  Great: ${stats.greatCount}",
                        color = SecondaryText
                    )
                    stats.mostFrequent?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Most frequent: ${it.displayName}", color = it.color)
                    }
                }
            }
        }

        Text(
            text = "Recent activity",
            color = PrimaryText,
            fontWeight = FontWeight.SemiBold
        )

        if (history.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Text(
                    text = "Your latest ratings will appear here.",
                    color = SecondaryText,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            history.take(5).forEach { r ->
                RatingCard(result = r, onClick = { onOpenDetail(r) })
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "v0.2.0-phase5 · Local heuristic AI active",
            color = SecondaryText.copy(alpha = 0.5f),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
        )
    }
}
