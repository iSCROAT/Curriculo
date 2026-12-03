# Vitae — Currículos profissionais em minutos 📄

App Android **offline-first** para criar, personalizar e exportar currículos (curriculum vitae)
para uso profissional ou acadêmico. Construído com **Kotlin + Jetpack Compose** e
**Material 3 Expressive** do Google, com ícones reais **Material Symbols Rounded**.

> MVP v0.1 — galeria de modelos, preenchimento guiado com sugestões profissionais por cargo,
> preview fiel e exportação em PDF. Seus dados ficam **somente no seu aparelho**.

## ✨ Funcionalidades (v0.1)

- **Galeria com 4 modelos**: Clássico (duas colunas), Moderno (barra lateral), Elegante (serifado) e Essencial/ATS (amigo dos robôs de triagem).
- **Assistente em 7 etapas**: dados pessoais → resumo → experiência → formação → habilidades → idiomas → revisão.
- **"Exemplos dos nossos especialistas"**: catálogo offline com frases de realização, resumos e habilidades para 10 cargos, com busca sem acentos.
- **Preview fiel** do currículo + troca de modelo sem perder conteúdo.
- **Exportação em PDF** (A4, paginado, sem cortar dados) — compartilhar ou salvar no dispositivo.
- **Persistência local automática** (um JSON por currículo, escrita atômica).
- **Material 3 Expressive**: `MotionScheme.expressive()`, shape morphing nos botões, `LoadingIndicator`, cantos generosos, cores dinâmicas (Material You) e tema claro/escuro.
- **Privacidade (LGPD)**: sem permissão de INTERNET, sem backup em nuvem, sem rastreamento.

## 🧱 Stack

| Camada | Tecnologia |
| --- | --- |
| Linguagem | Kotlin 2.3 |
| UI | Jetpack Compose + Material3 1.5 (Expressive) |
| Ícones | Material Symbols Rounded (vector drawables oficiais) |
| Navegação | Navigation Compose |
| Estado | ViewModel + StateFlow |
| Persistência | Arquivos JSON (kotlinx.serialization) em `filesDir` |
| PDF | `android.graphics.pdf.PdfDocument` (nativo, sem dependências) |
| Build | AGP 9.5.3 · Gradle 9.6 · JDK 17 · **built-in Kotlin** (KGP 2.4.21) |
| SDK | minSdk 26 · targetSdk 37 · compileSdk 37.1 |
| CI/CD | GitHub Actions → APK instalável como artifact |

## 📲 Como instalar no seu Android (via CI)

1. Abra a aba **Actions** deste repositório no GitHub.
2. Clique na execução mais recente do workflow **Android CI** (verde ✅).
3. Em **Artifacts**, baixe **`vitae-debug-apk`** (um `.zip` contendo o `app-debug.apk`).
4. Transfira o `.apk` para o celular (ou baixe direto pelo navegador do aparelho).
5. Toque no APK e permita **"Instalar apps desconhecidos"** para o app de arquivos/navegador.
6. Pronto — o Vitae aparece na gaveta de apps. O APK debug já é assinado com a chave de depuração.

> Cada push dispara build + testes unitários + lint. O APK só é publicado se tudo passar.

## 🛠️ Build local

Requisitos: JDK 17 e Android SDK (platform 37 / API 37.1 — o AGP baixa sob demanda
com as licenças aceitas). O Material3 1.5 (Expressive) e o Compose 1.13 exigem
AGP 9.1+ e compileSdk 37.1; por isso o projeto usa AGP 9.5.3 com built-in Kotlin.
Depois:

```bash
./gradlew assembleDebug          # APK em app/build/outputs/apk/debug/
./gradlew testDebugUnitTest      # testes unitários (JVM)
./gradlew lintDebug              # relatório de lint
```

## 🔒 Privacidade

O MVP não declara a permissão `INTERNET`: nenhum dado sai do aparelho. O PDF é gerado
localmente e compartilhado apenas quando você escolhe (share sheet / salvar como).
`allowBackup=false` evita cópia automática para a nuvem. Detalhes em
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## 🗺️ Roadmap

Ver [docs/ROADMAP.md](docs/ROADMAP.md) — inclui o **modo IA (v2)** para preenchimento
profissional e resumido, export DOCX/TXT, editor de cores/fontes e mais modelos.

## 🤝 Contribuindo

Ver [CONTRIBUTING.md](CONTRIBUTING.md). Licença: [Apache-2.0](LICENSE).
