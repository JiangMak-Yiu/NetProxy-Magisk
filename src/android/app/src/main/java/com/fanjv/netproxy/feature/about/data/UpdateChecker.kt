package com.fanjv.netproxy.feature.about.data

import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

/** 发布清单：nightly 每次构建都会重写这个文件，App 只认 versionCode 单调递增。 */
@Serializable
internal data class UpdateManifest(
    val versionName: String = "",
    val versionCode: Int = 0,
    val apk: String = "",
    val sha: String = "",
    val builtAt: String = "",
)

/** 可用的新版本：安装包直链 + 展示用版本号。 */
internal data class AppUpdate(
    val versionName: String,
    val versionCode: Int,
    val downloadUrl: String,
)

/**
 * 检测 GitHub Releases 上的最新管理器安装包。
 *
 * 用的是 nightly tag 下的 `manager-update.json` 固定地址：发布流程每次都会重建 nightly tag，
 * 所以这个 URL 永远指向最新一份清单，不必解析 GitHub API，也不会撞匿名 API 限流。
 */
internal object UpdateChecker {
    const val RELEASES_URL = "https://github.com/JiangMak-Yiu/NetProxy-Magisk/releases/tag/nightly"

    private const val BASE_URL = "https://github.com/JiangMak-Yiu/NetProxy-Magisk/releases/download/nightly/"
    private const val MANIFEST_URL = BASE_URL + "manager-update.json"

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    /** 返回 null 表示已是最新；失败时 Result 为 [Result.failure]。 */
    suspend fun check(
        currentVersionCode: Int,
        manifestUrl: String = MANIFEST_URL,
    ): Result<AppUpdate?> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(manifestUrl)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("HTTP ${response.code}")
                val manifest = json.decodeFromString(UpdateManifest.serializer(), response.body.string())
                if (manifest.versionCode <= currentVersionCode || manifest.apk.isBlank()) {
                    null
                } else {
                    AppUpdate(
                        versionName = manifest.versionName.ifBlank { manifest.apk },
                        versionCode = manifest.versionCode,
                        downloadUrl = BASE_URL + manifest.apk,
                    )
                }
            }
        }
    }
}
