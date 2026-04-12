package com.trustlens.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trustlens.ui.theme.*

@Composable
fun TrustCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = TrustBlue.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(BorderLight, Color.Transparent)),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            content = content
        )
    }
}

@Composable
fun TrustScoreGauge(
    score: Int,
    modifier: Modifier = Modifier,
    size: Int = 50
) {
    val color = when {
        score >= 76 -> SuccessSafeGreen
        score >= 51 -> TrustBlue
        score >= 26 -> WarningAmber
        else -> ErrorSoftRed
    }

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size.dp)) {
        Canvas(modifier = Modifier.size(size.dp)) {
            drawCircle(
                color = color.copy(alpha = 0.05f),
                style = Stroke(width = 5.dp.toPx())
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = (score.toFloat() / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = score.toString(),
            color = TextPrimary,
            fontSize = (size / 3).sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun TrustStatusBadge(score: Int) {
    val (text, color) = when {
        score >= 76 -> "Safe" to SuccessSafeGreen
        score >= 51 -> "Regular" to TrustBlue
        score >= 26 -> "Suspicious" to WarningAmber
        else -> "High Risk" to ErrorSoftRed
    }

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).background(color, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(
                text.uppercase(),
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun RiskScoreSlider(score: Int) {
    val color = when {
        score >= 76 -> SuccessSafeGreen
        score >= 51 -> TrustBlue
        score >= 26 -> WarningAmber
        else -> ErrorSoftRed
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("SURVEILLANCE RATING", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Text("$score / 100", color = color, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(BorderLight.copy(alpha = 0.5f), CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(score / 100f)
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.7f))), CircleShape)
            )
        }
    }
}
