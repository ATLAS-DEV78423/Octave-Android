package com.maxrave.simpmusic.ui.profile

/** Profile header data (design spec §11). */
data class ProfileUi(
    val name: String?,
    val signedIn: Boolean = false,
    val handle: String? = null,
    val avatarUrl: String? = null,
    val localTrackingEnabled: Boolean = false,
) {
    /** Mix for You only exists for a YouTube sign-in, the gate the old bottom bar used. */
    val showMixForYou: Boolean get() = signedIn

    /** Analytics only exists while local tracking is on, the gate the old Analytics tab used. */
    val showAnalytics: Boolean get() = localTrackingEnabled
    /** The name to print, falling back to how the person is using the app. */
    val displayName: String
        get() = name?.trim()?.takeIf { it.isNotEmpty() } ?: if (signedIn) "Listener" else "Guest"

    /** Avatar fallback: first letter of the first and last word, uppercased. */
    val initials: String get() = initialsOf(name)
}

fun initialsOf(name: String?): String {
    val words = name?.trim()?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }.orEmpty()
    if (words.isEmpty()) return ""
    val first = words.first().first()
    val last = words.last().first()
    return if (words.size == 1) first.uppercase() else "$first$last".uppercase()
}
