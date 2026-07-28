# Comandos administrativos

| Comando | Uso |
|---|---|
| `/criarcampeonato <dia> <hora> season1 <nome>` | Cria edição independente e abre inscrição. |
| `/tournament admin checkin abrir\|fechar\|status` | Controla e consulta presença. |
| `/tournament admin checkin confirmar <player>` | Inclusão administrativa auditável no estado atual. |
| `/tournament admin bracket generate [seed]` | Gera chave determinística com BYEs. |
| `/tournament admin match next` | Lista partidas READY. |
| `/tournament admin match start <id>` | Reserva/inicia partida da chave. |
| `/tournament admin match result <id> <winner>` | Resultado manual idempotente. |
| `/tournament admin match forfeit <id> <player> <motivo>` | Derrota por forfeit. |
| `/tournament admin match dispute <id> <motivo>` | Congela partida para decisão. |
| `/tournament admin match retry <id>` | Libera retry após falha/disputa. |
| `/tournament admin pause\|resume` | Pausa/retoma a edição. |
| `/tournament admin recover` | Reexecuta recovery persistido. |
| `/tournament admin doctor` | Diagnóstico não destrutivo. |
| `/tournament admin reward retry` | Reprocessa recompensa pendente. |
| `/tournament ban player add\|remove\|list <player>` | Mantém a lista persistida de banidos de eventos. |

Permissão preferencial: `bigbangtournaments.admin`; fallback temporário: nível configurado de servidor.
