package com.fanjv.netproxy.feature.about.presentation

import androidx.compose.runtime.Immutable

@Immutable
internal data class AboutUiState(
    val title: String,
    val appName: String,
    val versionName: String,
    val kernelTitle: String,
    val kernelVersion: String,
    val updateTitle: String,
    val updateSummary: String,
    val updateChecking: Boolean,
    val links: List<AboutLink>,
)

@Immutable
internal data class AboutScreenActions(
    val onBack: () -> Unit,
    val onOpenLink: (String) -> Unit,
    val onCheckUpdate: () -> Unit,
)

@Immutable
internal data class AboutLink(
    val label: String,
    val url: String,
)
