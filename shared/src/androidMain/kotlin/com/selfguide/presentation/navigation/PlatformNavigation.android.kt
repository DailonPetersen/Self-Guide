package com.selfguide.presentation.navigation

import com.selfguide.presentation.navigation.AppNavigation

actual fun openPointDetail(pointId: String) {
    AppNavigation.navigateToDetail(pointId)
}