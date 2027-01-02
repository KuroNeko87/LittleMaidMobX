# Later ideas

Nothing here is promised. Each needs a decision first, unless it says approved.

**Since 8.3.0 the versions for Minecraft 1.12.2 take only repairs** ([D-8.3-05](DECISION_LOG.md)). What is still open here is not meant for them.

| ID | Idea | Benefit | Effort | Needs |
|---|---|---|---|---|
| BL-01 | Model pack manager in the game: list, previews, trust, duplicates, reports, converting | Players see why a pack fails | Large | Model framework |
| BL-02 | Native pack format, Blockbench | Packs without programming | Large | Trial first |
| BL-03 | Optional theme with the project's own colours | Looks | Small | GUI-7 |
| BL-04 | Salary box, automatic pay | Less clicking | Medium | Enhanced |
| BL-05 | Teleport between dimensions | Maids keep up | Medium | Enhanced, registry |
| BL-06 | Any block on her head | Fun | Small | |
| BL-07 | Groups in the Maid Manager | Many maids | Medium | Later |
| BL-08 | Cushions to sit on (the old Zabuton addon) | Asked for by players | Medium | Licence check |
| BL-09 | ModchuLib packs | Two more packs | Large | Licence check **Done**, optional |
| BL-10 | Resource packs that change maid textures | Asked for by pack makers | Small | MF-1 |
| BL-11 | Newer drawing method for models | Speed with many maids | Large | Measurements |
| BL-12 | Quartermaster: refills the player's hotbar from her inventory | Less clicking | Medium | Enhanced, protected slots. **Approved, D-ADD-01** **Done in P3B** |
| BL-13 | Sorter: puts items into chests that already hold them | Tidy storage | Medium | Enhanced. **Approved, D-ADD-01** **Done in P3B** |
| BL-14 | Breeding animals | Ranches | Medium | Enhanced, limit for the number of animals. **Approved, D-ADD-01** **Done in P3B** |
| BL-15 | Guarding a place, walking a route | Bases | Medium | GUI-3. **Approved, D-ADD-01** **Done in P3B** |
| BL-16 | A totem for maids: in her inventory it saves her life once and is used up, like the Totem of Undying | Fewer lost maids | Small | Enhanced. **Approved, D-ADD-01.** Own item with its own picture. Recipe: a golden apple in the middle, 4 gold ingots at its sides, 4 diamonds in the corners. Good for now, may change after play testing **Done in P3B** |
| BL-17 | Blocking with a shield | Fights | Medium | Enhanced. **Approved, D-ADD-01** **Done in P3B** |
| BL-18 | "Call all maids" in the Maid Manager, loaded maids only | Finding everyone | Small | GUI-4. **Done**, with the setting `CallMaids` |
| BL-19 | A maid may look like a creature of an installed mod, for example Grimoire of Gaia. Drawn by that mod itself, nothing copied | Idea of KuroNeko87 | Large | **Done**, `CreatureLooks` |
| BL-20 | A maid who has not seen her employer for a long time in the game says a line when he comes back, like おかえりなさいませ！ | Idea of KuroNeko87. She feels alive | Small | **Done in 8.3.0**, `WelcomeBack`. Open: the farewell, see below |

## BL-20: Welcome back

The first ideas. What was built is in [CHANGES](CHANGES.md):

- **When:** she remembers the world time at which she last saw him, so it also works if her area was not loaded. After one day in the game (20 minutes), adjustable, and when she can see him. In single-player the world stops with the player, so joining it would count as coming home.
- **Who:** only for her employer, and not on strike. Several maids answer one after another.
- **Sound:** a new line for voice packs, `se_welcomeBack`. Packs that exist do not have it. Their maids would show hearts or a bow, and not borrow another line.
- **Preset:** on in Enhanced, off in Classic.
- **Perhaps later:** いってらっしゃいませ when he leaves, for example after he told her to wait.
