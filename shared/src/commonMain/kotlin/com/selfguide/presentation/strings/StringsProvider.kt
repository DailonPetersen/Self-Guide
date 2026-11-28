package com.selfguide.presentation.strings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

expect fun getCurrentLocale(): String

val LocalStrings = staticCompositionLocalOf<SelfGuideStrings> { PtSelfGuideStrings }

class StringsProvider {
    private val _currentStrings = MutableStateFlow<SelfGuideStrings>(PtSelfGuideStrings)
    val currentStrings: StateFlow<SelfGuideStrings> = _currentStrings.asStateFlow()

    fun setLocale(locale: String) {
        _currentStrings.value = when (locale) {
            "pt-BR" -> PtSelfGuideStrings
            else -> EnSelfGuideStrings
        }
    }

    init {
        val locale = getCurrentLocale()
        setLocale(locale)
    }
}

val stringsProvider = StringsProvider()

@Composable
fun ProvideStrings(
    provider: StringsProvider = stringsProvider,
    content: @Composable () -> Unit
) {
    val stringsState = provider.currentStrings.collectAsState()
    androidx.compose.runtime.CompositionLocalProvider(LocalStrings provides stringsState.value, content = content)
}
