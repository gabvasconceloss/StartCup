package com.startcup.buildlogic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CStyleCommentScannerTest {
    private val kotlinScanner = CStyleCommentScanner(supportsTemplates = true)

    private fun positionsIn(source: String): List<Pair<Int, Int>> = kotlinScanner.scan(source).map { it.line to it.column }

    @Test
    fun `line comment is reported with line and column`() {
        assertEquals(listOf(2 to 1), positionsIn("val a = 1\n// note\nval b = 2"))
    }

    @Test
    fun `comment after code on the same line is reported`() {
        assertEquals(listOf(1 to 11), positionsIn("val a = 1 // note"))
    }

    @Test
    fun `block comment and kdoc are reported`() {
        assertEquals(listOf(1 to 1, 2 to 1), positionsIn("/* block */\n/** kdoc */\nclass A"))
    }

    @Test
    fun `url inside a string is not a comment`() {
        assertTrue(positionsIn("val url = \"https://neon.tech/path\"").isEmpty())
    }

    @Test
    fun `block markers inside a string are not a comment`() {
        assertTrue(positionsIn("val glob = \"src/*.kt\"").isEmpty())
    }

    @Test
    fun `escaped quote does not close the string`() {
        assertTrue(positionsIn("val text = \"say \\\"//\\\" twice\"").isEmpty())
    }

    @Test
    fun `raw string spanning lines hides slashes`() {
        val source = "val sql = " + "\"\"\"" + "\n  select '//'\n  from t /* x */\n" + "\"\"\"" + "\nval b = 1 // real"
        assertEquals(listOf(5 to 11), positionsIn(source))
    }

    @Test
    fun `string inside a template expression is not a comment`() {
        assertTrue(positionsIn("val text = \"\${listOf(\"//\").first()} ok\"").isEmpty())
    }

    @Test
    fun `braces inside a template keep the string open`() {
        assertEquals(listOf(1 to 33), positionsIn("val a = \"\${ map { it } } // in\" // out"))
    }

    @Test
    fun `slash and quote char literals are not a comment`() {
        assertTrue(positionsIn("val slash = '/'\nval quote = '\"'\nval tick = '\\''").isEmpty())
    }

    @Test
    fun `backtick names may contain slashes`() {
        assertTrue(positionsIn("fun `a // b`() = Unit").isEmpty())
    }

    @Test
    fun `java strings treat dollar brace as plain text`() {
        val javaScanner = CStyleCommentScanner(supportsTemplates = false)
        assertEquals(1, javaScanner.scan("String a = \"\${\"; // note").size)
    }
}
