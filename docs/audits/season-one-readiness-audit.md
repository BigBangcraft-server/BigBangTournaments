# Auditoria de readiness — Cobbleverse Championship Series Season I

Data da auditoria: 28/07/2026
Branch auditada: `feat/championship-season-one`
Commit-base da auditoria: `07570a0` (`build: add fabric platform module`)

## Escopo e evidências

O checkout foi inspecionado antes de qualquer alteração funcional. O gate inicial exigido foi executado:

```text
./gradlew clean test build
BUILD SUCCESSFUL in 9s
20 actionable tasks: 14 executed, 6 from cache
```

O repositório possui 30 classes Java de produção no módulo `common`, comandos compartilhados para NeoForge/Fabric, armazenamento JSON de estado/configuração e armazenamento NBT de sessões de Team Preview. O build base gerou artefatos em `neoforge/build/libs/` e `fabric/build/libs/`.

Alterações locais encontradas antes do trabalho: integração Fabric, atualização do wrapper Gradle e inclusão do módulo Fabric. Foram revisadas e separadas no commit `07570a0`; o arquivo binário solto `net/fabricmc/fabric/api/event/player/UseBlockCallback.class` não pertence a um source set e ficou fora do commit.

## 1. Inventário atual

| Área | Evidência | Classificação | Observação para Season I |
|---|---|---|---|
| Criação de campeonato | `TournamentCommandRegistrar.executeCreateTournament`, `/criarcampeonato` | Parcial | Usa um único `TournamentState`; limpar participantes e histórico destrói a edição anterior. |
| Entidade/versionamento | `TournamentState` | Documentado, mas não implementado | Não há `tournamentId`, slug, season, servidor, ruleset snapshot, campeão ou vice persistidos. |
| Inscrição | `/campeonato inscrever`, `/torneio participar`, `registerPlayer` | Parcial | UUID e nickname são gravados; não há janela de inscrição, limite de vagas, ban de eventos ou posição retornada. |
| Cancelamento pelo jogador | — | Não implementado | Não existe `/campeonato cancelar`. |
| Remoção staff | `/tournament participant remove` | Parcial | Aceita perfil offline, mas não exige estado seguro, motivo nem auditoria. |
| Listagem | `/tournament participant list` | Parcial | Mostra presença/preparação; não mostra chave, seed, hash, match ou histórico. |
| Check-in | `TournamentStateService.scheduleCheckInTasks`, `/tournament start <type>`, `/tournament entrar` | Parcial | Deadline sobrevive a restart e ausentes são marcados, porém duração é hardcoded em 5 minutos e não existem comandos explícitos admin `abrir/fechar/status/confirmar/remover`. |
| Reabertura/recuperação check-in | `handleCheckInRecovery` | Parcial | Recupera relógio; não há versionamento de ciclo nem regeneração segura de chave porque não há chave. |
| Validação de time | `TournamentRulesValidator`, modos | Parcial | Há Species/Item Clause, nível, ban e mecânicas; o formato standard não exige seis Pokémon e o ruleset usado não é congelado por campeonato. |
| Identidade canônica de espécie | `TournamentPokemonBanHelper` | Frágil | Usa aliases e `startsWith`; pode aceitar/rejeitar formas por prefixo e não representa um identificador imutável de espécie/forma no estado do evento. |
| Banlist Season I | defaults em `TournamentConfig` | Parcial | A lista existe, mas é global/editável e não é snapshot; as formas pedidas precisam de testes e matching exato por identificador. |
| Mecânicas especiais | `TournamentMechanicInspector` | Parcial | Inspeciona held items, acessórios, G-Max/Dynamax; Tera é inferido de orb, não há evidência de todos os estados/itens de uso e nenhuma auditoria de decisão. |
| Snapshot competitivo | `TournamentSnapshot`, `SnapshotStorage`, `capturePokemonSnapshot` | Parcial | O snapshot JSON contém muitos campos e escrita temporária, mas não tem checksum/backup/versão por tournamentId; a restauração legada só reaplica nível e cura. |
| Team hash | — | Não implementado | A comparação retorna textos de diferença, mas não há assinatura determinística persistida nem hash validado antes de cada partida. |
| Roster lock | `TournamentParticipantRecord.rosterLocked`, eventos Cobblemon/NeoForge/Fabric | Parcial | Bloqueia PC, trade, release, held/cosmetic items e pacotes conhecidos; não cobre com garantia todas as mutações de moves, EV/IV, natureza, breeding e comandos administrativos. |
| Lock owner/recovery | — | Não implementado | O lock é booleano por participante, sem owner, tournamentId, motivo ou unlock auditado. |
| Team Preview chat | `TournamentBattleService.sendTeamPreview`, `/tournament select` | Parcial | Fallback server-side existe e revela conforme config; só foi ligado a modos doubles. |
| Team Preview GUI | `TeamPreviewMenu` | Parcial | Inventário server-driven existe, mas o preview depende do adversário online e não tem estado de seleção separado da sessão em todos os caminhos. |
| Team Preview persistência | `TournamentBattleSession`, `TournamentBattleSessionStorage` | Frágil | A state machine e o armazenamento existem, mas `saveSnapshotAndSwap` não chama `saveAtomicSnapshot` nem `applyFilteredParty`; os paths/checksums da sessão ficam vazios. |
| Rollback de Team Preview | `TeamPreviewPartySwapService` | Implementado, mas não conectado ao fluxo real | Há código de snapshot/rollback, porém o fluxo atual usa party temporária no `BattleBuilder` e não executa o swap documentado. |
| Arena | `TournamentArenaState`, `/tournament arena setpos1/setpos2/setspectator` | Parcial | Uma arena global, sem id, habilitação, raio próprio, reserva atômica ou saída persistida. |
| Início da batalha | `TournamentBattleService.startBattle` | Parcial | Valida roster, cura, teleporta, trava área e inicia Cobblemon; não associa uma partida de bracket nem persiste sessão para singles. |
| Resultado automático | `BATTLE_VICTORY` | Parcial | Procura UUIDs e battleId e tem fallback manual; não há reconciliação consultável nem progressão de chave. |
| Resultado manual | `/tournament win <player>` | Parcial | Finaliza a batalha atual, sem motivo, staff UUID, evidência, disputa ou idempotência de resultado. |
| Espectador | `/tournament spectate`, `/assistirbatalha` | Parcial | Teleporta e chama `SpectateBattleHandler`; não possui partida selecionável, localização anterior, estado persistido ou proteção completa de teleporte/saída. |
| Desconexão | `handleDisconnect`, `handleBattleFled` | Frágil | Finaliza/requer decisão manual imediatamente; não há grace period persistido nem política configurável. |
| State machine do campeonato | strings `SCHEDULED`, `CHECK_IN`, `READY`, `FINISHED` | Frágil | Só a sessão de batalha possui transições validadas; fases do campeonato são strings e permitem alterações inválidas. |
| State machine da partida | `TournamentBattleStatus` | Parcial | A sessão tem estados e testes, mas faltam `PENDING`, `WAITING_PLAYERS`, `READY`, `AWAITING_RESULT`, `FORFEIT`, `DISPUTED` e `CANCELLED` no domínio de partida persistida. |
| Double Elimination | — | Não implementado | Não há Winners, Losers, Grand Final, reset, seed, BYE ou dependências. |
| Histórico de batalhas | `TournamentState.battleHistory` | Parcial | Lista simples de registros; não é por edição e não guarda rodada, bracket, duração, motivo ou evidências. |
| Estatísticas | — | Não implementado | Não há agregação de jogador, partida, Pokémon ou capability de KO. |
| Campeão/Hall da Fama | `/tournament end [champion]` | Parcial | Apenas anuncia texto e marca fase; não persiste campeão/vice, conquista, time, campanha ou retry de recompensa. |
| Recompensas | — | Não implementado | Não há entitlement nem provider. BigBangEssentials fornece `PermissionAPI`, mas o mod ainda não usa sua API. |
| API pública/eventos | — | Não implementado | Não há DTOs read-only ou eventos públicos de torneio. |
| Persistência | `TournamentStateStorage`, `TournamentConfigStorage`, `SnapshotStorage` | Frágil | Estado/config escrevem diretamente no arquivo final, sem fsync, checksum, backup rotativo, fallback ou arquivos por tournamentId. |
| Auditoria | logs textuais | Não implementado | Não há JSON Lines com correlationId, before/after e ator. |
| Mensagens/traduções | `TournamentMessages`, `pt_br.json` | Parcial | Há loader customizado e várias mensagens traduzidas, mas muitos fluxos usam strings literais espalhadas. |
| Permissões | `source.hasPermission(level)`, `PermissionHelper` | Frágil | Staff usa nível OP configurável; não há nós `bigbangtournaments.*` e execução não é separada por responsabilidade. |
| Testes | `common/src/test`, JUnit | Parcial | Há cobertura de modos, migração e Team Preview; não há testes de bracket, persistence corruption, Season I, rewards ou batalha integrada real. |
| Integrações externas | Cobblemon/Mega Showdown/Accessories | Parcial | APIs oficiais são usadas para batalha, eventos e inspeção; BigBangEssentials/LuckPerms não estão conectados ao ciclo de premiação. |

### Capacidades confirmadas do BigBangEssentials

O checkout de `/home/pedro/Documentos/java/BigBangEssentials` expõe:

- `com.pedrodalben.bigbangessentials.api.permissions.PermissionAPI.hasPermission(UUID, String)` para permissões sem depender diretamente de LuckPerms;
- `BigBangEssentialsAPI.getEconomyService()` para economia tradicional;
- `BigBangEssentialsApi.gemsIntegration()` para reservas/operações de Gems idempotentes e fail-closed;
- `PermissionAPI.getPrimaryGroup(UUID)` e `PermissionAPI.getPrefix/getSuffix` para reconhecimento visual.

A integração pode ser opcional no JAR do torneio. O núcleo não deve falhar quando BigBangEssentials não estiver instalado; quando presente, o adapter deve registrar sucesso/falha e impedir recompensa silenciosamente parcial.

## 2. Fluxo real atual

```mermaid
flowchart TD
  A[/criarcampeonato/ ] --> B[TournamentState singleton]
  B --> C[/campeonato inscrever/]
  C --> D[/tournament start type/]
  D --> E[CHECK_IN hardcoded 5 min]
  E --> F[/tournament entrar/ ou deadline]
  F --> G[READY; ausentes viram ABSENT]
  G --> H[/tournament validate/prepare]
  H --> I[Snapshot JSON por UUID + rosterLocked]
  I --> J[/tournament battle p1 p2/]
  J --> K{doubles?}
  K -->|sim| L[TournamentBattleSession + Team Preview]
  L --> M[PartyStore temporária no BattleBuilder]
  K -->|não| N[COUNTDOWN persistido em activeBattle]
  M --> O[Batalha Cobblemon]
  N --> O
  O --> P{BATTLE_VICTORY/FLED/DISCONNECT}
  P --> Q[Finalização/restauração ou MANUAL_RESULT_REQUIRED]
  Q --> R[history; sem progressão de bracket]
  R --> S[/tournament end/ e restore online]
```

### Dependências manuais da staff

1. Criar campeonato com `/criarcampeonato`.
2. Escolher tipo no `/tournament start`.
3. Confirmar presença por jogador ou esperar o timer.
4. Validar/preparar cada time e escolher nível.
5. Definir manualmente cada duelo com `/tournament battle`.
6. Resolver desconexões e resultados sem evento com `/tournament win`.
7. Finalizar e restaurar com `/tournament end`/`restoreall`.

Não existe etapa automática entre participantes confirmados e partidas; a chave atual é literalmente uma lista manual de duelos.

### Falhas e reinício por fase

| Fase | Reinício atual | Risco |
|---|---|---|
| Agendado/inscrição | `tournament_state.json` recarrega | Estado único; criar nova edição limpa histórico e participantes. |
| CHECK_IN | Deadline e statuses recarregam; tarefas são recriadas | Fase é string, duração não é configuração e não há auditoria. |
| Validação pendente | `nextValidationAt` recria tarefa | Só revalida jogador online; não há snapshot de ruleset. |
| Preparação | Snapshot JSON recarrega | Snapshot corrompido retorna `null`; não há backup/fallback. |
| Singles countdown | `activeBattle` recarrega como `INTERRUPTED` | Timer não é reconstruído; resultado exige staff, arenas podem ficar marcadas por memória. |
| Doubles preview/session | Sessões não terminais são listadas | Sessão normalmente não possui snapshot/path porque o método de swap não o grava; recuperação completa não é garantida. |
| Batalha Cobblemon | `battleId` pode estar persistido em record/session | Não há consulta/reconciliação do estado da API após restart. |
| Resultado | Evento duplicado pode passar por caminhos diferentes | Não há `matchId`/idempotency key de resultado; histórico/bracket não têm CAS comum. |
| Finalização | Session finalizer usa lock JVM | Lock não sobrevive processo e restauração legada não repõe party completa. |
| Recompensa | — | Não há entitlement, retry ou prova de não duplicação. |

### Desconexão atual

`handleDisconnect` marca a batalha como `MANUAL_RESULT_REQUIRED`, libera a área e tenta finalizar sessão pelo mapa em memória. Não há grace period, deadline, retomada ou política automática configurável. Se o mapa estiver vazio, há uma varredura de sessões em disco, mas ela depende de uma sessão realmente persistida.

### API de batalha sem evento

Há fallback administrativo (`/tournament win`) e registro `MANUAL_RESULT_REQUIRED`, mas o comando não registra razão, staff, evidência ou resultado anterior e não avança qualquer chave.

### Concorrência atual

O check `activeBattle` e os writes de `TournamentStateStorage` não formam uma transação lógica. Dois comandos administrativos podem observar ausência de batalha e criar batalhas concorrentes; `ACTIVE_SESSION_BY_PLAYER` reduz parte do risco apenas no processo atual. Finalização de Team Preview possui lock por UUID de sessão, porém a progressão de resultado não possui lock por partida persistida.

## 3. Matriz de prioridade

### P0 — obrigatório antes da Season I

- entidade independente de Season com `tournamentId`, status explícito e snapshot imutável de regras;
- inscrição/cancelamento/listagem no fluxo `/campeonato`, com limites e estados corretos;
- check-in persistente, configurável, com comandos admin mínimos e exclusão segura de ausentes;
- ruleset `cobbleverse-season-1`: Singles 6x6, banlist exata por espécie/forma, clauses e uma mecânica;
- snapshot/hash/lock competitivo e detecção de divergência antes de cada partida;
- Double Elimination persistida com BYEs, Winners/Losers, Grand Final/reset e resultados idempotentes;
- partida persistida e comando operacional `next/start/result/forfeit/dispute/retry`;
- iniciar batalha apenas quando a partida liberada, jogadores online, check-in, roster e arena estiverem válidos;
- fallback manual com ator, motivo e resultado auditados;
- restauração completa de party e recovery após restart/desconexão;
- espectador orientado à partida com saída segura;
- campeão/vice, entitlement permanente e recompensa idempotente; adapter opcional BigBangEssentials;
- auditoria JSONL, mensagens mínimas `pt_br` e runbook do dia 02/08/2026;
- testes de state machine, bracket 2–32, hash/banlist, persistência e idempotência.

### P1 — importante, com fallback operacional

- múltiplas arenas e reservas atômicas;
- grace period configurável de desconexão;
- Team Preview GUI com detalhes avançados; chat permanece fallback;
- estatísticas de partidas/jogadores e exportação;
- `doctor`, snapshots e recovery assistido;
- permissões por nós além do nível OP;
- Hall da Fama textual e comandos `/campeonato estatisticas/historico/hall`.

### P2 — evolução posterior

- Champion VIP cosmético (`/campeao`, celebrar, desafio);
- ranking por Season Points e seed por ranking;
- API pública read-only e eventos para outros mods;
- integrações com tablist, títulos, Discord e site;
- GUI/NPC/Hall of Fame visual.

### P3 — ideias futuras

- replay/overlay;
- museu físico;
- automações externas avançadas;
- Elo tradicional, somente após validar o modelo de torneios esporádicos.

## Veredito

O projeto base compila e possui bons componentes reutilizáveis para validação Cobblemon, Team Preview server-side e recuperação de sessão, mas não está pronto para a Season I. O bloqueador principal é o domínio de campeonato ausente: sem chave persistida, partida idempotente e progressão, a operação continua manual e não atende Double Elimination. O próximo trabalho deve concentrar-se no MVP P0 e manter Team Preview/party como fallback não destrutivo.
