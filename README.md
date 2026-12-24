<p align="center">
  <img src="https://cdn.jsdelivr.net/gh/Frrrrrranz/DuoCode@v1.7/app/src/main/res/drawable-nodpi/byte_fresh.png" width="132" alt="DuoCode Logo">
</p>

<h1 align="center">DuoCode</h1>

<p align="center">
  <img alt="Android" src="https://img.shields.io/badge/Android-163D32?style=flat-square&logo=android&logoColor=3DDC84">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack_Compose-2458B7?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="Glance" src="https://img.shields.io/badge/Glance-285A54?style=flat-square&logo=android&logoColor=white">
  <img alt="WorkManager" src="https://img.shields.io/badge/WorkManager-374151?style=flat-square&logo=android&logoColor=white">
  <img alt="Gradle" src="https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white">
</p>

DuoCode 是为 [力扣中国站](https://leetcode.cn/) 做的 Android 桌面小组件。你可以在电脑上刷题，拿起手机就能看到今天有没有打卡。

**每天通过任意一道题，就算打卡成功。** 还没做题时，吉祥物会从早到晚逐渐着急。通过后，提醒文案消失，桌面只留下开心的吉祥物、连胜天数、今日题数和最近五天的打卡记录。

## 桌面效果

**横版 · 4 × 2**　还没打卡时，吉祥物会随着时间越来越着急。今天通过第一题后，提醒语就换成今日题数。

<p align="center">
  <img src="docs/widget-previews/wide-concerned.png" width="48%" alt="傍晚还没打卡">
  <img src="docs/widget-previews/wide-panic.png" width="48%" alt="深夜还没打卡">
  <br>
  <img src="docs/widget-previews/wide-proud.png" width="48%" alt="今日通过一题，连胜四天">
  <img src="docs/widget-previews/wide-five.png" width="48%" alt="最近五天全部打卡">
</p>

**放大版**　左上角看连胜，右上角看今日题数。最近五天都打卡，日期条就会亮起五枚火红色对勾。

<p align="center">
  <img src="docs/widget-previews/large-urgent.png" width="32%" alt="晚上提醒">
  <img src="docs/widget-previews/large-proud.png" width="32%" alt="今日已打卡">
  <img src="docs/widget-previews/large-milestone.png" width="32%" alt="七天连胜里程碑">
</p>

两组效果图均使用示例数据在 Android 手机上渲染。

## 开始使用

1. 在 Android 7.0 或更高版本的手机上安装 [DuoCode](https://github.com/Frrrrrranz/DuoCode/releases/latest)。
2. 输入国服个人主页 `leetcode.cn/u/用户ID/` 中的用户 ID，无需密码。
3. 长按桌面空白处，选择 **DuoCode** 小组件。推荐使用 4 × 2 布局，长按可调整大小。

组件约每 30 分钟同步一次。刚提交完想看结果，**轻点组件即可原地刷新**。应用内可选择 Hot 100、面试经典 150、每日一题或自定义题单，选哪个都不影响打卡。

按北京时间统计，同一道题当天重复通过只计一次。DuoCode 读取国服公开的近期通过记录，在手机上累积历史。首次使用或长时间离线后，较早的记录可能不完整。

## 参考与致谢

感谢 [ByteStreak](https://github.com/arnav-goel05/leetcode_android_widget) 的原作者 [Arnav Goel](https://github.com/arnav-goel05)。

本项目沿用了 [ByteStreak 原版](https://github.com/arnav-goel05/leetcode_android_widget/tree/85544b3fc29f0e01c9c72a8eea8eb2c3bcee65a3) 的部分代码、桌面组件框架和吉祥物素材，并针对力扣国服改写了数据同步、打卡统计和桌面布局，加入了中文提醒与自选题单。

本项目与力扣官方无关。
