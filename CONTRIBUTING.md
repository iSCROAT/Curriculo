# Contribuindo

Obrigado por querer melhorar o Vitae!

## Fluxo

1. Crie uma branch a partir da `main` (ou trabalhe na branch da sessão).
2. Rode localmente antes de enviar:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest lintDebug
   ```
3. Abra um PR descrevendo a mudança e como testar. O CI precisa ficar verde.

## Convenções

- **Idioma**: strings e docs em pt-BR; código e identificadores em inglês.
- **UI**: sempre via tokens do tema (`MaterialTheme.colorScheme/shapes/typography/motionScheme`).
  Nada de cores hardcoded nas telas (o PDF/preview usa cores de "papel" intencionais).
- **Ícones**: Material Symbols Rounded em `res/drawable/ic_*.xml` (não usar emojis como ícone).
- **Domínio puro**: regras de negócio em `domain/` sem imports de Android, com testes JVM.
- **Privacidade**: não adicionar permissão de rede sem discussão + consentimento LGPD.
- **Segredos**: nunca commitar keystores, chaves de API ou `local.properties` (veja `.gitignore`).

## Reportando bugs

Use os templates de issue. Inclua passos de reprodução, versão do app e do Android.
