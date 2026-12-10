package com.startcup.buildlogic

private const val CDATA_START = "<![CDATA["
private const val CDATA_END = "]]>"
private const val COMMENT_START = "<!--"
private const val COMMENT_END = "-->"

internal object XmlCommentScanner : CommentScanner {
    override fun scan(text: String): List<CommentFinding> {
        val commentOffsets = mutableListOf<Int>()
        var index = 0
        while (index < text.length) {
            index =
                when {
                    text.startsWith(CDATA_START, index) -> text.endIndexOf(CDATA_END, index)
                    text.startsWith(COMMENT_START, index) -> {
                        commentOffsets += index
                        text.endIndexOf(COMMENT_END, index)
                    }
                    else -> index + 1
                }
        }
        return LineIndex(text).findingsAt(commentOffsets)
    }
}
