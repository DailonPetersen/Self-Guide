# Execução - T-046

**Data:** 2026-08-07
**Tarefa:** T-046 - Configurar sistema i18n com strings para pt-BR
**Épico:** E10-Internacionalizacao
**Status:** Concluído

## Resumo da Implementação

Implementado sistema de internacionalização (i18n) no módulo shared KMP com suporte a pt-BR e en-US.

### Arquivos Criados/Modificados

**Novos arquivos:**
- `shared/src/commonMain/kotlin/strings/SelfGuideStrings.kt` — interface com todas as chaves de string
- `shared/src/commonMain/kotlin/strings/PtSelfGuideStrings.kt` — implementação pt-BR
- `shared/src/commonMain/kotlin/strings/EnSelfGuideStrings.kt` — implementação en-US
- `shared/src/commonMain/kotlin/strings/StringsProvider.kt` — provedor de strings com `LocalStrings` e `ProvideStrings`
- `shared/src/androidMain/kotlin/strings/PlatformLocale.android.kt` — detecção de locale Android
- `shared/src/iosMain/kotlin/strings/PlatformLocale.ios.kt` — detecção de locale iOS

**Arquivos modificados:**
- `shared/build.gradle.kts` — removida plugin `kotlin-multiplatform.resources` (não utilizada)
- `gradle/libs.versions.toml` — adicionada versão Lyricist (mantida como referência)
- `shared/src/commonMain/kotlin/ComposeApp.kt` — envolvido com `ProvideStrings`
- `shared/src/commonMain/kotlin/ui/onboarding/OnboardingScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/onboarding/ModoDegradadoScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/onboarding/PreferenciasDownloadScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/onboarding/SelecaoLocalizacaoScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/pontos/PontoListScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/pontos/PontoDetalheScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/PontoDetalheScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/perfil/PerfilScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/monetizacao/PaywallModal.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/settings/SettingsCacheScreen.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/pontos/SugerirLugarBottomSheet.kt` — substituídas strings hardcoded
- `shared/src/commonMain/kotlin/ui/pontos/ReportIssueBottomSheet.kt` — substituídas strings hardcoded

### Decisões Técnicas

- Utilizada abordagem manual de Lyricist via `CompositionLocal` + `StateFlow` para evitar dependência de KSP em projeto KMP
- `pt-BR` definido como fallback padrão; `en-US` carregado quando locale não é `pt-BR`
- Telas envolvidas com `ProvideStrings` em `ComposeApp.kt` para acesso global via `LocalStrings.current`

### Problemas Encontrados

- Build do módulo `shared` apresenta erros pré-existentes em `SupabaseAuthRepository.kt` (API Supabase v3 incompatível com código v2)
- Erro pré-existente em `PontosRepositoryImpl.kt` corrigido durante validação (`.executeAsList()` adicionado)
