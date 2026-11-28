package com.selfguide.presentation.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIView
import platform.Foundation.NSLog
import platform.UIKit.UIView

@Composable
actual fun AdmobBannerView(
    modifier: Modifier,
    adUnitId: String
) {
    NSLog("AdmobBannerView iOS - requires Google-Mobile-Ads-SDK via CocoaPods. Add 'pod Google-Mobile-Ads-SDK' to Podfile and run 'pod install'.")
    UIView(modifier = modifier) {
        UIView().apply {
            backgroundColor = platform.UIKit.UIColor.lightGrayColor
            // TODO: Replace with GADBannerView after linking GoogleMobileAds framework
        }
    }
}

@Composable
actual fun AdmobNativeAdCard(
    modifier: Modifier,
    adUnitId: String,
    onAdLoaded: () -> Unit,
    onAdFailed: (String) -> Unit
) {
    NSLog("AdmobNativeAdCard iOS - requires Google-Mobile-Ads-SDK via CocoaPods. Add 'pod Google-Mobile-Ads-SDK' to Podfile and run 'pod install'.")
    androidx.compose.material3.Card(modifier = modifier) {
        androidx.compose.foundation.layout.Column(modifier = Modifier.padding(16.dp)) {
            androidx.compose.material3.Text(
                text = "Patrocinado",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall
            )
            androidx.compose.material3.Text(
                text = "Espaço reservado para anúncio nativo iOS",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
            )
        }
    }
}
