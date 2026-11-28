package com.selfguide.presentation.strings

import platform.Foundation.NSLocale
import platform.Foundation.NSLocaleLanguageCode
import platform.Foundation.currentLocale

actual fun getCurrentLocale(): String {
    val locale = NSLocale.currentLocale
    val language = locale.objectForKey(NSLocaleLanguageCode) as? String ?: "en"
    val country = locale.countryCode ?: "US"
    return "$language-$country"
}
