package com.bytestreak.app.ui

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import com.bytestreak.app.widget.ByteWidgetReceiver
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.bytestreak.app.R
import com.bytestreak.app.data.ByteStatusStore
import com.bytestreak.app.data.practiceHeadline
import com.bytestreak.app.data.LeetCodeUsernameStore
import com.bytestreak.app.model.DailyChallengeStatus
import com.bytestreak.app.model.PracticePlan
import com.bytestreak.app.reminder.ReminderNotifier
import com.bytestreak.app.reminder.ReminderScheduler
import com.bytestreak.app.widget.refreshWidgets
import com.bytestreak.app.worker.RefreshScheduler
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

private val PurpleDeep = Color(0xFF17122B)
private val Violet = Color(0xFF7C4DFF)
private val RoundedFont = FontFamily(Typeface.create("sans-serif-rounded", Typeface.NORMAL))

@Composable
fun ByteStreakApp() {
    val context = LocalContext.current
    val store = remember { ByteStatusStore(context) }
    val usernameStore = remember { LeetCodeUsernameStore(context) }
    var username by remember { mutableStateOf(usernameStore.read()) }
    var status by remember { mutableStateOf(store.read()) }
    val scope = rememberCoroutineScope()
    var plan by remember { mutableStateOf(PracticePlan.read(context)) }
    var choosingPlan by rememberSaveable { mutableStateOf(false) }
    var pinRequested by rememberSaveable { mutableStateOf(false) }
    val target = plan.applyTo(status)
    if (choosingPlan) {
        PlanPicker(plan, onDismiss = { choosingPlan = false }) { selected ->
            selected.save(context)
            plan = selected
            choosingPlan = false
            scope.launch { refreshWidgets(context) }
        }
    }

    DisposableEffect(store) {
        val mainHandler = Handler(Looper.getMainLooper())
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            mainHandler.post { status = store.read() }
        }
        store.preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { store.preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    if (username.isBlank()) {
        UsernameSetupScreen(
            onContinue = { enteredUsername ->
                val normalized = enteredUsername.trim()
                usernameStore.save(normalized)
                store.resetForUsername(normalized)
                username = normalized
            },
        )
        return
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {}

    LaunchedEffect(username) {
        ReminderNotifier.createChannel(context)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        RefreshScheduler.schedulePeriodic(context)
        ReminderScheduler.schedule(context)
        refreshWidgets(context)
        if (status.isMock || System.currentTimeMillis() - status.checkedAtMillis > 60_000L) {
            RefreshScheduler.refreshNow(context)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(PurpleDeep, Color(0xFF0F0C1C)),
                ),
            )
            .statusBarsPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "DuoCode",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
            )
            Text(
                text = "力扣国服 · $username    切换账号",
                modifier = Modifier.clickable { username = "" },
                color = Color(0xFFBFB5D9),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        item {
            Text(
                text = "练习题单    ${plan.name}    ›  切换",
                modifier = Modifier.fillMaxWidth().clickable { choosingPlan = true }.padding(vertical = 6.dp),
                color = Color(0xFFD5C5FF),
                fontWeight = FontWeight.Bold,
            )
        }
        item {
            LiveStatusCard(
                status = target,
                onOpenChallenge = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target.challengeUrl)))
                },
                onRefresh = {
                    RefreshScheduler.refreshNow(context)
                },
            )
        }

        item {
            val manager = AppWidgetManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= 26 && manager.isRequestPinAppWidgetSupported) {
                Button(
                    onClick = {
                        pinRequested = true
                        try {
                            manager.requestPinAppWidget(
                                ComponentName(context, ByteWidgetReceiver::class.java), null, null,
                            )
                        } catch (_: IllegalStateException) {
                            // 部分桌面只支持从系统组件面板添加。
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Violet),
                ) { Text("添加到桌面") }
            }
            if (pinRequested || Build.VERSION.SDK_INT < 26 || !manager.isRequestPinAppWidgetSupported) {
                Text("没有弹窗？长按桌面空白处，在小组件中选择 DuoCode。", color = Color.White)
            }
        }

        item {
            Text(
                text = "表情会随北京时间和刷题进度自动变化。点击桌面组件即可原地刷新。",
                color = Color(0xFFBFB5D9),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun UsernameSetupScreen(onContinue: (String) -> Unit) {
    var username by rememberSaveable { mutableStateOf("") }
    val valid = LeetCodeUsernameStore.isValid(username)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(PurpleDeep, Color(0xFF0F0C1C)),
                ),
            )
            .statusBarsPadding()
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.byte_fresh),
                contentDescription = "Byte",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(210.dp),
            )
            Text(
                text = "欢迎使用 DuoCode",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                fontFamily = RoundedFont,
            )
            Text(
                text = "输入力扣国服个人主页 leetcode.cn/u/ 后面的 ID，无需密码。每天通过任意一题即可打卡。",
                color = Color(0xFFBFB5D9),
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("国服用户 ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Violet,
                    unfocusedBorderColor = Color(0xFF756A8D),
                    focusedLabelColor = Color(0xFFC8B7FF),
                    unfocusedLabelColor = Color(0xFFBFB5D9),
                    cursorColor = Color.White,
                ),
                supportingText = {
                    if (username.isNotBlank() && !valid) {
                        Text("请填写字母、数字、下划线或短横线。")
                    }
                },
                isError = username.isNotBlank() && !valid,
            )
            Button(
                onClick = { onContinue(username) },
                enabled = valid,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Violet),
            ) {
                Text("继续")
            }
        }
    }
}

@Composable
private fun LiveStatusCard(
    status: DailyChallengeStatus,
    onOpenChallenge: () -> Unit,
    onRefresh: () -> Unit,
) {
    val state = status.mascotState
    val foreground = Color(state.foregroundColor)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(state.backgroundColor)),
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(status.mascotState.drawableResource()),
                    contentDescription = status.mascotState.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(148.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = status.practiceHeadline(),
                        color = foreground,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = status.title,
                        color = foreground,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (status.difficulty.isNotBlank()) {
                        Text(
                            text = "#${status.questionId} · ${status.difficulty}",
                            color = foreground.copy(alpha = 0.72f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Metric("连续刷题", "${status.streak} 天", foreground)
                Metric(
                    "今日通过",
                    status.acceptedAtMillis?.let {
                        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(it))
                    } ?: "尚未通过",
                    foreground,
                )
                Metric(
                    "上次同步",
                    status.checkedAtMillis.takeIf { it > 0L }?.let {
                        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(it))
                    } ?: "—",
                    foreground,
                )
            }

            status.errorMessage?.let { message ->
                Spacer(Modifier.height(10.dp))
                Text(text = message, color = Color(0xFFFF8D8D), fontSize = 12.sp)
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onOpenChallenge,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Violet),
                ) {
                    Text(if (status.difficulty.isBlank()) "打开题单" else "每日一题")
                }
                Button(
                    onClick = onRefresh,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF42365E)),
                ) {
                    Text("刷新")
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = color, fontWeight = FontWeight.Bold)
        Text(text = label, color = color.copy(alpha = 0.66f), fontSize = 11.sp)
    }
}
