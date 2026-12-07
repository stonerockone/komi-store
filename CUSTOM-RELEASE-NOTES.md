## 相对上游 v1.9.4 的改动

- 详情页按应用语言选择 README：在整个仓库内查找 `README.zh-CN.md` / `README.zh_CN.md` / `README.zh-Hans.md` / `README_CN.md` 等变体，包含 `readme_i18n/`、`docs/` 等子目录（例如 immich），找不到才回退作者默认的 `README.md`
- 新增共存包名 `zed.rainxch.githubstore.custom`（应用名 `Komi Store (Custom)`），可与官方版同时安装
- 自身更新检查指向本 fork，不再提示签名不同的官方包；手动链接过的仓库保持用户选择
- 修复「链接应用到仓库」首次进入时无法选中安装包的问题（失败后可直接重试）

## 安装

- **Android**：`komi-store-<tag>-android.apk`。与官方版可并存，首次安装需允许「安装未知应用」。
- **Windows**：exe / msi 未做代码签名，SmartScreen 提示时选「更多信息 → 仍要运行」；另有便携 zip。
- **macOS**：dmg 未签名、未公证。安装后执行 `xattr -dr com.apple.quarantine /Applications/Komi-Store.app`，或在系统设置 → 隐私与安全性里允许。
- **Linux**：deb / rpm / AppImage / Arch 包按发行版选择。

## 验证范围

定制代码由 AI 生成并人工验证。每一版都在本机完成编译、单元测试、detekt、konsist 检查；**目前仅 Android 端经过真机人工验证**，Windows / macOS / Linux 为云端构建产物，尚未在实机人工验证。发布包使用独立签名密钥，无法覆盖安装官方版本。
