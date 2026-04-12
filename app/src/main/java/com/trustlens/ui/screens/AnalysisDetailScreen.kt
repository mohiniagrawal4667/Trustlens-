package com.trustlens.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.trustlens.data.model.ScannedMessage
import com.trustlens.ui.components.RiskScoreSlider
import com.trustlens.ui.components.TrustCard
import com.trustlens.ui.theme.*
import com.trustlens.ui.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisDetailScreen(
    messageId: String,
    onBack: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val message = uiState.recentMessages.find { it.id == messageId }
    val haptic = LocalHapticFeedback.current

    // AI Scanning Animation States
    var scanStage by remember { mutableIntStateOf(0) }
    var isScanning by remember { mutableStateOf(true) }

    LaunchedEffect(messageId) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(400)
        scanStage = 1 // Checking links
        delay(600)
        scanStage = 2 // Evaluating risk
        delay(500)
        isScanning = false
        if (message?.trustScore ?: 100 < 50) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Scaffold(
        containerColor = FoundationBg,
        topBar = {
            TopAppBar(
                title = { 
                   Row(verticalAlignment = Alignment.CenterVertically) {
                       Box(Modifier.size(24.dp).background(TrustBlue, RoundedCornerShape(6.dp)), contentAlignment = Alignment.Center) {
                           Icon(Icons.Default.Shield, null, tint = Color.White, modifier = Modifier.size(14.dp))
                       }
                       Spacer(Modifier.width(8.dp))
                       Text("Neural Audit Result", fontSize = 16.sp, fontWeight = FontWeight.Black, color = TrustBlue)
                   }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FoundationBg)
            )
        }
    ) { padding ->
        message?.let { msg ->
            if (isScanning) {
                ScanningAnimation(stage = scanStage)
            } else {
                DetailContent(msg, padding, onBack)
            }
        }
    }
}

@Composable
fun ScanningAnimation(stage: Int) {
    val statusText = when(stage) {
        0 -> "Analyzing message markers..."
        1 -> "De-obfuscating links..."
        2 -> "Evaluating psychological triggers..."
        else -> "Completing audit..."
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = TrustBlue, strokeWidth = 3.dp)
            Spacer(Modifier.height(24.dp))
            Text(statusText, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
        }
    }
}

@Composable
fun DetailContent(msg: ScannedMessage, padding: PaddingValues, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // Header Alert
        val isThreat = msg.trustScore < 75
        val isHighRisk = msg.trustScore < 30
        val accentColor = if (isHighRisk) ErrorSoftRed else if (isThreat) Color(0xFFFF9800) else SuccessSafeGreen
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (isHighRisk) Icons.Default.GppBad else if (isThreat) Icons.Default.Warning else Icons.Default.GppGood,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(16.dp))
            Text(
                if (isHighRisk) "HIGH RISK DETECTED" else if (isThreat) "SUSPICIOUS MESSAGE" else "SAFE MESSAGE",
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = accentColor,
                letterSpacing = (-1).sp
            )
        }

        // Trust Score Bar
        RiskScoreSlider(score = msg.trustScore)

        // Message Content
        TrustCard(backgroundColor = Color.White) {
            Text("CONTENT ANALYSIS", fontSize = 10.sp, fontWeight = FontWeight.Black, color = TextSecondary)
            Spacer(Modifier.height(12.dp))
            HighlightedMessageText(
                text = msg.content,
                keywords = listOf(
                    "urgent", "immediately", "bank", "verify", "verified", "verification",
                    "link", "locked", "lock", "blocked", "block", "suspended", "suspend",
                    "account", "login", "password", "otp", "pin", "cvv", "kyc", "upi",
                    "winner", "won", "prize", "reward", "prize", "click", "tap",
                    "government", "rbi", "police", "court", "arrested", "legal",
                    "refund", "cashback", "loan", "transfer", "call", "helpdesk"
                )
            )
        }

        // Findings
        Text("AI FINDINGS", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextPrimary, letterSpacing = 2.sp)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            msg.findings.forEach { finding ->
                InsightCard(
                    icon = if (isThreat) Icons.Default.Warning else Icons.Default.Check,
                    title = "Audit Marker",
                    description = finding,
                    accent = if (isThreat) ErrorSoftRed else SuccessSafeGreen
                )
            }
        }

        // Warning specific text for high risk
        if (isThreat) {
            TrustCard(backgroundColor = ErrorSoftRed.copy(alpha = 0.05f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, null, tint = ErrorSoftRed)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "WARNING: Avoid clicking any links or sharing OTP. This message shows signs of financial fraud.",
                        fontSize = 13.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Actions
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isThreat) ErrorSoftRed else TrustBlue)
            ) {
                Text(if (isThreat) "BLOCK SENDER" else "GO BACK", fontWeight = FontWeight.Black)
            }
        }
        
        Spacer(Modifier.height(50.dp))
    }
}

@Composable
fun HighlightedMessageText(text: String, keywords: List<String>) {
    val annotatedString = buildAnnotatedString {
        val words = text.split(" ")
        words.forEachIndexed { index, word ->
            val cleanWord = word.lowercase().replace(Regex("[^a-z]"), "")
            if (keywords.contains(cleanWord)) {
                withStyle(style = SpanStyle(
                    color = ErrorSoftRed, 
                    fontWeight = FontWeight.Black, 
                    background = ErrorSoftRed.copy(alpha = 0.08f)
                )) {
                    append(word)
                }
            } else {
                append(word)
            }
            if (index < words.size - 1) append(" ")
        }
    }
    
    Text(
        text = annotatedString,
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        color = TextPrimary,
        lineHeight = 30.sp
    )
}

@Composable
fun InsightCard(icon: ImageVector, title: String, description: String, accent: Color) {
    TrustCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(accent.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Black, color = TextPrimary, letterSpacing = 1.sp)
                Text(description, fontSize = 14.sp, color = TextSecondary, lineHeight = 20.sp)
            }
        }
    }
}
