package com.example.pulselog.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.pulselog.core.model.journal.MoodScore
import com.example.pulselog.core.ui.theme.PulseTheme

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

@Composable
fun MoodScore.accentColor(): Color = when (this) {
    MoodScore.VERY_LOW -> PulseTheme.tokens.moodVeryLow
    MoodScore.LOW -> PulseTheme.tokens.moodLow
    MoodScore.NEUTRAL -> PulseTheme.tokens.moodNeutral
    MoodScore.HIGH -> PulseTheme.tokens.moodHigh
    MoodScore.VERY_HIGH -> PulseTheme.tokens.moodVeryHigh
}
