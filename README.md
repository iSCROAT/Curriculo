# Vitae — Currículos profissionais em minutos 📄

App Android **offline-first** para criar, personalizar e exportar currículos (curriculum vitae)
para uso profissional ou acadêmico. Construído com **Kotlin + Jetpack Compose** e
**Material 3 Expressive** do Google, com ícones reais **Material Symbols Rounded**.

> v0.2 — galeria de modelos, preenchimento guiado com sugestões profissionais por cargo,
> personalização de cor/fonte/foto, ajuste à vaga e exportação em PDF, Word e TXT.
> Seus dados ficam **somente no seu aparelho**.

## ✨ Funcionalidades (v0.2)

- **Galeria com 7 modelos**: Clássico, Moderno, Elegante, Essencial/ATS, Executivo, Acadêmico e Vibrante — troca sem perder conteúdo.
- **Editor de design**: cor de destaque (8 cores + padrão do modelo) e fonte (auto / sem serifa / serifada), refletidos no preview e na exportação.
- **Foto opcional**: escolhida da galeria, reduzida e com rotação corrigida localmente; aparece no PDF e no preview (exceto no modelo ATS).
- **Ajustar à vaga** (inspirado no [TailorCV](https://github.com/SherLock707/TailorCV), MIT): cole a descrição da vaga e o app destaca palavras-chave, sugere habilidades do catálogo e **poliza** resumo/frases (tom formal, sem inventar nada) — 100% offline.
- **Assistente em 7 etapas**: dados pessoais → resumo → experiência → formação → habilidades → idiomas → revisão.
- **"Exemplos dos nossos especialistas"**: catálogo offline com frases de realização, resumos e habilidades para 10 cargos, com busca sem acentos.
- **Exportação em 3 formatos**: **PDF** (A4, paginado, sem cortar dados), **Word (.docx)** (OOXML gerado localmente, abre no Word/Docs/LibreOffice) e **TXT** (texto simples para sistemas ATS) — compartilhar ou salvar.
- **Persistência local automática** (um JSON por currículo, escrita atômica).
- **Material 3 Expressive**: `MotionScheme.expressive()`, shape morphing nos botões, `LoadingIndicator`, cantos generosos, cores dinâmicas (Material You) e tema claro/escuro.
- **Privacidade (LGPD)**: sem permissão de INTERNET, sem backup em nuvem, sem rastreamento.
- **Qualidade**: lint bloqueante no CI + testes unitários de domínio, estilo e exportadores.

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
| DOCX / TXT | OOXML via `java.util.zip` + texto puro (sem dependências) |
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

> Cada push dispara build + testes unitários + **lint bloqueante**. O APK só é publicado se tudo passar.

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

Ver [docs/ROADMAP.md](docs/ROADMAP.md) — próximos passos: backup JSON, testes de
screenshot/UI e o **modo IA (v2)** com a metodologia do TailorCV (ajuste por vaga
com prompts verídicos, temperatura 0, consentimento LGPD e chave do próprio usuário).

## 🤝 Contribuindo

Ver [CONTRIBUTING.md](CONTRIBUTING.md). Licença: [Apache-2.0](LICENSE).
