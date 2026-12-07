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

### 3. Separate package name so both builds coexist

`androidApp/build.gradle.kts` sets `applicationId = "zed.rainxch.githubstore.custom"`
and `InstallerCategory` lists that id next to the upstream one, so this build
installs alongside the upstream release and its own installs are still classified
as coming from an app store. Release builds are signed with a local key, so the
two never upgrade each other. Both builds register the `githubstore://` deep link
scheme, so Android asks which one to open when a link is tapped.

### 4. Self-update follows this fork

`GithubStoreApp` registers the running build as an installed app. Upstream points
that entry at `komi-store/komi-store`; here it points at `stonerockone/komi-store`
with this build's signing fingerprint, so an update check looks at this fork's
releases instead of offering the upstream APK, which carries a different
signature. `repairSelfRepoLink` corrects an auto-registered entry (`InstallSource.THIS_APP`)
that still points at upstream, which is how a build installed before this change
migrates. An entry the user linked by hand (`InstallSource.MANUAL`) is left alone:
that repo is the one the update check uses. The About screen's source link and the
Feedback issue target point here as well.

### 5. Link-app sheet no longer sticks after a failed attempt

Selecting an asset in "link app to repo" locks the sheet while the link is being
written. A failed write left `linkSelectedAsset` set, so every row stayed
disabled until the sheet was reopened. The failure path clears it now, and opening
the asset step clears any leftover selection.

## Builds

Builds from this fork are tagged `<upstream-tag>-custom.<n>`, for example
`v1.9.4-custom.1`. They are signed with a different key than the upstream release,
so they cannot upgrade an installed upstream build in place.

## License

Inherits the upstream license, see [LICENSE](LICENSE). All upstream copyrights
remain with their respective authors.
