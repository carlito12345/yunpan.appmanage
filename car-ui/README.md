# UI 扩展开发与历史集成测试

源码位于 `src/main/java/com/yunpan/appmanage/carui/`。

`generate_layouts.py` 只读本地获准原资源，计算布局策略及资源映射，生成的 Java 与覆盖报告都写入 `build/`。它不修改原 APK，也不包含原应用资源。请使用根 README 的编译命令。

## 本地历史集成测试（非默认）

以下操作只在您自行准备并有权使用原应用及资源的本地环境进行。不要上传这些输入或测试生成的原应用适配件。

1. 按根 README 设置 SDK、Python 及 `CARUI_DECODED_RES`。
2. 将 `CARUI_ORIGINAL_APK` 指向仓库外原 APK，将 `CARUI_DECOMPILED_JAVA` 指向同一版本的本地 JADX `sources` 目录。行绑定夹具按 R18 的 `y9` 布局生成，其他版本需要重新核对。
3. 在 Gradle 缓存中准备 AndroidX ConstraintLayout 2.0.1、RecyclerView 1.1.0、Core 1.13.1、CustomView 1.1.0、ConstraintLayout Solver 2.0.1、Collection 1.1.0，以及 Kotlin Stdlib 1.9.22 (AAR/JAR)；可通过本地 Gradle 依赖下载。非默认缓存使用 `GRADLE_USER_HOME`。
4. 运行 `python car-ui/prepare_test_resources.py`、`python car-ui/prepare_binding_tests.py`，生成本地 `build/test-*`。这些测试材料不得提交。
5. 运行 `gradle -p car-ui test -PcaruiIntegrationTests=true`。

历史测试使用原资源、控制器测试替身及本地原始绑定方法。历史宠物素材测试还需要对应的私有测试素材。测试生成文件、设备报告和截图保存在本地测试目录。包名工具的单元测试可通过 `CAR_UI_TEST_APK` 指定获准的真实兼容包后独立运行 `python car-ui/test_repackage.py`。
