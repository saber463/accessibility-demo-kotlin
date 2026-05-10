# 无障碍辅助 APP V1.1 开发日志

**文档状态**：Completed
**创建日期**：2026-05-10
**核心目标**：在 V1.0 基础上，增加高分辨率摄像头支持、集成 TTS 与 STT（语音转文字），并提供一键跳转系统无障碍设置的能力。

---

## 一、 功能升级清单

### 1. 修复摄像头预览模糊问题
*   **问题原因**：CameraX 默认的 `Preview.Builder()` 会优先保证帧率而牺牲分辨率。
*   **解决方案**：在 `MainActivity.kt` 中引入了 `ResolutionSelector`。通过设置策略 `ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY`，强制 CameraX 调度当前设备后置摄像头的最高可用分辨率，从而获取清晰的画面，为后期的图像识别模型打好基础。

### 2. 集成 STT（语音转文字）与 TTS（文字转语音）
*   **新增权限**：在 `AndroidManifest.xml` 中加入了 `<uses-permission android:name="android.permission.RECORD_AUDIO" />`，并在 Compose UI 层将单一的摄像头权限申请升级为同时申请 `CAMERA` 和 `RECORD_AUDIO` 双权限。
*   **语音转文字 (STT)**：
    *   通过 `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` 呼出系统原生的语音识别服务。
    *   将识别结果展示在界面下方的文字展示框中（背景色做了区分，方便阅读）。
*   **文字转语音 (TTS)**：
    *   在界面加载时初始化了 `TextToSpeech` 引擎，并设置为 `Locale.CHINESE`。
    *   实现功能联动：**一旦用户语音转文字识别成功，系统会自动使用 TTS 把识别到的文字朗读出来**，完成了“听障输入 -> 视障播报”的初步闭环体验。

### 3. 一键开启无障碍模式跳转
*   **交互引导**：界面新增了一个“开启无障碍模式”的次级按钮。
*   **底层调用**：利用 `Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)`，帮助用户（尤其是小白用户或残障用户家属）一键直达手机系统深处的“无障碍设置”页面。这是为我们后续版本获取 `BIND_ACCESSIBILITY_SERVICE` “核武器”权限提前铺路。

---

## 二、 编译与测试说明
*   请重新运行 `.\gradlew build` 或直接在手机上 Run。
*   首次打开会弹窗要求**录音权限**。
*   授权后，您可以：
    1. 观察底部的摄像头预览，清晰度已经大幅提升。
    2. 点击“点击语音转文字”说话，屏幕会显示您说的话，并且手机会自己大声读出来。
    3. 点击“开启无障碍模式”，会直接跳转到系统的设置界面。