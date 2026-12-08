# Android Beta 判定调查

> **状态**: **frozen**.  
> 调查者: WorkBuddy CN. 模型: Step-5. effort: high. 调查日期: 2026-12-08.

## 核心结论

- **已验证**: 本机 Android 18 Beta 1 平台包和模拟器镜像的 `ro.build.version.preview_sdk` 都是 `3801`. 官方发布说明确认同一构建是 Android 18 Beta 1, API 38.
- **已验证**: 同一平台包的 `SDK_INT` 仍为 37, `SDK_INT_FULL` 仍为 37.2. 仅看这两个字段会把它识别成 Android 17.
- **已验证**: Android 18 Beta 1 的 `android.jar` 中, `Build.VERSION_CODES_FULL` 最大常量是 `CINNAMON_BUN_2 = 3700002`. 反射取最大常量无法得到 API 38.
- **假设**: `3801` 很像按 `API 38 × 100 + Beta 1` 编码. 当前只有一个样本, 也没有官方文档承诺这个公式, 不能当作永久契约.
- **不确定**: 这套编码是否从 Android 18 开始统一启用, 以及 Android 16 或 17 的预览构建采用什么值. 本轮没有取得这两个版本的预览构建属性.
- **已验证**: 官方仍把 `PREVIEW_SDK_INT` 定义为开发者预览修订号, 并要求用 `==` 匹配精确修订号. 文档没有把它定义为 Beta 编号.
- **不确定**: QPR Beta 的 `PREVIEW_SDK_INT` 实际取值. 不能把年度主版本的 `38xx` 规则直接套到 QPR Beta.

## 一手证据

### Android 18 Beta 1 构建属性

本机平台包 `D:/SDK/Android/platforms/android-38.0-beta1/build.prop:29-43`:

```text
ro.build.id=DP21.261120.006
ro.build.version.sdk=37
ro.build.version.sdk_full=37.2
ro.build.version.preview_sdk=3801
ro.build.version.codename=DEV
ro.build.version.release=17
ro.build.version.release_or_preview_display=DEV
```

本机模拟器镜像 `D:/SDK/Android/system-images/android-38.0-beta1/google_apis_ps16k/x86_64/build.prop:29-43` 记录相同.

[Android 18 Beta 1 官方发布说明](https://developer.android.com/about/versions/18/release-notes) 确认:

- 发布日期为 2026-12-03.
- 构建号是 `DP21.261120.006`.
- 年度主版本是 Android 18, API 级别 38.

这两份本地文件和官方构建号一致, 所以 `3801` 对应 Android 18 Beta 1 的证据成立.  
本轮读取的是已安装的平台包与镜像文件, 没有启动模拟器或真机执行 `getprop`.

### 反射常量的实际边界

命令:

```bash
javap -constants -classpath 'D:/SDK/Android/platforms/android-38.0-beta1/android.jar' 'android.os.Build$VERSION_CODES_FULL'
```

输出中的关键行:

```text
public static final int BAKLAVA = 3600000;
public static final int BAKLAVA_1 = 3600001;
public static final int CINNAMON_BUN = 3700000;
public static final int CINNAMON_BUN_1 = 3700001;
public static final int CINNAMON_BUN_2 = 3700002;
```

该平台包没有 `DAIFUKU` 或 API 38 的完整 SDK 常量. 最大值为 `3700002`.

## 为什么旧方法会失效

仓库 `app/src/main/java/net/imknown/android/forefrontinfo/ui/home/datasource/AndroidVersionDataSource.kt:71-84` 在非正式版上:

1. 反射 `Build.VERSION_CODES_FULL`.
2. 取数字最大的常量.
3. 用 `Build.getMajorSdkVersion()` 和 `Build.getMinorSdkVersion()` 推出预览版 API.

这条路径要求运行系统的 framework 已经声明目标版本的常量. Android 18 Beta 1 的 framework 没有 API 38 常量, 所以最大常量仍是 `CINNAMON_BUN_2`.

旧方法因此只能推出 Android 17 的 37.2, 不能推出 Android 18. 问题不在反射本身, 而在它依赖的常量集合没有超前到目标版本.

## PREVIEW_SDK_INT 的官方语义

[Android Developers 的 Build.VERSION 文档](https://developer.android.com/reference/android/os/Build.VERSION#PREVIEW_SDK_INT) 写明:

- 该字段从 API 23 开始提供.
- 它表示开发者预览修订号.
- 正式平台构建上为 0.
- 非零时, 新 API 只保证存在于对应的精确修订号.
- 应用应使用 `==`, 不应使用 `>=` 推断 API 是否存在.

[AOSP 的 Build.java](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/master/core/java/android/os/Build.java) 直接读取系统属性:

```java
public static final int PREVIEW_SDK_INT = SystemProperties.getInt(
        "ro.build.version.preview_sdk", 0);
```

所以运行时拿到 `3801` 是因为构建系统写入了这个属性, 不是 `Build.VERSION` 在运行时根据 `SDK_INT` 计算出来的.

## 年度主版本与 QPR 的区别

年度主版本是尚未发布的下一 majors 版本. 它在预览期可以保留上一正式版的 `SDK_INT`, 同时用 `PREVIEW_SDK_INT` 标识预览修订.

QPR 是已发布年度版本内的季度更新. 它的 minor API 由 `SDK_INT_FULL` 和 `VERSION_CODES_FULL` 表达. 例如:

| 版本 | SDK_INT_FULL | VERSION_CODES_FULL |
|---|---|---|
| Android 16 | 36.0 | `BAKLAVA` |
| Android 16 QPR2 | 36.1 | `BAKLAVA_1` |
| Android 17 | 37.0 | `CINNAMON_BUN` |
| Android 17 QPR1 | 37.1 | `CINNAMON_BUN_1` |
| Android 17 QPR2 | 37.2 | `CINNAMON_BUN_2` |

[Android 16 QPR2 官方公告](https://developer.android.com/blog/posts/android-16-qpr-2-is-released) 说明, 次要 SDK 版本用于在年度主版本之外提供增量 API, 并用 `SDK_INT_FULL` 与 `VERSION_CODES_FULL` 检查.

`SDK_INT_FULL` 能识别 QPR 属于哪个 minor 版本, 但不能单独区分同一 minor 的 Beta 和正式版. Beta 序号还要对照 `Build.ID` 等构建信息. 例如 [Android 17 QPR3 Beta 5 官方说明](https://developer.android.com/about/versions/17/qpr3/release-notes) 的构建号是 `DP11.261109.008`.

本轮没有取得 QPR Beta 的 `ro.build.version.preview_sdk`, 因此不判断它在 QPR Beta 上是否为 0, 也不把 `37xx` 解码成 QPR Beta 编号.

## 仓库现状与建议

`app/src/main/java/net/imknown/android/forefrontinfo/ui/others/datasource/RomDataSource.kt:21-24` 已经原样读取并展示 `CODENAME` 和 `PREVIEW_SDK_INT`. 但版本推导还没有消费 `PREVIEW_SDK_INT`.

建议按下面顺序处理:

1. 判断非正式平台时, 使用 `CODENAME != "REL"` 或 `PREVIEW_SDK_INT != 0`, 不要求 `SDK_INT` 已升到新版本.
2. 对已确认的 `PREVIEW_SDK_INT == 3801` 显示 Android 18 Beta 1.
3. 年度版本推导遇到 `38xx` 时, 把 `PREVIEW_SDK_INT / 100` 作为候选 API 级别. 在更多样本确认前, 不把除法结果无条件下推到所有未来版本.
4. QPR 继续使用 `SDK_INT_FULL` 与 `VERSION_CODES_FULL`. QPR Beta 的识别另查构建号, 不借用年度预览的 Beta 序号.
5. 保留旧反射路径作为历史预览版本的兼容逻辑, 但不能让它的失败阻止 `PREVIEW_SDK_INT` 分支生效.

## 还没核实的部分

- Android 16 和 17 各预览构建的 `PREVIEW_SDK_INT` 实际值.
- Android 18 后续 Beta 是否连续使用 `3802`, `3803`.
- Android 18 的 Canary 与 Developer Preview 是否也使用 `38xx`, 以及末尾数字是否等于公开 Beta 序号.
- Android 17 QPR3 Beta 的 `PREVIEW_SDK_INT` 与 `CODENAME` 实际值.
- 手机厂商是否修改这些属性. 应用能可靠读取平台值, 但不能保证所有厂商构建都遵循 Google 的编号.
