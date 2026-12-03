# Arquitetura — Vitae

## Visão geral

App de módulo único (`:app`), 100% offline, organizado em camadas simples:

```
com.iscroat.vitae
├── data/        Modelos @Serializable, ResumeStore (JSON em filesDir), SettingsStore,
│                SuggestionCatalog (assets), TemplateSpec (7 modelos), ResumeStyle
├── domain/      Regras puras e testáveis: Validation, Dates, SuggestionSearch,
│                JobMatch + TextPolish (ajuste à vaga offline, metodologia TailorCV)
├── pdf/         PdfExporter (medir → paginar → desenhar), DocxExporter (OOXML via zip),
│                TxtExporter (ATS), ResumeExporter (dispatch por formato), ExportNames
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

Cor de destaque e fonte efetivas vêm de `ResumeStyle` (override do usuário → padrão do
modelo). A foto vive em `filesDir/photos/<resumeId>.jpg`, reduzida a 1024 px com rotação
EXIF corrigida no momento da escolha — o exportador só desenha, nunca processa rede.

## Exportação multi-formato

`ResumeExporter` despacha para PDF, DOCX ou TXT conforme `ExportFormat`:

- **DOCX**: OOXML mínimo (`[Content_Types].xml`, `_rels/.rels`, `word/document.xml`)
  escrito com `java.util.zip` — sem bibliotecas externas, compatível com Word/Docs/LibreOffice.
- **TXT**: texto puro com seções em caixa alta, pensado para parsers ATS.
- Todos gravam em `cacheDir/exports` com nome sanitizado (`ExportNames`) e são
  compartilhados/salvos somente por ação explícita do usuário.

## Ajuste à vaga (offline, inspirado no TailorCV)

O TailorCV (Python + Ollama + WeasyPrint, MIT) não roda no Android; portamos a
**metodologia** em duas peças puras e testáveis:

- `JobMatch.keywords/suggestSkills`: extrai requisitos da descrição da vaga (stopwords
  PT/EN, sem acentos) e cruza com o catálogo de habilidades — apenas sugere, nunca adiciona sozinho.
- `TextPolish.polish`: normaliza espaços, remove "eu" inicial, capitaliza e pontua —
  melhora o tom **sem inventar ou exagerar** (mesma regra dos prompts do TailorCV).

Na v2, o `SuggestionEngine` com IA receberá os mesmos princípios em prompts
(por seção + passe de coerência, temperatura 0, veracidade).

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
  busca de sugestões sem acentos, especificação dos 7 modelos, ResumeStyle (cor/fonte),
  TextPolish, JobMatch e exportadores DOCX/TXT (zip válido, XML escapado, nomes de arquivo).
- **Instrumentação (`app/src/androidTest`)**: smoke test do tema; expandir com fluxos
  do wizard e testes de screenshot do PDF na v0.3.
- CI roda `assembleDebug testDebugUnitTest lintDebug` a cada push; **lint é bloqueante**
  (`abortOnError=true`) e o APK só é publicado se tudo passar.
