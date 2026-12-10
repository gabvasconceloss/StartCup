package com.startcup.buildlogic

private const val SHEBANG = "#!"

internal class LinePrefixCommentScanner(
    private val prefixes: List<String>,
    private val allowsShebang: Boolean = false,
) : CommentScanner {
    override fun scan(text: String): List<CommentFinding> {
        val commentOffsets = mutableListOf<Int>()
        forEachLine(text) { lineStart, line ->
            val content = line.trimStart()
            val isShebang = allowsShebang && lineStart == 0 && content.startsWith(SHEBANG)
            if (!isShebang && prefixes.any(content::startsWith)) {
                commentOffsets += lineStart + (line.length - content.length)
            }
        }
        return LineIndex(text).findingsAt(commentOffsets)
    }
}
