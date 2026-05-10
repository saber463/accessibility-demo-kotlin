﻿﻿# accessibility-demo-kotlin

<p align="center">
  <img src="./docs/%E5%9B%BE%E6%A0%87.jpg" alt="微光同行 图标" width="120" />
</p>

<p align="center">
  无障碍辅助 Android 示例项目，当前主应用名为 <strong>微光同行</strong>，聚焦语音交互、无障碍引导、系统能力调用与高对比度辅助体验。
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8%2B-34A853?logo=android&logoColor=white" alt="Android 8+" />
  <img src="https://img.shields.io/badge/Kotlin-1.8%2B-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Version-1.1-0052FF" alt="Version 1.1" />
  <img src="https://img.shields.io/badge/Package-com.weiguangchangxing.tonghang-111827" alt="Package" />
</p>

## 目录
- [项目概览](#项目概览)
- [界面预览](#界面预览)
- [核心能力](#核心能力)
- [仓库结构](#仓库结构)
- [快速开始](#快速开始)
- [构建产物](#构建产物)
- [关键文档](#关键文档)
- [备案号配置](#备案号配置)
- [已知边界](#已知边界)
- [Git 与推送](#git-与推送)

## 项目概览
- 技术栈：Kotlin、Jetpack Compose、Material 3、CameraX、TextToSpeech、SpeechRecognizer
- 当前版本：`1.1`
- 主包名：`com.weiguangchangxing.tonghang`
- GitHub 仓库：`https://github.com/saber463/accessibility-demo-kotlin`
- 默认分支：`main`
- 并行实验：`rn-ui-rework/` 用于 React Native 0.72 底部三栏 UI 重构探索

## 界面预览
> 以下截图已统一整理到公开目录 `assets/images/`，采用 `webp` 压缩格式与标准化命名，远程仓库拉取后可直接访问。

### 品牌启动与版本信息
![替换后的真实图片](./assets/images/feature_启动引导_01.webp)
**启动引导**：解决首启时识别服务状态不明的问题，通过开屏提示兼容状态、备案信息与重播入口，降低新用户困惑并增强合规可信度。

![替换后的真实图片](./assets/images/feature_版本说明_02.webp)
**版本说明**：解决更新内容分散、版本价值难理解的问题，通过关于页集中呈现升级点与兼容说明，帮助用户快速建立信任并减少重复咨询。

### 系统能力开关与权限状态
![替换后的真实图片](./assets/images/feature_系统开关_03.webp)
**系统能力开关**：解决辅助能力入口分散的问题，通过统一列表集中控制摄像头、转写与朗读，缩短操作路径并提升功能触达效率。

![替换后的真实图片](./assets/images/feature_权限状态_04.webp)
**权限状态**：解决权限缺失后功能失效难排查的问题，通过后台策略步骤引导与实时状态展示，提升自助恢复效率并降低使用流失。

### 无障碍引导与快捷入口
![替换后的真实图片](./assets/images/feature_快捷入口_05.webp)
**快捷入口**：解决无障碍入口层级深、快捷触达弱的问题，通过磁贴入口与权限向导联动配置，减少学习成本并提高高频功能复用率。

### 高频能力与真实场景补充
![替换后的真实图片](./assets/images/feature_传感器状态_06.webp)
**传感器状态**：解决动作感知结果不可见的问题，通过实时数值与拍摄场景同屏展示，增强反馈确定性并支持现场辅助判断。

![替换后的真实图片](./assets/images/feature_闪光震动_07.webp)
**闪光震动**：解决听障提醒触达不足的问题，通过闪光灯与震动按钮的一屏联动操作，强化多模态提醒能力并提升紧急场景可感知性。

![替换后的真实图片](./assets/images/feature_音量联动_08.webp)
**音量联动**：解决系统音量调节路径长、朗读控制割裂的问题，通过高频能力区直接唤起音量面板，提升语音场景调节效率和连续性。

## 核心能力
### Android 主工程
- 语音识别兼容修复：优先 `SpeechRecognizer`，不支持时降级到 `RecognizerIntent`
- 文本朗读增强：TTS 多引擎兜底、中文语言包提示、男声/女声切换
- 权限与状态管理：麦克风、摄像头、存储、悬浮窗等状态实时刷新
- 无障碍引导：首次启动向导、设置页提示、未开启时依赖功能拦截
- 高频系统能力：摄像头预览、手电筒、震动、音量面板、快捷设置磁贴、剪贴板朗读
- 传感器状态：加速度计、陀螺仪、计步器状态展示

### React Native 并行重构
- 底部三栏导航骨架
- 中间凸起付费入口按钮
- 统一视觉 tokens
- 埋点命名与 Jest 测试基础结构

## 仓库结构
```text
app/                Android 主工程
assets/images/      公开功能截图资源
docs/               研发、软著、交付文档
docs/DCS/           软著申请材料整理目录
docs/ui-rework/     UI 改版与重构需求文档
rn-ui-rework/       React Native 0.72 并行重构骨架
```

## 快速开始
### Android 主工程
```bash
./gradlew.bat testDebugUnitTest
./gradlew.bat assembleDebug
```

### React Native 并行工程
```bash
cd rn-ui-rework
npm install
npm test
```

## 构建产物
- Debug APK：`app/build_v11_r3/outputs/apk/debug/app-debug.apk`
- 历史 AAB / Release 产物见 `app/build_v11*` 输出目录

## 关键文档
- 仓库接入说明：`docs/github-repo-setup.md`
- 首次推送说明：`docs/git-first-push-guide.md`
- GitHub README 展示说明：`docs/github-readme-showcase.md`
- README 图片整理说明：`docs/readme-image-gallery-guide.md`
- 真实截图替换说明：`docs/真实截图替换与发布说明.md`
- 综合升级说明：`docs/stage2-v1.1-integrated-upgrade.md`
- 功能清单：`docs/feature-list-v1.1.md`
- UI 规范：`docs/ui-style-spec-v1.1.md`
- UI 改版需求：`docs/ui-rework/UI改版需求文档.md`
- 软著最终包：`docs/DCS/最终提交版/`

## 备案号配置
编辑根目录 `备案号.config.json`：

```json
{"recordNumber":"蜀ICP备2026010173号-1"}
```

应用构建时会自动校验并同步到运行时资源目录。

## 已知边界
- 当前仓库主线仍是 Android 原生工程，不是完整 React Native 商业应用
- `rn-ui-rework/` 目前是并行 UI 重构骨架，尚未接入真实支付、Firebase SDK 与 CodePush
- Google Play 预检、真机大规模压测、正式签名发布仍需后续补齐

## Git 与推送
如果你已经完成 GitHub 认证，可执行：

```bash
git fetch origin
git push -u origin main
```
