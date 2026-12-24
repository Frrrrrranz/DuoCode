package com.bytestreak.app.widget

import android.content.Context
import android.content.Intent
import java.util.Calendar
import java.util.TimeZone
import androidx.glance.ColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.currentState
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.action.clickable
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.action.actionRunCallback
import com.bytestreak.app.MainActivity
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.data.practiceHeadline
import com.bytestreak.app.data.LeetCodeUsernameStore
import com.bytestreak.app.R
import com.bytestreak.app.model.ByteState
import com.bytestreak.app.model.DailyChallengeStatus
import androidx.glance.layout.Spacer
import com.bytestreak.app.ui.backgroundDrawableResource
import com.bytestreak.app.ui.widgetDrawableResource

private val revision = longPreferencesKey("duocode_revision")

// 业务状态存在普通偏好设置中。显式改变 Glance 状态，避免活跃会话复用旧画面。
suspend fun refreshWidgets(context: Context) {
    val widget = ByteWidget()
    for (id in GlanceAppWidgetManager(context).getGlanceIds(ByteWidget::class.java)) {
        updateAppWidgetState(context, id) { prefs ->
            prefs[revision] = (prefs[revision] ?: 0L) + 1L
        }
        widget.update(context, id)
    }
}

class ByteWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            currentState(revision)
            val setup = LeetCodeUsernameStore(context).read().isBlank()
            val status = ByteStatusStore(context).read()
            PracticeTile(status, setup, Intent(context, MainActivity::class.java))
        }
    }
}

@androidx.compose.runtime.Composable
private fun PracticeTile(status: DailyChallengeStatus, setup: Boolean, open: Intent) {
    val size = LocalSize.current
    val state = status.mascotState
    val wide = size.width >= 200.dp && size.width >= size.height * 1.25f
    val short = size.height < 96.dp
    val background = if (setup) R.drawable.widget_bg_setup else state.backgroundDrawableResource()
    val artwork = if (setup) R.drawable.byte_widget_setup else state.widgetDrawableResource()
    val darkText = setup || state in setOf(ByteState.FRESH, ByteState.WAITING,
        ByteState.SUCCESS, ByteState.PROUD, ByteState.MILESTONE)
    val ink = ColorProvider(if (darkText) Color(0xFF26183E) else Color.White)
    val ready = !setup && status.checkedAtMillis > 0L && status.errorMessage == null
    val roomy = wide && size.height >= 122.dp && size.width >= 255.dp
    val calendarVisible = roomy && ready && status.recentDays.length == 5
    val large = roomy && size.height >= 145.dp && size.width >= 290.dp
    val expanded = if (ready) expandedLayout(size.width.value, size.height.value, showPrompt = !status.completed) else null
    val pictureWidth = expanded?.picture?.dp ?: if (wide) minOf(size.height * 1.1f, size.width * 0.45f)
        else minOf(size.width, size.height * 0.78f)
    val pictureHeight = minOf(size.height, pictureWidth)
    Box(
        modifier = GlanceModifier.fillMaxSize()
            .background(ImageProvider(background), ContentScale.FillBounds, null)
            .clickable(if (setup) actionStartActivity(open) else actionRunCallback<RefreshWidgetAction>()),
        contentAlignment = if (wide) Alignment.BottomEnd else Alignment.BottomCenter,
    ) {
        if (wide || !short) {
            Image(
                provider = ImageProvider(artwork),
                contentDescription = if (setup) "设置 DuoCode" else state.label,
                contentScale = ContentScale.Fit,
                modifier = GlanceModifier.width(pictureWidth).height(pictureHeight),
            )
        }
        if (expanded != null) {
            ExpandedStats(status, expanded, ink, darkText)
            return@Box
        }
        Column(
            modifier = GlanceModifier.fillMaxSize().padding(
                start = if (wide) 16.dp else 4.dp,
                end = if (wide) pictureWidth else 4.dp,
                top = when {
                    calendarVisible && large -> 13.dp
                    calendarVisible || (!wide && !short) -> 7.dp
                    else -> 0.dp
                },
                bottom = if (calendarVisible) (if (large) 12.dp else 7.dp) else 0.dp,
            ),
            horizontalAlignment = if (wide) Alignment.Horizontal.Start else Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = if (wide || short) Alignment.Vertical.CenterVertically else Alignment.Vertical.Top,
        ) {
            if (!ready) {
                Text(
                    text = if (setup) "DuoCode" else if (status.errorMessage != null) "同步失败" else "正在同步…",
                    style = TextStyle(color = ink, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                )
                if (setup || status.errorMessage != null) {
                    Text(
                        text = "设置账号  ›",
                        modifier = GlanceModifier.clickable(actionStartActivity(open)).padding(vertical = 5.dp),
                        style = TextStyle(color = ink, fontSize = 13.sp),
                    )
                }
                return@Column
            }
            Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                val icon = when {
                    large -> 41.dp
                    roomy -> 30.dp
                    else -> 19.dp
                }
                val headline = when {
                    large && status.streak < 100 -> 38.sp
                    large && status.streak < 1000 -> 34.sp
                    roomy -> 26.sp
                    else -> 16.sp
                }
                if (status.completed) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_streak_flame),
                        contentDescription = "连胜",
                        colorFilter = ColorFilter.tint(ColorProvider(Color(0xFFEF7214))),
                        modifier = GlanceModifier.width(icon).height(icon),
                    )
                } else {
                    Text(
                        text = "❄",
                        style = TextStyle(color = ink, fontSize = headline),
                    )
                }
                Text(
                    text = "${status.streak} 天",
                    style = TextStyle(color = ink, fontWeight = FontWeight.Bold,
                        fontSize = headline),
                    maxLines = 1,
                )
            }
            Text(
                text = status.practiceHeadline(),
                modifier = GlanceModifier.padding(
                    start = if (roomy) 5.dp else 0.dp,
                    top = if (large) 5.dp else 0.dp,
                ),
                style = TextStyle(color = ink, fontSize = if (roomy) 15.sp else 11.sp),
                maxLines = 1,
            )
            if (calendarVisible) {
                Spacer(GlanceModifier.defaultWeight())
                RecentDays(status, ink, darkText)
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun ExpandedStats(
    status: DailyChallengeStatus,
    layout: ExpandedLayout,
    ink: ColorProvider,
    darkText: Boolean,
) {
    val width = LocalSize.current.width
    val compact = width < 290.dp
    val inset = if (compact) 12.dp else 20.dp
    val icon = if (compact) 36.dp else 48.dp
    val font = when {
        compact && status.streak >= 100 -> 22.sp
        compact || status.streak >= 1000 -> 27.sp
        status.streak >= 100 -> 33.sp
        else -> 39.sp
    }
    Column(
        modifier = GlanceModifier.fillMaxSize(),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth().height(layout.header.dp)
                .padding(start = inset - 5.dp, end = inset, top = 9.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_streak_flame),
                contentDescription = "连胜",
                colorFilter = ColorFilter.tint(if (status.completed) ColorProvider(Color(0xFFEF7214)) else ink),
                modifier = GlanceModifier.width(icon).height(icon),
            )
            Text(
                text = "${status.streak} 天",
                style = TextStyle(color = ink, fontWeight = FontWeight.Bold, fontSize = font),
                maxLines = 1,
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = "今日 ${status.solvedToday} 题",
                style = TextStyle(color = ink, fontWeight = FontWeight.Medium,
                    fontSize = if (compact) 15.sp else 19.sp),
                maxLines = 1,
            )
        }
        if (layout.prompt > 0f) {
            Box(
                modifier = GlanceModifier.fillMaxWidth().height(layout.prompt.dp).padding(horizontal = inset),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = status.practiceHeadline(),
                    style = TextStyle(color = ink, fontSize = if (compact) 13.sp else 16.sp),
                    maxLines = 1,
                )
            }
        }
        if (status.recentDays.length == 5) {
            Box(
                modifier = GlanceModifier.fillMaxWidth().height(layout.calendar.dp),
                contentAlignment = Alignment.Center,
            ) {
                RecentDays(status, ink, darkText, expanded = true)
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun RecentDays(status: DailyChallengeStatus, ink: ColorProvider, darkText: Boolean, expanded: Boolean = false) {
    val day = Calendar.getInstance(TimeZone.getTimeZone("Asia/Shanghai")).apply {
        timeInMillis = status.resetAtMillis
    }.get(Calendar.DAY_OF_WEEK) - 1
    val width = if (expanded) minOf(72.dp, (LocalSize.current.width - 32.dp) / 5f)
        else minOf(31.dp, (LocalSize.current.width * 0.55f - 16.dp) / 5f)
    val dot = if (expanded) minOf(28.dp, width * 0.52f) else 19.dp
    val reward = hasFiveDayStreak(status.recentDays)
    val badge = if (reward) dot + (if (expanded) 6.dp else 3.dp) else dot
    val empty = if (darkText) R.drawable.practice_dot_muted else R.drawable.practice_dot_light
    val colors = checkedDayColors(status.completed, status.mascotState)
    val filled = ColorProvider(Color(colors.fill))
    val tick = ColorProvider(Color(colors.tick))
    Row {
        status.recentDays.forEachIndexed { index, value ->
            val done = value == '1'
            val label = "日一二三四五六"[(day + index + 3) % 7].toString()
            Column(
                modifier = GlanceModifier.width(width),
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            ) {
                Text(
                    text = label,
                    style = TextStyle(color = ink, fontSize = if (expanded) 12.sp else 10.sp, fontWeight = FontWeight.Medium),
                    modifier = GlanceModifier.padding(bottom = when {
                        reward && expanded -> 2.dp
                        reward -> 1.dp
                        expanded -> 5.dp
                        else -> 3.dp
                    }),
                )
                if (reward) {
                    Image(
                        provider = ImageProvider(R.drawable.streak_badge),
                        contentDescription = "五日连胜，已通过",
                        modifier = GlanceModifier.width(badge).height(badge),
                    )
                } else Box(modifier = GlanceModifier.width(dot).height(dot), contentAlignment = Alignment.Center) {
                    Image(
                        provider = ImageProvider(if (done) R.drawable.practice_dot else empty),
                        contentDescription = if (done) "已通过" else "暂无记录",
                        colorFilter = if (done) ColorFilter.tint(filled) else null,
                        modifier = GlanceModifier.fillMaxSize(),
                    )
                    if (done) Text("✓", style = TextStyle(color = tick, fontSize = if (expanded) 15.sp else 11.sp, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
