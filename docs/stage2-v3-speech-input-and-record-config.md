# 无障碍辅助 APP V3.0 开发日志

## 1. 本次改造目标

本轮按用户最新优先级，完成两项核心改造：

1. 语音输入报错修复
2. 朗读功能输入框与备案号配置

同时补齐：

- 单元测试
- Android 构建校验
- README 使用说明
- 真机测试用例模板

## 2. 语音输入报错修复

### 2.1 问题背景

此前语音输入链路基于 `RecognizerIntent` 的简单拉起方式，只覆盖“成功识别”与“取消/失败”两个分支，存在以下问题：

- 麦克风权限未开时，错误反馈过弱
- 语音识别服务不可用时，用户看不到明确兜底文案
- 网络超时、服务忙、无匹配语音等异常缺少统一映射
- 缺少可追踪埋点，不利于后续统计

### 2.2 本次实现

新增核心文件：

- `app/src/main/java/com/weiguangchangxing/tonghang/core/SpeechInputErrorMapper.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/SpeechInputTelemetry.kt`

主页面改造点：

- `MainActivity.kt`

实现内容：

1. 使用 `SpeechRecognizer` + `RecognitionListener` 接管语音输入回调。
2. 对以下异常统一映射为用户可读提示：
   - 网络超时
   - 网络错误
   - 服务不可用
   - 权限不足
   - 无匹配语音
   - 识别服务繁忙
   - 启动失败
3. 对关键异常打结构化日志：

```text
speech_input_failure code=network_timeout detail=speech_recognizer_error=1
```

4. 所有错误均只落到页面状态提示区，不再让异常向上冒泡造成白屏或红屏。

### 2.3 交互结果

- 麦克风权限未开：提示“麦克风权限未开启，请先授权后再使用。”
- 网络异常：提示“语音服务连接失败/超时，请检查网络后重试。”
- 服务缺失：提示“当前设备不支持语音识别服务。”
- 空结果：提示“没有识别到有效语音，请再说一遍。”

## 3. 朗读输入框组件

### 3.1 新增能力

新增卡片区块：`朗读输入框`

支持：

- 手动输入文本
- 从剪贴板粘贴文本
- 粘贴后立即触发朗读预览
- 点击“朗读”顺序朗读全部段落
- 点击“停止”立即停止 TTS
- 朗读过程中高亮当前段落

### 3.2 实现文件

- `MainActivity.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/ReadAloudTextHelper.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/TtsController.kt`

### 3.3 设计说明

1. 文本框使用 Compose `TextField`，与现有 Material 主题保持一致。
2. 粘贴按钮读取系统剪贴板内容，写入输入框后立即触发预览播报。
3. 长文本会先按段落拆分，再使用 TTS 队列顺序播报。
4. 当前正在朗读的段落通过背景色高亮。
5. `TtsController` 新增：
   - `onDone` 回调
   - `stop()` 方法

## 4. 备案号配置改造

### 4.1 需求拆解

用户要求将硬编码备案号改为可配置，并新增根目录配置文件：

```json
{"recordNumber":"京ICP备XXXXXXXX号-1"}
```

### 4.2 本次实现

新增根目录文件：

- `备案号.config.json`

新增配置读取文件：

- `app/src/main/java/com/weiguangchangxing/tonghang/core/RecordConfigRepository.kt`

### 4.3 读取优先级

应用启动后按以下优先级读取备案号：

1. 外部覆盖文件：`Android/data/<package>/files/runtime-config/备案号.config.json`
2. 应用内部文件：`files/runtime-config/备案号.config.json`
3. 安装包内置资源：`runtime-config/备案号.config.json`

这样既满足“安装包首启读取内置配置”，也满足“后续仅替换配置文件即可更新”的热替换场景。

### 4.4 启动行为

- 若读取到有效 `recordNumber`：
  - 启动页和设置页展示备案号
  - 首次启动不弹“未备案”提醒
- 若文件缺失或字段为空：
  - 首次启动弹出“未备案提醒”
  - 页面展示 `未备案`

### 4.5 打包与 CI

在 `app/build.gradle` 中新增：

- `validateRecordConfig`
- `syncRecordConfigToAssets`

行为如下：

1. 构建前强制校验根目录 `备案号.config.json` 是否存在。
2. 校验 JSON 是否包含 `recordNumber` 字段。
3. 自动将配置文件复制进 APK 资产目录。
4. CI 只要执行 `assembleDebug` / `assembleRelease`，就会自动走这一步。

推荐在 CI 中显式执行：

```bash
./gradlew validateRecordConfig testDebugUnitTest assembleDebug
```

## 5. 单元测试

新增测试：

- `PermissionPromptPolicyTest.kt`
- `DeviceProfileEvaluatorTest.kt`
- `SpeechInputErrorMapperTest.kt`
- `RecordConfigParserTest.kt`
- `ReadAloudTextHelperTest.kt`

覆盖点：

- 权限首启弹窗策略
- 低端机降级策略
- 语音识别错误文案映射
- 备案号 JSON 解析
- 朗读段落拆分

## 6. 真机测试建议

Android 侧重点验证：

1. 首次启动拒绝麦克风权限后，再次进入不再自动反复弹窗
2. 关闭网络后点击“开始语音转文字”，确认出现兜底提示
3. 关闭语音识别服务或在不支持设备上验证服务不可用提示
4. 粘贴一段多段落文本，确认立即开始预览朗读
5. 点击“朗读”，确认段落高亮跟随播报切换
6. 替换 `备案号.config.json` 后，重新启动应用确认页面备案号同步变化

## 7. 当前边界

1. 当前仓库仍是 Android 单工程，无法直接实现 iOS 原生代码。
2. iOS 双端测试在本轮仅能补“测试用例与对等方案”，不能冒充已完成原生接入。
3. “无需重新发版，仅替换配置文件即可”在移动端无法通过替换已安装包内部文件完成，因此本次实现改为“外部覆盖文件优先”的可运营方案。

## 8. 本轮结论

本轮已经把“语音输入容易崩”“朗读组件缺失”“备案号写死不可配”三类问题统一收口到可维护的基础设施层，后续继续做 iOS 对等接入或 CI 自动发包时，可以直接复用现有设计。
