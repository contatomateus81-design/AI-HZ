**USE SEMPRE ESTA PASTA PARA TRABALHAR NO PROJETO**

### Local de trabalho: '/storage/emulated/0/Documents/SAMP_Launcher_Workspace/'

### Arquivos que podem ser usados: '/storage/emulated/0/Download/gta/Nyx-Launcher/'

## RELATÓRIO ATUALIZADO PARA MELHOR IDENTIFICAÇÃO DE SOLICITAÇÕES.

----------------------------------------------------------------------------------------------------------------------------------------



### READAI — CORREÇÃO DO BUILD DO NYX LAUNCHER

Repositório: `contatomateus81-design/AI-HZ` Branch: `main`

### 1\. Corrigir o erro atual

A última compilação falhou com:

```text
Android resource linking failed
AndroidManifest.xml:12
resource mipmap/ic_launcher not found
```

O projeto já possui o arquivo:

`image/icon/ic_launcher.png`

O problema é que o Manifest aponta para `@mipmap/ic_launcher`, mas esse recurso não existe no diretório Android.

Fazer o seguinte:

* Verificar se `image/icon/ic_launcher.png` existe e é válido.

* Criar `app/src/main/res/drawable-nodpi/`, se necessário.

* Copiar o ícone para `app/src/main/res/drawable-nodpi/ic_launcher.png`.

* Abrir `app/src/main/AndroidManifest.xml`.

* Alterar as referências de ícone para:

```xml
android:icon="@drawable/ic_launcher"
android:roundIcon="@drawable/ic_launcher"
```

6\. Verificar se há outras referências de ícones adaptativos e garantir que não apontem para recursos inexistentes.

Não apagar os arquivos originais da identidade visual Nyx.

### 2\. Verificar todos os recursos Android

Auditar o Manifest e os XMLs do projeto.

Conferir todas as referências:

* `@drawable`

* `@mipmap`

* `@string`

* `@color`

* `@style`

* `@xml`

* `@font`

* `@raw`

* `@menu`

* `@navigation`

Corrigir referências inexistentes sem remover funcionalidades ou modificar desnecessariamente a interface.

### 3\. Verificar o Gradle

Conferir:

* `settings.gradle`

* `build.gradle`

* `app/build.gradle`

* `gradle/wrapper/gradle-wrapper.properties`

* `.github/workflows/build.yml`

Manter Java 17 e Gradle 8.4.

O projeto não possui `gradle-wrapper.jar`, portanto o workflow deve continuar instalando Gradle diretamente, sem depender do wrapper.

Não atualizar dependências ou versões sem necessidade técnica comprovada.

### 4\. Compilar novamente

Executar:

```bash
gradle clean assembleDebug --stacktrace
```

Se houver outros erros:

* Identificar a causa.

* Corrigir o arquivo responsável.

* Executar novamente.

* Repetir até a compilação funcionar.

Não ignorar erros e não declarar sucesso antes da conclusão.

### 5\. Verificar o APK

Confirmar que o arquivo foi gerado em:

`app/build/outputs/apk/debug/app-debug.apk`

Verificar:

* Existência do arquivo.

* Tamanho maior que zero.

* Validade do APK.

* Identificação do pacote Android.

### 6\. Publicar o APK

Garantir que o workflow tenha uma etapa de upload:

```yaml
- name: Upload APK
  uses: actions/upload-artifact@v4
  with:
    name: nyx-launcher-debug-apk
    path: app/build/outputs/apk/debug/app-debug.apk
    if-no-files-found: error
```

O workflow só pode terminar com sucesso se o APK tiver sido gerado e publicado.

### 7\. Commit e push

* Salvar todas as correções.

* Fazer commit.

* Enviar para `main`.

* Preservar o histórico existente.

* Não utilizar `git push --force`.

* Não descartar alterações anteriores.

### 8\. Relatório obrigatório

Ao terminar, informar:

* Arquivos modificados.

* Erros encontrados e corrigidos.

* Resultado da compilação.

* Caminho e tamanho do APK.

* Confirmação de que o APK é válido.

* Link da execução do GitHub Actions.

* Link do artefato para download.

* Hash do commit enviado.

Se ainda houver falhas, apresentar os logs e explicar exatamente o que falta.

### 9\. Limite desta etapa

Esta tarefa é somente para corrigir a compilação e gerar o APK.

Não considerar o SA-MP funcional apenas porque o aplicativo abre.

Depois será necessário validar separadamente:

* Runtime do GTA San Andreas.

* Integração do cliente SA-MP.

* Conexão real com servidores.

* Importação e configuração dos arquivos do jogo.

* Integração dos loaders e mods.

CRITÉRIO FINAL: APK compilado com sucesso, validado e disponível para download no GitHub Actions.
