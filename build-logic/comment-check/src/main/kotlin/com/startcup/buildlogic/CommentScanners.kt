package com.startcup.buildlogic

internal object CommentScanners {
    private val hashLines = LinePrefixCommentScanner(listOf("#"))

    fun forPath(path: String): CommentScanner? =
        when (path.substringAfterLast('/').substringAfterLast('.', missingDelimiterValue = "")) {
            "kt", "kts" -> CStyleCommentScanner(supportsTemplates = true)
            "java" -> CStyleCommentScanner(supportsTemplates = false)
            "xml" -> XmlCommentScanner
            "toml" -> HashCommentScanner(requiresWhitespaceBefore = false)
            "yml", "yaml" -> HashCommentScanner(requiresWhitespaceBefore = true)
            "properties" -> LinePrefixCommentScanner(listOf("#", "!"))
            "editorconfig" -> LinePrefixCommentScanner(listOf("#", ";"))
            "gitignore", "pro", "keep" -> hashLines
            "sh" -> LinePrefixCommentScanner(listOf("#"), allowsShebang = true)
            "sql" -> SqlCommentScanner
            else -> null
        }
}
