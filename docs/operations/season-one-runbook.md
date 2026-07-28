# Runbook — Season I (02/08/2026)

## Antes do evento

```text
/criarcampeonato 02/08/2026 15:00 season1 Cobbleverse Championship Series - Season I
/tournament admin arena info
/campeonato regras
```

Confirme `serverconfig/bigbang_tournaments/rulesets/cobbleverse-season-1.json`, os pontos da arena e o backup de `tournament_state.json`/`.bak`. As inscrições usam `/campeonato inscrever`.

## Check-in e chave

```text
/tournament admin checkin abrir
/tournament admin checkin status
/tournament admin checkin fechar
/tournament admin bracket generate 20260802
/campeonato chave
```

O prazo padrão é 300 segundos e sobrevive a restart. Ausentes não entram no snapshot da chave. A seed deve ser anotada no relatório do evento.

## Batalhas

```text
/tournament admin match next
/tournament admin match start <matchId>
/campeonato partidas
/campeonato assistir <matchId>
```

O início verifica jogadores online, check-in, preparação, hash, arena e ausência de outra sessão. O evento Cobblemon registra o resultado. Sem evento:

```text
/tournament admin match result <matchId> <winner>
/tournament admin match forfeit <matchId> <player> <motivo>
/tournament admin match dispute <matchId> <motivo>
/tournament admin match retry <matchId>
```

Use `dispute` quando a evidência for insuficiente. Nunca edite o JSON durante a rodada.

## Encerramento

O resultado final registra campeão/vice e aplica comandos de recompensa configurados uma vez. Se a aplicação falhar:

```text
/tournament admin reward retry
/campeonato historico
/tournament admin doctor
```

Depois da final, execute o fluxo existente de restauração se houver snapshots legados: `/tournament restoreall`.
