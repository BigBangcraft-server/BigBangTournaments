# Champion Entitlement

O campeão e o vice ficam persistidos na edição. O entitlement permanente é o próprio registro histórico da Season; a premiação executa apenas comandos configurados em `TournamentConfig.championRewardCommands` e grava `rewardApplied`, horário e relatório.

Exemplo de configuração operacional:

```json
{
  "championRewardCommands": [
    "lp user {player} parent add champion",
    "title grant {player} champion_s1"
  ]
}
```

Os comandos não são presumidos pelo mod. O adapter de permissões reconhece BigBangEssentials `PermissionAPI` para autorização; concessões concretas continuam sendo configuradas pela instalação. Falha deixa a edição em `FINISHING` para `/tournament admin reward retry`.
