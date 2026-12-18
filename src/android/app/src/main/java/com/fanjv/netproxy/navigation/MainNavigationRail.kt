package com.fanjv.netproxy.navigation

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.NavigationItem
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem

/** 宽屏起始宽度：达到即把底部导航换成左侧导航栏。 */
internal val TabletRailWidth: Dp = 600.dp

/** 左栏展开（图标 + 文字）的起始宽度；600~839dp 只显示图标与小标签。 */
internal val ExpandedTabletRailWidth: Dp = 840.dp

/** 主界面导航形态：窄屏底部条、中等宽度折叠左栏、宽屏展开左栏。 */
internal enum class MainNavMode {
    BottomBar,
    RailCollapsed,
    RailExpanded,
}

/** 只按可用宽度决定导航形态，便于单测覆盖三个区间与边界。 */
internal fun mainNavModeFor(width: Dp): MainNavMode = when {
    width < TabletRailWidth -> MainNavMode.BottomBar
    width < ExpandedTabletRailWidth -> MainNavMode.RailCollapsed
    else -> MainNavMode.RailExpanded
}

/** 宽屏（平板/横屏）主界面的左侧导航栏；窄屏仍用 [MainBottomBar]。 */
@Composable
internal fun MainNavigationRail(
    mainState: MainPagerState,
    items: List<NavigationItem>,
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        expanded = expanded,
        showDivider = true,
    ) {
        items.forEachIndexed { index, item ->
            NavigationRailItem(
                selected = mainState.selectedPage == index,
                onClick = { mainState.animateToPage(index) },
                icon = item.icon,
                label = item.label,
            )
        }
    }
}
