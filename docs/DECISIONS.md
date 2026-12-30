# PulseLog Decisions Log

One-line record of judgment calls and repo-vs-doc resolutions made during the UI, widget, and platform build.

- **Stitch mockups**: `https://stitch.google.com/projects/4003562436348226334` showed a Stitch Terms of Service modal after sign-in, so layout follows the Agent Brief, Reference A/B, and PRD until the modal is dismissed; Material 3 defaults are used per Brief section 3.
- **Package typo preserved**: Kept `com.example.pulselog.core.model.perferences` to match the existing repository contract instead of breaking callers.
- **Use case naming preserved**: Kept existing repository names without the `UseCase` suffix (`ObserveToday`, `ToggleHabit`, `LogHabit`, `SaveHabit`, `ArchiveHabit`, `RestoreHabit`, `DeleteHabit`, `ObserveArchivedHabits`, `AdoptBlueprint`, `ObserveDashboardHeader`, `ObserveWeekStrip`, `ObserveLatestInsight`, `SaveJournal`, `ObserveInsight`, `GenerateWeeklyInsight`, `RescheduleReminders`, `ShouldRemind`, `CreateSnapshot`, `UpdateAutoSnapshot`, `WipeAllData`, `Export`).
- **Domain contract package**: Placed `WidgetRefresher` (and `AiAvailability` if added) in `com.example.pulselog.core.domain.repository` alongside `ReminderScheduler`, `SnapshotScheduler`, and `InsightGenerator`.
- **WeeklyInsight field**: Used `summaryText` (existing `:core:model` field) instead of `summary`.
- **Dashboard components location**: Kept existing `WeekStrip`, `CompletionCard`, `StreakCard`, `ReflectionCard`, `CategoryChips`, `EmptyHabits`, and `HabitCard` in `:core:ui/component` rather than duplicating them in `:feature:dashboard`.
- **AI branch divergence**: `origin/feature/core-ai-genai` is not merged into `feature-ui` and the current `:core:ai` scaffold targets an outdated `WeeklyInsight`/`InsightGenerator` signature; bound a local deterministic fallback `InsightGenerator` in `:app/platform` so `GenerateWeeklyInsight` resolves and works offline without merging an unrelated branch.
- **String resource name**: Kept existing `nav_insight` string resource name where already referenced (added `nav_insights` only if missing; kept clean without duplicates).
- **Build tooling**: `ktlint` and `detekt` Gradle plugins are not currently configured in this repository; noted in Step 0 and will verify/configure or document cleanly without breaking the existing build.
- **Gradle runtime**: Running `gradlew.bat` directly fails under default Java 20 on `PATH`; Android Studio's bundled JBR (`java.exe -jar gradle\wrapper\gradle-wrapper.jar`) runs Gradle 9.9.1 cleanly.
- **Gitignore**: Changed `/build` to `build/` so submodule build outputs are not left untracked.
- **HabitEditor / Archive / Settings navigation**: Without adding extra Gradle modules (per Brief section 2), placed `HabitEditorRoute` inside `:feature:dashboard`, and `ArchiveRoute` + `SettingsRoute` inside `:app` (or `:feature:dashboard`? Placed in `:app` under `ui/archive` and `ui/settings` so features stay isolated and no new modules are added).
- **Theme**: Removed legacy custom colors/typography from `:core:ui/theme` and unused `:app/ui/theme` scaffold in favor of Material 3 dynamic/baseline defaults.
- **SaveJournal clock**: Fixed `LocalDate.now()` to `LocalDate.now(clock)` in `SaveJournal.kt` to obey the injected-Clock rule.
- **Privacy backup rules**: Set `android:allowBackup="false"` and excluded all domains in `data_extraction_rules.xml` and `backup_rules.xml`; never added `android.permission.INTERNET`.
- **compileSdk 37.1**: Bumped `compileSdk` from `37.0` to `37.1` (`release(37) { minorApiLevel = 1 }`) because `composeBom = 2026.11.01` (`androidx.compose.*:1.13.0`) requires API 37.1 metadata; kept `targetSdk = 37`.
- **:feature:insights dependency fix**: Removed `project(":core:ai")` from `:feature:insights` and added `project(":core:domain")` to obey Brief section 2; updated `:core:ai` scaffold constructors so `:core:ai` stays compilable.
- **Room schema baseline**: `PulseLogDatabase` had `version = 1`, `DB_VERSION = 2`, `AutoMigration(1 -> 2)`, and no committed `1.json`; reset `DB_VERSION = 1` with `version = DB_VERSION` and no auto-migration so KSP exports a clean `1.json` baseline (matching commit `f69f235` on the AI branch).
- **JournalUiState restored**: Uncommented `JournalUiState` in `:feature:journal` so Step 0 compiles (will be expanded in Step 4).
- **JournalRules max length**: Repo defines `JournalRules.MAX_CONTENT_LENGTH = 240` (docs say 280); Journal composer uses `JournalRules.MAX_CONTENT_LENGTH` dynamically so validation and counter always match the domain contract.
- **Glance Material 3 artifact**: `androidx.glance:glance-material3:1.2.0` is not cached locally and the environment is offline; used `GlanceTheme` directly from cached `glance-appwidget:1.2.0`.
- **WorkManager offline**: Used cached `androidx.work:work-runtime-ktx:2.7.1` with `CoroutineWorker` + Hilt `@EntryPoint` instead of downloading `hilt-work`.
- **Offline lifecycle-service alignment**: Forced `androidx.lifecycle:lifecycle-service:2.10.0` in `:app` (cached locally; `2.11.1` wasn't downloaded while offline).
- **StorageStats field name**: Used existing repo property `sizeByte` (singular) instead of `sizeBytes`.
- **AiAvailability status row**: Skipped hardware status row in Settings per Reference B ("Skip the status row if it cannot be done quickly") while `origin/feature/core-ai-genai` remains unmerged.
- **Offline startup-runtime alignment**: Forced `androidx.startup:startup-runtime:1.1.1` in `:app` (cached offline; `work-runtime-ktx:2.7.1` requested `1.0.0`).
- **Merged manifest privacy check**: Confirmed `android.permission.INTERNET` is absent and `android:allowBackup="false"` is set. WorkManager transitively adds `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, and `FOREGROUND_SERVICE`.
- **README refreshed**: Updated `README.md` with Apache-2.0 badge, `:core:domain`, implemented screens, widget, platform adapters, and `docs/DECISIONS.md` pointer.
- **Visual redesign override**: Switched `PulseLogTheme` from Material 3 dynamic wallpaper colors to the exact dark-teal/mint palette (with a matching light theme) from the 9 uploaded mockups per the user's explicit request.
- **Honest UI preserved**: Removed/omitted mockup claims that aren't true in code (SQLCipher encryption, Room v2.4/v4, Android 15 integration label, PRD v2.4 label, Clear Compose Canvas Cache button).
- **core:ai merged**: Brought `engine/`, `insight/`, `functions/PulseLogActions.kt`, and `app/di/AiModule.kt` from `origin/feature/core-ai-genai`, replaced temporary `RuleBasedInsightGenerator`, and added `AiAvailability` / `OnDeviceAiStatus` in `:core:domain` so Insights and Settings show live AICore status.
- **AppFunctions compiler deferred**: `androidx.appfunctions:appfunctions-compiler:1.0.0` is not cached offline; `PulseLogActions` is merged and ready once online sync fetches the compiler plugin.
- **Widget rings/bars**: Rendered crisp progress ring (2x2) and bar (4x2) bitmaps via `android.graphics.Canvas` inside `PulseLogWidget`, with `ToggleHabitAction` for one-tap toggling directly on the home screen.
- **Strip transitive INTERNET permission**: Added `tools:node="remove"` for `android.permission.INTERNET` in `app/src/main/AndroidManifest.xml` because `com.google.mlkit:genai-prompt` merged it transitively; AICore handles model downloads out-of-process. Verified absent from merged manifest.
