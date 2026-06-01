package com.streamvault.util

import android.content.Context
import android.widget.Toast
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Locale

fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Double.formatRating(): String = String.format(Locale.US, "%.1f", this)

fun String.parseRating(): Double = toDoubleOrNull() ?: 0.0

fun String.toGenreList(): List<String> = split(",").map { it.trim() }.filter { it.isNotEmpty() }

fun Long.formatTimeAgo(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> "${days}d ago"
        hours > 0 -> "${hours}h ago"
        minutes > 0 -> "${minutes}m ago"
        else -> "Just now"
    }
}

fun formatDuration(seconds: Double): String {
    val totalSeconds = seconds.toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, secs)
    }
}

fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Float = 1f,
    dashWidth: Float = 10f,
    gapWidth: Float = 10f,
    cornerRadius: Float = 0f
): Modifier = composed {
    drawBehind {
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(cornerRadius),
            style = Stroke(
                width = strokeWidth.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(dashWidth, gapWidth), 0f
                )
            )
        )
    }
}
