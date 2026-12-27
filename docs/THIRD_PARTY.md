# 来源与第三方依赖

## 项目来源

| 部分 | 来源 / 授权边界 |
| --- | --- |
| 车机 UI 定制及原创测试/工具 | R9、R18 的适用源码与 1938 版适配。carlito 有权授权的原创部分适用 [MIT](../LICENSE)，此前授予的 Apache-2.0 权利及各单独声明继续有效。[定制仓库](https://github.com/carlito12345/yunpan.appmanage) |
| 既有 Apache-2.0 声明 | [原许可证文本](../LICENSES/Apache-2.0.txt) 自原仓库保留；保留 [NOTICE](../NOTICE)。 |
| 原应用 | [应用管家社区官方【应用管家】](https://pd.qq.com/s/7eyokceit?b=5)，腾讯频道 updata3927。原应用作者权利独立于定制作者；原 APK、反编译代码、资源、原生库、嵌入插件、海报未纳入开源候选。 |
| 公签 X.509 公钥证书 | 原仓库证书，与 AOSP `platform` 测试证书的 DER 指纹一致。用于核对签名身份。[证书](../car-ui/platform.x509.pem) · [AOSP 来源](https://android.googlesource.com/platform/build/+/a246685/target/product/security/) |

## 随附界面素材

| 部分 | 来源与许可 |
| --- | --- |
| Grok Ball 动画帧 | TyCoding，上游 `de368ce3acdc5a70e871ee46ebbe8f60b11d3d6a`。保留 [来源说明](../car-ui/src/main/assets/carui/pets/grok/SOURCE.txt) 与 [上游 MIT](../car-ui/src/main/assets/carui/pets/grok/LICENSE.txt)。 |
| 液态玻璃 shader | Kyant 的 AndroidLiquidGlass，来源 `e09a0cb02de6d566c9de0070fcd3329d759ea005`。[NOTICE](../car-ui/src/main/assets/carui/liquid/NOTICE.txt) · [Apache-2.0](../car-ui/src/main/assets/carui/liquid/Apache-2.0.txt) |
| Android 11 液态玻璃兼容效果 | GD Desktop 与 YeMotion 的适配实现。保留叶动源码的版权与许可。[YeMotion 声明](../car-ui/src/main/assets/carui/liquid/YeMotion-MIT.txt) |
| DM Sans、Manrope、Space Grotesk | 按各自的 SIL OFL 1.1 分发。[DM Sans](../car-ui/src/main/assets/carui/glass/dm-sans-OFL.txt) · [Manrope](../car-ui/src/main/assets/carui/glass/manrope-OFL.txt) · [Space Grotesk](../car-ui/src/main/assets/carui/glass/space-grotesk-OFL.txt) |

## 外部构建与历史测试依赖

本候选不包含这些依赖的源码或二进制。以下版本从候选的构建配置及测试资源准备脚本取得；不是未经验证的整包依赖许可证清单。由开发者从官方渠道取得，与各自依赖发布物的许可证、NOTICE 及间接依赖声明一并保留；若以后把依赖嵌入发行包，需按实际组件重新审计。

| 依赖 / 版本 | 官方来源 |
| --- | --- |
| Android SDK platform 36 / Android API | [Android Developers SDK](https://developer.android.com/studio)；SDK 不随仓库分发。 |
| Robolectric 4.17（本地测试） | [robolectric/robolectric](https://github.com/robolectric/robolectric) |
| JUnit 4.13.2（本地测试） | [junit-team/junit4](https://github.com/junit-team/junit4) |
| AndroidX ConstraintLayout 2.0.1 / ConstraintLayout Solver 2.0.1（本地测试资源） | [androidx/constraintlayout](https://github.com/androidx/constraintlayout) |
| AndroidX RecyclerView 1.1.0、Core 1.13.1、CustomView 1.1.0、Collection 1.1.0（本地测试资源） | [AndroidX 官方源码](https://android.googlesource.com/platform/frameworks/support/) |
| Kotlin Stdlib 1.9.22（本地历史测试依赖） | [JetBrains/kotlin](https://github.com/JetBrains/kotlin) |
| 包名定制的 dexlib2 3.0.9 与 Guava 33.4.0-jre | 本地工具按固定哈希获取，分别保留上游 BSD 风格许可和 Apache-2.0。详见 [工具依赖声明](../car-ui/THIRD_PARTY_PACKAGE_TOOLS.txt)。 |

本地从获准使用的原应用生成的资源映射、测试材料和任何本地输入不属于可公开源码，不纳入 MIT 授权或源码发布清单。
