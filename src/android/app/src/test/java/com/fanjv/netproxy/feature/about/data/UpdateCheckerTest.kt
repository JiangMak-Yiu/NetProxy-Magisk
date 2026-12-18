package com.fanjv.netproxy.feature.about.data

import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 更新清单的解析与 versionCode 比较；用 MockWebServer 灌真实 JSON 形状。 */
class UpdateCheckerTest {

    private val manifest = """
        {"versionName":"8.6.3-ci.abc1234","versionCode":1200,"apk":"NetProxy-8.6.3-ci.abc1234.apk",
         "sha":"abc1234deadbeef","builtAt":"2026-12-18 10:00:00"}
    """

    @Test
    fun newerManifestReportsDownloadUrl() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse(body = manifest))
            server.start()
            val url = server.url("/manager-update.json").toString()
            val update = UpdateChecker.check(currentVersionCode = 1180, manifestUrl = url).getOrThrow()
            assertEquals("8.6.3-ci.abc1234", update?.versionName)
            assertEquals(1200, update?.versionCode)
            assertTrue(update!!.downloadUrl.endsWith("/nightly/NetProxy-8.6.3-ci.abc1234.apk"))
        }
    }

    @Test
    fun sameOrOlderVersionCodeIsUpToDate() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse(body = manifest))
            server.enqueue(MockResponse(body = manifest))
            server.start()
            val url = server.url("/manager-update.json").toString()
            assertNull(UpdateChecker.check(currentVersionCode = 1200, manifestUrl = url).getOrThrow())
            assertNull(UpdateChecker.check(currentVersionCode = 1300, manifestUrl = url).getOrThrow())
        }
    }

    @Test
    fun blankApkAssetIsTreatedAsUpToDate() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse(body = """{"versionName":"9.0.0","versionCode":9999,"apk":""}"""))
            server.start()
            val url = server.url("/manager-update.json").toString()
            assertNull(UpdateChecker.check(currentVersionCode = 1, manifestUrl = url).getOrThrow())
        }
    }

    @Test
    fun unreachableManifestFailsInsteadOfClaimingAnUpdate() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse(code = 404, body = "not found"))
            server.start()
            val url = server.url("/manager-update.json").toString()
            val failure = UpdateChecker.check(currentVersionCode = 1, manifestUrl = url).exceptionOrNull()
            assertTrue(failure is IllegalStateException || failure is java.io.IOException)
            assertTrue(failure!!.message!!.contains("404"))
        }
    }
}
