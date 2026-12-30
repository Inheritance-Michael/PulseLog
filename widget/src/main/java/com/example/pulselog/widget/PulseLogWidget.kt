package com.example.pulselog.widget

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.pulselog.core.domain.usecase.WidgetState
import com.example.pulselog.core.model.habit.HabitWithProgress
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

private val WidgetBg = Color(0xFF0B1115)
private val InnerCardBg = Color(0xFF151F26)
private val DividerColor = Color(0xFF233037)
private val PillBg = Color(0xFF19242C)
private val Mint = Color(0xFF9CF0D6)
private val DarkInk = Color(0xFF052B22)
private val TextPrimary = Color(0xFFF0F5F4)
private val TextMuted = Color(0xFF8FA2A9)
private val TrackDark = Color(0xFF28353E)
private val CheckOffBg = Color(0xFF2C3B45)

class PulseLogWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(SMALL_SIZE, WIDE_SIZE),
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java,
        )
        val state = runCatching { entryPoint.getWidgetState()() }.getOrNull()

        provideContent {
            GlanceTheme {
                WidgetRoot(context = context, state = state)
            }
        }
    }

    @Composable
    private fun WidgetRoot(context: Context, state: WidgetState?) {
        val size = LocalSize.current
        val isWide = size.width >= WIDE_SIZE.width
        val launchIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(context.packageName, "com.example.pulselog.MainActivity")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(WidgetBg)
                .cornerRadius(20.dp)
                .padding(12.dp)
                .clickable(actionStartActivity(launchIntent)),
        ) {
            when {
                state == null -> {
                    Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = context.getString(R.string.widget_title),
                            style = TextStyle(color = ColorProvider(Mint), fontSize = 14.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                }
                !state.hasAnyWidgetHabits -> {
                    Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = context.getString(R.string.widget_empty),
                            style = TextStyle(color = ColorProvider(TextMuted), fontSize = 12.sp),
                        )
                    }
                }
                isWide -> WideWidget(context, state)
                else -> CompactWidget(context, state)
            }
        }
    }

    /** Matches Image 1: 2x2 dark card with flame pill, ring bitmap, and next habit card. */
    @Composable
    private fun CompactWidget(context: Context, state: WidgetState) {
        val remaining = (state.summary.total - state.summary.done).coerceAtLeast(0)
        val pct = state.summary.percent
        val ringBitmap = drawProgressRing(pct)

        Column(modifier = GlanceModifier.fillMaxSize()) {
            // Top row: streak pill + done ratio
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = GlanceModifier
                        .background(PillBg)
                        .cornerRadius(12.dp)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.widget_flame),
                        contentDescription = null,
                        modifier = GlanceModifier.size(12.dp),
                        colorFilter = ColorFilter.tint(ColorProvider(Mint)),
                    )
                    Spacer(GlanceModifier.width(3.dp))
                    Text(
                        text = "${state.streakDays}d",
                        style = TextStyle(color = ColorProvider(Mint), fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    )
                }
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    text = "${state.summary.done}/${state.summary.total} done",
                    style = TextStyle(color = ColorProvider(TextMuted), fontSize = 11.sp),
                )
            }

            Spacer(GlanceModifier.height(10.dp))

            // Ring + remaining summary
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    provider = ImageProvider(ringBitmap),
                    contentDescription = "$pct%",
                    modifier = GlanceModifier.size(46.dp),
                )
                Spacer(GlanceModifier.width(10.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = if (remaining == 0) context.getString(R.string.widget_all_done)
                        else "$remaining ${if (remaining == 1) "habit" else "habits"} left",
                        style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    Text(
                        text = "Today • PulseLog",
                        style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp),
                        maxLines = 1,
                    )
                }
            }

            Spacer(GlanceModifier.defaultWeight())

            val nextHabit = state.habits.firstOrNull { !it.isCompleted } ?: state.habits.firstOrNull()
            if (nextHabit != null) {
                WidgetHabitCard(context = context, item = nextHabit, showStreak = false)
            }
        }
    }

    /** Matches Image 2: 4x2 two-column dark card with summary column + up to 3 habit cards. */
    @Composable
    private fun WideWidget(context: Context, state: WidgetState) {
        val barBitmap = drawProgressBar(state.summary.percent)

        Row(
            modifier = GlanceModifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left summary column
            Column(
                modifier = GlanceModifier
                    .width(108.dp)
                    .fillMaxHeight()
                    .padding(end = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Today",
                        style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    )
                    Spacer(GlanceModifier.width(5.dp))
                    Row(
                        modifier = GlanceModifier
                            .background(PillBg)
                            .cornerRadius(10.dp)
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.widget_flame),
                            contentDescription = null,
                            modifier = GlanceModifier.size(10.dp),
                            colorFilter = ColorFilter.tint(ColorProvider(Mint)),
                        )
                        Spacer(GlanceModifier.width(2.dp))
                        Text(
                            text = "${state.streakDays}d",
                            style = TextStyle(color = ColorProvider(Mint), fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                }
                if (state.dateLabel.isNotEmpty()) {
                    Text(
                        text = state.dateLabel,
                        style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp),
                    )
                }

                Spacer(GlanceModifier.defaultWeight())

                Text(
                    text = "${state.summary.percent}%",
                    style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 24.sp, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${state.summary.done} of ${state.summary.total} habits",
                    style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp),
                )
                Spacer(GlanceModifier.height(4.dp))
                Image(
                    provider = ImageProvider(barBitmap),
                    contentDescription = null,
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(5.dp),
                )

                Spacer(GlanceModifier.defaultWeight())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        provider = ImageProvider(R.drawable.widget_lock),
                        contentDescription = null,
                        modifier = GlanceModifier.size(10.dp),
                        colorFilter = ColorFilter.tint(ColorProvider(Mint)),
                    )
                    Spacer(GlanceModifier.width(4.dp))
                    Text(
                        text = context.getString(R.string.widget_title),
                        style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp),
                    )
                }
            }

            // Vertical divider
            Box(
                modifier = GlanceModifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(DividerColor),
            ) {}

            Spacer(GlanceModifier.width(10.dp))

            // Right habit cards (up to 3)
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.habits.take(3).forEachIndexed { idx, item ->
                    if (idx > 0) Spacer(GlanceModifier.height(5.dp))
                    WidgetHabitCard(context = context, item = item, showStreak = true)
                }
            }
        }
    }

    @Composable
    private fun WidgetHabitCard(context: Context, item: HabitWithProgress, showStreak: Boolean) {
        val unit = item.habit.goal.unit
        val progressText = buildString {
            if (unit.isNotBlank()) append("${item.progress}/${item.habit.goal.target} $unit")
            else if (item.habit.goal.target > 1) append("${item.progress}/${item.habit.goal.target}")
            if (showStreak && item.streak.current > 0) {
                if (isNotEmpty()) append(" • ")
                append("${item.streak.current}d")
            }
        }

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(InnerCardBg)
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(8.dp)
                    .cornerRadius(4.dp)
                    .background(Color(item.habit.accentColor)),
            ) {}
            Spacer(GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = item.habit.title,
                    maxLines = 1,
                    style = TextStyle(
                        color = ColorProvider(if (item.isCompleted) TextMuted else TextPrimary),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                )
                if (progressText.isNotEmpty()) {
                    Text(
                        text = progressText,
                        maxLines = 1,
                        style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp),
                    )
                }
            }
            Spacer(GlanceModifier.width(6.dp))
            Box(
                modifier = GlanceModifier
                    .size(26.dp)
                    .cornerRadius(13.dp)
                    .background(if (item.isCompleted) Mint else CheckOffBg)
                    .clickable(
                        actionRunCallback<ToggleHabitAction>(
                            actionParametersOf(HABIT_ID_KEY to item.habit.id),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.widget_check),
                    contentDescription = context.getString(R.string.widget_complete_habit_cd, item.habit.title),
                    modifier = GlanceModifier.size(14.dp),
                    colorFilter = ColorFilter.tint(ColorProvider(if (item.isCompleted) DarkInk else TextMuted)),
                )
            }
        }
    }

    private fun drawProgressRing(percent: Int): Bitmap {
        val size = 160
        val stroke = 16f
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(stroke, stroke, size - stroke, size - stroke)

        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF28353E.toInt()
            style = Paint.Style.STROKE
            strokeWidth = stroke
        }
        canvas.drawArc(rect, 0f, 360f, false, track)

        val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9CF0D6.toInt()
            style = Paint.Style.STROKE
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
        }
        val sweep = (percent.coerceIn(0, 100) / 100f) * 360f
        if (sweep > 0f) canvas.drawArc(rect, -90f, sweep, false, arc)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF0F5F4.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 40f
            isFakeBoldText = true
        }
        val baseline = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText("$percent%", size / 2f, baseline, textPaint)
        return bmp
    }

    private fun drawProgressBar(percent: Int): Bitmap {
        val w = 240
        val h = 14
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val r = h / 2f
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF28353E.toInt() }
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), r, r, track)
        val fillW = (w * (percent.coerceIn(0, 100) / 100f)).coerceAtLeast(if (percent > 0) h.toFloat() else 0f)
        if (fillW > 0f) {
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF9CF0D6.toInt() }
            canvas.drawRoundRect(RectF(0f, 0f, fillW, h.toFloat()), r, r, fill)
        }
        return bmp
    }

    companion object {
        val SMALL_SIZE = DpSize(110.dp, 110.dp)
        val WIDE_SIZE = DpSize(250.dp, 110.dp)
        val HABIT_ID_KEY = ActionParameters.Key<String>("habit_id")
    }
}

class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        val habitId = parameters[PulseLogWidget.HABIT_ID_KEY] ?: return
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java,
        )
        entryPoint.toggleHabit()(habitId, LocalDate.now())
        PulseLogWidget().updateAll(context)
    }
}

class PulseLogWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PulseLogWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        PulseLogWidget().updateAll(context.applicationContext)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }
}
