package com.seenfix.app.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seenfix.app.SeenFixApp
import com.seenfix.app.data.model.AnalysisResult
import com.seenfix.app.data.model.Rating
import com.seenfix.app.ui.components.RatingCard
import com.seenfix.app.ui.theme.Accent
import com.seenfix.app.ui.theme.Background
import com.seenfix.app.ui.theme.CardBackground
import com.seenfix.app.ui.theme.PrimaryText
import com.seenfix.app.ui.theme.SecondaryText

@Composable
fun HistoryScreen(
    onOpenDetail: (AnalysisResult) -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as SeenFixApp
    val history by app.analysisRepository.history.collectAsState()
    var filter by remember { mutableStateOf<Rating?>(null) }

    val filtered = if (filter == null) history else history.filter { it.rating == filter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "History",
                color = PrimaryText,
                fontWeight = FontWeight.Bold,
                style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
            )
            if (history.isNotEmpty()) {
                TextButton(onClick = { app.analysisRepository.clearHistory() }) {
                    Text("Clear", color = SecondaryText)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filter == null,
                onClick = { filter = null },
                label = { Text("All") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Accent.copy(alpha = 0.25f),
                    selectedLabelColor = Accent
                )
            )
            Rating.entries.forEach { r ->
                FilterChip(
                    selected = filter == r,
                    onClick = { filter = if (filter == r) null else r },
                    label = { Text(r.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = r.color.copy(alpha = 0.25f),
                        selectedLabelColor = r.color
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Text(
                text = if (history.isEmpty()) "No analyses yet." else "No results for this filter.",
                color = SecondaryText,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { r ->
                    RatingCard(result = r, onClick = { onOpenDetail(r) })
                }
            }
        }
    }
}
