# 来源与第三方依赖

## 项目来源

- **原创车机 UI、适配与构建工具**由 carlito 维护，包含 R9 和 R18 的适用实现以及 1938 版适配。作者有权授权的原创部分适用 MIT。[原定制仓库](https://github.com/carlito12345/yunpan.appmanage)
- **原应用管家**：应用管家社区官方【应用管家】，来源 [官方社区](https://pd.qq.com/s/7eyokceit?b=5)。本项目不是原作者源码，未包含原 APK、原业务代码或其反编译资源；用户自行按授权获取原应用和本地构建输入。

## 工具链及可选集成测试依赖

| 名称 | 来源 | 许可 / 说明 |
|---|---|---|
| Android SDK / Android Framework | [AOSP frameworks/base](https://android.googlesource.com/platform/frameworks/base/) | 本地 SDK 构建输入，不随项目分发；按 SDK 和所用组件各自条款 |
| AndroidX RecyclerView | [androidx/androidx](https://github.com/androidx/androidx) | Apache-2.0；集成环境引用，不随候选捆绑 |
| Robolectric 4.17 | [robolectric/robolectric](https://github.com/robolectric/robolectric) | MIT；可选历史集成测试依赖 |
| JUnit 4.13.2 | [junit-team/junit4](https://github.com/junit-team/junit4) | EPL-1.0；可选历史集成测试依赖 |

依赖的传递组件以其发布版本实际附带的许可证为准。各依赖原许可证和版权声明不因本项目 MIT 声明而改变。未随本候选分发的原应用输入和第三方素材不受本项目许可授权。

具体构建/测试依赖版本、公开签名证书来源及原仓库基线的详细清单见 [docs/THIRD_PARTY.md](docs/THIRD_PARTY.md)。更多见 [NOTICE](NOTICE)、[MIT](LICENSE)、[原 Apache-2.0](LICENSES/Apache-2.0.txt)。
