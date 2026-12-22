# Meus Remedinhos — Regras do Projeto

## Ambiente de Build
- Builds, testes e releases rodam **nativamente no host** (Android Studio ou `./gradlew` com `JAVA_HOME` configurado) — não usar Distrobox.

## Localização
- Toda string visível ao usuário deve ficar em recursos XML (nunca hardcoded), mantendo paridade 1:1 entre `app/src/main/res/values/strings.xml` (PT-BR) e `app/src/main/res/values-en/strings.xml` (EN-US).

## Testes e Compose UI
- **Contrato de testes:** Preservar `contentDescription = "Stock"` no ícone de estoque da `DashboardScreen` (usado por testes instrumentados existentes).
- **Animações testáveis:** Em composables cobertos por Compose UI Tests (ex.: `ui/help/`), evitar `rememberInfiniteTransition()` (pode travar a espera de idle do teste); usar loops com `LaunchedEffect` + `delay` dirigindo animações finitas (`animate*AsState`, `AnimatedVisibility`) e pausar quando `LocalInspectionMode.current` for `true`.
- **Emulador para regressão UI:** Executar a suíte completa de `connectedDebugAndroidTest` em emulador padrão (`1080x2400`), pois telas menores (`720x1280`) podem falhar por limite de scroll no `EventCard`.

## Releases
- Seguir [docs/RELEASE_GUIDE.md](docs/RELEASE_GUIDE.md): rodar `app:testDebugUnitTest`, atualizar `versionCode` (+1) e `versionName` em `app/build.gradle.kts`, validar `clean :app:bundleRelease` **antes** de commitar/tagear (`Release v<versionName> (<versionCode>)`), enviar com `git push origin main --follow-tags` e publicar via `gh release create v<versionName> --generate-notes`.

## Persistência e Migrações Room
- **Proibido migração destrutiva:** Nunca adicionar `fallbackToDestructiveMigration` (nem variantes) ao `AppDatabase`.
- **Schema versionado:** Manter sempre `exportSchema = true` em `AppDatabase` e commitar os arquivos JSON exportados em `app/schemas/`.
- **Evolução segura:** Nunca alterar uma `@Entity` já publicada sem incrementar `@Database(version = ...)`, implementar uma `Migration` não-destrutiva em `AppDatabaseMigrations`, atualizar os hashes/verificações em `DatabaseSafetyTest` e cobrir a nova versão em `AppDatabaseMigrationTest`.
