package com.fanjv.netproxy.feature.about.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import com.fanjv.netproxy.BuildConfig
import com.fanjv.netproxy.R
import com.fanjv.netproxy.feature.about.data.AppUpdate
import com.fanjv.netproxy.feature.about.data.UpdateChecker
import com.fanjv.netproxy.navigation.LocalNavigator
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 关于页入口：组装静态展示状态、检测更新动作与更新弹窗。 */
@Composable
internal fun AboutScreen() {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var checking by remember { mutableStateOf(false) }
    var upToDate by remember { mutableStateOf(false) }
    var pendingUpdate by remember { mutableStateOf<AppUpdate?>(null) }

    val linksHtml = stringResource(
        id = R.string.about_source_code,
        "<b><a href=\"https://github.com/Fanju6/NetProxy-Magisk\">GitHub</a></b>",
        "<b><a href=\"https://t.me/NetProxy_Magisk\">Telegram</a></b>",
    )
    val idleSummary = stringResource(R.string.about_update_summary_idle)
    val checkingSummary = stringResource(R.string.about_update_checking)
    val upToDateSummary = stringResource(R.string.about_update_up_to_date)
    // 在 composition 里取到格式串再替换，避免在协程里用 Context.getString（lint: LocalContextGetResourceValueCall）。
    val failedFormat = stringResource(R.string.about_update_check_failed)

    AboutScreenMiuix(
        state = AboutUiState(
            title = stringResource(R.string.about),
            appName = stringResource(R.string.app_name),
            versionName = BuildConfig.VERSION_NAME,
            kernelTitle = stringResource(R.string.about_kernel),
            kernelVersion = BuildConfig.SING_BOX_VERSION,
            updateTitle = stringResource(R.string.about_update_title),
            updateSummary = when {
                checking -> checkingSummary
                upToDate -> upToDateSummary
                else -> idleSummary
            },
            updateChecking = checking,
            links = extractLinks(linksHtml),
        ),
        actions = AboutScreenActions(
            onBack = dropUnlessResumed { navigator.pop() },
            onOpenLink = uriHandler::openUri,
            onCheckUpdate = {
                if (!checking) {
                    checking = true
                    scope.launch {
                        val result = UpdateChecker.check(BuildConfig.VERSION_CODE)
                        checking = false
                        result.fold(
                            onSuccess = { update ->
                                if (update == null) {
                                    upToDate = true
                                    Toast.makeText(context, upToDateSummary, Toast.LENGTH_SHORT).show()
                                } else {
                                    upToDate = false
                                    pendingUpdate = update
                                }
                            },
                            onFailure = { failure ->
                                val reason = failure.message ?: failure.javaClass.simpleName
                                Toast.makeText(
                                    context,
                                    failedFormat.replace("%1\$s", reason),
                                    Toast.LENGTH_LONG,
                                ).show()
                            },
                        )
                    }
                }
            },
        ),
    )

    val update = pendingUpdate
    if (update != null) {
        OverlayDialog(
            show = true,
            title = stringResource(R.string.about_update_title),
            onDismissRequest = { pendingUpdate = null },
            insideMargin = DpSize(0.dp, 24.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.about_update_found, update.versionName),
                    style = MiuixTheme.textStyles.body1,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    TextButton(
                        text = stringResource(R.string.about_update_close),
                        modifier = Modifier.weight(1f),
                        onClick = { pendingUpdate = null },
                    )
                    TextButton(
                        text = stringResource(R.string.about_update_download),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        onClick = {
                            pendingUpdate = null
                            uriHandler.openUri(update.downloadUrl)
                        },
                    )
                }
            }
        }
    }
}
