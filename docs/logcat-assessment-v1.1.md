# logcat 日志核查结论（2026-05-10）

## 1. 输入文件
- `F:\java\2\docs\logcat.txt`

## 2. 核查结论
1. 当前文件在 IDE 中被识别为二进制日志文件，直接 `Read` 无法展示全文文本。
2. 从 IDE 打开位置和已抓取片段看，日志首段主要包含：
   - `WindowManager`
   - `com.ss.android.ugc.aweme`
   - 系统调度与窗口属性输出
3. 当前日志中没有直接提供以下可归属到本项目 `com.weiguangchangxing.tonghang` 的明确信息：
   - `PPS 初始化失败` Java/Kotlin 堆栈
   - `UnsatisfiedLinkError` so 加载失败栈
   - `TextToSpeech` 初始化失败完整堆栈
   - `FATAL EXCEPTION: main` 且进程为 `com.weiguangchangxing.tonghang`

## 3. 对本轮修复的影响
- 可以直接落地修复：
  - 权限引导流程
  - 语音助手集成
  - TTS 多引擎兜底与状态提示
  - Compose UI 统一风格与可点击区域收口
- 不能声称已根据日志定位并修复：
  - PPS so / 网络 / 权限链路问题
  - PPS 相关 Proguard keep 是否充足
  - PPS 99% 首次可用率与 100 次 Monkey 数据

## 4. 建议补采日志方式
请重新导出文本版日志，并至少包含：
```bash
adb logcat -d | findstr /i "com.weiguangchangxing.tonghang AndroidRuntime TextToSpeech PPS UnsatisfiedLinkError"
```

若要单独抓取本应用：
```bash
adb logcat --pid=$(adb shell pidof -s com.weiguangchangxing.tonghang)
```

## 5. 本轮真实交付边界
本轮只对当前仓库中可验证、可编译、可测试的模块做修复，不伪造 PPS 已恢复结论。
