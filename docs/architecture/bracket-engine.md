# Motor Double Elimination

`DoubleEliminationBracketEngine` gera uma árvore determinística com `Random(seed)` sobre a lista UUID ordenada. A estrutura persistida contém Winners, Losers, Grand Final, reset condicional, BYEs, fontes, destinos e status de cada partida.

Para `N` participantes, o motor usa a próxima potência de dois como slots, propaga BYEs sem batalha e deixa partidas futuras `WAITING_PLAYERS` até suas dependências terminarem. Resultados são compare-and-set lógico: mesmo vencedor retorna replay idempotente; vencedor diferente retorna conflito. O mapa de derrotas é persistido para reconhecer corretamente o reset da Grand Final após restart.
