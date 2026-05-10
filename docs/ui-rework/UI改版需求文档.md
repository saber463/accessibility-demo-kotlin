# UI 改版需求文档

## 1. 改版目标
本次改版围绕底部三栏 + 中间凸起付费入口进行，目标是在商业化转化与导航效率之间取得平衡。

## 2. 目标用户
1. 创业赛评审
2. C 端付费用户
3. 高频浏览、低频付费但需要被持续激励的潜在用户

## 3. 导航结构
- 首页：内容承接、运营位、权益与推荐
- 交易：核心收费与购买转化
- 我的：账户、订单、权益、设置
- 中间凸起按钮：付费主入口，点击弹出付费弹窗

## 4. 视觉规范
- 主色：`#0052FF`
- 辅色：`#FFAB00`
- 背景：`#F5F7FA`
- 图标：线性 + 面性结合，2px 线宽
- 底栏高度：56px
- 按钮最小点击区域：48px
- 适配宽度：320px - 428px
- 安全区：适配 iPhone 12 / 13 / 14 Pro Max 圆角与底部 Home Indicator

## 5. 交互规范
1. Tab 支持 badge、红点。
2. Tab 切换带轻量动画。
3. 中间付费入口按钮需高于 TabBar 平面，具备微阴影与缩放反馈。
4. 点击付费按钮打开付费弹窗。
5. 支付成功触发埋点：`pay_success`。

## 6. 技术约束
- React Native 0.72
- React Navigation 6
- NativeWind
- react-native-svg-transformer
- Firebase 事件埋点
- react-query 缓存 5 分钟
- Hermes + Reanimated 3

## 7. 验收标准
1. 页面无硬编码色值。
2. 底栏与中间按钮在 iOS / Android 主流机型无遮挡。
3. 事件埋点名称与漏斗定义一致。
4. 导航逻辑 Jest 覆盖率 >= 80%。

## 8. 当前输出物
- RN 工程骨架：`F:\java\2\rn-ui-rework`
- 导航组件：`src/navigation/BottomTabNavigator.tsx`
- tokens：`src/theme/tokens.ts`
- README：付费模块接入指引
