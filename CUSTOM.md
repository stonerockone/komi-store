# Custom fork notes

This repository is a fork of [komi-store/komi-store](https://github.com/komi-store/komi-store).
It follows upstream and adds a small set of local changes on top. The upstream
project and its maintainers are not responsible for anything in this fork.

## Branch model

| Branch | Role |
| --- | --- |
| `main` | Mirror of `upstream/main`. Never receives local commits. |
| `custom` | Long-lived branch holding the changes listed below. Build from here. |

`.github/workflows/sync-upstream.yml` runs daily: it fast-forwards `main` from
upstream, then merges `upstream/main` into `custom`. If the merge conflicts the job
aborts before pushing, so `custom` always stays buildable, and an issue is opened
here instead.

## Changes

### 1. Prefer a localized README on the details screen

Upstream renders the author's default `README.md` regardless of the app language.
This fork resolves the README against the app language first:

1. `README.zh-CN.md`, `README.zh-cn.md`, `README.zh_CN.md`, `README.zh-Hans.md`
2. `README.zh.md`, `README.ZH.md`, `README-zh.md`
3. `README.CN.md`, `README_CN.md`, `README.cn.md`
4. `README.md` (fallback, same as upstream)

Candidates are looked up in `.github/`, the repository root, `docs/` and `doc/`.
Hits and misses are cached, so a repo without a translation is not re-probed on
every open.

Files touched:

- `feature/details/data/src/commonMain/kotlin/zed/rainxch/details/data/utils/ReadmeLocalizationHelper.kt`
- `feature/details/data/src/commonMain/kotlin/zed/rainxch/details/data/repository/DetailsRepositoryImpl.kt`

### 2. Language links inside a README (planned)

Tapping a link to a sibling README should open that file in the in-app viewer
instead of starting a translation or handing the URL to the browser. Tracked
upstream in [komi-store/komi-store#1285](https://github.com/komi-store/komi-store/issues/1285).

## Builds

Builds from this fork are tagged `<upstream-tag>-custom.<n>`, for example
`v1.9.4-custom.1`. They are signed with a different key than the upstream release,
so they cannot upgrade an installed upstream build in place.

## License

Inherits the upstream license, see [LICENSE](LICENSE). All upstream copyrights
remain with their respective authors.
