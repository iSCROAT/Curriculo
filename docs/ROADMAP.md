# Roadmap — Vitae

## v0.1 — MVP instalável ✅ (este branch)
- [x] Scaffold Kotlin + Compose + Material 3 Expressive
- [x] Galeria com 4 modelos (Clássico, Moderno, Elegante, ATS)
- [x] Assistente de preenchimento em 7 etapas com auto-save
- [x] Catálogo offline de sugestões por cargo (10 cargos) com busca
- [x] Preview fiel + troca de modelo
- [x] Exportação PDF A4 paginada (compartilhar / salvar)
- [x] Persistência local JSON + configurações (tema, cores dinâmicas)
- [x] CI GitHub Actions: build + testes + lint + APK artifact
- [x] Testes unitários de domínio + smoke test de tema

## v0.2 — Qualidade e personalização 🚧 (este branch)
- [x] Migração para AGP 9.5 + built-in Kotlin + compileSdk 37.1 (feita no MVP para habilitar o Expressive estável)
- [x] Lint bloqueante (`abortOnError=true`) — erros impedem o build no CI
- [x] Editor de design: cor de destaque (8 cores) e fonte (auto/sans/serif) no wizard e no preview
- [x] Foto no currículo (opcional; redução para 1024 px + correção EXIF, tudo local)
- [x] Mais modelos: 7 no total (+ Executivo, Acadêmico, Vibrante) com miniaturas
- [x] Export DOCX (OOXML manual) e TXT (ATS), além do PDF — seletor de formato no preview
- [x] **Ajustar à vaga** (metodologia TailorCV, MIT, offline): palavras-chave da descrição, sugestão de habilidades do catálogo e polimento de tom (`JobMatch` + `TextPolish`) — sem inventar conteúdo
- [x] Testes unitários novos: ResumeStyle, TextPolish, JobMatch, DOCX/TXT/nomes de arquivo

## v0.3 — Polimento
- [ ] Testes de screenshot do PDF + testes de UI do wizard
- [ ] Backup/exportação do JSON do currículo (portabilidade)
- [ ] Espaçamento/tamanho de fonte configuráveis
- [ ] Recorte manual da foto

## v1.0 — Distribuição
- [ ] Assinatura de release (keystore em secrets do GitHub) + workflow de release
- [ ] Publicação na Play Store (targetSdk atualizado, política de privacidade)
- [ ] Acessibilidade completa (TalkBack, tamanhos de fonte) + inglês (en)

## v2.0 — Modo IA 🤖
- [ ] `SuggestionEngine` plugável (offline / nuvem / on-device)
- [ ] Resumo profissional gerado a partir da experiência preenchida
- [ ] Reescrita de bullets orientada a resultados, concisa e no tom do cargo
- [ ] **Ajuste à vaga com IA** — prompts no estilo TailorCV: por seção + passe final de
      coerência, temperatura 0, "não inventar nem exagerar" (a base offline já existe na v0.2)
- [ ] Consentimento LGPD explícito + minimização de dados no prompt
- [ ] Chave de API do usuário (nunca em código) ou Gemini Nano on-device com fallback
