package com.selfguide.presentation.ads

import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView

@Composable
actual fun AdmobBannerView(
    modifier: Modifier,
    adUnitId: String
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, 320))
                this.adUnitId = adUnitId
                loadAd(AdRequest.Builder().build())
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                )
            }
        }
    )
}

@Composable
actual fun AdmobNativeAdCard(
    modifier: Modifier,
    adUnitId: String,
    onAdLoaded: () -> Unit,
    onAdFailed: (String) -> Unit
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            val nativeAdView = NativeAdView(context)
            val adOptions = NativeAdOptions.Builder()
                .setRequestMultipleImages(true)
                .build()

            val adLoader = com.google.android.gms.ads.AdLoader.Builder(context, adUnitId)
                .forNativeAd { nativeAd ->
                    populateNativeAdView(nativeAd, nativeAdView)
                    onAdLoaded()
                }
                .withNativeAdOptions(adOptions)
                .build()

            adLoader.loadAd(AdRequest.Builder().build())
            nativeAdView.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            nativeAdView
        }
    )
}

private fun populateNativeAdView(nativeAd: NativeAd, nativeAdView: NativeAdView) {
    val headline = android.widget.TextView(nativeAdView.context).apply {
        text = nativeAd.headline
        textSize = 16f
    }
    val body = android.widget.TextView(nativeAdView.context).apply {
        text = nativeAd.body
        textSize = 14f
    }
    val cta = android.widget.Button(nativeAdView.context).apply {
        text = nativeAd.callToAction
    }
    val sponsored = android.widget.TextView(nativeAdView.context).apply {
        text = "Patrocinado"
        textSize = 10f
    }

    nativeAdView.headlineView = headline
    nativeAdView.bodyView = body
    nativeAdView.callToActionView = cta

    nativeAdView.removeAllViews()
    nativeAdView.addView(headline)
    nativeAdView.addView(body)
    nativeAdView.addView(cta)
    nativeAdView.addView(sponsored)

    nativeAdView.setNativeAd(nativeAd)
}
