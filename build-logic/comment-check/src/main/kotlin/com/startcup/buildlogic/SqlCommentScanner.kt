package com.startcup.buildlogic

internal object SqlCommentScanner : CommentScanner {
    override fun scan(text: String): List<CommentFinding> {
        val commentOffsets = mutableListOf<Int>()
        var index = 0
        while (index < text.length) {
            index =
                when {
                    text.startsWith("--", index) -> {
                        commentOffsets += index
                        text.endOfLineFrom(index)
                    }
                    text.startsWith("/*", index) -> {
                        commentOffsets += index
                        text.endIndexOf("*/", index + 2)
                    }
                    text[index] == '\'' -> endOfQuoted(text, index, '\'')
                    text[index] == '"' -> endOfQuoted(text, index, '"')
                    else -> index + 1
                }
        }
        return LineIndex(text).findingsAt(commentOffsets)
    }

    private fun endOfQuoted(
        text: String,
        openingIndex: Int,
        quote: Char,
    ): Int {
        var index = openingIndex + 1
        while (index < text.length) {
            if (text[index] == quote && text.getOrNull(index + 1) == quote) {
                index += 2
            } else if (text[index] == quote) {
                return index + 1
            } else {
                index++
            }
        }
        return text.length
    }
}
