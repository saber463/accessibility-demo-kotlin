# React Native 最小 Demo（上传就绪）

## 仓库建议
- 仓库名：`accessibility-demo-rn`
- 私有 GitHub 链接：`待上传`

## 目录建议
```text
App.tsx
android/app/src/main/AndroidManifest.xml
ios/Info.plist
src/native/SpeechModule.ts
```

## 关键点
- 直接使用原生无障碍属性。
- 语音识别优先用 TurboModule 或 `react-native-speech-recognition-kit`。
- TTS 用 `react-native-tts`；后续离线引擎直接接 Kotlin/Swift。

## 关键代码
```tsx
import {AccessibilityInfo, Pressable, Text} from 'react-native';
import Tts from 'react-native-tts';
import {SpeechRecognition} from 'react-native-speech-recognition-kit';

AccessibilityInfo.announceForAccessibility?.('欢迎使用无障碍助手');

<Pressable
  accessible
  accessibilityLabel="开始录音"
  accessibilityHint="长按开始，松开结束"
  onLongPress={async () => {
    await SpeechRecognition.start({locale: 'zh-CN'});
  }}
  onPressOut={async () => {
    const text = await SpeechRecognition.stop();
    await Tts.speak(text?.transcript ?? '未识别到语音');
  }}>
  <Text>开始录音</Text>
</Pressable>
```

## 权限
- Android：`RECORD_AUDIO`
- iOS：`NSMicrophoneUsageDescription`、`NSSpeechRecognitionUsageDescription`

## 备注
- Stage-2 推荐将 `AccessibilityService`、`VIBRATE`、`BLUETOOTH_CONNECT` 全部沉到 Kotlin TurboModule。
