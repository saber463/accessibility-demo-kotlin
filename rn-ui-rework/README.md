# RN UI Rework

## 目标
该目录是并行新建的 React Native 0.72 UI 重构工程，用于承接底部三栏 UI 重构 + 付费入口强化的新方案，不直接覆盖现有 Android 原生工程。

## 已落地内容
- React Navigation 6 底部三栏导航骨架
- 中间凸起付费入口按钮与付费弹窗
- tokens 统一色值与圆角阴影定义
- Firebase 事件命名约定
- react-query 5 分钟缓存默认配置
- svg 图标目录与 transformer 配置
- Jest 单元测试基础用例

## 设计决策
- 主色使用 `#0052FF`
- 强化色使用 `#FFAB00`
- 底部栏高度 56px，额外预留安全区
- 中间 FAB 作为付费转化入口
- 所有图标走 svg，禁止 png 作为正式导航图标

## 待接入
- Hermes 与 Reanimated 3 的 release 性能实测
- Firebase 真正 SDK 初始化
- CodePush 热更新通道
- 高保真 Figma 源文件与评审闭环

## 组件使用
- `src/navigation/BottomTabNavigator.tsx`: 底部导航主组件
- `src/theme/tokens.ts`: 视觉 tokens
- `src/components/PayEntryModal.tsx`: 付费弹窗

## 付费模块接入指引
1. 在 `PayEntryModal` 中接入真实支付网关。
2. 支付成功后补齐 `pay_success` 的订单号与金额参数。
3. 如果支付失败，补充 `pay_fail` 事件并串联漏斗分析。
