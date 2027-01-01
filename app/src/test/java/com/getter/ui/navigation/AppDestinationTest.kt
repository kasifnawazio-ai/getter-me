package com.getter.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDestinationTest {
    @Test
    fun bottomNavigationOrderIsBrowserDownloadsSettings() {
        assertEquals(
            listOf("BROWSER", "DOWNLOADS", "SETTINGS"),
            AppDestination.entries.map { it.name }
        )
    }
}
