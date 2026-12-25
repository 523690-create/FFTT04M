package com.example.FFTT04M.cough

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** AutoReject must never move a user-labelled clip, but a machine-written dump is not a user label. */
class AutoRejectCommentTest {
    @get:Rule val tmp = TemporaryFolder()

    private val dump = "auto-match (top 3 — LOW CONFIDENCE):" +
        "\n  1) cough-shallow / healthy  [coswara, d=3.21, conf 50%]" +
        "\n  2) breathing-deep  [coswara, d=3.40, conf 48%]"

    private fun has(text: String) =
        AutoReject.hasUserComment(File(tmp.root, "c.txt").apply { writeText(text) })

    @Test fun missingFileIsNotAComment() = assertFalse(AutoReject.hasUserComment(File(tmp.root, "none.txt")))
    @Test fun pureDumpIsNotAComment() = assertFalse(has(dump))
    @Test fun userLabelIsAComment() = assertTrue(has("dry hacking"))
    @Test fun userTextBeforeDumpIsAComment() = assertTrue(has("voice\n$dump"))
    @Test fun userTextAfterDumpIsAComment() = assertTrue(has("$dump\nvoice"))
    @Test fun emptyFileKeepsTheClip() = assertTrue(has(""))
}
