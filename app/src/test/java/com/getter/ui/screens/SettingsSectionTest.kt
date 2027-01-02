package com.getter.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class SettingsSectionTest {
    @Test
    fun everyCategoryHasAnUniqueStableRoute() {
        val sections = SettingsSection.entries
        val routes = sections.map { it.routeKey }
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun everyCategoryCanBeResolvedFromItsRoute() {
        SettingsSection.entries.forEach { section ->
            assertEquals(section, SettingsSection.fromRouteKey(section.routeKey))
        }
        assertNull(SettingsSection.fromRouteKey(null))
        assertNull(SettingsSection.fromRouteKey("removed-category"))
    }

    @Test
    fun everyCategoryHasADisplayTitleAndDescription() {
        SettingsSection.entries.forEach { section ->
            assertNotNull(section.title.takeIf { it.isNotBlank() })
            assertNotNull(section.description.takeIf { it.isNotBlank() })
        }
    }

    @Test
    fun landingPageUsesThreeConsistentCategoryGroups() {
        val sections = SettingsSection.entries
        val groups = sections.map { it.groupTitle }.distinct()

        assertEquals(
            listOf("DOWNLOADS & BROWSER", "CONNECTIVITY & DEVICE", "PERSONALISATION"),
            groups
        )
        sections.forEach { section ->
            assertNotNull(section.groupTitle.takeIf { it.isNotBlank() })
        }
    }
}
