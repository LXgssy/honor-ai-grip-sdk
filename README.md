# Honor AI Grip SDK 1.0.0

荣耀 AI 随心握（`TYPE_SMART_GRIP = 3300`）监听封装，通过反射访问框架 `com.hihonor.android.hwextdevice`，不依赖荣耀私有编译期 SDK。

## 包内文件

- `dist/honor-ai-grip-sdk-1.0.0.aar`：可直接集成的 AAR
- `grip-sdk/src/`：Kotlin 源码
- `grip-sdk/consumer-rules.pro`：AAR 已内置的混淆保留规则备份
- `samples/GripSample.kt`：接入示例

## 从源码构建

```bash
gradle :grip-sdk:bundleReleaseAar
```

构建环境：Gradle 9.9.3、Android Gradle Plugin 9.5.3、Kotlin 2.5.0。

## 环境要求

- `minSdk` 26，`compileSdk` 37.2（`release(37) { minorApiLevel = 2 }`）
- Android Gradle Plugin 9.5.3 / Kotlin 2.5.0 下验证通过
- 需要 Compose Runtime：`androidx.compose.runtime:runtime`
- 仅荣耀设备具备 `com.hihonor.android.hwextdevice` 框架类；其他设备 `start()` 不会崩溃，会通过 `supportState` / `error` 报告失败
- 读取传感器通常需要系统可用的 `hihonor:read_sensor_data` 权限，受限时会返回 `supportState = 3`

## Gradle 接入

```kotlin
dependencies {
    implementation(files("libs/honor-ai-grip-sdk-1.0.0.aar"))
    implementation("androidx.compose.runtime:runtime")
}
```

AAR 的 `proguard.txt` 已随包自动生效，开启 R8 时会保留 `com.themekit.grip.**`。

## 公开接口：`SmartGripController`

```kotlin
val controller = SmartGripController(context)
controller.start()
```

- `supportState`：`0` 支持，`1` 设备不支持，`2` 系统设置关闭，`3` 无权限，`4` 其他，`-1` 未检测
- `registered`：是否注册监听成功
- `gripCode`：`1` 左手，`2` 右手，`3` 双手，`0` 未握持 / 未知
- `rawValue`：最近一次原始值；当前解析规则为 `values[1]`（1=左手、2=右手、3=双手）
- `error`：最近一次失败原因
- `events` / `valuesPreview`：调试用事件记录
- `start()` / `stop()`：注册 / 注销监听；回调内部会切回主线程更新 Compose 状态
- `supportLabel()` / `gripLabel(code)`：中文状态文案

## Compose 示例

```kotlin
val grip = remember { SmartGripController(context) }
DisposableEffect(grip) {
    grip.start()
    onDispose { grip.stop() }
}
// 任意位置读取 grip.gripCode / grip.supportState / grip.gripLabel()
```

## 已验证项

- AAR 以本地依赖方式被独立应用工程引用并成功完成 `assembleRelease`
- 打包后的 APK 包含 `SmartGripController` 类
- AAR 清单 `minSdk 26`，consumer `proguard.txt` 保留 `com.themekit.grip.**`