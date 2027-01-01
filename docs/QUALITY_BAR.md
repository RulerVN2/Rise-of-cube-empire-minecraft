# Quality bar before publishing

Goal: players and the community can see that someone is responsible for this mod, that it has a direction of its own and that it is really tested. The label "contains AI-generated content" is necessary but not enough. Quality decides.

This document is shared by the project owner and the testers. Update it whenever an item changes.

## 0. The no-slop rules (owner, 2026-12-28)
The owner's definition: "AI slop" is careless work that nobody tested, and art made entirely by AI that is blurry, has a messy UV or a texture that makes no sense. Using AI is not the problem; shipping without care is. These rules apply to every change, whoever or whatever makes it.

**Code**
1. Do no harm: change only what the task needs, and never break saves, other factions or features that work.
2. Find the cause before fixing. No guesses shipped as fixes; a bug fix gets a test that fails without it whenever that is possible.
3. Tested before it is called done: `Build` green, `GameTest` when gameplay changes, and a look in the real game when something visible changes. Say plainly what was not checked.
4. Balance numbers come from measurements or player reports, not from a feeling.

**Models and textures**
1. The design comes from a person (artist or owner). AI and scripts may clean up, not invent the whole asset.
2. No blur or smooth gradients: crisp pixels, no half-transparent edges.
3. One pixel size on the whole model: 2 pixels per model unit, or 4 when the artist drew that fine (badges, studs, ropes in 32 px swatches). No stretched or squeezed faces.
4. The UV points at the right place: nothing outside the texture, no stray colours, no part wearing the pattern of another.
5. The texture makes sense: wood grain runs along the beam, planks, rivets and frames sit where a builder would put them, light from one side.
6. No faces sharing a plane (`python3 tools/separate_coplanar.py --check`). `tools/even_texels.py` helps with models that use a swatch palette.
7. Look at it before and after, close up and from the RTS camera while it rotates. Moving parts are checked while moving.

**Words and credits**
1. Say honestly where AI was used and who made what. Never claim that something is free of AI, or tested, without proof.
2. No AI images on the mod page: real screenshots and the hand-drawn logo only.
3. Short, concrete texts written for players. No filler, no features that do not exist.

**Scope**: finish and polish what is there before adding more (section 7).

Unit models with stretched or uneven textures found in the 2026-12-28 check have all been fixed. Skins, icons, flat weapons and buildings have not been checked against these rules yet.

### The full pass before `main` (owner, 2026-12-30)
Before anything is pushed to `main`, run all four once and say what was not checked.
1. **Lag:** a large battle with every unit type on both sides in the real game; watch `forge tps` (a tick must stay under 50 ms) and the log for "Can't keep up". Time any new path search or per-tick loop.
2. **Crashes:** `./gradlew test` and the GameTests, the real client and server with no exception in the log, and a save and reload. On a test server set `difficulty=normal` in `server.properties`: on Peaceful the game removes the monster units.
3. **Models:** `python3 tools/separate_coplanar.py --check`, and every unit and ship looked at in the game.
4. **Portraits:** every unit and ship drawn with the game's own portrait renderer; nothing may reach past the top or the sides of its frame.

### Testing a unit (owner, 2027-01-01)
A new or changed unit is not done after one hit on one still target. The Storm Roc and the Nether Golem both passed such a test and were broken in play. Try every case that applies, in every stance or weapon the unit has, and say which were not tried.
- **Orders:** an enemy it notices by itself, an attack order from far and from close, attack-move, a new order in the middle of a swing or shot, a change of stance while chasing.
- **Targets:** standing; walking away, fast and slow; circling; fighting back; very small; very wide; flying; almost underneath (for fliers); on a ledge or wall; a building.
- **Crowd:** friends in the way, several of the same unit on one target.
- **State:** just trained and never moved; after a save and reload.
- Targets in a test stand on the ground: a floating dummy gives false results.
- Count swings or shots against hits, not only whether some damage was done.

## 1. Who is responsible for what
- **Project owner (RulerVN2):** direction, design, balance, what goes into a release, answering bug reports.
- **Nova Studio:** buildings, unit and weapon models, icons (see `CREDITS.md`). According to the artists, their models were refined with AI tools (2026-12-28).
- **Code:** written with AI assistance (Claude), checked by automated tests in CI (JUnit and GameTests) and by people playing.
- **Testers:** play for real, report bugs with the template in section 5.

## 2. Conditions before publishing on Modrinth (or anywhere else in public)
1. Every unit and building in the menus of each faction (Villager, Illager, The Horde, Nether) has been tried in game by at least one player, and is noted in section 3.
2. No bugs left that ruin a match: soldiers stuck in or falling out of buildings, units that cannot be trained, freezes or crashes.
3. CI: `Build` is green; `GameTest` runs and only shows the failures listed in section 4.
4. The mod's public face uses no AI-generated images: mod icon, banner, pictures on the mod page. The author of the logo is confirmed.
5. There is a public list of known bugs (section 4) and a place to report bugs (GitHub Issues or another channel chosen by the owner).
6. The mod page carries the label "Contains AI-generated content" and says which parts are AI (code, models, the description if it applies).
7. Models by others that are marked "AI-used" have been replaced, or there is a clear decision about them (section 6).
8. Ask Modrinth's moderators about the "primarily AI" threshold and about gallery pictures. Do not guess.

### Modrinth's rules about AI (read on 2026-12-25, https://modrinth.com/legal/rules, sections 4 and 6)
- Section 6.2: a project may not be published if its content is "primarily or entirely" AI-generated. No image on the page (icon, gallery, description) may be generated by AI.
- Section 6.1: the label "Contains AI-generated content" is required when most of the code, any asset, or the page description relies on AI.
- Section 4: a fork must differ "substantially" from the original and give full credit. There are also the labels "Contains derivative content" (name Reign of Nether) and "Contains advertising".
- Almost all code added on top of Reign of Nether is written with AI. According to the owner (2026-12-25), they asked about section 6 in detail and code written with AI but carefully controlled is fine. Who answered is not recorded; the message should be kept. The AI label is still required, and the pictures on the page still may not be AI images.
- The jar carries Reign of Nether's "Essential Mod" advertising (buttons on the main menu; pressing them offers to install another mod). The owner decided to KEEP and declare it (2026-12-25): the label "Contains advertising" is required. It calls `api.essential.gg` when the game starts to load the content of the buttons; Essential Mod is installed only if the player confirms; the buttons can be removed for good. Partnered mods receive a share of purchases; it is not known who is registered as the partner.

## 3. Not confirmed in game by anyone (players needed)
These changes passed CI, but nobody had looked at them in game when this list was written:
- The new logo on the main menu and in the mod list; the version line `0.1.0-beta.2`. (Seen in the release jar on 2026-12-25: main menu and version line are right.)
- Soldiers entering and leaving buildings: Outpost (Illager), Guard Tower (Villager), Bastion (Nether).
- Lava Tank model (Nether): wheels turn while driving, the barrel recoils, it does not sink into the ground, its size.
- New models of the Bonecrack Crawler and Flittermass Swarm (The Horde): steps, bite, bat swarm, size compared with the hitbox.
- Mounted Catapult icon (Illager) in the menu and the selection frame.
- Tooltips of 36 buildings: whether they overflow the frame.
- Armour colours following the team colour.
- Pace of the game after the high-tier buildings became cheaper and the starting resources were raised.

## 4. Known bugs (stated openly, not hidden)
- Mounted units (Camel Rider, Knight) can slide a little after arriving, mostly on stairs. A brake was added to reduce it, but the source of the push was not found. The test that rides a camel over stairs is still flaky.
- The Fortified Outpost (Illager) has a garrison entry inside a trapdoor block. This building was removed from the menu.
- Wither Shrine and War Depot (Nether) share one block as their icon (`gilded_blackstone`).
- Some language files other than English are not up to date.
- An old config file keeps its old values. A new version creates a new config file.
- The marker blocks on buildings are blue for every player, and so are the War Wagon and Mounted Catapult (Illager).

## 5. Bug report template for testers
Please give all of these (screenshots and the file `latest.log` help a lot):
- Mod version (`0.1.0-beta.2`), Forge version, other mods installed.
- Which faction, which unit or building (in-game names).
- What you did, what you expected, what happened.
- Whether it happens again, and how to make it happen.

## 6. Models and assets by others that are marked "AI-used"
Marked so by the original author on the Blockbench Workshop (CC BY, credited): Corpse Wagon (The Horde) and Gilded Tusker (Nether) were rebuilt by @Hieu02 but are based on the original models by @yair (label "AI-used"), so they are still derivative works and @yair must still be credited. To decide: keep them with credit, or commission a completely new design that is not based on the old model. The War Bear (Illager) was replaced by a new model by @Hieu02 that is not based on @yair's model (according to the owner; its structure is also quite different). Replaced by Nova Studio versions: Bonecrack Crawler, Flittermass Swarm, Boomhand Gunner and Wizard (Villager). The Chainhook Brute (The Horde) was replaced by a version by Thắng Ngô (from the Minecraft Việt Nam community), commissioned like Nova Studio; according to what he told the owner, no AI was used. A confirming message should be kept if there is one. The Lava Tank (Nether) used to be made by AI and was replaced by a version by @Hieu02 (Nova Studio).

To decide: keep replacing them with studio versions, or keep them with clear credit. The older building templates of three factions, designed together with GPT and Claude (see `CREDITS.md`), need a look too.

Update 2026-12-25 (according to the owner): the Mounted Catapult (Illager) is the owner's own model, edited with AI assistance. The Stitched Hulk (The Horde, formerly Abomination) is inspired by Warcraft III and was renamed; it was built by Long. The Acid Thrower (The Horde) is an original model by Long, a friend of the owner. The new Chainhook Brute was built by a friend of the owner: the frame is new (151 cubes) and a Mutant Zombie was only a reference; but the skin and torn shirt on the texture (upper half of the 128×256 sheet) seem to follow the Mutant Zombie's texture sheet, and the face is the same as Minecraft's zombie. Other items: see the table in `CREDITS.md`. The owner decided to keep the texture as it is (2026-12-25). `CREDITS.md` names the source and says that its author is not known yet; add name and link when found.

Update 2026-12-28 (according to the artists, passed on by the owner): the models by Nova Studio, @Hieu02 and Long were made by the artists and then refined with AI tools. `CREDITS.md` and `README.md` say so. Still open: which models exactly, and whether the artists still have the files from before that step.

## 7. Keeping the scope under control
- A few solid things are much better than many half-finished ones. Only add a feature when someone can test it.
- Every change is written down in `TESTING.md`. Flaky tests are not hidden: note them and keep watching them.
- Do not write anything unverified into documents or the mod page.

## 8. Draft of the AI disclosure for the mod page
A base for the Modrinth page. The owner rewrites it in their own voice and keeps it true on the day of publishing. Do not copy text from other mods: only write what is true for this project.

```
AI disclosure

Vision and design: the direction of the mod is mine: the factions, units,
buildings, mechanics and balance decisions.

Art: buildings, unit models, weapon models and icons were made by artists I
commissioned (Nova Studio, @Hieu02) and by friends of the project. Many of the
unit models were then refined with AI tools. Two models (Corpse Wagon and
Gilded Tusker) are based on CC BY models by @yair on the Blockbench Workshop,
which the author marks as AI-used. All credits are listed in CREDITS.md.

Code: I'm not a programmer, and my job leaves me no time to learn. What I can
give this project is detailed design and direction. The code is written with
AI assistance (Claude Code) on top of the open-source code of Reign of Nether
(GPL-3.0), and every change goes through automated tests (JUnit and Minecraft
GameTests in CI) and community playtesting.
```

To check again before publishing:
- Who made the "Rise of Cubic Empire" logo and every picture on the mod page (AI images may not be used as icon, banner or gallery picture). The owner says the logo is hand-drawn; the gallery pictures are real screenshots (2026-12-25).
- Whether the list of models based on "AI-used" models (section 6) has changed; adjust the Art paragraph if they were all replaced.
- The sentence "I'm not a programmer..." is the owner's choice; it can be removed and the rest stays true.
- Whether Modrinth's moderators were asked about the "primarily AI" threshold and about models derived from "AI-used" models (section 2, item 8).
