package com.trustlens.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.trustlens.data.model.ScannedMessage
import com.trustlens.ui.components.*
import com.trustlens.ui.theme.*
import com.trustlens.ui.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    onMessageClick: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = FoundationBg
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            HeaderSection()

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            "You’re Protected",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            letterSpacing = (-1).sp
                        )
                        ProtectionStatusBadge()
                    }
                    // Animated Safety Score
                    SafetyScoreArc(score = 82)
                }

                Spacer(modifier = Modifier.height(32.dp))

                val isThreatDetected = uiState.threatsDetected > 0
                StatusCard(isThreatDetected, uiState.threatsDetected)

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PremiumStatCard(
                        label = "SCANS",
                        value = uiState.totalScanned.toString(),
                        gradient = BlueGradient,
                        modifier = Modifier.weight(1f)
                    )
                    PremiumStatCard(
                        label = "THREATS",
                        value = uiState.threatsDetected.toString(),
                        gradient = if (isThreatDetected) RedGradient else GreenGradient,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    "INTELLIGENCE FEED",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = TextSecondary,
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                if (uiState.recentMessages.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Awaiting reconnaissance data...", color = TextSecondary, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        items(uiState.recentMessages) { message ->
                            MessageCard(message) { onMessageClick(message.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProtectionStatusBadge() {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse)
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .alpha(alpha)
                .background(SuccessSafeGreen, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(
            "Neural Shield is active",
            fontSize = 14.sp,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SafetyScoreArc(score: Int) {
    TrustCard(modifier = Modifier.size(70.dp).padding(0.dp)) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            TrustScoreGauge(score = score, size = 45)
        }
    }
}

@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(TrustBlue.copy(alpha = 0.05f), Color.Transparent)
                )
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(TrustBlue, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Shield, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "TrustLens",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = TrustBlue,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun StatusCard(isThreat: Boolean, threatCount: Int) {
    val color = if (isThreat) ErrorSoftRed else SuccessSafeGreen
    val gradient = if (isThreat) RedGradient else GreenGradient

    TrustCard(
        modifier = Modifier.fillMaxWidth().height(100.dp),
        backgroundColor = color.copy(alpha = 0.03f)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Brush.linearGradient(gradient), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Shield, null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(
                    if (isThreat) "Action Required" else "No Threats Detected",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = color
                )
                Text(
                    if (isThreat) "$threatCount risky messages found" else "All clear, you're secure",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun PremiumStatCard(label: String, value: String, gradient: List<Color>, modifier: Modifier = Modifier) {
    TrustCard(modifier = modifier) {
        Column {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Black, color = TextSecondary, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = TextStyle(
                    brush = Brush.linearGradient(gradient),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )
            )
        }
    }
}

@Composable
fun MessageCard(message: ScannedMessage, onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.98f else 1f)

    TrustCard(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrustScoreGauge(score = message.trustScore, size = 50)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    message.sender,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TextPrimary
                )
                Text(
                    message.content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(8.dp))
                TrustStatusBadge(score = message.trustScore)
            }
        }
    }
}
