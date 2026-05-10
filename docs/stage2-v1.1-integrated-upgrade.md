# 无障碍辅助 APP V1.1 综合升级开发文档

## 1. 本轮目标
本轮按 `可运行 1.1 包` 范围完成以下升级：
1. 语音识别兼容性修复
2. UI/UX 视觉升级
3. 权限与策略实时状态管理
4. 无障碍权限完整引导
5. 高频系统能力集成与本地埋点
6. APK / AAB 产物构建

## 2. 语音识别兼容性修复
### 2.1 根因
此前实现仅依赖 `SpeechRecognizer.isRecognitionAvailable()` 判断是否支持语音识别。部分机型虽然没有嵌入式 `RecognitionService`，但仍提供系统语音面板 `RecognizerIntent`，于是应用会误判为当前设备不支持语音识别服务。

### 2.2 修复方案
新增文件：
- `app/src/main/java/com/weiguangchangxing/tonghang/core/SpeechRecognitionSupport.kt`

兼容策略：
1. 若支持嵌入式识别服务：优先使用 `SpeechRecognizer`
2. 若不支持嵌入式识别，但系统语音面板可用：自动降级到 `RecognizerIntent`
3. 两者都不可用：改为友好提示 + 手动输入 / 粘贴朗读兜底

### 2.3 异常日志
异常与兼容切换会记录：
- `speech_input_failure code=...`
- `event_usage key=speech_mode ...`
- `event_usage key=speech_support_mode ...`

## 3. UI / UX 升级
### 3.1 视觉目标
- 高对比度
- 统一主色、背景色、卡片层级
- 更清晰的标题层级与正文节奏
- 关闭 Android 12+ 默认动态取色，保证 1.1 风格一致

### 3.2 版本升级
版本号已统一升级到 `1.1`：
- `app/build.gradle`
- 启动屏文案
- 关于页卡片
- 更新日志卡片

## 4. 权限与策略实时状态管理
### 4.1 实时刷新
以下状态会在授权结果返回或页面恢复时立刻刷新：
- 麦克风权限
- 摄像头权限
- 计步权限
- 无障碍开启状态
- 后台限制状态

### 4.2 后台静默策略引导
新增后台静默策略引导卡片与首次提醒弹窗：
- 图文步骤说明
- 一键跳转系统电池优化设置
- 若系统检测到后台限制，则卡片以风险色展示
- 指引路径明确收口为 `系统设置 > 应用 > 电池 > 后台启动`

## 5. 无障碍服务完整引导
新增内容：
- 首次启动无障碍向导弹窗
- 设置区无障碍引导卡片
- 列出系统屏幕阅读器与语音输入服务的用途、开启方法
- 提供去开启按钮直达系统无障碍设置页
- 未开启时弹出提醒，并禁用依赖无障碍状态播报的功能入口

## 6. 高频系统能力接入
本轮接入的高优先级能力：
- 摄像头预览
- 语音转文字
- 文本朗读
- 手电筒
- 震动提醒
- 系统音量面板
- 快捷设置磁贴
- 加速度计
- 陀螺仪
- 计步器
- 剪贴板朗读预览

### 6.1 功能开关
所有能力均支持：
- 默认开启
- 独立开关
- 本地使用埋点

实现文件：
- `app/src/main/java/com/weiguangchangxing/tonghang/core/FeatureToggleRepository.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/core/LocalUsageAnalytics.kt`
- `app/src/main/java/com/weiguangchangxing/tonghang/QuickSettingsTileService.kt`

### 6.2 关于页与磁贴补充
- 关于页单独展示版本、备案号、当前语音兼容状态与版本重点
- 快捷设置磁贴支持从系统下拉编辑区添加
- 磁贴点击后直接拉起应用首页，并记录本地埋点

## 7. 真实能力边界
用户额外提到雷达式障碍预警。本轮未伪造实现。
原因：
- 当前仓库仅有单目摄像头预览
- 未接入深度摄像头、ToF、超声波或专门视觉测距模型
- 因此不能把普通画面预览伪装成真实障碍距离雷达

## 8. 测试
### 8.1 单元测试
新增：
- `SpeechRecognitionSupportDetectorTest.kt`
- `FeatureCatalogTest.kt`

### 8.2 UI 自动化测试
新增：
- `MainActivityUiTest.kt`

覆盖首页关键区域：
- 应用标题
- 关于页
- 更新日志 1.1
- 系统能力开关
- 快捷设置磁贴
- 无障碍权限向导

## 9. 构建产物
当前 1.1 构建输出目录：
- `app/build_v11_r2/outputs/apk/debug/app-debug.apk`
- `app/build_v11_r2/outputs/apk/release/app-release-unsigned.apk`
- `app/build_v11_r2/outputs/bundle/debug/app-debug.aab`
- `app/build_v11_r2/outputs/bundle/release/app-release.aab`

## 10. 当前剩余缺口
- 真机 UI 自动化执行结果截图
- 80% 覆盖率的正式统计报表
- Google Play 真实预检上传结果
- 使用正式 keystore 的签名信息
