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

## v0.2 — Qualidade e personalização
- [x] Migração para AGP 9.5 + built-in Kotlin + compileSdk 37.1 (feita no MVP para habilitar o Expressive estável)
- [ ] Lint bloqueante (`abortOnError=true`) + baseline
- [ ] Editor de design: cor de destaque, fonte (sans/serif), espaçamento
- [ ] Foto no currículo (opcional, recorte local)
- [ ] Mais modelos (6–12) e miniaturas reais
- [ ] Testes de screenshot do PDF + testes de UI do wizard
- [ ] Export DOCX e TXT (além do PDF)
- [ ] Backup/exportação do JSON do currículo (portabilidade)

## v1.0 — Distribuição
- [ ] Assinatura de release (keystore em secrets do GitHub) + workflow de release
- [ ] Publicação na Play Store (targetSdk atualizado, política de privacidade)
- [ ] Acessibilidade completa (TalkBack, tamanhos de fonte) + inglês (en)

## v2.0 — Modo IA 🤖
- [ ] `SuggestionEngine` plugável (offline / nuvem / on-device)
- [ ] Resumo profissional gerado a partir da experiência preenchida
- [ ] Reescrita de bullets orientada a resultados, concisa e no tom do cargo
- [ ] Consentimento LGPD explícito + minimização de dados no prompt
- [ ] Chave de API do usuário (nunca em código) ou Gemini Nano on-device com fallback
