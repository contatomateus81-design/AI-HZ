# Horizonte Auto Helper

Projeto Android inicial em Kotlin + Jetpack Compose.

## Configuração escolhida
- Teclado físico conectado ao celular por USB OTG.
- Mapeamento padrão: W = frente, A = esquerda, S = trás, D = direita.
- O teclado envia as teclas diretamente ao aplicativo que estiver em foco.
- O AccessibilityService observa eventos de teclado quando o Android os disponibiliza e retorna `false`, sem consumir as teclas.
- Comando predefinido: `/vprofissao`, disponibilizado para cópia e uso manual.

## Limites importantes do Android
Um AccessibilityService comum não consegue capturar uma tecla, alterar o evento e reinjetá-lo em outro aplicativo. Por isso, este projeto não tenta simular ou reenviar entradas. A compatibilidade da observação de teclas depende da versão do Android, do fabricante e das permissões concedidas.

## Instalar e executar
1. Abra a pasta do projeto no Android Studio.
2. Use JDK 17 e instale Android SDK Platform 35.
3. Aguarde a sincronização do Gradle.
4. Conecte o celular, habilite a depuração USB se for instalar pelo Android Studio e execute o app.
5. Conecte o teclado por um adaptador USB OTG.
6. No app, toque em **Abrir configurações de acessibilidade** e habilite **Monitor de teclado USB**.
7. Volte ao app e teste WASD no campo de teste de um app compatível; em seguida teste no jogo com o jogo em primeiro plano.

## Escopo desta primeira versão
Esta base fornece configuração e observação de teclado físico, além de um atalho para copiar o comando configurado. Não automatiza partidas, não envia comandos no chat, não simula toques e não tenta contornar mecanismos de verificação ou regras do jogo.

## Próximas etapas técnicas
- Tela de diagnóstico de conexão USB/HID.
- Preferências para editar o comando e o mapeamento.
- Histórico local de sessões e exportação de logs.
- Testes de compatibilidade em diferentes versões Android.
