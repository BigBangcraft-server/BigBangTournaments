# Campeonato Fabric 1.1 · instalação e operação

## Versões e parada para migração

Use Minecraft Java 1.21.1, Java 21, Fabric Loader 0.20.1, Fabric API 0.116.19, Cobblemon 1.8.4 e Mega Showdown 1.4 para Cobblemon 1.8.4. Use Accessories 1.1.0-beta.54, Architectury Fabric 13.0.12 e o conjunto de dependências do modpack. O JAR de Campeonatos fica no servidor dedicado. Os clientes continuam com Cobblemon e Mega Showdown nas mesmas versões.

1. Encerre ou resolva a batalha ativa em uma janela de manutenção. Com o servidor parado, copie o diretório `<mundo>/serverconfig/bigbang_tournaments/` inteiro. Preserve também o banco ou arquivo de saldos do Essentials, os dados do Addons e os dados Cobblemon do mundo.
2. Remova o JAR Fabric anterior da pasta `mods` e instale `bigbang_tournaments-fabric-1.1.0.jar`. Preserve a versão NeoForge em instalações NeoForge. Os arquivos do campeonato continuam no mesmo diretório e as edições antigas continuam disponíveis em `/campeonato historico`.
3. Revise `tournament_config.json`. Se houver `championRewardCommands`, reconcilie os prêmios antigos e retire esses comandos da configuração Fabric antes de concluir uma edição nova. Na Fabric 1.1 os prêmios em coins são transferências de uma conta patrocinadora já financiada.
4. Confira `/tournament admin doctor`, `/tournament arena info`, o calendário em `/eventos` e o acesso de jogador comum a `/campeonato` e `/torneio`. O Addons compatível fornece a API de Jornada e o calendário. Para coins, o Essentials precisa expor `EconomyManager.commercialTransferAsync` e o recibo comercial, presentes na build Fabric 1543.
5. Para reverter, pare o servidor. Restaure o JAR e, se necessário, os arquivos de estado da mesma cópia. Após uma transferência real, reconcilie o recibo UUID junto da chave de idempotência antes de reabrir o evento. Preserve a operação confirmada no Essentials para evitar uma segunda transferência.

## Preparação de uma edição

Conceda `bigbangtournaments.admin` apenas à organização. Em vanilla, vale a permissão administrativa do servidor. As operações abaixo usam a fonte de console ou jogador autorizado. Para marcar a arena, o jogador autorizado deve estar nas coordenadas de cada ponto.

1. Crie a edição com `/criarcampeonato 19-12-2026 18:00 season1 Campeonato Semanal`. Defina `/tournament arena setpos1`, `setpos2` e `setspectator`. Use um local seguro e aponte os dois lados um para o outro.
2. Copie o [regulamento semanal](../season/weekly/) desejado para `<mundo>/serverconfig/bigbang_tournaments/rulesets/`. Antes da primeira inscrição, aplique com `/tournament admin ruleset semanal-classico`. Os modelos Clássico, Mega, Tera, Z-Move e Dynamax usam seis Pokémon, nível 50 e dupla eliminação. Cada perfil especial aceita a mecânica da semana. Divulgue o regulamento e os equipamentos aceitos antes de abrir as inscrições.
3. Acrescente uma ocorrência equivalente ao [modelo de calendário](../season/weekly/events.example.json) em `config/bigminecraftaddons/events.json`. Use ID único, horários com fuso `-03:00` e `/bmaevents reload`. Vincule a edição com `/tournament admin calendar <eventId>`. A publicação automática ocorre após o encerramento da janela do evento. O botão da Central **Rede → Campeonatos** executa `/torneio`.
4. Para uma edição com prêmio, rode `/tournament admin reward set <UUID-patrocinador> <coins>` antes de gerar a chave. A transferência é sem taxa. Use um patrocinador distinto dos competidores e confira o saldo dele. O prêmio é opcional.
5. Jogadores usam `/campeonato inscrever`. Abra o check-in com `/tournament admin checkin abrir` e oriente os inscritos a usar `/campeonato entrar`. Se necessário, finalize a janela com `/tournament admin checkin fechar`.
6. Valide e trave os times dos confirmados com `/tournament prepare <jogador> 50`. Use `/campeonato equipe` para consultar e `/tournament admin bracket generate <seed>` para sortear. A chave é reprodutível com os mesmos UUIDs e seed.
7. Inicie a partida com `/tournament admin match start <matchId>`. A arena teleporta os dois jogadores. Outros participantes podem usar `/campeonato assistir [matchId]`. Confira a chave, as próximas partidas e os campeões com `/campeonato chave`, `partidas` e `historico`.

## Queda, resultado e prêmio

- Após queda, empate ou interrupção com uma partida ativa, consulte o histórico e o log de auditoria. Para revanche use `/tournament admin match retry <matchId>` e inicie o mesmo ID de novo com ambos online. Use `match result <matchId> <vencedor>` para um resultado conferido e `match forfeit <matchId> <faltante> <motivo>` para W.O. A Jornada recebe confrontos confirmados com dois jogadores. A confirmação funciona pelo UUID, inclusive nas reconexões.
- A final confirmada grava campeão e vice no estado antes de pedir a transferência. A chave do Essentials é `tournament:<uuidDaEdicao>:champion`. O UUID do recibo concluído aparece em `rewardOperationId` no estado e em `reward_applied` na auditoria. O mod libera as equipes da edição e tenta restaurar as dos jogadores offline quando reconectarem.
- Se `/tournament admin doctor` indicar pagamento pendente, confira saldo, disponibilidade do Essentials e `rewardLastError`. Depois de resolver a causa, rode `/tournament admin reward retry`. A chave foi gravada com a edição e a mesma operação é consultada em uma repetição. O resultado esportivo continua no histórico enquanto o prêmio aguarda.
- Se a leitura de um backup antigo de equipe falhar, preserve o JSON e o arquivo `.party.nbt` do jogador. Confira a cópia do mundo e dos dados Cobblemon feita antes da edição. O erro mantém a restauração pendente, e uma nova conexão permite outra tentativa após reparar o backup.
- Para o ensaio local de uma edição nova, use dois perfis e saldos descartáveis. Registre a primeira rodada e a final por vitórias no Cobblemon, confira variação de ambos os saldos, reinicie e confirme o mesmo recibo. Use a auditoria para identificar resultados preenchidos pela organização.

Construa com `./gradlew :fabric:build --max-workers=2`. Os testes compartilhados também rodam no alvo Fabric. Rode `./gradlew :common:test :neoforge:build` para o alvo legado.

Versões oficiais: [Mega Showdown 1.4 para Fabric](https://modrinth.com/mod/cobblemon-mega-showdown/version/ZyP6pGGc) · [Accessories para Fabric](https://modrinth.com/mod/accessories/version/YZ9RWTNl).
