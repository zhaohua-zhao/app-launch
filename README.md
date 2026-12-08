# AppLauncher 应用启动器

一个基于 Kotlin + Jetpack Compose 的 Android 应用启动器。启动后展示本机已安装应用，支持拼音排序、列表/网格视图、字母索引快速跳转，以及近 30 天常用应用切换。

当前版本：**1.0.12**（versionCode 12）

## 功能特性

### 全部应用

- 读取本机已安装且带启动入口的应用，按应用名称拼音 A-Z 排序，非字母/汉字归入 `#` 分组。
- 列表模式：一行一个应用，显示图标与名称。
- 网格模式：一行多个图标，可开关是否显示应用名称。
- 页面左右两侧均有 A-Z + `#` 字母索引条，支持点击和上下滑动；滑动时中央弹出字母气泡。
- 可开关字母分组头。
- 点击应用启动；长按弹出快捷菜单，支持「应用信息」「卸载」。
- 缓存优先加载，图标异步加载，避免列表首次打开卡顿。
- 空状态和加载失败状态均有提示与重试入口。

### 近期应用

- 在全部应用页左右滑动即可切换到近期应用页，右滑返回。
- 只显示近 30 天打开过的应用。
- 按打开次数从高到低排序，并显示使用次数。
- 优先使用系统使用记录统计所有应用的打开次数；需要授予「使用情况访问权限」。
- 未授权时退化为统计从本启动器内点击打开的应用，页面内提供授权入口。

## 技术栈

| 项目 | 版本 |
| --- | --- |
| Kotlin | 1.9.22 |
| Android Gradle Plugin | 8.2.2 |
| Gradle Wrapper | 8.4 |
| Jetpack Compose BOM | 2024.02.00 |
| Compose Compiler | 1.5.8 |
| TinyPinyin | 2.0.3 |
| Kotlin Coroutines | 1.7.3 |
| minSdk / targetSdk / compileSdk | 26 / 34 / 34 |
| JDK | 17 |

依赖仓库配置见 `settings.gradle.kts`，包含 Google Maven、Maven Central、阿里云镜像与 JitPack。

## 目录结构

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/applaunch/
│   ├── MainActivity.kt                  # 页面入口与窗口尺寸设置
│   ├── data/
│   │   ├── AppInfo.kt                   # 应用信息模型与缓存序列化模型
│   │   ├── AppCache.kt                  # 应用列表本地缓存
│   │   ├── AppRepository.kt             # 应用扫描、图标加载、启动、使用记录统计
│   │   ├── AppSettings.kt               # 显示模式等用户设置
│   │   ├── AppUsageStore.kt             # 本地启动记录（降级数据源，保留 30 天）
│   │   └── RecentAppInfo.kt             # 近期应用信息模型
│   ├── ui/
│   │   ├── AppLauncherScreen.kt         # 主界面与分页、近期应用页
│   │   ├── components/                  # 应用项、字母索引条等组件
│   │   └── theme/                       # 主题与颜色
│   ├── util/PinyinUtil.kt               # 汉字转拼音、首字母提取
│   └── viewmodel/AppLauncherViewModel.kt
└── res/                                  # 资源文件
```

## 构建说明

### 环境要求

- JDK 17
- Android SDK Platform 34
- Android SDK Build Tools 34.0.0
- Android SDK Command Line Tools（用于安装 SDK 组件）
- Gradle 8.4（通过 `./gradlew` 自动下载）

### 配置 SDK 路径

在工程根目录创建 `local.properties`（已被 Git 忽略）：

```properties
sdk.dir=/path/to/Android/Sdk
```

### 配置 release 签名

`app/build.gradle.kts` 会读取 `app/keystore.properties`，因此构建前需要准备签名文件。两者均已被 Git 忽略，不会提交到仓库。

生成密钥库示例：

```bash
keytool -genkeypair -v -storetype JKS \
  -keystore app/release-keystore.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias applaunch
```

然后在 `app/keystore.properties` 中填写：

```properties
storeFile=release-keystore.jks
storePassword=你的密钥库密码
keyAlias=applaunch
keyPassword=你的密钥密码
```

### 编译命令

```bash
# Debug 包
./gradlew assembleDebug

# Release 包（签名）
./gradlew assembleRelease

# 自动递增版本并输出带版本号的 APK
./build-release.sh
```

产物位置：

- Gradle 输出：`app/build/outputs/apk/release/app-release.apk`
- `build-release.sh` 输出：工程根目录 `app-launcher-v1.0.x.apk`

## 权限说明

| 权限 | 用途 |
| --- | --- |
| `QUERY_ALL_PACKAGES` | Android 11+ 读取本机已安装应用列表所必需 |
| `PACKAGE_USAGE_STATS` | 读取近 30 天应用使用记录；属于特殊权限，需要用户在系统设置中手动授予 |

授予路径：系统设置 → 安全/隐私 → 使用情况访问 → 找到「应用启动器」并允许。

## 备注

- 使用记录统计以应用进入前台的事件次数作为“打开次数”。
- 近期应用数据会在切换到该页面及页面重新可见时刷新。
- 项目默认使用阿里云 Maven 镜像加速依赖下载，可按需改回官方仓库。
