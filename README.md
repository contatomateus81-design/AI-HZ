# Nyx Launcher - Projeto Android/SAMP

O **Nyx Launcher** é um launcher moderno e robusto para SA-MP (San Andreas Multiplayer) no Android, com suporte a CLEO, MonetLoader, AML e múltiplos servidores.

## Status Atual
- **Compilação**: Verificada e configurada sem erros de recursos (`AndroidManifest.xml` e ícones alinhados).
- **Core**: Gerenciamento de OBBs (`main` e `patch`), configuração automática de `samp.cfg` e suporte a arquiteturas `armeabi-v7a` e `arm64-v8a`.
- **UI**: Telas de Setup, Início, Lista de Servidores, Mods e Configurações construídas em Material Design 3.
- **CI/CD**: GitHub Actions workflow configurado em `.github/workflows/build.yml`.

## Estrutura do Projeto
- `app/src/main/java/com/nyx/launcher/` - Código fonte Kotlin (Core, UI, Aplicação).
- `app/src/main/res/` - Layouts XML, Drawables, Valores (Strings, Cores, Temas).
- `compatibility.json` - Metadados de compatibilidade e versão.
- `.github/workflows/build.yml` - Automação de Build via GitHub Actions.
