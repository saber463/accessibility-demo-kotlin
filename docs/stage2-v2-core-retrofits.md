# 无障碍辅助 APP V2.0 核心改造开发文档

## 1. 改造目标

本次改造按以下优先级落地：

1. 语音系统弹窗修复
2. 无障碍模式引导优化
3. 开屏动画集成与语音播报

目标是在现有 Android 工程内形成一条完整启动链路：

`冷启动 -> 开屏体验 -> 首次语音权限请求 -> 首页/设置页 -> 无障碍引导 -> 语音交互`

## 2. 实现范围

### 已完成的 Android 侧代码实现

- 图标文件 `docs/图标.jpg` 集成至项目资源并作为应用图标使用
- 启动页与设置页显著展示备案号 `蜀ICP备2026010173号-1`
- 麦克风权限首次冷启动自动请求
- 拒绝状态持久化，拒绝后停止自动二次打扰
- 设置页“前往应用设置”二次引导入口
- TalkBack 状态检测
- 首次进入主页后的无障碍语音引导
- 顶部无障碍快捷按钮
- 视频开屏与静态降级双通道
- 开屏自动跳过与点击跳过双模式
- 开屏首帧欢迎播报
- 低端机判定逻辑
- 语音播报与首帧偏差日志输出

### 当前不在仓库内的范围

- iOS 15+ / iOS 17 对应源代码
- VoiceOver 原生实现
- 真机录屏文件本体
- 真实 `开屏动画.MP4` 素材文件

## 3. 文件变更清单

### 新增文件

- `app/src/main/java/com/weiguangchangxing/tonghang/core/PermissionPromptPolicy.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/AppPreferences.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/AccessibilityTools.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/DeviceProfile.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/TtsController.kt`
- `app/src/test/java/com/weiguangchangxing/tonghang/core/PermissionPromptPolicyTest.kt`
- `app/src/test/java/com/weiguangchangxing/tonghang/core/DeviceProfileEvaluatorTest.kt`

### 重点更新文件

- `app/src/main/java/com/weiguangchangxing/tonghang/MainActivity.kt`
- `app/build.gradle`
- `app/src/main/AndroidManifest.xml`
- `README.md`

## 4. 关键实现说明

### 4.1 语音权限首次弹窗修复

实现方式：

- 应用冷启动后读取 `AppPreferences`
- 若麦克风权限未授权，且从未执行过首次冷启动请求，且没有拒绝记录，则自动调用系统 `RequestPermission`
- 首次请求动作落盘 `voice_permission_requested = true`
- 若系统返回拒绝，则记录 `voice_permission_denied = true`
- 后续冷启动不再自动再次弹窗

这样可以解决原实现中“只有点击按钮才会触发请求，或者因组合状态抖动导致请求链路不稳定”的问题。

### 4.2 拒绝后的二次引导

设置页会根据权限状态分三种展示：

- 已授权：展示成功状态
- 未授权且未拒绝：允许手动触发一次系统权限询问
- 已拒绝：不再继续触发系统弹窗，只提供“前往应用设置”入口

该策略符合“拒绝后不再反复打扰”的验收要求。

### 4.3 无障碍模式引导

当前 Android 侧通过 `AccessibilityManager.isEnabled && isTouchExplorationEnabled` 判断 TalkBack 状态。

引导逻辑：

- 仅在首次进入主页时执行
- 仅在检测到无障碍模式已开启时执行
- 播报文案固定为：

`已开启无障碍模式，即将进入语音交互界面`

### 4.4 无障碍快捷按钮

页面右上角悬浮按钮承担两个动作：

- 单击：朗读当前无障碍状态
- 双击：朗读状态后跳转系统无障碍设置页

同时通过 `semantics.contentDescription` 为屏幕阅读器补充了明确标签。

### 4.5 开屏动画与低端机降级

#### 视频路径

- `app/src/main/assets/launch/开屏动画.MP4`

#### 当前已接入素材

- 来源：`docs/开屏动画.mp4`
- 压缩副本：`docs/开屏动画-压缩副本.mp4`
- 当前体积：约 `649536` 字节
- 当前开屏时长控制：`2600 ms`

#### 策略

- 若素材存在且设备不是低端机，则走 ExoPlayer 视频开屏
- 若素材缺失或设备低于阈值，则走静态图渐隐开屏
- 用户可点击右上角“跳过”立即结束开屏
- 即使点击跳过，也会等待首页预加载完成后再切入主界面

#### 低端机判定

- CPU 核心数 `< 4`
- 或 总内存 `< 3 GB`

任一条件满足即降级。

### 4.6 首帧语音播报同步

实现思路：

- 监听 ExoPlayer `onRenderedFirstFrame`
- 在首帧到达时触发欢迎文案 TTS
- 借助 `UtteranceProgressListener.onStart` 记录 TTS 真正开始输出的时间点
- 输出日志：

`开屏首帧与欢迎播报启动偏差=xxxms`

用于真机校验首帧与播报误差是否接近 200 ms。

### 4.7 图标与备案号合规展示

#### 图标资源

- 源文件：`docs/图标.jpg`
- 工程内资源：`app/src/main/res/drawable/app_logo.jpg`

#### 展示位置

- 应用图标：`AndroidManifest.xml`
- 启动页品牌区：图标 + 备案号
- 设置页顶部：图标 + 备案号

这样可以确保在主入口和设置页均能清晰看到备案信息。

## 5. 当前已知限制

### 5.1 iOS 端尚无工程

本仓库未包含 iOS 工程，因此无法直接交付：

- iOS 15+ 首次麦克风权限弹窗修复
- VoiceOver 首启引导
- iOS 13-17 真机录屏与日志

### 5.2 当前未生成截图与录屏成品

代码和资源已接入，但本环境仍无法直接产出真实手机截图和录屏文件。

### 5.3 真机录屏需外部补齐

当前可提供日志点、验证脚本和测试报告模板，但无法在本环境直接生成真实手机录屏文件。

## 6. 后续建议

1. 补入真实 `开屏动画.MP4`
2. 在 Android 9/11/14 三档设备上分别验证权限与开屏链路
3. 新建 iOS 工程并对 VoiceOver/TTS/权限流程做镜像实现
4. 增补 Compose UI 测试与仪器测试，覆盖横竖屏切换和深色模式
