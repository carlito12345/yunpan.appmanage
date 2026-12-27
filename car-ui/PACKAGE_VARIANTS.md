# 包名与图标定制

使用已有授权的兼容 APK 生成一个签名副本。指定自己有权使用的包名，按需提供图标。工具保留原有组件类名和权限检查，同时更新与包名关联的资源及 provider 标识。

需要 Python 3、JDK 17 和含 `zipalign`、`apksigner.jar` 的 Android SDK Build Tools。通过 `JAVA_HOME` 和 `ANDROID_SDK_ROOT` 配置工具位置。签名输入放在仓库外。

```powershell
python car-ui/repackage_apk.py --input <本地兼容APK> --package com.example.appmanager.carui --key <本地PKCS8签名文件> --cert <配套公开证书> --output-dir <本地输出目录>
```

多包名可重复指定 `--package`。使用 `--icon` 可传入 PNG、JPEG、WebP 或只含一张图的 ZIP。Windows 图形入口为 `OneClickPackage.ps1`，用户配置保存在本地 `repackage.local.json`。第一次运行会按 [固定哈希](repackage-deps.json) 校验 dexlib2 和 Guava。

工具保留源文件，并将签名 APK 及校验报告写入输出目录。1938 版验证范围为兼容 APK、包名和图标定制。加固方案与历史发行档案由维护者单独保存。
