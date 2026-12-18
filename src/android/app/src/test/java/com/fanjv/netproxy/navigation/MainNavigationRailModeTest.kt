package com.fanjv.netproxy.navigation

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/** 平板左导航的断点约定：<600dp 底部条、600~839dp 折叠左栏、>=840dp 展开左栏。 */
class MainNavigationRailModeTest {

    @Test
    fun phoneWidthsKeepBottomBar() {
        listOf(320, 360, 411, 480, 599).forEach { width ->
            assertEquals(MainNavMode.BottomBar, mainNavModeFor(width.dp))
        }
    }

    @Test
    fun tabletWidthsUseRail() {
        listOf(600, 700, 839).forEach { width ->
            assertEquals(MainNavMode.RailCollapsed, mainNavModeFor(width.dp))
        }
    }

    @Test
    fun wideTabletsExpandTheRail() {
        listOf(840, 1000, 1280).forEach { width ->
            assertEquals(MainNavMode.RailExpanded, mainNavModeFor(width.dp))
        }
    }
}
