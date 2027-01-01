# Improvements to take from ReBirth

Written by us, without copying. Full list: `LMRB_COMMIT_LEDGER.csv`.

| Class | Commits |
|---|---|
| 1 Critical bug fix | 43 |
| 2 Compatibility | 6 |
| 3 Performance | 8 |
| 4 Interface | 9 |
| 5 Quality of life | 153, most still unread |
| 6 Enhanced gameplay | 23 |
| 7 Not applicable | 264 |

**Review depth:** 33 commits were judged from their code, 86 from their message, 387 sorted by subject and files. The last two groups need a look at the code before anything is built from them.

## First

| What | ReBirth | Milestone |
|---|---|---|
| Stand-in player never loads the world | `bb0d537`, `6bb7a32`, `a999462` | P2A-1 |
| Everything she wears and holds drops on death | `9a074eb` | P2A-1 |
| Job and strike state survive saving | `80c34c8`, `84d9874` | P2A-1 |
| Home position after changing dimension | `2bb2e37`, `37e1d82` | P2A-4, done |
| Other players' maids and pets are never hurt | `2742ebd` | Done after GUI-4, own code |
| Other players see the right look | `98e024e`, `f6dce21` | P2A-2, done |
| Keeps out of lava and off ledges | `c37c811`, `5c70d01`, `ada3724` | Teleport avoids lava since P2A-4. Walking: P3B |
| Searches for blocks over several ticks | `7744f84`, `89cb5a8` | Not needed for now: the slow part was found and fixed in P2A-4 |
| Maid Manager, target settings, browsers, work slots | `f3946bc`, `bbf47d2`, `85fdeec`, `e5826b3` | GUI |

## Only with a decision

| What | Why |
|---|---|
| Target priorities and sharing targets between maids (`8fa4f82`) | Changes how fights go |
| Staying away from creepers (`08e42fc`) | Changes how fights go |
| A waiting maid who is hit starts to follow (`462e47d`) | Changes what "wait" means |

## Later, Enhanced only

Salary box, teleport between dimensions, emergency teleport, experience bottling, any block on her head.

## Not taken

Their revival system (the original's stays), milk, brewing, snowball fights, Tracer and shoulder riding (the original has the last four already).
