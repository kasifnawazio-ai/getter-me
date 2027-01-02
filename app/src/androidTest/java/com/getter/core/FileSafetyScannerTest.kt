package com.getter.core

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class FileSafetyScannerTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val folder = File(context.cacheDir, "safety-test").apply { mkdirs() }
    private val reportKey = FileSafetyScanner.downloadKey("safety-test")

    @After
    fun cleanUp() {
        folder.deleteRecursively()
        FileSafetyScanner.removeReport(reportKey)
    }

    @Test
    fun dangerousExecutableDisguisedAsMediaIsReportedForADownload() = runBlocking {
        val file = File(folder, "film.mp4")
        // An ELF executable with a media-looking extension must still be flagged.
        file.writeBytes(byteArrayOf(0x7F, 0x45, 0x4C, 0x46) + ByteArray(100))

        val report = FileSafetyScanner.scanFileNow(context, reportKey, file)

        assertEquals(SafetyVerdict.DANGEROUS, report.verdict)
        assertEquals("film.mp4", report.findings.first().fileName)
        assertTrue(report.findings.size <= 25)
    }
}
