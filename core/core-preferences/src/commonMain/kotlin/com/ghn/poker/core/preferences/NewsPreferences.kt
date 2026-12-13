package com.ghn.poker.core.preferences

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val COMPACT_NEWS = "compact_news"

class NewsPreferences(private val settings: Settings) {
    private val compact = MutableStateFlow(settings.getBoolean(COMPACT_NEWS, false))
    val compactLayout = compact.asStateFlow()

    fun setCompactLayout(enabled: Boolean) {
        settings.putBoolean(COMPACT_NEWS, enabled)
        compact.value = enabled
    }
}
