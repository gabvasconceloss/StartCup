package com.startcup.buildlogic

internal class HashCommentScanner(
    private val requiresWhitespaceBefore: Boolean,
) : CommentScanner {
    override fun scan(text: String): List<CommentFinding> {
        val commentOffsets = mutableListOf<Int>()
        forEachLine(text) { lineStart, line ->
            val column = commentColumnIn(line)
            if (column != null) commentOffsets += lineStart + column
        }
        return LineIndex(text).findingsAt(commentOffsets)
    }

    private fun commentColumnIn(line: String): Int? {
        var openQuote: Char? = null
        var column = 0
        while (column < line.length) {
            val character = line[column]
            when {
                openQuote == '"' && character == '\\' -> column++
                openQuote != null && character == openQuote -> openQuote = null
                openQuote == null && (character == '"' || character == '\'') -> openQuote = character
                openQuote == null && character == '#' && startsComment(line, column) -> return column
            }
            column++
        }
        return null
    }

    private fun startsComment(
        line: String,
        column: Int,
    ): Boolean = !requiresWhitespaceBefore || column == 0 || line[column - 1].isWhitespace()
}
