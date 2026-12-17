package com.example.shopvisit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shopvisit.data.model.VisitOutcome

@Composable
fun OutcomeChip(
    outcome: VisitOutcome,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, symbol) = when (outcome) {
        VisitOutcome.SALE -> Triple(
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32),
            "✓"
        )
        VisitOutcome.FOLLOW_UP -> Triple(
            Color(0xFFFFF8E1),
            Color(0xFFF57F17),
            "⏱"
        )
        VisitOutcome.NO_SALE -> Triple(
            Color(0xFFFBE9E7),
            Color(0xFFD84315),
            "✕"
        )
        VisitOutcome.CLOSED -> Triple(
            Color(0xFFF3E5F5),
            Color(0xFF7B1FA2),
            "🔒"
        )
    }

    Box(
        modifier = modifier
            .background(color = bgColor, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = symbol,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = outcome.displayName,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
