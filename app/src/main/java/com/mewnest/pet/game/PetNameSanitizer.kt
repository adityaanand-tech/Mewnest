package com.mewnest.pet.game

/**
 * Sanitizes user-entered pet names to block control characters, bidi overrides, and oversized strings.
 * Pure Kotlin (no Android imports).
 */
object PetNameSanitizer {
    fun sanitize(raw: String, fallback: String = "Mew"): String {
        val cleaned = buildString(raw.length) {
            var lastWasSpace = false
            for (ch in raw) {
                if (isBlockedChar(ch)) continue
                if (ch.isWhitespace()) {
                    if (isNotEmpty() && !lastWasSpace) {
                        append(' ')
                        lastWasSpace = true
                    }
                } else {
                    append(ch)
                    lastWasSpace = false
                }
            }
        }.trim()

        val bounded = if (cleaned.length > GameBalance.MAX_PET_NAME_LENGTH) {
            cleaned.substring(0, GameBalance.MAX_PET_NAME_LENGTH).trimEnd()
        } else {
            cleaned
        }
        return bounded.ifEmpty { fallback }
    }

    private fun isBlockedChar(ch: Char): Boolean {
        if (Character.isISOControl(ch)) return true
        if (Character.getType(ch) == Character.FORMAT.toInt()) return true
        return ch in '\u200B'..'\u200F' ||
            ch in '\u202A'..'\u202E' ||
            ch in '\u2066'..'\u2069' ||
            ch == '\uFEFF'
    }
}
