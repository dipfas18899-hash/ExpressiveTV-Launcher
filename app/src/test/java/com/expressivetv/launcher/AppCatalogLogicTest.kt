package com.expressivetv.launcher

import com.expressivetv.launcher.data.AppCatalogLogic
import com.expressivetv.launcher.data.AppEntry
import com.expressivetv.launcher.data.AppFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCatalogLogicTest {

    private val sampleApps = listOf(
        AppEntry("com.tv.one", "Alpha TV", isTvApp = true, isSideloaded = false, isSystemApp = false, canUninstall = true),
        AppEntry("com.mobile.two", "Beta Mobile", isTvApp = false, isSideloaded = true, isSystemApp = false, canUninstall = true),
        AppEntry("com.tv.three", "Gamma TV", isTvApp = true, isSideloaded = false, isSystemApp = true, canUninstall = false),
        AppEntry("com.mobile.four", "Delta Tool", isTvApp = false, isSideloaded = true, isSystemApp = false, canUninstall = true)
    )

    @Test
    fun filtersTvSideloadedHiddenAndSearchQuery() {
        val hidden = setOf("com.mobile.four")

        assertEquals(
            listOf("com.tv.one", "com.mobile.two", "com.tv.three"),
            AppCatalogLogic.filterApps(sampleApps, AppFilter.ALL, "", hidden).map { it.packageName }
        )
        assertEquals(
            listOf("com.tv.one", "com.tv.three"),
            AppCatalogLogic.filterApps(sampleApps, AppFilter.TV_APPS, "", hidden).map { it.packageName }
        )
        assertEquals(
            listOf("com.mobile.two"),
            AppCatalogLogic.filterApps(sampleApps, AppFilter.SIDELOADED, "", hidden).map { it.packageName }
        )
        assertEquals(
            listOf("com.mobile.four"),
            AppCatalogLogic.filterApps(sampleApps, AppFilter.HIDDEN, "", hidden).map { it.packageName }
        )
        assertEquals(
            listOf("com.mobile.two"),
            AppCatalogLogic.filterApps(sampleApps, AppFilter.ALL, "beta", hidden).map { it.packageName }
        )
    }

    @Test
    fun sortsByCustomOrderAndMovesPackages() {
        val custom = listOf("com.mobile.four", "com.tv.three")
        val sorted = AppCatalogLogic.sortWithCustomOrder(sampleApps, custom)
        assertEquals("com.mobile.four", sorted[0].packageName)
        assertEquals("com.tv.three", sorted[1].packageName)

        val moved = AppCatalogLogic.movePackage(listOf("a", "b", "c", "d"), "b", 2)
        assertEquals(listOf("a", "c", "d", "b"), moved)

        val swapped = AppCatalogLogic.swapPackages(listOf("a", "b", "c"), "a", "c")
        assertEquals(listOf("c", "b", "a"), swapped)
    }

    @Test
    fun seedsFavoritesPrioritizingTvAppsFirst() {
        val seeded = AppCatalogLogic.selectSeedFavorites(sampleApps, maxCount = 3)
        assertEquals(listOf("com.tv.one", "com.tv.three", "com.mobile.two"), seeded)
    }
}
