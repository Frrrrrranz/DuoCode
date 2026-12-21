package com.bytestreak.app.model

enum class ByteState(
    val label: String,
    val message: String,
    val widgetHeadline: String,
    val backgroundColor: Long,
    val foregroundColor: Long,
    val accentColor: Long,
    val showsWidgetPrompt: Boolean = true,
) {
    FRESH(
        "清晨", "新题已上线", "今天来一题吧",
        0xFFDAED00, 0xFF799F0D, 0xFF799F0D,
    ),
    WAITING(
        "等待", "等你开始刷题", "今天刷题了吗",
        0xFFCC81E3, 0xFFFAD2FF, 0xFFFAD2FF,
    ),
    REMINDING(
        "提醒", "今天还没通过题目", "该刷题啦",
        0xFF9F47AD, 0xFFFCA1FF, 0xFFFCA1FF,
    ),
    CONCERNED(
        "惦记", "时间在走哦", "别忘了刷题",
        0xFF7752C5, 0xFFC5ACFF, 0xFFC5ACFF,
    ),
    URGENT(
        "着急", "连续记录等你守住", "还在等你做题…",
        0xFFAE4B00, 0xFFFFA047, 0xFFFFA047,
    ),
    PANIC(
        "焦急", "今天快结束了", "快到零点啦！",
        0xFFC1185B, 0xFFFFB1D7, 0xFFFFB1D7,
    ),
    SUCCESS(
        "完成", "今天已通过", "今天搞定啦！",
        0xFFE5FFE0, 0xFF202F36, 0xFFFF9600,
    ),
    PROUD(
        "得意", "连续记录又多一天", "今天也过啦！",
        0xFFDAECFF, 0xFF202F36, 0xFFFF9600,
    ),
    MILESTONE(
        "里程碑", "达成连续刷题目标", "新里程碑！",
        0xFFFFF3FF, 0xFF202F36, 0xFFFF9600,
    ),
    BROKEN_STREAK(
        "再来", "重新出发", "昨天没做，今天加油",
        0xFF3975AE, 0xFFBCD6FF, 0xFFBCD6FF,
    ),
    CHECKING(
        "同步中", "正在查询力扣", "正在同步…",
        0xFF005A39, 0xFF8CCEB7, 0xFF8CCEB7,
    ),
    OFFLINE(
        "离线", "暂时无法同步", "点此检查同步",
        0xFF402056, 0xFFC98DF5, 0xFFC98DF5,
    ),
}
