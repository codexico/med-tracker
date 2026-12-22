# 🚀 Guia de Release e Publicação

Este documento descreve o procedimento padrão para gerar uma nova versão do app **Meus Remedinhos**.

---

## 📦 Ambiente de Build

Os builds e testes rodam **nativamente no host**, seja pelo Android Studio ou pelo terminal local com `./gradlew`.

**Pré-requisitos:**
- Android SDK configurado (`ANDROID_HOME` ou `local.properties`).
- JDK **17+** (ou o JBR embutido no Android Studio). Para rodar `./gradlew` pelo terminal, garanta que `JAVA_HOME` esteja exportado (ex.: via `mise` ou apontando para o JBR do Android Studio).

---

## 🛠 Script de Automação (Recomendado)

Para facilitar o processo, existe um script que executa todas as etapas abaixo automaticamente.

**Uso:**
```bash
./scripts/release.sh [patch|minor|major]
```
*(Se não especificado, o padrão é `patch`)*

---

## 📋 Procedimento Detalhado (Manual ou via Script)

As etapas a seguir são executadas na ordem correta para garantir a integridade do release:

### 1. Testes Automatizados
O primeiro passo de qualquer release é garantir que nada foi quebrado.
```bash
./gradlew testDebugUnitTest
```

### 2. Commit de Alterações Pendentes
Nenhuma alteração relevante deve ficar de fora do binário gerado. Verifique o que está pendente e adicione explicitamente apenas os arquivos do release (evitando arquivos locais da IDE).
```bash
git status
git add <arquivos>
git commit -m "feat/fix: descrição das mudanças antes do release"
```

### 3. Bump de Versão (Gradle)
No arquivo `app/build.gradle.kts`, atualize o bloco `defaultConfig`:
- **`versionCode`**: Incremente em +1 obrigatoriamente.
- **`versionName`**: Atualize conforme o tipo de release (Major, Minor ou Patch).

### 4. Build para Produção
Gere o binário de produção (Bundle) para a Play Store.
```bash
./gradlew clean :app:bundleRelease
```

### 5. Commit de Versão e Tagging
Realize o commit apenas da alteração no `build.gradle.kts` e crie a tag Git correspondente.
```bash
git add app/build.gradle.kts
git commit -m "Release v<versionName> (<versionCode>)"
git tag -a v<versionName> -m "Release version <versionName>"
```

### 6. Sincronização do Repositório (Push)
Envie todos os commits e a tag para o servidor remoto.
```bash
git push origin main --follow-tags
```
```bash
gh release create v<versionName> --generate-notes
```

---

## 📋 Instruções para o AI Agent

Quando o usuário solicitar um **"Release"**, o Agent deve agir como um pair programmer sênior e seguir este protocolo:

1.  **Ambiente**: Executar os builds e testes nativamente no host (via Gradle do Android Studio ou `./gradlew` com `JAVA_HOME` configurado).
2.  **Tests**: Rodar os testes unitários (`testDebugUnitTest`).
3.  **Check-in**: Verificar `git status` e commitar explicitamente os arquivos pendentes relevantes (nunca arquivos locais da IDE).
4.  **Version Bump**: Incrementar `versionCode` (+1) e `versionName` (Major, Minor ou Patch).
5.  **Build**: Executar `clean :app:bundleRelease` para gerar o bundle assinado.
6.  **Finalize Git**: Commitar apenas `app/build.gradle.kts`, criar a tag anotada `v<versionName>`, executar `git push origin main --follow-tags` e criar o release no GitHub com `gh release create v<versionName> --generate-notes`.
7.  **Relatório**: Informar o sucesso, a nova versão, a URL do GitHub Release e o local do arquivo `.aab`.

> [!IMPORTANT]
> O processo de release só é considerado completo após o **Push** bem-sucedido para o repositório remoto.

---

## 🌍 Publicação na Play Store

1.  O arquivo gerado estará em: `app/build/outputs/bundle/release/app-release.aab`.
2.  Faça o upload manualmente no [Google Play Console](https://play.google.com/console/).
