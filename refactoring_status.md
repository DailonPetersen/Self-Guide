# Refactoring Status Report - SelfGuide

**Date:** 2026-11-26
**Branch:** `develop`
**Reference plan:** `refactoring_plan.md`

---

## 1. Executive Summary

The core refactoring (domain/data/presentation layers + DI + SOLID) is implemented and compiles for Android. Peripheral packages (audio, geofence, billing, notification, ads, strings, places, navigation, util, security, network) have not yet been migrated into the new layer structure. Several screens still lack ViewModels.

**Build status:**
- `:shared:compileDebugKotlinAndroid` — SUCCESS
- `:androidApp:assembleDebug` — SUCCESS
- iOS targets — not compiled (no iOS toolchain on host)

---

## 2. Layer-by-Layer Status

### 2.1 Domain Layer — COMPLETE

| Item | Status | Location |
|------|--------|----------|
| Domain models | Done | `domain/model/` (`TouristSpot`, `Reputation`, `AuthUser`, `AuthSession`) |
| Repository interfaces | Done | `domain/repository/` (`TouristSpotRepository`, `AuthRepository`, `ReputationRepository`, `SuggestionRepository`) |
| Use cases | Done | `domain/usecase/` (13 use cases) |

Use cases present:
- `FindNearbyPointsUseCase`
- `GetPointByIdUseCase`
- `RecordConsumptionUseCase`
- `SyncConsumptionHistoryUseCase`
- `VerifyContentHashUseCase`
- `SignInUseCase`, `SignUpUseCase`, `SignInWithGoogleUseCase`, `SignInWithAppleUseCase`, `SignOutUseCase`, `GetCurrentUserUseCase`, `RestoreSessionUseCase`
- `GetReputationUseCase`
- `SubmitSuggestionUseCase`

### 2.2 Data Layer — COMPLETE (for migrated domains)

| Item | Status | Location |
|------|--------|----------|
| Remote data sources (interface + impl) | Done | `data/remote/` (`TouristSpot`, `Auth`, `Reputation`, `Suggestion`) |
| Local data source (interface + impl) | Done | `data/local/` (`TouristSpotLocalDataSource` + Impl) |
| Repository implementations | Done | `data/repository/` (4 repositories) |
| DTOs | Done | `data/model/TouristSpotDto.kt` |
| Mappers | Done | `data/mapper/TouristSpotMappers.kt` |

### 2.3 Presentation Layer — PARTIAL

| Item | Status | Notes |
|------|--------|-------|
| ViewModels | Partial | Only `PointListViewModel`, `AuthViewModel`, `ProfileViewModel` |
| UI state classes | Partial | `PointListUiState`, `AuthUiState`, `ProfileUiState` |
| Screens migrated to ViewModels | Partial | `PointListScreen`, `ProfileScreen`, auth screens |
| Screens WITHOUT ViewModel | Missing | `OnboardingScreen`, `SettingsCacheScreen`, `PaywallModal`, `LocationSelectionScreen`, `DownloadPreferencesScreen`, `DegradedModeScreen`, `PointDetailScreen`, `ReportIssueBottomSheet`, `SuggestPlaceBottomSheet`, `PointAudioPlayerScreen` |

### 2.4 DI Layer — COMPLETE (for migrated modules)

| Module | Status | Location |
|--------|--------|----------|
| `dataModule` | Done | `di/DataModule.kt` |
| `domainModule` | Done | `di/DomainModule.kt` |
| `presentationModule` | Done | `di/PresentationModule.kt` |
| `platformModule` / `initKoin` | Done | `di/AuthModule.kt` (expect/actual per platform) |

---

## 3. Naming Convention (English) — MOSTLY COMPLETE

### Done
- All new layer identifiers are in English (classes, functions, variables, packages).
- File names in new layers are English (`PointListScreen.kt`, `TouristSpotRepository.kt`, etc.).

### Remaining Portuguese identifiers
| Location | Identifier | Type |
|----------|------------|------|
| `audio/AudioFileHelper.kt` (+ android/ios actuals) | `pontoId` | parameter name |
| `data/local/TouristSpotLocalDataSourceImpl.kt` | `pontoLocalQueries`, `conteudoLocal`, `invalidarPorHash`, `pendentesSincronizacao`, `marcarSincronizado` | SQLDelight generated query names (external contract — acceptable per plan) |
| `data/remote/*` | `usuario_id`, `status_consumo`, `reputacao_usuario`, `pontos_reputacao`, `enviar_sugestao_lugar`, `historico_usuario`, `buscar-pontos-proximos` | JSON/REST field & endpoint names (external contract — acceptable per plan) |
| `data/mapper/TouristSpotMappers.kt` | `status_consumo` | JSON field reference (external contract) |

---

## 4. Packages NOT Yet Migrated to Layers

The following packages still exist outside the `domain/data/presentation` structure and have not been refactored:

| Package | Contents | Target layer (per plan) |
|---------|----------|-------------------------|
| `com.selfguide.audio` | `AudioDownloadManager` | data (remote/local) + domain interface |
| `com.selfguide.geofence` | `GeofenceManager`, `GeofenceOrchestrator` | data + domain interface |
| `billing` | `BillingService` (expect), `UserTierCache` (expect) | domain interface + data impl |
| `notification` | `LocalNotificationService`, `PushTokenStorage` | data + domain interface |
| `ads` | `AdmobViews` | presentation (UI) |
| `strings` | `StringsProvider`, `SelfGuideStrings`, `PtSelfGuideStrings`, `EnSelfGuideStrings` | presentation (or platform) |
| `places` | `PlacesAutocompleteClient` | data (remote) |
| `navigation` | `AppNavigation`, `PlatformNavigation` | presentation |
| `util` | `AppSettingsOpener` | platform / data |
| `security` | `SecureStorage` | data (local) |
| `network` | `SupabaseConfig`, `SupabaseClient`, `SupabaseProvider`, `PushHttpClient` | data (remote infrastructure) |

---

## 5. SOLID Compliance

| Principle | Status | Evidence |
|-----------|--------|----------|
| Single Responsibility | Done (migrated) | Use cases = one action; data sources = one mechanism |
| Open/Closed | Done (migrated) | Interfaces allow new implementations without modifying consumers |
| Liskov Substitution | Done (migrated) | Impls substitutable for interfaces |
| Interface Segregation | Partial | Migrated repos have small interfaces; peripheral packages still concrete |
| Dependency Inversion | Partial | Migrated layers depend on abstractions; `SettingsCacheScreen` still depends on concrete `AudioDownloadManager` |

---

## 6. Acceptance Criteria Checklist

| Criterion | Status |
|-----------|--------|
| All identifiers in `shared/src` are in English | Mostly (see §3 for acceptable exceptions) |
| Domain layer depends on nothing but itself and domain models | Done |
| Data layer implements domain repository interfaces | Done |
| Presentation layer depends on domain, never on data directly | Partial (`SettingsCacheScreen` violates) |
| DI uses Koin modules per layer | Done |
| Each repository has RemoteDataSource + LocalDataSource separation | Done (where applicable) |
| DTOs/Entities mapped to/from domain models via mappers | Done |
| All targets compile | Partial (Android only; iOS not compiled) |
| `refactoring_plan.md` is single source of truth | Done |

---

## 7. Recommended Next Steps

1. **Migrate peripheral packages** into layers:
   - `audio` → `data/remote` + `data/local` + `domain/repository`
   - `geofence` → `data` + `domain/repository`
   - `billing` → `domain/repository` + `data` (platform impls)
   - `notification` → `data` + `domain/repository`
   - `security` → `data/local`
   - `network` → `data/remote` (infrastructure)
   - `places` → `data/remote`
   - `strings`, `ads`, `navigation` → `presentation`

2. **Add ViewModels** for remaining screens:
   - `OnboardingViewModel`, `SettingsViewModel`, `PaywallViewModel`, `LocationSelectionViewModel`, `DownloadPreferencesViewModel`, `DegradedModeViewModel`, `PointDetailViewModel`, `ReportIssueViewModel`, `SuggestPlaceViewModel`, `PointAudioPlayerViewModel`.

3. **Fix direct concrete dependency** in `SettingsCacheScreen` — inject `AudioDownloadManager` via interface + Koin.

4. **Rename `pontoId`** → `pointId` in `AudioFileHelper` (expect + actuals).

5. **Compile iOS** when toolchain available.

---

**End of report.**