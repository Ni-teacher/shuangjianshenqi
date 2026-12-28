# 为双键设备开发和测试

## 先验证设备

用外接键盘或双键遥控器分别发送 F7、F8。每次短按都应产生一对按下和松开事件。测试长按时让按键持续按下，松开时再发释放事件。若硬件将长按转成一串短按，手机端可能识别成连击。

在空白阅读页测试左右键，再为同一键的单击、双击、三击和长按设置不同动作。检查连续按键、超时、断开设备和停止循环。提交兼容性反馈时请移除蓝牙地址和个人内容。

## 构建 APK

在 Windows 上安装 PowerShell 7、JDK 21、Android SDK Platform 34 和 Build Tools 34.0.0。将 JAVA_HOME 指向 JDK，ANDROID_HOME 指向 SDK，在仓库根目录运行以下命令。

```powershell
./Test-Core.ps1
./build.ps1
```

产物为 Pager.apk。构建脚本首次运行时会在当前用户的 .android/duo-local 目录创建本地签名材料。请私下备份并妥善保管，切勿提交。自行构建的签名通常与发行版不同，请用备用设备测试，卸载会清除数据。

## 从哪里改起

| 任务 | 入口 |
| --- | --- |
| 改按键判定 | src/Mapper.java 过滤外接按键，src/Press.java 记录绑定槽位和连击次数 |
| 增加动作 | src/Plan.java 定义编号、参数校验和序列化，src/Editor.java 提供配置界面，src/Mapper.java 执行 |
| 调整截图和坐标 | src/Shot.java、src/Geometry.java |
| 添加键盘快捷键 | src/Keys.java、src/Keyboard.java |
| 修改预设 | src/Profiles.java、src/Main.java |

预设存储键为 `macro.<预设序号>.<左右键编号>.<触发编号>`。触发编号依次为 0 单击、1 双击、2 长按、3 三击。界面显示顺序与存储编号不同。扩展动作时保留旧编号，补上旧配置解析、新配置往返和取消执行测试。

## 测试范围

- Test-Core.ps1 仅需 JDK 和 PowerShell，运行四组 Java 断言测试。仓库附带 GitHub Actions 工作流，仅运行这些测试，不构建签名 APK。
- Test-Android.ps1 使用本地依赖缓存。需先将 Robolectric 4.16.1、JUnit 4.13.2 及其运行依赖（含 AndroidX AAR 中提取的 classes.jar 和 API 36 的 android-all-instrumented-16-robolectric-13921718-i7.jar）放在 Windows 用户目录的 %LOCALAPPDATA%\PagerAndroid\jars。脚本不下载依赖。准备好后运行 `./Test-Android.ps1`。
- tests/android/MapperTest.java 模拟外接按键和计时器，在动作入口记录结果。真实蓝牙延迟、厂商系统权限和目标应用手势需要真机验证。

建议先通过 Issues 说明想支持的阅读场景、复现步骤与预期结果。请不要提交个人预设、签名文件、诊断原文或厂商程序。
