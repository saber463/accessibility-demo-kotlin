# iOS 15+ 对等实现方案文档

## 1. 目标

本方案用于补齐当前 Android 工程对应的 iOS 版本能力，确保你后续可以在独立 iOS 工程中实现以下对等功能：

1. 麦克风权限首次弹窗修复
2. VoiceOver 开启后的首次语音引导
3. 启动动画与欢迎播报
4. 图标与备案号展示
5. 真机测试与录屏交付

## 2. 当前边界

当前仓库没有 `.xcodeproj`、`.xcworkspace`、`Swift` 或 `Objective-C` 源码，因此本次只能先交付 iOS 实现方案，不能直接产出 IPA。

## 3. 推荐技术栈

- 语言：`Swift`
- UI：`SwiftUI`
- 视频播放：`AVPlayer`
- TTS：`AVSpeechSynthesizer`
- 语音识别：`SFSpeechRecognizer`
- 权限管理：`AVAudioSession` + `AVCaptureDevice`
- 无障碍检测：`UIAccessibility`

## 4. 功能对照设计

### 4.1 麦克风权限首次弹窗修复

实现思路：

- 冷启动读取本地状态
- 若从未请求过麦克风权限，则调用：

```swift
SFSpeechRecognizer.requestAuthorization { status in
    ...
}
```

- 同时可配合：

```swift
AVAudioSession.sharedInstance().requestRecordPermission { granted in
    ...
}
```

建议持久化字段：

- `voicePermissionRequested`
- `voicePermissionDenied`

### 4.2 VoiceOver 首启播报

检测方式：

```swift
UIAccessibility.isVoiceOverRunning
```

监听系统切换通知：

```swift
UIAccessibility.voiceOverStatusDidChangeNotification
```

首次进入主页时，如果 VoiceOver 已开启，则调用 `AVSpeechSynthesizer` 播报：

`已开启无障碍模式，即将进入语音交互界面`

### 4.3 启动动画与欢迎播报

推荐结构：

- `LaunchOverlayView`
- `HomePreloadViewModel`
- `TtsService`

流程建议：

`冷启动 -> 预加载首页数据 -> 播放 2.6 秒视频 -> 首帧触发欢迎语 -> 自动或点击跳过 -> 进入主页`

关键点：

- 使用 `AVPlayerLayer.videoGravity = .resizeAspectFill`
- 监听首帧渲染时间
- 与 `AVSpeechSynthesizer` 的 `speak(_:)` 启动时间做误差对照

### 4.4 低端机降级

iOS 不建议直接按“CPU 核数 < 4”生硬判定，可改成：

- 老机型白名单降级
- 低内存设备降级
- 首次播放耗时过长时降级

可选策略：

- iPhone 8 及以下机型使用静态图渐隐
- 其余机型使用视频开屏

### 4.5 图标与备案号

建议展示位置：

- 启动页底部
- 设置页顶部
- 关于页

备案号固定文案：

`蜀ICP备2026010173号-1`

## 5. iOS 工程建议目录

```text
TongHangIOS/
  App/
  Features/
    Launch/
    Home/
    Settings/
    Accessibility/
  Core/
    Permissions/
    Speech/
    Analytics/
  Resources/
    Assets.xcassets
    LaunchAnimation/
```

## 6. Info.plist 需要补的权限说明

- `NSMicrophoneUsageDescription`
- `NSSpeechRecognitionUsageDescription`
- 如接入摄像头，再加：
  - `NSCameraUsageDescription`

## 7. 真机验收建议

覆盖版本：

- iOS 15
- iOS 16
- iOS 17

重点验证：

1. 首冷启动权限弹窗是否出现
2. 拒绝后是否停止重复打扰
3. VoiceOver 开启后 3 秒内是否听到引导
4. 开屏视频是否无黑边、无拉伸
5. 欢迎语与首帧误差是否可控
6. 备案号在深色模式和不同字体缩放下是否清晰可读

## 8. 下一步建议

1. 新建 iOS 工程骨架
2. 我继续为你输出 `SwiftUI 页面骨架 + 权限服务层代码模板`
3. 再补一份 `iOS 真机测试报告模板`
