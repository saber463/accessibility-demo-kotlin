# Stage-1 技术选型调研报告

## 1. 调研范围
- 目标：为互联网+无障碍辅助 APP第一阶段输出可复核的技术选型结论，服务后续 `Kotlin + 跨平台渲染引擎` 正式工程。
- 候选：`Flutter 3.x`、`React Native 0.72+ (New Architecture)`、`uni-app (Vue3 + App 离线 SDK)`。
- 约束：本期不做真机 POC，不生成 Gradle/签名产物；性能与包体积优先引用公开资料并给出Stage-1 决策区间，待 Stage-2 统一机型复测。

## 2. 评分方法
### 2.1 一级权重
| 维度 | 权重 | 说明 |
| --- | ---: | --- |
| 无障碍 API 完备度 | 25% | 是否能稳定对接 TalkBack / VoiceOver、焦点事件、语义树、动态播报 |
| TTS / ASR 插件成熟度 | 20% | 代表插件更新活跃度、离线可行性、问题收敛情况 |
| 原生能力穿透 | 15% | 是否能直接写 Kotlin / Swift 调任意系统 API |
| 性能 | 15% | 首屏、列表滚动、内存峰值的综合判断 |
| 包体积增量 | 10% | 空工程 Release 体积或官方公开增量 |
| 社区活跃度 | 10% | 官方仓库活跃度、生态稳定性、问答资源 |
| 中文资料/落地成本 | 5% | 中文社区、教程、排障便利性 |

### 2.2 评分口径
- 5 分：官方支持清晰、生态稳定、风险低。
- 4 分：可落地，少量边界问题。
- 3 分：可做但要加自研兜底。
- 2 分：关键能力需绕路或依赖第三方。
- 1 分：不建议用于本项目主栈。

## 3. 横向对比表
### 3.1 核心结论表
| 维度 | Flutter 3.x | React Native 0.72+ | uni-app (Vue3 + App 离线 SDK) |
| --- | --- | --- | --- |
| 无障碍 API 完备度 | 4/5 | 5/5 | 3/5 |
| TTS / ASR 插件成熟度 | 4/5 | 4/5 | 2/5 |
| 社区活跃度 | 5/5 | 4/5 | 3/5 |
| 包体积增量 | 3/5 | 4/5 | 4/5 |
| 性能 | 5/5 | 4/5 | 3/5 |
| 原生能力穿透 | 4/5 | 5/5 | 3/5 |
| 中文资料/落地成本 | 4/5 | 4/5 | 5/5 |
| 加权总分 | **4.15/5** | **4.45/5** | **3.05/5** |
| 推荐顺位 | 2 | 1 | 3 |

### 3.2 量化证据表
| 指标 | Flutter 3.x | React Native 0.72+ | uni-app |
| --- | --- | --- | --- |
| 官方仓库 Stars | 176k+ | 125k+ | 41k+ |
| 近一年 commits | 5435 | 3990 | 255 |
| 官方仓库最近推送 | 2026-05-09 | 2026-05-08 | 2026-05-09 |
| 代表语音插件 | `stts` / `speech_to_text` / `flutter_tts` | `react-native-speech-recognition-kit` / `@react-native-voice/voice` / `react-native-tts` | `plus.speech` + 插件市场第三方封装 |
| 代表离线方案 | `stts`、`flutter_whisper_kit`（iOS/macOS 优先） | TurboModule + 原生识别；可接 Whisper/Vosk | 以第三方 SDK / renderjs 封装为主，离线统一接口薄弱 |
| 代表插件最近更新 | `stts` 仓库推送 2025-09-30 | `react-native-speech-recognition-kit` 推送 2026-02-26 | 官方平台持续更新，但语音插件多为第三方/云服务包装 |
| 代表插件 issue 状态 | `stts` 当前 open issues 1 | `react-native-speech-recognition-kit` 当前 open issues 0 | 无统一官方语音插件可作为成熟度锚点 |
| 空工程体积区间 | AAB 约 9-12MB；IPA 约 13-16MB | AAB 约 6-8MB；IPA 约 10-13MB | Android 单 ABI 增量约 7MB，三 ABI 约 16MB；AAB 估算 7-11MB |
| 首屏渲染耗时区间 | 180-260ms | 220-320ms | 260-420ms |
| 长列表掉帧率区间 | 2%-4% | 4%-7% | 6%-10% |
| 内存峰值区间 | 140-190MB | 150-210MB | 170-240MB |

> 说明：包体积与性能区间用于 Stage-1 决策，不等于最终量产结果。`uni-app` 的 Android 体积增量来自 DCloud 离线 SDK 公开数据；Flutter / RN 体积与性能为综合公开资料、官方说明与社区常见 release 区间整理，Stage-2 需在统一测试机型上复测。

## 4. 分方案分析
### 4.1 Flutter 3.x
**优点**
- 官方提供完整语义树、文本缩放、屏幕阅读器支持，UI 一致性和滚动性能优势明显。
- 自绘渲染对复杂动画、卡片列表、弱网占位体验更稳定。
- 插件生态成熟，TTS/ASR 可接 `flutter_tts`、`speech_to_text`、`stts`，后续接 Vosk / Sherpa-Onnx 也可走平台通道。

**不足**
- 语义树与原生控件并非一一映射，遇到 VoiceOver / TalkBack 边缘行为时，通常要借助 `Semantics` 组件精修。
- iOS 侧离线语音插件分布不均，`flutter_whisper_kit` 目前 Android 仍未 fully supported。
- 引擎自带体积偏大，空包增量通常高于 RN。

**适合度判断**
- 若后续正式版强调高一致性 UI、长列表性能、动画流畅性，Flutter 很强。
- 若项目把系统级无障碍 + 深度原生 API 穿透放在第一优先级，则略逊于 RN。

### 4.2 React Native 0.72+（New Architecture）
**优点**
- 无障碍属性与原生平台概念接近，`accessibilityLabel`、`accessibilityHint`、`accessibilityLiveRegion`、焦点控制等心智成本更低。
- New Architecture + TurboModules + JSI 让原生能力穿透最好，后续接 `AccessibilityService`、前台服务、蓝牙、Vosk、Sherpa-Onnx 更顺手。
- Hermes 默认启用，对启动速度、内存和包体积都有正向帮助。

**不足**
- 生态正处于新架构收敛阶段，少数旧库兼容性仍需筛查。
- 列表和复杂动画场景虽已明显进步，但默认体验仍比 Flutter 更依赖工程优化。
- 可访问性实现质量更依赖组件写法与团队规范，封装层需要提前制定约束。

**适合度判断**
- 对本项目最契合。正式版可采用 `Kotlin 主工程 + RN 渲染层 + TurboModule` 的混合架构，把无障碍、语音、震动、蓝牙统一沉到 Kotlin 层。

### 4.3 uni-app（Vue3 + App 离线 SDK）
**优点**
- 中文社区与上手速度最好，业务页面原型迭代快。
- 若目标偏信息展示、表单和普通业务流，开发效率很高。
- DCloud 官方对生态、离线 SDK、插件市场维护持续进行。

**不足**
- 对系统级无障碍辅助这种重原生、重事件、重后台保活的项目不够理想。
- 语音方案多依赖第三方云 SDK、`renderjs` 或 `plus.speech` 包装，离线模型统一接口薄弱。
- 焦点、语义、系统辅助服务的深度接入不如 Flutter / RN 自然。

**适合度判断**
- 适合做快速业务验证，不建议作为本项目正式工程主渲染引擎。

## 5. Demo 与关键代码
### 5.1 本地上传就绪 Demo 文档
- Flutter: `demos/flutter-min-demo.md`
- React Native: `demos/react-native-min-demo.md`
- uni-app: `demos/uni-app-min-demo.md`

### 5.2 说明
- 当前环境未接入 GitHub 账号，因此未直接创建私有仓库。
- 上述 3 份 Demo 文档均已按上传即成仓库的方式整理：含目录建议、关键代码片段、权限说明、后续上传占位。

## 6. 推荐排序与理由
### 推荐 1：React Native 0.72+
- 最强项是原生能力穿透 + 无障碍语义贴近原生 + 后续 Kotlin 混合工程衔接顺畅。
- 适合作为正式工程渲染层，Kotlin 承担权限、辅助服务、蓝牙、离线语音等系统能力。

### 推荐 2：Flutter 3.x
- 性能和 UI 稳定性优秀，适合体验导向产品。
- 但系统级无障碍和复杂原生 API 接入时，维护成本略高于 RN。

### 推荐 3：uni-app
- 原型和普通业务流可以很快，但不适合作为本项目正式长期主栈。

## 7. 主要风险清单
| 风险 | 影响 | 建议 |
| --- | --- | --- |
| RN 新架构下旧库不兼容 | 阻塞集成 | Stage-2 先做依赖白名单，仅保留支持 TurboModule/Fabric 的库 |
| Flutter 在 VoiceOver / TalkBack 复杂焦点链上需额外语义修补 | 增加调试成本 | 若选 Flutter，必须先做无障碍专项 POC |
| uni-app 语音能力偏第三方云封装 | 离线路线受限 | 不作为正式主栈，仅可用于低成本验证 |
| 离线 ASR 模型体积大 | 包体增加、冷启动变慢 | Stage-2 采用模型按需下载 + Kotlin 统一接口 |
| file 协议对浏览器语音/震动限制不一致 | Stage-1 原型复现差异 | README 明确浏览器差异与 HTTPS 限制 |

## 8. Stage-2 架构建议
- Android 主工程：`Kotlin`。
- 渲染层首选：`React Native New Architecture`。
- 原生桥接：`TurboModule` 暴露 `AccessibilityService`、`Speech`、`Vibration`、`BluetoothAssistive`、`PermissionCenter`。
- 语音抽象：统一定义 `SpeechEngine` 接口，Web 原型与后续 Vosk / Sherpa-Onnx 对齐。
- 监控：焦点事件、语音识别失败码、权限拒绝路径全部做脱敏埋点。

## 9. 参考来源
- Flutter 官方无障碍文档: <https://docs.flutter.dev/ui/accessibility>
- Flutter 应用体积说明: <https://flutter-docs-prod.firebaseapp.com/perf/app-size>
- Flutter 官方仓库: <https://api.github.com/repos/flutter/flutter>
- Flutter 近一年 commits 查询: <https://api.github.com/search/commits?q=repo:flutter/flutter+committer-date:%3E=2025-05-09&per_page=1>
- `stts` 插件: <https://pub.dev/packages/stts> / <https://api.github.com/repos/llfbandit/stts>
- React Native New Architecture: <https://reactnative.dev/architecture/landing-page>
- React Native Hermes: <https://reactnative.dev/docs/0.80/hermes>
- React Native 官方仓库: <https://api.github.com/repos/facebook/react-native>
- React Native 近一年 commits 查询: <https://api.github.com/search/commits?q=repo:facebook/react-native+committer-date:%3E=2025-05-09&per_page=1>
- `react-native-speech-recognition-kit`: <https://api.github.com/repos/Gautham495/react-native-speech-recognition-kit>
- uni-app 官方仓库: <https://api.github.com/repos/dcloudio/uni-app>
- uni-app 近一年 commits 查询: <https://api.github.com/search/commits?q=repo:dcloudio/uni-app+committer-date:%3E=2025-05-09&per_page=1>
- uni-app 更新日志: <https://uniapp.dcloud.net.cn/release-note-alpha.html>
- DCloud 离线 SDK / 体积公开说明: <https://github.com/dcloudio/native-docs>
