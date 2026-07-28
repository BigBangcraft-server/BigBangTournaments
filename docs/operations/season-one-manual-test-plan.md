# Plano manual — Season I

Use jogadores de teste, anote seed, IDs, horários e logs. Preencha `PASS/FAIL` após executar no servidor real.

| # | Cenário | Preparação/comando | Resultado esperado | Evidência | Resultado |
|---:|---|---|---|---|---|
| 1 | Criar | `/criarcampeonato ... season1 ...` | edição e ruleset são persistidos | `tournament_state.json` | |
| 2 | Abrir inscrição | `/campeonato inscrever` | posição e data retornadas | chat | |
| 3 | Cancelar | `/campeonato cancelar` | remove antes da chave | participantes | |
| 4 | Lotar vagas | inscrever até limite | excesso recusado | log/chat | |
| 5 | Fechar/abrir check-in | `/tournament admin checkin abrir` | deadline persistido | estado | |
| 6 | Confirmar presença | `/campeonato entrar` | CHECKED_IN | estado | |
| 7 | Ausente | não confirmar; fechar | ABSENT não entra na chave | chave | |
| 8 | Restart check-in | reiniciar servidor | timer/status continuam | log | |
| 9 | Validar seis | preparar time válido | aceita | hash/snapshot | |
| 10 | Time inválido | espécie/item/level inválido | rejeita com motivo | chat | |
| 11 | Corrigir | corrigir e revalidar | aceita | hash | |
| 12 | Lock | preparar roster | lock persistido | estado | |
| 13 | Mutar roster | PC/item/move/forma | bloqueado ou divergência detectada | log | |
| 14 | Gerar chave ímpar | `/tournament admin bracket generate 1` | BYE automático | bracket | |
| 15 | Próxima partida | `/tournament admin match next` | lista READY | chat | |
| 16 | Início | `/tournament admin match start <id>` | arena/countdown/batalha | log Cobblemon | |
| 17 | Spectate | `/campeonato assistir` | área correta sem interação | gravação | |
| 18 | Desconexão | sair durante partida | manual/dispute seguro, sem avanço falso | estado | |
| 19 | Resultado automático | vitória Cobblemon | partida completa uma vez | histórico | |
| 20 | Resultado manual | `/tournament admin match result ...` | fallback auditável | estado | |
| 21 | Duplicidade | repetir resultado | replay sem dupla progressão | bracket | |
| 22 | Conflito | informar outro vencedor | CONFLICT/DISPUTED | log | |
| 23 | Winners -> Losers | concluir match WB | perdedor aparece em LB | bracket | |
| 24 | Segunda derrota | perder em LB | eliminado | bracket | |
| 25 | Grand Final | concluir Winners/Losers | GF liberada | bracket | |
| 26 | Reset | vencedor LB ganha GF | GF-RESET liberada | bracket | |
| 27 | Campeão | concluir reset/final | campeão/vice persistidos | estado | |
| 28 | Recompensa | comandos configurados | uma aplicação | relatório | |
| 29 | Restart final | reiniciar depois da final | sem duplicar prêmio | estado/log | |
| 30 | Restauração | `/tournament restoreall` | parties completas restauradas | NBT/log | |

Gate de release: todos os itens devem ser `PASS` ou ter fallback staff explicitamente registrado; não considerar somente o build como prova de runtime Cobblemon.
