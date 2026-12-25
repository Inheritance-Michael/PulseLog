# PulseLog

> A local-first, privacy-first personal habit & micro-journal Android application built as an open-source showcase with modern Jetpack APIs.

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)

## About PulseLog

PulseLog keeps every habit, check-in, journal reflection, and backup 100% on the device: no accounts, no backend, and **no `android.permission.INTERNET`**. Cloud backup is disabled (`android:allowBackup="false"`, all domains excluded in `data_extraction_rules.xml` and `backup_rules.xml`).

## Key Features

- **Today Dashboard**: First-run starter blueprints (`Day 1: Clean slate`), week strip, completion & streak cards, category chips, quantity steppers, date picker, accessible up/down reorder mode, and configurable haptic feedback.
- **Habit Editor**: Live preview card, title/description counters, category/icon/accent pickers, cadence controls (Daily, Weekly target, Specific days), goal stepper + unit presets, reminder time picker with Android 13+ permission handling, widget visibility switch, and edit-mode archive/delete dialogs.
- **Micro-Journal**: 5-level mood selector (`V. Poor` to `Excellent`), live code-point counter (`JournalRules.MAX_CONTENT_LENGTH`), `#tag` search & mood filters, toggleable month calendar heatmap, edit, and delete confirmation.
- **Insights & Analytics**: Date range selector (`Last 7 days`, `30 days`, `Quarterly`, `All time`), Weekly Synthesis card with source badge & share action, Compose Canvas Consistency Matrix with accessibility summary, concentric adherence rings, and mood-to-habit correlation bars.
- **Jetpack Glance Home-Screen Widget**: Responsive 2x2 and 4x2 layouts with one-tap habit completion (`ActionCallback` + `WidgetRefresher`), plus automatic refresh on date/time/timezone changes and boot.
- **Archived Habits**: Search and category filtering, stats & 60-day completion trace, logs bottom sheet, restore, delete, per-habit/full CSV export, and database compaction.
- **Settings & Ownership**: Local storage stats, manual & scheduled daily SQLite snapshots via SAF (`WorkManager`), restore with validation and automatic restart, JSON/CSV/Markdown exports, appearance settings (theme, haptics, first day of week), and full local wipe.
- **Profile & Splash**: Material 3 baseline/dynamic theming with `core-splashscreen`, top bar with non-clickable `"Local"` shield badge, and `ProfileSheet` with 8 vector cartoon avatars.
- **Platform Scheduling**: Inexact `AlarmManager` habit reminders (`ReminderReceiver` with `"Mark done"` action) and `BootReceiver` rescheduling on boot, timezone change, and app update.

## Architecture & Multi-Module Structure

Clean Architecture with unidirectional data flow (MVVM) and Hilt dependency injection:

```text
PulseLog/
├── app/                  # Application shell, NavHost, Profile top bar, Archive, Settings, Platform adapters
├── core/
│   ├── model/            # Pure Kotlin domain models, rules, and calculators (zero Android deps)
│   ├── domain/           # Pure Kotlin repository interfaces, use cases, exporters, contracts
│   ├── database/         # Room DB (baseline schema v1), DAOs, DataStore prefs, backup/export impls
│   ├── ai/               # AI insight generator scaffold (pending merge of feature/core-ai-genai)
│   └── ui/               # Material 3 default theme, PulseIcons, avatars, mood icons, shared components
├── feature/
│   ├── dashboard/        # Today screen & Habit Editor
│   ├── journal/          # Micro-journal composer, feed, search, heatmap
│   └── insights/         # Analytics dashboard, Canvas charts, weekly synthesis
└── widget/               # Jetpack Glance home-screen widget (2x2 & 4x2)
```

## Notes

- See [`docs/DECISIONS.md`](docs/DECISIONS.md) for judgment calls and repo-vs-doc resolutions (including offline cache version alignments and the unmerged `origin/feature/core-ai-genai` branch).
- `ktlint` and `detekt` Gradle plugins are not yet configured in the repository.
