package com.example.kreedaprerana.utils

import androidx.compose.ui.graphics.Color
import com.example.kreedaprerana.ui.theme.OrangePrimary
import com.example.kreedaprerana.ui.theme.LightBlueAccent

data class Badge(val name: String, val color: Color)

object BadgeUtils {
    fun getBadgeFor100mSprint(timeInSeconds: Float): Badge {
        return when {
            timeInSeconds <= 0f -> Badge("Invalid", Color.Gray)
            timeInSeconds < 11.0f -> Badge("National Prospect", OrangePrimary)
            timeInSeconds < 12.0f -> Badge("State Level", LightBlueAccent)
            timeInSeconds < 13.0f -> Badge("District Ready", Color(0xFF10B981)) // Green
            else -> Badge("School Level", Color(0xFF64748B)) // Slate
        }
    }
    
    // For other events, we would add logic here
    fun getBadge(eventType: String, result: Float): Badge {
        return if (eventType.contains("100m", ignoreCase = true)) {
            getBadgeFor100mSprint(result)
        } else {
            // Default generic badge
            Badge("Participant", Color.Gray)
        }
    }
}
