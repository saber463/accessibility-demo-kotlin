# 项目说明

## 仓库信息
- GitHub 仓库：`https://github.com/saber463/accessibility-demo-kotlin`
- 本地默认分支：`main`
- 当前仓库已在本地初始化 Git，并已绑定远程 `origin`
- 仓库接入说明见 `docs/github-repo-setup.md`
- 首次推送说明见 `docs/git-first-push-guide.md`

## 当前版本重点
- 当前可运行版本已升级到 `1.1`。
- Android 侧已完成 `语音识别兼容性修复`、`UI/UX 升级`、`权限与策略实时状态管理`、`无障碍权限引导`、`高频系统能力开关组`。
- 语音识别采用双通路：优先 `SpeechRecognizer`，缺失时自动降级到 `RecognizerIntent`。
- 已补充 `快捷设置磁贴` 入口，可从系统下拉快捷开关区快速进入应用首页。
- 无障碍未开启时，依赖状态播报的功能会弹出提醒并自动禁用，避免静默失败。
- 当前构建输出目录已切换为 `app/build_v11_r2/outputs/`，用于绕开 Windows 下旧构建目录文件锁问题。
- 当前仓库仍为 Android 单工程，尚未包含 iOS 工程文件。
- 详细设计、验证步骤与风险说明见：
  - `docs/stage2-v1.1-integrated-upgrade.md`
  - `docs/feature-list-v1.1.md`
  - `docs/changelog-v1.1.md`
  - `docs/ui-walkthrough-v1.1.md`
  - `docs/compatibility-test-report-v1.1.md`
  - `docs/system-capability-survey-v1.1.md`
  - `docs/stage2-real-device-test-report.md`
  - `docs/android-release-signing-guide.md`

## Android 1.1 核心能力
- 语音识别兼容检测：嵌入式服务可用时直接识别，仅系统语音面板可用时自动降级。
- 语音异常兜底：网络超时、服务缺失、权限拒绝、空结果均有友好提示与结构化日志。
- 实时权限状态：麦克风、摄像头、计步权限与无障碍状态在返回页面后立刻刷新。
- 后台静默策略引导：提供图文步骤和一键跳转。
- 无障碍权限向导：首次启动弹窗 + 页面卡片双入口。
- 高频系统能力：摄像头预览、语音转文字、文本朗读、手电筒、震动、音量面板、快捷设置磁贴、加速度计、陀螺仪、计步器、剪贴板朗读。
- 功能开关默认全开，并通过本地埋点记录使用率。
- 启动屏、关于页、更新日志三处已统一显示 `1.1` 版本信息。

## 备案号配置方法
1. 编辑项目根目录 `备案号.config.json`。
2. 文件格式如下：

```json
{"recordNumber":"蜀ICP备2026010173号-1"}
```

3. 构建时会自动执行 `validateRecordConfig` 与 `syncRecordConfigToAssets`。
4. 若 `recordNumber` 为空，应用首次启动会提示未备案。
5. 若需要不重新发版就替换备案号，请将新文件投放到：
   - `Android/data/com.weiguangchangxing.tonghang/files/runtime-config/备案号.config.json`

## 1.1 构建产物
- Debug APK：`app/build_v11_r2/outputs/apk/debug/app-debug.apk`
- Release APK：`app/build_v11_r2/outputs/apk/release/app-release-unsigned.apk`
- Debug AAB：`app/build_v11_r2/outputs/bundle/debug/app-debug.aab`
- Release AAB：`app/build_v11_r2/outputs/bundle/release/app-release.aab`

## 验证建议
1. 首次冷启动，确认麦克风权限策略符合预期。
2. 在不支持嵌入式识别的设备上，确认会自动转到系统语音面板兼容模式。
3. 关闭无障碍后点击状态播报相关入口，确认出现引导弹窗而不是静默失败。
4. 下拉状态栏编辑快捷开关，确认能看到 `微光同行快捷入口` 并成功拉起应用。
5. 粘贴多段文本，确认立即触发预览播报并高亮当前段落。

## Release 打包
- 工程已支持通过 Gradle 属性读取正式签名信息。
- 签名配置说明见 `docs/android-release-signing-guide.md`。
- 当前未提交真实 keystore，因此 Release APK 为 unsigned，Release AAB 仅用于构建链路验证。
