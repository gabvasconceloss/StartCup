package com.startcup.buildlogic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkupCommentScannerTest {
    @Test
    fun `xml comment is reported`() {
        val findings = XmlCommentScanner.scan("<resources>\n    <!-- note -->\n</resources>")
        assertEquals(listOf(2 to 5), findings.map { it.line to it.column })
    }

    @Test
    fun `xml color value is not a comment`() {
        assertTrue(XmlCommentScanner.scan("<color name=\"black\">#FF000000</color>").isEmpty())
    }

    @Test
    fun `xml cdata may contain comment markers`() {
        assertTrue(XmlCommentScanner.scan("<a><![CDATA[ <!-- data --> ]]></a>").isEmpty())
    }

    @Test
    fun `toml hash outside quotes is reported`() {
        val scanner = HashCommentScanner(requiresWhitespaceBefore = false)
        assertEquals(listOf(2 to 1, 3 to 13), scanner.scan("[versions]\n# note\nkotlin = \"2\"# trailing").map { it.line to it.column })
    }

    @Test
    fun `toml hash inside quotes is not a comment`() {
        val scanner = HashCommentScanner(requiresWhitespaceBefore = false)
        assertTrue(scanner.scan("color = \"#fff\"\nliteral = 'a#b'\nescaped = \"say \\\"#\\\"\"").isEmpty())
    }

    @Test
    fun `yaml hash after whitespace is reported`() {
        val scanner = HashCommentScanner(requiresWhitespaceBefore = true)
        assertEquals(listOf(1 to 15, 2 to 3), scanner.scan("name: build   # note\n  # indented").map { it.line to it.column })
    }

    @Test
    fun `yaml hash inside value or quotes is not a comment`() {
        val scanner = HashCommentScanner(requiresWhitespaceBefore = true)
        assertTrue(scanner.scan("url: https://x.dev/a#b\nrun: echo \"#1\"\nother: 'it #2'").isEmpty())
    }

    @Test
    fun `properties lines starting with hash or bang are reported`() {
        val scanner = CommentScanners.forPath("gradle.properties")!!
        assertEquals(listOf(1, 3), scanner.scan("# note\nurl=https\\://neon.tech\n  ! other").map { it.line })
    }

    @Test
    fun `gitignore and keep rules use hash lines`() {
        assertEquals(1, CommentScanners.forPath(".gitignore")!!.scan("/build\n# note").size)
        assertEquals(1, CommentScanners.forPath("app/proguard-rules.pro")!!.scan("# note\n-keep class A").size)
    }

    @Test
    fun `shell shebang is allowed but other hash lines are not`() {
        val scanner = CommentScanners.forPath("scripts/run.sh")!!
        assertEquals(listOf(2), scanner.scan("#!/bin/sh\n# note\necho ok").map { it.line })
    }

    @Test
    fun `sql line and block comments are reported`() {
        val findings = SqlCommentScanner.scan("create table t (id int); -- note\n/* block */\nselect 1;")
        assertEquals(listOf(1 to 26, 2 to 1), findings.map { it.line to it.column })
    }

    @Test
    fun `sql markers inside strings are not a comment`() {
        assertTrue(SqlCommentScanner.scan("select '--', 'it''s -- fine', \"a--b\" from t;").isEmpty())
    }

    @Test
    fun `markdown and unknown files are not inspected`() {
        assertEquals(null, CommentScanners.forPath("README.md"))
        assertEquals(null, CommentScanners.forPath("app/src/main/res/mipmap-hdpi/ic_launcher.webp"))
    }
}
