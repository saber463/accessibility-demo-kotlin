﻿# accessibility-demo-kotlin

无障碍辅助 Android 示例项目，当前主应用名为“微光同行”，聚焦语音交互、无障碍引导、系统能力调用与高对比度辅助体验。

## 项目概览
- 技术栈：Kotlin、Jetpack Compose、Material 3、CameraX、TextToSpeech、SpeechRecognizer
- 当前版本：`1.1`
- 主包名：`com.weiguangchangxing.tonghang`
- 仓库地址：`https://github.com/saber463/accessibility-demo-kotlin`
- 默认分支：`main`

## 已实现能力
- 语音识别兼容修复：优先 `SpeechRecognizer`，不支持时降级到 `RecognizerIntent`
- 文本朗读增强：TTS 多引擎兜底、中文语言包提示、男声/女声切换
- 权限与状态管理：麦克风、摄像头、存储、悬浮窗等状态实时刷新
- 无障碍引导：首次启动向导、设置页提示、未开启时依赖功能拦截
- 高频系统能力：摄像头预览、手电筒、震动、音量面板、快捷设置磁贴、剪贴板朗读
- 传感器能力：加速度计、陀螺仪、计步器状态展示
- 商业化探索：并行创建 `rn-ui-rework/` 目录用于 React Native 底部三栏 UI 重构实验

## 目录结构
```text
app/                Android 主工程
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

## 关键文档
- 仓库接入说明：`docs/github-repo-setup.md`
- 首次推送说明：`docs/git-first-push-guide.md`
- 综合升级说明：`docs/stage2-v1.1-integrated-upgrade.md`
- 功能清单：`docs/feature-list-v1.1.md`
- UI 规范：`docs/ui-style-spec-v1.1.md`
- UI 改版需求：`docs/ui-rework/UI改版需求文档.md`
- 软著最终包：`docs/DCS/最终提交版/`

## 构建产物
- Debug APK：`app/build_v11_r3/outputs/apk/debug/app-debug.apk`
- 历史 AAB / Release 产物见 `app/build_v11*` 输出目录

## 备案号配置
编辑根目录 `备案号.config.json`：

```json
{"recordNumber":"蜀ICP备2026010173号-1"}
```

应用构建时会自动校验并同步到运行时资源目录。

## 当前已知边界
- 当前仓库主线仍是 Android 原生工程，不是完整 React Native 商业应用
- `rn-ui-rework/` 目前是并行 UI 重构骨架，尚未接入真实支付、Firebase SDK 与 CodePush
- Google Play 预检、真机大规模压测、正式签名发布仍需后续补齐

## 推送说明
如果你已经完成 GitHub 认证，可执行：

```bash
git fetch origin
git merge FETCH_HEAD --allow-unrelated-histories
git push -u origin main
```
