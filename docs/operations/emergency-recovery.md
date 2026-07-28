# Recovery de emergência

1. Pare de iniciar partidas e preserve `serverconfig/bigbang_tournaments/`.
2. Execute `/tournament admin doctor` e registre a saída.
3. Execute `/tournament admin recover`; não altere `tournament_state.json` manualmente.
4. Para uma partida sem resultado, use `dispute` e decida com evidências.
5. Para uma arena presa, confirme que não há batalha real e redefina os pontos pela staff antes de nova reserva.
6. Para roster divergente, não faça unlock durante a rodada; corrija a equipe e revalide/prepre novamente conforme a decisão da staff.

Recovery é idempotente: resultado repetido com o mesmo vencedor é aceito como replay; vencedor diferente é conflito. Snapshot NBT completo é preservado até restauração bem-sucedida. Snapshot corrompido gera erro e não deve ser apagado.
