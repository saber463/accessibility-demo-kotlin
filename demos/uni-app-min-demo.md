# uni-app 最小 Demo（上传就绪）

## 仓库建议
- 仓库名：`accessibility-demo-uniapp`
- 私有 GitHub 链接：`待上传`

## 目录建议
```text
pages/index/index.vue
manifest.json
pages.json
uni_modules/
```

## 关键点
- 页面层适合做原型与基础业务流。
- App 侧语音识别通常依赖 `plus.speech` 或第三方 SDK 封装。
- 无障碍焦点和系统辅助服务深度控制能力有限，不建议做最终主栈。

## 关键代码
```vue
<template>
  <view>
    <button @click="speak">朗读文本</button>
    <button @touchstart="start" @touchend="stop">按住说话</button>
  </view>
</template>

<script setup>
const speak = () => plus.speech.speak('欢迎使用无障碍助手');
const start = () => plus.speech.startRecognize({engine: 'baidu'}, () => {}, e => console.log(e));
const stop = () => plus.speech.stopRecognize();
</script>
```

## 权限
- Android：麦克风权限、离线 SDK 权限配置
- iOS：麦克风与语音识别描述项

## 备注
- 若必须验证离线语音，需要额外对接讯飞/百度/Vosk 等第三方能力，标准化接口要自研。
