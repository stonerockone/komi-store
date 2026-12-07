package zed.rainxch.details.data.utils

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.HttpHeaders
import kotlinx.serialization.Serializable
import zed.rainxch.core.data.network.executeRequest

@Serializable
private data class ReadmeDirEntry(
    val name: String = "",
    val path: String = "",
    val type: String = "",
)

@Serializable
private data class ReadmeTree(
    val tree: List<ReadmeTreeEntry> = emptyList(),
    val truncated: Boolean = false,
)

@Serializable
private data class ReadmeTreeEntry(
    val path: String = "",
    val type: String = "",
)

private val readmeName = Regex("""^readme(?:[-._ ](.+))?\.md$""", RegexOption.IGNORE_CASE)

private val readmeDirs = listOf(".github", "", "docs", "doc", "readme_i18n", "i18n")

private val readmeDirHints = listOf("i18n", "readme", "translations", "translate", "locale")

internal fun readmeLanguageTags(
    currentLanguageCode: String,
    primaryLanguageCode: String,
): List<String> =
    listOf(currentLanguageCode, primaryLanguageCode)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()

internal fun normalizeReadmeTag(raw: String): String {
    val tag = raw.trim().lowercase().replace('_', '-')
    return when (tag) {
        "cn", "hans", "zh-hans" -> "zh-cn"
        "tw", "hk", "hant", "zh-hant" -> "zh-tw"
        "jp" -> "ja"
        "kr" -> "ko"
        "br" -> "pt-br"
        "ua" -> "uk"
        "in" -> "id"
        else -> tag
    }
}

internal suspend fun findLocalizedReadme(
    client: HttpClient,
    owner: String,
    repo: String,
    branch: String,
    languageTags: List<String>,
): String? {
    val wanted = languageTags.map(::normalizeReadmeTag).filter { it.isNotEmpty() }
    if (wanted.isEmpty()) return null

    return bestReadmePath(readmeCandidates(client, owner, repo, branch), wanted)
}

private suspend fun readmeCandidates(
    client: HttpClient,
    owner: String,
    repo: String,
    branch: String,
): List<String> {
    val tree =
        client
            .executeRequest<ReadmeTree> {
                get("/repos/$owner/$repo/git/trees/$branch") {
                    header(HttpHeaders.Accept, "application/vnd.github+json")
                    parameter("recursive", 1)
                }
            }.getOrNull()

    if (tree != null && !tree.truncated) {
        return tree.tree.filter { it.type == "blob" }.map { it.path }
    }

    return readmeDirs.flatMap { dir ->
        val suffix = if (dir.isEmpty()) "" else "/$dir"
        client
            .executeRequest<List<ReadmeDirEntry>> {
                get("/repos/$owner/$repo/contents$suffix") {
                    header(HttpHeaders.Accept, "application/vnd.github+json")
                    parameter("ref", branch)
                }
            }.getOrNull()
            ?.filter { it.type == "file" }
            ?.map { it.path }
            .orEmpty()
    }
}

private fun bestReadmePath(
    paths: List<String>,
    wanted: List<String>,
): String? =
    paths
        .asSequence()
        .mapNotNull { path ->
            val tag =
                readmeName.find(path.substringAfterLast('/'))?.groupValues?.getOrNull(1)
                    ?: return@mapNotNull null
            val languageRank = wanted.indexOf(normalizeReadmeTag(tag))
            if (languageRank < 0) {
                null
            } else {
                ReadmeCandidate(
                    languageRank = languageRank,
                    directoryRank = directoryRank(path),
                    pathLength = path.length,
                    path = path,
                )
            }
        }.minWithOrNull(
            compareBy({ it.languageRank }, { it.directoryRank }, { it.pathLength }),
        )?.path

private data class ReadmeCandidate(
    val languageRank: Int,
    val directoryRank: Int,
    val pathLength: Int,
    val path: String,
)

private fun directoryRank(path: String): Int {
    val dir = path.substringBeforeLast('/', "")
    return when {
        dir.isEmpty() -> 0
        dir == ".github" -> 1
        dir == "docs" || dir == "doc" -> 2
        readmeDirHints.any { dir.contains(it, ignoreCase = true) } -> 3
        !dir.contains('/') -> 4
        else -> 5
    }
}
