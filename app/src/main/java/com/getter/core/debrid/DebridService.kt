package com.getter.core.debrid

import com.getter.core.UserPreferencesManager

/** Direct-link host-unlock providers. Torrent and queue integration is intentionally absent. */
enum class DebridService(
    val label: String,
    internal val api: String
) {
    REAL_DEBRID("Real-Debrid", "https://api.real-debrid.com/rest/1.0"),
    ALL_DEBRID("AllDebrid", "https://api.alldebrid.com");

    internal val savedKey: String
        get() = when (this) {
            REAL_DEBRID -> UserPreferencesManager.realDebridApiKey.value
            ALL_DEBRID -> UserPreferencesManager.allDebridApiKey.value
        }.trim()
}

/** A direct-link provider returned an error that can be shown with the download. */
internal class DebridFailure(message: String) : Exception(message)
