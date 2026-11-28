package com.selfguide.presentation.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun AdmobBannerView(
    modifier: Modifier,
    adUnitId: String
)

@Composable
expect fun AdmobNativeAdCard(
    modifier: Modifier,
    adUnitId: String,
    onAdLoaded: () -> Unit = {},
    onAdFailed: (String) -> Unit = {}
)
