package com.example.pulselog.core.model.habit

import com.example.pulselog.core.model.common.AccentTone

object HabitBlueprints {
    val all = listOf(
        HabitBlueprint("Hydration Baseline", "Drink 5 glasses of water through the day", HabitCategory.HEALTH,
            HabitGlyph.WATER, AccentTone.SKY, Frequency.Daily,
            Goal(5, "glasses")
        ),
        HabitBlueprint("Morning Mobility", "Full-body stretch before picking up your phone", HabitCategory.HEALTH,
            HabitGlyph.YOGA, AccentTone.MINT, Frequency.Daily, Goal(10, "mins")),
        HabitBlueprint("Deep Work Sprint", "Zero notifications, single focus", HabitCategory.PRODUCTIVITY,
            HabitGlyph.FOCUS, AccentTone.AMBER, Frequency.Daily, Goal(45, "mins")),
        HabitBlueprint("Wind-Down Read", "Physical book or paper-white reader", HabitCategory.MINDFULNESS,
            HabitGlyph.BOOK, AccentTone.PEACH, Frequency.Daily, Goal(15, "pages")),
        HabitBlueprint("Micro-Journal", "Reflect on one win and one lesson", HabitCategory.MINDFULNESS,
            HabitGlyph.JOURNAL, AccentTone.CORAL, Frequency.Daily, Goal(1, "entry")),
    )
}