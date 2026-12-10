package com.startcup.buildlogic

internal data class CommentFinding(
    val line: Int,
    val column: Int,
    val excerpt: String,
)

internal fun interface CommentScanner {
    fun scan(text: String): List<CommentFinding>
}
