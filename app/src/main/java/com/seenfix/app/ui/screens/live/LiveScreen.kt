package com.seenfix.app.ui.screens.live

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.seenfix.app.SeenFixApp
import com.seenfix.app.capture.CaptureService
import com.seenfix.app.capture.CaptureSessionState
import com.seenfix.app.capture.CaptureState
import com.seenfix.app.data.model.AnalysisResult
import com.seenfix.app.ui.components.RatingCard
import com.seenfix.app.ui.theme.Accent
import com.seenfix.app.ui.theme.Background
import com.seenfix.app.ui.theme.Blunder
import com.seenfix.app.ui.theme.CardBackground
import com.seenfix.app.ui.theme.Great
import com.seenfix.app.ui.theme.PrimaryText
import com.seenfix.app.ui.theme.SecondaryText

@Composable
fun LiveScreen(
    onOpenDetail: (AnalysisResult) -> Unit = {}
) {
    val context = LocalContext.current
    val state by CaptureSessionState.state.collectAsState()
    val statusText by CaptureSessionState.statusText.collectAsState()
    val detected by CaptureSessionState.messagesDetected.collectAsState()
    val evaluated by CaptureSessionState.messagesEvaluated.collectAsState()
    val latest by CaptureSessionState.latestResult.collectAsState()
    val error by CaptureSessionState.error.collectAsState()

    val app = context.applicationContext as SeenFixApp
    val history by app.analysisRepository.history.collectAsState()
    val liveResults = history.filter {
        it.source == com.seenfix.app.data.model.AnalysisSource.LIVE_OCR
    }.take(10)

    val projectionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            // Overlay permission
            if (!Settings.canDrawOverlays(context)) {
                Toast.makeText(
                    context,
                    "Please allow overlay permission for floating ratings",
                    Toast.LENGTH_LONG
                ).show()
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            }
            CaptureService.start(context, result.resultCode, result.data!!)
        } else {
            CaptureSessionState.setError("Screen capture permission denied")
        }
    }

    fun requestStart() {
        val mpm = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projectionLauncher.launch(mpm.createScreenCaptureIntent())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Text(
            text = "Live Analysis",
            color = PrimaryText,
            fontWeight = FontWeight.Bold,
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Capture Status", color = SecondaryText)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = statusText,
                    color = when (state) {
                        CaptureState.RUNNING -> Great
                        CaptureState.PAUSED -> Accent
                        CaptureState.ERROR -> Blunder
                        else -> PrimaryText
                    },
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Messages detected: $detected\nEvaluated: $evaluated",
                    color = SecondaryText
                )
                error?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = Blunder)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state) {
                CaptureState.IDLE, CaptureState.ERROR -> {
                    Button(
                        onClick = { requestStart() },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) {
                        Text("Start", fontWeight = FontWeight.SemiBold)
                    }
                }
                CaptureState.RUNNING -> {
                    OutlinedButton(
                        onClick = { CaptureService.pause(context) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Pause") }
                    Button(
                        onClick = { CaptureService.stop(context) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blunder)
                    ) { Text("Stop", fontWeight = FontWeight.SemiBold) }
                }
                CaptureState.PAUSED -> {
                    Button(
                        onClick = { CaptureService.resume(context) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("Resume", fontWeight = FontWeight.SemiBold) }
                    Button(
                        onClick = { CaptureService.stop(context) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blunder)
                    ) { Text("Stop", fontWeight = FontWeight.SemiBold) }
                }
                else -> {
                    Text("Please wait…", color = SecondaryText)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Latest ratings",
            color = PrimaryText,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (liveResults.isEmpty() && latest == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Text(
                    text = "Start capture, grant screen + overlay permission, then open a messaging app. New messages will be OCR’d and rated here and as a floating popup.",
                    color = SecondaryText,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                latest?.let { item ->
                    if (liveResults.none { it.id == item.id }) {
                        item(key = item.id) {
                            RatingCard(result = item, onClick = { onOpenDetail(item) })
                        }
                    }
                }
                items(liveResults, key = { it.id }) { r ->
                    RatingCard(result = r, onClick = { onOpenDetail(r) })
                }
            }
        }
    }
}
