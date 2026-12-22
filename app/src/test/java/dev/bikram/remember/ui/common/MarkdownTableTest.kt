package dev.bikram.remember.ui.common

import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownTableTest {
    private fun styler(): MarkdownStyler {
        val body = TextStyle(fontSize = 16.sp, color = Color.Black, fontFamily = FontFamily.Default)
        return MarkdownStyler(
            bodyStyle = body,
            linkColor = Color.Blue,
            codeBackground = Color.LightGray,
            quoteColor = Color.DarkGray,
            quoteBarColor = Color.Gray,
            syntaxMarkerColor = Color.Gray,
            headingOneBaseStyle = TextStyle(fontSize = 28.sp),
            headingTwoBaseStyle = TextStyle(fontSize = 24.sp),
            headingThreeBaseStyle = TextStyle(fontSize = 20.sp),
        )
    }

    @Test
    fun parsesSimpleTable() {
        val md = "| Name | Wert |\n| --- | ---: |\n| A | 1 |"
        val lines = parseMarkdownLines(md)
        val table = tryParseMarkdownTable(lines, md, 0)
        assertNotNull(table)
        table!!
        assertEquals(2, table.columnCount)
        assertEquals(listOf("Name", "Wert"), table.header.map { it.text })
        assertEquals(listOf(MarkdownTableAlign.Left, MarkdownTableAlign.Right), table.alignments)
        assertEquals(1, table.rows.size)
        assertEquals(listOf("A", "1"), table.rows[0].map { it.text })
        assertEquals(lines.size, table.endLineIndexExclusive)
    }

    @Test
    fun parsesTableWithoutOuterPipes() {
        val md = "Name | Wert\n--- | ---\nA | 1"
        val table = tryParseMarkdownTable(parseMarkdownLines(md), md, 0)
        assertNotNull(table)
        assertEquals(listOf("Name", "Wert"), table!!.header.map { it.text })
    }

    @Test
    fun doesNotParseWithoutSeparator() {
        val md = "| Name | Wert |\n| A | 1 |"
        val table = tryParseMarkdownTable(parseMarkdownLines(md), md, 0)
        assertNull(table)
    }

    @Test
    fun previewRendersTableRows() {
        val md = "| Name | Wert |\n| --- | --- |\n| A | 1 |"
        val preview = markdownCardPreview(md, styler())
        val text = preview.text.text
        assertTrue(text.contains("Name"))
        assertTrue(text.contains("Wert"))
        assertTrue(text.contains("A"))
        assertTrue(text.contains("1"))
        assertTrue(!text.contains("---"))
    }

    @Test
    fun parsesEscapedPipeAndInlineCodePipe() {
        val md = "| A | B |\n| --- | --- |\n| a\\|b | `x|y` |"
        val table = tryParseMarkdownTable(parseMarkdownLines(md), md, 0)
        assertNotNull(table)
        table!!
        assertEquals("a\\|b", table.rows[0][0].text)
        assertEquals("`x|y`", table.rows[0][1].text)
    }
}
