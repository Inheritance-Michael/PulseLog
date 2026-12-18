package com.example.pulselog.core.ui

import androidx.annotation.DrawableRes
import com.example.pulselog.core.model.journal.MoodScore

@DrawableRes
fun MoodScore.iconRes(): Int = when (this) {
    MoodScore.VERY_LOW -> R.drawable.ic_mood_very_low
    MoodScore.LOW -> R.drawable.ic_mood_low
    MoodScore.NEUTRAL -> R.drawable.ic_mood_neutral
    MoodScore.HIGH -> R.drawable.ic_mood_high
    MoodScore.VERY_HIGH -> R.drawable.ic_mood_very_high
}

fun MoodScore.label(): String = when (this) {
    MoodScore.VERY_LOW -> "V. Poor"
    MoodScore.LOW -> "Poor"
    MoodScore.NEUTRAL -> "Neutral"
    MoodScore.HIGH -> "Good"
    MoodScore.VERY_HIGH -> "Excellent"
}
