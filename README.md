# SFA修改版

SFA网络代理工具修改版，可实时查看网络活动，驾驶舱式仪表，快速切换模式。

## 特性

- 驾驶舱式首页仪表，实时查看网络活动
- 直连 / 规则 / 全局 三种模式快速切换
- 节点快捷切换与延迟显示
- 服务启停控件
- 应用名称与启动器图标修改

## 下载

- 安装包：仓库根目录 `SFA-1.14.apk`，或前往 [Releases](../../releases) 下载
- 应用版本：1.14.11（versionCode 763）
- 应用包名：`io.nekohasekai.sfa.cockpit`
- 目标 ABI：arm64-v8a

## 源码

本仓库源码基于 [SagerNet/sing-box-for-android](https://github.com/SagerNet/sing-box-for-android) 1.14.11 修改，核心为 [sing-box](https://github.com/SagerNet/sing-box) v1.14.11。

`app/libs/libbox.aar` 为构建所需的 sing-box Android 核心预编译依赖，包内包含 arm64-v8a 原生库。

### 构建

1. 使用 Android Studio 打开工程根目录。
2. 使用 JDK 17，并安装工程所需 Android SDK（compileSdk 37）及 NDK（28.0.13004108）。首次构建需要联网下载 Gradle 依赖。
3. 在工程根目录运行：

   ```
   ./gradlew :app:assembleOtherRelease
   ```

4. 构建输出位于 `app/build/outputs/apk/other/release/`，选择文件名含 arm64-v8a 的 APK。

Release 变体需自行配置签名（`KEYSTORE_PATH`、`KEYSTORE_PASS`、`ALIAS_NAME`、`ALIAS_PASS`）。本仓库不包含任何 JKS/keystore 文件、签名密码或个人密钥。

## 许可

遵循工程内 LICENSE（GPL-3.0）及各依赖组件的上游许可证。
