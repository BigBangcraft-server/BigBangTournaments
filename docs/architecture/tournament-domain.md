# Domínio do torneio

`Tournament` é a edição independente: possui UUID, slug, Season, status, horários, formato, ruleset snapshot, participantes, chave, campeão/vice e recompensa. `TournamentState` mantém o índice do campeonato ativo e a lista histórica para compatibilidade com o estado legado.

Fluxo P0:

```text
REGISTRATION_OPEN -> CHECK_IN -> READY -> IN_PROGRESS -> FINISHING -> FINISHED
                                      \-> PAUSED -> IN_PROGRESS
```

Toda mutação crítica é sincronizada no serviço e salva depois da transição. O snapshot de ruleset é copiado no momento da criação; editar o JSON depois não altera uma edição existente.
