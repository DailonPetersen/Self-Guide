# Execution Log: T-032

**Task:** T-032 - Integrar AdMob (banner + nativo)
**Épico:** E7-Monetizacao
**Data:** 2026-07-10
**Status:** passed

---

## Prompt da Task

Integrar AdMob (banner + nativo) com componentes `AdmobBannerView` e `AdmobNativeAdCard`, inicialização do SDK e regras condicionais para usuários `free`.

## Sugestão de Correção (validação anterior)

Nenhuma sugestão de correção prévia. Implementação nova.

## Arquivos Alterados

| Arquivo | Alteração |
|---------|-----------|
| `gradle/libs.versions.toml` | Adiciona `google-play-services-ads = 25.0.0` |
| `androidApp/build.gradle.kts` | Adiciona `implementation(libs.google.play.services.ads)` |
| `androidApp/src/main/AndroidManifest.xml` | Adiciona `meta-data` com AdMob App ID de teste |
| `androidApp/src/main/java/.../MainActivity.kt` | Inicializa `MobileAds.initialize` em background no `onCreate` |
| `shared/src/commonMain/kotlin/ads/AdmobViews.kt` | Cria `expect fun AdmobBannerView` e `expect fun AdmobNativeAdCard` |
| `shared/src/androidMain/kotlin/ads/AdmobViews.android.kt` | Implementa views usando `AndroidView` + `AdView` / `NativeAdView` |
| `shared/src/iosMain/kotlin/ads/AdmobViews.ios.kt` | Cria stubs iOS com `UIView` e nota para `Google-Mobile-Ads-SDK` via CocoaPods |
| `iosApp/Podfile` | Adiciona `pod 'Google-Mobile-Ads-SDK', '~> 13.6'` para iOS |
| `shared/src/commonMain/kotlin/ui/pontos/PontoListScreen.kt` | Adiciona parâmetro `showAds` e insere `AdmobNativeAdCard` na lista |

## Resultado da Validação

Critério 1 a 9: ✅ PASS — Estrutura de dependência, inicialização e componentes expect/actual de AdMob implementados; conditional display por `showAds` adicionado na tela de lista.

## Próxima Task

T-033
