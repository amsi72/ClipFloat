# ClipFloat

Gerenciador de área de transferência flutuante para Android em **Kotlin** e **Jetpack Compose**, acionado via **Quick Settings Tile** ou diretamente pelo ícone do aplicativo.

## Recursos principais
- **Quick Settings Tile:** abra, alterne ou feche a janela flutuante de qualquer tela.
- **Janela flutuante completa:** arraste pelo cabeçalho, redimensione pela borda inferior ou canto inferior direito, expanda ao máximo/restaure, minimize em bolha (arraste para "Fechar" na base para encerrar) e ajuste a opacidade com contraste automático.
- **Gerenciador de área de transferência:**
  - Captura automática e manual (com foco temporário compatível com Android 10+).
  - Toque em qualquer item para copiar novamente.
  - **Pin de fixação** no topo, protegido contra limpeza em massa.
  - **Inclusão manual** e **edição direta** com teclado virtual habilitado dinamicamente.
  - **Busca instantânea**, exclusão individual e limpeza de itens não fixados.
  - Persistência local entre reinícios do serviço.
- **Temas e idiomas:** presets (incluindo AMOLED), personalização de cores em tempo real e suporte a Português, Inglês e Espanhol.
- **Atualização interna:** verificação e instalação direta via `PackageInstaller` na tela **Sobre**.
