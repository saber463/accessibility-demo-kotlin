# Stage-1 原型设计说明

## 1. 原型目标
- 用单文件 HTML 演示欢迎页、主功能页、设置页三段核心流程。
- 在 `file://` 环境下尽量保留可运行交互，并对受限能力做可理解降级。

## 2. 页面结构
- 欢迎页：自动播报、听障模式切换、3 秒自动进入主功能页。
- 主功能页：大字体切换、设置入口、语音识别按钮、识别结果输出。
- 设置页：字体大小、高对比度、语速、震动测试。

## 3. 交互设计
### 欢迎页
- `DOMContentLoaded` 后调用 `speechSynthesis.speak()`。
- 点击切换到听障模式后立即 `cancel()` 当前播报，并全局启用 `.hearing-impaired`。
- 无操作 3 秒后自动跳转；时间通过 `S.auto` 可配置。

### 主功能页
- 鼠标/触摸按住 500ms 后启动识别，松开结束。
- 键盘空格模拟长按，`Esc` 立即取消。
- 识别失败写入 `role="alert"` 区域，同时尝试播报错误。

### 设置页
- 字体滑块实时修改 `--fs`。
- 高对比度切换 `high-contrast` 类。
- 语速滑块影响后续语音播报 `rate`。
- 震动按钮调用 `navigator.vibrate(200)`，失败时走 `alert()`。

## 4. 无障碍策略
- 设置跳过导航锚点。
- 所有控件保留原生语义，并补充 `aria-label` / `aria-describedby` / `aria-live` / `aria-atomic`。
- 焦点样式采用 3px 高对比 outline。
- 动画仅用 opacity + transform，且在 `prefers-reduced-motion` 下关闭。

## 5. 兼容与限制
- Web Speech Recognition 在 Chrome/Edge 更稳定；Safari 以降级提示为主。
- `prefers-contrast` 优先用于系统高对比偏好，额外提供 `high-contrast` 类做显式切换。
- 该原型重点验证信息架构与交互链路，不承担真实离线语音能力。

## 6. 后续接口映射建议
- Web 原型 `say()` 对应原生 `SpeechEngine.speak()`。
- Web 原型 `start()/stop()` 对应原生 `SpeechEngine.startListen()/stopListen()`。
- 设置页的字号、语速、高对比度均可映射到 Kotlin 配置中心。
