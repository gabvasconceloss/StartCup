package com.startcup.buildlogic

private const val MAX_EXCERPT_LENGTH = 80

internal class LineIndex(
    private val text: String,
) {
    private val lineStarts: List<Int> =
        buildList {
            add(0)
            text.forEachIndexed { offset, character -> if (character == '\n') add(offset + 1) }
        }

    fun findingAt(offset: Int): CommentFinding {
        val searchResult = lineStarts.binarySearch(offset)
        val lineNumberIndex = if (searchResult >= 0) searchResult else -searchResult - 2
        val lineEnd = text.indexOf('\n', offset).let { if (it < 0) text.length else it }
        return CommentFinding(
            line = lineNumberIndex + 1,
            column = offset - lineStarts[lineNumberIndex] + 1,
            excerpt = text.substring(offset, lineEnd).trimEnd().take(MAX_EXCERPT_LENGTH),
        )
    }

    fun findingsAt(offsets: List<Int>): List<CommentFinding> = offsets.map(::findingAt)
}

internal inline fun forEachLine(
    text: String,
    action: (lineStart: Int, line: String) -> Unit,
) {
    var lineStart = 0
    while (lineStart <= text.length) {
        val lineEnd = text.indexOf('\n', lineStart).let { if (it < 0) text.length else it }
        action(lineStart, text.substring(lineStart, lineEnd).removeSuffix("\r"))
        lineStart = lineEnd + 1
    }
}

internal fun String.endIndexOf(
    marker: String,
    startIndex: Int,
): Int = indexOf(marker, startIndex).let { if (it < 0) length else it + marker.length }

internal fun String.endOfLineFrom(startIndex: Int): Int = indexOf('\n', startIndex).let { if (it < 0) length else it }
