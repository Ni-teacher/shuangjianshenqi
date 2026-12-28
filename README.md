# 双键神器（DuoKey）· 双键翻页

[简体中文](README.md) · [English](README.en.md) · [设备兼容记录](docs/compatibility.md)

[![最新版本](https://img.shields.io/github/v/release/Ni-teacher/shuangjianshenqi?label=release&color=4865FC&labelColor=111C34)](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest)
[![下载量](https://img.shields.io/github/downloads/Ni-teacher/shuangjianshenqi/total?label=downloads&color=4865FC&labelColor=111C34)](https://github.com/Ni-teacher/shuangjianshenqi/releases)
[![Stars](https://img.shields.io/github/stars/Ni-teacher/shuangjianshenqi?label=stars&color=4865FC&labelColor=111C34)](https://github.com/Ni-teacher/shuangjianshenqi/stargazers)
[![License](https://img.shields.io/github/license/Ni-teacher/shuangjianshenqi?label=license&color=4865FC&labelColor=111C34)](LICENSE)
![Android 10+](https://img.shields.io/badge/Android-10%2B-4865FC?logo=android&logoColor=white&labelColor=111C34)

**双键蓝牙翻页器的 Android 配置工具：读小说时翻页，读长文时滚动，书签和目录也能绑到两颗实体键上。** 开源、无广告、不申请联网权限，配置全部保存在手机本地。

<img src="assets/social-preview.png" alt="双键神器（DuoKey）：开源、无广告、不申请联网权限；六套本地预设，支持单击、双击、三击、长按、截图选点、屏幕滑动与键盘组合键" width="100%">

> **⬇ [下载最新版 APK](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest)**  
> v3.2 · Android 10 及以上 · 约 57 KB · MIT 开源  
> [更新说明](https://github.com/Ni-teacher/shuangjianshenqi/releases/tag/v3.2) · [SHA256SUMS.txt 校验值](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest/download/SHA256SUMS.txt) · [使用手册](docs/guide.md)

> 小提示：v3.2 安装包在桌面显示的应用名是「双键翻页」，包名为 `local.pager.duo`；「双键神器（DuoKey）」是项目名。日常使用中文界面。

## 实机界面

<table>
<tr>
<td width="42%" align="center" valign="top">
<img src="assets/screenshots/01-key-settings.jpg" width="300" alt="双键翻页 v3.2 按键配置实机截图：左键识别为 iKeyMouse_KM Consumer Control · F7 / 65，单击绑定点击左侧，双击、三击、长按可分别设置"><br>
<sub><b>按键配置</b>：左键已学习为 iKeyMouse_KM Consumer Control · F7 / 65；单击、双击、三击、长按分别配置</sub>
</td>
<td width="58%" align="center" valign="top">
<img src="assets/screenshots/02-add-step.jpg" width="300" alt="双键翻页 v3.2 添加步骤实机截图：截图选点、截图滑动、键盘组合键、等待、指定位置点击、自定义滑动，上滑/下滑 25% 与 50%，点击左右侧与中央，以及音量、媒体控制、系统返回、回到桌面和屏蔽按键"><br>
<sub><b>添加步骤</b>：截图选点与滑动、25% / 50% 上下滚动、键盘组合键、媒体控制、系统返回与屏蔽按键</sub>
</td>
</tr>
</table>

*以上为 v3.2 在手机上的真实界面截图（1080 像素宽，未改界面内容）。实机按键识别记录见 [设备兼容记录](docs/compatibility.md)。*

## 为什么值得装一个

- **一套硬件，适配所有阅读方式。** 左右键可以分别配置**单击、双击、三击和长按**，每个键四种手势，一套预设最多 **8 个动作**，可保存 **6 套独立预设**并随时切换、改名——不需要把翻页器连回电脑改键。
- **不只是翻页。** 支持点击屏幕左右两侧、自定义滑动、25% / 50% 上下滚动、媒体控制、等待和多步骤循环；Android 13 及以上还能发送键盘快捷键（如 Ctrl + X），例如给右键三击绑上「点击书签」。
- **书签、目录、菜单也能一键直达。** 从阅读器截图里选中位置，绑定到双击或三击；旋转或隐藏工具栏后重新选一次即可。
- **把隐私留在本机。** 没有申请联网权限，没有账号、广告和统计；预设只存在手机里，截图选点只保存坐标。翻页器只需能发出两个不同的外接键盘按键（例如 F7 和 F8），不用刷固件。

## 五分钟翻完第一页

1. **检查设备。** 手机需运行 Android 10 或更高版本。翻页器两键应发出不同的普通键盘事件，例如 F7 和 F8。设置页中的「场景十」仅是某台设备的配置示例。若翻页器只会模拟触屏，可能需要先用厂商电脑工具切换模式。双键神器不写入设备固件。
2. **安装应用。** 在 [Releases](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest) 下载 `v3.2` 的 `DuoKey-3.2.apk`，用手机系统蓝牙连接翻页器；桌面上的应用名是「双键翻页」。已安装同签名旧版的用户可直接覆盖安装。
3. **学习两键。** 打开「双键翻页 → 按键配置」，选择「左键 → 学习按键」，在 15 秒内按一下左键。切换到「右键」再做一次。
4. **启用映射。** 打开「手机映射」，按提示在系统无障碍设置中启用「双键翻页」。切换到阅读器再试按，默认分别点击屏幕左右两侧。配置页内不会执行映射。

## 按阅读方式配置

以下是建议搭配。打开「切换预设」给不同阅读方式命名，切换时无需重新学习按键。

| 阅读方式 | 左键单击 | 右键单击 | 可以再加一个动作 |
| --- | --- | --- | --- |
| 点击翻页的小说 | 点击左侧 | 点击右侧 | 双击右键点击中央，调出菜单 |
| 横向滑动的电子书 | 向右滑 | 向左滑 | 三击右键点击固定的书签按钮 |
| 纵向滚动的长文 | 下滑 25% | 上滑 25% | 长按右键上滑 50% |

滑动百分比指手指经过的屏幕高度，实际滚动距离由阅读器决定。截图选点按相对坐标执行，工具栏隐藏或屏幕旋转后请重新检查。

**追求最快翻页时，保留单击即可。** 启用双击或三击后，单击会等待 400 毫秒。启用三击后，双击也会等待 400 毫秒。长按需持续至少 500 毫秒，松开时执行。

## 给双键工具开发者

开发双键遥控器或小键盘时，可以让硬件发送两个稳定的按键事件，再用手机验证不同交互方案。应用支持截图选点、自定义滑动、媒体控制、等待和多步骤循环；Android 13 及以上还可通过当前输入连接发送按键和组合键，例如 Ctrl + X。快捷键支持取决于目标应用。

[开发指南](CONTRIBUTING.md) 介绍按键识别、预设存储、动作扩展和测试。欢迎通过 [Issues](https://github.com/Ni-teacher/shuangjianshenqi/issues/new/choose) 分享设备兼容情况和阅读器配置。

## 权限、隐私与停止操作

- **权限清单：** `AndroidManifest.xml` 只声明蓝牙权限（`BLUETOOTH` 仅 Android 10 及以下、`BLUETOOTH_CONNECT` 用于检测已连接设备）和系统绑定的无障碍服务，**没有 `INTERNET` 权限**。因此应用不联网，也没有广告或统计。
- **无障碍服务**用于识别外接按键、执行点击/滑动/组合键等动作；截图选点只在本机进行，存储的是坐标。蓝牙检测是可选的，日常映射无需授予附近设备权限。
- **预设保存在应用本地**，卸载或清除数据会丢失。
- **停止映射：** 映射作用于当前前台应用，离开阅读器前请先停止循环，可按音量减、任一绑定键或红色「停止」。硬件自行发出的连点需要关闭设备或断开蓝牙。
- **核对安装包：** 每个 Release 附有 `SHA256SUMS.txt`，可对下载的 APK 做 SHA-256 校验。v3.2 发布包 SHA-256 为 `59bf33f25c4e1702e06fe775835764dd0d58c009637f872de503e1869f43994f`；签名证书 SHA-256 为 `6cc789fd6867de8e6813d57b7a80f62a58946b56732c848f80946525b2f426fc`。

## 参与和反馈

- **设备兼容反馈：** 用 [兼容性 Issue 模板](https://github.com/Ni-teacher/shuangjianshenqi/issues/new/choose) 告诉我们翻页器型号、手机 Android 版本、阅读器名称和复现步骤；只填键名，不要公开蓝牙地址、序列号、个人书页或诊断原文。目前公开的识别样本（iKeyMouse_KM 左键 F7 / 65）整理在 [设备兼容记录](docs/compatibility.md)。
- **改代码 / 跑测试：** 见 [CONTRIBUTING.md](CONTRIBUTING.md) 与 [使用手册](docs/guide.md)。当前测试范围：4 组纯 Java 测试（GitHub Actions 每次提交自动运行）与 12 项 Robolectric 模拟事件测试（需本地依赖缓存）；三击等真实蓝牙与目标应用手势仍待更多真机反馈。
- **如果这个工具帮你少按了几次屏幕**，给仓库点个 Star，或者把好用的配置写进 Issues——下一位读者会更容易找到它。

## License

[MIT](LICENSE) © 2026 Ni-teacher

---

**English in brief:** DuoKey (双键神器) is an open-source Android configurator for two-key Bluetooth page turners. Six local presets, single/double/triple/long-press per key, screenshot-based targets, scrolling, media controls and keyboard shortcuts (Android 13+). No INTERNET permission, no ads, no telemetry. [Download the latest APK](https://github.com/Ni-teacher/shuangjianshenqi/releases/latest) · [English README](README.en.md)
