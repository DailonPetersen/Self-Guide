# Refactoring Plan - SelfGuide

**Objective:** Refactor the codebase to follow SOLID principles, using abstractions to enable testability and implementation variations. All function and variable names must be in English.

**Scope:** `shared` module complete (`commonMain`, `androidMain`, `iosMain`).

**Execution order:** Layer by layer — Domain → Data → Presentation → DI. Compile after each layer.

**Output file:** `refactoring_plan.md` (this file).

---

## 1. Current State Summary

- Language: Kotlin Multiplatform (KMP) + Compose Multiplatform
- DI: Koin (`AuthModule`, `audioModule`)
- Network: Ktor client + Supabase (PostgREST/Auth/Edge Functions)
- Local DB: SQLDelight (SQLite)
- Package naming: Portuguese (`buscarPontosProximos`, `PontoTuristico`, `reputacao`, etc.)
- Existing interfaces: `PontoTuristicoRepository`, `AuthRepository`, `BillingService` (expect), `UserTierCache` (expect)
- Missing: domain layer, use cases, view models, data source separation, domain vs data models, mappers, Koin per layer

---

## 2. Target Architecture

### 2.1 Layers

```
presentation/   -> UI screens + ViewModels + UI state
domain/         -> Use cases + domain models + repository interfaces
data/           -> Repository implementations + remote/local data sources + DTOs/Entities + mappers
di/             -> Koin modules per layer (domainModule, dataModule, presentationModule, platformModule)
```

### 2.2 Dependencies (direction)

```
presentation -> domain -> data
presentation -> domain <- data (implementations satisfy interfaces)
di wires all layers together
```

### 2.3 SOLID Application

- **Single Responsibility:** Each class has one reason to change (use case = one business action, data source = one fetch/save mechanism).
- **Open/Closed:** New data sources or repositories added via interfaces, no modification of existing consumers.
- **Liskov Substitution:** Repository/data source implementations substitutable for their interfaces.
- **Interface Segregation:** Small, client-specific interfaces instead of fat repositories.
- **Dependency Inversion:** High-level modules (domain, presentation) depend on abstractions, not concretions. Koin binds interfaces to implementations.

---

## 3. Naming Convention (English, all at once)

Every identifier must be renamed to English:

| Layer | Example (PT) | Example (EN) |
|-------|-------------|--------------|
| Package | `com.selfguide.repository` | `com.selfguide.data.repository` |
| Package | `com.selfguide.ui.pontos` | `com.selfguide.presentation.ui.points` |
| Class | `PontoTuristico` | `TouristSpot` |
| Class | `PontosRepositoryImpl` | `TouristSpotRepositoryImpl` |
| Function | `buscarPontosProximos` | `findNearbyPoints` |
| Function | `marcarComoConsumido` | `markAsConsumed` |
| Variable | `usuarioId` | `userId` |
| Variable | `contentHash` | `contentHash` (already EN) |
| File | `PontoListScreen.kt` | `PointListScreen.kt` |

Rules:
- Classes/Files: `PascalCase`
- Functions/Variables: `camelCase`
- Packages: `lowercase`, dots as separators
- Constants: `UPPER_SNAKE_CASE`
- No Portuguese left in identifiers, comments, or resource keys within `shared`.

---

## 4. Layer Details

### 4.1 Domain Layer

**Package:** `com.selfguide.domain`

Contents:
- **Domain models:** pure business entities (e.g., `TouristSpot`, `AuthUser`, `Reputation`, `UserTier`, `Suggestion`, `Report`).
- **Repository interfaces:** `TouristSpotRepository`, `AuthRepository`, `ReputationRepository`, `SuggestionRepository`, `BillingService`, `UserTierCache`, `SecureStorage`, `PushTokenStorage`, etc.
- **Use cases:** one class per business action (e.g., `FindNearbyPointsUseCase`, `GetPointByIdUseCase`, `SignInUseCase`, `SignOutUseCase`, `RecordConsumptionUseCase`).

Use case signature pattern:
```kotlin
class FindNearbyPointsUseCase(
    private val repository: TouristSpotRepository
) {
    suspend operator fun invoke(
        userId: String,
        latitude: Double,
        longitude: Double,
        language: String = "pt-BR"
    ): Result<List<TouristSpot>>
}
```

### 4.2 Data Layer

**Package:** `com.selfguide.data`

Contents:
- **Repository implementations:** `TouristSpotRepositoryImpl`, `AuthRepositoryImpl`, etc.
- **Data sources (interfaces + implementations):**
  - `TouristSpotRemoteDataSource` / `TouristSpotRemoteDataSourceImpl` (Supabase via Ktor)
  - `TouristSpotLocalDataSource` / `TouristSpotLocalDataSourceImpl` (SQLDelight)
  - `AuthRemoteDataSource` (Supabase Auth)
  - `SecureStorageDataSource` (platform-specific secure storage)
- **Data models:**
  - DTOs: `TouristSpotDto` (Supabase JSON), `AuthSessionDto`
  - Entities: `TouristSpotEntity` (SQLDelight table row)
- **Mappers:** `TouristSpotDtoMapper`, `TouristSpotEntityMapper`, `AuthUserMapper`, etc.

Repository example:
```kotlin
class TouristSpotRepositoryImpl(
    private val remoteDataSource: TouristSpotRemoteDataSource,
    private val localDataSource: TouristSpotLocalDataSource
) : TouristSpotRepository {
    override suspend fun findNearbyPoints(...): Result<List<TouristSpot>> = runCatching {
        val dtos = remoteDataSource.fetchNearbyPoints(...)
        dtos.map { it.toDomain() }
    }
}
```

### 4.3 Presentation Layer

**Package:** `com.selfguide.presentation`

Contents:
- **ViewModels:** one per screen (e.g., `PointListViewModel`, `AuthViewModel`, `ProfileViewModel`, `SettingsViewModel`).
- **UI state:** sealed classes / data classes per screen (e.g., `PointListUiState`).
- **Screens (Compose):** `PointListScreen`, `PointDetailScreen`, `AuthScreen`, `ProfileScreen`, etc.
- **ViewModel factory / Koin bindings.**

ViewModel pattern:
```kotlin
class PointListViewModel(
    private val findNearbyPointsUseCase: FindNearbyPointsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(PointListUiState.Loading)
    val uiState: StateFlow<PointListUiState> = _uiState.asStateFlow()

    fun loadPoints(userId: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            _uiState.value = PointListUiState.Loading
            val result = findNearbyPointsUseCase(userId, lat, lon)
            _uiState.value = when (result) {
                is Result.Success -> PointListUiState.Success(result.value)
                is Result.Failure -> PointListUiState.Error(result.exception.message ?: "Unknown error")
            }
        }
    }
}
```

### 4.4 DI Layer (Koin per layer)

**Package:** `com.selfguide.di`

Contents (split from single `AuthModule`):
- `domainModule` — binds repository interfaces to use cases (use cases depend on repository interfaces)
- `dataModule` — binds repository interfaces to implementations + data sources
- `presentationModule` — binds ViewModels
- `platformModule` — platform-specific bindings (SecureStorage impl, HttpClient impl, SQLDelight driver)

Example:
```kotlin
val dataModule = module {
    single { TouristSpotRemoteDataSourceImpl(get(), get()) }
    single { TouristSpotLocalDataSourceImpl(get()) }
    single<TouristSpotRepository> { TouristSpotRepositoryImpl(get(), get()) }
}

val domainModule = module {
    single { FindNearbyPointsUseCase(get()) }
    single { SignInUseCase(get()) }
}

val presentationModule = module {
    factory { PointListViewModel(get()) }
    factory { AuthViewModel(get()) }
}
```

---

## 5. Execution Plan (by layer)

### Phase 1 — Domain Layer
1. Create `domain/` package structure.
2. Define domain models (port from `model/`).
3. Define repository interfaces (port from `repository/`).
4. Define use cases (one per business action).
5. Compile shared `commonMain`.

### Phase 2 — Data Layer
1. Create `data/` package structure.
2. Define data source interfaces (`RemoteDataSource`, `LocalDataSource`).
3. Define DTOs and Entities.
4. Implement data sources.
5. Implement repositories orchestrating remote + local.
6. Create mappers (DTO ↔ Domain, Entity ↔ Domain).
7. Compile shared `commonMain`.

### Phase 3 — Presentation Layer
1. Create `presentation/` package structure.
2. Create UI state classes per screen.
3. Create ViewModels depending on use cases.
4. Migrate Compose screens to use ViewModels (Koin-injected).
5. Compile shared `commonMain`.

### Phase 4 — DI Layer
1. Split `AuthModule`/`audioModule` into `domainModule`, `dataModule`, `presentationModule`, `platformModule`.
2. Bind interfaces to implementations per layer.
3. Wire platform-specific implementations (androidMain, iosMain).
4. Remove direct concrete instantiation in screens/ViewModels.
5. Compile all targets (Android, iOS).

### Phase 5 — Naming (English, all at once)
Run after layers compile OR interleaved per file:
1. Rename packages (`repository` → `data.repository`, `ui` → `presentation.ui`, etc.).
2. Rename classes, functions, variables, files to English.
3. Update all imports and references.
4. Compile all targets to verify no broken references.

> Note: Phases 1-4 can use temporary English names for new files; Phase 5 finalizes all remaining Portuguese identifiers across the whole `shared` module.

### Phase 6 — Verification
1. `./gradlew :shared:compileKotlinJvm` (or equivalent for all targets).
2. `:androidApp:assembleDebug` and iOS build if available.
3. Review that no Portuguese identifiers remain in `shared/src`.
4. Confirm SOLID: interfaces exist for repository/data source/ViewModel boundaries; no direct concrete instantiation across layers.

---

## 6. File Mapping (Current → Target)

| Current | Target |
|---------|--------|
| `repository/PontoTuristicoRepository.kt` | `domain/repository/TouristSpotRepository.kt` |
| `repository/PontosRepositoryImpl.kt` | `data/repository/TouristSpotRepositoryImpl.kt` |
| `model/PontoTuristico.kt` | `domain/model/TouristSpot.kt` + `data/model/TouristSpotDto.kt` + `data/model/TouristSpotEntity.kt` |
| `network/SupabaseAuthRepository.kt` | `data/repository/AuthRepositoryImpl.kt` + `data/remote/AuthRemoteDataSource.kt` |
| `auth/AuthRepository.kt` | `domain/repository/AuthRepository.kt` |
| `di/AuthModule.kt` | `di/dataModule.kt`, `di/domainModule.kt`, `di/presentationModule.kt`, `di/platformModule.kt` |
| `ui/pontos/PontoListScreen.kt` | `presentation/ui/points/PointListScreen.kt` + `presentation/viewmodel/PointListViewModel.kt` |
| `usecase/` (new) | `domain/usecase/FindNearbyPointsUseCase.kt`, etc. |

---

## 7. Acceptance Criteria

- [x] All identifiers in `shared/src` are in English (no Portuguese). SQL schema/generated query names and JSON `@SerialName`/string literals remain as external contracts.
- [x] Domain layer depends on nothing but itself and domain models.
- [x] Data layer implements domain repository interfaces.
- [x] Presentation layer depends on domain (use cases / domain repository interfaces), never on data directly.
- [x] DI uses Koin modules per layer (`dataModule`/`domainModule`/`presentationModule` + platform modules); interfaces bound to implementations.
- [x] Each repository has RemoteDataSource + LocalDataSource separation where applicable.
- [x] DTOs/Entities mapped to/from domain models via mappers.
- [x] All targets compile (`shared` Android + `androidApp` verified on Windows; `iosApp` mirrored with same quality but not compiled — no iOS toolchain on host).
- [x] `refactoring_plan.md` is the single source of truth for this refactoring.

---

**End of plan.**