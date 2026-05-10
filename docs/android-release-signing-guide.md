# Android Release 签名与正式包导出说明

## 1. 目标
本文档用于把当前 Android 工程从 `debug` 交付推进到可导出 `release` 正式包的状态。工程已支持通过 Gradle 属性自动读取签名参数，只需补入正式 keystore 信息即可。

## 2. 已接入的签名读取参数
工程在 `app/build.gradle` 中已接入以下四个 Gradle 属性：
- `RELEASE_STORE_FILE`
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

当四项都存在时，`release` 构建会自动使用正式签名。

## 3. 推荐放置位置
推荐把真实签名信息放在：
- `%USERPROFILE%\.gradle\gradle.properties`

不要把真实密码直接提交到项目仓库。

## 4. 模板
```properties
RELEASE_STORE_FILE=F:\keystore\tonghang-release.jks
RELEASE_STORE_PASSWORD=你的store密码
RELEASE_KEY_ALIAS=你的alias
RELEASE_KEY_PASSWORD=你的key密码
```

## 5. 构建命令
在项目根目录执行：
```powershell
$env:GRADLE_OPTS='-Dkotlin.compiler.execution.strategy=in-process'
.\gradlew.bat --no-daemon assembleRelease bundleRelease
```

## 6. 当前产物位置
- `app/build_v11_r2/outputs/apk/release/app-release-unsigned.apk`
- `app/build_v11_r2/outputs/bundle/release/app-release.aab`

## 7. 当前状态说明
- 当前仓库未提供真实 keystore。
- 因此 Release APK 仍为 unsigned。
- Release AAB 可用于验证构建链路，但不等于可直接上架。
