package com.warwickbuilds.tasks.core

/** Rules for the editor's auto-save: what title a task gets when the title box is left empty. */
object Drafts {
    private const val MAX_TITLE = 60
    private val linePrefix = Regex("""^(#{1,6}\s+|>\s*|[-*+]\s+(\[[ xX]]\s+)?|\d+[.)]\s+)""")
    private val inlineMarks = Regex("""[*_`~]""")

    /**
     * The title to save: the typed [title] if there is one, else the first line of [description]
     * (without Markdown markers), else the [previous] title. Null when there's nothing to save.
     */
    fun resolveTitle(title: String, description: String, previous: String? = null): String? {
        title.trim().takeIf { it.isNotEmpty() }?.let { return it }
        fallbackTitle(description)?.let { return it }
        return previous?.trim()?.takeIf { it.isNotEmpty() }
    }

    /** The first non-blank line of a Markdown [description] as plain text, cut to 60 characters. */
    fun fallbackTitle(description: String): String? {
        val line = description.lineSequence()
            .map { it.trim().replace(linePrefix, "").replace(inlineMarks, "").trim() }
            .firstOrNull { it.isNotEmpty() }
            ?: return null
        return if (line.length <= MAX_TITLE) line else line.take(MAX_TITLE - 1).trimEnd() + "…"
    }
}
