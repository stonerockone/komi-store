# Komi Store（定制版）

> 本仓库是 [komi-store/komi-store](https://github.com/komi-store/komi-store) 的个人 fork，
> 仅供自用定制与测试。上游项目及其维护者不对本仓库的任何内容负责。
> 上游 README 原文快照见 [UPSTREAM-README.md](UPSTREAM-README.md)。

一个跨平台的开源应用商店，聚合 GitHub、Codeberg、Forgejo 上发布的软件。
上游功能说明见 [上游仓库](https://github.com/komi-store/komi-store)。

## 与上游的区别

| 编号 | 改动 | 说明 |
| --- | --- | --- |
| 1 | 详情页优先加载本地化 README | 按应用语言在整个仓库内查找 `README.zh-CN.md`、`README_zh_CN.md`、`README.zh-Hans.md`、`README_CN.md` 等变体（含 `readme_i18n/`、`docs/` 等子目录），找不到才回退作者默认的 `README.md` |
| 2 | 可与官方版共存 | 包名为 `zed.rainxch.githubstore.custom`，应用名 `Komi Store (Custom)`，签名独立，两个版本互不覆盖 |
| 3 | 检查更新指向本 fork | 自动注册的自身条目指向本仓库，不再提示官方新版；手动链接过的仓库保持你的选择 |
| 4 | 链接应用面板修复 | 「链接到仓库」选择安装包失败后不再卡死，可直接重试并显示错误原因 |

实现细节见 [CUSTOM.md](CUSTOM.md)。

## 更新记录

### v1.9.4-custom.1 · 2026-12-07

- 详情页按应用语言选择 README，覆盖子目录中的中文文档（如 immich 的 `readme_i18n/README_zh_CN.md`）
- 新增共存包名与独立签名，可与官方版同时安装
- 自身更新检查改指向本 fork，避免拉到签名不同的官方包
- 修复「链接应用到仓库」首次进入时无法选中安装包的问题
- 首个自建发布：Android APK，以及 Windows / macOS / Linux 桌面安装包

## 关于本仓库的定制

- 所有定制改动在 `custom` 分支上累积；`main` 只做上游镜像，不承载本地提交。
- 上游更新由 `.github/workflows/sync-upstream.yml` 每天自动合入 `custom`，冲突时中断并提 issue，不会带半成品继续。
- 定制代码由 AI 生成并人工验证：每一版都在本机完成编译、单元测试、detekt、konsist 检查；**目前仅 Android 端做过真机人工验证**，桌面端（Windows / macOS / Linux）为云端构建产物，尚未实机人工验证。
- 发布包使用仓库自有的签名密钥，与官方签名不同，因此无法覆盖安装官方版本。

## 下载

见 [Releases](https://github.com/stonerockone/komi-store/releases)。

## 许可

继承上游许可证，见 [LICENSE](LICENSE)。所有上游版权归其作者所有。
