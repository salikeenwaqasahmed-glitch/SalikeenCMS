package com.example.salik_management_system.features.saliks.domain.model

object SalikNames {
    private const val DISPLAY_SEPARATOR = " / "

    fun formatDisplayName(english: String, urdu: String): String {
        val en = english.trim()
        val ur = urdu.trim()
        return when {
            en.isNotEmpty() && ur.isNotEmpty() && !en.equals(ur, ignoreCase = true) ->
                en + DISPLAY_SEPARATOR + ur
            en.isNotEmpty() -> en
            else -> ur
        }
    }

    fun splitDisplayName(combined: String): Pair<String, String> {
        val trimmed = combined.trim()
        if (trimmed.isEmpty()) return "" to ""
        val idx = trimmed.indexOf(DISPLAY_SEPARATOR)
        if (idx < 0) return trimmed to ""
        val left = trimmed.substring(0, idx).trim()
        val right = trimmed.substring(idx + DISPLAY_SEPARATOR.length).trim()
        return left to right
    }

    fun hasAtLeastOneName(english: String, urdu: String): Boolean =
        english.trim().isNotEmpty() || urdu.trim().isNotEmpty()

    /** Keeps phone digits LTR when mixed with Urdu/Arabic in same subtitle line. */
    fun bidiIsolateLtr(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return text
        return "\u2066$trimmed\u2069"
    }
}
