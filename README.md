# PAUTA VIVA 48 — aplicativo Android horizontal

Aplicativo Android nativo simples que exibe o editor HTML do PAUTA VIVA dentro de WebView, sem barras do Chrome.

## Compilar APK no GitHub

1. Crie um repositório no GitHub (privado, se preferir).
2. Descompacte **todo o conteúdo** deste ZIP na raiz do repositório. A pasta oculta `.github` precisa ser enviada também.
3. Abra **Actions** > **Compilar APK - PAUTA VIVA** > **Run workflow** (ou faça um push para `main`).
4. Depois que o fluxo ficar verde, abra o trabalho e baixe **PAUTA-VIVA-48-Android-APK** em **Artifacts**.
5. Extraia o ZIP de artefatos e instale `app-debug.apk` no Android autorizando a instalação a partir do app que você usa para abrir APKs.

**Não envie apenas o HTML para Actions.** O GitHub precisa de todos os arquivos do projeto Android, inclusive `app/`, `build.gradle`, e `.github/workflows/gerar-apk.yml`.

## O que muda
- Orientação **horizontal nativa** (`sensorLandscape`).
- Interface imersiva sem barras do navegador ou do sistema, com tentativa de restaurá-la ao voltar para o aplicativo.
- Controles de Lupa e Horizontal removidos do editor.
- Teclado numérico flutuante, pautas, símbolos e playback preservados.
- Arquivos MusicXML/.pviva podem ser escolhidos pelo seletor do Android.
- Arquivos criados por `downloadFile()` são gravados em **Downloads/PautaViva** no Android 10 ou superior.
- O link externo de reconhecimento Sheetscan é aberto no navegador instalado; o OMR não funciona automaticamente offline.

## Observações técnicas
- Este pacote gera um **APK de depuração**, adequado a testes pessoais. Não é um AAB assinado para Google Play.
- Não foi compilado neste ambiente; o fluxo GitHub Actions fará a compilação real e mostrará eventuais erros.
- APKs de versões anteriores assinadas com outra chave podem exigir desinstalação antes da instalação. Faça backup das músicas `.pviva` antes disso; o armazenamento local do app pode ser apagado ao desinstalar.
- Para futuras versões, edite `app/src/main/assets/www/index.html`.
- O aplicativo precisa de WebView atualizado para bom suporte a recursos de áudio.
