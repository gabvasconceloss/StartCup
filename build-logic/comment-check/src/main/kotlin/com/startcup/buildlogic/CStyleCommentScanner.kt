package com.startcup.buildlogic

private const val TRIPLE_QUOTE = "\"\"\""

internal class CStyleCommentScanner(
    private val supportsTemplates: Boolean,
) : CommentScanner {
    override fun scan(text: String): List<CommentFinding> = CStyleWalk(text, supportsTemplates).findCommentOffsets().let(LineIndex(text)::findingsAt)
}

private sealed interface CStyleContext {
    class StringLiteral(
        val raw: Boolean,
    ) : CStyleContext

    class Template : CStyleContext {
        var openBraces = 0
    }
}

private class CStyleWalk(
    private val text: String,
    private val supportsTemplates: Boolean,
) {
    private val commentOffsets = mutableListOf<Int>()
    private val contexts = ArrayDeque<CStyleContext>()
    private var index = 0

    fun findCommentOffsets(): List<Int> {
        while (index < text.length) {
            when (val context = contexts.lastOrNull()) {
                is CStyleContext.StringLiteral -> stepInsideString(context)
                is CStyleContext.Template -> stepInsideCode(context)
                null -> stepInsideCode(null)
            }
        }
        return commentOffsets
    }

    private fun stepInsideCode(template: CStyleContext.Template?) {
        val character = text[index]
        when {
            text.startsWith("//", index) -> recordCommentEndingAt(text.endOfLineFrom(index))
            text.startsWith("/*", index) -> recordCommentEndingAt(text.endIndexOf("*/", index + 2))
            text.startsWith(TRIPLE_QUOTE, index) -> openString(raw = true, length = TRIPLE_QUOTE.length)
            character == '"' -> openString(raw = false, length = 1)
            character == '\'' -> index = endOfCharLiteral()
            character == '`' -> index = text.endIndexOf("`", index + 1)
            template != null && character == '{' -> advanceInsideTemplate(template, 1)
            template != null && character == '}' -> closeBraceInsideTemplate(template)
            else -> index++
        }
    }

    private fun stepInsideString(literal: CStyleContext.StringLiteral) {
        val character = text[index]
        when {
            !literal.raw && character == '\\' -> index += 2
            supportsTemplates && text.startsWith("\${", index) -> openTemplate()
            literal.raw && text.startsWith(TRIPLE_QUOTE, index) -> closeRawString()
            !literal.raw && (character == '"' || character == '\n') -> closeContext(1)
            else -> index++
        }
    }

    private fun recordCommentEndingAt(endIndex: Int) {
        commentOffsets += index
        index = endIndex
    }

    private fun openString(
        raw: Boolean,
        length: Int,
    ) {
        contexts.addLast(CStyleContext.StringLiteral(raw))
        index += length
    }

    private fun openTemplate() {
        contexts.addLast(CStyleContext.Template())
        index += 2
    }

    private fun closeRawString() {
        contexts.removeLast()
        while (index < text.length && text[index] == '"') index++
    }

    private fun closeContext(length: Int) {
        contexts.removeLast()
        index += length
    }

    private fun advanceInsideTemplate(
        template: CStyleContext.Template,
        braceDelta: Int,
    ) {
        template.openBraces += braceDelta
        index++
    }

    private fun closeBraceInsideTemplate(template: CStyleContext.Template) {
        if (template.openBraces == 0) closeContext(1) else advanceInsideTemplate(template, -1)
    }

    private fun endOfCharLiteral(): Int {
        val contentStart = index + 1
        val searchFrom = if (text.getOrNull(contentStart) == '\\') contentStart + 2 else contentStart + 1
        return text.endIndexOf("'", searchFrom)
    }
}
