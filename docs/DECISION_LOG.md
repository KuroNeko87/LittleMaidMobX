# Decisions

| ID | Date | Decision | Status |
|---|---|---|---|
| D-P0-01 | 2026-12-31 | Mod ID `lmreengaged`, saved names and public classes stay. Shown name LittleMaidMobX | Approved |
| D-P0-02 | 2026-12-31 | Best implementation per subsystem | Approved, checked per subsystem |
| D-P0-03 | 2026-12-31 | Cleanroom and Java 25 only | Approved. Extended by D-P2-05 |
| D-P0-04 | 2026-12-31 | Next version 8.2.0 | Provisional. No conflict found |
| D-P0-05 | 2026-12-31 | Develop on Cleanroom 0.7.21. Lowest supported version decided by tests | Approved |
| D-P0-06 | 2026-12-31 | One JAR. No unlicensed code. Ask firis-games about LMLibrary | Approved. Letter ready |
| D-P0-07 | 2026-12-31 | Presets Classic and Enhanced, same saves, each setting can be changed. No milk | Approved |
| D-P0-08 | 2026-12-31 | New repository with the full upstream history. Nothing is pushed without approval | Approved, done in P1 |
| D-P0-09 | 2026-12-31 | Pack code only after approval per pack. Never called a sandbox | Approved |
| D-P0-10 | 2026-12-31 | Non-commercial | Approved |
| D-P0-11 | 2026-12-31 | P1 starts while P0b continues. No general production work yet | Approved |
| D-P0-12 | 2026-12-31 | ReBirth's loader as our base | **Replaced by D-P1-01** |
| D-P0-13 | 2026-12-31 | Classic uses up dyes, Enhanced does not. Own setting, not tied to the preset | Approved |
| D-P0-14 | 2026-12-31 | Real screenshots for the CurseForge gallery. Illustrated logo and banner where allowed | Approved |
| D-P0-15 | 2026-12-31 | Modrinth later. Reasons: automatic enrolment in its revenue programme beside a non-commercial licence, and its content rules for page images. Review before any later use | Approved |
| D-P1-01 | 2026-12-31 | Own model framework inside the core. No model library needed | Approved |
| D-P1-02 | 2026-12-31 | ReBirth and its Model Loader are reference only. **No code is copied** | Approved |
| D-P1-03 | 2026-12-31 | The interface follows the 17 screenshots of the 1.20.1 version. Replaces the tab design | Approved |
| D-P1-04 | 2026-12-31 | EBLib is replaced, not included | Done in P2 |
| D-P2-01 | 2026-12-31 | P2 starts. Local commits only | Approved, done |
| D-P2-02 | 2026-12-31 | Public repository: `KuroNeko87/LittleMaidMobX`. Each push needs approval | Recorded |
| D-P2-03 | 2026-12-31 | Commits may be pushed to `main` after the privacy audit. Tags, releases and rewriting history still need approval each time | Approved |
| D-P2-04 | 2026-12-31 | P2A-1 starts | Approved, done |
| D-P2-05 | 2026-12-31 | After the Cleanroom version is finished, all changes also come to regular Forge 1.12.2 (P10) | Approved. When to start is decided after P9 |
| D-P2-06 | 2026-12-31 | Wording of the disclosure line in the README | Approved, done |
| D-P2-07 | 2026-12-31 | P2A-2 starts | Approved, done |
| D-P2-08 | 2026-12-31 | Every change is documented with its reason, in `CHANGES.md` | Approved |
| D-P2-09 | 2026-12-31 | Project images come from the maintainer's pixel branding kit and are used unchanged, with the content credentials they contain | Approved |
| D-P2-10 | 2026-12-31 | GUI-1 starts | Approved, done |
| D-P2-11 | 2026-12-31 | P2A-3 starts | Approved, done |
| D-P2-12 | 2026-12-31 | P2A-4 starts | Approved, done |
| D-P2-14 | 2027-01-01 | GUI-3 starts | Approved, done. Until the presets come in P3, it uses the Classic side of D-GUI-02 and D-GUI-03: redstone for Tracer, no slot protected at first |
| D-P2-15 | 2027-01-01 | GUI-4 starts | Approved, done. "Call all" leaves free maids at home unless Shift is held. `CallMaids` is on until the presets come in P3 |
| D-P10-02 | 2027-01-01 | The version of Forge is part of the file name | Wanted by the maintainer |
| D-P10-01 | 2027-01-01 | P10 starts. Java 8, Forge 14.23.5.2860, ForgeGradle 7 with the same Gradle as `main` | Approved. ForgeGradle 6 does not run with this Gradle |
| D-P9-01 | 2027-01-01 | 8.2.0 is frozen and released from `main`. Work for regular Forge goes into the branch `1.12.2-forge` | Approved |
| D-P7-01 | 2027-01-01 | The guide is in `docs/guide` of the repository. The wiki of GitHub stays empty (until D-P9-02) | Done while the maintainer was away. Can be copied there at any time |
| D-P5-01 | 2027-01-01 | Chests and drawers of other mods only by name, only in Enhanced, with a setting | Done while the maintainer was away. Can be taken back without a trace in any world |
| D-MF-05 | 2027-01-01 | ModchuLib supplied for testing; work goes on through the plan without a question for each step | BL-09 done as an optional connection. Releases, tags, changes of gameplay and new required mods still need approval each time |
| D-MF-04 | 2027-01-01 | MF-4 and MF-5 start | Approved, done. ModchuLib stays unsupported. No index and no on-demand creation: measured, not needed |
| D-P3-04 | 2027-01-01 | P3A starts, with the rest of the creature looks | Approved, done |
| D-P3-03 | 2027-01-01 | P3B starts | Approved, done. The pause of the shield and the limit for animals are first values, to be changed after play testing |
| D-P3-02 | 2027-01-01 | Trial of BL-19, looks of creatures, with Grimoire of Gaia. Then P3B | Approved. Trial done |
| D-P3-01 | 2027-01-01 | P3 starts | Approved, done. Classic is the default. Each difference follows the preset or is set by itself |
| D-P2-13 | 2026-12-31 | GUI-2 starts | Approved, done |
| D-P0-16 | 2026-12-31 | The gallery of the project page shows character: group pictures, silly close-ups and details from real games, not only orderly screenshots | Approved. Used in P7S |
| D-MP-01 | 2026-12-31 | Only her owner may put a lead on a hired maid | Approved, done |
| D-ADD-01 | 2026-12-31 | From the two addons: refilling the hotbar, sorting chests, breeding, guarding, a totem, "call all maids", blocking with a shield. All only in Enhanced. The totem is modelled on the Totem of Undying, has its own recipe, rather expensive, with diamonds: golden apple, 4 gold ingots, 4 diamonds (approved for now) | Approved. Built after P3, which brings the presets. "Call all maids" comes with GUI-4 |
| D-P1-06 | 2026-12-31 | The ReBirth change list is included with the original titles, unchanged | Approved, done |
| D-P1-05 | 2026-12-31 | "peko build" is never used: its author forbids redistribution | Recorded |
| D-P9-02 | 2027-01-01 | The wiki of GitHub has the full reference for players, the guide stays as the short version. Whoever changes what players notice changes both | Wanted by the maintainer: jobs, how to get them and what they do |
| D-P10-03 | 2027-01-01 | The versions for Cleanroom and for regular Forge are released together and have the same number, from 8.2.1 on | Approved |
| D-P10-04 | 2027-01-01 | The mod has its own tab in creative mode | Approved |
| D-P10-05 | 2027-01-01 | The name of the file says for which loader and which version of it the file was made, for Cleanroom as for Forge | Approved |
| D-8.3-01 | 2027-01-02 | A maid is transferred as an item, her contract, made by her owner in her inventory screen after a confirmation and only with an empty inventory. Whoever uses it is her new owner. On in Enhanced, off in Classic like every new ability (D-P0-07) | Design of the maintainer |
| D-8.3-02 | 2027-01-02 | Nobody owns a maid. She is employed under a contract, and that is why she can go on strike. Texts for players say "employer", "works for you", "hired", never "owner" or "yours". Names in code and saves (`OwnerUUID`) stay for compatibility | Wanted by the maintainer |
| D-8.3-03 | 2027-01-02 | The icon of the Maid Contract is a bought one by finalbossblues. It is in the released JARs, not in the repository, where a drawing of our own takes its place, with a [notice](../THIRD_PARTY_ASSETS.md) that it may not be reused. Known: the Pro Licence of GameDev Market, which he names for his work, allows passing an asset on only as part of a product. Not quite clear: whether a mod counts as that, because he once answered a question about mods with "technically not", but that he could overlook a few icons | Decided by the maintainer, who knows what is unclear and takes responsibility. Only to be reopened with new facts |
| D-8.3-04 | 2027-01-02 | The welcome (BL-20) goes into 8.3.0, on in Enhanced, off in Classic. The farewell, いってらっしゃいませ, waits | Approved by the maintainer |
| D-8.3-05 | 2027-01-02 | After its release, 8.3.0 is the last version for Minecraft 1.12.2 with new features. From here on both branches, `main` and `1.12.2-forge`, take only repairs, as 8.3.1, 8.3.2 and so on. A repair is: something that crashes, loses a maid or an item, does not work as the wiki says, or a pack that no longer loads. Texts, translations and documents may still be corrected | Decided by the maintainer. 1.12.2 has everything that was planned for it, and a version that stands still is one that packs and servers can rely on |
| D-8.3-06 | 2027-01-02 | Maids speak without a pack. The voice is by Amitaro's Voice Material Studio, whose lines littleMaidMob packs have used for many years. On in both presets, because it is a sound and no rule of the game. Any voice pack comes first, `BuiltInVoice=false` brings back the sounds of the game. The clips are only in the released JARs, with both readmes, the credit and a link. Known: her Japanese rules name mods as an allowed case, with a report afterwards. Her English summary does not allow files that players could take out of the program, and a JAR can be opened | Wanted by the maintainer |

## Open

| ID | Question | Proposal |
|---|---|---|
| D-GUI-01 | What stands where "InsideSkirt" is now? | Since GUI-1 the old title is still there, and the model names are the tooltip of her picture. Proposal now: keep it so |
| D-GUI-02 | Does the Tracer button cost redstone? | Classic: one redstone dust, as today. Enhanced: free. **Done in P3** |
| D-GUI-03 | How many protected slots at first? | Classic: none, as today. Enhanced: the first nine. **Done in P3** |
| D-GUI-04 | Commands from the Maid Manager to far maids | Both presets: loaded maids in the same dimension. Unloaded maids: Enhanced only, done when she loads. **Done in P3** |
| D-GUI-05 | Key for the Maid Manager | None set at first, because M is used by map mods |
| D-AI-03 | Should a cook earn the furnace experience she misses today (LMMX-045)? | Yes, in both presets: it was intended. **Approved 1 January 2027, done** |
| D-AI-04 | With a boost, 8.0.1.66 never eats more than one piece of sugar at a time, because of a mistaken minimum (`353efce`). Correct it? | Not in Classic. Enhanced: yes, with the presets in P3. **Approved 1 January 2027**, done in P3 |
| D-AI-05 | Maids can hurt tamed animals and maids of other players (`2742ebd`). Forbid it? | Yes, in both presets, unless player fights are allowed on the server. **Approved 1 January 2027, done** |
| D-AI-01 | Fighting: protect herself, then you, then others; share targets | Enhanced only. **Done in P3** |
| D-AI-02 | Swords, shears and bows of maids whose owner is in creative mode never wear out | Keep |
