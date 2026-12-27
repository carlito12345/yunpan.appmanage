# 应用管家 · 车机 UI 扩展

本仓库由 carlito 维护，包含应用管家的原创车机 UI 扩展与本地构建、包名及图标定制工具。carlito 有权再许可的原创代码适用 [MIT 许可证](LICENSE)。既有 Apache-2.0 授权与第三方许可按各自的 [许可证和声明](NOTICE) 保留。完整应用由使用者在有权使用的本地 APK 上集成。

- 车机扩展以 R9 局域网互传修复与 R18 车机界面为基础，已适配应用管家 `1.9.3`（构建 `1938`）。[原定制仓库](https://github.com/carlito12345/yunpan.appmanage)
- 原应用由应用管家社区发布，腾讯频道为 `updata3927`。[原应用社区](https://pd.qq.com/s/7eyokceit?b=5)
- 构建依赖、字体和界面素材的来源及许可证见 [第三方来源](docs/THIRD_PARTY.md)。

## 特性

- 1440×1920 与横屏适配：自定义常用功能、主题及分区设置。
- 静态、视频和粒子壁纸，面板透明度、渐变和流光边框、液态玻璃及遥控器焦点导航。
- 网络双窗格、连接类型布局、大二维码及横竖屏操作区域。
- 原应用继续处理云盘认证、文件传输和授权。扩展通过原界面控件和回调接入。

## 构建源码

需要 JDK 17、Android SDK 平台 36、Gradle 与 Python 3。请自行在仓库之外准备您有权使用的原应用 APK 及其本地解包资源，不提交、不从本仓库下载原应用。将环境变量 `ANDROID_SDK_ROOT`（或 `ANDROID_HOME`）指向本地 SDK，`CARUI_DECODED_RES` 指向本地解包后含 `values/public.xml` 与 `layout/` 的资源目录；如需指定 Python，可用 `CARUI_PYTHON`。Windows 示例：

```powershell
$env:ANDROID_SDK_ROOT = '<本地 Android SDK 目录>'
$env:CARUI_DECODED_RES = '<获准使用的本地 decoded/res 目录>'
$env:CARUI_PYTHON = 'python'
gradle -p car-ui compileJava
```

构建从本地资源生成 `build/generated-main/.../ResourceIndex.java`，不提交原应用的资源索引。产物是 UI 扩展 Java 类而非 APK。与原应用的接线、签名及安装须另行具备授权和本地集成环境。原作者的完整 APK 及接线/打包私有工作区不在此候选。若来源海报未获独立授权，默认仅显示来源文字和公开社区链接，不分发海报图片。

## 测试与验收

`car-ui/src/integrationTest/` 保存历史集成测试。启用这些测试需要获准使用的对应版本 APK、解包资源、JADX 本地导出及 AndroidX 缓存。1938 版已通过原创 Java 编译、APK 签名和包内静态校验，设备运行验收待完成。[集成测试](car-ui/README.md) · [校验记录](docs/RELEASE.md)

## 本地包名与图标定制

对有权使用的兼容 APK，可在本地生成自定义包名及图标的签名副本。工具接收用户指定的安装包和签名材料。[使用方法](car-ui/PACKAGE_VARIANTS.md)

## 发布边界

- 公开内容包括原创代码、独立许可的素材、项目赞助图和公开证书。原 APK、反编译件、原生库、嵌入插件 APK 和签名私钥由使用者在本地保管。
- 不提交设备地址、标识、登录信息、截图/XML、真实媒体 URI 或构建私密目录。
- 公开源码随 [文件清单](SOURCE-MANIFEST.json) 提供。旧版验证记录和原始集成输入由维护者在私有工作区归档。

## 公签证书与 Release

随源码提供可用于验签的 [公签 X.509 公钥证书](car-ui/platform.x509.pem)。证书 DER SHA-256 为 `c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8`。1938 公签候选和历史 R9 的校验记录见 [Release 与签名](docs/RELEASE.md)。

贡献请查看 [CONTRIBUTING](CONTRIBUTING.md)，私密问题按 [SECURITY](SECURITY.md) 处理。

## 自愿赞助

如果这个项目对你有帮助，欢迎通过 [支持项目](docs/SUPPORT.md) 自愿赞助维护工作（支付宝 / 微信）。赞助完全自愿，不是使用、安装、激活、更新或取得任何额外功能的条件，不影响 MIT 许可证授予的权利。

## 引用仓库与来源

请参阅 [THIRD_PARTY.md](THIRD_PARTY.md) 中的原项目、第三方仓库、许可证和分发边界。
