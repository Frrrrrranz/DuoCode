package com.bytestreak.app.widget

internal fun hasFiveDayStreak(recentDays: String) = recentDays == "11111"

internal data class ExpandedLayout(val header: Float, val prompt: Float, val calendar: Float, val picture: Float)

internal fun expandedLayout(width: Float, height: Float, showPrompt: Boolean = false): ExpandedLayout? {
    if (width < 230f || height < 230f || width >= height * 1.25f) return null
    val header = (height * 0.21f).coerceIn(56f, 82f)
    val prompt = if (showPrompt) (height * 0.085f).coerceIn(24f, 34f) else 0f
    val calendar = (height * 0.19f).coerceIn(52f, 78f)
    // 组件版角色图上方约五分之一透明，日期条可使用这部分留白。
    val picture = minOf(width, height * 0.78f, (height - header - prompt - calendar) / 0.8f)
    return ExpandedLayout(header, prompt, calendar, picture)
}
