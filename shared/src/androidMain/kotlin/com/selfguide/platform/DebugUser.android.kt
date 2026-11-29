package com.selfguide.platform

import com.selfguide.shared.BuildConfig

actual val debugUserId: String?
    get() = BuildConfig.DEBUG_USER_ID.ifEmpty { null }
