# Marés e Frutas V0.3 alpha — Forge 1.16.5
Este port inicial recupera exclusivamente o catálogo, modelos articulados e recursos próprios da V0.2. O script prepare.py gera os arquivos de recursos e copia as fontes independentes Catalog e FormDefinitions do ZIP versionado. ForgeGradle reobfusca o JAR.
- 29 frutas e 165 entradas de habilidades registradas; efeitos compartilhados por modo, ainda não são implementações individuais completas.
- 17 formas, animações procedurais com transição, corrida, repouso, voo visual e movimentos de cabeça, cauda, asas e braços.
- Sincronização de forma e animação, cooldown e progressão inicial.
- Mine Mine no Mi 0.10.12 é opcional e instalado separadamente. A flag Gradle -PwithMineMine adiciona apenas uma dependência de execução; não incorpora recursos do mod. /marescompat verifica presença e itens registrados. Não há integração de progressão nem compatibilidade visual comprovada.
- Pendências: UI original, importador de skins, integração MCA, comandos legados, migração de saves, habilidades especiais, armas e demais itens não registrados, efeitos específicos, renderização de primeira pessoa, testes de jogo e multiplayer.
- A forma substitui a renderização normal em terceira pessoa; armadura, itens em mãos e nome podem não aparecer durante a transformação.
- Não é uma versão final nem substituição integral de 1.7.10.
