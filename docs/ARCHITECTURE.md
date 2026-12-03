# Arquitetura — Vitae

## Visão geral

App de módulo único (`:app`), 100% offline, organizado em camadas simples:

```
com.iscroat.vitae
├── data/        Modelos @Serializable, ResumeStore (JSON em filesDir), SettingsStore,
│                SuggestionCatalog (assets), TemplateSpec (4 modelos)
├── domain/      Regras puras e testáveis: Validation, Dates, SuggestionSearch
├── pdf/         PdfExporter — motor de layout próprio (medir → paginar → desenhar)
├── ui/
│   ├── theme/   Material 3 Expressive (MotionScheme.expressive(), shapes, cores dinâmicas)
│   ├── components/  ExpressiveButton (shape morphing), WizardProgress, SuggestionPicker,
│   │                ResumeThumb, ResumePagePreview
│   ├── screens/ Home, Templates, Wizard (7 etapas), Preview
│   └── ViewModels.kt + AppNav.kt
├── VitaeApp.kt  AppContainer (DI manual)
└── MainActivity.kt
```

## Fluxo de dados

- `ResumeStore` é a fonte da verdade: `StateFlow<List<Resume>>` carregado de
  `filesDir/resumes/*.json` na inicialização. Escritas são atômicas (tmp + rename)
  e protegidas por `Mutex`.
- ViewModels expõem `StateFlow`; as telas coletam com `collectAsStateWithLifecycle`.
- O Wizard salva a cada alteração (auto-save) — fechar o app não perde conteúdo.
- O Preview observa o store, então mudanças de modelo aparecem na hora.

## Motor de PDF

`PdfExporter` não usa WebView nem bibliotecas externas:

1. Cada bloco (título de seção, linha, bullet) vira um `Op` medido com `StaticLayout`.
2. Os ops são **paginados por coluna** antes de desenhar (nada é cortado entre páginas).
3. Renderização por modelo: duas colunas, barra lateral, centralizado serifado ou ATS.

O preview Compose (`ResumePagePreview`) é uma aproximação; **o PDF é a fonte da verdade**.

## Privacidade / LGPD

- Sem permissão `INTERNET` no manifesto → nenhum dado trafega.
- `allowBackup=false` → sem cópia automática para a nuvem.
- PDFs exportados ficam em `cacheDir/exports` e são compartilhados via `FileProvider`
  somente por ação explícita do usuário.
- Antes de qualquer recurso de IA em nuvem (v2), deve existir tela de consentimento
  explícito informando quais dados serão enviados e para qual provedor.

## Modo IA (v2) — ponto de extensão já previsto

O catálogo offline implementa o contrato conceitual de "sugestões por cargo".
Na v2, introduzir:

```kotlin
interface SuggestionEngine {
    suspend fun summarize(resume: Resume): String
    suspend fun bulletsFor(role: String, context: Resume): List<String>
}
```

Implementações planejadas:
- `OfflineSuggestionEngine` (atual catálogo — padrão, sem rede);
- `CloudSuggestionEngine` (chave de API do próprio usuário; Gemini/OpenAI; consentimento LGPD);
- `OnDeviceSuggestionEngine` (Gemini Nano via AICore, apenas aparelhos compatíveis, com fallback).

Regras: chaves nunca hardcoded nem commitadas; dados pessoais minimizados no prompt;
fallback offline sempre disponível.

## Testes

- **JVM (`app/src/test`)**: validação, datas pt-BR, codec JSON (round-trip/migração),
  busca de sugestões sem acentos, especificação dos modelos.
- **Instrumentação (`app/src/androidTest`)**: smoke test do tema; expandir com fluxos
  do wizard e testes de screenshot do PDF na v0.2.
- CI roda `assembleDebug testDebugUnitTest lintDebug` a cada push e publica o APK.
