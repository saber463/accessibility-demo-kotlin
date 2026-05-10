# Flutter 最小 Demo（上传就绪）

## 仓库建议
- 仓库名：`accessibility-demo-flutter`
- 私有 GitHub 链接：`待上传`

## 目录建议
```text
lib/main.dart
android/app/src/main/AndroidManifest.xml
ios/Runner/Info.plist
pubspec.yaml
```

## 关键点
- 使用 `Semantics` 朗读指定文本。
- 使用 `WidgetsBinding.instance.platformDispatcher.accessibilityFeatures` 监听辅助能力状态。
- TTS 用 `flutter_tts`，ASR 可先用 `speech_to_text`，离线版本后补 `stts` / 原生桥接。

## 关键代码
```dart
final flutterTts = FlutterTts();
final speech = SpeechToText();

Future<void> speakWelcome() async {
  await flutterTts.speak('欢迎使用无障碍助手');
}

Widget build(BuildContext context) {
  return Semantics(
    label: '开始录音按钮',
    hint: '双击开始语音识别',
    child: ElevatedButton(
      onPressed: () async {
        if (await speech.initialize()) await speech.listen(onResult: (r) {});
      },
      child: const Text('开始录音'),
    ),
  );
}
```

## 权限
- Android：`RECORD_AUDIO`
- iOS：`NSMicrophoneUsageDescription`、`NSSpeechRecognitionUsageDescription`

## 备注
- 若后续验证 TalkBack/VoiceOver 焦点变化，建议追加 `Focus` + `SemanticsService.announce()`。
