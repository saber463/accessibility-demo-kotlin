# 1.1 UI 视觉规范

## 1. 适用范围
- Android Compose 原生页面
- 宽度覆盖：320dp - 428dp
- 禁止横向滚动
- 所有主操作按钮最小点击高度 48dp

## 2. 设计令牌
- 主色：`#0E3651`
- 主色强调：`#2A628F`
- 辅助高亮：`#6EC6FF`
- 背景：`#071A2C`
- 卡片背景：跟随 `MaterialTheme.colorScheme.surface` / `surfaceVariant`
- 风险色：跟随 `MaterialTheme.colorScheme.error`

## 3. 圆角与阴影
- 页面主卡片圆角：16dp
- 状态块圆角：12dp
- 按钮沿用 Material 3 默认阴影与触感反馈

## 4. 字体层级
- 一级标题：`headlineSmall`
- 模块标题：`titleLarge`
- 二级说明：`titleMedium`
- 正文：`bodyMedium`
- 辅助说明：`bodySmall`

## 5. 间距
- 使用 8 点网格
- 卡片内边距：16dp / 20dp
- 卡片间距：16dp
- 模块内纵向间距：8dp / 10dp / 12dp

## 6. 自适应原则
- 页面使用纵向滚动，不使用横向容器承载主要信息
- 多按钮区域改为纵向堆叠 `FlowActionRow`，避免窄屏挤压
- 摄像头预览、朗读输入框和状态卡片全部 `fillMaxWidth`

## 7. 交付物说明
当前仓库为 Android Compose 工程：
- 已交付：Compose 主题/样式实现与规范文档
- 未直接交付：Figma 源文件、1x/2x/3x 切图、Web CSS

若你需要，我下一轮可以继续补：
1. SVG/PNG 导出资源表
2. Figma 页面结构说明稿
3. Compose 设计标注清单
