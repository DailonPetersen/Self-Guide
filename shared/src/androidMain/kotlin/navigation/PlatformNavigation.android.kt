package com.selfguide.navigation

import com.selfguide.navigation.AppNavigation

actual fun openPointDetail(pointId: String) {
    AppNavigation.navigateToDetail(pointId)
}