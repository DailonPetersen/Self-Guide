package com.selfguide.presentation.strings

import java.util.Locale

actual fun getCurrentLocale(): String {
    val locale = Locale.getDefault()
    return "${locale.language}-${locale.country}"
}
