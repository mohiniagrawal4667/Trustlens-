package com.trustlens.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.trustlens.ui.theme.*

// This file contains legacy components. 
// They are updated to use the new color palette to prevent build errors.

@Composable
fun TrustGaugeLegacy(
    score: Int,
    modifier: Modifier = Modifier,
    size: Int = 55
) {
    val gradient = when {
        score >= 76 -> GreenGradient
        score >= 51 -> BlueGradient
        score >= 26 -> AmberGradient
        else -> RedGradient
    }

    Box(contentAlignment = Alignment.Center, modifier = modifier.size(size.dp)) {
        Canvas(modifier = Modifier.size(size.dp)) {
            drawCircle(
                color = TextSecondary.copy(alpha = 0.1f),
                style = Stroke(width = 6.dp.toPx())
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = gradient + gradient.first(),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = (score.toFloat() / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Text(
            text = score.toString(),
            color = TextPrimary,
            fontSize = (size / 2.5).sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun NeuralStatusBadgeLegacy() {
    Box(
        modifier = Modifier
            .background(
                color = TrustBlue.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(TrustBlue, CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "SECURE",
                color = TrustBlue,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
        }
    }
}
