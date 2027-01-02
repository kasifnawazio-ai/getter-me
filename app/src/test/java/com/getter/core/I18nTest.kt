package com.getter.core

import org.junit.Assert.assertEquals
import org.junit.Test

class I18nTest {
    @Test
    fun englishSourceTextIsReturnedUnchanged() {
        assertEquals("Settings", tr("Settings"))
    }

    @Test
    fun placeholdersAreFilledInOrder() {
        assertEquals("Paused 3 downloads", tr("Paused {0} downloads", 3))
        assertEquals("Move 4 files to Downloads?", tr("Move {0} files to {1}?", 4, "Downloads"))
    }

    @Test
    fun missingArgumentsLeaveTheirPlaceholdersVisible() {
        assertEquals("Limit {0}", tr("Limit {0}"))
    }

    @Test
    fun dynamicMessagesPassThrough() {
        assertEquals("Server returned HTTP 503", trDynamic("Server returned HTTP 503"))
        assertEquals("", trDynamic(null))
    }
}
