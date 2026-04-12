package com.trustlens.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.trustlens.data.model.CybersecurityNews
import com.trustlens.ui.components.TrustCard
import com.trustlens.ui.theme.*
import com.trustlens.ui.viewmodel.NewsViewModel

@Composable
fun NewsScreen(viewModel: NewsViewModel = hiltViewModel()) {
    val newsList by viewModel.news.collectAsState()

    Scaffold(
        containerColor = FoundationBg
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Trending Alerts 🚨",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        "Keep yourself updated with latest scams",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(newsList) { news ->
                    TrendingScamCard(news)
                }
            }
        }
    }
}

@Composable
fun TrendingScamCard(news: CybersecurityNews) {
    val severityColor = when (news.severity) {
        "High" -> ErrorSoftRed
        "Medium" -> WarningAmber
        else -> TrustBlue
    }

    TrustCard(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .background(severityColor.copy(alpha = 0.1f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    news.severity.uppercase(),
                    color = severityColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
            
            Spacer(Modifier.height(16.dp))
            
            Text(
                "⚠️ ${news.title}",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                lineHeight = 26.sp,
                maxLines = 2
            )
            
            Spacer(Modifier.height(12.dp))
            
            Text(
                news.description,
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 22.sp,
                maxLines = 2
            )
            
            Spacer(Modifier.height(20.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Learn more",
                    color = TrustBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(4.dp))
                // Dot
                Box(Modifier.size(3.dp).background(TextSecondary, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    news.date,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
