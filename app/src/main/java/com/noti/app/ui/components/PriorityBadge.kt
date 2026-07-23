package com.noti.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.noti.app.domain.model.Priority

@Composable
fun PriorityBadge(priority: Priority, modifier: Modifier = Modifier) {
    if (priority == Priority.NONE) return
    Surface(
        modifier = modifier,
        color = priority.badgeColor(),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = priority.name,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}

fun Priority.badgeColor() = when (this) {
    Priority.CRITICAL -> Color(0xFFD32F2F)
    Priority.HIGH -> Color(0xFFF57C00)
    Priority.MEDIUM -> Color(0xFFF9A825)
    Priority.LOW -> Color(0xFF388E3C)
    Priority.NONE -> Color.Transparent
}