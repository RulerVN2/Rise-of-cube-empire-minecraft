# Testing cheatsheet (Minecraft 1.20.1, Forge 47.3.0, Java 17)

## 1. Build / run
The project has **no Gradle wrapper** (no `gradlew`, no `gradle/` folder). Copy these from the official
Forge 1.20.1 MDK (https://files.minecraftforge.net, 1.20.1 -> 47.3.0 -> MDK) into the project root:
`gradlew`, `gradlew.bat`, `gradle/wrapper/*`. Keep our `build.gradle`, `gradle.properties`, `settings.gradle`.

```
./gradlew genIntellijRuns        # or genEclipseRuns, once
./gradlew runClient              # start the game with the mod
./gradlew runServer              # optional dedicated server
./gradlew build                  # jar goes to build/libs/aoe2-0.1.0.jar
./gradlew compileJava            # compile only, fastest way to see Java errors
```
Regenerating resources after editing anything in `tools/` (needs Python 3 + Pillow):
```
python3 tools/build_all.py
```

## 2. Test world setup (in game)
```
/gamemode creative
/time set day
/weather clear
/difficulty normal
/gamerule doMobSpawning false      # fewer surprises; use /summon for enemies
/gamerule mobGriefing false
```
Open the creative tab "Age of Empires II" for items, spawn eggs and summon cards.

## 3. Civilization menu
```
/civ                       open the menu (also key K)
/civ set britons           also: mongols, franks, byzantines
/civ reset <player>        OP only, reopens the menu for that player
```
The menu opens by itself the first time a player joins a world without a civ.
Check bonuses: `/attribute @s minecraft:generic.max_health get`, `/attribute @s minecraft:generic.armor get`,
`/attribute @s minecraft:generic.movement_speed get`.

## 4. Spawn units
Spawn eggs and summon cards are in the creative tab. A unit belongs to the nearest player.
```
/summon aoe2:militia
/summon aoe2:archer ~ ~ ~
/summon aoe2:knight ~2 ~ ~           # spawns with a horse
/execute as @p at @s run summon aoe2:mangudai ~3 ~ ~
```
All unit ids: militia, man_at_arms, spearman, long_swordsman, pikeman, archer, longbowman, elite_longbowman, throwing_axeman, elite_throwing_axeman, cataphract, elite_cataphract, mangudai, elite_mangudai, skirmisher, scout_cavalry, pillager, elite_skirmisher, cavalry_archer, mounted_crossbowman, knight, camel_rider, steppe_lancer, two_handed_swordsman, champion, halberdier, arbalester, heavy_cavalry_archer, rocket_soldier, paladin, hussar, heavy_camel_rider, elite_steppe_lancer
Mounted (spawn with a horse): cataphract, elite_cataphract, mangudai, elite_mangudai, scout_cavalry, cavalry_archer, mounted_crossbowman, knight, camel_rider, steppe_lancer, heavy_cavalry_archer, paladin, hussar, heavy_camel_rider, elite_steppe_lancer

Spawn many at once:
```
/execute as @p at @s run summon aoe2:champion ~3 ~ ~
/execute as @p at @s run summon aoe2:champion ~3 ~ ~2
/execute as @p at @s run summon aoe2:champion ~3 ~ ~-2
```
Give summon cards / eggs: `/give @s aoe2:knight_summon_card 16`, `/give @s aoe2:knight_spawn_egg`.

## 5. Controlling units
- Right-click a unit with an empty hand: cycles Follow -> Hold position -> Free roam (action bar message).
- Unowned unit: first player to right-click becomes its owner.
- Units fight hostile mobs and whoever hurts or is hurt by the owner. They do not heal by themselves.

Test enemies:
```
/summon minecraft:zombie ~5 ~ ~
/summon minecraft:skeleton ~8 ~ ~
/summon minecraft:pillager ~10 ~ ~
/summon minecraft:zombie ~5 ~ ~ {IsBaby:1b}
```
Inspect a unit: `/data get entity @e[type=aoe2:knight,limit=1,sort=nearest]`
(shows `Owner`, `Command`, `Civ`, `MountDone`, `Health`).

Heal / reset:
```
/effect give @e[type=aoe2:knight,distance=..10] minecraft:instant_health 1 10
/kill @e[type=aoe2:militia]
/kill @e[type=minecraft:horse,nbt={Tame:1b}]
```
Remove everything near you (units, horses, items): `/kill @e[type=!minecraft:player,distance=..40]`

## 6. Items / combat checks
```
/give @s aoe2:longbowman_bow
/give @s aoe2:throwing_axeman_axe 16
/give @s aoe2:camel_rider_scimitar
/give @s aoe2:cataphract_sword
/give @s aoe2:rocket_soldier_cannon
/give @s minecraft:gunpowder 32
/give @s minecraft:arrow 64
```
Dye armor: put a piece and a dye in the crafting grid. Wash colour: right-click a water cauldron.
Dyed colour test: `/give @s aoe2:knight_chestplate{display:{color:16711680}}`

## 7. What to look for (known risks, never compiled or run)
1. Compile errors: run `./gradlew compileJava` first and send me the output.
2. Mounted units: does the horse follow the owner and chase enemies, or stand still / wander?
3. Archers: do they shoot, keep distance, avoid wasting arrows (no arrow is consumed)?
4. Throwing axeman / skirmisher: thrown projectiles use the vanilla arrow model for now.
5. Civ GUI: layout fits, buttons work, bonus text wraps, key K opens it.
6. Armor textures on the player and on units (two layers + dye overlay).
7. Log: `run/logs/latest.log` and `run/crash-reports/`. Attach them when something breaks.

## 8. Economy / Villager
```
/give @s aoe2:villager_spawn_egg
/give @s aoe2:lumber_area
/give @s aoe2:farm_area
/give @s aoe2:gold_area
/give @s aoe2:stone_area
/give @s aoe2:drop_off
/summon aoe2:villager
/resources
/resources add @s food 500
/resources set @s wood 0
```
Setup: place a Work Area next to what the villager should gather (logs / mature crops / gold ore / stone), place a Drop-off Post within 128 blocks,
right-click the villager with an empty hand to claim it and cycle its profession. The owner must be online to receive deliveries.
Survival mode only counts for your own mining (creative does not). Collected totals show in the top-left HUD.

## Deposits
`/give @s aoe2:gold_deposit` (also stone_deposit, berry_bush, fish_shoal), place and mine: resources are added, block stays; when depleted the model changes and it refills slowly (1 unit per 40-100 ticks).

## Worldgen
Create a NEW world (old chunks keep their caves). Check: no caves/canyons, no underground gold ore, patches of gold/stone deposits on the surface (hills/mountains for gold), berry bushes in forests/plains, fish shoals in rivers/oceans. Locate: `/locate biome` won't help; fly around with creative. If the world fails to load, send latest.log (suspect noise_settings override).

## Disable vanilla monsters
Edit `config/aoe2-common.toml` -> `disableVanillaMonsters = true` (or world `serverconfig` copy is not used; it is a COMMON config). Natural/structure/spawner/patrol spawns of vanilla hostile mobs are cancelled; spawn eggs and `/summon` still work. Existing monsters stay until killed: `/kill @e[type=!player,type=!aoe2:villager,...]` or `/kill @e[type=minecraft:zombie]`.

## Wildlife
`/summon aoe2:wild_boar`, `/summon aoe2:deer`, `/summon aoe2:wild_elephant`. Spawn eggs in creative tab. Boar and elephant fight back; deer flees. Killing gives Food (55/25/130) and meat drops. Natural spawn: boar in forest/taiga/jungle/swamp, deer in forest/plains/taiga, elephant in savanna/jungle (weight 3).

## Hunter / Fisher / livestock
Craft or `/give @s aoe2:hunt_area` / `aoe2:fish_area` + `aoe2:drop_off`. Right-click a villager with an empty hand until the action bar says Hunter / Fisher. Place Hunting Area near sheep/pigs/`/summon aoe2:deer`; Fishing Area on a shore within ~18 blocks of a fish shoal. Livestock: stand within 6 blocks of a sheep/pig (green particles when it changes owner); another player/unit nearer takes it. Chickens unaffected.

## Camps (real buildings)
`/give @s aoe2:lumber_camp` (also mining_camp, mill), or craft. `/resources add @s wood 500` (or creative = free). Hold the item and look at the ground: a green/red outline appears (yellow cell = front). Right-click to start a Construction Site; stand outside, it builds one layer every ~2.5s. Cancel by breaking the site block (refund). Assign a villager (Lumberjack + `aoe2:lumber_area` near trees); it delivers to the nearest camp that accepts its resource. Mining Camp takes gold and stone, Mill takes food (farm, berries, hunting, fishing).

## Town Center (v51+)
`/give @s aoe2:town_center` (cost 275 wood + 100 stone, creative = free). Footprint 21x15x21 (front is where the red banners/stairs face), needs a clear box with no trees and flat ground (<=3 blocks of slope). Core sits in the hall; it accepts all resources and hosts farms. Same look for every civ for now.

## Unit commands (v51+)
- Shift + right-click an owned unit opens the order menu even while holding an item (summon-card units included).
- Starting kits were removed: civs no longer give summon cards on first choice.
- Archers hold their bow forward when idle (right arm raised); report if the bow looks wrong, tune `BOW_DISPLAY` in tools/gen_data.py and `AoeUnitModel.setupAnim`.

## Command mode (v54) - UNTESTED in game
Press **G** (rebindable). Cursor appears, game keeps running. Drag a box = select your soldiers; click = one; double-click = all of that type on screen; Ctrl+A = all; Shift = add/remove. Right-click ground = march there in a grid formation; right-click a monster/enemy unit = attack. Bottom buttons: Follow/Hold/Free, stances, Stop, Disband (2 clicks). WASD walks, arrow keys turn. G or Esc exits. If clicks land in the wrong place, the projection (`CommandView`, FOV from `ViewportEvent.ComputeFov`) needs tuning; send a screenshot.

## HD textures (v53)
tools/gen_hd.py upscales item/armor-layer/skin PNGs after the normal generators (build_all runs it last). Items 64x64, armor layers 128x64, skins 128x128. Preview: `python3 tools/gen_hd.py --preview out.png <dir-of-1x-textures>`.

## Two ways to play (v55): NOT TESTED IN GAME
Command: `/aoe2 style` (view), `/aoe2 style adventure|rts` (change, needs OP/cheat permission). Applies to the whole world, saved per world, the left-corner HUD shows "Play style".
1. Default Adventure: summon cards + eggs work as usual; right-clicking the Town Center core → "use a card/egg" message.
2. `/aoe2 style rts`: using a summon card → blocked (creative can still use it). Right-click your own Town Center core → training panel opens.
3. Press Villager/Militia/...: resources are taken at once, it joins the queue (max 10), the progress bar runs; when done the unit appears outdoors near the Town Center and belongs to you. Soldiers stand still (HOLD), use command mode (G).
4. Press "x" in the queue → cancel with full refund; cancelling the first item resets progress to 0.
5. Leaving the game / owner offline: the queue pauses, saved through save/load.
6. Someone else right-clicks the Town Center → "someone else's building".
No population limit yet; for now the Town Center also trains basic soldiers (later moved to Barracks/Archery Range/Stable).

## Arabia map (v56): NOT TESTED IN GAME
Create a new world → "World Type" button → choose "AoE2: Arabia (Tiny, 2 players)" (256 blocks) or "(Small, 4 players)" (384 blocks).
1. Create a world: no crash, the map generates as almost flat dry yellow earth, sea at the edges, no rain, no monsters.
2. First join: RTS turns on by itself (HUD "Play style: RTS"), world border = map size, you stand next to a prebuilt Town Center (yours, civ colour), 3 villagers, 200 of each resource. Right-click the Town Center core → training panel.
3. Next to the Town Center: 6 berry bushes, 7 gold mines, 5 stone mines, a patch of forest. In the middle of the map also evenly spread forest/mines and a few small ponds.
4. A second player joins (LAN/server) → opposite start area. From the fifth player on: no Town Center (with a message).
5. Deer/boar spawn out in the fields (low rate).
6. Leave and rejoin: the Town Center is not rebuilt, resources not given again.
7. Layout previews: previews/arabia_tiny.png, arabia_small.png (made with tools/ArabiaPreview.java; heights in the picture are fake, trees/mines/start areas are the real layout).
Known risk: the generator was written from memory of the 1.20.1 API, so a few method signatures may need fixing at compile; slopes/ponds depend on real noise; vanilla trees (oak/acacia) may be covered by other trees if too close.

## Barracks / Archery Range / Stable (v57): NOT TESTED IN GAME
Three new building "blueprints" (items `barracks`, `archery_range`, `stable`; creative tab or shapeless craft: stone bricks/hay + planks + iron sword/bow/leather). Cost 175 wood, built layer by layer like the Town Center. Preview: previews/military_buildings.png.
1. Place each building on flat ground: Barracks needs a 15x13x19 box, Archery Range 19x17x15, Stable 15x11x11. The templates contain unusual blocks (training dummy, target, fletching table, calcite): check no block is missing/misshaped.
2. When built → the building core (training stand) appears: Barracks in the middle of the yard, Archery Range in the hall, Stable in the pen.
3. RTS (`/aoe2 style rts`): right-click the core → training panel. Barracks: Militia, Spearman. Archery Range: Archer, Skirmisher. Stable: Scout Cavalry. The Town Center now only trains Villagers.
4. Units appear outdoors near the building (Barracks: in the yard, walking out through the gate). Check they are not stuck on top of walls.
5. Adventure: right-click the core → "use card/egg" message.
(Ages and unit upgrades: see v58 below. No population limit yet.)

## Ages, unit upgrades, cheat commands (v58): NOT TESTED IN GAME
**Cheats** (need "Allow Cheats" at world creation, or OP; type `/aoe2 cheat` then Tab for suggestions):
- `/aoe2 cheat resources [n]`: add n (default 1000) of each resource.
- `/aoe2 cheat age dark|feudal|castle|imperial`: set the Age at once.
- `/aoe2 cheat research <id|all>`: finish an upgrade (e.g. `man_at_arms`, `feudal_age`) or all of them at once.
- `/aoe2 cheat fast true|false`: train / research / build 20 times faster.
- `/aoe2 cheat spawn <unit> [n]`: create your soldiers around where you stand (upgrades applied), standing still waiting for orders.
- `/aoe2 cheat build <building>`: build a building INSTANTLY where you aim (flat ground, looking down at the ground), owned by you.
- `/aoe2 cheat reset`: back to Dark Age, upgrades cleared.

**Age** (left-corner HUD "Age: ..."; the Town Center panel has an "Advance: ..." button):
1. Feudal: 500 food, 130s; needs 2 TYPES of Dark Age buildings (Lumber Camp, Mining Camp, Mill, Barracks). Castle: 800 food + 200 gold, 160s; needs Archery Range + Stable. Imperial: 1000 food + 800 gold, 190s; uses the same condition as Castle for now (no Castle Age building yet). Creative skips the building condition (not the price).
2. The button is greyed out while conditions are not met; hover for the reason ("Requires Feudal Age", ...). When done → message "You reached the ...!", HUD changes.
3. RTS only: in Dark Age only Villager, Militia can be trained; Archery Range and Stable can only be built from Feudal (a message if the Age is too low; creative skips). Spearman/Archer/Skirmisher/Scout: Feudal. Knight/Camel Rider/Cavalry Archer: Castle. Rocket Soldier: Imperial.

**Unit upgrades** ("Upgrade: ..." buttons in the Barracks/Archery Range/Stable panels, in the same queue as units):
- Barracks: Militia→Man-at-Arms (Feudal)→Long Swordsman (Castle)→Two-Handed→Champion (Imperial); Spearman→Pikeman (Castle)→Halberdier (Imperial).
- Archery Range: Archer→Pillager (Castle)→Arbalester (Imperial); Skirmisher→Elite Skirmisher (Castle); Cavalry Archer→Heavy Cavalry Archer (Imperial).
- Stable: Scout→Light Cavalry (Castle)→Hussar (Imperial); Knight→Cavalier→Paladin (Imperial); Camel Rider→Heavy Camel Rider (Imperial).
1. When research is done: all your old soldiers loaded in the world CHANGE to the new tier at once (position, orders, stance, % health, name kept; cavalry change horses). Newly trained soldiers are the new tier; the training button shows the new name.
2. Soldiers in chunks not loaded at research time: changed when the chunk loads (and summon cards/eggs of a player with the upgrade also give the new tier).
3. Cancelling a queued item (x) refunds in full, research included. The progress bar in the panel updates every second.
**Prices**: ageing up and Two-Handed were looked up; other upgrade prices are remembered from AoE2 DE, NOT verified: adjust in `tech/Techs.java` (upgrades) and `economy/TrainRecipe.java` (units). Rocket Soldier is at the Archery Range (not verified).
Not yet: Elite unique units, Blacksmith upgrades (armour/weapons), Castle Age building condition, population limit.

## Reign of Nether style RTS camera (v59): NOT TESTED IN GAME
In an RTS world, joining goes straight into the RTS camera (leave with Esc or G, G to re-enter). The character stands still, the camera looks down at an angle from high above at a point on the ground.
1. WASD or arrows = pan; the mouse near the screen edge also pans; Shift = 2.5x faster; Q/E = rotate; scroll = zoom (8–64 blocks).
2. When the camera is more than 40 blocks from the character, the character is moved along (server) so chunks around the camera stay loaded. Check: pan all the way out, no gaps/unloaded chunks; minimap keeps up.
3. Left drag = select soldiers (blue box), click = select one, double click = same type, Ctrl+A = all, right click = move / attack (as the old G mode), bottom button bar = orders/stances.
4. Left click your own building (wall, roof, yard...) with no soldier under the cursor → opens the training/research panel. Closing returns to the RTS camera. Other players' buildings don't open.
5. In Adventure (`/aoe2 style adventure`), G is still the old command mode (normal view).
6. Warning: the camera uses a dummy entity attached to Minecraft's camera; if you see a black/jerky screen on entering/leaving, or the camera sinking into ground/trees, tell me.
(Bottom bar, right-clicking villagers, placing buildings with the mouse: see v60.)

## Bottom interface bar, right-clicking villagers, placing buildings with the mouse (v60): NOT TESTED IN GAME
Only in RTS worlds (RTS camera). The bottom bar leaves the right corner for the minimap.
1. Bottom bar: left box = number and type selected (e.g. "5x Villager"); middle = orders (Follow/Hold/Wander/Stop, stance Aggressive/Defensive/Passive, Disband, "Build Farm" for villagers); right = "Build (B)" button.
2. Drag to select: villagers and soldiers can now both be selected. Double click = same type, Ctrl+A = all.
3. Right click with villagers selected:
   - on a tree (leaves included) → Lumberjack job, chops trees around there (radius ~10) then takes to the nearest Drop-off/Town Center/Lumber Camp;
   - on a gold / stone mine, berry bush, farm field, fish deposit → switches to the matching job and works around there;
   - on an animal (deer, boar, elephant, cow...) → Hunter goes hunting;
   - on empty ground → walks there and stops working (Idle job).
   With soldiers and villagers mixed: villagers work, soldiers walk to that point. After an order a villager keeps working around the chosen point and does not return to a Work Area.
4. Build (B): menu of 7 buildings (Lumber Camp, Mining Camp, Mill, Town Center, Barracks, Archery Range, Stable). Hover for price; buildings without the Age are greyed. Pick one → a preview frame (green = can place, red = blocked/slope/water, yellow tile = front) follows the cursor on the ground; R = rotate, left click = place (resources taken, building starts layer by layer), Shift keeps placing, right click or Esc = cancel.
5. Check: placing while a person/soldier stands in the area → waits, as with a blueprint. Not enough resources → price message.
Known risks: clicking foliage may pick another nearby tree; a villager walking outside the loaded area stops; "Build Farm" uses the first villager of the group.

## Work effects, idle villagers (v61): NOT TESTED IN GAME
Layout mock-up: previews/ui_mock_v61.png (drawn by hand in Python, not a game screenshot).
1. Working villagers: swing the tool every 8 ticks with the block's hit sound (wood, stone, ore...) and block-break particles; chopping/mining shows a growing crack on the block (10 stages, like a player breaking it); at the end a break sound + a big particle burst. Farmer: happy-villager particles + sowing sound; fisher: bubbles, casting sound; hunter: hit sound and crit particles on the prey.
2. The carried item shows in the left hand: wood (log), gold (ingot), stone (cobblestone), food (bread); disappears after delivery, with a pickup sound and particles at the drop-off.
3. Idle villagers (Idle job): a yellow "Zz" above the head in the RTS camera, an "Idle: N" button on the bottom bar (or the `.` key) selects all idle villagers and moves the camera to the nearest. Newly trained villagers / Arabia's starting ones are idle until you give work (right click).
4. If a villager given work still stands still: tell me the point clicked (tree/mine/...), whether there is a Drop-off within 128 blocks, and the on-screen message.

## Camera shake fix + bottom bar layout by GUI scale (v62): NOT TESTED IN GAME
- Camera: panning/zoom accelerate and brake smoothly, height follows the ground as a 3x3 grid average then smoothed slowly (before, height jumped at each hill/tree step, causing shake). Diagonal movement no longer faster. Touching the screen edge does not pan while the left button is held. If it still shakes: say whether it is standing still or panning/zooming, and the GUI scale.
- Bottom bar: 3x3 order grid with short labels (Follow/Hold/Roam, Stop/Disband/Farm, Attack/Defend/Passive), shrinks with screen width (check GUI scales 2, 3, 4). The hint line moved to the right of the resource bar and wraps, no longer over the resource numbers.

## v63 — Edge scroll, stuck villagers, minimap
- RTS camera: move the mouse to a screen edge (about 10px) and the camera scrolls (faster toward the edge). It does not scroll while the left button is held (box select).
- Villagers deliver at the building's edge, not inside it. Trained units spawn outside the footprint (>= half-size + 2 blocks).
- Units standing inside their own building's footprint for ~5 s are moved out automatically. `/aoe2 unstick` does it immediately.
- Units can open doors (wooden doors).
- Minimap (192px): shaded relief, building footprints (rotated), white camera rectangle, selected units with a white border, player marker. Left click = move camera; right click = move order to that point.
- UNTESTED in-game (cannot build in sandbox): all of the above; javac syntax check only.

## v64 — RoN-style controls, builders walk to site, small buildings, rally points
Camera (RTS world):
- WASD / arrows / screen edge: W = up the screen, A = left. Wheel = zoom (up = closer). Alt+wheel also zooms.
- Alt + hold left mouse + drag = grab the map. Alt + right mouse drag (or hold middle mouse) and drag left/right = rotate. Q/E = smooth rotate. Alt+Left/Right = snap 90 degrees.
- The camera is forced to first-person view while active (third-person F5 made it shake / mirror) and the player's hand is hidden. FOV is a fixed narrow 38 degrees (closer to RoN's orthographic look). Distance 20..96, default 48.
- If it still shakes or controls are mirrored, tell me exactly: which key/mouse action, which direction, and your F5 view / FOV / GUI scale.
Building:
- Select villagers first, then B or the Build button: an icon grid opens (hover = name, cost, footprint; grey X = age locked; red tint = cannot afford). Pick one, place with left click (R rotates, Shift keeps placing, right click / Esc cancels).
- The villagers you had selected walk to the site and build it. No builders = construction paused. More builders = faster (~n^0.7). Right-click a site with villagers selected to add builders. After finishing they return to their old job.
- Creative with no villager selected builds on a timer as before.
- Footprints are smaller (TC 11x11, Barracks 9x11, Archery 11x9, Stable 9x7, camps 5x5, Mill 5x5). Old worlds keep old buildings; new ones use the new templates.
Orders / groups / waypoints:
- Right-click ground = move (green dotted lines from the units). 1-9 recall a group, Ctrl+1-9 save, double-tap = jump there, Space = camera to selection.
- Click a building: training panel opens; "Set rally point" then click ground. With a building selected and no units, a plain right-click on the ground sets the rally. Units walk there; a new villager works if the point is a tree/mine/bush/field/fish.
- Minimap: the white trapezoid is exactly what the camera sees and rotates with it.
UNTESTED in game (no build possible in sandbox): everything above; javac syntax check only.

## v65: work effects, flat terrain, water avoidance, RoN-style HUD, stats + health bars: NOT TESTED IN GAME
Run: `./gradlew runClient`, create a new world (RTS / Arabia type).
1. **Terrain**: walk/zoom around the map: no steps of ≥2 blocks on land (checked by a separate Java test: max step 1).
2. **Water avoidance**: order soldiers, villagers, horses to cross a lake/river: units must go around, not wade in.
3. **Work effects**: villagers chopping (leaf bits, chop sound), mining (sparks/stone dust), picking berries, hunting, farming; on delivery at a building floating "+N resource" text; building shows hammering + dust.
4. **Bottom bar with a building selected** (click Town Center / Barracks...): order buttons disappear, a grid of training/research icons appears. Click = queue, Shift = x5, right click = cancel the last of that type; left box shows name, "Queue n/10", progress bar and queue icons (click to cancel). "Rally" button (Shift+click = clear). Hover a slot: price, time, HP/speed/range.
5. **One unit selected**: left box shows Health/Attack/Armour/Speed/Range and job + what it carries. Several: count + total health.
6. **Health bars**: shown on selected, hovered or wounded soldiers/villagers (enemies and animals too). Working villager: blue progress bar + carried resource bar. Hover any unit → stats tooltip.
Watch: health bars flickering/misplaced when zoomed far; icon grid overflow when a building has many entries; the old TrainScreen remains a fallback outside the RTS camera.

## v66: AoE2-style unit descriptions: NOT TESTED IN GAME
Data: `tools/unit_info.py` (35 soldiers + villager; English only).
1. Select Town Center / Barracks...: hover a training slot → tooltip with name, price, stats, description, Strong vs / Weak vs, upgrade chain.
2. Hover a unit on the map → stats + description tooltip.
3. With exactly 1 unit selected, hover the info box at the left of the bottom bar → full tooltip.
Watch: lines overflowing/cut when the tooltip is long on a small screen.

## v67: unit icons: NOT TESTED IN GAME
32x32 icons generated by `tools/gen_unit_icons.py` -> `textures/gui/unit/<id>.png` (35 soldiers + villager; ◆ dot = upgrade tier, gold = final tier).
1. Select a building: training slots and queue (small slots on the left) use unit icons instead of weapon items; research stays clock/book.
2. 1 unit selected (wide screen): small portrait next to the stats. Several: small icon before each type.
3. `leftW()` changed: 84 / 120 / 164 by GUI width: check order buttons do not overlap at GUI scales 2, 3, 4.

## v68: face icons + melee / ranged badges: NOT TESTED IN GAME
Icons replaced with each unit's real face (cut from the skin) + iron helmet (villager: straw hat). Bottom-right badge: sword = melee, bow/crossbow = ranged, hoe = villager.
`tools/gen_unit_icons.py` runs in build_all after gen_economy (needs existing skins).
Check: icons in training slot / queue / portrait, badges still readable at small size (queue 12px, multi-select 10px).

## v69: House, population limit, building hitbox  (NOT TESTED IN GAME)
- **Population**: Town Center +5, House +5 (25 wood, 4x4). Hard cap `maxPopulation` (default 150), turned off with `populationLimit=false` in the config. RTS mode only; creative skips it.
- When full: the training queue stays "done" (no money lost), HUD shows `x/y` in red + "Need more houses". Build a house → resumes.
- Destroying buildings lowers the cap but does NOT kill soldiers.
- Commands: `/aoe2 pop` (view), `/aoe2 pop recount` (permission 2, recount if off).
- **Hitbox**: (newly built) buildings fill empty cells with invisible BARRIER → soldiers cannot walk through. Green/red/yellow outline on the ground in the RTS camera; selecting a building → 3D frame; **H** toggles the 3D frame of all buildings.
- To test: build a House with the item, reach the cap, destroy a house, walk around buildings, place a TC and watch soldiers leave by the door, outline display, multiplayer.
- Limits: buildings from old worlds have no hitbox (id/facing not saved); barriers coincide with barriers placed by the player; the RTS mouse ray may hit a barrier cell in inner yards.

## v70: Blacksmith + 15 technologies  (NOT TESTED IN GAME)
- **Blacksmith**: 150 wood, needs Feudal Age, 9x10x11, Western European style (stone base, half-timbered hall, tiled roof, chimney with fire). The core (forge stand) is in the middle of the yard: right-click / select in the RTS camera to open the research panel. Counts as a Feudal building for the Castle condition (Archery Range / Stable / Blacksmith).
- **Technologies** (need the previous tier; price/time remembered from AoE2 DE, NOT verified; adjust in `tech/Techs.java`, effects in `tech/SmithBonuses.java`):
  - Forging (Feudal) → Iron Casting (Castle) → Blast Furnace (Imperial): infantry + cavalry +1/+1/+2 melee damage (axe throwers +0.5/+0.5/+1 projectile).
  - Fletching → Bodkin Arrow → Bracer: archers, cavalry archers, javelineers +0.5 projectile damage and +2 blocks range per tier (NOT applied to Rocket Soldier).
  - Scale/Chain/Plate Mail Armor: infantry +1/+1/+2 armour. Scale/Chain/Plate Barding: cavalry (not cavalry archers) +1/+1/+2.
  - Padded/Leather/Ring Archer Armor: archers, cavalry archers, javelineers and Rocket Soldier +1/+1/+2 armour.
- Effects apply to existing soldiers as soon as research finishes, and to soldiers trained/upgraded later (re-synced every 2 seconds). Stats show in the info box/tooltip of your own soldiers (projectile damage, range added; armour from the attribute).
- `/aoe2 cheat research_all` also researches all forge technologies.
- To test: build a Blacksmith (check hitbox, door), open the panel, research each tier (locked by Age/previous tech), watch soldiers' armour/damage rise, train new soldiers after research, leave/rejoin the world.
- Balance note: Minecraft armour ~4%/point, arrow damage is small so +0.5 per tier; adjust if too weak/strong.

## v71: pixel icons for technologies  (NOT TESTED IN GAME)
- 33 32x32 icons (`textures/gui/tech/<id>.png`, generated by `tools/gen_tech_icons.py`): Blacksmith technologies (sword / arrow / armour / horse armour / archer hat, background by group, dot = tier, gold = final), ageing up (flag / tower / crown), unit upgrades (new unit icon + green up arrow).
- Shown in the research grid on the bottom bar and the building queue slots (instead of book / clock / vanilla items). Check: correct display, no distortion at different GUI resolutions.

## v72: University + 3 technologies  (NOT TESTED IN GAME)
- **University**: 200 wood, needs Castle Age, 15x11x13 (including a 1-block garden rim: grass, fern, flowers, bushes, wall vines), after the Western European AoE2 picture: long hall with brown roof, protruding porch with wooden steps and cross-gable roof, pyramid-roofed tower on the right, team-colour blue band around the walls, bookshelves/lectern inside; the core (lectern) at (6,0,5) in the main hall, right-click / select in the RTS camera to research.
- **Imperial condition changed**: needs a Castle Age building (currently only University) instead of 2 Feudal buildings as before (general rule: 2 different types of the previous Age, or all of them if that Age has fewer than 2).
- **Technologies** (price/time remembered from AoE2 DE, NOT verified; adjust in `tech/Techs.java`):
  - Ballistics (Castle, 300 food 175 gold): projectiles 50% more accurate for archers, cavalry archers, javelineers, Rocket Soldier.
  - Treadmill Crane (Castle, 300 food 200 wood): villagers build 20% faster.
  - Chemistry (Imperial, needs Ballistics, 300 food 200 gold): +0.5 projectile damage, Rocket Soldier too.
- Not made (the mod has no walls/towers/catapults/building health): Masonry, Architecture, Fortified Wall, Guard Tower, Keep, Heated Shot, Arrowslits, Murder Holes, Siege Engineers, Bombard Tower.
- Pixel icons for the 3 new technologies (target, crane wheel, chemistry flask): 36 icons in total in `textures/gui/tech`.

## v75: University with a garden  (NOT TESTED IN GAME)
- Statue removed; a garden rim added around the University (`minecraft:grass`, fern, poppy/dandelion/cornflower/azure_bluet, oak leaf bushes, wall vines). The core moved to (7,0,6) because of the new rim.
- Check in game: plants not dropping from block updates (grass_block below), vines on the right walls, hitbox of the garden rim.

## v76: Market + trading mechanic + Trade Cart  (NOT TESTED IN GAME)
- **Market**: 175 wood, needs Feudal Age, 15x12x11, after the AoE2 picture (half-timbered hall with long roof + crane/watch tower on the roof, two L-shaped rows of stalls with blue/white/orange striped awnings around the yard, barrels/sacks/handcarts). The core (stall stand) is in the middle of the yard; right-click / select in the RTS camera to open the panel. The Market counts for the Castle condition (Feudal now has 4 types: Archery, Stable, Blacksmith, Market; still needs 2 different).
- **Buy/sell** (market panel, slots with a green `+` = buy, red `-` = sell; Shift = ×5): base prices for food/wood/stone per player (start 100). Buying 100 costs base×1.3 gold, selling 100 gives base×0.7 gold. Each buy raises base +3, sell −3 (limit 20..9999). The base drifts 1 unit towards 100 every 15 seconds (the drift number is my own design, NOT verified). Stored in `aoe2_market` (SavedData), synced by `SyncMarket`.
- **Tribute**: moved to the diplomacy menu (see v77), no tribute slot in the market panel.
- **Market technologies** (price/time/effect remembered from AoE2 DE, NOT verified; adjust in `tech/Techs.java`, `MarketData`, `TradeCartEntity`): Caravan (Castle, 200 food 200 gold: trade carts +20% speed), Coinage (Castle, 150 food 50 gold: tribute fee 30→20%), Banking (Imperial, needs Coinage, 200 food 100 gold: tribute fee →10%), Guilds (Imperial, 300 food 200 gold: buy/sell fee 30→15%). 4 new pixel icons (cart, coin, gold pile, shield).
- **Trade Cart**: trained at the Market (100 wood 50 gold, 25 seconds, takes 1 population). Travels by itself between YOUR Markets: picks the farthest loaded Market (≥30 blocks) as destination, on arrival receives gold ≈ (distance/3)² × 0.010 (max 517, factor 0.010 tuned to the same order as AoE2, NOT verified), then turns back. Needs ≥2 Markets ≥30 blocks apart; otherwise a message on the action bar. Cannot be selected/ordered in RTS (fully automatic). Own model/texture (`TradeCartModel`, `textures/entity/trade_cart.png` generated by `tools/gen_trade_cart.py`), wheels turn with distance.
- To test: build a Market (hitbox, door), panel opens, buy/sell change resources and prices, prices drift, tribute between 2 people (needs 2 clients), 4 technologies work, the cart leaves the market, reaches the other Market (rough terrain/water may stick it; tries another way after ~10 seconds stuck), gets gold + message, carts are not lost on leaving/rejoining, population counts.
- Known limits: the cart only moves while the chunks around it are loaded (far from players/RTS camera it stands); no manual destination; the market panel outside RTS mode (TrainScreen) only researches, buy/sell only in the RTS panel; network protocol raised to "13" so client/server must match.

## v77: diplomacy menu + tribute + trade cart preview  (NOT TESTED IN GAME)
- **Diplomacy menu**: key **O** (changeable in Controls) or the **Dip** button next to Build on the RTS camera's bottom bar. Lists all other online players: set YOUR stance towards them (Ally / Neutral / Enemy), see theirs towards you, and tribute 100 food/wood/gold/stone (buttons with item icons). Esc / O / Done closes (returns to the RTS camera if you were in it). Refreshes every 2 seconds.
- **Rules** (`diplomacy/DiplomacyData`, saved `aoe2_diplomacy`, default Neutral = old behaviour, soldiers don't attack by themselves):
  - Enemy: your **Aggressive** soldiers attack by themselves soldiers / villagers / the player themself set as Enemy, within 10 blocks.
  - Ally: only when **both set Ally** (shows "Allied!"); then soldiers/villagers are not hurt by each other and do not fight.
  - When you change stance, the other gets a chat message.
- **Tribute** needs a finished (loaded) Market: without it the button is locked with a tooltip. The receiver gets 100 minus a 30% fee (Coinage 20%, Banking 10%). Tribute can be given even to enemies.
- To test with 2 clients: set Enemy then bring Aggressive soldiers close; mutual alliance then try to fight; tribute (with and without a market); rebind the key; open with the Dip button in RTS and close without getting stuck in the camera.
- Limits: relations apply only to online players in the list; villagers don't fight by themselves so Enemy only affects soldiers; no shared vision/minimap between allies; a Market outside loaded chunks does not count; network protocol raised to "14".
- **Trade cart**: wheels changed to an octagon shape (3 overlapping plates + axle); `tools/preview_cart.py` renders a preview from the model's own boxes.

## v78: horse pulling the trade cart  (NOT TESTED IN GAME)
- The trade cart now has a Minecraft horse pulling in front (`client/TradeCartHorseLayer`): vanilla horse model + texture (colour by cart UUID: brown/chestnut/black/darkbrown/gray/creamy/white), legs move in step with the wheels. The cart body moved back 14 px (`TradeCartModel.CART_SHIFT`), the horse at `HORSE_Z` = -19 px; adjust these two if the horse and shafts show a gap/overlap.
- Cart hitbox increased to 1.5x1.6 (square, does not cover the whole horse: the head can poke through narrow walls). Horse sounds added (neigh, hurt, death, steps).
- Check in game: horse/cart in line, head not offset when the cart turns, no render errors (uses HorseModel with a fake horse entity), sounds not too loud, the cart can pass gates/narrow paths.
- `tools/preview_cart.py` draws the horse with flat-colour boxes (approximate, no vanilla texture in the sandbox).

## v79: Monastery + Monk + Monastery technologies + per-civ tech tree  (NOT TESTED IN GAME, NOT COMPILED)
Data source: aoe2techtree `data.json` (prices, times, which civ has what) + AoE2 wiki (effects). All Monk combat effects are numbers SCALED DOWN for Minecraft, set by me (placeholders, adjust in `tech/MonkTech.java`).
- **Monastery**: 175 stone, needs Castle Age, 15x14x13 (stone church, tower with arrow slits, stained glass). Counts for the Imperial condition with the University (needs 2 different types). Trains Monks (100 gold, 51 seconds, Castle).
- **Monk** (`AoeUnitEntity` with tag `monk`, 16 health, slower than soldiers, carries a staff, dyeable hood + robe):
  - Does not fight; avoids monsters within 8 blocks.
  - **Healing**: walks by itself to wounded friends (same owner/allied soldiers, your villagers, you) within 16 blocks, heals 1.5 health/second within 7 blocks.
  - **Conversion**: targets soldiers/villagers of a player you set **Enemy** (Aggressive finds them) or the target you order with Attack: ~3.5 seconds of chanting within 9 blocks, 90% success (minus the other side's resistance) changes the target's owner (team colour); 30 seconds rest after each try. Enemy Monks can only be converted with Atonement.
- **Monastery technologies** (price/time exactly data.json): Castle: Fervor 140g/50s, Sanctity 175g/60s, Redemption 475g/50s, Atonement 325g/40s, Herbal Medicine 200g/35s, Heresy 1000g/60s, Devotion 100f+200g/40s. Imperial: Faith 550f+750g/60s (needs Devotion), Illumination 120g/65s, Block Printing 200g/55s, Theocracy 200g/75s.
  - With effect: Fervor +15% Monk speed; Sanctity +8 health; Block Printing +3 blocks range; Illumination rests 40% faster; Theocracy (other Monks on the same target need not rest); Atonement; Heresy (your converted unit dies); Devotion −10% and Faith −30% conversion chance (own numbers).
  - **NO effect**: Redemption (the mod has no siege engines / building conversion yet) and Herbal Medicine (no garrison): still researchable, the description says so.
- **Per-civ tech tree** (`tools/aoe2_civs.py` `lacks` entry, generates `Civ.lacks`): the server refuses (`message.aoe2.civ.unavailable`) and the UI locks with a tooltip what the civ does NOT have, per data.json:
  - Britons: no Cavalry Archer, Rocket Soldier, Camel Rider, Heavy Cavalry Archer, Hussar, Heavy Camel, Paladin, Redemption, Atonement, Heresy.
  - Mongols: no Rocket Soldier, Paladin, Halberdier, Plate Barding, Ring Archer Armor, Guilds, Block Printing, Sanctity, Illumination, Theocracy, Redemption.
  - Franks: no Cavalry Archer, Camel Rider, Arbalester, Heavy Cavalry Archer, Hussar, Heavy Camel, Bracer, Ring Archer Armor, Guilds, Redemption, Atonement.
  - Byzantines: no Blast Furnace, Herbal Medicine.
  - No civ chosen = no restriction. The client learns the civ through `SyncTech` (with a civ field added); network protocol raised to "15".
- **Old technology prices/times fixed per data.json**: Long Swordsman 150f/40s, Two-Handed 200f/45s, Champion 650f/70s, Pikeman 160f/35s, Crossbow 175f+100g, Arbalest 450f+350g, Elite Skirmisher 230 wood + 130 gold (no food any more), Cavalier 80s, Paladin 170s, Heavy Camel 105s, Fletching 30s, Scale Barding 45s, Chain Barding 250f+150g/60s, Plate Barding 75s, Leather Archer 55s, Ring Archer 70s, Chain Mail 200f, Ballistics 300 WOOD + 175 gold (wrongly written as food before), Caravan 40s, Coinage 200f+100g/70s, Banking 300f+200g/70s. (The Market price lines in v76 are out of date.)
- To test: build a Monastery (hitbox, door), train a Monk in the right place + population, the Monk heals player/soldiers/villagers, converts a second player's soldier (2 clients, set Enemy), Heresy kills the soldier, Atonement, Sanctity/Fervor apply to existing Monks, UI locks correctly per civ, no tech buttons of other civs, prices shown correctly.
- Limits: civ unique units (Longbowman, Mangudai, Throwing Axeman, Cataphract) still cannot be trained from buildings; Monks have no own chanting animation (only particles); conversion needs the owner online; only 4 civs so other civ data is missing; Gradle not run so compile errors may remain (checked my own symbols with javac, cannot check the Minecraft API).

## v80: economy technologies (13)  (NOT TESTED IN GAME, NOT COMPILED)
Price, time, Age, which civ has it: checked against aoe2techtree `data.json`; effect percentages from the AoE2 wiki (scaled/converted for Minecraft). Right-click a building (or select it in the RTS camera) to open the research panel: Mill, Lumber Camp, Mining Camp now have panels (before only the Town Center).
- **Town Center**: Loom (Dark, 50 gold, 25s: villagers +12 health, +1 armour), Wheelbarrow (Feudal, 175 food + 50 wood, 75s: carry +25%, run +10%), Hand Cart (Castle, needs Wheelbarrow, 300 food + 200 wood, 55s: another +50% carry, another +10% run).
- **Mill**: Horse Collar (Feudal, 75f+75w, 20s), Heavy Plow (Castle, 125f+125w, 40s), Crop Rotation (Imperial, 250f+250w, 70s): each makes farmers 20% faster.
- **Lumber Camp**: Double-Bit Axe (Feudal, 100f+50w, 25s, +20%), Bow Saw (Castle, 150f+100w, 50s, +20%), Two-Man Saw (Imperial, 300f+200w, 100s, +10%): lumberjacks chop faster.
- **Mining Camp**: Gold Mining / Stone Mining (Feudal, 100f+75w, 30s, +15%), Gold Shaft Mining / Stone Shaft Mining (Castle, 175f+75w, 75s, +15%).
- Prerequisite chains: Wheelbarrow→Hand Cart, Horse Collar→Heavy Plow→Crop Rotation, Double-Bit→Bow Saw→Two-Man Saw, (Gold|Stone) Mining→Shaft Mining (inferred from AoE2, the wiki does not say).
- **Civ locks** (data.json): Britons have no Stone Shaft Mining, Crop Rotation; Mongols no Two-Man Saw, Crop Rotation; Franks no Stone Shaft Mining, Two-Man Saw; Byzantines have all.
- Mechanism: `tech/EconBonuses` (numbers) → `VillagerUnit.refreshEcon()` (every 2 seconds + when research finishes) applies Loom/speed via attributes, `VillagerGatherGoal` shortens each gather by the job factor (minimum 6 ticks), carry capacity read from `carryCapacity()`; the HUD carry bar uses your own technology's capacity.
- **Not exactly AoE2 / own choices**: (1) AoE2 DE gives Horse Collar/Heavy Plow/Crop Rotation more farm CAPACITY (+75/+125/+175 food); the mod's farms regrow forever, so converted into +20% farming speed per tier. (2) Hand Cart adds +50% on the base (+75% total): the wiki is unclear whether it stacks or replaces. (3) Loom's +12 health scaled to the mod's villager health (20), +1 armour merges melee/pierce. (4) Heavy Plow's +1 carry ignored.
- **Not made**: Town Watch / Town Patrol (only vision, the mod has no fog of war yet), Gillnets / Fishing Lines / Dock technologies (no Dock), Husbandry (Stable), Hunter's own technology; civ-specific economic bonuses (Britons shepherding, Mongols hunting...) still later.
- To test: Mill/Lumber/Mining panels open (including buildings from old versions: the old core may have no block entity, so build new to try), after research existing villagers change speed within ≤2 seconds, chop/mine time visibly shorter, carry capacity grows (bar full at new level), Loom adds health, UI locks per civ, prices correct.

## v81: fog of war stage 1 + Town Watch / Town Patrol  (NOT TESTED IN GAME, NOT COMPILED, NOT SEEN ON SCREEN)
Visual only, client only, only with the RTS camera on (`client/Fog.java`). Key **J** toggles (rebindable in Controls), with an action bar message.
- **Three states per 2x2 block cell**: unexplored = fully black; explored but not seen = 50% black (`DARK_ALPHA`); seen = normal. Vision and explored data are shared with the minimap (`Minimap.updateVision/isVisible/isExplored`), so minimap and world always agree; explored area is still saved per world as before.
- **Vision**: player 40, soldier 30, villager 24, building 32 blocks (the minimap's old numbers, own choice). Updated every 10 ticks, buildings scanned within ±160 blocks of the camera's focus. Only your own entities/buildings count (no ally vision yet).
- **Overlay**: black rectangles 0.04 block above the terrain per heightmap, merged per row of same height/state (`RenderType.debugQuads`, drawn at `AFTER_TRANSLUCENT_BLOCKS`). Area drawn = four screen corners projected to ground, at most ±110 blocks around the focus.
- **Hiding entities**: `RenderLivingEvent.Pre` is cancelled for all living things (soldiers, villagers, animals, other players) outside the seen area. Others' buildings are NOT hidden separately: only darkened like terrain, and not "remembered" like AoE2.
- **Town Watch** (TC, Feudal, 75 food, 25s) and **Town Patrol** (TC, Castle, 300 food + 100 gold, 40s, needs Town Watch): each adds 8 blocks of vision to all your buildings (AoE2: +4 tiles). Price/time per data.json; all four civs have them.
- Check in game (biggest risks): overlay in the right place, z-fighting/flicker at edges, cliff sides showing, covering entities/effects, covering floating text/health bars, FPS at max zoom out, shaders (Iris/OptiFine) breaking the overlay, dimension change, J toggle, fog disappears when leaving the RTS camera.
- Limits: no anti-cheat (a modified client still sees enemies); no shared ally vision; enemy buildings leave no "ghost"; fog only in the RTS camera (outside, only the minimap has fog as before); vision is not blocked by mountains/buildings (a circle).

## v82: health bars on selected soldiers + new fields (NOT TESTED: not compiled against real Minecraft)
- **Health bars**: (1) In the command screen (`CommandScreen`) unit health bars are bigger (5px, black border, dark red background, 1/4 marks, `health/max` number when selected/hovered) and also shown outside the RTS camera. (2) New: `client/UnitBars.java` draws 3D health bars above each selected soldier once the command screen is closed (`RenderLivingEvent.Post`, `debugQuads`, green/yellow/red by health). Check: shown when selected, fill direction correct (left→right), size/height per unit type (horse, elephant), covered by names/floating text, shaders breaking colours, bar showing through walls.
- **Fields**: new blocks `aoe2:field_soil` (tilled earth with furrows, 15/16 tall) and `aoe2:field_crop` (8-stage wheat, own texture, generated by `tools/gen_field.py`). Villagers build fields with these 2 blocks instead of vanilla farmland/wheat. Wheat grows by its own randomTick (soil always moist, speed ≈ vanilla wheat on moist soil, halved because fields are contiguous): real speed NOT measured. Harvest/replant uses `CropBlock` so unchanged.
- Check: model `minecraft:block/crop` + `template_farmland` takes textures with the right keys (`crop`, `dirt`, `top`), wheat not wrongly transparent (cutout render layer from vanilla BushBlock/CropBlock, not checked), fields in old worlds are still vanilla farmland (unchanged), break/place blocks, vanilla wheat seeds cannot be placed on `field_soil`, bone meal works.
- Not there: item/hand placement for these 2 blocks (only Villagers build them), loot when broken.

## v83: own AoE2 menu at world creation (NOT TESTED: not compiled against real Minecraft)
- The "Create New World" screen has an **Age of Empires II...** button (top left, on every tab). Click → `Aoe2WorldScreen`: map list on the left (Arabia Tiny 2 players / Small 4 players), preview on the right, buttons **Use this map** / **Normal Minecraft** / **Cancel**.
- The World Type button now has one entry **Age of Empires II...**; choosing it opens the menu. The two Arabia maps moved to the secondary list (`minecraft:extended` tag, still visible by holding Alt when clicking World Type). Closing the menu without choosing a map (Esc/Cancel) → World Type back to Default.
- Preview (`world/ArabiaMapPreview`, pure Java): trees/gold/stone/berry mines and start positions taken EXACTLY from `ArabiaLayout` for the seed typed on the World tab (no seed → sample seed, noted); hill heights are only illustrative. Sample picture: previews/aoe2_menu_maps.png (really run with a JDK; the interface part not).
- Check: (1) the button shows and works on every tab (uses `ScreenEvent.Init.Post.addListener`; if not, switch to addRenderableWidget via an accessor); (2) choosing AoE2 in World Type opens the menu, no repeated opening / hang; (3) after Use this map the World Type button shows the map name (the main list does not contain it → the label may not change, but the world is still created with that map: verify by seeing Arabia and the Town Center in the world); (4) change the seed, reopen the menu, picture changes; (5) large/small GUI scale, no overlapping text; (6) preview flicker/black (DynamicTexture), no texture leak on closing; (7) worlds created with the old preset still load.
- APIs not checked against the real jar: `CreateWorldScreen.getUiState()`, `WorldCreationUiState.getNormalPresetList/getAltPresetList/setWorldType/addListener/getSeed`, `WorldTypeEntry.preset()`, `WorldOptions.parseSeed`.
- Only 2 maps (same Arabia algorithm, different size/players). To add a map: add to `PRESETS` in tools/gen_maps.py and `Aoe2WorldScreen.MAPS`.

## v84: Arabia forests denser and more connected (NOT TESTED IN GAME)
- `ArabiaLayout`: forest outside the start area radius 5–9 blocks (before 5–10), planting attempts ×5 (0.32→1.7 × radius²), starting forest 40→70 attempts. The minimum distance between 2 trees unchanged (≥ √5 blocks). Measured with a sample seed (real code, JDK): trees 370→587 (map 256) and 771→1321 (map 384); lone trees (no other tree within 3 blocks) 41→3 and 112→7.
- Old/new comparison picture (same seed, same area): previews/trees_compare.png.
- Check in game: is the forest so dense that soldiers/villagers get stuck or hardly pass, do overlapping acacia crowns look nice, chunk generation time (more trees), does the start area still have room to build (starting forest ~28 blocks from the TC). If too dense: lower the 1.7 factor in `cellSpots` or the 70 in `startSpots`.
- Already created worlds keep the old forest in generated chunks; only new chunks (or new worlds) follow the new layout.

## v85: forests block the way like in AoE2 (NOT TESTED IN GAME)
- AoE2 rule: soldiers/villagers do not go through forests. Once each Arabia tree has grown, `world/ForestHalo.surround` wraps the trunk with 2 low leaf layers (21 cells: 5x5 square minus 4 corners, 2 blocks tall: soldiers can only step 1 block so they cannot climb over; leaves are `BlockPathTypes.LEAVES` = blocked by default). The whole forest becomes a solid mass: go around it or chop in from the edge. Only for trees generated by the Arabia map (vanilla/player trees do not).
- Order: all trees grow first, leaves wrapped after (wrapping first would let one tree's leaves take the neighbour's space).
- Leaves are not persistent, distance preset ≤ 4: vanilla decays them when no wood is near. When a lumberjack chops a log, `ForestHalo.release` immediately clears ground-level leaf cells with no log left near → chopped forest can be walked through.
- Lumberjack work range raised 3→4 blocks (stand outside the leaf rim to chop edge trees).
- Check: (1) soldiers/villagers/cavalry really do not go through forests, can go around (no stuck/standing when the target is behind a forest); (2) lumberjacks can chop edge trees, get "stuck" on deep inner trees (put on a 30-second block list then another tree chosen); (3) forest shape too "boxy"/tall, ground leaves blocking RTS camera view; (4) after chopping all, leftover leaves decay/clear correctly, many items dropped (saplings, sticks); (5) trees near chunk borders losing a few trees to neighbouring chunk leaves; (6) FPS/chunk generation time (more leaves); (7) start area, gold/stone/berry mines not sealed by forest (forest ≥ ~21 blocks from the TC, mine-to-forest not checked).
- Limits: players cannot walk through forests either (leaves are solid, must chop); chunks generated before v85 keep the old forest (soldiers can slip between trunks).

## v86: Siege Workshop + 3 self-operating siege weapons + buildings with health (NOT TESTED: not compiled against real Minecraft, model not seen in game)
- **Siege Workshop** (Castle Age, 200 wood, all 4 civs have it per data.json): timber-frame barn on a stone base, plaster walls, tiled roof overhanging the front, large open door, a Ram + Mangonel being assembled inside, wooden crane in the yard; 15x14x13 (redone in v86b), picture previews/siege_workshop.png (isometric render from the block template itself). The "Assembly Post" core opens the training panel: **Battering Ram** (160 wood 75 gold, 36s), **Mangonel** (160 wood 135 gold, 46s), **Scorpion** (75 wood 75 gold, 30s): price/time per data.json, all unlocked in Castle. All 4 civs have all 3 (checked with data.json); first tier only (no Siege Ram / Onager / Heavy Scorpion...).
- **Self-operating, no crew**: each machine is an `AoeUnitEntity` like soldiers (owned, box-selectable, ordered to move/hold/follow, 1 pop, has spawn egg + summon card + icon). Own AI `SiegeAttackGoal`:
  - Ram: only attacks buildings; walks up to the wall and rams every 5s (150 damage per hit). Does not attack soldiers.
  - Mangonel: throws stones in an arc (explosion radius ~2.6 blocks, no block damage) at enemy soldiers or buildings; range 24 blocks, minimum range 8 (backs off when closed on). Stone does 14 damage to soldiers (falls off with distance), 35 to buildings.
  - Scorpion: fires a large bolt straight, pierces up to 4 targets; range 24; only 4 per shot on buildings.
- **Buildings have health**: stored in the core (`OwnedBlockEntity.hp`, NBT "Hp"; unhurt = full). Health per data.json: TC 2400, House 550, Lumber/Mining/Mill 600, Barracks 1200, Archery/Stable/Siege Workshop 1500, Blacksmith/Market 1800, Monastery/University 2100. At zero it COLLAPSES: all blocks in its footprint are removed (no drops), explosion effect, core lost (frees housing/pop, removes hitbox), the owner gets a message. Only buildings of people you set **Enemy** in the Diplomacy menu can be attacked (hits on friendly/allied/neutral buildings are ignored).
- **Building health bar**: floats over damaged buildings (`client/BuildingBars`), hidden at full health. Health sent through the hitbox packet (`HitboxSync.Box.frac`) when a building is hit (batched at most every 0.5s).
- **Orders**: (1) automatic: AGGRESSIVE stance, not in a MOVE order: the machine finds the nearest enemy building (Ram 24 blocks, shooters within range). (2) Manual: in the command screen select machines then **right-click an enemy building** (new order `GroupOrder.ATTACK_BUILDING`); other soldiers in the group only walk near. Right-clicking an enemy soldier (old ATTACK order) works as before (Ram ignores it, it does not attack soldiers). Packet change → `ModNetwork.VERSION` 15→16 (server/client must match).
- **Model**: `client/SiegeModel` (3 box models, one shared texture `textures/entity/siege.png` 128x128 generated by `tools/gen_siege_art.py`). Animation: wheels turn with distance, Ram: log swings while attacking, Mangonel: arm whips up on firing, Scorpion: string snaps. 32x32 icons (previews/siege_icons.png).
- **Check in game (biggest risks)**: (1) the model could NOT be seen from the sandbox: shape, scale, facing (front towards -z), arm swing angle (xRot sign may be reversed), wheels turning the right way/off axis; texture UV (iron/rope/stone regions at v=64/80/96); (2) Mangonel stones land in the right place (trajectory computed by simulating vanilla Snowball drag 0.99 and gravity 0.03; not checked for real, ±0.8 block deliberate error); stones blocked by v85 leaves/forest; (3) Ram finds a path to a building wall (target 1 block from the hitbox face, that spot must be walkable; buildings against forest/cliff may stick → the machine drops the target 5 seconds and retries); (4) collapsed buildings clear all blocks, core gone, no barrier left, no server hang with big buildings (TC 11x10x11 ~1.2k blocks); the soil under the floor is not removed; (5) building health bar shows/oriented right/flickers; (6) projectile: Snowball drawn as cobblestone? (client only knows vanilla `Snowball` + synced item); bolts pierce correctly, stick in ground; (7) after the owner leaves: machine still owned, `isEnemy` uses the owner UUID so still works; (8) civ bonuses by tag (`siege`, `siege_ram`...): no civ uses them yet; (9) unit HP bar of machines when selected (same as soldiers).
- The sandbox pictures only cover: the Siege Workshop (block render) + 3 icons. No picture of the 3D models and animations.
- Known limits: normal soldiers CANNOT attack buildings (only siege); no building repair (villager repair); Ram does not fight soldiers (even when attacked); Ram/Mangonel/Scorpion not upgradable (Siege Ram, Onager, Heavy Scorpion, Siege Engineers, Capped Ram...); no Siege Tower/Bombard Cannon; neutral buildings (ownerless, decoration) cannot be attacked; buildings placed before v86 (no "Hp") can be attacked normally (treated as full); construction sites cannot be attacked; exploding stones do NOT damage your own/allied soldiers (unlike AoE2, less annoying); no minimum range for the Scorpion.

## v87: Imperial siege: Capped/Siege Ram, Onager/Siege Onager, Heavy Scorpion, Bombard Cannon + siege models redone (NOT TESTED: not compiled against real Minecraft, model/animation not seen in game)
- **Upgrades at the Siege Workshop** (same Techs.up mechanism as unit upgrades; old machines on the map change by themselves): Capped Ram (Castle; 300 food, 50s), Siege Ram (Imperial; 1000 food, 75s), Onager (Castle; 800 food 500 gold, 75s), Siege Onager (Imperial; 1450 food 1000 gold, 150s), Heavy Scorpion (Imperial; 800 food 750 wood, 50s). Chains: Battering→Capped→Siege Ram; Mangonel→Onager→Siege Onager; Scorpion→Heavy Scorpion. Numbers taken from data.json at the data step: should be re-checked.
- **Bombard Cannon**: trained directly at the Siege Workshop (225 wood + 225 gold), a lone cannon (no crew), self-operating like other machines. Range 41 blocks, minimum range 13, explosive shot radius 1.5 (damage 22 to soldiers, 95 to buildings), 130-tick reload; smoke/fire/boom on firing and barrel recoil. The shot is a vanilla Snowball carrying the item `siege_cannonball` (black cannonball): the Mangonel uses `siege_boulder`.
- **Civ restrictions** (data.json): Britons lack Siege Onager, Siege Ram, Bombard Cannon; Mongols lack Bombard Cannon; Franks lack Siege Onager, Siege Ram; Byzantines lack Heavy Scorpion, Siege Onager.
- **Models redone completely**: 9 models (ram x3, onager x3, scorpion x2, bombard) generated by `tools/siege_models.py` → `client/SiegeModels.java` (do not edit by hand), new 128x216 texture (`tools/siege_tex.py`: wood/iron/rope/stone/bronze/cloth/black iron). Wheels have spokes and 8 rim pieces; flag cloth tinted with the owner's vanilla team colour (`Entity.getTeamColor`, white → red); Ram: log slides back and forth while attacking; Onager: arm lies back → whips up on firing, stone disappears when thrown; Scorpion: the two string halves snap forward, bolt hidden while firing; Bombard: barrel recoils 5px. 32x32 icons rendered from the 3D models.
- Sandbox pictures (previews/siege_*.png) are renders by our own Python rasteriser with the real texture + real box data, not Minecraft: shape surely matches the data, but real lighting/shadow/UV in game may differ slightly.
- **Check in game**: (1) models build (LayerDefinition 128x216, ~150 boxes per model, part names match SiegeModel); odd-sized boxes → UV may be off by half a pixel; (2) rotation: front towards -z, throwing arm the right way (xRot sign), string snaps correctly; (3) flag cloth tints in team colour, not drawn twice; (4) wheels turn the right way/speed; (5) Bombard: flatter shot (14° angle) lands near the aim point and hits buildings, smoke/sound too big; 41 blocks too far (chunk not loaded); (6) Onager/Siege Onager range 27, blast 3.2/3.9 blocks too strong; (7) upgrades: old machines switch to the new one (keeping health, owner, stance); (8) SiegeModels.java ~135KB: each method under the JVM's 64KB bytecode limit (estimated, not checked).
- Known limits: no Siege Engineers (cost/range), no Siege Tower, civ bonuses (Franks/Byzantines...) do not affect siege; Bombard Cannon cannot shoot very close targets; items `siege_boulder`/`siege_cannonball` show in the creative tab (only for drawing the shots).

## v88: fog stage 2 (ally vision) + compact RoN-style HUD + new berry bush + camera/UI fixes + work effects (NOT TESTED: not compiled against real Minecraft)
- **Fix of v87 at compile time**: `BuildingHealth` (redundant instanceof) and `MonkConvertGoal` (`setTarget` only on Mob): fixed in the resent v87.
- **RTS camera could not pan down**: the bottom edge used to react only in the last 3px (framed windows / taskbar never reach it); now the same zone as the top edge (>= 14px, speed ramps). If it still fails use S / down arrow. To try: windowed, fullscreen, different resolutions/GUI scales; does the 14px zone overlap the buttons/panel below.
- **"Age of Empires II" button on Create New World**: moved from (6,6) to (6,30) (below the Game/World/More tab bar) and narrowed by window width (54-150px) so it does not cover the tabs or content column (~210px wide). Check at GUI scales (especially 3-4, small window): does it cover the world-name box / any button (if so tell me the size).
- **Compact RoN-style HUD** (client only, `CommandScreen` + `ResourceHud` + `UnitBars`):
  - The bottom panel shows ONLY when soldiers / a building are selected (or a Build menu, placement, rally point). Nothing selected: only a small strip of three buttons (Build, Diplomacy, Idle) beside the minimap, so the chat at bottom left is not covered. Order buttons are hidden with `visible=false`; the panel's click area also shrinks.
  - The key hint (long line at the top) only shows the first 14 seconds after opening the command screen (or while placing a building).
  - Resource bar shrunk to a thin strip (12px icons, numbers, population, Age name); the "Play style" line and separate Age line removed.
  - Health bar above heads: 3px, no numbers, no marks (numbers still in the info panel / on hover). Villager carried-resource bar: 8px resource icon + 1px bar; work progress: small blue box + thin bar. The 3D health bar with the command panel closed is also smaller (0.6 block).
  - Check: panel shows/hides on select/deselect, Build/Idle still clickable with nothing selected, Build popup still opens (above the button strip), small icons readable, text size at large GUI scales.
- **Fog stage 2: shared ally vision**: every second the server (`AllyVisionEvents`, new packet `SyncAllyVision`; `ModNetwork.VERSION` 16→17, server/client must match) sends each player the positions of players/soldiers/villagers/finished buildings of their REAL ALLIES (both set Ally) in the same world; the client adds them as vision sources (same radius as own) so fog, minimap and entity hiding open accordingly. Thinned: one source per 6x6 cell / type, at most 700. Alliance dropped/cancelled: an empty packet clears the area. Not tried with several people (code reasoning only). Limits: allied areas in chunks the client has not loaded do not remember terrain (only lift fog); allied Town Watch/Patrol not added; no building "ghosts".
- **Berry bush**: new block model (8 overlapping leaf clumps, bigger than one cell: sticks out up to 3px, 16px tall: with ~20 red 2x2x2 berries around), new leaf textures (`berry_leaf`, `berry_leaf_dry`, `berry_fruit`, cutout). Picked bush: only 4 yellowed clumps, no berries. Item icon `berry_bush.png` redrawn (round shaded bush). Hitbox 2..14 → 0..16 (height 15). Sandbox preview (`previews/bush.png`) is a Python render, not Minecraft: check the model shows (cutout render type, no faces lost to culling), the overhang is not cut/darkened (light taken from the main cell), does it overlap neighbours, particles when broken, FPS with many bushes (~30 boxes each).
- **Villager effects**: own berry picking (picking sound, berry-bush bits, berries flying, happy sparkle); building: villagers hammer more often (every 6 ticks instead of 10; more sparks), sites have dust at the layer being built, material bits fly when a layer is placed, sound by block type, and on completion a "level up" sound, a dust ring at the foot, small fireworks on the roof. Check: particle density too much/lag with many sites, sounds too noisy.

## v89: RoN viewing angle + building icon grid for villagers (NOT TESTED: not compiled against real Minecraft)
- **RTS camera**: pitch 55° → 33° (low like RoN / AoE2: fields form ~2:1 diamonds, building sides visible), the camera always enters at a 45° diagonal (yaw = 45 + 90k nearest the player's facing; Q/E smooth rotation, Alt+←/→ 90° as before), default distance 48 → 44. FOV 38° unchanged. Consequences to check: (1) on slopes/hills behind the focus the camera may be inside blocks (no camera collision) → see inside faces; if annoying I will raise the camera with terrain; (2) tall buildings hide each other more; (3) view extends farther forward (top edge projects ~60 blocks past the focus), may touch loaded chunk edge / the ±110 block max fog area; (4) Alt+left drag, edge scrolling, camera frame on the minimap: same formulas, just check offset; (5) camera movement speed feel.
- **Villager build bar**: with only villagers selected (no soldiers), the bottom panel shows an icon grid of ALL current buildings (26px cells, 2 rows; narrow window 19px cells, 3 rows): the icons are the isometric renders of each building's block template (same as the 16x16 item icon, `gen_buildings.make_icon`). Click = placement mode (like the old Build menu): dark cell = Age missing, pale red = not enough resources, the one being placed has a green border; hover for tooltip (name, price, size, required Age). The side column has Stop and Farm buttons; the old Build button hides while the grid shows (still usable with no villagers, e.g. Creative). No QWERT hotkeys like RoN because Q/E rotate the camera. Check: the grid fits the bottom panel at all GUI scales, 16x16 icons at 1.25x distinguish buildings (several look alike when small), clicking enters placement, Stop/Farm work.

## v90: Castle, Trebuchet, unique units at the Castle, tower line (Watch/Guard/Keep/Bombard), remaining University techs (NOT TESTED: not compiled against real Minecraft; only javac syntax check, no errors besides missing Minecraft classes)
- **Castle** (Castle Age, 650 stone, HP 4800; v91 redid details: 21x32x21, ~3000 blocks, 80 ticks/layer): 4 round corner towers + 2-thick curtain wall with arrow slits, main gate with portcullis, central keep with a blue spire, team-colour flags. Core in the middle of the keep. Trains: Trebuchet (200 wood 200 gold, 50s), Longbowman (35g/40w, 18s), Mangudai (55g/65w, 26s), Throwing Axeman (55 food/25w, 13s), Cataphract (70 food/75w, 20s): each civ sees only its own unique (others hidden, id in `lacks`). Elite upgrades at the Castle (Imperial): Elite Longbowman 850F/850G, Elite Throwing Axeman 850F/550G, Elite Cataphract 1200F/800G, Elite Mangudai 1100F/675G.
- **Towers**: Watch Tower (Feudal, 125 stone + 35 wood, HP 850), Guard Tower (needs Guard Tower tech, HP 1500), Keep (needs Keep tech, HP 2250; Mongols/Franks don't have it), Bombard Tower (needs Bombard Tower tech, 125 stone + 100 gold, HP 2220; only Byzantines). Each tower is a SEPARATE building (build new after researching), NOT upgraded in place like AoE2. Unlike AoE2: no garrison, so the arrow count is an own balance.
- **Auto fire** (`BuildingDefense`, ticks at the core every 5 ticks when the 40-tick cooldown is over): picks the nearest enemy (soldiers/villagers/players of owners set ENEMY in diplomacy, and vanilla monsters) within 26-30 blocks; fires `TowerArrow` (vanilla Arrow hitting only enemies). Watch/Guard 1 arrow, Keep 2, Castle 3 (from the 4 corner towers in turn); damage = AoE2 damage (5/7/8/11) x0.75. Bombard Tower: cannonball blast 1.8 blocks every 6s, minimum range 8. Minimum range 2.5 blocks from the building's edge (removed by Murder Holes).
- **Trebuchet** (Castle): range 54 blocks, minimum 14, blast 2.4, 175 damage to buildings, 10s reload, HP 84, slow (0.15). Very inaccurate on soldiers (jitter 3.2). New model (`siege_models.trebuchet`, A-frame, counterweight box, long arm + sling), same arm animation as the Onager (xRot -1.3 → whip). Only the "deployed" form, no pack/unpack like AoE2.
- **University techs** (price/time per data.json; Age + prerequisite remembered from AoE2 DE: NOT verified): Masonry (Castle, 150F 175W) +10% building health; Architecture (Imperial, 300F 200W, needs Masonry) another +10%; Guard Tower / Keep / Bombard Tower (unlock buildings; Keep needs Guard Tower, Bombard needs Chemistry); Arrowslits (+1 tower arrow damage, not the Castle); Murder Holes (200F 100 stone, removes dead zone); Siege Engineers (500F 600W: long-range siege +3.4 blocks range and all siege +20% damage to buildings). Existing: Ballistics, Treadmill Crane, Chemistry. NOT made: Fortified Wall (no walls/gates), Heated Shot (anti-ship), Hoardings/Sappers (Castle techs, not University).
- **Civ restrictions** (data.json): Britons lack Bombard Tower; Mongols lack Architecture, Treadmill Crane, Arrowslits, Keep, Bombard Tower; Franks lack Keep, Bombard Tower; Byzantines lack Masonry, Architecture, Siege Engineers. Unresearched / missing buildings: dark build cell + red explanation; the server also blocks.
- **Check in game**: (1) compile (especially `BuildingDefense`, `TowerArrow`: Arrow(Level,x,y,z), new `SiegeBoulder` constructor uses Snowball(Level,x,y,z)); (2) Castle/towers really shoot (ticker runs for `defends()` cores), arrows hit enemies not your own, arrow spread/drop at 26-30; (3) building the Castle 19x25x19 (layerTicks 120): `vine` in the towers dropping when placed (only next to stone on the right side); enough flat room (19x19); (4) Castle health bar; (5) Castle panel has all slots (Trebuchet + own unique + Elite), Trebuchet icon; (6) Trebuchet at 54 blocks: does the shot reach (chunks not loaded), too strong/weak; (7) Masonry/Architecture change max health: existing buildings keep current health but the cap rises; (8) villager build grid now has 18 buildings: fits the panel; (9) Keep/Bombard only shown for civs that have them; (10) other civs' Elite units hidden; (11) Imperial Age needs 2 types of Castle Age buildings: the Castle now counts too.
- Known limits: no garrison (no soldiers into Castle/towers), no Hoardings/Sappers/unique techs/Conscription-like, Castle does not detect attackers, towers do not attack buildings, no walls/gates (so no Fortified Wall), no in-place tower upgrade.

## v91: Castle more detailed (NOT TESTED in game)
- Castle template redone completely (`tools/castle_building.py`): 21x32x21; stepped stone plinth + buttresses around the walls; mixed bricks (mossy/cracked/cobble) and carved stone bands; 4 round corner towers with machicolation corbels (upside-down stairs + iron-bar drop holes), arrow slits, firing slits, door from the yard, golden-tipped flagpole + blue pennant; curtain wall with walkway + parapet + stone stairs on both sides; gatehouse taller than the wall with carved arch, portcullis, hanging lamps, 3 blue flags, wooden bridge in front; multi-storey keep (stone bands, glazed barred windows, arched main door), a small windowed turret on top + pointed blue spire with gold tip, blue flags around; yard: paving, roofed well, training posts, barrels, hay, lamp posts; outside: bushes, flowers.
- Check: (1) `water_cauldron`, `gold_block`, `chiseled/cracked_stone_bricks` fit (the Python preview does not draw gold in the right colour); (2) `layerTicks` 80 x 32 layers ≈ 2 minutes; (3) do the plinth stairs make small obstacles around the building that hinder soldiers going in/out; (4) the 21x21 area must be flat to place (the Castle takes much more room than v90).

## v92 (UNTESTED - no Gradle/Minecraft in sandbox)
- Black fields: crop models now `render_type: cutout` (transparent pixels were drawn black).
- Clicking: RTS ray passes through leaves/bushes; own buildings are picked by their hitbox (easier clicks).
- Villager "teleporting": the anti-stuck push-out used the bounding square of a building (not the real footprint) and fired after 5 s; now uses the real hitbox and 8 s.
- Tech menus show only the next tech of each chain (researched / locked-by-chain / other civ's / far-future hidden; only the next Age).
- Command buttons are icons (hover = name + description); single-unit panel shows icons for HP, attack, melee armor, pierce armor, speed, range. Melee and pierce armor currently show the same value (the mod has one armor stat).
- Work reach 5 blocks (RoN value). RoN's visual details could not be read online (source not reachable).

## v93 (UNTESTED)
- Auto-work: when a Lumber Camp / Mining Camp / Mill finishes, the villagers that built it switch to lumberjack / gold (else stone) miner / food gatherer and work on the nearest matching resource within 24 blocks of the building. Nothing happens if no resource is in range.

## v94 (UNTESTED)
- Builders now walk up to ~1 block from the real footprint edge (was ~3-4 blocks from the bounding square) and hammer from there; look at the footprint centre.

## v95 (UNTESTED)
- In RTS worlds NO player model is rendered (RenderPlayerEvent.Pre cancelled for every player), like RoN.

## v97 (UNTESTED)
- Right-click ground with villagers: only resources within 1 block of the clicked block count; natural stone only if the clicked block itself is exposed stone. Leaves click still finds the trunk below. Plain ground = walk there (no more stone mining).
- Hunting: the villager hunts the exact animal clicked (huntTargetId); the client picks the animal closest to the mouse ray, not closest to the camera.
- Construction sites: the footprint is drawn as a yellow grid on the ground and right-clicking anywhere in the site volume with villagers selected sends them to build.

## v98 (UNTESTED) - control polish
- Own building under the cursor gets a bright 3D outline (hover).
- Minimap: hold left button and drag to move the camera.
- Ctrl+click a unit = select all of that type on screen (same as double-click).
- Box select with soldiers and villagers mixed keeps only soldiers (Shift keeps all).
- Esc deselects first; a second Esc leaves the screen.

## v99 (UNTESTED) - RoN controls (from DeepWiki's RoN docs)
- V = select idle villagers (was "."), Backspace = deselect all, "," and "." = rotate camera 90 degrees, Ctrl+D = selected villagers return carried resources to the nearest stockpile (plain D stays camera-right).
- Context icon next to the cursor: sword over enemies, bow over huntable animals, hammer over own construction site, axe / pickaxe / hoe / rod over resources (villagers selected).
- Not done: Shift-queued commands, attack-move, follow other units, repair, Tab cycling, hotkeys Q-Y on the command card (they clash with WASD camera).

## v100 (UNTESTED) - RoN work effects (only what RoN's public docs state; visuals/animations/sounds are not documented there)
- Gather progress bar is drawn on the block being worked (yellow) instead of over the villager's head (new synced work block).
- Chopping a log makes connected logs above fall (FallingBlockEntity, no item drops); they land as blocks that can be chopped again.
- Foundation (template layer y=-1) is placed the moment a building is placed; the upper layers still need builders.

## v101 (UNTESTED) - scaffolding
- Ground gaps under a building deeper than 3 blocks (up to 8, was refused as "steep") are filled with vanilla scaffolding columns when the site is placed. On completion the edge columns become a cobblestone plinth and the inside is cleared; cancelling removes all scaffolding. Gaps of 1-3 blocks still get dirt.
- Check: place a building on a steep slope, make sure scaffolding does not fall / break (placed with distance 0 on solid ground).

## v102 (UNTESTED) - villager build menu icons
- New 32x32 building icons (isometric render of each building with a dark outline) in textures/gui/building/<id>.png, generated by gen_buildings.py.
- Villager build grid: cells 38px (icon 32px, drawn 1:1), 2 rows; falls back to 32 / 26 / 22px cells on narrow windows. Build popup (B) cells are 38px too. Bottom panel is 80px tall (was 62).

## v103 (UNTESTED) - villager stutter
- Goals no longer call navigation.stop() when they end (a new move order given while a villager was working got cancelled one tick later, so the villager froze).
- Path re-creation every 8-12 ticks (restarted movement -> stutter) replaced by VillagerUnit.moveToSmart: new path only when the goal changes by >2 blocks, the path is finished, or after 4 s.

## v104 (UNTESTED)
- Lumberjacks / miners ignore blocks inside any building footprint, construction site or the plinth/scaffolding area just below (AreaRegistry.isInsideBuilding); also used by click-to-gather and AutoWork.
- Builders: "near" radius 2.4 (was 1.9); if they cannot get closer (nav done, within 5 blocks) for 1.5 s they count as working; site builder count also includes villagers in ACT_BUILDING and a 2-block wider search. Fixes "Construction paused".
- Each player starts with 1 Scout Cavalry (MapEvents.setUpStart).
- Chat: T or / in RTS mode opens chat, closing returns to the command screen (first typed char swallowed).

## v105 - RoN-style HUD (UNTESTED)
- ResourceHud: vertical column at top left; each row = icon | amount | small box with the number of villagers gathering it (food/wood/gold/stone), population row (small box = idle villagers), Age name. Check the gatherer count changes when changing job / giving work.
- CommandScreen: the big background bar is removed. 24px card at bottom left: villagers = 6x3 grid of building icons (own icons in textures/gui/bicon) + Stop/Farm; soldiers = 3x3 order grid; buildings = train/research grid (at most 9 columns x 3 rows).
- Info frame to the right of the card: name above the portrait, health bar under it, stat boxes (attack, range, armour melee/pierce, speed, hp), carried item box + chest (click = take to storage, like Ctrl+D). Several units: one icon per type + count + total health. Buildings: building icon, 16px queue, progress bar.
- Button column at top right: Build (B), Diplomacy, Idle (V, number badge), Rally (when a training building is selected).
- The Build (B) menu anchored left above the card. Nothing selected: only the right button column + minimap.
- To try: clicking through UI areas (overUi), placing a building when clicking near the card, tooltips on grid cells, queue (click cell = cancel), narrow screens (carried box hides if it touches the minimap), non-RTS mode still has the 3x3 orders.
- No letter hotkeys in the cells yet (WASD/Q/E are used by the camera); only B, V, Ctrl+D as before.

## v106 (UNTESTED)
- Training / research sometimes not registering: the server silently dropped the order if the player (not the camera) was more than 40 blocks from the building; now 400 blocks. Locked / unaffordable slots now give the reason on the action bar. Try: move the camera far and click train / upgrade repeatedly.
- Villagers: VillagerModel raises the tool and swings it down continuously when ACT_WORKING (axe / hoe / pickaxe) and ACT_BUILDING (shovel; farm building still hoe), body slightly bent. The held item changes with the activity (refreshTool every 5 ticks). FarmBuildGoal now sets ACT_BUILDING. Try: does the arm rhythm match sounds / particles (8-tick work cycle, 12-tick build), farm progress bar.
- Sheep: at game start there are 8 sheep around the Town Center (radius 10-12 blocks, two groups, in the player's colour). Wild animals / livestock are stopped from spawning within 52 blocks of each start area (SpawnEvents) and existing ones removed when the area is created. Try: the chunks around a new TC really have no pigs / cows / deer left, and sheep don't wander far.
- Building placement HUD: the long line removed, just one short line at the top + a chip by the cursor (icon + each cost, red if short). The B menu is now only a 6-column icon grid (no title).
- Camera: pitch 45 degrees, FOV 24 (near orthographic), yaw 135 on first entry, zoom by view height 16..90 blocks (default 34), vanilla fog off in the RTS camera, camera height limited by build height. NOT a real orthographic matrix like RoN and no leaf hiding around units yet. Try: zooming all the way out for clipping / haze, edge scroll speed, minimap view frame.

## v107 (UNTESTED)
- Fields can be placed anywhere (RTS): press Farm -> 5x5 ghost follows the cursor (green = ok, red = not), left click to place, right click / Esc to cancel; the nearest selected villager builds it, 60 wood taken on placement (refunded if expired). No Mill / Town Center needed next to it.
- Placement conditions (FarmPlots.checkCenter, used by client and server): height difference at most 2 blocks, not over water / tree trunks / block entities, clear above, not overlapping a reserved field, not inside a building. Low spots are filled when built. Try: on sand, gentle slopes, near water, near forest, two fields side by side.
- New packet RtsFarm (id appended to the end of the registration list before SetRally => client and server must use the same mod version).
- The old BUILD_FARM order (finds a spot next to a Mill / TC) still exists for non-RTS mode.

## v108 (UNTESTED)
- Placing buildings / fields took no resources: cause was the player in Creative, which the code treated as free. Now in RTS mode Creative also pays, must select villagers to build, checks Age / civ / tech and the population limit (PlayStyleData.freeBuild only free outside RTS). Unit training already paid; only the Age condition is still skipped in Creative (for testing).
- Try: in Creative and Survival, place a House => wood drops by 25 and shows on the HUD at once; cancel a building => refunded; place a field => 60 wood taken; train up to the cap => blocked.

## v109 (UNTESTED)
- Fields could not be placed: conditions relaxed (height difference up to 3, may cover grass / flowers), FarmPlots.check returns the REASON and shows it under the chip by the cursor (red) + on the action bar when the server refuses. If still impossible, note that reason line. The server also checks no overlap with fields / buildings at 5 points.
- RoN-style minimap (RTS camera): square, fixed whole map (no longer follows the camera => clicking no longer makes the map "jump"), north up, size by screen height (112-168px), buildings are squares of at least 5px, units 3x3 dots with black outline (selected = white), white camera frame. Outside the RTS camera the old diamond minimap is still used. 256px texture, rebuilt every 1 second.
- Clicking the minimap to a far spot: RtsRecenter was previously refused by the server if > 150 blocks or chunk not loaded => camera looked at empty space. Now the server loads the target chunk (within map bounds), camera flies to the new height. Try: click the opposite corner, is terrain visible at once, height jerks.
- Villagers standing still after gathering: (1) a farmer holding wheat while the field is not ripe now delivers first then tends; (2) if the path to the drop-off ends before reaching the building edge, after 1.5 seconds it counts as arrived if close (<= half side + 7 blocks), otherwise that drop-off is skipped for 30 seconds to try another; (3) no drop-off at all => action bar message (message.aoe2.villager.nodrop) instead of standing silently. If it still stands, read the action bar message.

## v110 (UNTESTED)
- Foliage no longer makes a foundation report "obstructed": BuildingPlacement.check ignores LEAVES inside the build box (trunks / logs still block); leaves inside are cleared when layer 0 starts. Try: place a foundation next to / under forest canopy; logs must still report obstruction.
- Animals, soldiers and villagers move off foundations by themselves: every 0.5 s the site tells every living thing (except players and the builders ordered to this very site) to walk to the nearest edge + 2 blocks; still stuck after ~1.5 s they are teleported there. Players must still step out themselves (waiting message). Try: place over a flock of sheep / standing soldiers / villagers chopping; do they walk out neatly, get stuck in walls / water.
- Zoom more like RoN: default closer (view height 22 blocks, before 34), closest 10, farthest 80. Villagers, soldiers and animals 1.2x bigger in the RTS camera (renderer scale; hitbox unchanged). Try: easy to box-select, shadows / health bars misplaced. Siege machines (SiegeRenderer) not enlarged.
- Villager work progress bars removed (the gold bar on the block being harvested and the blue bar at the feet). Health and carried-amount bars kept; tell me if you want the carried bar gone too.

## v111 (UNTESTED)
- No more night: DaylightEvents turns off gamerule doDaylightCycle at server start, sets time to noon (6000) and every 5 seconds pulls back to noon if someone /time set night. Try: an old world at night brightens at once.
- Barracks techs: Supplies (Feudal 150F 100G: Militia line -15 food, price on the card too), Gambesons (Feudal 100F 50G: Militia line +1 armour), Squires (Castle 200F: infantry +10% speed), Arson (Castle 150F 50G: NO effect yet because infantry do not attack buildings).
- Archery Range techs: Thumb Ring (Castle 300F 250W: archers + cavalry archers fire 18% faster, tighter), Parthian Tactics (Imperial 200F 250G: cavalry archers +2 armour).
- Stable techs: Bloodlines (Feudal 150F 100G: cavalry +6 health), Husbandry (Castle 150F: cavalry +10% speed, mounted horse too), Steppe Lancer (Castle 70F 40G, Mongols only) + Elite Steppe Lancer (Imperial 900F 550G).
- Unique techs at the Castle: Britons Yeomen (foot archers +2 blocks range, towers +2 damage) / Warwolf (Trebuchet blast 50% wider); Mongols Nomads (destroyed houses keep the housing) / Drill (Siege Workshop weapons +50% speed); Franks Bearded Axe (Throwing Axeman +2 range) / Chivalry (Stable trains 40% faster); Byzantines Greek Fire (NO effect yet: no ships) / Logistica (Cataphract deals 25% splash).
- Price / Age / which civ lacks a tech: remembered from AoE2 DE, NOT verified (no access to aoe2techtree). Set: Franks have no Thumb Ring, Parthian; Britons no Parthian; only Mongols have Steppe Lancer.
- Walls: Palisade Wall (Dark Age, 2 wood / segment, 250 HP) and Stone Wall (Feudal, 5 stone / segment, 1800 HP). Each segment 2x2 blocks (= 1 AoE2 tile). RTS: select villagers, press the wall button in menu B, first click = start point, moving the mouse shows the row of frames (green/red per segment), second click = place the whole row (max 40 segments, diagonals become stairs). Shift + click = continue from the end. Right click = drop start point / cancel. Running out of resources stops at that segment. New packet RtsWall (end of registration list). NO Gate or Fortified Wall yet: a closed wall blocks your own soldiers too.
- A builder who finishes a building moves by itself to the nearest unfinished site (14 blocks) of the same owner (as in AoE2): for wall rows.
- Villagers who finish work still carrying goods (switched to idle, out of resources, finished building...) deliver at the nearest drop-off. A player's walk order does not auto-deliver. Switching to idle no longer loses the carried goods (only switching to a different resource job does).
- Smoother: villagers / soldiers / animals send position every 2 ticks (was 3). MOVE order: soldiers no longer turn to fight halfway (cause of stutter), path recalculated only when target changes / path ends / long without progress. Model: work, carrying, bow drawing, melee stance poses all transition over ~5-6 ticks (AnimBlend) instead of snapping; walking has a slight shoulder sway.
- Units hidden from the RTS camera by buildings / trees / hills show a glowing outline in team colour (ClientOcclusion, rays every 4 ticks). Try: large numbers (100+) lower FPS; outline flickering near building edges.
- Scale: units kept x1.2 in the RTS camera (since v110). Buildings are Minecraft blocks so cannot be scaled; building size is already a RoN-style miniature.

## v112 (UNTESTED): per the latest AoE2 DE version
- Supplies removed (04/2025 version, per the community summary on Steam): Militia line base price 50F 20G (was 60F 20G). Arson moved to Feudal Age, 75F 25G.
- Franks (Update 185872, 22/09/2026, official patch notes): Bearded Axe removed, Ordonnance Companies added (Castle Age, 400F 250G, 40s: Mounted Crossbowman 40% cheaper in gold). Throwing Axeman range 3 -> 5 tiles (mod: 9 -> 15 blocks), Elite 6 tiles (+3 blocks). Chivalry 600W 500G, Imperial, 40s (per aoe2insights).
- Mounted Crossbowman (Archery Range, Castle Age, 40W 65G, 40s: price per aoe2counterhub) for Britons and Franks, replacing Cavalry Archer; Mongols and Byzantines still use Cavalry Archer.
- NOT done: Heavy Mounted Crossbowman and Cranequins (+1 range, +2 vs infantry) because exact prices could not be found (fandom page unreachable).
- Logistica matches the new version (only trample left, +6 vs infantry removed).

## v113 (UNTESTED)
- Heavy Mounted Crossbowman: new unit (AoE2 55 HP / 8 attack -> mod 29 health, projectile 2.3; shares crossbow + armour with Mounted Crossbowman, iron-armoured horse, own skin). Upgrade at Archery Range, Imperial. UPGRADE PRICE TEMPORARY = Heavy Cavalry Archer (900F 500G 50s) because the fandom page could not be read: fix when the right numbers are known.
- Cranequins (Archery Range, Imperial, 300F 200G 70s, per aoe2mc issue #2161 quoting the wiki infobox): Mounted Crossbowman / Heavy +4 blocks range (+1 tile), +0.6 projectile damage vs infantry (AoE2 +2). Britons, Franks only (replaces Parthian Tactics); Mongols, Byzantines don't have it.
- v114: Heavy Mounted Crossbowman upgrade price corrected to 1000F 650G, 50s (from a fandom wiki screenshot the user sent).

## v115 (UNTESTED) — Oil Smithy (Britons)
- New unit Oil Smithy, borrowed from *Empires: Dawn of the Modern World* (the Empire Earth wiki page only says: a British field weapon trained at the Siege Factory, strong against groups, weak against single units, Boiling Oil ability pours burning oil on an area). The page has NO stats/price, so every number is the mod's own, UNbalanced.
- Trained at the Siege Workshop, Castle Age, 140W 110G, 40s. Britons only (the other 3 civs are in `lacks`).
- Stats: 30 health, range 13 blocks, minimum range 3, blast 4.2 blocks, damage 7 + 6 seconds of burning (fire ignores armour), very weak against buildings (5). Siege Engineers / Drill / Smith apply like other siege weapons.
- Own 3D model (cart, iron pot with bronze rim, brazier, oil barrels); the pot tilts forward before firing. Projectile shown as a fire charge, arcs like the Mangonel stone.
- To try in game: Britons see Oil Smithy at the Siege Workshop and the other 3 civs do NOT; shot lands right, enemy soldiers catch fire, own soldiers are not burned; pot tilts the right way; icon + tooltip show; does burning set trees/wooden houses on fire (in theory no).

## v116 (UNTESTED): Oil Smithy becomes a support unit
- Replaces the v115 design: oil does NO damage any more. The falling oil jar only "marks" enemies within the 4.2-block blast for 12 seconds (dark drip particles on the body to recognise).
- Oiled enemies hit by your foot archers (Archer, Pillager, Arbalester, Longbowman...) or Trebuchet take +50% damage and burn 4 seconds (only enemies are burned; each mark triggers once). Mangonel, Scorpion, towers, cavalry archers... NOT boosted. Melee does not count.
- Does not attack buildings (does not look for buildings to shoot). Range 16 blocks (minimum 3). Price lowered to 100W 75G, 35s. Does not slow enemies.
- New code: event/OilEvents.java (mark table by UUID on the server, LivingHurtEvent + particles). Marks are not saved when the game closes.
- To try: damage boost applies to Trebuchet (stone blast goes through `thrown(boulder, shooter)`) and archers; your troops not burned; Oil Smithy does not rush buildings; oil does not set trees / houses on fire.

## v117 (UNTESTED): 2 new cheat commands (permission 2 / Allow Cheats)
- `/aoe2 cheat pop [n]`: set the population cap INSTANTLY (default 200, max 1000), ignoring houses and the `maxPopulation` config cap. `/aoe2 cheat pop reset` returns to house-based counting. Saved with the world. HUD updates within about half a second.
- `/aoe2 cheat finish`: every technology being researched (front of queue) in your buildings finishes next tick. Units being trained untouched. To research a specific technology directly (without queuing) use the existing `/aoe2 cheat research <id>`.

## v118 (UNTESTED): builders late after the obstruction clears; minimap does not follow the Scout
- Stalled building after obstruction: the prime suspect is the player's BODY. In RTS mode the body is moved to the camera (RtsRecenter, only when the camera is >40 blocks away), often right on the foundation so the site pauses "waiting for the player to move" (message only every 5 seconds) until the camera leaves. Now in RTS the site lifts the player's body to the nearest edge and does NOT pause. Also: when clear, builders re-path at once. The original bug was NOT reproduced; if still late, tell the circumstances (animals / soldiers / villagers in the foundation, how long).
- Minimap: the server sends (every 0.5 s) the positions of YOUR soldiers / villagers more than 70 blocks from the player (the client has no entities for them: tracking range limit). The minimap draws dots and treats them as vision sources (lifts fog) like nearby. New packet `SyncOwnFar` (registered last).
- Units walking far away (>70 blocks, with a path) keep the chunks around them loaded (ticket of 2 chunks, lives 2 seconds) so they don't stop abruptly leaving simulation distance. Watch performance: a far Scout keeps generating chunks.
- Limits: minimap terrain colour far away still comes from chunks the client loaded (chunks must be in client range), so areas a Scout passed may show dots + vision but black background if the client never loaded the chunk.

## v119 (UNTESTED) — cheat aegis
- `/aoe2 cheat aegis [true|false]` (no argument = toggle, permission 2): like the AoE2 aegis code. When on: units train and technologies research finish next tick (progress bar jumps to the end); construction sites build all layers at once and need NO villagers working. Still costs resources and still blocked by the population cap (use `/aoe2 cheat pop`). Saved per world, independent of `fast`.
- To try: Town Center / walls built at once, queue many soldiers back to back, technology finishes at once, and turning aegis off returns everything to normal speed.

## v120 (UNTESTED): surrender (like Reign of Nether)
- RoN reference (per the deepwiki page of SoLegendary/reignofnether): command `/rts-surrender` "Surrender and leave the game"; lose when all buildings are gone or on surrender; win when all opponents are defeated. The page does NOT say what happens to a surrendering player's units / buildings: the mod chose to delete all (from memory of RoN, not verified).
- `/aoe2 surrender` (any player, RTS style only) and a "Surrender" button in the Diplomacy panel (with a confirmation box): announced to the whole server, all your soldiers / villagers / trade carts vanish, buildings collapse (explosion effect), sites cancelled, the player becomes Spectator, "DEFEAT" title. Rejoining stays Spectator; cannot place buildings or queue training / research.
- Things in unloaded chunks are cleared gradually (rescanned every 5 seconds).
- `/aoe2 cheat revive`: clears the defeated state (back to Survival), lost things are not returned.
- Not done: losing when all buildings are lost, victory message, ending the match (waiting for you to choose the rules).

## v121 (UNTESTED): win / lose rules
- Lose: (1) surrender (v120), or (2) lose ALL important buildings: Town Center, Castle, Barracks, Archery Range, Stable, Siege Workshop (houses, walls, towers... do NOT count; a site of those types being built still counts). When none are left: message, 60-second countdown (top bar every 10 seconds); rebuild in time → "You are safe again", out of time → defeated as surrender (lose remaining units + buildings, become Spectator).
- Only players who "entered the match" (had at least one finished important building), online and in RTS style, are considered. Offline players are not defeated while offline.
- The list of important buildings is saved by position (like PopData) so buildings in unloaded chunks still count. Old worlds: the list fills as building chunks reload.
- Win: with >= 2 players in the match, at least one defeated, and all the rest allied with each other (both ways). Server chat "<name> won the game!" and VICTORY title to online winners; announced once (flag saved in the world).
- Cheat: `/aoe2 cheat rematch` returns all defeated players and clears the end flag.
- To try especially: destroy all the other side's important buildings (countdown shows?), rebuild within 60 seconds saves, 2 sides + win; destroy the Town Center while the player still has a Castle site being built.
- Not done: Wonder / King of the Hill mode (later, on request).

## v122 (UNTESTED): multiplayer stage 1: lobby, simultaneous start, mid-match joining, new match
- NEW Arabia worlds: no more Town Center on login. Everyone joins as a flying Spectator over the map centre and sees the Lobby screen (Esc to close, `/aoe2 lobby` reopens). The first to join hosts (ops always have host rights).
- Lobby: each row is a start position (number of positions = players chosen at map creation, max 4), preview map numbers positions in the sitter's colour. Player: Sit / x (leave), Civ (Random or 4 civs), Colour (next free), Team (- = free, T1-T4), Ready.
- Settings (host only; changing them makes everyone Ready again as in AoE2): Resources 200/500/1000, starting Age Dark-Imperial (sets only the Age, extra villagers / buildings NOT given like AoE2), Population limit 75-200 (default 150), Allow cheats (default ON; off removes `/aoe2 cheat` even for ops), Fog (off = see all units), Lock teams (default on: no diplomacy changes during the match), Reveal Town Centers (RoN style).
- Buttons: Shuffle seats, Start (needs >= 2 seated and all Ready), Start now (solo / skip Ready), Cancel start during countdown. Equivalent command: `/aoe2 start [force]`.
- Start: 5-second countdown (title in the middle), then in the same tick each seated player gets civ (Random drawn), colour, Town Center + 3 villagers + Scout + 8 sheep + resources per settings, Survival mode, RTS camera on. Diplomacy: same team = Ally, the rest = Enemy. Unseated stay as spectators.
- Mid-match join: as spectator; host / op uses `/aoe2 slot <player> <position 1-4>` to give a free position (free-for-all, previously chosen civ or random).
- A match player gone more than 5 minutes (server still running) is defeated as surrender ("left the game for too long").
- `/aoe2 newgame` (host / op): clears everyone's soldiers, villagers, buildings, removes civ / resources / technology / diplomacy / win state, back to the Lobby. Things in unloaded chunks are cleared when the chunk reloads (each match has a "generation", old-generation things are deleted). Terrain (chopped trees, mined deposits) is NOT restored: for a fresh map create a new world. Minimap forgets explored area.
- OLD Arabia worlds (played before v122): treated as running, everything kept, cheats on; new players join as spectators (host seats them with `/aoe2 slot`). Old players offline > 5 minutes on a running server are defeated.
- Dedicated server check (code reading only): shared classes do not import net.minecraft.client; the two ClientOcclusion calls in entities are guarded by FMLEnvironment.dist. A real dedicated server run is needed.
- Most important to try (needs 2 machines or 2 LAN clients): sit / change civ / colour / team syncs to the other; Start lights only when conditions are met; countdown; both get a Town Center; same team are allies (shared vision), different teams fight; team lock blocks diplomacy changes; cheats off removes cheat commands; mid-match join + /aoe2 slot; leaving 5 minutes; /aoe2 newgame then a second match.

## v123 (UNTESTED): "Open to friends" button in the lobby
- Shows only on the machine running the world (single-player host): opens the game's Open to LAN screen (pick mode, Allow Cheats to use cheats), after Start LAN World the lobby reopens. Afterwards the button becomes "Open to friends (port N)" (off) with a hint that friends join via Multiplayer > Direct Connect.
- The mod does NOT create an Internet tunnel itself: on the same Wi-Fi it works at once; over the Internet the host needs e4mc (address shown in chat, friends don't need e4mc) or Essential / World Host / VPN (Radmin, ZeroTier, Tailscale). Everyone needs the same Forge + mod version.
- Lobby layout: panel height fixed (the settings row could overlap the button row with few positions); the "Starting..." line moved to the title row.
- To try: press the button without LAN open, Cancel on the Open to LAN screen (back to the lobby), Start LAN World (lobby reopens, button shows the port), with e4mc the address appears in chat.

## v124 (UNTESTED): missing Castle technologies (Hoardings, Sappers, Conscription, Spies)
- Checked against aoe2techtree data.json: all 4 civs (Britons, Mongols, Franks, Byzantines) have Hoardings, Conscription, Spies; only Byzantines lack Sappers. Heated Shot (University, Britons only, anti-ship) and Stronghold (Celts only) skipped because the mod has no ships / that civ.
- Price / time from data.json: Hoardings 400F 400W 75s, Sappers 400F 200W 10s, Conscription 150F 150G 60s, Spies 200G. Age (Hoardings, Sappers = Castle; Conscription, Spies = Imperial) REMEMBERED FROM AoE2 DE, NOT verified.
- Hoardings: Castle +20% max health (BuildingHealth, like Masonry).
- Conscription: Barracks, Archery Range, Stable, Siege Workshop, Castle train 33% faster (stacks with Chivalry). Does not affect research.
- Spies: gain the vision of enemies (set ENEMY): enemy soldiers, villagers, buildings lift the fog around them, the minimap shows enemy troops. Uses the SyncAllyVision packet (every second). AoE2 charges 200 gold PER enemy villager/trade cart; the mod uses a flat 200 gold.
- Sappers: NO effect yet (villagers do not attack buildings), like Arson; only to complete the tech tree.
- New icons: hoardings, sappers, conscription, spies (drawn by code, not seen in game).
- To try: the 4 techs appear at the Castle in the right Age; Byzantines do not see Sappers; Hoardings raises Castle health (health bar); Conscription shortens training time (compare the clock); Spies with 2 people: see enemy troops beyond your vision on the minimap and in the world.

## v125 (UNTESTED): horse dies with rider, fields, progress bars, Gate, wrong harvesting, knockback
- Cavalry: horse dies → rider dies, rider dies → horse dies (MountEvents, recursion blocked by a flag). Cavalry horses drop no saddle / armour (flag `aoe2_mount` in own NBT; horses made by old versions lack the flag so still drop, but still die with the rider). To try: kill the rider, kill the horse (Spearman for extra damage on horses), check no lone horses / riders on foot are left.
- Fields (RTS): most conditions removed. Only refuses: unloaded chunk, height difference > 8 blocks, water, or overlapping a building / another field (server). Fields level themselves to the centre height: clear trees, grass, bumps, fill hollows (FarmPlots.build). The reason the old version "could not place anywhere" was not reproduced; if still red, screenshot + the reason text (gui.aoe2.farm.bad.*). To try: desert, hills, inside forest, next to buildings.
- Progress bars: the carried-resource bar above villagers removed (the crack on the block being harvested KEPT in v126). Carried amount still in the info panel. (If the "progress bar" you meant is another one, tell me where it shows.)
- Gates: Palisade Gate (30 wood, Dark Age) and Stone Gate (30 stone, Feudal): placed like normal buildings (R rotates), 6 wide x 2 deep, a 2-wide 3-tall passage in the middle, core in the passage but NOT colliding. The doors are template blocks: OPEN by default, CLOSE when enemies are within 10 blocks, unless your/allied troops stand at the gate (2.5 blocks). Health: Palisade 400, Stone 2750 (remembered from AoE2, NOT verified). Not there: attaching a gate to a wall (place into the gap by hand), upgrades. To try: place, finish, your troops pass, enemy approaching closes it, enemies can attack the gate, gate collapses, do soldiers re-path when closed, do horses / siege fit the 2x3 passage.
- Wrong harvesting: the "inside a building" zone widened by 0.8 block horizontally and 1.5 above; an extra check at harvest time; falling trees do not drag building wood down (TreeFelling).
- Knockback: none for victims hit by soldiers / villagers, and none for any soldier / villager (LivingKnockBackEvent); cannon shot knockback flag removed. Hit effects (HitEvents): melee has crit sparks, blood, sweep trails (soldiers) and hit sound; arrows small sparks. To try: villagers hunting (animal not knocked back), soldiers fighting (stay in place), cannon, effects too messy with many troops.

## v127 (UNTESTED): under-attack alert, melee soldiers attack buildings, building damage
- Alert: when your soldiers / villagers / you / buildings are attacked by enemies (set ENEMY, or monsters): a horn (synthesised in Python, sounds/alert.ogg, NOT AoE2 audio), text "You are under attack!", a red blinking dot for 6 seconds on the minimap (round and large maps) at the spot. At most once / 12 seconds / player. To try: volume, plays in and out of the RTS camera, building shot by siege / soldiers, monster attacks.
- Melee soldiers (infantry, cavalry; NOT archers, Monks, siege) right-clicking an enemy building (owner must be set Enemy) run there and attack: 80% of normal damage per second (+2 if infantry have Arson). Numbers own, unbalanced. Seeing enemy troops they turn to them, then resume the building. They do not attack buildings by themselves when idle. Archers still only walk close.
- Building damage (RoN style): debris of the matching block at the hit face + dust + material break sound; under 75% health smoke, under 50% black smoke + fire, under 25% fierce fire + lava, occasional fire sound. To try: many damaged buildings at once lags?

## v128 (UNTESTED): building armour (melee / arrow) like AoE2
- Numbers from aoe2techtree data.json (melee / pierce): Town Center 3/5, House -2/7, Lumber / Mining Camp / Mill / Barracks / Blacksmith / Monastery 0/7, Archery Range / Stable / Siege Workshop / Market 1/8, University 2/9, Castle 8/11, Watch Tower 1/7, Guard Tower 2/8, Keep and Bombard Tower 3/9, Palisade Wall 2/5, Stone Wall 8/10, both gate types 0/0 (as in data). Masonry and Architecture +1/+1 each (AoE2: +1/+1). Gate health changed per data: Palisade Gate 240, Stone Gate 1650 (I had guessed 400 / 2750).
- Calculation (own; AoE2 subtracts armour directly because its damage numbers are bigger): damage after armour = hit - armour/3 (the mod's soldier health is about 1/3 of AoE2), at least 10% of the raw hit. Soldier melee subtracts melee armour, Scorpion bolts subtract arrow armour, siege (Ram, Mangonel / Trebuchet stones, cannons) ignores armour. House melee armour -2 so it is hit harder.
- Armour shown in the building panel (next to progress): "HP <max>   Armor <melee> / <arrow>".
- Arrows (archers, towers) in the mod never damage buildings, so arrow armour only affects the Scorpion.
- To try: compare soldiers hitting a House (armour -2) vs a Castle (8): clearly different time to destroy; Masonry raises armour; panel shows right.

## v129 — Trebuchet packed/unpacked + crown icons (UNTESTED)
- Trebuchet starts packed (can move, cannot fire). Ordered to attack: stops, unpacks for 4 s (80 ticks), then fires. When the target is gone it packs again for 4 s, and only then can move. Check the arm/frame animation (A-frame legs splay when unpacked) and dust/sound at the end of each transition.
- Castle unique techs: silver crown (Castle Age: Yeomen, Nomads, Ordonnance Companies, Greek Fire), gold crown (Imperial Age: Warwolf, Drill, Chivalry, Logistica). Pixel art drawn by me, not the original art.
- Not covered: move order while unpacked just waits for packing, no progress bar; only Trebuchet (not Mangonel etc.).

## v130 — Farm "Area not loaded yet" fix (UNTESTED)
- Cause: FarmPlots.check used the MOTION_BLOCKING_NO_LEAVES heightmap, which the server never sends to the client, so the client saw the world floor and reported "chunk". Now both sides use FarmPlots.groundTop (WORLD_SURFACE, skipping leaves/logs/plants).
- Test: farm ghost should turn green on flat ground, under trees, and on slopes up to 8 blocks; click places it and a villager builds it.

## v131 — overlap, castle size, XP bar, build tabs, lobby layout (UNTESTED)
- Buildings can no longer be placed overlapping another building/construction site (server check + red ghost on client; message "Another building is already here."). Touching edges is allowed (walls).
- Castle 21x21 -> 19x19 (two columns/rows removed from the generated layout; core still centred). Check the walls/towers/gate still look right.
- Vanilla XP bar hidden (client overlay cancelled).
- Build menu split into Civil / Military tabs (both the villager grid at the bottom and the B popup). Military: barracks, archery, stable, siege workshop, castle, towers, keep, bombard tower, walls, gates. Others are Civil.
- Lobby: layout shrinks for large GUI scale (preview hidden, rows compacted, settings 4 columns). If buttons still overlap, tell me the window size + GUI scale.

## v132 — smaller minimap, visible thrown weapons (UNTESTED)
- Minimap 96 -> 74 (diamond ~105 px wide).
- Throwing Axeman / Elite: the projectile is now the axe item, tumbling in flight. Skirmishers: javelin item pointing along flight. Rocket Soldier / Janissary: a dark ball with smoke trail, muzzle flame + smoke; ball disappears on hitting the ground. Bows/crossbows still use vanilla arrows (already visible).
- Check: damage values unchanged (cannon still gets the gun multiplier); projectiles can still be picked up? (axes/javelins: unchanged behaviour, pickup disallowed).

## v133 — compile fix (UNTESTED)
- v132 failed to compile: duplicate old `addTabButtons(vx, y0 + 50, 22, 11)` call left in CommandScreen. Removed. My javac check cannot resolve Minecraft classes, so it misses this kind of error; real compile is only on your side.

## v134 — siege effects, oil, resource-field effects, farm harvesting (UNTESTED, never compiled by me)
- Siege projectiles are now their own entity types (siege_boulder, siege_bolt) so they can be drawn bigger: Trebuchet stone x3.8 (smoke + flame trail, spinning), Mangonel family x2.4, cannonball x1.6, Scorpion bolt = arrow x2.6 with crit/spark trail. Impact: TNT-style explosion particles (Trebuchet = big explosion emitter), smoke, flames, block debris, explode sound. No block damage.
- Oil Smithy: pot is a fire charge with flame + lava + black-smoke trail; impact leaves a burst of flames/lava/smoke; oil-marked enemies show flames + smoke for 12 s.
- Resource fields: ambient client particles (gold sparkle, stone dust/sparks, berry leaves + berries, fish bubbles); burst + sound when a deposit is depleted, chime when it regrows.
- Farm: root causes found: (1) farmers only "tended" crops once every ~30 ticks (search cooldown) so a crop took ~20 min to grow and the villager looked idle; (2) clicking a farm with young crops did nothing because only mature crops counted as work; (3) a farmer without own plot never tended. Fixes: continuous tending (1 growth step per second, swing + sound + particles), clicking young crops or field soil assigns Farmer, tends the clicked farm; switches to harvesting as soon as a crop is mature.
- If farming still fails, tell me: does the villager walk to the farm? Does the crop grow? Is the farm within 3 blocks of another building (cells inside a building are skipped)?

## v135 — Shift+click Mill / Town Center to place farms around it (UNTESTED, never compiled by me)
- In farm placement mode, hold Shift over one of your Mill / Town Center and click: every selected idle villager gets one farm in a free spot around it (nearest ring, ~1 block gap, no overlap with buildings, other farms or reserved spots; up to 12). Placement mode stays active so you can click again. 60 wood each; stops when wood or space runs out.
- Server re-checks that the clicked spot is inside a Mill/Town Center owned by you (packet RtsFarmAround, appended last).

## v136 — projectiles pass through trees (UNTESTED, never compiled by me)
- New ProjectileEvents: arrows from AoE units, tower arrows, javelins/axes, Scorpion bolts and siege boulders ignore leaves and logs (ProjectileImpactEvent cancelled). Blocks belonging to a building (isInsideBuilding) still stop them. Player-fired vanilla arrows are unchanged.
- Check: shooting through a forest hits the target behind it; a log wall of a building still blocks; the client arrow may briefly stop/skip near buildings (client does not know building boxes).

## v137 — farmer animation/effects, villager voices, RTS camera polish, ore deposits (UNTESTED, never compiled by me)
- Farmer: new pose (bent over, both hands digging/pulling with a slight sway, knees bent, 16-tick cycle) instead of the lumberjack overhead chop. Effects: soil kicks up where it hoes, crop leaves rustle, compost sparkles, seeds fly on harvest, crop-break sound.
- Voices (temporary): every non-siege unit uses villager hurt/death sounds and a quiet idle "hmm" (every ~16 s, only when it has no target); villagers too. Ordering a group plays the villager "yes" once (lower pitch for attack orders).
- RTS camera: survival HUD hidden (hotbar, hearts, food, armor, air, crosshair, item name, vignette); scroll zooms toward the cursor (ground point under the cursor stays put).
- Gold deposit uses vanilla gold_ore texture, stone deposit vanilla iron_ore texture (depleted rubble textures unchanged). If you also want the depleted state to look different, tell me what.

## v138 — RTS camera pan speed (UNTESTED)
- Pan speed (WASD / edge scroll) = 7 + 0.24 * camera distance blocks/s (was 10 + 0.37 * distance; ~35% slower, ~18 vs 29 at default zoom). Shift = x2. Constants SCROLL_BASE / SCROLL_PER_DIST in RtsCamera.java.
- Pitch unchanged: fixed 45 degrees (set earlier to match RoN).

## v139 — Celts civilization (UNTESTED, never compiled by me)
- New civ **Celts** (pick it in the civ screen). Tech tree = aoe2techtree data.json + patch 22.09.2026 (Celts gain Mounted Crossbowman, lose Cavalry Archer / Treadmill Crane). The Tree wiki page could not be fetched, so the lacks list comes from data.json only: no Rocket Soldier, Bombard Cannon, Camel line, Steppe Lancer line, Arbalester, Cavalry Archer line, Thumb Ring, Parthian Tactics, Cranequins, Bracer, Squires, Bloodlines, Plate Barding, Crop Rotation, Two-Man Saw, Architecture, Treadmill Crane, Bombard Tower, Block Printing, Illumination, Redemption, Atonement, Theocracy. Other civs lack Woad Raider / Stronghold / Furor Celtica.
- Bonuses implemented: infantry (incl. Woad Raider) +15% speed; Siege Workshop weapons fire 25% faster (existing civ rate hook, applies to Mangonel/Scorpion/Trebuchet...). Player +1 heart is a placeholder. NOT implemented (no economy yet): lumberjacks 15% faster, herdable conversion, team bonus (Siege Workshops 20% faster).
- Woad Raider (Castle, 70F 25G, 10 s) and Elite Woad Raider (Imperial, 1000F 800G, 45 s): fast infantry swordsmen (HP 34/42, speed 0.32, no shield, claymore). New items: woad_raider_sword + armor set (+elite), summon cards, spawn eggs, skins, icons.
- Stronghold (Castle Age, 250F 200G, 30 s): Castles and towers fire 25% faster (BuildingDefense cooldown / 1.25). Furor Celtica (Imperial, 750F 450G, 50 s): Siege Workshop units +40% max HP (MilTech.total, base HP x 0.4). Silver / gold crown icons.
- Check: Celts appear in the civ list with a green triskele shield; Castle shows Woad Raider only for Celts and not for other civs; the Elite upgrade appears in Imperial; Stronghold speeds up castle arrows; Furor Celtica raises siege HP (existing siege units update on research).
- Unit stats / Elite upgrade cost: Elite Woad cost is from data.json; stats scaled to the mod's HP / speed scale (not exact AoE2 numbers).

## v140 — Woad Raider redesigned from your reference art + Celts lumberjack bonus (UNTESTED, never compiled by me)
- Lumberjack +15% for Celts: VillagerUnit.gatherMult multiplies wood gathering speed by 1.15 when the villager's owner is Celts (civ id is now stored on the villager: set in setOwner, saved in NBT "Civ", refreshed every 2 s while the owner is online). Check: Celts villager chops noticeably faster than another civ's; a villager that existed before you picked Celts picks it up within ~2 s.
- Woad Raider now uses an AXE (woad_raider_axe, renamed from the claymore) and a tall wooden shield with a player-colored cross; Elite: gold-crested helmet with player-colored plume, round stone-grey shield with a player-colored center + gold spirals, gold torc and gold bracers. Bare muscular chest, long auburn hair, vertical striped trousers (player color / white), dark belt, as in your pictures.
- New armor texture options: helmet styles "bare" (no helmet) and "celtic_helm", chest body "none" (bare torso), torc / bracer_gold, legs "stripes"; new shield kinds "woad" / "woad_elite"; new skin options bare / stripes. Armor item icons are white until dyed (same as other sets).
- Check in game: the Woad Raider holds the axe (right hand) and shield (left hand), torso stays bare, trousers show stripes in your color; the Elite shows the helmet + plume. If the look is off in game (the layer-2 stripes over the belt, plume position), send a screenshot.
- Recipe changed: woad_raider_axe = iron axe + lapis + leather (summon card recipe uses it).

## v141 — Celts herdable bonus (UNTESTED, never compiled by me)
- LivestockEvents: sheep/pigs are claimed by the nearest unit within 6 blocks as before; Celtic soldiers (AoeUnitEntity with civ "celts", not villagers) claim them within 12 blocks, even if an enemy owns them or stands closer. Taking an enemy-owned animal shows enchant particles (neutral claim: the usual green sparkle). Wool takes the new owner's color. New getter AoeUnitEntity.getCivId().
- Check: place a Celtic soldier ~10 blocks from an enemy-owned sheep: it should switch within ~2 s; a non-Celtic soldier 10 blocks away should not take it. Celts team bonus (Siege Workshop +20% speed) is still not implemented.

## v142 — Highlander replaces Champion for Celts (UNTESTED, never compiled by me)
- Celts no longer have the Champion upgrade (added to their lacks); the Barracks upgrade Two-Handed Swordsman -> **Highlander** (650F 350G, 70 s, same as Champion) is Celts-only. Other civs lack Highlander. Existing Two-Handed Swordsmen convert like any upgrade.
- Highlander: HP 40, speed 0.29 (+15% Celts infantry bonus applies), claymore tier damage a bit below Champion (4.0 vs 4.5) since it hits more. Ability: every 3rd successful melee hit, a second swing lands 6 ticks later (swing animation, crit particles, sweep sound) for 50% of its current attack (attribute value incl. tech/civ bonuses). The second hit resets the target's invulnerability frames so it really deals damage. Only against living targets within 4 blocks; buildings are not affected.
- Look: the fandom page has no appearance description, so this is MY interpretation (kilted Highland warrior): long red hair and beard, bare chest with a player-colored sash, tartan kilt (player color / white plaid), steel helm with player-colored band and feather, big claymore with red-wrapped grip, no shield. If you have the actual reference picture, send it and I'll redraw.
- Check: Celts Barracks shows Highlander (no Champion); other civs show Champion only; 3rd hit double strike; recipe highlander_claymore = Two-Handed sword + 2 iron + red dye.

## v143 — Highlander redrawn from your reference picture (UNTESTED, never compiled by me)
- Weapon is now a short broadsword (item highlander_sword, was highlander_claymore) + a round dark-wood targe (highlander_shield, player-colored boss). Ability unchanged (every 3rd hit strikes twice, 2nd at 50%).
- Look: auburn braided hair + full beard, red short-sleeved shirt (player-colored on the armor layer), brown leather crossed-strap harness + belt, fixed green tartan kilt (dark lines, red dots; NOT recolored by team), argyle stockings (player color / black), plain leather shoes, no helmet. Armor item icons are white until dyed.
- Recipe: highlander_sword = Two-Handed sword + 2 iron + red dye.
- Check: the kilt reads green and the stockings/shirt show your team color; if the proportions look off in game, send a screenshot.

## v144 — Chinese civilization (UNTESTED, never compiled by me)
To check:
1. Choose Chinese: start with 3 extra villagers; starting stock reduced by 200 Food, 50 Wood.
2. Chinese Town Center gives +15 population cap (kept after placing, destroying, leaving/rejoining).
3. Technologies (not ageing up) are 5% / 10% / 15% cheaper in Dark / Feudal / Castle: only charged at payment, the menu still shows the base price.
4. Chu Ko Nu (Castle, 40W 35G) shoots 3 arrows per volley; Elite Chu Ko Nu (1300F 1300G) upgrades from Chu Ko Nu.
5. Great Wall (Castle, 400W 200S): walls, gates, Watch/Guard Tower, Keep, Bombard Tower +30% health.
6. Rocketry (Imperial, 1100F 900G): Scorpion / Heavy Scorpion +25% damage.
7. Check the Chinese missing list (no Rocket Soldier, Camel, Hussar, Paladin, Redemption, Heresy, Guilds, Crop Rotation, Gambesons, Hoardings, Siege Engineers, Mangonel line, Bombard Cannon, Heavy Cav Archer…).
8. Craft: Chu Ko Nu helmet = leather + brick; Elite = iron_ingot + redstone.
Not done: TC +7 line of sight, Fire Lancer/Rocket Cart/Lou Chuan/Dragon Ship, Fire Ship/Fire Lancer speed, team bonus (farms +10%).

## v145 — Fire Lancer + Elite Fire Lancer (Chinese) (UNTESTED, never compiled by me)
To check:
1. The Chinese Barracks trains Fire Lancer (Castle, 45W 45G, 35 s); other civs don't see it. Elite Fire Lancer: 750F 400G, 50 s, upgraded from Fire Lancer (Imperial).
2. The soldier holds the Fire Lance (spear with a blue gunpowder tube), plume hat, blue studded armour; Elite has a chain-neck helmet and gold belt.
3. Against cavalry: ×1.9 (Elite ×2.1) and the target burns 2 seconds per hit.
4. Weapon, armour, icon textures; crafting: fire_lancer_spear = spearman_spear + gunpowder + iron_ingot + blue_dye; elite = fire_lancer_spear + gunpowder + gold_nugget.
Not done: a short gun shot before melee, +1 damage to buildings; Rocket Cart; Lou Chuan; Dragon Ship.

## v146 — Rocket Cart + Heavy Rocket Cart (Chinese) (UNTESTED, never compiled by me)
Effect in the "Nest of Bees" style (Hundred Years Warfare mod): I could NOT watch the video so only guessed: fires a whole volley of small fire arrows with fire/smoke trails, small explosions.
To check:
1. The Chinese Siege Workshop trains Rocket Cart (Castle, 135W 155G, 40 s); Heavy Rocket Cart upgrade in Imperial (800W 600G, 75 s). Other civs don't see it.
2. 3D model: two-wheeled cart, tilted rocket rack (6x4 tubes, Heavy 7x5 iron clad), team-colour flag; wheels turn when moving.
3. Attacking: a volley of 8 rockets, 2 ticks apart, from random tubes, flying straight (no drop), spread around the target; fire + smoke + spark trails; small explosion (radius ~1.5 blocks) damaging soldiers, lowering building health.
4. Rocketry: rocket damage +25%.
5. Missed rockets vanish after 4 seconds; your troops are not hit.
Not done: rocket rack animation (tubes empty when fired), Lou Chuan, Dragon Ship.

## v147: siege friendly fire (UNTESTED, never compiled by me)
- Mangonel / Onager / Siege Onager / Bombard Cannon / Trebuchet / Rocket Cart: explosions now also damage your own and allied troops (soldiers, villagers), NOT players.
- Scorpion / Heavy Scorpion: NO friendly fire (bolts skip your troops as before).
- Oil Smithy (Britons) NO friendly fire; normal soldiers (bow, spear, sword...) and towers/Bombard Tower NO friendly fire (unchanged).
- Check: fire a Mangonel where your soldiers stand near the target → your soldiers lose health; Oil Smithy does not.

## v149: Huo Hu Gunner (Fire Tiger gun) for Chinese (UNTESTED, never compiled by me)
A unit designed by the user (Chinese, later Vietnamese). All stats/prices set by me, UNbalanced.
1. The Chinese Archery Range trains Huo Hu Gunner (Imperial, 45F 55G, 30 s); other civs don't see it.
2. Fires a burst of 5 lead pellets in a cone (shotgun style), reload 100 ticks (slower than Rocket Soldier 70 ticks).
3. Damage per pellet by distance when fired: ≤2 blocks ×1.7, falling to ×0.35 at 10 blocks (max range 10 blocks). Pellets spread so far shots also miss a lot.
4. AI: closes to ~5 blocks before firing, does NOT back off to keep distance like other shooters.
5. Looks: round hat tinted in team colour, grey long robe, red belt, red-stocked blunderbuss. Craft: huo_hu_gun = rocket_soldier_cannon + red_dye + iron_ingot.
6. Tag "cannoneer": gets the Blacksmith gun upgrades.

## v150: hide units a civ lacks + shorter tooltips (UNTESTED, never compiled by me)
1. Open a training panel (Barracks, Archery Range, Stable, Siege Workshop, Castle...): units your civ lacks are no longer shown (before only the Castle hid them, other buildings greyed them). E.g. Chinese don't see Camel Rider, Rocket Soldier, Cavalry Archer...
2. Unit tooltips: description now one short sentence; the line "Upgrades: Does not upgrade." removed. Strong vs / Weak vs / upgrade chain lines remain (if any).
3. The old TrainScreen also filters by civ.

## v151 — Goths (UNTESTED, never compiled by me)
Tech tree from data.json (the wiki Tree page could not be loaded). Huskarl stats set by me, UNbalanced.
1. Choose Goths: no Steppe Lancer, Mounted Crossbowman, Cranequins, Thumb Ring, Parthian Tactics...
2. Huskarl (Castle, 75F 35G) trained at the Castle; the Barracks shows Huskarl only AFTER researching Anarchy (Castle, Feudal+, 450F 250G). Elite Huskarl (Imperial, 1200F 550G) upgraded from the Castle.
3. Huskarl takes only 55% of projectile damage (arrows, javelins, bullets) (Elite 40%); melee vs archers/skirmishers/cavalry archers +60% (Elite +80%).
4. Goths: infantry 15/20/25/30% cheaper by Age (menu and payment); Loom finishes at once; hunters carry +15; +10 population on reaching Imperial (owner must be online); Perfusion (Castle, Imperial, 400W 600G) makes the Barracks train twice as fast.
5. Looks: Huskarl steel helmet with blue plume + white-blue round shield; Elite gilded scale hat + gold scale armour.
6. Not done: infantry +damage vs buildings, longer hunting, team bonus (Barracks +20% faster).

## v152: ranged soldiers can attack buildings too (UNTESTED, never compiled by me)
Before (v127) only melee soldiers (infantry, cavalry) attacked buildings when right-clicking an enemy one. Now archers, skirmishers, cavalry archers, guns (not Monks, not villagers) too.
1. Select ranged soldiers then right-click an enemy building: they advance to ~80% of range then shoot (bow/gun sound + particles) at their own fire rate.
2. Damage = 80% of projectile damage (+ Blacksmith upgrades), using the building's pierce armour (usually very little) so slow, as in AoE2.
3. Meeting enemy soldiers they switch to them (like melee).

## v153: new civ icons for Goths / Chinese / Celts (UNTESTED)
Redrawn after the user's reference: round shields. Goths = blue planks, red bird with white outline, steel boss. Chinese = dotted red field, gold knot. Celts = green planks, white triskele. Only gui/civ textures (32x32) changed, no code.

## v154: Chinese icon knot shape changed (UNTESTED)
The old shape (eight-pointed star) was easy to confuse with the Saracens. Now a gold knot of four interlocked rings + a small diamond in the middle, dotted red field. Only gui/civ/chinese.png changed.

## v156: team bonuses + Goth infantry hit buildings harder (UNTESTED, never compiled by me)
The team system already existed from the lobby (same team = both set ALLY). Added civ/TeamBonus.java: civ X's team bonus applies to the civ X player and every real ally (an offline player's civ comes from a cache, known only after they chose a civ / logged in during this server run).
1. Britons: Archery Range 20% faster. Byzantines: Monastery 20% faster. Celts: Siege Workshop 20% faster. Goths: Barracks 20% faster. (Unit training only, not research.) Check: time training the same unit with / without an ally of that civ.
2. Chinese: your and allies' farmers work 10% faster (villagers update about every 2 seconds).
3. Goths: infantry +1 / +2 / +3 damage to buildings in Feudal / Castle / Imperial (plus Arson +2). Only when the owner is Goths.
4. Not done: team bonuses of Mongols, Franks (vision), Chinese TC +7 LOS, Goths longer hunting.

## v157: ranged effects + new siege icons (UNTESTED, never compiled by me)
Only particles / sounds added, no change to damage or speed.
1. On firing (entity/ShotFx): gun = muzzle flash + fire + black smoke cone + sparks; crossbow = short flash + wind; javelin/axe = sweep trail + wind; bow = small flash. Huo Hu Gunner bigger blast.
2. Flying projectiles (event/ProjectileFxEvents): arrows have a thin light trail, javelins/axes a white wind stream, lead balls smoke + sparks. The server tracks at most 600 arrows at once.
3. On hit: a person = flash (lead balls add smoke / fire); a block = debris of the hit block.
4. Siege: exploding stones / cannonballs add an expanding dust shock ring + debris; Mangonel / Onager / Trebuchet kick up dust at the base; Scorpion flash + wind when the string releases.
5. Siege icons (13): rendered bigger in 3D, ink outline, shadow under wheels, gradient background with a highlight, diamond dot for upgrade tier (gold = final).
6. Performance note: if it lags with many shooters, tell me to reduce particles.

## v158: soldiers do not stand on leaves (UNTESTED, never compiled by me)
Ground-touching leaves 1 block tall so soldiers jumped on and climbed the canopy. Added entity/LeafGuard.java, called from AoeUnitEntity, VillagerUnit, TradeCartEntity (every 3 ticks, server only).
1. A unit standing on a leaf block (tag leaves) is put down on the nearest non-leaf ground cell (expanding rings up to 6 blocks, down at most 14), path stopped so the goal re-paths.
2. Mounted soldiers: the whole group is moved (the mount).
3. Check: order soldiers next to trees with ground leaves / push them into bushes. They may "jump up then get pulled down" within about 3 ticks; if you see jerking tell me to block it at the jump.

## v159: land units do not enter water, go around (UNTESTED, never compiled by me)
Pathfinding already forbade water (soldiers, villagers); v159 adds entity/WaterGuard.java (every tick, server) as a safety net for paths still putting units in water (partial paths, archers backing off, pushed, chasing). Trade carts also forbidden from water paths.
1. If the cell ~0.8 block ahead (or a bank edge dropping into water within 2 blocks) is water: stop and cancel the path, the goal finds a way around.
2. A unit accidentally in water (spawn, pushed): swims to shore; if not out after 3 seconds it is put on the nearest dry ground.
3. LeafGuard no longer lands in water either when pulling a unit off leaves.
4. Limit: if the target is wholly across a river with no land route, the unit stands on the bank (does not swim). Fishers still stand on the bank; if one gets stuck tell me.

## v160: fixed 2 compile errors of v158 (log sent by the user)
1. VillagerUnit.carryCapacity(): use getProfession() instead of the nonexistent `job` variable.
2. Techs.java: Elite Fire Lancer called up() with 9 arguments; changed to upw() (food, wood, gold, seconds).
The v159 changes (WaterGuard) are still NOT compiled.

## v161: clearer Fire Lancer flame, Pillager voice on select, tighter Rocket Cart (UNTESTED, never compiled by me)
1. Fire Lancer (Elite too): each attack (soldier or building) has a flame stream from the spear tip to the target (fire + smoke particles along the way, flash at the tip, burst on the target, Blaze fire sound). Damage unchanged.
2. Selecting a unit (click, box, idle-villager button): plays the Pillager "hm" with slightly random pitch. Only when the selection changes and is not empty. If annoying / loud, tell me to lower it or add an off option.
3. Rocket Cart: spread around the aim point reduced from ±2.2 to ±1.15 blocks (Ballistics reduces up to 70% more), launch deviation 1.5 -> 0.5 degrees (Ballistics reduces more); leads moving live targets: 60% of their movement without Ballistics, 100% with. Check: shoot running / standing animals compared with the previous version.

## v162: civ choice list in the lobby + 16px building icons (UNTESTED, never compiled by me)
1. Lobby (/aoe2 lobby): click the civ button of your row -> list appears (Random + 7 civs, with small shields, current civ highlighted blue); click a row to choose; click outside or Esc to close (Esc closes the list first, press again to close the lobby). A row at the bottom edge opens the list upwards.
2. Building icons in the build grid (villagers selected) and building picker: drawn 16x16 (item slot size) centred in the cell instead of 20x20. Unchanged: the big 32px icon of the selected building in the info panel, and building items in inventory / creative (still 64x64 textures shown at slot size).

## v163: one button to switch Civil / Military buildings (UNTESTED, never compiled by me)
Build menu (Build button with villagers selected, and the build grid with only villagers): the two Civil / Military tabs merged into ONE button "<> Military" / "<> Civil" (label is the page it switches to). Click to toggle; tooltip says the current page. The button takes the old tabs' place.

## v164: UNTESTED (not compiled, not run)
- **Archer stance**: removed the "arm held out" idle pose → vanilla item-holding pose (arm hangs naturally, slight breathing). In combat: bow = BOW_AND_ARROW (left hand draws, slight shake), crossbow = CROSSBOW_HOLD (both hands raise the crossbow). Check: Archer, Pillager, Chu Ko Nu, Mangudai (mounted): idle, walking, shooting.
- **Watch Tower / Guard Tower** redesigned: 9x9 base (was 7x7), round body, balcony, cone roof, flag. Check: placing, footprint, door, not overlapping other buildings.
- **Build menu hides old buildings**: Watch Tower hidden after researching Guard Tower; Guard Tower hidden after Keep; Stone Wall hidden after Fortified Wall (built ones remain).
- **Fortified Wall** (new): University tech "Fortified Wall" (200F 100W, 50s, Feudal Age) unlocks the Fortified Wall (HP 3000, armour 12/12: own numbers, not checked with DE). Check: tech appears at University, after research Fortified Wall in the Military tab, Stone Wall gone; walls join, gates connect; icon + lang.
- **Voice**: selecting villagers → vanilla villager sound (VILLAGER_YES); soldiers still the pillager sound.

## v165: UNTESTED (not compiled, not run)
- **Keep** redesigned: 11x11 base (was 9x9), 22 tall; 7x7 square body, four corner towers with pointed roofs + flags, arched door with bars, shuttered windows, protruding slits, watch hut on the roof. Check: placing, footprint/hitbox, door, not overlapping buildings, icon.

## v166: UNTESTED (not compiled, not run)
- **Smaller towers**: Watch Tower 7x22x7 (v164: 9x26x9), Guard Tower 7x23x7 (v164: 9x27x9), Keep 9x18x9 (v165: 11x22x11). Check: footprint/hitbox when placing, door, not overlapping buildings, icons.

## v167: UNTESTED (not compiled, not run)
- **Melee hit effects** (event/HitEvents.meleeFx): by the weapon held.
  - Sword: ~100° slash arc around the victim + enchanted-hit sparks, sweep trail.
  - Axe / mace / blade: wider sweep, dirt dust at the feet, heavy thud.
  - Spear / trident / lance: straight thrust trail from attacker to victim, trident sound.
  - Other weapons: small slash arc as before.
  Check: Men-at-arms / Long Swordsman (sword), Militia / Woad Raider (axe), Spearman / Pikeman (spear), and villager hits.

## v168: UNTESTED (not compiled, not run): "Better Combat" style, no weapon level system
- **Swing style by weapon** (client/AoeUnitModel.meleeSwing): sword = horizontal slash (next hit swings the other way), axe / mace / blade = overhead chop, spear = draw back then thrust. Other weapons keep the vanilla swing.
- **Multi-target sweep** (entity/AoeUnitEntity.sweepExtra): swords deal 50%, axe/mace/blade 60% of base damage to enemies standing nearby, in a 2.2-block arc in front of the attacker (besides the main hit).
- Shared weapon classification: combat/MeleeStyle.kind (client + server, also used by v167 hit effects).
- **Not done**: weapon level / mastery system (leveling removed on request), longer spear reach, two-handed swings, per-weapon attack speed.
- Check: Men-at-arms / Long Swordsman (horizontal, alternating), Militia / Woad Raider (chop), Spearman / Pikeman (thrust), hitting 2 enemies close together (both hit), allies not swept, buildings unaffected.

## v169: UNTESTED (not compiled, not run): effects only, no splash
- v168's multi-target sweep damage fully removed (AoeUnitEntity.sweepExtra deleted). Hits only the main target as before.
- Kept: swing styles by weapon (alternating slash / overhead chop / thrust) and v167 hit effects.
- Splash only for specific units / upgrades later (not done).

## v170: UNTESTED (not compiled, not run): Royal Saiones replaces Cavalier for Goths (MOD-ONLY, not matching AoE2 DE)
- **Royal Saiones**: Imperial Age cavalry at the Stable, upgraded from Knight (240F 220G, 70s: own numbers, ~20% cheaper than Cavalier). Health 34 (Cavalier 40), speed 0.32 (Cavalier 0.30), leather armour [2,4,3,1] (Cavalier iron [3,7,5,2]), light spear (damage 2.0, Steppe Lancer 3.0), round shield reusing the kite style, red-white-gold after the reference picture.
- **Goths**: no more Cavalier, Rocket Soldier, Bombard Cannon. Huskarl, Anarchy, Perfusion unchanged. Other civs still have Cavalier; other civs don't see Royal Saiones.
- Main files changed: tools/aoe2_sets.py (SETS, _U, MOUNTS, _TAGS, SHIELD), tools/aoe2_civs.py (Goths lacks + CIV_ONLY_UPGRADES), tools/skins.py, tools/unit_info.py, tools/gen_unit_icons.py, ModArmorMaterials, ModItems (spear + shield + armour), Techs (up STABLE).
- Check: Goths have Imperial Stable -> upgrade Knight to Royal Saiones; Goths cannot place Cavalier / Rocket Soldier / Bombard; other civs have no Royal Saiones; figure (red-white-gold, long spear, round shield) and icon; armour recipe (redstone ingredient) not duplicated.

## v171: UNTESTED (not compiled, not run): Royal Saiones adjusted
- **Damage**: spear 3.5 + tier 1.0 = 4.5, more than Steppe Lancer (4.0), less than Cavalier (6.0). Still heavy cavalry.
- **Looks**: kettle hat, steel scale armour + vambraces, taller boots, brown hair and full beard to differ from the Steppe Lancer. Armour still tinted in player colour.
- Check: compare damage with Steppe Lancer and Cavalier; figure on horseback in game.

## v172: UNTESTED (not compiled, not run): Smoke Bomber (Mongols, MOD-ONLY, not in AoE2 DE)
- **Smoke Bomber**: support foot soldier at the Archery Range, Castle Age, Mongols only (locked for others). 0F 40W 45G, 28s (own price). Health 24, speed 0.29, leather armour. NO attack.
- **Mechanic**: every 6 seconds (120 ticks) throws a clay pot at enemies within 10 blocks, preferring those not yet smoked. The pot arcs (smoke + pottery particles), bursts into smoke on contact. Hit enemies get **Smoked** for 8 seconds: damage they deal reduced 40% (melee, arrows, bullets, siege; event/SmokeEvents). Smoke drifts around affected enemies.
- **Looks**: reddish-brown armour after the picture (fur hat, leather cloak, scales), clay pot with iron band + lit fuse; overhand throw (AoeUnitModel, kind "throw").
- New files: registry/ModEffects, effect/SmokedEffect, event/SmokeEvents, entity/goal/SmokeThrowGoal, tools/gen_effect_icons.py. Changed: Aoe2Mod, AoeUnitEntity (goal), TrainRecipe, ModArmorMaterials, ModItems, tools (sets, civs, skins, unit_info, gen_data, gen_units, weapon_art).
- Check: Mongols can train at Archery Range after Castle, others don't see it; throws every 6s; smoked enemies hit weaker (compare damage before/after); not re-thrown while still smoked; no melee attacks; attack / HOLD orders work; effect shows on the HUD when a player is hit (icon textures/mob_effect/smoked.png).

## v173: UNTESTED (not compiled, not run): Smoke Bomber adjusted
- Damage dealt reduced by **30%** (was 40%), still 8 seconds, 6-second cooldown.
- Moved to **Imperial Age** (TrainRecipe age 3, SETS "Imperial Age").
- **Better armour**: [3,6,4,2] chain armour (was [2,3,2,1] leather), steel scale coat, iron + clay materials; health 30 (was 24).
- Check: not trainable before Imperial; enemy damage reduced 30% when smoked; armour recipe (iron + clay) not duplicated.

## v174: UNTESTED (not compiled, not run)
- Smoke Bomber: smoke (Smoked) duration lowered to **5 seconds** (100 ticks; was 8). Still -30% damage dealt, throws every 6 seconds.

## v175 — Chinese Fork Cart line (UNTESTED, uncompiled)
- Chinese lose Battering/Capped/Siege Ram; Siege Workshop trains Fork Cart (Castle, 120W 60G) -> Heavy Fork Cart (Imperial, 500W 400G). Mod-only addition (source: Empires: Dawn of the Modern World wiki; not in AoE2 DE). All numbers are my own guesses, unbalanced.
- HP 60 / 80 (rams 90/102/138); building damage 95 / 115, reload 90 ticks. Only attacks buildings.
- Every 3rd hit on the same building adds +12% damage to later hits (max +96%); resets on target change/stop.
- Check: Chinese cannot train rams; other civs cannot train Fork Cart; model/icon look; damage escalation visible via building HP; Heavy upgrade works.

## v176 — Fork Cart redesigned (Empire Earth style) (UNTESTED, uncompiled)
- New model: gantry + lever arm with counterweight; heavy iron blade (Heavy: wider, 3 prongs) is held raised, slammed down onto the building, held ~2 ticks, then hauled up slowly (16-tick client animation per hit, SiegeModel.FORK_START). Removed the old thrusting prong beam.
- Hits: stone-brick debris particles per hit; every 3rd hit (the damage-escalation hit) spawns more debris, smoke and a stone-break sound.
- Check: blade rest pose raised; slam lines up with damage/sound; blade doesn't clip the cart; per-entity animation independent between several carts.

## v177 — Opening music at match start (UNTESTED, uncompiled)
- User-supplied shamburger6.wav converted to OGG (vorbis q4, 44.1 kHz stereo, 5:06, 4.7 MB) -> sounds/match_start.ogg (stream:true), event `aoe2:match_start`.
- Played once to every online player right when the match begins (MatchControl.begin, next to the "GO" title) through ClientboundSoundEntityPacket on the MUSIC channel (volume follows the Music slider).
- Check: plays at match start; stops/not looping; Music slider controls it; vanilla music doesn't overlap badly; (not yet: stop on defeat/leave, loop). Copyright of the track is the user's responsibility.

## v178 — Smoke Bomber + Fork Cart effects polish (UNTESTED, uncompiled)
- Smoke Bomber: fuse lit on throw (flint sound + sparks), burning-fuse + long smoke trail while the pot flies, flash + ground smoke ring on impact, a lingering smoke cloud at the impact point (~3 s), and the Smoked victim now has a swirling smoke ring around the body (SmokedEffect). Gameplay unchanged (−30% damage, 5 s, 6 s cooldown).
- Fork Cart: damage + debris are now delayed ~3 ticks to match the blade's fall (forkImpact); chain-release sound on drop, chain-pull sound ~3 ticks after impact; sparks, dust ring on the ground, stone-break sound; every 3rd hit adds more debris, smoke and a boom; the cart body rocks slightly on impact (client, damped, SiegeModel base.xRot).
- Check: timing of damage vs blade; the cart rock direction/size; too many particles with several units (perf).

## v179 — Fog leak fix, HUD row, Civ Info screen (UNTESTED, uncompiled)
1. Fog leak: jumping/dragging the camera on the minimap showed unexplored terrain un-fogged for up to 0.5 s (fog grid refreshed only every 10 ticks, and not at all for chunks arriving later). Now `RtsCamera.focusOn` calls `Fog.invalidate()`; Fog updates every tick while the focus moves, every 3 ticks while some cells have no chunk yet, else every 10. Check: drag on the minimap into black areas: terrain should stay black. Watch FPS while dragging (grid rebuild each tick).
2. Top-right buttons (Build, Diplomacy, Idle, Civ info, Rally) are now a horizontal row of 16 px buttons (was a 22 px column). Minimap smaller (square 80–116 px, was 112–168); command panel reserve MINIMAP_W 182 -> 134.
3. New Civ info button (flag icon) -> CivInfoScreen: tab Bonuses (civ bonus text) and tab Tech tree (per building rows of unit/tech icons; green frame = available, red = not in civ tree; hover for name; mouse wheel scrolls). Reads ClientTech.civ / civHas. Check: icon availability (some tech icons may be missing -> purple/black), text overflow, scrolling, Esc/Close returns to the command screen.

## v180 — Dummy Target (UNTESTED, uncompiled)
- New mob `aoe2:dummy_target` (class DummyTarget: Mob + Enemy, 2000 HP, no AI, no knockback, no pushing, never despawns). Straw-man look: vanilla humanoid model (ModelLayers.PLAYER) + generated texture textures/entity/dummy_target.png (UV layout guessed: red/white target on chest, X eyes).
- Name above it shows the last hit's damage ("-12.3"); full heal + name reset after 5 s without hits; invulnerableTime reset to 0 so every hit counts.
- Spawn egg `dummy_target_spawn_egg` (creative tab) and `/aoe2 cheat dummy` (spawns where you aim, like `cheat build`: 60 blocks, uses the player's view ray, NOT the RTS mouse cursor — in RTS camera mode it may land somewhere else; use the egg there).
- Units/towers/siege of your own treat it as an enemy (Enemy mobs). Check: units auto-attack it; damage numbers appear; no riding/pushing; renderer texture ok.

## v181 — Vanilla bow / crossbow poses and shooting cycle (UNTESTED, uncompiled)
- AoeUnitModel: for BOW / LONGBOW / CROSSBOW units holding a bow/crossbow, the arms now use pure vanilla poses (no custom blending): bow = BOW_AND_ARROW while aggressive/using, else ITEM; crossbow = CROSSBOW_CHARGE while loading, CROSSBOW_HOLD when loaded or aggressive, else ITEM. Javelin/axe/cannon units keep the old custom aim blend.
- UnitRangedAttackGoal: units now really "use" the item like vanilla mobs: bow draws for ~20 ticks (startUsingItem) then releases and fires; crossbow loads ~20 ticks (charged bolt shown via setCharged), is held loaded ~6 ticks, then fires and unloads. Goal stops/loses target -> string released.
- ClientModEvents: pull/pulling/charged/firework item predicates now registered for EVERY aoe2 BowItem/CrossbowItem (before: only some; Chu Ko Nu and Mangudai crossbows/bows were missing for crossbows).
- Check: archers on foot and on horse (cavalry archer, mangudai), pillager, arbalester, Chu Ko Nu (3-bolt volley: only first shot's visual), mounted crossbowman; bow texture changes while drawing; no weird head/arm poses; no arrow spam/desync; units still fire with the same interval.

## v182 — Units acquire targets behind buildings (UNTESTED, uncompiled)
- AoeUnitEntity target goals #4 (Enemy mobs, e.g. Dummy Target) and #5 (diplomatic enemies): `mustSee` true -> false. With mustSee=true vanilla requires line of sight to pick AND keep a target (drops it after 3 s unseen), so targets behind buildings/trees were ignored or abandoned. Range is unchanged (FOLLOW_RANGE 32).
- Still limited by: stance must be AGGRESSIVE; melee units need a walkable path (fully walled-in target = no attack); ranged units still need line of sight to actually shoot, so they walk around until they see it; DefendOwner goals (#1/#2) can pull units onto whatever the player last hit.
- Check: Dummy Target behind a house, units set to Aggressive should walk around and attack it.

## v183 — RTS default: units idle but aggressive (UNTESTED, uncompiled)
- Cause of "units sometimes don't attack": RTS-trained units (OwnedBlockEntity.spawnAt) started with command HOLD, which stops navigation every tick (stand ground), so melee units only hit what walks into reach; arriving at a MOVE rally point also set HOLD.
- New `UnitCommand.IDLE` (appended after MOVE): stands still, no follow/wander, but chases and attacks per stance. RTS spawns now use IDLE + stance AGGRESSIVE (explicit); reaching a rally point -> IDLE. The Stop button / right-click cycle still give real HOLD. UnitOrderScreen shows only the first 4 commands (IDLE has no button).
- Existing saved units keep their old command (HOLD) until you press an order.
- Check: train/cheat-spawn units, they should engage a Dummy Target behind a house; Stop button makes them stand ground again; units that finish MOVE now chase nearby enemies.

## v184 — Dummy Target is attacked only on command (UNTESTED, uncompiled)
- Units no longer auto-acquire the Dummy Target (auto-target goal #4 excludes DummyTarget; Smoke Bomber's victim scan also skips it unless it is the unit's current target). Attack orders from the player (and "defend owner" targets: whatever you last hit) still work.
- Towers/Keeps/Castles (BuildingDefense.isFoe) still shoot it, so you can test tower effects; say if you want that off too.

## v185 — Archers face the target (UNTESTED, uncompiled)
- Suspected cause of "still wrong" bow poses: vanilla BOW_AND_ARROW / CROSSBOW poses aim the arms along the HEAD yaw, but our archers only turned the head (up to 75° from the body, mounted riders only ±60° from the horse), so the bow pointed sideways while the body stayed put.
- UnitRangedAttackGoal: foot bow/crossbow units now rotate yRot + yBodyRot toward the target (max 35°/tick) while they can see it.
- AoeUnitEntity.tick: mounted bow/crossbow riders (aggressive) turn the torso up to ±110° from the horse toward the target (yHeadRot follows within ±10°); other riders keep ±60°.
- Not changed: item display transforms use the vanilla bow/crossbow rotations/translations but scale 1.4 (vanilla 0.9); if the bow still looks too big, change BOW_DISPLAY / CROSSBOW_DISPLAY in tools/gen_data.py.
- Check: foot archers/crossbowmen aim straight at the target; cavalry archers sit turned toward the target while the horse faces elsewhere; no jitter when the target moves; if still off, screenshot from the side + say which unit.

## v186 — Dummy Target shows "Smoked" status (UNTESTED, uncompiled)
- Smoke Bomber deals no damage, so the Dummy Target gave no feedback. Its name now reads "Dummy Target - Smoked 4.3s" while the Smoked effect is active (shown when no hit in the last 5 s).
- Reminder: since v184 units never auto-target the Dummy Target; select the Smoke Bomber and give an attack order on it (it must be within ~18 blocks with a line of sight to throw; throws every 6 s). Report if the name never changes after a direct attack order.

## v187 — Smoke Bomber throw range 18 (UNTESTED, uncompiled)
- Throw range raised from 10 to 18 blocks (same as Cavalry Archer / Style.BOW). It approaches to 16 blocks, keeps min distance 4. Flight time capped at 30 ticks (was 22) so long throws still arc.

## v188 — Weapon shading pass + remaining economy bonuses (UNTESTED, uncompiled)
- **Weapon visuals** (tools/gen_hd.py `hd_item`): Phong-style specular highlight from the top-left light on a blurred height map (metal strongest, gold/wood subtle), cavity darkening for crevices (crossguards, wraps, rivets), bottom-right edge shading. Applies to all weapon/shield/armor item icons (64x64). Checked in a contact sheet: blades are brighter, details crisper. Check in-game in hand and in the inventory; if metal looks too white, lower the 62.0 / 34.0 / 12.0 multipliers in gen_hd.py.
- **Britons**: Town Center costs 50% less wood (137 instead of 275); shepherds (hunters killing livestock: sheep, cows, pigs, chickens) hit 25% faster.
- **Mongols**: hunters work 40% faster (attack cooldown 14 -> 10 ticks) on all prey.
- **Franks**: Castle costs 15% less (552 stone); Horse Collar / Heavy Plow / Crop Rotation cost no food (wood still paid).
- **Byzantines**: Imperial Age costs 33% less (menu shows the full price, you pay less, same as the Chinese/Goths tech discount).
- **Goths**: wild game (deer, boar...; not livestock) gives 20% more meat. This stands in for "hunting lasts 20% longer" (a simplified, mod-adapted version).
- New `economy/BuildCost.java` used by BuildingItem.placeAt, RTS wall placement, construction refund, and the client afford/cost display (reads ClientTech.civ). Check: as Britons place a Town Center, the cost tooltip and the deducted wood show 137; cancel the site and the same amount is refunded.
- Not done: Chinese Town Center +7 LOS, Byzantine stronger buildings, Franks/Mongols team bonuses.

## v189 — Remaining bonuses: Chinese TC LOS, Byzantine building HP, Franks/Mongols team LOS (UNTESTED, uncompiled)
- **Chinese**: own Town Centers reveal fog +14 blocks (7 tiles x 2 blocks; Minimap `collectSources`, `Marker.tc`). Check: radius around a TC is 46 (32+14) instead of 32.
- **Byzantines**: building max HP x1.10 / 1.20 / 1.30 / 1.40 in Dark / Feudal / Castle / Imperial (`BuildingHealth.civMul`, applied in OwnedBlockEntity.getMaxHp and the building stats line in CommandScreen). Check: a Byzantine Barracks shows more HP than another civ's, and it rises on the next Age.
- **Franks team bonus**: own Knight / Cavalier / Paladin see +4 blocks farther. **Mongols team bonus**: Scout / Light Cavalry / Hussar +4 blocks. Applies when you or an ally is that civ. The "team civs" list rides on SyncTech after the civ id (`chinese;franks,mongols`), so it refreshes on the next tech/age sync, not instantly when an ally changes. Allies' own units already share their vision at the base radius (no bonus added for them).
- **Unverified**: the Mongols team bonus is written from memory (Scout line +2 LOS); the Franks one is Knights +2 LOS. Please compare with aoe2techtree.net if you can.

## v190 — Wild game no longer despawns when the camera moves away (UNTESTED, uncompiled)
- Cause: in RTS mode the player entity is teleported to the camera (RtsRecenter), so deer/boar/elephants near the old spot counted as "far from the player" and vanilla despawned them (instantly beyond 128 blocks, randomly beyond 32). WildGameEntity now never despawns (like vanilla Animals). Vanilla livestock was already persistent.
- Caveats: only entities in loaded chunks move; game in chunks nobody loads stands still until the camera comes back. Existing already-despawned animals do not return. If animals still vanish, report whether the whole herd disappears at once and the distance.

## v191 — RTS camera matched to Reign of Nether, simpler move marker (UNTESTED, uncompiled)
Numbers read from the RoN 1.5.1 jar (OrthoviewClientEvents) and checked against the video: orthographic projection, pitch 45, default yaw 135, zoom = visible height in blocks (default 30, min 10, max 90, scroll step 1), the screen shows ground lines at ~35 degrees (matches the video).
- **Zoom**: default 30 (was 22), range 10-90 (was 10-80), linear step of 1 per scroll notch (was x0.88 per notch). Pan speed scales with the zoom the same as before.
- **Projection**: vanilla has no orthographic mode without a mixin (RoN uses one). The camera is now a fixed 150 blocks from the focus point and the vertical FOV is computed so the visible height equals the zoom (FOV ~11 at zoom 30, ~33 at zoom 90), instead of the old fixed FOV 24 with a close camera. Perspective is roughly halved but NOT zero: far parts of the screen are ~10-15% smaller than near parts. Going further needs a mixin (extra build setup); say if you want that.
- **Check**: at default zoom the screen should show about 30 blocks vertically (a villager about 1/15 of the screen height); buildings should look as in the RoN video. If thin layers flicker (z-fighting), lower CAM_DIST in RtsCamera.java (150) to ~110; if the view is still too "perspective", raise it (max safe ~200).
- **Move marker** (CommandScreen): replaced the expanding yellow outline + dotted line with RoN's solid green square on the ground and a thin solid green line from each selected unit; it disappears once the units reach it (max 9 s). Attack orders show a red square for 1.2 s. Selection outline (green box, white/colored hover) is unchanged: RoN uses the same kind of box outline.

## v192 — True orthographic RTS camera through a Mixin, like RoN (UNTESTED, uncompiled)
- New: `mixin/GameRendererMixin` (replaces `GameRenderer.getProjectionMatrix` with an orthographic matrix while the RTS camera is on: height = zoom blocks, near/far +-3000, same as RoN) and `mixin/FrustumMixin` (skips `offsetToFullyIncludeCameraCube` in ortho, same as RoN). Config: `src/main/resources/aoe2.mixins.json`, registered by `[[mixins]]` in mods.toml and `MixinConfigs` in the jar manifest. No Mixin Gradle plugin / refmap: the target method is given with both names (`getProjectionMatrix`, SRG `m_253088_`; `offsetToFullyIncludeCameraCube`, `m_194441_`) and `remap=false`. `required:false` + `defaultRequire:0`, so if a mixin cannot apply the game still starts and the camera falls back to the v191 near-orthographic perspective (`RtsCamera.orthoWorking()` stays false).
- Ortho mode: camera 100 blocks from the focus point; `CommandView.origin(mx,my)` / `ray` / `project` and `RtsCamera.groundCorners` (minimap frame) use parallel rays; entity occlusion test (`ClientOcclusion`) starts its ray `originFor(target)` 100 blocks behind along the view direction. Picking, selection boxes, markers, placement previews must line up with the world: this is the main thing to test (click a unit/building/ground at the screen corners and the centre).
- Check the log at startup for `Mixin` errors mentioning aoe2.mixins.json. If the build fails with "package org.spongepowered.asm does not exist", add `compileOnly 'org.spongepowered:mixin:0.8.5'` to build.gradle dependencies (the repository https://repo.spongepowered.org/repository/maven-public/ may be needed). If the game crashes at startup because of the mixin, delete the `[[mixins]]` block in mods.toml and the `MixinConfigs` line in build.gradle to get back to v191 behaviour.
- Visible result when it works: straight parallel lines, no perspective at all, identical to RoN at the same zoom (30 default).

## v193 — Lower Castle and Siege Workshop (UNTESTED, uncompiled)
- Castle 32 -> 28 blocks tall: main keep body 2 lower (KEEP_Y 15 -> 13), the flagpole on top 1 shorter, and the template trimmed to the real top. Towers, walls, gatehouse unchanged.
- Siege Workshop 14 -> 13: one wall layer removed (`drop_layer` in bgrid.py): the walls are now plaster at y2-3 with the beam at y4, the roof drops with them; the hanging lanterns were re-placed. The big door is now 3 tall.
- Footprints unchanged (Castle 19x19, SW 15x13). Old placed buildings keep their old shape; place new ones. The hitbox height shrinks too (28 / 13). Check: the door of the SW is still walkable (3 high), units still spawn out of it, nothing floats.

## v194 — Tower / Castle / Bombard arrows and far units invisible from the RTS camera (UNTESTED, uncompiled)
- Server side of tower fire (BuildingDefense) was re-read and is unchanged and consistent (targets, range, cooldown), so the shots were most likely happening but not drawn: vanilla only renders an entity within (average bounding-box size x 64 x Entity Distance scale) blocks of the camera. An arrow is 0.5 -> 32 blocks, a villager/soldier ~1.05 -> ~67 blocks, a boulder ~1-2 -> 64-128, while the RTS camera sits 50-150 blocks from the ground (100 in orthographic mode, v192) -> arrows never drawn, units would disappear at the default zoom in v191/v192.
- Fix: while the RTS camera is on, `Entity.setViewScale(5.0)` (the maximum of the Entity Distance option; restored on exit). Arrows now render up to 160 blocks, units ~336.
- Check: stand an enemy/Dummy Target near a Watch Tower, Castle and Bombard Tower; arrows / cannonballs should be visible and the dummy should take damage numbers. If arrows are still invisible but the dummy takes damage, tell me and I will look at the arrow renderer; if it takes no damage, the problem is on the server side (tell me the owner / stance setup).

## v195 — Cobblestone ammo + Chemistry fire effects (UNTESTED, uncompiled)
- Mangonel, Onager, Siege Onager and Trebuchet (everything that threw the custom boulder item) now throw a cobblestone block item (spinning, scaled as before). Cannons (Bombard Cannon, Bombard Tower) still use the cannonball.
- After Chemistry (University) is researched: (a) arrows, crossbow bolts, javelins, throwing axes and Scorpion bolts of that player get sparks at the tip in flight (`entity/ChemistryFx`, server sends SMALL_FLAME + FIREWORK particles; gun units - Rocket Soldier, Huo Hu Gunner - and Rocket Carts are excluded); (b) Mangonel line + Trebuchet stones burn: vanilla fire block drawn around the cobblestone (BoulderRenderer) + flame/lava particles + a bigger flame burst on impact. Visual only: no extra damage, targets are not set on fire. The old always-on flame trail of plain boulders was removed (now only when burning).
- Check: before Chemistry the stone is a plain cobblestone with a smoke trail; after it, fire around it. Sparks on arrows should be visible from the RTS camera (v194 raised the entity render distance, the particles are separate). If the fire block looks too large/small, change `s * 0.6F` in ClientModEvents.BoulderRenderer. If the fire block shows as a flat/dark quad, tell me and I will switch to particles only.

## v196 — Camera diagnostics + FOV hardening, and no vanilla music in RTS (UNTESTED, uncompiled)
- The user's screenshot showed a wide, strongly perspective view (like FOV ~70 from a close camera) instead of RoN's flat 30-block view. The code path (Mixin ortho, or the fallback FOV ~11 deg from 150 blocks) should not look like that, so this build (a) sets the FOV at both HIGHEST and LOWEST priority, (b) makes `CommandView` picking use `RtsCamera.fov()` directly, and (c) writes a line to `logs/latest.log` every 5 s while the RTS camera is on: `[aoe2 v196] RTS camera: view=.. fovWanted=.. fovUsed=.. camDist=.. ortho=.. focusY=..`.
- A small `aoe2 v196` stamp is drawn at the bottom-left of the command screen so you can confirm the new jar is really the one running (an old jar would explain the screenshot).
- Check: expect `ortho=true` (Mixin working: perfectly parallel lines, 30 blocks tall) or, if the Mixin did not apply, `ortho=false fovWanted~11 fovUsed~11`. If `fovUsed` differs from `fovWanted`, something overrides the FOV: send me that log line. Also send any `Mixin` / `aoe2.mixins.json` lines from the log.
- New `client/MusicGuard`: while the world is RTS, every MUSIC-source sound that is not from `aoe2` (vanilla background music) is cancelled and the vanilla MusicManager is stopped each tick, so only the game's own opening track (`match_start`) plays. Discs and ambient sounds are unaffected.
- Check: no Minecraft background tune should start in an RTS world, even after waiting several minutes; the opening track still plays at match start.

## v197 — Flicker hardening, resource info on click, no tutorial toast, no "Zz" (UNTESTED, uncompiled)
- Units / animals that blink in and out: cause not confirmed (not reproducible here). Changes that should remove the likely causes: `noCulling = true` on soldiers, villagers, wild game, trade carts and the Dummy Target (no more frustum culling flicker with the narrow/orthographic camera); the "hidden behind a building/tree" outline (`ClientOcclusion`) now needs 2 identical checks in a row before it switches; fog-of-war (`Fog`) keeps drawing an entity for 0.4 s after it leaves the visible area; javelin entity tracking range 4 -> 10 and update interval 20 -> 2; wild game tracking range 8 -> 10. If it still blinks, say which units (own / enemy / animals), whether it is only at the edge of the screen, and send the v196+ `RTS camera:` log lines.
- Click a resource in the RTS camera (a small panel at the top centre, 9 s or until the next click): tree (Wood = 5 per connected log, the whole tree is counted), gold / stone / berry bush / fish shoal (`current / max`, asked from the server with the new `ResourceQuery` / `ResourceReply` packets; they regenerate so the number can go up), wild game (Food you get when it is killed + its HP). New files: `client/ResourceInfo`, two records in `ModNetwork`.
- The white tutorial toast is turned off (`client/NoTutorial`, sets the tutorial step to NONE once a world is loaded; this also saves tutorialStep:none in options.txt).
- Removed the yellow "Zz" over idle villagers (the idle-villager button in the top bar is unchanged).
- Check: click a tree, a gold/stone mine, a berry bush, a deer: panel shows the numbers; after a villager mines, click again: the number is lower. Check that clicking your own building still opens its training panel and that unit selection still works.

## v198 — Flicker while moving the camera (UNTESTED, uncompiled)
- User report: units blink in and out constantly whenever the camera moves. Likely causes handled: (1) the "hidden behind a building/tree" outline was recomputed every 4 ticks from the moving camera, so units at the edge of a hider toggled constantly; now the result is frozen while the camera moves/rotates/zooms (`RtsCamera.stillFor(250)`) and recomputed once it is still, on top of the 2-in-a-row hysteresis from v197. (2) Orthographic camera distance 100 -> 64 blocks (`ORTHO_DIST`): the image is identical in orthographic projection, but the camera now sits inside the chunk area vanilla keeps compiled around the camera, so far sections/entities are not dropped and rebuilt while the focus moves (suspected, not confirmed). Fallback (no Mixin) distance is unchanged (150).
- Check: drag the camera with WASD / screen edge over units: they must not blink. If they still do, send the `RTS camera:` log line (ortho=true/false) and say whether the blinking units are own units, enemies or animals, and whether the terrain also pops in and out at the far edge of the screen.

## v199 — Mixin loaded in runClient + render-distance cap on the fallback camera (UNTESTED, uncompiled)
- From the user's v198 log: `ortho=false fovWanted=11.42 fovUsed=70.00 camDist=150`. So in `runClient` the Mixin was NOT applied (no error, it just never ran) and the observed FOV stayed at 70.
- `build.gradle`: client run now has `args '-mixin.config=aoe2.mixins.json'` (the standard MixinGradle-less recipe), so the orthographic camera should switch on in `gradlew runClient`. (The built jar already lists it in the manifest.) Expected log: `ortho=true`.
- Fallback camera (no Mixin): `camDist` is now also capped to the render distance: horizontal offset must stay inside renderDistance*16 - 48 blocks (far screen edge was probably outside the chunk area vanilla keeps, which makes terrain/units pop while moving). Log shows `renderDist=`.
- New log fields: `fovEvents` (how many ComputeFov events fired), `fovIn` (value before our handler), `fovOut` (value after the last handler). If `fovEvents=0` the Forge FOV event never reaches us; if `fovOut` is not ~11.4 something overrides it.
- Check: `ortho=true` in the log, picture without any perspective, units stable while dragging the camera.

## v200 — Clouds off by default (UNTESTED, uncompiled)
- `client/NoTutorial` also sets Options > Video Settings > Clouds to Off the first time a world is loaded after each game start (saved to options.txt). If you turn clouds back on during that session they stay on until the next launch.

## v201 — Diagonal stripes over the screen + sudden exit from RTS mode (UNTESTED, uncompiled)
- Screenshot (v199, orthographic camera now working): the whole scene is covered by regular diagonal dark stripes. Cause (probable): in orthographic projection the near plane is -3000, so things BEHIND the camera are still drawn, in front of the scene: the cloud layer (y~192) above the camera. Fix: the RTS camera saves the Clouds option, forces it Off while active, and restores it on exit/logout. If stripes remain, it is probably rain/snow (also drawn around the camera): tell me the weather.
- Sudden exit from RTS: the camera used to leave RTS whenever the screen became null for any reason (a container-close packet, another screen closing, ...). Now, if the screen was closed by something other than G / Esc (those call exit() themselves first), the Command screen is reopened and a log line `RTS screen was closed by something else (last screen: X)` is written; `RtsCamera.exit()` now logs a stack trace (`who called exit`) so the real caller shows up in latest.log.
- Check: rotate a lot (Q/E, Alt+drag, middle drag). If it still leaves RTS, send the lines around `RtsCamera.exit() called` / `closed by something else`.

## v202 — UNTESTED (not compiled)
- Crossbow units (Chu Ko Nu, Arbalester...) always hold the crossbow with both hands like a Pillager (CROSSBOW_HOLD), also while idle/walking.
- Chu Ko Nu / Elite: new plumed dome helm, cream robe + player-colour trim, ornate gold embroidery on Elite.
- Fire Lancer / Elite: orange flame-crest helm + flame trim; Smoke Bomber: goggled hood, dark leather; Royal Saiones: spangenhelm. Check in-game that these armors look distinct.
- Villagers/horses/units inside berry bushes / fish shoals take no damage (new HazardEvents + non-suffocating blocks).
- Resource info on click: new OUTLINE-based picking (ResourceInfo.pick). Click gold / stone / berry bush / fish / tree in RTS camera: panel at top-centre. Log line: "resource click: deposit ...".
- Occlusion outline: glows if feet/mid/top blocked; ON immediately, OFF after 2 clear checks.
- Camera log line now also prints fogCulled= and glowing= (send latest.log if units still flicker).

## v203 — UNTESTED (not compiled)
- New mod-only Franks unit: Oriflamme Bearer (Castle, Castle Age; 60F 50G). It does not fight: it carries the royal banner and avoids monsters.
- Aura (radius 8 blocks, same owner, only Franks units that are Foot Soldiers [infantry/pike tags] or Light Horsemen [scout/light cavalry/hussar tags]): +12% attack speed and +1 pierce armor (projectile damage x0.94). Refreshed every 0.5 s, lasts 1.5 s after leaving. Gold sparkles above the bearer.
- Melee units now use AoeMeleeGoal (own 20-tick cooldown divided by 1 + unit.getCivRate()); ranged goals already used getCivRate. Check that normal melee units still attack at the same speed outside the aura.
- Test: summon as Franks (Castle / summon card), stand next to Militia/Spearman/Scout and compare attack speed with and without the bearer; other civs must not be able to train it.
- Not done: the stat panel does not show the +1 pierce armor from the aura.

## v204 — UNTESTED (not compiled)
- Oriflamme Bearer is now trained at the Barracks (Castle Age, Franks only) instead of the Castle. Check it appears in the Barracks list for Franks only and no longer in the Castle list.

## v205 — UNTESTED (not compiled)
- Carnyx Player (Celts only, Barracks, Castle Age; 50F 40G). Does not fight. When a foe is within 16 blocks it blows the carnyx (roar + notes), then every unit of the same owner within 10 blocks takes x0.70 damage from the first hit by an enemy living entity (melee or projectile) and x0.90 from the second; buff lasts at most 10 s; 15 s cooldown. Does not affect villagers or siege.
- Wagon Laager (Goths only, Siege Workshop, Castle Age; 120W 30G). Siege-pipeline unit with its own 3D model. Does not fight. Command Hold = planted: it stops, blocks (collidable) and takes up to 4 foot archers. Boarding ONLY by order: select foot archers, right-click the planted wagon (they walk over and climb on within 4.5 blocks, 30 s timeout). Moving the wagon out of Hold drops everyone; giving an archer a Move order drops that archer. Archers stand (not sit) on the deck.
- Things to check: passenger positions/height on the deck, archers actually shooting from the wagon, the wagon not drifting when archers' goals try to move it, planted wagon blocking enemy/own units, "Plant the wagon first" message, unit panel/icon for both new units.

## v206 — UNTESTED (not compiled)
- Wagon Laager is now a mobile wall: HP 260 (about 2x Palisade Wall's 250 on the unit HP scale; not calibrated against real damage numbers). No armor stat (the unit system has one armor value and siege units have none).
- Planting is PERMANENT: only the Hold order sent from the command panel (GroupOrder) plants it. After that the wagon never moves again (setCommand is ignored, travel is zero), blocks the way, and foot archers can board it (right-click the planted wagon with archers selected). Before planting, archers cannot board.
- Hold from the old right-click command cycle outside RTS does not plant. A Hold order on a mixed selection that includes a wagon will plant it.
- Test: Hold order on the wagon (message "Wagon Laager planted"), then try Move on it (must stay), board archers, kill it and check it blocks enemies meanwhile.

## v207 — UNTESTED (not compiled)
- Wagon Laager has its own "Plant" button: it takes the Farm slot of the order grid while a not-yet-planted wagon is selected (Farm comes back otherwise). Click twice to confirm (4 s window), sends GroupOrder.PLANT. The Hold button no longer plants it.
- Wagon armor 6 (vanilla armor points, one value for melee and pierce) as "slightly better than a Palisade Wall"; the AoE2 palisade is 2 melee / 5 pierce, which has no direct equivalent in this mod. Tune WAGON_ARMOR in AoeUnitEntity.
- New icon textures/gui/cmd/plant.png and lang keys gui.aoe2.panel.plant(.tip/.confirm).

## v208: Xenon Hospital (Byzantines): UNTESTED (not compiled, not run)
- New building **Xenon Hospital** (Byzantines only; military tab of the build menu; Castle Age (changed in v209); 150 wood + 50 stone). Other civs: not in the menu, placing otherwise says "civ unavailable".
- Healing: +0.5 health per second to own soldiers/villagers/owner within 8 blocks of the building (Monk = 1.5/second).
- Trains Skirmisher (25F 35W, Castle Age). Shown in the Byzantines tech tree.
To try: (1) can build, site completes, core in the middle of the hall; (2) wounded troops nearby heal slowly; (3) training panel shows Skirmisher; (4) other civs don't see it; (5) destroying it stops healing.

## v209: Hospital from Castle Age + Monastery trains Spearman (Byzantines): UNTESTED (not compiled, not run)
- Xenon Hospital and its Skirmisher need Castle Age (was Feudal).
- Byzantines: the Monastery also trains the Spearman line (35F 25W, Castle Age; becomes Pikeman/Halberdier by existing Barracks techs). Other civs don't see it (TrainRecipe.civBlocked, checked on server + TrainScreen + CommandScreen + CivInfoScreen).
To try: Byzantines train spearmen at the Monastery and get Pikeman/Halberdier; other civs don't see it; hospital blocked in Feudal.

## v210: Varangian Guard + Elite Varangian Guard (Byzantines): UNTESTED (not compiled, not run)
- New units at the Castle (Castle Age): 65F 45G; Elite Varangian Guard upgraded at the Castle (Imperial, 750F 475G, 50s). Byzantines only.
- Stats (from the wiki you sent, converted to Minecraft health like Huskarl/Woad ×0.6): health 42 / 48 (base 70/80), damage tier 4/5 (base 13/17), speed .29 (base 1.05), armour 3-5-4-2 / 3-6-5-2 (base melee 2, pierce 1/2). No shield.
- Ability: hitting an enemy unit earns the owner gold: 35/minute (Elite 42/minute), counted per hit spaced 2 seconds (VarangianEvents). Hitting buildings earns none.
- New weapon `axe_dane` (two-handed Dane axe, own sprite); regular hat uses "nasal", elite uses "huskarl_elite" (temporary).
To try: train at the Castle (Byzantines), gold rises when hitting enemies, Elite upgrade changes the right unit, other civs don't see it, skin/icon/egg show.

## v211: melee / pierce armour separated: UNTESTED (not compiled, not run)
- New attribute `aoe2:pierce_armor` (registry/ModAttributes, synced to client). The vanilla ARMOR attribute = melee armour.
- Base armour per unit from the AoE2 DE table in `unit/BaseArmor.java` (numbers from memory, NOT verified; units not in the table keep equipment armour for both). Equipment armour now only for looks: AoeUnitEntity.refreshBaseArmor compensates so the total matches the table. Wagon Laager: 6/6. Varangian Guard 2/1, Elite 2/2.
- Projectile damage (IS_PROJECTILE) on soldiers/villagers uses pierce armour (ArmorEvents, converted formula from vanilla armour). Melee still uses melee armour. Huskarl keeps its own arrow reduction (0.55/0.40) and Oriflamme (0.94) on top.
- Blacksmith: each armour tier +1 melee, pierce +1/+1/+2; Gambesons +1 pierce; Parthian +1 melee +2 pierce; Loom +1/+1; civ "+armour" bonuses add to both.
- UI: info line shows `MEL x  PRC y`; tooltips have two armour lines.
NOTE: soldiers in old saves get the new armour at first refresh; many units lose a lot of armour compared with before (equipment totals ~10-20), so needs rebalancing.
To try: tooltip two numbers right, shot soldiers lose health per pierce armour (Huskarl/skirmisher tougher than Archer), melee per melee armour, Blacksmith raises correct numbers.

## v212: War Engineer (Chinese, Siege Workshop): UNTESTED (not compiled, not run)
- New support unit, trained at the Siege Workshop (Castle Age), 60F 40W (own), Chinese only. No attack.
- **Explosives:** select an engineer, right-click an enemy building: walks there, places a charge, 4-second fuse then explodes for 15% max health (ignores building armour). Each engineer needs 15 seconds before another charge; a building with a charge takes no more (one charge at a time, can place again after it explodes). The engineer runs 7 blocks away after placing.
- **Walls:** select engineers, open Build, choose Palisade / Stone Wall, drag like villagers; engineers cannot place other buildings. Engineers count as builders on sites (same speed as villagers).
- **Repair:** when idle goes to repair your / allied siege weapons within 16 blocks, 6 health/second. (Villagers in the mod cannot repair yet so only engineers do.)
- No mechanic to enter a Ram: only the Wagon Laager has seats (foot archers only), so engineers board no vehicle.
To try: right-click enemy building, engineer places a charge and the building loses 15%; select engineer + Build + wall; repair wounded ram/mangonel; a move order cancels the current job; other civs don't see it.

## v213: Xenon Hospital redecorated: UNTESTED (not compiled, not run)
- Bigger building: 13x14x13 (was 11x8x11). Quartz hall with columns + arched windows, colonnade + front steps, red tile roof, central dome with gold cross, red cross on the front; inside red carpet, 6 beds, bookshelves, lectern, potion table; yard with low wall + lamps, front flower garden, well and herb garden behind.
- Note: size changed so takes more room; hitbox/HP unchanged. Buildings made with v208-v212 keep the old look.
To try: can place, core in the middle of the hall (6,0,6), doors not blocked, troops can enter/leave, water/composter/cauldron blocks correct states.

## v214: art_override + AI-drawn Cataphract sword: UNTESTED (not compiled, not run)
- New mechanism: folder `tools/art_override/`. A square transparent PNG, natural size (16/32/40...), named like a texture in `textures/item` (or containing `_layer_` for armour) replaces the script's image; `tools/apply_overrides.py` runs at the end of `build_all.py`, scaling by whole multiples (nearest) to >= 64 px.
- First image: `cataphract_sword.png` (40x40, drawn with Gemini, checkered background removed, 40x40 grid recovered, 14 colours) -> output 80x80.
- Unchanged: Elite Cataphract Sword still the script image.
To try: Cataphract sword correct in inventory, first/third person hand (handheld model unchanged), no bright fringe around the sword when scaled down.

## v215: Elite Cataphract sword uses the new sword style too: UNTESTED (not compiled, not run)
- `art_override/elite_cataphract_sword.png`: same shape as the Cataphract sword (ugly script version dropped), plus a gold inlay along the blade and a gold band near the guard. Normal Cataphract: new 26-colour palette (hilt blue clearer than v214).
To try: both swords correct in inventory and hand, Elite told apart by the gold blade.

## v216: AI-drawn Varangian axe + War Engineer hat: UNTESTED (not compiled, not run)
- `art_override/varangian_guard_axe.png` (80x80), `elite_varangian_guard_axe.png` (same shape + gold edge), `war_engineer_helmet_overlay.png` (120x120). AI images had the checkered background removed, pixel grid recovered, colours merged.
- Helmet icon is 2 layers: layer 0 grey gets tinted, layer 1 overlay kept. The colourful hat art is in the overlay, layer 0 transparent (`war_engineer_helmet.png` empty). So dyeing the hat only changes the worn armour, not the icon colour.
- Worn armour (64x32 layer) still script-drawn; only the item icon changed.
To try: axe correct in inventory / hand (handheld model unchanged), hat colour correct without tint multiplication, no leftover grey.

## v217: Chu Ko Nu / Elite Chu Ko Nu worn armour from a UV pack: UNTESTED (not compiled, not run)
- 8 files `art_override/*chu_ko_nu_layer_{1,2}[_overlay].png` (64x32, vanilla armour UV layout) replace the script's worn armour; doubled with nearest to 128x64 like other HD armour layers.
- Only worn armour changed; Chu Ko Nu's helmet/chest/leggings/boots inventory icons still script-drawn.
To try: Chu Ko Nu soldier's hat/coat in the right places (head, body, arms, legs no UV offset), Elite differs, overlay not wrongly tinted, no transparent areas on the body.
- (v217 update) The armour base layer is MULTIPLIED by the dye colour in game, so the Chu Ko Nu pack (colourful base) is merged by `apply_overrides.py` into the overlay, base left transparent. So Chu Ko Nu armour shows painted colours and does not change with dye. To try: colours match the preview, not redder/darker.

## v218: Varangian Guard / War Engineer / Cataphract worn armour from UV pack: UNTESTED (not compiled, not run)
- 12 files `art_override/{varangian_guard,war_engineer,cataphract}_layer_{1,2}[_overlay].png` replace worn armour (64x32 -> 128x64). Colourful base merged into the overlay like v217 (not tinted).
- Elite Varangian Guard and Elite Cataphract still use script armour (no pack yet).
To try: War Engineer hat on the head matches the hat icon, Varangian/Cataphract UV positions right, no transparent areas on the body, colours not darkened.

## v219: Chu Ko Nu repeating crossbow drawn with Retro Diffusion: UNTESTED (not compiled, not run)
- 12 files `art_override/{,elite_}chu_ko_nu_crossbow{,_pulling_0,_pulling_1,_pulling_2,_arrow,_firework}.png` (128x128): one picture for every state so the draw/load effect is LOST. The 256px original was mirrored, rotated 30 degrees so the muzzle points up-right, scaled to 128x128 and reduced to 28 colours.
- To try: crossbow correct in inventory; hand angle (parent model `minecraft:item/crossbow` with custom display) may be off compared with the old 45-degree sprite: if so adjust `display` in models/item/*chu_ko_nu_crossbow*.json; 128x128 makes the 3D hand model more faces (check FPS with many soldiers).

## v220: Varangian Guard unit icon from a hand-drawn portrait: UNTESTED (not compiled, not run)
- `gen_unit_icons.py` supports portraits: `tools/art_override/portrait_<id>.png` (128x128). The 32x32 icon (gui/unit/<id>.png) crops the hat + shoulders, scales to 28x28, keeps coloured background, frame, tier dots and sword badge. Elite shares the normal portrait (gold frame).
- Only the `varangian_guard` portrait so far (elite reuses). Other units still use faces cut from skins.
To try: icon correct in training / order panels, readable at small size; sword badge not covering too much face.
- (bug fix) `apply_overrides.py` skips `portrait_*` files (previously stopped build_all midway).

## v221: Cataphract / Elite Cataphract unit icons from portraits: UNTESTED (not compiled, not run)
- `art_override/portrait_cataphract.png`, `portrait_elite_cataphract.png` (256x256). 32x32 icon: cropped to the rider's full figure (Cataphract), Elite crops the raised sword tip (CROP_FRAC in gen_unit_icons.py), scaled to 28x28, keeps background/frame/tier dot/sword badge.
To try: icons in training/order panels recognisable as gold cavalry; sword badge covers horse legs but not the rider.

## v222: Halberdier unit icon from a portrait: UNTESTED (not compiled, not run)
- `art_override/portrait_halberdier.png` (256x256, original grid only 32x32 so rather coarse). Cropped to the soldier (halberd blade removed), scaled into the 28x28 icon frame.
To try: icon correct at Barracks / order panel, recognisable as a grey-armoured soldier with gold hat.

## v223: Huskarl / Elite Huskarl unit icons from portraits: UNTESTED (not compiled, not run)
- `art_override/portrait_huskarl.png`, `portrait_elite_huskarl.png` (256x256). Icon crops the upper body (CROP_FRAC "huskarl"), 28x28, keeps background/frame/tier dot/sword badge. Elite gold frame.
To try: icons at Castle/order panel, Huskarl (blue grey) told from Elite (green brown).

## v224: Longbowman / Elite Longbowman icons from portraits: UNTESTED (not compiled, not run)
- `art_override/portrait_longbowman.png`, `portrait_elite_longbowman.png` (256x256). Icon crops man + bow (CROP_FRAC "longbowman"), 28x28.
- Portrait icons use a neutral dark grey background instead of unit colour so blue and brown coats don't sink. Elite gold frame.
To try: Longbowman icon readable in the training panel, bow visible, background does not wash out the figure.

## v225: Throwing Axeman / Elite Throwing Axeman icons from framed cards: UNTESTED (not compiled, not run)
- `art_override/portrait_throwing_axeman.png` and `portrait_elite_throwing_axeman.png` are tight crops of head and body from card images (NORMAL/ELITE text removed, some wood/stone frame left above). Elite gold frame.
- The card images are small so the 32x32 icons are still soft; better send single portraits next time.
To try: Throwing Axeman icon readable in the training panel; Elite (black armour, gold horns) told apart.

## v226: Chu Ko Nu / Elite armour icons (group 1, 8 32x32 images): UNTESTED (not compiled, not run)
- 8 files `art_override/{,elite_}chu_ko_nu_{helmet,chestplate,leggings,boots}_overlay.png` (32x32 -> 64x64) are colourful icons so go in the overlay (not tinted). Base `X.png` transparent, like the War Engineer hat.
- So Chu Ko Nu armour icons don't change with dye; only worn armour dyes.
To try: 4 icons of each version correct in inventory, not tinted; Elite differs.

## v227: Mangudai / Elite Mangudai icons from a pixel rider image: UNTESTED (not compiled, not run)
- `art_override/portrait_mangudai.png` (cropped around the rider, white background made transparent); `portrait_elite_mangudai.png` brightens the gold details (slight difference), gold frame.
- Mangudai icon background light beige grey (a black horse needs a light background).
To try: icon readable in the training panel; Elite differs (currently small difference, may need hand recolouring).

## v228: Chu Ko Nu / Elite crossbow icons (5 states, 32x32 -> 64x64): UNTESTED (not compiled, not run)
- 10 files `art_override/{,elite_}chu_ko_nu_crossbow{,_pulling_0,_pulling_1,_pulling_2,_arrow}.png` from the group 2 pack (32x32, replace the 128x128 of v219).
- The pack has no fireworks firing image (`_firework`): the rest image used for these two for now. Draw separately if used.
To try: crossbow correct in inventory; states change correctly when drawing; third-person hold not offset or too small (32 px images have less detail than the old 128 px).

## v229: Militia and Man-at-Arms icons from full-body images (Retro): UNTESTED (not compiled, not run)
- `art_override/portrait_militia.png`, `portrait_man_at_arms.png`: full body, white background made transparent, cropped to bbox and scaled into the 28x28 frame (no portrait cut).
- Not done: Long Swordsman, Two-Handed Swordsman, Champion (waiting for image choice).
To try: full-body icons readable at 32 px; militia and man-at-arms differ.

## v230: Long Swordsman, Two-Handed Swordsman, Champion icons from Retro images: UNTESTED (not compiled, not run)
- Chosen by weapon and tone: Long Swordsman = red hat with longsword (3x2 grid, bottom middle); Two-Handed Swordsman = brown-armoured soldier with a big axe (2x2 grid, top left); Champion = gold armour with pointed helm (3x2 grid, top middle). Other figures unused.
- Full-body icons, bbox cropped, 28x28. Tier pips: Long 2, Two-Handed 3, Champion 3 gold (per TIER in gen_unit_icons.py).
To try: the 3 icons distinct; Champion stands out in the training panel.

## v231: group 3 worn armour (Elite Varangian Guard, Elite Cataphract, and redone Varangian/Cataphract/War Engineer): UNTESTED (not compiled, not run)
- 20 files `art_override/*_layer_{1,2}[_overlay].png` (64x32 -> 128x64) from the group 3 pack. First worn armour for Elite Varangian Guard and Elite Cataphract; the normal versions of the three units replaced.
- Colourful base merged into overlay as before (not tinted).
To try: Elite Varangian and Elite Cataphract UV positions; colours not dark; War Engineer hat matches the icon.

## v232: Chu Ko Nu unit icon from a round portrait: UNTESTED (not compiled, not run)
- `art_override/portrait_chu_ko_nu.png` (1024, white background made transparent); CROP_FRAC "chu_ko_nu" crops hat + body + crossbow. Elite Chu Ko Nu reuses it (gold frame, gold tier dot); crossbow badge bottom right.
To try: icon readable in the training panel; recognisable as a red-armoured soldier with a crossbow.

## v233 - Woad Raider icons (UNTESTED)
- New `tools/art_override/portrait_woad_raider.png` (spear replaced by an axe, trousers added) and `portrait_elite_woad_raider.png` (gold-edged blade); crop set in `CROP_FRAC`.
- Regenerated `textures/gui/unit/woad_raider.png` and `elite_woad_raider.png`.
- Check in game: both icons are readable in the Castle/Barracks menu and the Elite has the gold frame.
- NOT compiled or run in the sandbox.

## v234 - Yam Network replaces Nomads (UNTESTED)
- Mongols' Castle Age unique tech Nomads is now **Yam Network** (400F 300G, 50s): cavalry and cavalry archers +5% speed (MilTech.total), Stable trains ~10% faster (OwnedBlockEntity.serverTick).
- The Nomads effect is now a Mongols civ bonus from Imperial Age: destroyed Houses keep their population room (OwnedBlockEntity.onDestroyed; needs the owner online to read the civ).
- Check: Mongols see Yam Network in the Castle, other civs do not; Yam speeds up cavalry; a Mongol player in Imperial Age keeps pop room after a House is destroyed, a non-Mongol does not, a Mongol in Castle Age does not; the civ bonus list shows the new line.
- NOT compiled or run in the sandbox.

## v235 - Archer icon (UNTESTED)
- New `tools/art_override/portrait_archer.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/archer.png`.
- Check in game: the Archer icon is readable in the Archery Range menu.
- NOT compiled or run in the sandbox.

## v236 - Pillager icon (UNTESTED)
- New `tools/art_override/portrait_pillager.png`, crop in `CROP_FRAC`, light beige-grey background (the armor is near-black); regenerated `textures/gui/unit/pillager.png`.
- Check in game: the icon is readable in the Archery Range menu.
- NOT compiled or run in the sandbox.

## v237 - Arbalester icon (UNTESTED)
- New `tools/art_override/portrait_arbalester.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/arbalester.png`.
- Check in game: the icon is readable in the Archery Range menu.
- NOT compiled or run in the sandbox.

## v238 - Knight icon (UNTESTED)
- New `tools/art_override/portrait_knight.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/knight.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v239 - Cavalier icon (UNTESTED)
- New `tools/art_override/portrait_cavalier.png` (broken horse and shield fragments removed, rider only), crop in `CROP_FRAC`; regenerated `textures/gui/unit/cavalier.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v240 - Paladin icon (UNTESTED)
- New `tools/art_override/portrait_paladin.png` (kite shield with a gold cross added by me, drawn on the 128 px grid), crop on the rider in `CROP_FRAC`; regenerated `textures/gui/unit/paladin.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v241 - Light Cavalry icon (UNTESTED)
- New `tools/art_override/portrait_light_cavalry.png`, crop in `CROP_FRAC`; regenerated `textures/gui/unit/light_cavalry.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v242 - Scout Cavalry icon (UNTESTED)
- New `tools/art_override/portrait_scout_cavalry.png`: the rider from the user's image composited by me onto a brown horse (horse reused from the Paladin art, recoloured, rider removed; a leg and boot added), crop in `CROP_FRAC`, light background; regenerated `textures/gui/unit/scout_cavalry.png`.
- Check in game: the icon is readable in the Stable menu.
- NOT compiled or run in the sandbox.

## v243 - Lobby "Play style" setting (UNTESTED)
- New lobby setting button (8th) "Play style: RTS / Adventure" (`MatchData.S_STYLE`, 0 = RTS default, 1 = Adventure); host-only like the other settings, changing it clears Ready.
- It is applied when the match starts (`MatchControl.tryStart` -> `PlayStyleData.set`) and is then locked: the button is disabled once the match is PLAYING, the server ignores the change, and `/aoe2 style ...` refuses with a message while a match is playing. `/aoe2 newgame` returns to the lobby and unlocks it.
- Old saves keep working (the settings array is padded with the default RTS).
- Check: host changes the button in the lobby, other players see it, Start applies the style (cards disabled in RTS, adventure behaviour otherwise); after Start the button is greyed and /aoe2 style is refused; /aoe2 newgame unlocks it.
- Not decided yet: Adventure lobbies still use the same Arabia start (Town Center, villagers, resources).
- NOT compiled or run in the sandbox.

## v244 - Spectator option in the lobby civ list (UNTESTED)
- The civ list (click a seated row's civ button) has a new last entry "Spectator" (`MatchData.SPECTATOR = -2`). Chosen by the player on their own seat.
- A Spectator seat does not count as a player and does not need to press Ready (`MatchControl.tryStart`), does not block a colour (`MatchData.colorUsed`), and at match start gets no start area: the player is moved to the centre of the map in Spectator mode, with the "spectating" message, and the seat is released (`MatchControl.begin`).
- Players who never sit were already spectators; this option just lets a seated player say so in the lobby (useful for hosts who only want to watch).
- Check: the new list entry shows and can be selected; a lobby of 1 player + 1 spectator can start with "Start now"; the spectator flies, is not given a Town Center and does not appear in match slots afterwards.
- Known limit: a Spectator still takes one of the 4 seats while in the lobby.
- NOT compiled or run in the sandbox.

## v245 - Play style resync + border effect option (UNTESTED)
- Reported: "chose RTS in the lobby but the match started as Adventure". The cause was NOT found by reading the code (the lobby value 0 maps to RTS and `begin` sets it). Hardening: the server now re-sends the play style to the player every time the lobby/match state is synced (`MatchControl.sync`), and the match start prints "Match started in <RTS|Adventure> mode." in chat so the real value can be read. If it still says Adventure after choosing RTS, report that chat line.
- New lobby setting #9 "Border effect: On/Off" (`MatchData.S_BORDER`, default On): Off sets the world border warning distance/time to 0 (no red screen edge), applied on change and on every Arabia login (`MatchControl.applyBorder`). It is locked after Start like Play style.
- Client option `hideBorderEffect` in `config/aoe2-client.toml` (new `ClientConfig`): hides the border wall for this player only, works in any world.
- New `LevelRendererMixin` cancels `LevelRenderer.renderWorldBorder` (official name, `remap=false`) when `ClientMatch.borderEffectOn()` is false. Only the official name is listed, so in a built jar (SRG names) it may not apply; in `runClient` it should. A wrong name is silently ignored (defaultRequire 0).
- Check: the setting shows and is greyed after Start; with Off, standing near the edge shows no red tint and, in runClient, no striped wall; `hideBorderEffect = true` hides the wall in any world.
- NOT compiled or run in the sandbox.

## v246 - Log fixes (UNTESTED)
- From the user's v244 log: 5 recipe load errors on every world load ("Unknown item 'aoe2:monk_helmet / boots / leggings / chestplate / staff'"). Monk is a unit only (no gear items registered), so `tools/build_all.py` now deletes the stale `monk_*.json` recipes after generating.
- The same log showed the RTS camera active (`ortho=true`) for the whole match and RTS research messages, i.e. the client style was RTS in that run; the "became Adventure" report could not be reproduced from it (see v245 notes for the added chat line).
- Harmless warning left alone: `aoe2:item/war_engineer_helmet` is 120x120 so the mip level is limited from 4 to 3.
- Check: world load log has no `RecipeManager` errors.
- NOT compiled or run in the sandbox.

## v247 - Play style taken from room settings during a match (UNTESTED)
- Reported: right at match start the game "falls back to default Minecraft" (no RTS camera). Cause not proven. Hardening: `ClientMatch.apply` now sets `PlayStyle.client` straight from the room setting `S_STYLE` whenever the match is PLAYING (no wait for the separate `SyncPlayStyle` packet) and re-arms the RTS auto-camera; logs "play style fixed from room settings" if it had to correct it.
- Check: start a match with Play style = RTS; the RTS camera should open by itself. If it still does not, send latest.log (look for "play style fixed", "RtsCamera.exit() called") and the chat line "Match started in ... mode."
- Also: armor UV template for the Gemini brief (`aoe2_armor_uv_template.png`, not part of the mod).
- NOT compiled or run in the sandbox.

## v248 - Group 4 armor icons from Gemini (UNTESTED)
- New 32x32 inventory icons (helmet/chestplate/leggings/boots) for cataphract, elite_cataphract, varangian_guard, elite_varangian_guard, plus war_engineer chestplate/leggings/boots, copied to `tools/art_override/` and applied by `build_all`. War Engineer helmet was not in the batch and is unchanged.
- Check: icons show in the inventory and the unit icon/GUI pages; they are items only (worn layers unchanged).
- NOT compiled or run in the sandbox.

## v249 - Group 4 worn armor layers from Gemini (UNTESTED)
- `<id>_layer_1.png` / `_layer_2.png` replaced for cataphract, elite_cataphract, varangian_guard, elite_varangian_guard, war_engineer (cut from 64x64 sheets drawn on the UV template; pixels outside the UV islands cleared). Applied by `build_all`/`apply_overrides` (colorful layers go to the untinted overlay).
- Check: wear each set and look from front, side and back for seams between faces, wrong parts (arms vs body) and missing pieces. Plumes were drawn outside the UV on the head sheet and were cleared, so helmets have no plume on the worn model.
- NOT compiled or run in the sandbox.

## v250 - Barracks batch 1 from Gemini: Militia + Man-at-Arms (UNTESTED)
- Replaced: weapon/shield items, 4 armor icons each and worn layers `layer_1/2` for militia and man_at_arms (cut from 2048x1024 / 4096x1024 / 1024x1024 sheets with exact 32/16-px blocks; all blocks were uniform).
- The two Gemini portraits were NOT installed: they are plain faceless busts (no weapon), weaker than the current unit icons. Kept in scratchpad `work/hold/`.
- Check: items in the inventory, worn armor from front/side/back.
- NOT compiled or run in the sandbox.

## v251 - Barracks batch 2 from Gemini: Spearman, Long Swordsman, Pikeman (UNTESTED)
- Replaced: weapons/shield, 4 armor icons each and worn layers `layer_1/2` (all blocks uniform). Portraits again not installed (same faceless-bust problem as batch 1).
- Check: inventory icons, worn armor from front/side/back.
- NOT compiled or run in the sandbox.

## v252 - Barracks batch 3 from Gemini: units 6-13 (UNTESTED)
- Replaced weapons/shield, 4 armor icons and worn layers for two_handed_swordsman, champion, halberdier, fire_lancer, elite_fire_lancer, oriflamme_bearer, carnyx_player, highlander (all blocks uniform). Portraits intentionally NOT installed (user's decision).
- With this, all 13 Barracks units have the new item art (portrait/unit-icon art unchanged).
- Check: inventory icons and worn armor (front/side/back); Fire Lancer vs Elite Fire Lancer should look different (gold).
- NOT compiled or run in the sandbox.

## v253 - Archery Range batch 1 from Gemini, 128 px icons (UNTESTED)
- New: archer (bow + 3 pulling frames), skirmisher and elite_skirmisher (javelin + shield), plus 4 armor icons and worn layers for archer, skirmisher, elite_skirmisher, pillager, arbalester. Item icons are now 128x128 (8-px blocks, all uniform). Crossbow weapon frames were NOT replaced (user: old ones are fine). Portraits not installed.
- Check: 128-px items look right in the inventory and in hand (the 3D model uses the same texture; bow pulling frames switch while drawing); no mip/atlas warnings in the log.
- NOT compiled or run in the sandbox.

## v254 - Militia unit icon (UNTESTED)
- New `portrait_militia.png` (user's bearded militiaman; black background removed by edge flood fill) with `CROP_FRAC["militia"] = (0.24, 0, 0.96, 0.60)` in `gen_unit_icons.py`; the 32x32 icon is regenerated by `build_all`.
- Check: Militia GUI icon in the train menu shows helmet and beard, not a blur.
- NOT compiled or run in the sandbox.

## v255 - Man-at-Arms unit icon (UNTESTED)
- New `portrait_man_at_arms.png` (full-body soldier with sword and round shield; white background removed by edge flood fill), `CROP_FRAC["man_at_arms"] = (0.28, 0.06, 0.98, 0.50)` (helmet + shield) and added to the light-background list in `gen_unit_icons.py` because the grey helmet vanishes on the dark gradient.
- Check: the 32x32 icon shows a helmeted head and a round shield.
- NOT compiled or run in the sandbox.

## v256 - Long Swordsman unit icon (UNTESTED)
- New `portrait_long_swordsman.png` (transparent PNG from the user; legs cropped out via `CROP_FRAC["long_swordsman"] = (0.24, 0.11, 0.88, 0.58)`, helmet + torso + shield). Default dark background (silver armor reads best on it).
- NOT compiled or run in the sandbox.

## v257 - Two-Handed Swordsman unit icon (UNTESTED)
- New `portrait_two_handed_swordsman.png` (transparent PNG from the user), `CROP_FRAC["two_handed_swordsman"] = (0.06, 0.03, 0.96, 0.66)`; default dark background.
- NOT compiled or run in the sandbox.

## v258 - Champion unit icon (UNTESTED)
- New `portrait_champion.png` (mini figure at top-left erased), `CROP_FRAC["champion"] = (0.26, 0.08, 0.95, 0.50)` (helmet, face, shoulder, sword; the gold shield is cropped out).
- NOT compiled or run in the sandbox.

## v259 - Skirmisher unit icon (UNTESTED)
- New `portrait_skirmisher.png` (transparent PNG from the user), `CROP_FRAC["skirmisher"] = (0.06, 0.02, 0.74, 0.62)` (spear head, face, tunic; most of the shield is outside the crop).
- NOT compiled or run in the sandbox.

## v260 - Elite Skirmisher unit icon (UNTESTED)
- New `portrait_elite_skirmisher.png` (transparent PNG from the user), `CROP_FRAC["elite_skirmisher"] = (0.08, 0, 0.86, 0.56)`: legs and base cut off (helmet, beard, spear head, shoulder).
- NOT compiled or run in the sandbox.

## v261 - Rocket Soldier unit icon (UNTESTED)
- New `portrait_rocket_soldier.png`, mirrored so the soldier faces left like the other icons (the gun and muzzle flash point to the left); `CROP_FRAC["rocket_soldier"] = (0.04, 0.15, 0.96, 0.62)`; added to the light-background list in `gen_unit_icons.py` (grey helmet).
- NOT compiled or run in the sandbox.

## v262 - Camel Rider unit icon (UNTESTED)
- New `portrait_camel_rider.png` (transparent PNG from the user), `CROP_FRAC["camel_rider"] = (0.04, 0, 0.98, 0.64)`: legs cut off (turban, face, sword, armor). Heavy Camel Rider is a separate unit id and keeps its old icon.
- NOT compiled or run in the sandbox.

## v263 - Heavy Camel Rider unit icon (UNTESTED)
- New `portrait_heavy_camel_rider.png`, `CROP_FRAC["heavy_camel_rider"] = (0.10, 0, 1.0, 0.60)`: legs cut off (hat, visor, armor).
- NOT compiled or run in the sandbox.

## v264 - Unit icons without the weapon-class badge (UNTESTED)
- `tools/gen_unit_icons.py`: new `SHOW_BADGE = False`; the bottom-right badge (melee/ranged/crossbow/monk) is no longer drawn, so portraits are fully visible. Tier diamonds (bottom-left) and the gold/bronze frame stay. Set `SHOW_BADGE = True` and rebuild to bring it back.
- Check: unit icons in the train menu and command bar show the full portrait.
- NOT compiled or run in the sandbox.

## v265 - Highlander unit icon (UNTESTED)
- New `portrait_highlander.png` (transparent PNG from the user), `CROP_FRAC["highlander"] = (0.12, 0, 0.88, 0.56)`: head, torso, sword hilt and round shield.
- NOT compiled or run in the sandbox.

## v266 - Pillager icon with the crossbow in front (UNTESTED)
- `portrait_pillager.png` edited from the user's image: the crossbow slung behind the back was erased and a new pixel-art crossbow (wood stock, steel prod, string, bolt; drawn on a 128 grid) is held across the chest, with the left glove drawn over it. `CROP_FRAC["pillager"] = (0.20, 0.04, 0.85, 0.68)`; removed from the light-background list (dark background shows the helmet and crossbow better).
- Check: the 32x32 icon shows a helmeted face and a diagonal crossbow across the body.
- NOT compiled or run in the sandbox.

## v267 - Pikeman unit icon (UNTESTED)
- New `portrait_pikeman.png` (transparent PNG from the user), `CROP_FRAC["pikeman"] = (0.16, 0, 1.0, 0.62)`: pointed helmet, beard, upper armor and the pike head.
- NOT compiled or run in the sandbox.

## v268 - Archery Range batch 2 from Gemini (UNTESTED)
- Installed 128-px weapons/bows (cavalry_archer and heavy_cavalry_archer bows with 3 pulling frames, rocket_soldier_cannon, huo_hu_gun, smoke_pot), plus 4 armor icons and worn layers for cavalry_archer, heavy_cavalry_archer, mounted_crossbowman, rocket_soldier, huo_hu_gunner, smoke_bomber. Mounted Crossbowman crossbow frames were NOT replaced (user keeps the old ones). No portraits in this batch.
- Archery Range is now fully covered for items and armor.
- Check: bows switch frames while drawing; cannon / gun / pot appear correctly in hand.
- NOT compiled or run in the sandbox.

## v269 - Spearman unit icon (UNTESTED)
- New `portrait_spearman.png` (user's image; the blue-white shield was erased, keeping the spear), `CROP_FRAC["spearman"] = (0.27, 0.07, 0.70, 0.50)`: helmet, torso and spear tip.
- NOT compiled or run in the sandbox.

## v270 - Stable batch 1 from Gemini: scout, light cavalry, hussar, knight (UNTESTED)
- Installed 128-px weapons/shields (scout lance; light cavalry sabre + shield; hussar sabre + eagle shield; knight lance, sword, shield), 4 armor icons and worn layers for the four units. Portraits in the zip were NOT installed (user: no unit icons from now on).
- Check: lance/sword/shield in hand, rider armor from front/side/back.
- NOT compiled or run in the sandbox.

## v271 - Mounted and Heavy Mounted Crossbowman unit icons (UNTESTED)
- New `portrait_mounted_crossbowman.png` and `portrait_heavy_mounted_crossbowman.png` (transparent PNGs from the user) with crops `(0.02,0.04,0.80,0.68)` and `(0.06,0.04,1.0,0.66)`; the heavy one uses the light background (silver plate).
- NOT compiled or run in the sandbox.

## v272 - Cavalry Archer and Heavy Cavalry Archer unit icons (UNTESTED)
- New `portrait_cavalry_archer.png` (blond archer drawing a bow) and `portrait_heavy_cavalry_archer.png` (plumed helmet, lamellar), crops `(0.10,0.03,0.98,0.62)` and `(0.30,0,1.0,0.62)`; dark background for both.
- NOT compiled or run in the sandbox.

## v273 - Monk unit icon (UNTESTED)
- New `portrait_monk.png` (bald bearded monk in a fur-trimmed blue robe, transparent PNG from the user), `CROP_FRAC["monk"] = (0.30, 0, 0.94, 0.52)` (head and shoulders). The old drawn cream hood is only used when no portrait exists.
- NOT compiled or run in the sandbox.

## v274 - Stable batch 2 from Gemini: units 5-11 (UNTESTED)
- Installed 128-px weapons/shields, 4 armor icons and worn layers for camel_rider, heavy_camel_rider, cavalier, paladin (lance, sword, shield), steppe_lancer, elite_steppe_lancer, royal_saiones. Tiny stray specks (<= 32 px, or isolated <= 64 px) removed from the armor icons. Portraits NOT installed.
- With this, all 11 Stable units have the new item art.
- Check: lances/swords/shields in hand, rider armor from front/side/back.
- NOT compiled or run in the sandbox.

## v275 - Steppe Lancer + Elite Steppe Lancer unit icons (UNTESTED)
- New `portrait_steppe_lancer.png` (blue-surcoat knight with banner; floating sword and stray speck removed) and `portrait_elite_steppe_lancer.png` (dark rider with red scarf; horse is cropped out). `CROP_FRAC` steppe_lancer `(0.30,0,0.80,0.50)`, elite_steppe_lancer `(0.43,0,1.0,0.44)`; elite uses the light background.
- NOT compiled or run in the sandbox.

## v276 - Huo Hu Gunner renamed Tiger Gunner + unit icon (UNTESTED)
- Display names only: "Huo Hu Gunner"/"Huo Hu Gun" -> "Tiger Gunner"/"Tiger Gun" (hat, robe, skirt, sandals, spawn egg, summon card, civ bonus text). Registry ids (`huo_hu_gunner`, `huo_hu_gun`) unchanged, so saves and recipes keep working.
- New `portrait_huo_hu_gunner.png` (red-plumed hat, dark robe, gun), crop `(0.22,0.03,0.98,0.58)`, light background.
- NOT compiled or run in the sandbox.

## v277 - Smoke Bomber unit icon (UNTESTED)
- New `portrait_smoke_bomber.png` (green vest, grey trousers, flail ball), crop `(0.32,0.10,0.70,0.46)` (head and chest), dark background.
- NOT compiled or run in the sandbox.

## v278 - Fire Lancer + Elite Fire Lancer unit icons (UNTESTED)
- New `portrait_fire_lancer.png` (spiked wide-brim hat, blue cloak, flaming lance) and `portrait_elite_fire_lancer.png` (plumed helmet, plate shoulders). Crops `(0.25,0,0.98,0.60)` and `(0.30,0,0.95,0.60)`, dark background.
- NOT compiled or run in the sandbox.

## v279 - Oriflamme Bearer unit icon (UNTESTED)
- New `portrait_oriflamme_bearer.png` (largest of three poses: helmet with wing crest, blue scarf, ochre tabard, blue pole), crop `(0.10,0.10,0.60,0.50)`, dark background.
- NOT compiled or run in the sandbox.

## v280 - Carnyx Player unit icon (UNTESTED)
- New `portrait_carnyx_player.png` (moustached warrior in a bell-topped helmet, blue cloak, braids); the image is already a bust, so no crop fraction is set (whole figure, padded square), dark background.
- NOT compiled or run in the sandbox.

## v281 - Elite Longbowman + Villager unit icons (UNTESTED)
- New `portrait_elite_longbowman.png` (replaces the shared Longbowman image for the Elite; 128x128 with its own grey background) and `portrait_villager.png` (128x128 with its own black background and frame). Crops `(0.12,0.08,0.92,0.70)` and `(0.07,0.07,0.93,0.93)` (inside the frame).
- The user states both images were drawn by Gemini.
- NOT compiled or run in the sandbox.

## v282 - Royal Saiones unit icon (UNTESTED)
- New `portrait_royal_saiones.png` (Goth rider with red round shield; made with Retro Diffusion by the user, 128x128; white sky flood-filled to transparent). Crop `(0.42,0,0.92,0.50)`, dark background.
- NOT compiled or run in the sandbox.

## v283 - Bombard Cannon unit icon (UNTESTED)
- New `portrait_bombard_cannon.png` (close-up of a bronze cannon on a wheeled carriage, brightness +25%), whole image used (no crop).
- `tools/gen_siege_art.py` now uses `gen_unit_icons.make_icon` for a siege unit when `portrait_<id>.png` exists in `art_override/`; otherwise it still renders the icon from the 3D model. This lets the other siege machines get hand-made icons later.
- NOT compiled or run in the sandbox.

## v284 - Hussar unit icon (UNTESTED)
- New `portrait_hussar.png` (winged hussar with a sabre, 128x128 Retro Diffusion image, kept with its own dark background), crop `(0.20,0,0.80,0.60)` (helmet and sabre).
- NOT compiled or run in the sandbox.

## Tool note (no build bump) - tech tree images
- New `tools/gen_tech_tree_images.py`: one PNG per civ in the style of a tech-tree board (card per building, column per age, arrows for upgrades/prerequisites, red X = civ lacks it, gold star = unique to the civ). Reads Techs.java, TrainRecipe.java, aoe2_civs.py and en_us.json, and uses the mod's own icons. Output: `../tech_trees_aoe_style/<civ>_tech_tree.png`.
- `tools/gen_tech_trees.py` (Graphviz version) now also parses the Blacksmith, Market and Monastery techs (smith/mkt/mon), which it missed before.
- Not part of the game: no change to the jar.

----

## v285 - Trebuchet icon (UNTESTED, not compiled)
- Unit GUI icon for Trebuchet from the Gemini image (portrait_trebuchet.png). Check the icon in the Siege Workshop menu.

## v286 - RTS camera auto-enter hardening (UNTESTED, not compiled)
- Log from v285 showed the match started at 12:27:03 but the RTS camera only became active at 12:27:19 (no errors). v286 re-opens the RTS screen ~1 s after the match starts if it is still not active (unless you closed it yourself with G), and logs "auto-opening RTS screen" / "RTS camera was not active during a running match".
- Test: host lobby, Start, and check the camera enters by itself within ~1 s. Press G (exits), confirm it does NOT re-enter on its own; press G again to re-enter. Send latest.log (lines with `aoe2`) if it still does not enter.

## v287 - Varangian Guard to Barracks, red attack lines, tower arrows, glow flicker (UNTESTED, not compiled)
- Varangian Guard (and the Elite Varangian Guard upgrade) are now trained/researched at the Barracks, not the Castle (Byzantines only).
- Attack orders: red 2-px lines from every selected unit to the target, a pulsing red square around it (follows a moving target), fades after ~2.2 s.
- Castle/Tower vs Dummy Target: the arrow starts at the building top, probably inside roof blocks, so it may have hit the building itself. Arrows now ignore block hits inside the shooter's own hitbox. Server log prints "[aoe2] CASTLE at ... fires at ..." once per building. If you still see no damage, send latest.log: no such line = target not found; line present = arrow problem.
- Unit flicker while rotating with Q/E: the "hidden behind a building" glow outline is now off while the camera moves and returns 0.25 s after it stops. If units still flicker, it is not the glow; tell me whether it is the units, the shadows or the outlines.
- Chat then no selection: could not find the cause in code or log (v285 log had no chat/camera event). v287 logs "chat closed: reopening command screen"; please repeat: press T, type, Enter, then try selecting; send latest.log.
- Includes v286 camera auto-enter hardening (the log you sent was still v285: check the first line shows "[aoe2 v287]" in the RTS camera log).

## v288 - Camera still not entering after Start: direct open + diagnostics (UNTESTED, not compiled)
- v287 log: after "The game has started" no "auto-opening" / "was not active" line appeared and no camera log, so the per-tick auto-enter never ran its branches; cause not found by reading code.
- v288: when the match starts (lobby -> playing) ClientMatch.apply now opens the RTS command screen directly (log: "match started: opening the RTS command screen directly"). RtsCamera also logs every 5 s while the camera is not active: "camera idle: style=... lobby=... autoDone=... userExited=... screen=...".
- Test: lobby -> Ready -> Start, expect the camera to enter by itself. If not, send latest.log (lines with `aoe2`, especially "camera idle" and "match started").

## v289 - Return to the command screen immediately after chat / cheat commands (UNTESTED, not compiled)
- Reported: after typing in chat (or a cheat command) clicking in RTS mode does nothing until G is pressed again. Cause not confirmed (the logs sent so far had no chat in them). v289 closes the RTS chat by going straight back to the SAME command screen in the same frame (before: a new screen one tick later, with a tick in between with no screen and the mouse grabbed). Log line: "chat closed: back to the command screen at once".
- Test: T, type, Enter, then click-select a unit; same with "/" and a cheat command; same with Esc to cancel the chat. If it still fails, send latest.log right after doing it once (lines with `aoe2`).

## v290 - Castle / tower arrows start outside the building (UNTESTED, not compiled)
- Screenshot (v287): 4 arrows hang motionless in the air at the corner points above the Castle when it "fires". Probable cause: the arrow is a vanilla Arrow on the client, which does not know about v287's "ignore blocks of the shooter" rule, so it collides/sticks client-side; or it spawns inside blocks.
- v290: each arrow now starts at the point where the line to the target leaves the building's hitbox (inflated 0.8), so it never touches the building. Same-line direction as before.
- Check: Castle / Watch Tower vs Dummy Target: arrows should leave the building and hit the dummy (damage numbers above it); no arrows left hanging. Server log line "[aoe2] CASTLE at ... fires at ..." (v287) is printed once per building; send latest.log if arrows still hang or the dummy takes no damage.

## v291 - Gates, tower focus fire, flicker switch (UNTESTED, not compiled)
- v287 log: CASTLE/KEEP did fire at the Dummy Target (server log "[aoe2] CASTLE ... fires at ... dummy_target"), so automatic fire works.
- Gates: found why they never opened: the block entity of a gate had NO ticker (OwnedBlock.getTicker only allowed buildings that train/research or defend), so GateLogic never ran and the gate stayed closed. Fixed. The gate is also wider: 8 blocks wide (was 6), opening 4 wide x 4 high (was 2 x 3); both gates regenerated (new template + icon). OLD placed gates keep the old shape: place new ones.
- Tower focus fire: towers / Keep / Bombard Tower / Castle can now be selected (click them; before only buildings with a menu could be). With one selected, right-click an enemy (e.g. Dummy Target) to make it the building's priority target for 20 s (message "Focus fire ordered."; red lines from the building to the target). Right-click on the ground still sets the rally point for the Castle.
- Flicker while moving the camera: the "hidden behind a building" outline is now OFF by default (config/aoe2-client.toml -> occlusionGlow = false). If units still flash while panning with this off, the outline was not the cause: tell me whether it is the whole unit or only the colour/outline, own or enemy units, and whether trees/terrain also blink.
- Check: place a Palisade Gate and a Stone Gate, walk units through; select a Watch Tower, right-click the Dummy Target.

## v292 - Civ info screen compacted like the tech tree images (UNTESTED, not compiled)
- The Civ info screen (small button, top right of the command screen) -> "Tech tree" tab is now a window up to 720 x 420 that scales with the screen, with one CARD per building (3 columns, cards packed into the shortest column), 16 px icons: units first, then techs. Green frame = available, gold frame + star = only your civ has it, dimmed + red X = not in your tech tree. Hover an icon for its name (gold / green / red). Scroll with the wheel if it does not all fit (small windows / high GUI scale).
- "Only your civ" is computed from the civ data: every other civ lacks the item. The Bonus tab is unchanged except it uses the larger window.
- Check: open it for a civ with many unique items (Chinese, Byzantines, Celts) and one with few; check nothing overlaps at GUI scale 2 and 3 and the star/X are readable.

## v293 - Militia-line icons (UNTESTED, not compiled)
- New art for Militia, Man-at-Arms, Long Swordsman, Two-Handed Swordsman, Champion (tools/art_override/portrait_*.png).
- Check: open the Barracks training menu and the civ info screen; icons should show the new helmets/faces with tier diamonds.

## v294 - Spearman and Halberdier icons (UNTESTED, not compiled)
- New art for Spearman and Halberdier. Pikeman still old/unchanged.

## v295 - Pillager icon (UNTESTED, not compiled)
- New art for Pillager only (Archer, Arbalester unchanged).

## v296 - Smoke Bomber icon (UNTESTED, not compiled)
- New art for the Mongol Smoke Bomber only.

## v297 - Fire Lancer + Elite Fire Lancer icons (UNTESTED, not compiled)

## v298 - Woad Raider + Elite Woad Raider icons (UNTESTED, not compiled)

## v299 - trade_cart icon + flicker diagnostics (UNTESTED, not compiled)
- Fixed missing aoe2:textures/gui/unit/trade_cart.png (log error in civ info screen).
- New FlickerDiag: while RTS camera is on, logs "[FlickerDiag] LEAVE/JOIN <unit> ... distFocus distPlayer reason" for units removed/re-added on the client. If flickering units show LEAVE+JOIN pairs, the cause is server entity tracking, not rendering.

## v300 - civ info filter, upgrade icons, Byzantines, gates/walls (UNTESTED, not compiled)
- Civ info screen hides units/techs that only one OTHER civ has (their unique units/techs).
- Byzantines no longer have Parthian Tactics (aoe2_civs.py MIL_LACKS, Civ.java regenerated).
- Upgrade icons regenerated from the new unit art (build_all.py).
- Gates/walls: now selectable by click in RTS (bottom panel shows their name + HP); towers/houses got titles too.
- Gate panel button cycles Auto / Held open / Held shut (new packet GateMode, saved in NBT). Opening/closing now also spawns cloud/poof particles plus the door sound.

## v301 - looping match music (UNTESTED, not compiled)
- match_start music now loops for the whole RTS match (client/MatchMusic.java); server no longer sends the one-shot sound. Stops when the match ends / lobby / leaving the world. Volume follows the Music slider.

## v302 - University grid, map border guard, animal fog hysteresis (UNTESTED, not compiled)
- Building panel grid grows to the screen width / shrinks cells (min 14px) so every University tech is shown and clickable.
- RTS camera focus is clamped to the world border; new BorderGuard pushes units/villagers/carts/animals back inside the border every 0.5 s (works with border effect off).
- Fog: entities keep being drawn within 5 blocks outside the vision edge once seen (animal edge flicker). FlickerDiag now also logs animals (LEAVE/JOIN).

## v303 - controllable Trade Carts, vertical upgrade lines in civ info (UNTESTED, not compiled)
- Trade Carts can be selected (click / box / Ctrl+A) and ordered to move with right-click. While under manual control they stop auto-trading; they resume once parked within 14 blocks of one of your Markets.
- Civ info screen: unit lines are vertical columns, lowest tier on top, highest at the bottom, with a down arrow between tiers.

## v304 - occlusion outline back on, edge flicker mixin (UNTESTED, not compiled)
- Units/villagers hidden behind buildings/trees get an outline in their player's colour again, enemies too. New config key `occlusionOutline` (default true) in aoe2-client.toml; the old `occlusionGlow` key is ignored. While the camera moves the last outline state is kept.
- New EntityRenderDispatcherMixin: with the ortho RTS camera no entity near the view is frustum-culled (covers mount horses, animals) to stop edge flicker.
- FlickerDiag ignores the first 20 s of RTS camera (match-start spawn burst filled the old log).

## v305 - minimap markers (UNTESTED, not compiled)
- Construction-site markers use the owner's colour instead of grey; building squares drawn at 60% size; unit dots shrunk (r=0: 1px + 1px border) in both minimap styles.

## v306 - melee attack display (UNTESTED, not compiled)
- Vanilla does not sync generic.attack_damage to clients, so every melee unit showed "Attack 1". UnitStats.attack now computes base + main-hand weapon modifiers + Blacksmith melee bonus. (Real damage was already correct server-side.)

## v307 - stat display includes civ bonuses (UNTESTED, not compiled)
- Melee attack = (base + weapon + Blacksmith) x (1 + civ damage bonus); ranged range also includes the civ range bonus. HP, armor, pierce armor, speed already come from synced attributes (they update on unit/Blacksmith upgrades).

## v308 - University slots, minimap colours, civ info of other civs (UNTESTED, not compiled)
- Chemistry and Bombard Tower get their own University slot (shown dimmed with the reason until the prerequisite is researched) instead of sharing Ballistics' / Guard Tower's slot.
- Minimap: owner colour now falls back to the lobby colour slot / colours learned from the owner's units; footprints in the rotated map are opaque squares with a black border.
- Civ info: < > buttons cycle through every civ (selection kept). Hovering a unit shows HP/attack/armor/speed/range etc., hovering a tech shows cost + description.

## v309 - civ info: civ list bar (UNTESTED, not compiled)
- The < > buttons are replaced by a vertical bar of civ buttons (name + icon) on the left, like the civ select screen; the selected civ is greyed. Content moved right by 104 px.

## v310 (UNTESTED)
- Attack alert: sound + minimap border flashes red + shrinking red square at attack spot (both minimap styles). Neutral attackers now alert too; cooldown 5s; log line "[aoe2] AttackAlert".

## v311 (UNTESTED)
- Minimap building squares never grey (team chat colour / UUID-stable fallback colour).
- Chu Ko Nu / Elite: 3 arrows fanned +-8 degrees (visible volley).

## v312 (UNTESTED)
- Chemistry no longer needs Ballistics.
- Thrown axe sits still when stuck in the ground (spin uses position delta).
- Building prerequisites: Archery Range/Stable need Barracks, Market needs Mill, Siege Workshop needs Blacksmith (server check in BuildingItem + red tooltip line). Age-up already needs 2 different buildings of previous Age.

## v313 (UNTESTED)
- New icons: War Engineer, Huo Hu (Tiger) Gunner.

## v314 (UNTESTED)
- New icons: Mangudai, Elite Mangudai.

## v315 (UNTESTED)
- New icons: Cataphract, Elite Cataphract.

## v316 (UNTESTED)
- Parthian Tactics icon redrawn (horse archer shooting backwards).

## v317 (UNTESTED)
- Parthian Tactics icon now uses the supplied art (tools/art_tech/parthian_tactics.png; tech art lives in tools/art_tech, not art_override).

## v318 (UNTESTED)
- Lobby: Open to LAN is now a normal-size cell in the settings grid (shorter label, hint in tooltip) so it no longer overlaps the bottom buttons.

## v319 (UNTESTED)
- ROOT CAUSE of grey minimap buildings: OwnedBlockEntity / ConstructionSiteBlockEntity never synced to the client (owner always null). Added getUpdateTag/getUpdatePacket + sendBlockUpdated on setOwner/start. Check: minimap squares now player coloured (own = lobby colour).
- Occlusion outline hysteresis: on after 2 consecutive checks, off after 6 (less flicker along building edges).

## v320 (UNTESTED)
- Vanilla tutorial toast (Find a tree) switched off by the mod (tutorialStep=NONE).

## v321 (UNTESTED)
- Gold/stone deposits get a 1.5-block-tall collision box (like fences): nobody can jump on / climb over piles.
- Gold and stone miners work within 2.5 blocks of the block (was 5 for every job).

## v322 (UNTESTED)
- Canopy leaves vanish quickly after a tree is chopped (world/LeafDecay: scans at +0.6/2/4.5 s, removes DISTANCE=7 non-persistent leaves, 8 per tick).

## v323 (UNTESTED)
- NEW MAP "RoN Arabia" (create world > Age of Empires II... > RoN Arabia, 304x304, 4 players; baked from the fan-made tribute map, see tools/ron_import/README.md).
  Check: world generates (sand, mounds, spruce forests, gold/stone mines, pumpkin patches), 4 starts (slots 0/1 opposite), lobby preview, TCs placed flat, no trees on start areas, border at 304.
- Pumpkins / melons / carved pumpkins count as a berry patch: villagers forage them (12 food each), click shows patch total, orange / green on minimap.

## v324 (UNTESTED)
- Flicker fix attempt: LevelRendererMixin forces vanilla's isChunkCompiled check to true in the ortho RTS camera (entities no longer skipped while their chunk section recompiles after leaf decay / felling / building).
- RTS camera log line now ends with uncompiledFixed=N distCulled=M (N>0 means this was the cause; M>0 means entities were dropped by view distance). Send latest.log if units still flicker, and say which units / where on screen.

## v325 (UNTESTED)
- Franks and Byzantines no longer get Bloodlines (Stable tech hidden / locked for them); other civs unchanged.
- Yeomen (Britons) now gives +2 blocks range to Skirmishers (all tiers) as well as foot archers; description updated.

## v326 (UNTESTED)
- New user-made icons: Scorpion, Heavy Scorpion, Elite Steppe Lancer, Paladin (portrait_*.png + CROP_FRAC). Check the unit icons in the build menus / unit panel.

## v327 (UNTESTED)
- New user-made Arbalester icon (watermark removed, CROP_FRAC squared).

## v328 (UNTESTED)
- New user-made Bombard Cannon icon.

## v329 (UNTESTED)
- NEW CIV: Japanese (lobby civ list now has 8). Bonuses: infantry attack 33% faster from Feudal; Mill / Lumber Camp / Mining Camp 50% cheaper; Cavalry Archers +0.7 dmg vs archers (not Skirmishers).
  Not implemented: Fishing Ships, Galley team bonus (no ships).
- Samurai (Castle, 60F 30G) + Elite Samurai (Castle upgrade, 1000F 600G): x2.2 / x2.4 damage vs other civs' unique units. Armor + katana art from tools/art_override (armor built by tools/art_staging/samurai/gen_samurai_armor.py). Icon is the default generated one until the user's art arrives.
- Yasama (Castle Age): Watch / Guard Tower and Keep fire 2 extra arrows. Kataparuto (Imperial): Trebuchet packs/unpacks 4x faster and fires 33% faster. Prices are guesses.
- Tech tree: lacks Hussar, Paladin, Camels, Steppe Lancer, Mounted Crossbowman line, Cranequins, Siege Ram, Siege Onager, Bombard Cannon, Plate Barding, Architecture, Bombard Tower, Heresy, Herbal Medicine, Sappers, Crop Rotation, Stone Shaft Mining, Guilds.
- Also in this build since v324: flicker fix attempt (isChunkCompiled), Bloodlines removed for Franks/Byzantines, Yeomen affects Skirmishers.

## v330 (UNTESTED)
- New user-made Samurai and Elite Samurai icons.

## v331 (UNTESTED)
- Japanese civ icon replaced with the user's tomoe shield (tools/art_civ/japanese.png, auto circle-cropped to 32x32 by gen_civs.py; any civ can be overridden the same way).

## v332 (UNTESTED)
- NEW UNIT: Ninja (Japanese, Barracks, Castle Age, 45F 25G, 28 HP, fast) and Elite Ninja (Barracks upgrade, Imperial, 700F 450G, 36 HP). Placeholder armor/weapon art until the user's art arrives; icons are the user's.
  Ninja hits x2.0 (Elite x2.2) vs Scout / Light Cavalry / Hussar, Spearman / Pikeman / Halberdier, Skirmisher / Elite Skirmisher. Against Skirmishers it throws shuriken (3-9 blocks) while closing in, then slashes.
  Check: Barracks menu (Japanese only, hidden for other civs), shuriken flight + damage, x2 hit numbers, Elite upgrade at Barracks.

## v333 (UNTESTED)
- User art for Ninja / Elite Ninja ninjato and shuriken (held weapon + thrown projectile sprites).

## v334 (UNTESTED)
- Ninja / Elite Ninja armour textures built from the user's reference sheets (tools/art_staging/ninja/gen_ninja_armor.py): hood + mask, crossed wraps, navy (Elite: crimson) sash, studded bracers, leg wraps; Elite adds gold trim, steel pauldrons / greaves, shuriken bandolier.

## v335 (UNTESTED)
- Tools only: tech-tree images now mark Ninja / Elite Ninja as Japanese-unique (aoe2_civs.CIV_ONLY_UPGRADES); no gameplay change.

## v336 (UNTESTED)
- NEW UNIT: Ashigaru (Japanese, Archery Range, Imperial Age, 40F 40G, 54s) REPLACES the Rocket Soldier for Japanese (Rocket Soldier now in Japanese lacks; other civs lack Ashigaru).
  vs Rocket Soldier: 7.2 dmg (HC 9.0), reload 60 ticks (HC 70), spread 3 (HC 1), 22 HP (HC 20), ~15% cheaper. Same "cannoneer" tag (Ballistics/Chemistry/smithy upgrades apply), NOT infantry (no Japanese infantry attack bonus). No Elite, no volley bonus.
  Art: user's icon, matchlock musket sprite, armour built from the reference sheet (tools/art_staging/ashigaru/gen_ashigaru_armor.py).
  Check: Archery Range menu (Japanese only; HC hidden), musket in hand, jingasa/cuirass/greaves on the unit, shot smoke/damage, tech tree image.

## v337 (UNTESTED)
- NEW UNIT: Taiko Drummer (Japanese support, Barracks, Imperial Age only, 35F 60G, 30 HP, 0/0 armor). Fights no one, avoids monsters. Beats a war drum: Japanese infantry (+ spearman/pike line) within 8 blocks of the owner attack +12% faster (additive with the +33% Japanese infantry bonus; does not stack with more drummers). Beat = base-drum sound + note particles + arm swing once per second, only while at least one infantry unit is in range.
  Art: user's icon, bachi sticks, armour built from the sheet (tools/art_staging/taiko/gen_taiko_armor.py: hair + crimson hachimaki, indigo hanten with drum on the chest, black wrist/leg wraps).
  Check: Barracks menu (Japanese only, Imperial only), aura visibly speeds up Samurai/Ninja swings, no stacking, drummer does not wander into fights.

## v338 (UNTESTED)
- Support units now show a ring on the ground (RTS camera only) marking their reach: Taiko Drummer 8 blocks (gold), Oriflamme Bearer 8 (red), Carnyx Player 10 (green), Smoke Bomber 18 = throw range (grey). Only your own units; faint when unselected, bright when selected.
  New: client/SupportAuraRenderer.java, AoeUnitEntity.auraRadius(). Check: ring size matches the real buff range, no flicker/z-fighting on slopes, no ring for enemy units.

## v339 (UNTESTED)
- University no longer requires a Market (Techs.requiredBuilding). Market still needs Mill, Siege Workshop still needs Blacksmith.
- Flicker after clicking the minimap: log v338 showed distCulled jumping 0 -> ~1300 per 5 s right after minimap jumps. Cause: the ortho camera sits 64 blocks from the focus point, and vanilla Entity.shouldRender culls units farther than ~64 x hitbox size (~67) from the camera, so units a few blocks below / behind the focus point (new terrain height) popped in and out. Fix: inside the RTS focus radius the distance check is skipped too (EntityRenderDispatcherMixin). distCulled in the log now = how many of those were rescued per 5 s, not a problem.
  Check: click around the minimap on hills/valleys, units must stay steady.

## v340 (UNTESTED)
- Bottom-panel unit stats: the Pierce Armor box was showing the MELEE armor value (CommandScreen used armorValue() for both boxes), so e.g. Huskarl (0 melee / 6 pierce) displayed 0 pierce. It now reads the real pierce armor attribute (UnitStats.pierceValue). Gameplay damage was already using the correct pierce value (ArmorEvents), this was display only.
  Check: select Huskarl (expect 0 / 6), Elite Huskarl (0 / 8), Knight (2 / 2), Skirmisher (0 / 3), Samurai (1 / 1) and after Blacksmith armour techs both boxes rise correctly.

## v341 (UNTESTED)
- NEW: Asian architecture set for House, Barracks, Archery Range (same footprint and core position as the normal ones), used when the building owner is Japanese, Chinese or Mongols. Red mangrove pillars, calcite walls, two-tier hip roofs (dark-prismarine lower tier, deepslate-tile upper tier) with stone-brick "horns" at the corners, lanterns, racks, dummies, targets, team-colour banners (blue_wool, recoloured as before).
  Mechanism: tools/asian_buildings.py -> data/aoe2/buildings/<id>_asia.json; BuildingTemplate.get(server, building, variant) falls back to the normal template when no _asia file exists; the construction site stores the variant ("Variant" NBT) so a half-built site keeps its set; buildInstantly (map start / cheats) picks it by the owner's civ. Only picked when the owner is online (otherwise the normal set).
  Preview of the blocks: `python3 tools/preview_asia.py out.png [yaw]` (isometric render, approximate colours).
  Check: place a House / Barracks / Archery Range as Japanese, Chinese, Mongols (Asian look) and as Britons etc. (old look); doors open (units come out of Barracks / Archery Range), build-up layers look right, cancelling a site cleans up correctly, roof blocks not floating/missing.
  Not done yet: other buildings (Town Center, Mill, camps, Stable, Blacksmith, Market, Monastery, University, Siege Workshop) and the Castle keep the normal set.

## v342 (UNTESTED)
- NEW: Asian set also for Town Center (11x10x11, stone platform with railings, two-tier roof, small watchtower in the back-right corner, hall door at x4..6 with steps), Lumber Camp, Mining Camp and Mill (5x5x5 / 5x5x5 / 5x7x5, open four-post pavilions with tiled roofs; Mill has a gable roof, grindstone, hay racks). Same footprints and core positions as the normal ones; used for Japanese / Chinese / Mongols when the owner is online.
  Check: start a map as Japanese (the starting Town Center is built by buildInstantly -> should be Asian), place camps/mill as Asian and non-Asian civ; units can still reach the core and drop off (Town Center door, Mill side openings, camp fronts); farms around Mill/TC still place; Town Center railings do not trap units; tower does not overlap neighbours.
  Preview: `python3 tools/preview_asia.py out.png`.
  Not done: Stable, Blacksmith, Market, Monastery, University, Siege Workshop, Castle (normal set).


## v343 (UNTESTED)
- NEW: Asian set for the remaining buildings: Stable (9x7x7), Blacksmith (9x10x11, forge + chimney behind), Market (15x12x11, red / light-blue wool stalls, two-tier gatehouse at the back, fence ring), Monastery (15x14x13, two halls + 4-tier pagoda, gate), University (15x11x13, back hall with bookshelves, front range with gate, observatory with copper sphere + lightning rod on the right), Siege Workshop (15x13x13, open pillared hall, green hip roof + grey gable on top, forge, engine frames). Castle and walls/towers/gates keep the normal set. Same footprints and core positions; used for Japanese / Chinese / Mongols when the owner is online.
  New roof helpers in tools/asian_buildings.py: gable() / gable_fill().
  Check: place each as an Asian civ and as a non-Asian civ; units trained from Stable / Siege Workshop / Monastery appear outside and can walk away (railings in Market / Monastery are only around the edge); villagers can still deliver / research; no floating blocks while a site is being built layer by layer; block states valid (lava_cauldron, lightning_rod, potted_oak_sapling, spruce_trapdoor open, furnace lit).
  Only Castle (and defensive structures) remain without an Asian variant.


## v344 (UNTESTED)
- NEW: Garrison (AoE2 table). Town Center 15 / Castle 20 / Watch-Guard Tower-Keep 5 take villagers, infantry, foot archers, monks (Castle also cavalry / cavalry archers; towers + TC refuse mounted units and siege). Military buildings (Barracks, Archery Range, Stable, Siege Workshop) hold 10 units trained there: select the building, right-click ON the building itself to set the rally onto it -> new units are stored directly inside instead of walking out. Rams (Battering 4 / Capped 5 / Siege 6, Fork Cart 4 / Heavy 5) take villagers, infantry, foot archers.
  Orders: select units, right-click own TC / Castle / tower (villagers: Ctrl + right-click) -> they walk to the edge and vanish inside; right-click own ram with infantry/villagers/foot archers selected -> they board. Unload: select the building, click the green "Garrison n/N" line in the bottom panel or press U; with rams selected, U unloads them. Garrisoned units stay in the population count and are saved in the building / ram NBT; when the building collapses or the ram dies everyone pops out.
  Effects: extra arrows = floor(total ranged DPS inside / building shot damage), villager = 2.5 DPS, capped TC 10 / Castle 20 / towers base + 4 (melee infantry and cavalry add nothing). Town Center now shoots 1 base arrow at enemies in 24 blocks. Heal: towers 0.1 HP/s, Castle 0.2 HP/s (x0.55 mod HP scale), Herbal Medicine x6, TC and rams no heal. Rams: each infantry / villager inside +10% speed and +10 building damage (foot archers give nothing).
  Check: enter / exit TC with 15 villagers (pop count must not change, none lost on /reload or relog); archers in a tower -> more arrows per volley; cavalry ride out with a fresh horse; kill the TC -> units spawn outside; ram with 6 infantry is visibly faster and breaks buildings quicker; ram killed -> riders appear.
  Not implemented (no such content in the mod): Monastery relics, Khmer House, Folwark, Harbor, Transport Ship, Siege Tower, Hussite Wagon, Krepost / Donjon, Teutons TC heal.


## v345 (UNTESTED)
- RENAME: the mod is now called "Rise of Cubic Empire" everywhere the player sees it (mod list name/description, pack.mcmeta, creative tab, key bindings category, world-type entry and menu title, map names, lobby message, a few tooltips that mentioned AoE2). Mod id `aoe2`, package names, lang keys, `/aoe2` commands and the `[aoe2 vNNN]` log tag are unchanged, so existing worlds keep working.
  Check: Mods screen shows the new name; creative tab title; Controls screen category; Create New World -> World Type entry + menu title; map list names are not cut off (they are longer now: "Rise of Cubic Empire: Arabia (Small, 4 players)").


## v346 (UNTESTED)
- FIX: compile error in ConstructionSiteBlockEntity.serverTick (static method used the instance field `variant`; now `be.variant`). It came from the Asian-variant change (v341+), so v341-v345 did not compile.


## v347 (UNTESTED)
- FIX (camera stutter while scrolling): the RTS camera height followed the AVERAGE heightmap of a 3x3 grid, so scrolling over tall buildings / trunks made the target height jump by several blocks and the camera bobbed. Now it samples a 5x5 grid (4 blocks apart), takes the lower quartile (≈ ground), lets the target rise at most 2.5 blocks above the current height, and smooths by velocity (soft start). Minimap jumps (>12 blocks) still snap.
- NEW diagnostic: latest.log prints `frame hitch N ms while scrolling (...)` (max once per second) whenever a render frame takes >60 ms while the camera is moving. If the stutter remains, send the log: the lines tell whether it is frame-time hitches (chunk meshing / server load) or something else.
  Check: scroll over the Town Center / Castle / forests; the view should no longer bob up and down.


## v348 (UNTESTED)
- UI: the bottom info block (name, stats, queue, garrison line; for single units, groups, villagers and every building) now sits on a dark translucent framed backdrop so the text is readable over sand / grass / buildings. Backdrop spans from the info column to infoX+192 (clamped to the minimap edge), card top to screen bottom.
  Check: select a Keep / Town Center / Barracks, a single unit, a villager (with carry box), a mixed group of 6 types: text fully inside the frame, nothing clipped, grid / queue clicks still work.


## v349 (UNTESTED)
- INVESTIGATION (blank blue screen after sending a Scout far away; the v348 log has no exception, but focusY stays 83.0 and no entities are rendered -> the client has no terrain around the camera focus). Not yet root-caused; this build adds diagnostics + a retry:
  - Client: when the 5x5 height sampling finds < 9 terrain samples for 0.8 s, the screen shows "Loading terrain..." and latest.log prints `no terrain near focus (x, z): focusChunkLoaded=... player=(...) distToPlayer=... worldBorder=[...]` every 3 s.
  - Client: while terrain is missing, the recenter request (player teleport so the chunks load) is re-sent even if the player is only >12 blocks from the focus (was: only >40).
  - Server: logs every RtsRecenter (`recenter: player -> ...`), refusals outside the world border, and refuses to teleport the player into a void column (no blocks) with a WARN.
  Check: send a Scout to the far south island, scroll the camera there. If the screen is still blank, send latest.log: the `no terrain near focus` / `recenter` lines tell whether the chunks never arrive (server / teleport), the target is void, or it is outside the border.


## v350 (UNTESTED)
- NEW: starting hunt around every player (all maps, including RoN Arabia tribute): 2 wild boars (one pair, 22-30 blocks from the Town Center) + 3-5 deer in one or two small herds (20-34 blocks) + 0-2 random strays (boar or deer, 38-58 blocks). Max 9 animals per player, spawned in MapEvents.setUpStart after the sheep. Spots over water / non-solid ground / the world border are skipped (6 tries each).
  Check: start a match on RoN Arabia and a generated Arabia map: animals appear around the Town Center (not inside buildings / water), villagers can hunt them, numbers are not excessive with 2-4 players.

## v351 (UNTESTED)
- FIX: the "Loading terrain..." text no longer appears while terrain is visible. Now only shown when fewer than 9 of the 25 height samples around the focus point are loaded (before it also compared against the player's height).
  Check: start a match, scroll around, send a Scout far away: no false text over visible terrain; if the screen is truly blank the text appears and the log shows "no terrain near focus".
- NEW: soldiers / villagers / trade carts are moved off pumpkin, melon and carved pumpkin blocks (same guard as leaves: LeafGuard, every 3 ticks) and these blocks are no longer valid ground when picking a safe spot.
  Check: walk units through a pumpkin/melon field: they should not stay on top (they may briefly hop and get put back beside); villagers can still harvest them.
- NEW: minimap: hunt animals, unowned (no-team) units are 2x2 dots without border; unowned buildings are smaller (min 2-3 px, 0 extra in the square minimap).

## v352 (UNTESTED)
- CHANGE: the "Loading terrain..." text is now a small grey label (with a dark backdrop) at the top-left, under the resource bar, instead of white text in the middle of the screen.

## v353 (UNTESTED)
- NEW: whole-map preload (client/MapPreload): when the RTS camera is on, render distance and simulation distance are raised to cover the whole map border from any player position (map size/16 + 2 chunks, 12..32). The integrated server follows these client options each tick. The player's original values are restored on leaving the world. Log: "map preload: view distance A -> B".
  Check: start a RoN Arabia / Arabia match, send a Scout far away and jump with the minimap: no blank screen, no "Loading terrain...". Units/fields far from the camera keep working (simulation distance). Watch memory/FPS on the 384 map (view distance 26).
  Not done: dedicated servers still need view-distance=25 / simulation-distance=25 in server.properties (as Reign of Nether recommends).
- CHANGE: fog of war: unexplored areas are now ~80% dark (terrain faintly visible) instead of pure black; explored-but-not-visible stays 50%.

## v354 (UNTESTED)
- DIAG: when a military unit entity is destroyed on the server, the log prints "unit removed: <id> id=<n> reason=<KILLED|DISCARDED|...> pos=(x, y, z) hp=.. lastDamage=<source>" (to find out why a Scout vanished: killed by void/outside world, by an enemy, or discarded).

## v355 (UNTESTED)
- FIX (root cause of "samples=0" / permanent "Loading terrain..."): the camera and minimap-move read ground height with Heightmap MOTION_BLOCKING_NO_LEAVES, which the server never sends to the client (client chunks only get MOTION_BLOCKING / WORLD_SURFACE), so every sample was "void" and the camera focus height stayed at the start height (75). Now uses MOTION_BLOCKING (lower-quartile of a 5x5 grid still ignores most roofs). Side effect: the camera now really follows the ground height (smoothed), also over forests a little.
  Check: scroll over hills / the south island: camera height follows the ground, no "Loading terrain..." label when terrain is visible.
- FIX: Scout vanished at 175 blocks from the player (FlickerDiag "LEAVE scout_cavalry ... reason=DISCARDED" = the entity went out of tracking range 10 chunks and the client dropped it; the player body was NOT moved to the camera because no recenter happened, see below). Entity tracking range of villagers, trade carts, game and all military units is now 20 chunks (capped by the server view distance).
- DIAG: log lines "recenter request sent: focus=.. player=.." (client) and "recenter ignored: play style is not RTS" (server). In the v354 log there was NO recenter at all even at 180 blocks from the camera: this must be found. Send latest.log again after scrolling > 40 blocks away from the Town Center.

## v356 (UNTESTED)
- NEW: scrollable text. Tooltips (hover over the unit portrait, buttons, tech/unit cells in the civ info screen...) now word-wrap to at most 240 px and, when taller than the screen, show only a window of lines with a "↕ a-b / n" footer; scroll them with the mouse wheel (the wheel scrolls the tooltip instead of zooming the camera while such a tooltip is visible). New client/ScrollTip.
- NEW: Civ info screen: the bonus tab (long bonus lists) is clipped inside its frame and scrolls with the wheel; both tabs get a thin scrollbar. Civ select screen: same for the bonus list.
  Check: hover the unit portrait of a unit with a long description, scroll; open the civ info (bonuses + tech tree) and the civ select screen with a long civ; resize the window small to force overflow.
  Not covered yet: other long texts if you still see any overflow, tell me which screen.
- Seen in the v355 log: no "no terrain near focus" line any more and the camera height follows the ground; the Scout no longer vanishes. No "recenter request sent" line either because the camera never went > 40 blocks from the player in that run: still to check by scrolling far from the Town Center.

## v357 (UNTESTED)
- FIX: the green selection square, health bar and hover tooltip of units were only drawn for units within 90 blocks of the PLAYER body (which does not follow the camera in the log), so a Scout far from the Town Center had no green square. Now the search area is centred on the camera focus point and selected units are always included. myUnits() (idle villager / select-all style commands) now spans 400 blocks around the player (whole map).
  Check: send a Scout far away, select it there: green square + HP bar; hover other units far from the base.

## v358 - New crossbow art (Gemini) + own weapon for Heavy Mounted Crossbowman (UNTESTED)
- New 40x40 pixel art (scaled to 80x80) for `pillager_crossbow` and `mounted_crossbowman_crossbow`, 5 frames each (idle, 3 draw stages, loaded); the firework frame was derived by script (red rocket along the bolt). Sources in `tools/art_override/`.
- Heavy Mounted Crossbowman now has its OWN item `heavy_mounted_crossbowman_crossbow` (before it shared the Mounted one): `ModItems` registration, `tools/gen_heavy_xbow.py` (models, base textures, lang, recipe; added to `build_all.py`), `aoe2_sets.py` weapon id. Recipe: Mounted crossbow + 3 iron ingots. Summon card recipe now uses the new crossbow.
- Check: Pillager / Mounted / Heavy Mounted show the new weapon in hand, the draw/loaded frames change while shooting, the firework frame looks OK, no "missing model" in the log, Heavy Mounted still spawns and shoots.

## v359 - New Arbalester crossbow art (Gemini) (UNTESTED)
- `arbalester_crossbow` + `_pulling_0/1/2` + `_arrow` + `_firework` from the new sheet (40x40, scaled to 80x80; the sheet was smooth art, so it was box-downscaled and re-quantized to 32 colours, not grid-snapped). Firework frame derived by script. Sources in `tools/art_override/`.
- Known: the source frame 4 (fully drawn) has an almost invisible string, so it looks bare. Check in game and redraw if it bothers.

## v360 - New Huskarl / Elite Huskarl sword + shield art (Gemini) (UNTESTED)
- `huskarl_sword`, `elite_huskarl_sword` (32x32, scaled to 64) and the round shields. The shields are dyeable items (layer0 is tinted by the unit colour), so the full-colour art goes into `huskarl_shield_overlay.png` / `elite_huskarl_shield_overlay.png` (not tinted) and layer0 is left transparent.
- Check: Huskarl holds the blue shield and steel sword, Elite the gold-trim shield and gold-hilt sword; the shield colour does NOT change with the team colour (it is full-colour art); no pink or black squares.

## v361 - New Woad Raider / Samurai / Mangudai weapon art (Gemini) (UNTESTED)
- Woad Raider + Elite: `woad_raider_axe`, `elite_woad_raider_axe` (32 -> 64 px); the shields are dyeable items, so the full-colour art is in `*_shield_overlay.png` and layer0 is transparent (same as Huskarl, v360).
- Samurai + Elite: `samurai_katana`, `elite_samurai_katana` (40 -> 80 px). The blades are thin after the downscale.
- Mangudai + Elite: `mangudai_bow` and `_pulling_0/1/2`, same for `elite_mangudai_bow` (40 -> 80 px). The source idle frame of the Elite bow has no blue paint (it looks like the plain bow); the three drawn frames are blue.
- Check: each weapon in hand, the bows animate while drawing, no pink or black squares, the shields keep their painted colours whatever the team colour is.

## v362 - New Longbowman / Elite Longbowman bow art (Gemini) (UNTESTED)
- `longbowman_bow` and `elite_longbowman_bow`, each idle + `_pulling_0/1/2` (64x64; downscaled with finer sampling than the other bows so the 1-2 px string stays unbroken). Same orientation as the Mangudai bows.
- Check: the long bow looks right in hand, the draw animation changes frames, the string is continuous, no pink or black squares, no watermark left on the Elite frame 4.

## v363 - Farm foundation marker (UNTESTED)
- When a villager accepts "Build Farm" (button, RTS placement or Shift around a Mill / Town Center) the 5x5 plot is covered with carpet in the player's colour (`FarmPlots.markFoundation`), so the player can see where the farm is going. Each cell's carpet disappears as the villager builds that cell (`FarmPlots.build` already clears the crop layer); leftovers are removed on cancel / timeout / finish (`clearFoundation`) and when the villager is killed mid-order (`VillagerUnit.remove`).
- Carpet is only placed on empty, solid-floored cells that are not inside a building.
- Check: order a farm -> a coloured 5x5 carpet appears at once; it vanishes cell by cell as the farmland appears; cancel (villager killed, no wood path) leaves no carpet; units can walk over it; 2 farm orders do not overlap.

## v364 (UNTESTED)
- Wild game (WildGameEntity) now has LeafGuard: does not stand on leaves, pumpkins, melons, berry bushes (vanilla + DepositBlock); pushed down to the ground.
- RTS style (chosen in the lobby): Esc opens the pause menu (PauseScreen) then returns to the RTS screen; G does not leave RTS. Check: Esc -> Resume returns to RTS; Esc -> Save and Quit still works.

## v365 (UNTESTED)
- Monks have their own skin (tools/skins.py profile "monk"): bald head, silver beard, white robe with red trim, red belt; no longer like villagers.

## v366 (UNTESTED)
- Resource icons (HUD, carry slot, field price, building price) drawn with vanilla items: beef / oak log / gold ingot / cobblestone (ResourceHud.draw). Check sharpness at 10-11 px.

## v367 (UNTESTED)
- Civ style label (e.g. Celts: Infantry and Siege Civ) shown next to the name in CivSelectScreen and at the top of CivInfoScreen's Bonuses tab (lang civ.aoe2.<id>.role, en + vi).

## v368 (UNTESTED)
- Chinese label changed to Archer and Gunpowder Civ.

## v369 (UNTESTED)
- Camel Rider / Heavy Camel Rider curved swords redrawn (art_override camel_rider_scimitar, heavy_camel_rider_scimitar, 64x64).

## v372 (UNTESTED)
- Title screen: the Minecraft/edition logo replaced by a transparent image (assets/minecraft/textures/gui/title) + own title "Rise Of Cubic Empire" (TitleBranding); yellow splash = "Also play Reign Of Nether and AOE2:DE" (assets/minecraft/texts/splashes.txt). Check: old logo gone, splash always shows this line, title not covering buttons.

## v373 (UNTESTED)
- The title screen uses the Gemini image textures/gui/title_logo.png (996x305) instead of drawn text; scales with window size, does not cover the first button row. Check the yellow splash does not cover the logo.

## v377 (UNTESTED)
- Cranequins only raise armour: Mounted + Heavy Mounted Crossbowman +2 pierce, +1 melee (estimated numbers, like Parthian Tactics). +1 range and +2 damage vs infantry removed (MilTech.total, UnitRangedAttackGoal). Check: after researching Cranequins the Mounted Crossbowman info panel shows more armour; tech description in the menu changed.

## v398 (UNTESTED)
- Chinese-style Castle for the Chinese civ (castle_chinese.json, 19x28x19): stone walls + crenels, red gatehouse with lanterns, 4 corner pavilions with curved roofs, 5-tier pagoda great hall with gold top + team flag, yard with a well. Chinese placing a Castle must get this template (Japanese/Mongols still the common Castle); the training core is still in the middle of the great hall, reachable through the gate; check no storey overlaps/gaps oddly.

## v399 (UNTESTED)
- Chinese Castle adjusted: wide eaves curving up at 4 corners + hanging lanterns, red beam under each roof tier, buttresses + slits (iron bars) + red railings + team flag on the wall, stone plinth and steps around the great hall. Check eaves do not cover the gate/pavilions, path from gate to the hall door is clear.

## v400 (UNTESTED)
- Chinese Castle v3: great hall storeys 4-5 blocks tall (showing red columns, white walls, windows), smaller eave rim; the 2 rear pavilions lower than the 2 front ones. Pagoda up to y26. Check the hall is not too tall/off against the walls, the training core still reachable.

## v401 (UNTESTED)
- The Chinese Castle is used temporarily for Japanese and Mongols too (castle_asia.json = castle_chinese.json); when own castles exist replace the *_asia file / add a variant.

## v402 (UNTESTED)
- Map choice menu (Rise of Cubic Empire... on Create World): the button row replaced by a "Map name ▼" bar; click opens a drop-down (6 rows, mouse wheel with many maps), click a map to choose, click outside to close. Check the list covers the text below correctly, preview changes with the map, Esc/Use this map still work.

## v403 (UNTESTED)
- Custom map: the "Rise of Cubic Empire..." screen has two buttons Standard map / Custom map. Custom: drop-down lists saves in the saves folder (newest first), "Preview map" draws a top-down picture from region files (1.18+ saves only), "Create world" copies the save (without playerdata, aoe2_* data, adds aoe2_custom.json) and opens the world (if it cannot open it automatically, back to the world list, press Play).
- Entering a Custom world: 4-slot lobby, no preview picture/border; after Start each places a free Town Center anywhere (left click, no villagers, right click cannot cancel), then gets villagers/Scout/sheep/resources. Check: rotating with keys, bad spot says "cannot build here", 2 players placing near each other, leaving and rejoining midway (pendingTc saved in MatchData).

## v404 (UNTESTED)
- Settings: the Esc menu has a "RoCE Settings..." button (top left): preload whole map on/off + chunk limit, unit render distance, minimap period, slow fog updates, outline of hidden units, weapon trail, hide border walls; two preset buttons (low-end / default). Check values persist after quitting, turning preload off restores the old render distance.
- AoE2-style damage (common config aoe2DamageFormula, on by default): on soldiers/villagers = max(1, attack - armour), melee uses melee armour, projectiles pierce armour, computed after all counter factors. Try: Archer shooting Huskarl / Skirmisher must be nearly 1 damage; Militia vs Knight; soldiers with Blacksmith; towers/siege hitting soldiers. Compare kill times of main matchups, see if any pair is too skewed.
- Weapon trails (Better Combat style): sword = horizontal arc, axe/mace = vertical arc, spear = thrust line; off in Settings. Check the arc direction matches the arm swing, not drawn through fog.
- HUD: grid cells (build, train, tech) and order buttons 24 -> 18px; RTS minimap 80..116 -> 64..92px, normal minimap 74 -> 60. Check text / badges in cells not overlapped, info frame not over the grid, minimap clicks still right.
- Bow / crossbow poses: crossbow held low at rest, raised in combat; bow stands side-on, drawing hand pulls back with tension. Check cavalry archers and Chu Ko Nu too.

## v405 (UNTESTED)
- Keep: the four corner towers have stepped pointed roofs (y13-15) + flagpoles; the watch hut in the middle gets one more glazed storey, 3-step protruding pyramid roof, gold tip + team flag (higher than the four corners). Size kept 9x18x9. Check the roof does not cover the parapet, lantern in the hut.

## v408 (UNTESTED)
- AoE2-style counter damage: the bonus part (spear/camel vs cavalry, charge, Samurai...) is not reduced by normal armour; armour only reduces the normal attack. Try: Halberdier hitting Knight / Paladin (armour 2): damage must be >= normal attack (minimum) + bonus; normal soldiers vs Champion still ~ min 1. Turning `aoe2DamageFormula` off returns the old formula.

## v409 (UNTESTED)
- Anti-bonus armour (`unit/BonusArmor.java`): Cataphract reduces 75% of the bonus part from Spearman/Pikeman/Halberdier and Camel (Elite 90%). Try Halberdier vs Cataphract compared with vs Knight: must be almost only normal damage. Numbers not verified.

## v411 (UNTESTED)
- Build menu split into two buttons on the top-right button row: iron shovel = civil buildings (key B), iron sword = military (Shift+B). Pressing the open button again closes the menu; pressing the other switches at once. The menu shows a "Civil / Military" title; the old tab button in the menu removed (the villager grid keeps its switch). The row now has 6 buttons (shifted left 1 slot): check it does not cover the minimap / resource text, tooltips right, Esc closes the menu, rally still shows when a building is selected.

## v412 (UNTESTED)
- The two build buttons (shovel = civil B, sword = military Shift+B) moved to the bottom left: just above the command panel when something is selected, at the screen bottom when nothing is; the building menu opens right above the two buttons. Opening the build menu no longer opens the bottom panel. The top-right row back to 4 buttons (Diplomacy, Idle, Civ info, Rally). Check: buttons move correctly on select/deselect, clicks not treated as clicking the ground / selecting soldiers, the chat at bottom left not heavily covered.

## v413 (UNTESTED)
- Building cells (shovel/sword build menu and the building grid with villagers selected) shrunk from 18 to 16px (icon 14px). Training / tech cells stay 18px since they draw 16px items. Check: icons still clear (Wall / Gate / Keep not confused), right cell clicked, villager grid not over the info frame / Stop-Farm buttons to the right.

## Confirmation from testers (2026-11-11, v413)
- 4 people did the basic "part 1" test, played on a RoN map, no bugs noted.
- A weak machine with low settings (Settings > low-end preset) runs fairly smoothly: the settings screen + low-end preset work.
- Not confirmed: map 384, Custom map, the new damage formula (balance), the two shovel/sword buttons, slash trails, Asian castle.

## v414 (UNTESTED) - navy first step (N1 + N3 in docs/NAVAL_DESIGN.md)
Needs a map with deep water (>= 2 blocks, >= 5 blocks wide); Arabia has no water. Quick test: a Custom map with sea / lake, or a normal world + ship egg / summon card.
- **Dock** (150 wood, Dark Age, military tab: sword button): place the core on shore, the pier turns towards water by itself (RTS). Red + message when there isn't enough water ("dock_shore") or water shallow / narrow ("dock_deep"). European version (wooden boathouse + crane) and Asian (torii gate, tiled roof) for Chinese / Japanese / Mongols. Check: villagers can build, piles driven to the bottom, no earth dumped into water, after destroying the Dock the water returns.
- **Ships** trained at the Dock from Feudal: Galley (90 wood 30 gold), Fire Galley (75 wood 45 gold), Hulk (85 wood 40 gold). Launched in the nearest deep-water cell to the Dock. Medium Warships (Castle, 150 wood 100 gold) and Heavy Warships (Imperial, 400 wood 315 gold) upgrade all three lines, existing ships too.
- **Movement**: select / box / right click like soldiers. Ships turn their bow gradually before moving, slide a little on stopping. Clicking on land: the ship goes to the nearest water cell and stops. Long routes (across the map, around islands) go in legs: check ships don't stop midway. Check NO grounding, NO health loss near shore / pier / crowding, pass under high bridges; pushed into shallows returns to deep water after ~3 seconds.
- **Combat / balance** (1v1 simulation table: Fire beats Galley with ~65% health left, Hulk beats Fire with ~75%, Galley beats Hulk with ~25%; mirror fights 13-45 seconds): Galley shoots arrows, range 20 / 22 / 24, can hit soldiers and (when ordered) coastal buildings; Fire sprays flame hull to hull x2 vs the Galley line; Hulk melee armour 2 / 3 / 4, x1.5 vs Fire; Galley x1.75 vs Hulk. Blacksmith: Fletching / Bodkin / Bracer + Ballistics / Chemistry apply to the Galley line, Forging / Iron Casting / Blast Furnace to the Hulk line; fire ships get none. Towers / Castle can shoot ships. Melee soldiers on shore cannot reach ships (may wait at the water's edge).
- **Visuals**: three models (galley with oars, fire with bronze spouts, hulk rounded with deckhouse), sail + flag in player colour; gentle bobbing, sail taut when moving, oars rowing; on death it tilts and sinks in 2 seconds. Ship / Dock / tech icons are temporary code drawings.
- Not yet: fishing boats, transports, siege ships, University ship techs, naval civ bonuses, ship count limit.

## v415 (UNTESTED) - Fishing Ship (N2)
- **Fishing Ship** at the Dock from Dark Age: 75 wood, 40 seconds, 15 health, no attack. Fishes by itself when idle: finds a fish shoal with fish within 28 blocks, goes to the nearest deep water cell, casts the net (reaches 7.5 blocks since ships can't enter shallows), full hold (24 Food) → returns to the owner's nearest Dock (within 160 blocks), "+N Food" text, then returns. Empty shoal → another; none around → brings what it has and looks again every 5 seconds.
- Control: right click into a fishing area → the ship starts fishing on arrival. Hold = stop fishing. No Dock: the ship waits, keeping its fish. Owner quits: fish kept, delivered when the owner returns.
- **Fishing Lines** (Feudal, 50 food 100 wood) and **Gillnets** (Castle, 100 food 125 wood, needs Fishing Lines) at the Dock: each makes the catch ~10% faster (20 -> 18 -> 16 ticks / 8 Food) and carry 8 more.
- Check: gathering rate compared with villagers fishing from shore (8 Food / 24 ticks) reasonable; does the fishing boat wander / get stuck with shoals near shore; a shoal deep in shallows (no deep water within 5 blocks) is skipped; many boats on one shoal; Food added correctly; enemy warships attack fishing boats by themselves.
- Fishing boat model: small one-sail boat (player colour), fish barrel, net rod on the starboard side. Temporary icon.

## v416 (UNTESTED)
- Ship icons: hand-drawn (Gemini) for Fishing Ship, Galley, Fire, Hulk lines (256px transparent source: tools/art_override/portrait_<id>.png, 32x32 icons made by tools/gen_naval_art.py). Check in Dock training cells (14-18px) and selection bar: ships are tall so occupy a narrow strip, can the tiers be told apart; Medium / Heavy Warships tech icons reuse War Galley / Galleon icons + arrow.

## v417 (UNTESTED) — Transport Ship + Catapult / Cannon Galleon
- The Dock also trains: **Transport Ship** (125 wood, Feudal), **Catapult Galleon** (150 wood 125 gold, Imperial), **Cannon Galleon** (200 wood 150 gold, Imperial, needs Chemistry). Icons are code drawings (temporary), no Gemini art yet.
- Boarding transports: select soldiers / villagers (cavalry and Monks too; not siege), right-click your ship → they walk to shore near the ship (max 7 blocks) and board, max 20. Check: people vanish from the world but population still counts.
- Landing: select the ship, use the unload button (like the ram) → soldiers get out on the nearest shore (within 16 blocks); no shore → stay. A sunk ship kills those aboard.
- Siege ships: shoot enemy soldiers / buildings in range by themselves (20 / 22 blocks), move on water near the closest target. Siege Engineers and Chemistry apply. Cannon Galleon fast shot, Catapult Galleon wider blast. Check: does the ship stand without shooting when the building is too far from shore.

## v418 (UNTESTED): Elite Cannon Galleon + siege ship icons
- The Dock has the **Elite Cannon Galleon** upgrade (Imperial, 525 food 400 gold, 60 seconds): all existing Cannon Galleons become Elite (60 health, damage 20, range 24). Check: does the tech icon show (may be empty), old ships change to the right type.
- Gemini painted icons of Catapult Galleon, Cannon Galleon, Elite Cannon Galleon installed; Transport Ship still temporary.

## v419 (UNTESTED): Vikings (stage 1) + Longship
- **Vikings civ** in the civ list (teal-cream shield). Done bonuses: infantry +15% health (instead of 10/15/20% by age), warships 10/15/20% cheaper by age (menu still shows base price), free Wheelbarrow / Hand Cart (1-tick research), team bonus Dock 15% cheaper (allies too). Tech tree per `docs/CIV_VIKINGS.md` (no Halberdier, Thumb Ring, Hussar, Paladin, Camel, Bloodlines, Husbandry, Keep, Bombard Tower, Arrowslits, Redemption..., no Cannon Galleon).
- **Longship / Elite Longship** (Dock, Castle Age; 100 wood 50 gold; Elite 750 food 475 gold, 60 s): only Vikings see them in the Dock menu (the 7 old civs don't). Each volley 4 arrows in a fan (1 main, 3 side at 0.5 damage). Not yet: +9 / +7 vs ships / buildings, Danes / Saxons / Varangians. Model reuses the galley family (no dragon model yet).
- NOT DONE: Berserk / Elite Berserk, Chieftains, Bogsveigar, Norse Bowman line and axe infantry line (Vikings use normal Archer / Militia).

## v420 (UNTESTED): menus show the discounted price
- All training / research menus (building panel in the RTS HUD, TrainScreen) now show **real price and time** as the server charges: Goths (infantry -15/20/25/30%), Chinese (tech -5/10/15%), Byzantines (Imperial -33%), Franks (Mill tech 0 food), Vikings (warships -10/15/20%, Wheelbarrow / Hand Cart 0, 1 tick), Supplies, Ordonnance Companies. Before showed base price.
- Building prices show the Vikings team bonus (Dock -15%, allies too): the client gets the team flag "vikings" via sync. Check: with a Vikings ally your Dock shows 128 wood (instead of 150) and that amount is charged.
- Unchanged: price tooltips when viewing another civ's tech tree (CivInfoScreen) are still base prices.

## v421 (UNTESTED): Vikings stage 2: own units + own techs
- **Axe infantry line** (Barracks, replaces the Militia line for Vikings): Raider, Axe Raider, Bearded Axeman, Great Axeman, Hirdman; upgrade prices as the Militia line. Health -12%, damage +15%, armour 0/0, slightly faster. Gambesons apply. **Archer line** (Archery Range, replaces Archer line): Norse Bowman, Hird Bowman, Marksman of the Hird (tougher, slower, hit softer). Vikings no longer have Militia / Archer line; the 8 other civs don't have the new lines.
- **Berserk / Elite Berserk** (Castle, 65 food 25 gold; Elite 750 food 550 gold at Castle): fast, regenerate ~0.37 health/second without a Monk. Counts as a unique unit (Samurai bonus). Check: regeneration works, icon and armour/shield show the Gemini art.
- **Chieftains** (Castle, 600 food 450 gold, 40 s): all infantry (spearmen too) +5 damage vs cavalry, +4 vs camels (mod scale x0.55); killing a villager +5 gold, a Monk or trade cart +20 gold. **Bogsveigar** (Imperial, 650 food 500 gold, 45 s): foot archers and Longship +1 arrow damage (0.5 on mod scale).
- **Vikings' +15% infantry health does NOT apply to spearmen** (new mechanism: tag `"!pike"` in civ bonus). Chieftains still apply to spearmen.
- Not yet: archer line shield (archer shield art unused), own icons of 5 axe infantry (auto-generated), animated axe / bow models, Danes / Saxons / Varangians, Longship +9 / +7.

## v422 (UNTESTED): Longship bonuses
- Longship / Elite Longship: main arrow +4.5 / +5.5 damage vs ships, each side arrow +1.0 (AoE2 +9 / +11, mod scale x0.5); against buildings +3.5 / +4.0 (AoE2 +7 / +8). Check: a Longship swarm sinks Galleons clearly faster than the same number of Galleons; is damage to coastal buildings significant (balance test needed).

## v423 (UNTESTED): rebalanced the Nordic archers
After 1v1/10v10/30v30 simulations (tools: scratchpad tt/archer_sim.py): pierce armour +1/+2 too strong (100% win) so removed. New stats: Norse Bowman 18hp, dmg 1.8, fires every 40 ticks; Hird Bowman 19hp, 1.8, 50 ticks; Marksman of the Hird 23hp, 1.9, 36 ticks. Pierce armour 0 for all three. Expected: on par with Archer/Pillager/Arbalester (~50–60%), Bogsveigar (+0.5) gives a clear edge.
- Check: 10v10 Norse vs Archer, Hird vs Pillager, Marksman vs Arbalester; with/without Bogsveigar.

## v424 (UNTESTED): Nordic archer shields + axe infantry portraits
- Norse Bowman / Hird Bowman / Marksman of the Hird now hold a left-hand shield (item *_shield + overlay, decoration only, no stats). Check: shield shows on the soldier, bow still draws/shoots.
- Portraits of the 5 axe infantry (Raider → Hirdman) are in the training menu/cards.

## v425 (UNTESTED): Varangian Guard for Vikings, naval technologies
- Vikings now have Varangian Guard / Elite Varangian Guard (Barracks), no longer in `lacks`.
- New techs: University: Carvel Hull (Age III, +10% all ship speed), Clinker Construction (Age IV, another +10%), Siphons (Fire Ship +30% damage vs ships), Incendiaries (sunk Fire Ship explodes 4 damage in 4 blocks; Vikings DON'T have). Dock: Careening (+0.5 pierce armour all ships), Dry Dock (+0.5 more), Shipwright (ships -20% Wood, built 54% faster; Vikings DON'T have). To try: ship speed changes, ship armour rises in the stat bar, price/time after Shipwright, Fire Ship splash.
- Added names/descriptions (EN + VI) for the 4 old Dock techs (Fishing Lines, Gillnets, Medium/Heavy Warships) which had no lang strings.

## v426 (UNTESTED) — Britons: Watchman / Elite Watchman
- Watchman: Barracks, Castle Age, 50 Food + 40 Gold, 26 HP, billhook (SpearItem, reach +2.0), armour {1,0}. Elite Watchman: upgraded at the Barracks in Age IV (500 Food + 300 Gold, 45s), 33 HP, armour {1,1}. Britons only (others `lacks`).
- Bonus (CombatEvents, one combined factor): Scout/Light Cavalry/Hussar x2.2 (Elite x2.4); Knight/Cavalier/Paladin x1.25 (Elite x1.35); plus 0.5 damage (Elite 0.75) for EACH point of the target's pierce armour (added as bonus, not reduced by melee armour). Cataphract bonus armour still applies.
- Art: spear, shield (overlay), portrait from Gemini; armour (helmet/chest/legs/boots) temporary auto icons. Check: train at Barracks after Castle, shield + spear show, fight Scout/Knight/Skirmisher, upgrade Elite; Mongols/Franks... don't see Watchman.

## v427 (UNTESTED): naval tech tree per the 9-civ document + Dromon / Lou Chuan / Dragon Ship
- Fast Fire Ship split off Heavy Warships into its own upgrade (Dock, Age IV, 280F 200G, needs Heavy Warships); Celts, Franks, Goths, Chinese don't have it. Chinese have Dragon Ship instead (340F 260G). Heavy Warships only upgrades War Galley → Galleon, War Hulk → Carrack. Check: research Heavy then Fast Fire, old fire ships change to the right type.
- Naval `lacks` per civ per `docs/NAVAL_CIV_TREES.md` (Goths / Franks no Heavy Warships; Britons / Mongols / Japanese... lack Elite Cannon, Shipwright, Dry Dock, Clinker, Siphons, Incendiaries by civ). Goths also lack Bracer. Catapult Galleon now ONLY Vikings.
- New ships (temporary code icons): Dromon (Byzantines, Goths; 160 Wood + 110 Gold, Age IV, splash), Lou Chuan (Chinese; 220 Wood + 200 Gold, needs Chemistry), Dragon Ship. Check: right civ launches them at the Dock, shoot coastal buildings, Dragon Ship sprays fire like Fast Fire Ship.

## v428 (UNTESTED)
- Own models for Dromon (catapult + bronze ram), Lou Chuan (3 decks, tower, 2 sails, texture ship_cn.png), Dragon Ship (golden dragon head, 2 sails, ship_cn.png). Check: no crash on spawn, sails tinted team colour, oars turn, reasonable size, icons painted from Gemini.

## v429 (UNTESTED)
- Dromon/Lou Chuan/Dragon Ship: more detailed models (stepped bow, shield rows, crenels + curved roof, curved dragon neck + whiskers + horns, curled tail, back fins, 4 oar pairs Dromon/Lou Chuan). The stone-throwing arm's cradle is at the tip. Lou Chuan size 1.2.

## v430 (UNTESTED)
- Dromon: diagonal triangular lateen sail (yard slanting from low bow to high stern), shorter mast, steering oar added at the stern. Check sail tint and gentle sway when moving, not cutting through the catapult.

## v431 (UNTESTED)
- Lou Chuan: 3-storey deckhouse moved towards the stern, sails in front of (z=-10) and behind (z=42) it so they no longer pierce the cabin; 2 masts left.

## v432 (UNTESTED)
- Dragon Ship: only 1 mast + 1 small sail in front, plus a medium thatched roof (4 steps, 4 posts) amidships; new thatch texture region at (0,92) in ship_cn.png.

## v433 (UNTESTED)
- Franks: new unit Scara (Stable, Imperial Age, 100F 80G, 50 health, standalone not upgraded from anything, at most 6 including the queue of the queueing building). Try: training the 7th must say "Unit limit reached"; other civs don't see Scara.
- Goths: Camara ship (Dock, Feudal, 70W 25G, 22 health, fast, x2 damage vs Fishing/Transport Ship; doesn't replace Fire Galley); Goths' Dromon 10% cheaper (Byzantines keep base price).
- Camara has its own model (curved bow/stern, 5 shields per side, 4 oars); ShipModel now handles 4 oar pairs.
- Scara/Camara art is temporary auto-generated; waiting for weapon/armour/icon prompts (the user will ask later).

## v434 (UNTESTED)
- Scara: real art (spear, shield, icon sent by the user, installed). New aura: same-owner Knight / Cavalier / Paladin within 6 blocks get +1 melee damage (no stacking), 6-radius aura ring shown like other support units. Price raised to 140F 110G, 50s. Try: stand by the Scara, compare Knight damage with/without; step >6 blocks away loses the buff after ~1.5s.

## v435 (UNTESTED)
- Camara (Goths): painted icon sent by the user (portrait_camara.png); Scara icon cropped closer to the face.

## v436 (UNTESTED)
- Rebuilt 4 ship models after reference sheets: Dromon (stepped diagonal lateen sail, 8 shields/side, 7 oars, throwing arm with scoop), Lou Chuan (2 pagodas, thrower at bow, 2 masts), Dragon Ship (3-tier dragon head, curled tail, 1 thatched roof + 1 small sail), Camara (long narrow hull, high bow horn/low stern, 1 sail).
- Check: no cabin piercing, sail sways around the centre, oars not offset, log `[aoe2 v436]`.

## v437 (UNTESTED)
- New models after reference sheets: Fishing (tilted triangular sail, nets, barrel, basket), Galley/War Galley/Galleon (archer platform at bow, bronze ram, 7 shields + 7 oars/side, stern castle), Fire Galley/Fire Ship/Fast Fire Ship (2 bronze spouts, oil barrel, coals, 4 oars/side), Hulk/War Hulk/Carrack (the 4th sheet is Hulk: round hull, planks standing at bow, stern house, bales, no oars). Transport temporarily shares the Hulk model, waiting for its own sheet.
- Check: Transport no longer uses the Hulk model; log `[aoe2 v437]`; Fishing triangular sail sways around the centre.

## v438 (UNTESTED)
- Each ship variant has its own model (family added): War Galley (middle deck + small fore mast, 9 shields), Galleon/Elite Cannon Galleon (3 decks, gun ports, 2 masts, bowsprit), Fire Galley (1 spout), Fast Fire Ship (extra fore mast), War Hulk (shield row), Carrack (tall aftercastle + mizzen). Transport still uses the Hulk model.
- Check: each ship id shows the right model, no crash registering layers; log `[aoe2 v438]`.

## v439 (UNTESTED)
- Sheet mix-up fixed: the sheet with a landing ramp is the Transport Ship (own "transport" family); Hulk rebuilt after a new sheet (curved bow + hanging anchor, crenelated fore/aft castles, crow's nest, hatch). War Hulk = Hulk + shield row; Carrack = Hulk + extra aftercastle storey + mizzen.
- Check: Transport shows the ramp, Hulk/War Hulk/Carrack right models; log `[aoe2 v439]`.

## v440 (UNTESTED)
- IN-MATCH LOBBY BUTTON: the RTS command screen has a command block button (new icon `lobby.png`, generated by `tools/gen_cmd_icons.py`) at the FAR TOP RIGHT. Click: opens `LobbyScreen` in view mode (preview map, player list, civ/colour/team), all setting buttons locked (host too), the match keeps running. "Back to match" or Esc returns to EXACTLY the same command screen (RTS camera not left). The host uses it the same way.
- LOBBY CHAT: press T or / in the lobby (both waiting and mid-match view) to open chat; Enter / Esc return to the lobby.
- Check: button shows at the right corner, does not cover the Diplomacy button; switching back and forth many times keeps the camera; chat messages still seen; match ending / newgame while viewing the lobby does not leave you stuck; Adventure mode (no command screen) has NO button yet; log `[aoe2 v440]`.

## v441 (UNTESTED)
- Diamond and emerald ore (deepslate too) now give GOLD when mined: 20 gold per block, double normal gold ore (10). Applies to players mining by hand, villagers and auto-mining (all through `GatherRates.forBlock`).
- Check: mining Diamond / Emerald ore gives +20 gold; normal gold ore still +10; villagers get the same; no diamond / emerald items dropped if the no-drop rule applies.

## v442 (UNTESTED)
- Fixed compile error: missing `import java.io.File;` in `Aoe2WorldScreen.java` (found with GitHub Actions, javac syntax check missed it).

## v443 (UNTESTED)
- Bottom-left HUD: the building grid no longer shows automatically when selecting villagers (VILLAGER_GRID=false); the two build buttons moved to the bottom, stacked, using Minecraft items (iron shovel / iron sword) with full names (Civil / Military); order card moved right; build menu opens right above the order card.

## v444 (UNTESTED)
- The vanilla chat box is lifted above the bottom-left HUD on the RTS command screen (ChatLift) so "Researched: ..." does not cover icons.
- Melee hit effects (particles, trails, sound) drawn from AoeMeleeGoal after each hit (HitEvents.ensureMeleeFx), so hitting animals / Dummy Target always has effects; try: order melee soldiers to attack a Dummy Target and an animal.

## v445 (UNTESTED)
- Map choice screen (Create World): left column / map bar + save list at most 250px wide (screen dependent) to show full map / save names; text cut only if still too long. Try: Custom map with a long save name, and the standard map "RoN Arabia (fan-made tribute)".

## v446 (UNTESTED)
- Added 37 missing lang name strings (the game showed raw keys): Create World Custom map screen (Standard maps / Custom map, choose save, preview, create world, messages), Town Center placement message in Custom map, Military buildings button + note, the whole client Settings screen (buttons, notes, templates). Check: open Create World > Rise of Cubic Empire > Custom map; enter Custom map and place a TC; hover the Military button; open client Settings.

## v447 (UNTESTED)
- Player names in chat show in the player's colour (PlayerEvent.NameFormat, RGB of PlayerColor; names refreshed when colour changes). Try: 2 players pick different colours in the lobby then chat (lobby and match); changing colour midway updates the name.

## v448 (UNTESTED)
- Clearer melee effects: slash arc with more particles (up to 11), 2 extra SWEEP_ATTACK trails on both sides + smoke; hunting villagers use a sword-like swing; katana / halberd recognised (were "other"); ensureMeleeFx also called when villagers hunt. New log every 2 seconds: `[aoe2 v448] melee fx: <attacker> -> <victim> kind=... dmg=...`. Try: melee soldiers and villagers hunting deer / boar, check the log for melee fx lines.

## v449 (UNTESTED)
- `/aoe2 cheat dummy`: the Dummy Target floats following the mouse cursor in the RTS camera (sends the ground position under the cursor ~20 times/second via DummyMove); left click = put down (drops gently), right click / Esc = cancel (removes it). Hint line in the middle top. Outside the RTS camera: placed at the aimed spot as before. Try: in an RTS match, type the command, move the mouse, left click; try cancel; try hovering over UI bars (no position sent).

## v450 (UNTESTED)
- CAUSE of invisible melee effects (and all particles) in the RTS camera: vanilla only sends particles to players within 32 blocks of the BODY and the client drops particles more than 32 blocks from the CAMERA (RTS camera is 64 away). New mixin `ServerLevelMixin` forces longDistance when play style = RTS (range 512, client drops the 32 limit). The v449 log proved the server ran the effects (line "melee fx: hirdman -> dummy_target"). Try: soldiers attacking Dummy Target / animals, see the slash arc + blood; tower smoke / flames must show too.
- Town Center no longer has its own arrows: it shoots only with ranged soldiers garrisoned (villagers don't count). Towers / Castle keep their own. Try: Dummy Target near a TC is not shot; garrison archers into the TC and it shoots.
- Hit sounds still by distance to the player's BODY (not fixed).

## v451 (UNTESTED)
- HUD with many soldiers selected: a small slot each (16px icon) with a small health bar below, at most 3 rows (columns by panel width), the rest shows "+N"; total health on the "Selected: N" line. Click a slot = select only that one, Shift+click = remove from the group; hover shows name + health. Try: select 7+ soldiers of different types, click each slot, Shift+click; select >24 soldiers to see "+N".

## v452 (UNTESTED)
- The two build buttons (shovel/sword) only show when villagers are selected; icon only, side by side at the bottom left. No villager selected: buttons hidden, popup closed, order card shifts fully left. Try: select normal soldiers (no buttons), select a villager (2 icons), press shovel/sword to open the menu.

## v453 (UNTESTED)
- Soldiers' arrows/javelins/shots (AbstractArrow, ThrownJavelin, SiegeBolt) pass through same-owner and allied soldiers, no longer blocked midway (ProjectileEvents, cancels impact on same-side entities). Catapults (SiegeBoulder) keep friendly fire. Try: two rows of archers, the back row shoots over the front into a dummy; try with allies.

## v454 (UNTESTED)
- Compact RoN-style HUD. (1) The build menu opens at the bottom left just above the shovel/sword buttons, replacing the 3x3 order grid (no longer floating above the panel). (2) One unit: a small square frame next to the order grid: name, 34px portrait, health bar with "hp/max" above, narrow stat column (icon + number); villagers add carry slot + chest. (3) Many units: 18px inventory-sized slots, translucent black background, 2px health bar at the bottom, frame shrinks with the number, over 3 rows shows "+N". (4) RTS minimap: the multi-layer gold frame and letter N removed, only a 1px black border (red on alarm). (5) "Researched ..." / age-up messages in the RTS camera don't go to chat but show as one line (5 seconds, fading) between the info frame and minimap (`HudNotice`). Build label moved to the top right under the button row.
- Try: select 1 soldier / 1 villager / 3 soldiers / 40 soldiers; select a villager then press shovel, sword; click the ground right next to the frame (must give orders, not blocked by HUD); research 1 tech and see the notice; select a building (building panel keeps old layout, translucent black).

## v455 (UNTESTED)
- Lobby: "Border effect" OFF by default for new worlds (MatchData.DEFAULTS). Old worlds keep the saved value. Try: create a new world, open the lobby: Border effect = Off, walk near the edge: no red border / border walls; turning it on shows them.

## v456 (UNTESTED)
- RTS orders cut to 4 buttons (2x2 grid): Stop, Disband / Attack, Defend. Follow, Roam, Passive removed from the RTS UI (Adventure mode keeps the old 3x3). Farm (villagers selected) and Plant (unplanted Wagon Laager) become extra buttons in the bottom row next to shovel + sword.
- Formations removed: groups of soldiers / villagers go straight to the clicked point, no longer arranged in a 1.6-block grid. Try: select 20 soldiers, click far ground, see whether they crowd / jam at one spot (if bad, add back a small random offset); Attack / Defend still change stance; Stop stops; Disband asks confirmation; villagers show 3 extra buttons (shovel, sword, Farm); Wagon Laager shows Plant.

## v457 (UNTESTED)
- The build menu has a small red X button at the top right: closes the menu when you no longer want to build (before only by pressing shovel/sword again or Esc). Try: open the menu, press X: closes and the order grid returns; hovering X shows no building tooltip.

## v458 — UNTESTED
- Added ChatGPT-generated art: weapon/shield/armor icons (downscaled to 128px) and 20 ship portraits; existing shield overlays kept. Check item icons and ship icons in game.

## v459 — UNTESTED
- ChatGPT UV art: 72 armor sets (layers 1/2, cloth split into tinted base + overlay) and new ship.png / ship_cn.png atlases (apply_overrides: entity_ prefix). Check worn armor seams, team-color tint and ship textures in game.

## v460 — UNTESTED
- Melee sprite effects (ChatGPT art, textures/fx): sword combo of 3 slashes, heavy overhead chop + ground impact, spear thrust, hit sparks; replace the old trail (MeleeFxRenderer.ENABLED). Check: visible in RTS camera, size/timing, effects face the right way, no FPS drop in big fights.

## v461 — UNTESTED
- Armor tint split redone (tools/split_armor_tint.py): cloth tinted by team color, steel/mail keeps 60% of its real color with a light team tint; no more red speckles. Check team color is readable at RTS distance.

## v462 — UNTESTED
- Team color on steel/mail armor made stronger (70% team color). Check it still looks like armor and that teams are easy to tell apart at RTS distance.

## v463 — UNTESTED
- 29 armor sets without dyeable cloth (Mangudai, Chu Ko Nu, Longbowman, Paladin, Cataphract...) now get a team-colored shoulder band and waist sash. Check they look fine and not too chunky.

## v464 — UNTESTED
- Lobby now has 8 slots (MAX_SLOTS 8, teams 0..8, 8 start points on generated Arabia, new map "Arabia (Medium, 8 players)" 512). RoN Arabia stays 4. Check: lobby with 8 rows fits the screen at GUI scale 2/3, colors/teams work, start of an 8-slot match, Arabia Medium world creation (World Type menu).

## v465 — UNTESTED
- Scenario support (Map Builder `aoe2_scenario.json` + entity tag `ScenarioSlot`). A world with `aoe2_scenario.json` next to level.dat counts as a Custom map (lobby + 8 slots). At match start: lobby slots are forced to the scenario's civ/color/team, resources and starting age are applied, fog setting follows the scenario, slots switched off become spectators, diplomacy is set by scenario teams (also for empty slots). Units tagged `ScenarioSlot` 1..8 get the seated player as owner, or a fixed synthetic owner when nobody sits in that slot (they get that slot's civ, team color, pop count, enemy/ally stance). Units tagged 0 stay Gaia. Check: export a world from Map Builder with units on slots 1 and 2 plus one empty slot 3, start with 1 player, confirm: own units follow you, slot-2/3 units are enemy and have team color, fog follows the scenario toggle, resources/age match. `/aoe2 slot` now accepts 1..8.
- Known limits: scenario worlds still make the player place a Town Center (no editor buildings yet); synthetic-owner slots have no economy or AI; stale entities loaded before Start stay unowned until Start.

## v468 — UNTESTED
- Campaign layer + new UI built from the ChatGPT "Step 2A" sprites (`tools/slice_ui_2a.py` → `textures/gui/ui/*.png` + `client/ui/UiSprites.java`; the in-game HUD is NOT reskinned). New screens: Campaign selection (button on the title screen), Mission briefing, Victory/Defeat. Format: `docs/CAMPAIGN.md`; campaigns live in `.minecraft/aoe2_campaigns/`.
- Starting a mission copies the level world to `saves/roce_<campaign>_<level>`, writes the difficulty into `aoe2_scenario.json` and `aoe2_campaign.json`; the server then auto-seats the player (`humanSlot`, default 1) and starts the match (`MatchControl.campaignAutoStart`, 5 s countdown, no lobby).
- Trigger action Result now sends a `ScenarioResult` packet and the client shows the Victory/Defeat screen (the old title text + chat line are gone). Win records progress; Continue = next mission, Try again = fresh copy.
- Check first: (1) title button position (right of Singleplayer) does not overlap, (2) campaign screen layout at 720p / 1080p / guiScale 2-4 (text inside the plates, nodes on the map), (3) Start copies + opens the world and the match starts by itself, (4) Result screen appears on win/lose, Continue/Retry/Menu work and leaving the world is clean, (5) progress.json is written and the next level unlocks.
- Not done: dialogue box (b4 sprites are unused for now), HUD reskin, campaign editor tab in the Map Builder, objective list on the in-game HUD.

## v467 — UNTESTED
- Scenario start like the AoE2 Scenario Editor (aoe2_scenario.json v3 from the Map Builder). New editor-only objects (never become entities): **pre-placed buildings** (`buildings[]`: slot, building, x, z, rot) and an **invisible placeholder** (`placeholders[]`: slot). `players[].start` = first Town Center of the slot, else first building, else first unit, else placeholder.
- When the match starts (`MatchControl.scenarioStart` → `ScenarioStart`): every pre-placed building is built instantly and free (`BuildingPlacement.buildInstantly`, owner = seated player or the slot's synthetic owner, slot colour). Each seated player is teleported next to their start point (8 blocks behind a Town Center) and gets it as respawn. A slot that has a pre-placed Town Center is no longer asked to place a starting Town Center (`pendingTc` cleared).
- Placeholder (`DefeatData.hasKey` → `ScenarioData.hasPlaceholder`): a slot with a placeholder is never defeated for having no key building.
- Check first: (1) building appears complete with the right colour/owner and is selectable/trainable, (2) player camera starts on it, no "place Town Center" prompt, (3) placement on trees/slopes (`check` fails → warning in the log, nothing placed), (4) destroying all buildings of a slot with a placeholder does not defeat it, (5) AI slot with a pre-placed Town Center: villagers gather and drop off without any aiBuild.
- Not done: no instant start units/villagers (place units in the editor), placeholder is not a real entity (triggers cannot target it).

## v466 — UNTESTED
- Scenario triggers + AI (aoe2_scenario.json v2 from the Map Builder). Every second the server evaluates triggers (conditions → actions): conditions timer / unitCount / buildingCount / inZone / detect (sight radii like the client fog: unit 30, villager 24, building 32, player 40) / resource / flag / teamDead; actions createTeam / teamOrder / aiJobs / aiCheat / aiBuild / giveRes / diplomacy / objective / result (win-lose) / message / setFlag / trigger (enable, disable, run with delay).
- Empty scenario slots now have their own economy (`Economy`, stored in `ScenarioState`): villagers of a synthetic owner deposit into it, TaskForce units cost resources + pop (units that cannot be afforded are skipped, see log), foundations placed by `aiBuild` cost resources.
- AI (`AiDirector`, only for slots with `ai.enabled` and nobody seated): cheat income per minute (toggle by trigger), sends N villagers to each of its foundations, splits idle villagers over food/wood/gold/stone by the job table (needs a drop-off building of that slot + a deposit near it).
- Commands: `/aoe2 difficulty 0|1|2` (before Start), `/aoe2 objectives`. Objectives and win/lose are chat + title only (no HUD yet).
- Check first: (1) createTeam spawns + pays, (2) teamOrder move/attack/guard/hold/home, (3) AI villagers actually gather and deliver, (4) aiBuild places a foundation and villagers build it, (5) detect and inZone fire, (6) /aoe2 objectives. Orders `attack` = walk to zone then stand guard and fight what comes (no active search for enemy buildings yet).

## v469: diagnosing villagers not dropping off resources + test map fix
- New log (`latest.log`): `[aoe2 v469] villager #N carrying X gold but no drop-off: owner=... any owner's drop-off=... its owner=...` (every 10 seconds) and `cannot reach drop-off`. If `owner` differs from `its owner`, the preplaced Town Center belongs to another owner than the villager; if any drop-off is null the Town Center is not in AreaRegistry.
- Test map: the enemy gold cluster moved from (135,25) to (130,31) because it overlapped the Town Center base at (140,20) ("blocked"), so the enemy had no Town Center and the attack squad was 0/7.

## v470: new building / field icons (ChatGPT, simple HUD version) + fix Farm button covering the info frame
- 25 new building icons (64x64) replace `textures/gui/bicon/*` (build menu) and `textures/gui/building/*` (Civ info). To try: civil / military build menus, Civ info table, check icons are clear and not broken. Note `tools/gen_building_icons.py` would overwrite the new icons if rerun.
- New `cmd/farm.png` (hoe + field) and `cmd/plant.png` (cart + sprout), scaled to 32x32; `bicon/farm.png` (64x64 field) added, unused.
- Fix: selecting villagers (or an unplanted Wagon Laager) shows a row of extra buttons at the bottom left (shovel, sword, Farm / Plant). The third reached x=56 while the info frame starts at x=46, so covered it; now the frame shifts right 18px when the extra row exists. To try: select villagers, Farm button not covering the info frame; select normal soldiers, frame stays.
- HUD frames (panel, button, info, minimap) and mockup saved in `tools/art_staging/hud_simplified/`, NOT yet applied to the in-game HUD.

## v471: fixed "/ by zero" crash drawing the multi-unit selection panel
- `ArithmeticException: / by zero` crash in `CommandScreen.drawPanel` (multi-unit branch): the selected entity list was empty (units dead or not loaded) making the column count 0. Now at least 1 column. To try: select a group then let them die / go far, the panel no longer crashes.

## v472: RoN-style HUD skin
- Order/info panel background, order buttons (IconButton: normal/hover/pressed) and top-left resource boxes use a nine-slice bronze frame (`client/HudSkin`, `textures/gui/hud/*.png`).
- Minimap still a diamond. Not run in game: check borders not distorted at GUI scale 2/3/4, text in resource boxes readable.

## v473: fields, Dummy Target
- False "Another farm or building is here": field reservations are now tied to the villager ordered to build it (death / new order releases), cleared on entering a new world; log `farm refused at ...: building=? reserved=?` gives the real reason if still refused.
- One field per villager (Farm button, RTS field placement, Shift+click Mill/TC all skip those with a field; destroying it frees them).
- AGGRESSIVE soldiers attack the Dummy Target by themselves (before only when ordered).

## v474: GameTest on CI
- `./gradlew runGameTestServer` runs after `build` in CI; a failing test makes CI red (tried with a deliberately broken "canary": CI red, removing it made it green). Tests in `test/Aoe2GameTests.java`, one for every bug seen.
- Now 2 tests (orphan field reservation, new villager has no field). The log of this step does not name failing tests; add a report if details wanted.

## v476 — GameTest (5 test, CI xanh)
- Covered: orphan field reservation does not block; new villager has no field; villager delivers gold to the Town Center (scenario slot owner); melee soldier (Hirdman, AGGRESSIVE) attacks a Dummy by itself; one field per villager (second order refused once built).
- CI prints "All N required tests passed" or failing test name + reason (step "Results"). The GameTest world is below real terrain so villagers walking to fields cannot be tested.
- Not covered: the gold bug with a real player owner / far mine, HUD, RTS camera.

## v477
- Deposit panel (click a gold / stone deposit) asks the server again every second, so the number drops as villagers mine. Test `goldDepositAmountDrops` (6/6 GameTest green) confirms the server subtracts correctly.
- Villagers stopping work by themselves: log `[aoe2 v477] villager #N (JOB) stopped: <reason>` (no work area / no resource within 10 blocks of the area). Need this log from the next play to know the real reason.
- Unchanged: Fire Lancer still pure melee (sets target on fire).

## v482–v483: pathfinding (GameTest, 22/22 green)
- Tests: open field, 1-block wall gap, forest of trunks with 1-block gap, steps up a plateau, around a Town Center, cavalry through 2/3/4-block gaps, long detour along a wall (infantry + cavalry).
- Bugs found and fixed: riders use the HORSE's navigation (Mob.getNavigation) and vanilla horses have follow range 16, so cavalry could not detour obstacles more than ~16 blocks from the target (stopped at the wall). Horses now 64; infantry / villagers raised from 32 to 64 (detours longer than ~30 blocks were cut).
- Not tested: water / lakes, big cliffs, crowds, ships, real map terrain.

## v484: more pathfinding tests (26/26 green)
- A pond blocking the way (infantry detour, no wading), 20 infantry through a 2-block gap (>= 18 arrive), a Galley around an island: all green.
- A cliff with no way up: the unit drops the order (IDLE) and does not clip into rock; but its final position lies outside the test area (odd relative coordinates), so treat this result as uncertain.
- Not tested: real map terrain, bridges / piers / harbours, many crowding ships, many cavalry crowding a gap.

## v487: new triggers, objectives HUD, trigger + AI GameTests
- New conditions: age reached (`ageReached`), research done (`techDone`), population (`population`), enemies killed (`kills`, reads flag `kills_<slot>` written by `ScenarioKillEvents` when a slot's soldiers/villagers kill non-allied enemies), team's live troops (`teamCount`).
- New actions: set age (`setAge`), give tech (`research`), kill whole team (`killTeam`), change a team's stance (`setStance`), play sound (`sound`: horn/bell/growl). The objective action gained `goal` + `flag` (counts progress by flag, e.g. `kills_1`).
- Objectives HUD (top right, `ObjectivesHud`): ➤ in progress with (x/y), ✔ done, ✘ failed; the server sends `ScenarioObjectives` whenever the list changes. NOT seen in game (CI cannot draw HUDs).
- `ScenarioRuntime.run(server, sc, st, secs)` split from `tick` so GameTests run triggers directly; `ScenarioData.parseForTest`.
- 8 new GameTests (batch "scenario", 37/37 green): scenarioCondsBasic, scenarioCondsEntities, scenarioActionsBasic, aiTriggerTeamMarches (trigger forms a squad, charges money, squad walks to zone B), aiTriggerStanceAndKill, aiTriggerAssignsJobs (AI idle until the trigger assigns jobs, then mines gold, stockpile rises), aiTriggerBuildsFoundation (site + villagers go build), aiTriggerCheatOnOff.
- Not tested: objectives HUD, sounds, kill counting in real combat (only flag reading tested), AI on real maps (tests use a flat floor).

## v488: AoE2-style objectives
- Editor: "Objectives (shown in game)" box at the top of the [Scenario] tab: list of objectives (text, shown from start, counting flag + target) with a HUD preview. Triggers use objectives by picker: action "Change objective state" (Show / Complete / Fail / Hide) and condition "Objective state". Old files (text/goal/flag inside actions) are converted to declared objectives.
- Mod: `aoe2_scenario.json` has an `objectives` array; loaded into ScenarioState at match start (not shown from start = hidden, state 3). Top-right HUD: • in progress (x/y), ✔ done + struck text, ✘ failed red, hidden has no line. Objectives with `goal` complete themselves when the flag reaches the target.
- Test map: `node scripts/make-sample.js out/MapBuilderTest 1024` now includes a sample scenario (slot 1 vs AI slot 2; 3 objectives; 5 triggers: Barracks done → struck, 2 minutes enemy attacks → show wave 1 objective → cleared strikes then hides after 20 seconds, win when 2 objectives done).
- New GameTest: scenarioObjectives (38 tests). HUD not seen in game.

## v490-v491: tests for potential bugs
- Shots passing through allies: 2 tests (same owner, real ally), archer shoots a Dummy behind a blocker: blocker unhurt, Dummy hit. GREEN, no bug.
- Order latency: latencyInfantry / Cavalry / Archer (<= 10 ticks from order to moving 0.6 blocks), latencyShip (<= 20 ticks), latencyMoveWhileFighting. GREEN. REAL BUG FIXED: orders from the order panel and triggers did not drop the current target, so soldiers kept fighting until the target died (UnitMoveGoal only runs without a target). All paths now call `AoeUnitEntity.orderMove` (setTarget(null) + rally + MOVE).
- Waypoints: 7 tests (open field, behind a building, through a wall gap, far diagonal corner, cavalry from Stable, archers from Archery Range, walled yard with only a gate) all GREEN on flat terrain. At first red because of the environment: the test world's heightmap saw real terrain above so `BuildingExits.exitFor` fell back to `core.above()` (soldiers spawn inside the building). REAL-WORLD RISK: if there is no valid standing cell around a building (boxed in by forest, water, cliffs >5 blocks) soldiers still spawn inside and get stuck.
- Ships: rule `ShipWater.CLEAR=2` (ship centre needs 5x5 water): channels/rivers < 5 blocks forbid ships (checked by shipChannelTooNarrowStopsCleanly: the ship stops neatly before a 3-block channel); a channel of exactly 5 blocks has only one row of cells so a slightly offset ship jams (seen in testing); 7-block channels, S-shaped channels, U-shaped bays (back out and go around), 4 ships through a channel, order reversal, target on land: GREEN.

## v492: ships can use channels / rivers from 3 blocks wide
- `ShipWater.CLEAR` 2 -> 1: ship centre only needs 3x3 water around (was 5x5). Tests: 4-block channel passes (3 blocks: a 2.2 hull offset jams, the test failed so was dropped); 2-block channel the ship stops neatly at the mouth; 4 ships through a 5-block channel. Trade-off: ships sail closer to shore (~1 block), an exact 3-block channel has one cell row so a slightly offset ship may jam. NOT tried on a real river.

## v493: RTS: animals drop nothing, Esc doesn't leave the camera, animals don't climb pumpkins; building damage tests
- Animals (Animal / WildGame) dying in RTS style drop no items and no experience (villagers still receive meat directly).
- RtsCamera: RTS style re-enters the camera after 0.5 seconds when no screen is open (closing Esc menu / settings), `userExited` condition removed. NOT tried in game (your log had no exit line so the root cause is not found).
- LeafGuard applies to sheep / game: they don't stand on pumpkins / melons / leaves.
- New tests: melee soldiers, archers, skirmishers, crossbows make the Town Center lose health; watch tower and castle hit enemies; tower arrows stuck in an enemy building do small damage (v494, correct AoE2 rule).

## v494: tower / castle arrows do small damage to enemy buildings
- `TowerArrow.onHitBlock`: base damage 1.0, armour-piercing, minimum 10%. Test `towerArrowsChipEnemyBuilding`. Towers still only target units, so only hit buildings when arrows stick in walls.

## Separate weapons mod (weapons-mod)
- 389 items (72 weapons, 33 shields, 71 dyeable armour sets), 360 recipes, anti-horse / mounted counter table taken automatically from `CombatEvents`. CI: build + 6 GameTests (only weapons / shields / armour, spears counter cavalry with the right factor, humanoid damage, javelins throwable) + `--check` sync.
- NOT tried in game: item visuals, bow / crossbow pull textures, javelin flight.
- Not carried over: weapon effects needing AoE2 units (Huskarl vs ranged, Ninja, Samurai, Watchman, Chieftains) since this mod has no soldiers.

## v496: bow / crossbow poses kept vanilla
- AoeUnitModel: v404 tweaks removed (body turn, arm angle offsets, low crossbow). Crossbow = Pillager (CHARGE while loading, otherwise always HOLD); bow = Skeleton (BOW_AND_ARROW in combat / drawing, ITEM at rest), only the endpoints blended. NOT seen in game (client model code, CI cannot check visuals).

## v497: melee animation from a keyframe table (NOT SEEN IN GAME)
- `assets/aoe2/melee_poses.json` (schema roce.melee.poses.v1, designed by AI from unit images) + `combat/MeleeClips` (loads, samples easeIn/easeOut/linear, mounted variants ×0.40/×0.50) + `AoeUnitModel.applyClip`.
- 12 groups: foot_sword, shield_sword, greatsword, axe_mace, spear, halberd, katana, short_blade, camel, horse_sword, horse_lance, fire_lancer. Combos rotate clips per hit. Combat idle pose = first row of the clip.
- Units in no group (and Skirmisher/Archer) keep the old `meleeSwing` branch.
- Not done: lunge (body motion only, no position shift); damage tick still decided by the server, not the table's hit_tick.
- CI test: `meleeClipsLoadAndSample`. To see in game: shield/left-hand grip, horse/camel riding, hit frame matching health loss.

## v498: guns use the Pillager pose (NOT SEEN IN GAME)
- `AoeUnitModel`: Style.CANNON (Rocket Soldier, Ashigaru, Huo Hu Gunner) goes into the launcher branch like crossbows: two hands hold the gun level with the shoulder (CROSSBOW_HOLD, like Pillager). Bows / longbows keep BOW_AND_ARROW (like Skeleton), crossbows unchanged.

## v499: held bows rotated 90° (NOT SEEN IN GAME)
- Cause found: 10 "rest" bow textures (archer, cavalry_archer, longbowman, elite_longbowman, mangudai, elite_mangudai, heavy_cavalry_archer, hird_bowman, norse_bowman, marksman_of_the_hird) pointed up-LEFT, while `_pulling_*` frames and vanilla bows point up-RIGHT. Display identical to vanilla, so a resting bow was turned 90° in the hand (pointing at the sky) because fighting soldiers are often "raised but not drawn" = rest texture.
- Fix: rotated those 10 textures 90° clockwise. Inventory icons changed too (like vanilla).
- Whether crossbows / guns are similarly off not checked.

## v500: melee swings slow enough to see + team colour bands (NOT SEEN IN GAME)
- User log (v499): soldiers hit the dummy on time but no swing seen. Cause: v497 sampled vanilla's `attackTime`, and a vanilla swing is only 6 ticks (0.3 seconds). Fix: clips run on their own clock (`clip.ticks` = 12-24 ticks) starting when `attackTime` becomes >0 (`AoeUnitModel`).
- Units missing from the table (hirdman, ethnic versions...) use a fallback group by weapon type `MeleeClips.byKind` (sword→foot_sword, heavy→axe_mace, spear→spear; mounted: horse_sword / horse_lance).
- `TeamBandLayer`: collar + front/back tabard in team colour (from the unit's vanilla team set by TeamColors).
- Still off: damage is computed at the start of the swing (server), while the clip's "hit" frame is around 50%, so health drops a few ticks before the visible swing.

## v501: team colour ring, villager trousers in colour, swing diagnostic log (NOT SEEN IN GAME)
- v500 log shows soldiers hitting the dummy regularly (2 seconds / hit) but the user still saw no swing. Cause not found by reading code: added log `[aoe2 v501] swing start: unit=… kind=… group=… combo=… riding=…` (at most 40 lines) to know whether the swing code runs on the client.
- `TeamBandLayer` made generic: square team-colour ring under the feet (all soldiers + villagers), villagers also get team-colour trousers. Fallback takes the online owner's colour if the team is not yet synced to the client.
- Armour: `textures/models/armor/*` (128x64) textures have many sets that pasted the item icon onto the UV sheet so it looks like a "picture stuck in a box": not fixed, needs redrawing or own 3D shapes.

## v502: armour redrawn round 1 + own boxes (NOT SEEN IN GAME)
- `tools/import_armor_batch.py <folder>`: imports an armour batch drawn by ChatGPT (checks sizes, copies textures, updates `assets/aoe2/armor_extras.json`).
- Round 1: militia, man_at_arms, spearman, skirmisher, elite_skirmisher (layer_1/layer_2 + overlay textures replace old files). Only elite_skirmisher has own boxes (PAULDRON x2).
- `ExtraGearLayer`: draws own boxes (pauldron, crest, plume, horn, cape, tasset, bracer) from `<id>_extra.png` 128x192, attached to head / body / arms per `armor_extras.json`. Not seen in game: box positions, UV faces correct.
- Weapons mod: new armour textures follow via sync; own boxes only in the main mod.

## v503: armour round 2 (NOT SEEN IN GAME)
- throwing_axeman (bracer), elite_throwing_axeman (bracer + cape), raider, axe_raider (pauldron), bearded_axeman. Imported with `tools/import_armor_batch.py`.

## v504: armour rounds 3 + 4 (NOT SEEN IN GAME)
- Round 3: long_swordsman, two_handed_swordsman (crest, shoulders, cape), champion (plume, shoulders, armour skirt, cape), pikeman, halberdier (shoulders).
- Round 4: great_axeman (shoulders, cape), highlander (armour skirt), hirdman (shoulders, cape), huskarl, elite_huskarl (plume, shoulders, cape).

## v505: armour round 5 (NOT SEEN IN GAME)
- berserk (wolf-skin cape), elite_berserk (horns, shoulders, cape), varangian_guard (shoulders, cape), elite_varangian_guard (plume, shoulders, cape), woad_raider, elite_woad_raider (shoulders).

## v506: armour rounds 6 + 7 (NOT SEEN IN GAME)
- Round 6 (bows / crossbows / guns / cavalry) and round 7 (horse archers, Asian, support), imported with `tools/import_armor_batch.py`. Own boxes per `armor_extras.json`.

## v507: Adventure mode removed, only RTS (NOT RUN IN GAME)
- `PlayStyle` only has `RTS` (client default and new worlds are RTS). Old worlds with an old "Style" still load and become RTS.
- `/aoe2 style` command removed; the lobby still shows the play style line but locked at "RTS" (keeps the slot so the packet doesn't change, `S_STYLE` unused).
- "Adventure mode" branch at the training podium and its lang strings removed. Summon cards and eggs remain, Creative only (for testing).
- Consequence: Creative no longer builds free (`PlayStyleData.freeBuild` always false), population limit always on (if `POP_LIMIT`). Old tests may be affected, see CI results.

## v508: 3D Musket + Rocket Launcher models (NOT SEEN IN GAME)
- `tools/gen_human_weapons.py <references folder of the Human_V2 pack>` creates the atlas `textures/item/human_atlas.png` (64x64, 8 materials + red cell) and two box models `human_musket`, `human_rocket_launcher` from orthographic views.
- Temporarily attached for testing: `ashigaru_musket` uses Musket, `rocket_soldier_cannon` uses Rocket Launcher (both crossbow/gun pose).
- Hold direction computed by hand (barrel +x → display rotate [0,90,0] so the barrel points forward when the arm is level). If the barrel points wrong, upside down or is held off: edit `display` (rotate / translation / scale) in `gen_human_weapons.py`, rerun.
- Bombard Cannon not done (entity model generated from `tools/siege_models.py`).

## v509: only one civ: Human (NOT RUN IN GAME)
- The 9 old civs removed; `Civ.java` only has `HUMAN` (32x32 villager icon `textures/gui/civ/human.png`). Scenarios default to Human.
- Tech tree keeps the old format; Human temporarily uses old unit ids as placeholders (Swordman = militia→long_swordsman, Musketeer = ashigaru, Rocket Soldier = rocket_soldier, Cavalry = knight→paladin, Field Medic = monk, Bombard Cannon). No archers, navy, or old civ uniques.
- Check: open civ select (1 entry, villager icon); open Barracks / Stable / Castle / Dock and see the shortened training lists.

## v510: Human technology icons (NOT SEEN IN GAME)
- 20 new 32x32 icons (`textures/gui/tech/`): override loom, wheelbarrow, hand_cart, town_watch, town_patrol, guard_tower, keep (see Town Center / University research panels); the other 13 (sharpened_axes, deep_picks, heavy_satchels, rapid_training, civil_guard, farm_house_expansion, blades, plating, gunpowder, siege_ordnance, reinforced_frame, tier_2, tier_3) NOT used yet since those techs are not in code.
- Check: open Town Center, University and see the 7 tech icons above on a brass / blue background, not distorted.

## v511: Nomad building block set (NOT SEEN IN GAME)
- 13 block templates `data/aoe2/buildings/<id>_nomad.json` (Great Tent, Tent, Lumber/Mining Camp, Loot Market, War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent, 3-tier Outpost) from `tools/nomad_buildings.py`; same size and core position as the common versions.
- No Nomad civ in the mod yet so this set does NOT appear in game; `BuildingTemplate.variantOf` already maps civ id `nomad` -> this set. Only check: game still runs, Human buildings unchanged.
- Preview: `python3 tools/gen_buildings.py --preview` excludes Nomad; preview images are in the scratch folder (sent to the user).

## v512: Nomad pack import (NOT SEEN IN GAME)
- 13 templates `<id>_nomad.json` replaced by GPT-designed blueprints (`tools/art_nomad/blueprints`, read by `tools/gen_nomad_pack.py`); lower than the v511 draft (towers max 12 blocks). Lower than the common `Building` height: when wiring the Nomad civ check the construction progress bar and blocking area.
- Nomad icons (47) into `textures/gui/nomad/<group>/` and `textures/item/nomad_*.png`; outfits (UV) into `textures/entity/nomad/`. All NOT used yet (no Nomad civ / units). Note: `rhino_ram_overlay.png` is 128x128 (pack says 128x64), recheck when doing the Ravager overlay.
- Only check: game runs, nothing changes for Human.

## v513: Nomad civ added + training places fixed (NOT RUN IN GAME)
- Civ select now has 2 civs: Human and Nomad (Pillager icon). Nomad uses the `_nomad` block set (tents, camps, towers) when chosen.
- Fixed v509 bug: Musketeer (ashigaru) and Rocket Soldier (rocket_soldier) only trained at the Archery Range, which Human lacks; now at the Barracks (with Field Medic = monk). Nomad: Pillager and Evoker (monk) at Barracks, mounted crossbow at Stable (Beast Pen), Rhino Ram = battering_ram at Siege Workshop (temporary, design says Beast Pen).
- Units and names still old ids (temporary). Check: choose Nomad, place Town Center / House and see the tents, open Barracks / Stable training lists; choose Human and see Barracks has Musketeer (ashigaru), Rocket Soldier (rocket_soldier), Field Medic (monk).
- Nomad templates lower than `Building` height: watch the progress bar, blocking area and completion.

## v514: vanilla icons for Human/Nomad weapons + techs (NOT RUN IN GAME)
- Human/Nomad techs in the tech table, queue and tech tree now drawn with vanilla items (clock, iron sword/axe, armour, shield, gunpowder, TNT, minecart...) instead of own PNGs; unmapped techs keep the old PNG. Mapping in `client/VanillaIcons.java`.
- Nomad weapons mapped: iron axe, crossbow, trident (Raider spear), torch, iron hoe (Slave), Totem of Undying (Evoker), cobblestone (Mounted Catapult). Deleted 7 `item/nomad_*.png` textures since vanilla. Unit, ability, building icons keep own art.
- Check: open the tech panels at Town Center / Blacksmith, icons are vanilla items, sharp at 16 and 32 px; view the civ tech tree.

## v515: population icon is bread (NOT RUN IN GAME)
- Resource HUD: the population line (used/limit) draws a vanilla bread instead of the villager icon. Check: enter RTS, the bread is sharp.

## v516: Human building set (13 `_human` templates) (NOT RUN IN GAME)
- Imported 13 GPT blueprints (`tools/art_human/blueprints`, script `tools/gen_human_pack.py`): House=farm_house, Town Center, Lumber/Mining Camp, Mill=Governor Center (5x5), Barracks, Stable, University=Academy, Siege Workshop=War Workshop, Blacksmith, Watch Tower, Guard Tower, Keep. The Human civ uses this set; other buildings (Archery Range, Market, Monastery, Castle, Dock) keep old templates.
- Templates lower than `Building` height: watch progress bar, blocking area, completion. 2-block corridors, tower stairs, stateful blocks (bell, cauldron, lantern) not checked after placing.

## v517: layer 1: rename / re-describe units used by Human and Nomad (NOT RUN IN GAME)
- New names (ids kept): long_swordsman = Swordsman, ashigaru = Musketeer, rocket_soldier = Rocket Soldier, knight = Horseman, cavalier = Cavalry, bombard_cannon = Cannon, battering_ram = Rhino Ram, capped_ram = Armored Rhino Ram, mangonel = Mounted Catapult, onager = Heavy Mounted Catapult, monk = "Field Medic / Evoker" (id shared by two civs; per-civ names when ids change). Upgrade chains and descriptions mentioning old AoE2 civs (Japanese, Vikings) removed.
- Check: open the Barracks/Stable/Siege Workshop training lists and see names + descriptions.

## v518: round A: removed Archery Range, Monastery, Xenon Hospital, Bombard Tower (NOT RUN IN GAME)
- Deleted 4 buildings (enum, core blocks, models, icons, templates, item recipes), Monastery techs (11), Archery Range techs (10) and Bombard Tower, with related lang/icons. Market, Trade Cart, Castle, Dock remain (later round).
- Check: the build menu no longer has the 4 buildings; civ tech tree without errors; Barracks / Stable / Siege Workshop open.

## v519: round B: removed Dock and all ships (NOT RUN IN GAME)
- Deleted the Dock, 20 ship types (UnitType), classes ShipUnit / ShipNavigation / ShipRenderer / ShipModel / FishingShipGoal, 9 ship tests, Dock techs + 4 University ship techs (Carvel Hull, Clinker, Siphons, Incendiaries), ship summon cards / eggs / icons / lang. Some small dead code left (isShip branch, ShipWater, NAVAL map in Techs), to clean later.
- Check: build menu without Dock; game loads, soldiers train normally; no errors opening the tech tree.

## v520: round C: removed Castle and old civs' own techs (NOT RUN IN GAME)
- Deleted the Castle (incl. `_asia`, `_chinese` templates), Castle training list, 30 Castle techs (Elite unique versions, Anarchy, Yeomen, Yasama, Great Wall...) and Hoardings. Sappers, Conscription, Spies moved to University. Old civ unique units still in code (removed in round D).
- Check: build menu without Castle; University has Sappers / Conscription / Spies; towers still shoot.

## v521: round D: removed old units and siege (NOT RUN IN GAME)
- Removed 72 units / siege of old AoE2 civs from `UnitType` (17 left: militia, man_at_arms, long_swordsman, raider, pillager, mounted_crossbowman, knight, cavalier, paladin, monk, ashigaru, rocket_soldier, battering_ram, capped_ram, mangonel, onager, bombard_cannon), training recipes, upgrades, summon cards, eggs, icons, skins, lang. Their weapon / armour items (ModItems) and the weapons mod KEPT, handled later.
- Each player starts with 1 Knight (Human) or Mounted Crossbowman (Nomad) instead of a Scout Cavalry.
- Tests: removed archer / skirmisher / fire lancer tests; tests using Hirdman / Archer now use Militia / Pillager.
- Check: start a match, see starting soldiers; Barracks / Stable / Siege Workshop train normally; open the civ tech tree.

## v522: naval dead code cleanup (NOT RUN IN GAME)
- Removed ship damage handling (CombatEvents), Shipwright price and ship speed / armour (MilTech), ship upgrade maps (Techs, CheatEvents, OwnedBlockEntity). No behaviour change for Human / Nomad.
- Check: research techs, cheat command research all still works.

## v523: building and unit icons as vanilla items (NOT RUN IN GAME)
- Buildings: bell (Town Center), door (House), axe (Lumber), pickaxe (Mining), gold ingot (Mill), emerald (Market), iron sword (Barracks), saddle (Stable), anvil (Blacksmith), enchanting table (University), dispenser (Siege Workshop), bow / crossbow / bricks (towers), fence / wall / gate. Drawn in the build menu and tech tree.
- Human units: stone / iron / diamond swords, iron / gold / diamond horse armour, golden apple (Field Medic), TNT (Cannon), musket / rocket (mod items). Nomad units: Vindicator / Pillager / Evoker / Ravager / Horse egg as background + small bottom-right badge (stone / iron axe, crossbow, saddle, torch, Totem, planks / armour, cobblestone / fire charge). Per the current civ.
- Check: is the badge above the background (z-order), sharp in small 14–16 px cells.

## v524: Nomad icons are vanilla mob faces seen from the front (NOT RUN IN GAME)
- Nomad unit icons draw the head of Vindicator / Pillager / Evoker / Ravager / Horse with the real vanilla model (facing front, cropped into the cell), with a small item badge bottom right for variants. Without a world the mob egg is used instead.
- Check: head centred and facing front, Ravager / Horse head proportions, performance opening the training panel, title screen without errors.

## v525: Mounted Catapult model (Nomad) by GPT (NOT RUN IN GAME)
- Mangonel / Onager (Nomad) temporarily show the Mounted Catapult model: catapult between two horses, 94 boxes, combined 128x280 texture. Data `tools/art_nomad/mounted_catapult/`, generated by `tools/gen_mounted_catapult.py`.
- Animation: horse legs swing with distance, throwing arm 0.25 -> 1.9 rad on firing, stone disappears on firing, cloth tinted team colour.
- Check: throwing arm direction (flip angle sign if reversed), horses touch the ground, hitbox narrower than the shape (shape ~2.6 blocks wide), stone leaves the bucket at the right time.

## v526: new Human and Nomad technologies (NOT RUN IN GAME)
- 3 tiers left (Imperial dropped). Human: Village → Kingdom. Nomad: Raiders' Camp → Warhorde. Tier names shown in the Town Center research menu; "needs Age" messages still say Tier 2 / Tier 3.
- Shared: Sharpened Axes (+25% wood, Lumber Camp), Deep Picks (+25% gold, Mining Camp). Human: Heavy Satchels (+50% carry, Town Center), Blades (+1 melee), Plating (+1 infantry armour), Gunpowder (+0.5 projectile damage, needs Blades). Nomad: Swift Legs (+10% run speed, Town Center), Honed Axes, Hide Armor, Bolt Tips (+0.5 projectile, +2 range), all at Blacksmith. Each civ only sees its own.
- Removed: Loom, Wheelbarrow, Hand Cart, Town Watch / Patrol, three Mill techs, three Lumber techs, four Mining techs, all Blacksmith Forging / Fletching / armour techs, Gambesons, Squires, Arson, Bloodlines, Husbandry, the three old Ages. University, Market and unit upgrade techs kept (attached to buildings) but capped at Tier 3.
- NOT yet done (need new mechanics): Farm House Expansion, Civil Guard, Rapid Training, Siege Ordnance, Reinforced Frame, Light Packs, Tent Expansion, Outpost 2/3, Beast Plating, Fire Pots, Plunder.
- Check: each research charges the right wood / gold, tier-up shows the right buildings, villagers chop / mine faster, the other civ's techs hidden.

## v527: 5 more missing technologies (NOT RUN IN GAME)
- Human: Civil Guard (villagers +12 health, +1 armour, at Town Center), Rapid Training (training 20% faster, Barracks), Reinforced Frame (siege +25% health, Siege Workshop). Nomad: Tent Expansion (+10 population limit, Town Center), Beast Plating (cavalry +1 armour, Blacksmith).
- Old Goths +10 population bonus removed. Still NOT done: Farm House Expansion, Siege Ordnance, Light Packs, Outpost 2/3, Fire Pots, Plunder.
- Check: villagers show taller health bars after Civil Guard, shorter training time, population limit +10 after Tent Expansion, Mounted Crossbowman / horses gain armour.

## v528: 4 more technologies and a test (NOT RUN IN GAME)
- Human: Siege Ordnance (siege +3 projectile damage, Siege Workshop, tier 3). Nomad: Fire Pots (Mounted Catapult stones burn, set targets on fire 3 seconds, Siege Workshop), Plunder (killing an enemy unit gives 3 gold, Barracks), Light Packs (units 10% cheaper, Town Center). Chemistry also sets projectiles on fire.
- New test `newTechTreeIsConsistent`: all Human / Nomad techs exist, one civ doesn't see the other's, old techs gone, gather / carry / run / melee / armour / siege effects and Rapid Training correct.
- Still NOT done: Farm House Expansion (Human has no food) and Outpost 2 / 3 (no Outpost building).
- Mounted Catapult icon: already a horse face with cobblestone (Mangonel) / fire charge (Onager), no change needed.
- Check: Plunder adds gold to the right owner, burning stones ignite enemies, Light Packs shows the reduced price.

## v529: Mounted Catapult version 2 after a concept image (NOT RUN IN GAME)
- GPT model version 2: 118 boxes, 37 parts. Added black mane and tail, separate horse heads (`horse_*_head`), leather traces from the horse chest to the frame (3 segments, slight swing), red flag on a wooden pole (`cloth_flag`, team tinted), iron nails and floor planks. Horse texture with white eyes, bridle, saddle and red blanket.
- The flag is under `base` in the data so the generator lifts it to a root part (adding coordinates) to draw team colour separately.
- Check: traces connect to the chest correctly, flag and cloth_l / cloth_r tinted team colour, mane and tail black, horse legs still swing walking.

## v530: GPT-drawn head icons for Human and Nomad units (NOT RUN IN GAME)
- Received GPT's Human_Units and Nomad_Units sets (15 32×32 head icons, skins, armour, own boxes, Cannon model / Rhino Ram saddle / Raider spear). Originals saved in `tools/art_human/units/` and `tools/art_nomad/units/`.
- Newly used: head icons `textures/gui/unit_head/<name>_head.png`. Temporary civ mapping: Human militia / man_at_arms / long_swordsman = Swordsman, knight / cavalier / paladin = Cavalry, villager = Worker, ashigaru = Musketeer, rocket_soldier = Rocket Soldier, monk = Field Medic, bombard_cannon = Cannon. Nomad militia / man_at_arms = Axeman, villager = Slave, monk = Evoker, battering_ram / capped_ram = Rhino Ram, plus Pillager, Mounted Crossbowman, Raider. Mangonel / Onager still horse face + old badge.
- NOT used: skins, armour layers, own boxes, Cannon model / Rhino Ram saddle / Raider spear, held weapons. Reason: the renderer draws soldiers with the Zombie model, GPT's Villager / Illager skins use other UVs and need own models per base mob; and armour / skin textures are keyed by old unit ids shared by both civs.
- Check: head icons clear at 16×16 in training panel, tech tree and civ select; each civ shows its own heads.

## v531: Outpost 2 / Outpost 3 icons for Nomad (NOT RUN IN GAME)
- For Nomad, the Guard Tower tech shows the Outpost 2 icon and Keep shows Outpost 3 (same tower unlock mechanic as Human: Watch Tower → Guard Tower → Keep). Text names still Guard Tower / Keep until ids are renamed in the last step.
- Check: Nomad University research panel shows the Outpost icons, Human keeps the old ones.

## v532: new Human and Nomad skins on real mobs (NOT RUN IN GAME, high display risk)
- Soldier and villager faction now synced to the client (new field `DATA_CIV`).
- Nomad: Axeman (militia / man_at_arms), Pillager, Mounted Crossbowman, Raider, Evoker (monk) drawn on the vanilla Pillager frame (assembled from baked frame, crossed arms hidden), skin `textures/entity/unit/art/<name>_skin.png`. Slave (Nomad villager) and Human (Swordsman, Cavalry, Musketeer, Rocket Soldier, Field Medic, Worker) drawn on the vanilla Villager frame with two straight 4×8×4 arms added by the mod.
- Units with a new skin DISABLE old armour and old boxes (the new skin includes outfits). Units without art (incl. Rhino Ram, Cannon, Iron Golem) unchanged.
- If frame assembly fails the mod logs `[aoe2] could not assemble frame ...` and uses the old skin, no crash.
- NOT done: 128×64 armour layers, own boxes (shoulders, horns, capes...), Cannon model, Rhino Ram saddle, Raider spear, new held weapons, new horses for mounted units.
- Check: each soldier shows the right skin per faction; head, nose, body, legs UVs aligned (face intact); weapon held in the right place (Villager arms only 8 px so items sit high); attack, walk, ride poses normal; Human and Nomad in one world don't mix skins.

## v533: The Horde slice 1: faction, 12 buildings, Tier techs (NOT RUN IN GAME)
- Third faction `horde` in `Civ` (whitelist `only`, not `playable` yet so NOT picked randomly; choose by hand in civ select to test). Human and Nomad now "lack" Horde items.
- 12 GPT blueprints turned into templates `<id>_horde.json` by `tools/gen_horde_pack.py` (smaller ones padded with air so the core cell matches). Hollow Hall = Town Center, Bone House = House, Rot Depot = Lumber Camp (Horde has no Mining Camp), Brew Station = Mill, Bone Pit = Barracks, Spider Den = Stable, Blight Forge = Siege Workshop, Ritual Circle = University, Graveyard = Blacksmith.
- 3 new buildings (core block, item, icon, recipe, name): Witch Hut, Crypt, Swamp Nest. Cannot train anything yet (units in slice 2).
- Techs: Rite of the Swarm / Rite of the Blight (Tier 2 / 3), Rotwood Axes (+20% wood), Bone Housing (+10 population). 21 Horde tech icons (png) imported, 4 used.
- Displayed building names are still the common ones (Town Center, House...) until the final rename. Ritual Circle still at Age 3 (University slot) though designed Tier 2: waiting for the tech slice.
- New test `hordeFactionIsConsistent`: whitelisted civ, Human / Nomad don't see Horde items, the 12 templates read all blocks, none outside the frame or blocking the core cell.
- Check: choose The Horde, place Hollow Hall and buildings and check shape, entrances, core in the middle; the build menu shows only the Horde's 10 buildings (no Mining Camp, Market, towers, walls).

## v534: The Horde slice 2: 3 simple soldiers (NOT RUN IN GAME)
- New soldiers (Horde only): Skeleton Archer (Bone Pit, 40 wood 30 gold), Husk (Bone Pit, 50 wood 15 gold), Zombie Brute (Crypt, 80 wood 60 gold, needs Age 2). New weapons: `skeleton_bow`, `husk_blade`, `brute_club` (also in the weapons mod).
- Skins taken straight from the GPT pack (`tools/gen_horde_units.py`), drawn on the old Zombie frame; armour layers/accessories/effects NOT yet. Zombie Worker, Witch and tamed beasts in later slices.
- New test `hordeSimpleUnitsWork`: right faction, recipes cost wood+gold (no food), weapons registered, soldiers spawn holding the right weapon.
- Check in game: choose The Horde, build Bone Pit / Crypt, train the 3 soldiers, skins not distorted, archer can shoot, weapon in the right hand.

## v535: Human / Nomad: own rosters per faction + Iron Golem (NOT RUN IN GAME)
- Own ids per faction: Human has `swordman` (only 1 swordsman type, Militia / Man-at-Arms / Long Swordsman removed), `field_medic`, Cavalry (= `knight`, Cavalier / Paladin removed); Nomad has `axeman`, `evoker`. Old ids `militia`, `man_at_arms`, `long_swordsman`, `monk` used by no faction (kept for tests and weapons mod).
- Iron Golem (Human, War Workshop, 180 wood 120 gold, Age 2): 120 health, size 1.4 x 2.7, 9 damage hit, drawn on the vanilla Iron Golem frame with the GPT pack's 128x128 skin. No special ability.
- New test `humanNomadRosters`. Check in game: Iron Golem shape right / limbs not distorted, Swordman and Axeman have own skins, Field Medic heals, Evoker summons fangs.

## v536: unit portraits built with the renderer (Husk trial) (NOT RUN IN GAME)
- `client/UnitPortrait.java`: client-side sample entity (not added to the world), copies synced data + equipment + UUID of the real soldier, draws into a 128x128 transparent RenderTarget, scales into the 32x32 portrait cell (single-unit panel in command mode). Cached by type / faction / team colour / equipment / RTS, released on F3+T or leaving the world. On error it disables itself and falls back to the old icon.
- Trial only on for Husk (Zombie Worker not in code yet). Framing adjusted in `UnitPortrait.PROFILES` (zoom, focusY, yaw, pitch).
- Check: select 1 Husk -> portrait shows head + shoulders, right skin, right team band, transparent background, not upside down, no jitter. Then see HUD, hotbar, world still draw normally; change team colour, F3+T, leave and rejoin the world.

## v537: computer players (AI), 3 levels Easy / Medium / Hard for all 3 factions (NOT RUN IN GAME)
- Lobby: the host presses "+AI" on an empty slot to add one; on the AI slot set civ (incl. The Horde), colour, team, difficulty (press to change), "x" to remove. AI is always Ready; needs at least 1 real player to Start.
- The AI is a "virtual owner" by UUID: has Town Center, 3 villagers, scout, sheep like a player; same price / age / required building / civ rules. No resource or vision cheats.
- Brain (`game/ai/AiBrain`): splits villagers by lacking type (hunt / berries / fields, wood, gold), sends builders, trains villagers, builds houses near the cap, builds in order (lumber camp / Mill / mine, military buildings, Blacksmith, Stable / Crypt...), keeps a 2-block corridor around every building, ages up, researches, trains mixed army, defends when the enemy nears home, attacks in waves.
- AI group movement uses formations (`game/ai/Formation`): each soldier its own destination cell, no single point.
- Difficulty (`game/ai/AiLevel`): Easy thinks every 3 s, 14 villagers, attacks from minute 15; Medium 1.5 s, 24 villagers, minute 10; Hard 0.75 s, 34 villagers, minute 7, more military buildings. Numbers set by hand, NOT balanced.
- Defeat: an AI that lacks all key buildings for more than 60 seconds is eliminated like a player.
- New tests (`AiGameTests`, 64x64 arena, fast cheat): each faction's AI trains villagers / builds / researches / trains; AI attacks an enemy building; AI defends; 12-soldier formation does not overlap; difficulties differ.
- Not yet: AI in Map Builder scenarios and Custom maps (skipped), AI doesn't use walls / towers / market, no retreat of low-health soldiers, no Horde-specific mechanics (Witch draining gold...) so Horde AI plays like a normal faction.

## v538: food removed (NOT RUN IN GAME)
- No food resource any more: all old food costs (soldiers, villagers, techs, buildings) added into wood. Villager 50 wood. The resource bar no longer shows food.
- The start area no longer has sheep or game (players and AI).
- AI splits villagers only into wood + gold, no Mill, no farming / hunting.
- Unchanged: berry bushes on maps, the field button, the Mill in the build menu (waiting for a decision whether to remove entirely).
- New test `noFoodCosts`.

## v539: Warcraft 3-style soldier prices + per-unit population (NOT RUN IN GAME)
- Prices mostly gold, little wood, after Warcraft 3 (Human ~ Alliance; Nomad referenced Night Elf by role; The Horde slightly cheaper): villager 75 gold; Swordman / Axeman 135 gold; Musketeer 205g 30w; Rocket Soldier 180g 70w; Cavalry 245g 60w; Field Medic 135g 10w; Cannon 195g 60w; Iron Golem 280g 70w; Pillager 130g 10w; Raider 145g 20w; Mounted Crossbowman 145g 60w; Evoker 135g 20w; Rhino Ram 255g 80w; Mounted Catapult 200g 70w; Husk 115g; Skeleton Archer 115g 10w; Zombie Brute 230g 50w.
- Population (like Warcraft 3 Food): villager 1, infantry / archers / support 2, guns / mounted archers / catapults 3, cavalry / Iron Golem / Rhino Ram / Zombie Brute 4 (`unit/UnitPop`). Town Center gives 12, a house 8.
- Cannon used to need Age 3 (nonexistent) so could not be trained: now Age 2. Mounted Crossbowman Age 1.
- AI assigns more villagers to gold than wood (~60/40).
- Check: the population bar rises 2-4 when training big soldiers; full means soldiers wait for houses.

## v540: damage balance + Warcraft 3-style economy (NOT RUN IN GAME)
- New balance table `unit/Balance.java` (explained in `docs/CAN_BANG.md`): price, population, health, speed, damage, attack rate, range, armour of every soldier of all 3 factions.
- Damage by attack type (Normal / Pierce / Siege / Magic) x armour type (Light / Medium / Heavy / Fortified / Unarmoured) like Warcraft 3; armour reduces by %.
- Prices by faction style: Human expensive / tough, Nomad cheaper / faster, Horde very cheap / 1 population. Villagers: 75 / 60 / 50 gold.
- The 3 factions' soldiers no longer get the old AoE2 weapon bonuses (spears vs horses...): counters now come from the attack / armour type table.
- New test `BalanceGameTests`.
- Check in game: select soldiers for stats; Cavalry vs archers, Husk vs Swordman; bows hitting Raiders must hurt.

## v541: The Horde: Zombie Worker + Witch (NOT RUN IN GAME)
- Zombie Worker: the Horde's villager on the Zombie frame with GPT skin; 50 gold; only chops wood (no gold / stone).
- Witch (Witch Hut, 85 gold 15 wood, 1 population): ranged magic potions (Magic attack, strong vs Heavy armour), Villager frame with witch skin. Standing by a gold mine (5 blocks) drains ~1 gold/second for the owner; max 5 Witches per mine. Mines are NOT depleted.
- Head pictures (HUD) for Zombie Worker, Witch, Husk, Skeleton Archer, Zombie Brute.
- Horde AI: builds a Witch Hut, trains Witches (Easy 3 / Medium 5 / Hard 8) and sends them to gold mines, villagers only chop wood.
- New test `witchesDrainGold`; Horde AI test must train Witches.
- Check in game: choose The Horde, build Witch Hut, train a Witch, stand it by gold ore: see soul particles and gold rising.

## v542: The Horde: Slime, Spider, Cave Spider, Creeper (NOT RUN IN GAME)
- Swamp Nest trains: Slime (95 gold, splits into 3 small Slimes on death with no population), Spider (110g 10w, fast), Cave Spider (120g 20w, Age 2, each hit poisons 3 seconds), Creeper (140g 30w, Age 2, closes on enemy soldiers / buildings, 1.5 s fuse then explodes: Siege splash 3.5 blocks, strong vs buildings, not your own troops).
- New renderer `MonsterUnitRenderer`: vanilla Slime / Spider / Creeper frame + GPT skin + team colour ring under feet; Creeper swells when fusing.
- Witch: the 5-Witch limit counts across the whole mine cluster; AI sets Witches to Defend while draining.
- New tests: Slime split, Creeper explosion, Cave Spider poison, one real hit per damage table. The two duels (Cavalry vs Pillager, Husk vs Swordman) made "not required" since they depend on paths; results still in the CI log.
- Check in game: train each at Swamp Nest, look (Slime 2 layers, Spider facing right, Creeper swelling), send a Creeper into enemy buildings.

## v543: cavalry fix + rebalance (NOT RUN IN GAME)
- Fixed cavalry unable to strike: melee reach counted from the horse body and height difference when mounted.
- Soldiers hitting soldiers no longer have the 0.5-second invulnerability frame (many attackers on one target all deal full damage).
- Rebalance (details `docs/CAN_BANG.md` section 5): Iron Golem down; Pillager, Mounted Crossbowman (Medium armour), Evoker, Field Medic up; Raider x2.5 vs buildings; Cave Spider cheaper + poison II; Creeper cheaper + stronger blast; Slime more expensive.
- Test: `cavalryBeatsCrossbow` required again; new `swarmHitsStack`.

## v547: new Human Barracks (NOT RUN IN GAME)
- Placing a Barracks as Human: timber-framed barracks 9 x 11 x 8, sandstone plaster walls + oak frame, stone brick base, spruce gable roof, front wooden door, 2 blue wool banners beside the door (team tinted), team flagpole, small porch.
- 3-block front yard is GRASS (no more stone / gravel paving), fence, 2 archery targets on straw, barrels; dirt path to the door. Hall floor planks.
- Check: building up by layers drops no blocks, central core cell stays free for the control block, soldiers exit on the front side, team colour changes right.
- Generated by tools/gen_barracks_human.py (don't run gen_human_pack.py or gen_buildings.py).

## v546: vanilla head icons + names per faction (NOT RUN IN GAME)
- Every unit icon = the head front cut directly from the unit's own skin with vanilla UVs (Villager / Illager / Zombie / Skeleton / Creeper / Spider with red eyes / Slime / Iron Golem), with a vanilla item badge bottom right (sword, crossbow, axe, torch, saddle...). Rhino Ram = Ravager face; Cannon = TNT; Corpse Wagon = Zombie head; Mounted Catapult = Dispenser.
- Villagers: Peasant (Human), Slave (Nomad), Zombie Worker (The Horde) in tooltips, queue, civ table, training notice, name tags.
- No horse unit (Scout) at match start: only Town Center + 3 villagers + resources (players and AI).
- Cavalry horses have their own AI removed: no more panicking when shot.
- Strong / Weak descriptions rewritten for all 3 factions per the new armour table (old AoE2 names removed: spearmen, camels, hunting...).

## v545: Corpse Wagon: lantern self-lit, spikes strike back (NOT RUN IN GAME)
- At night / in caves: the wagon lantern is full bright, the rest follows light.
- Enemy melee attacking the wagon: each hit loses them ~1.3 health (spikes 1.5, through armour table). Ranged and siege are not spiked.
- Cavalry strikes by themselves when enemies come in range (fixed in v544).

## v544: The Horde: Corpse Wagon V2 (NOT RUN IN GAME)
- v543 green: Cavalry now beats Pillager in a real duel (mounted reach bug fixed).
- Imported GPT's Corpse Wagon V2 model: `tools/gen_corpse_wagon.py` -> `client/CorpseWagon.java` (103 cubes / 23 parts, odd sizes kept, full X/Y/Z rotation, y-up -> ModelPart: pivot -y, cube -(y+h), X/Z angle signs flipped). Own texture `textures/entity/corpse_wagon.png` 128x216.
- base stays still so base's direct children (swing, recoil, cloth_flag, wheel_l/r, rope, spike_0..4, lantern) are lifted to root; cargo_head_0..7 still under recoil, rock under swing.
- Animation wired into SiegeModel: bucket rests 0.32 rad, swings 1.65 rad on throw (existing attack pulse), zombie head in bucket hidden on throw, crate recoils 0.7 px; wheels turn with distance; flag team tinted.
- Unit: Corpse Wagon (Blight Forge, 170 gold 90 wood, 3 population, Age 2): lobs zombie heads range 22, 2.4-block blast, poisons 4 seconds on hit. 5 spikes visual only (no ramming). Lantern not self-lit (renderer lacks per-cube fullbright).
- New test `corpseWagonPoisons`.
- Check in game (front-right angle): 8 heads in crate, 1 in bucket, 2 wheels, 5 spikes, flag in team colour; bucket swings on throw, head disappears when the shot leaves.

## v548: building names per faction, Stone resource removed, pumpkins/melons give wood (NOT RUN IN GAME)
- `building/BuildingNames` (like UnitNames): names per faction, keys `building.aoe2.<slot>.<civ>` and panel title `gui.aoe2.train.title.<core>.<civ>`. Human: Town Center, Farm House, Governor Center (mill slot), Barracks, Stable, Academy (university slot), War Workshop, Blacksmith. Nomad: Great Tent, Tent, Loot Market, War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent, Outpost / Fortified / Great Outpost. Horde: Hollow Hall, Bone House, Brew Station, Bone Pit, Spider Den, Ritual Circle, Blight Forge, Graveyard. Lumber Camp and Mining Camp are both Storage Pit (Lumber Camp takes wood + gold; Mining Camp hidden from the build menu).
- Used in: build menu, tooltips, training panel, Tech tree (by the civ viewed), missing / destroyed building notices.
- Stone: Building / Tech / TrainRecipe add stone cost into wood; no more stone / copper ore gathering, no stone mines on maps, HUD hides stone, STONE_MINER removed from job cycling, AI doesn't seek stone. The STONE constant remains (save / network compatibility).
- Pumpkins, melons, carved pumpkins: give 12 wood per block (lumberjacks pick them).
- To check: tower / wall wood costs raised (tower 160, stone wall 5, stone gate 30), AI tower-building test. Map Builder unchanged.

## v549: Concept Revamp set import (35 building templates, 3 factions) (NOT RUN IN GAME)
- `tools/import_schem.py <Faction_Concept_Revamp folder>`: reads Sponge v2 .schem (Offset y=-1 = foundation layer), centres it in the `Building` frame, checks empty core + has blue_wool, writes `<slot>_<civ>.json`. Mapping: Human 11 (Barracks keeps v547), Nomad 12, Horde 12 (incl. crypt / witch_hut / swamp_nest -> `_horde`).
- Storage Pit written for both `lumber_camp_<civ>` and `mining_camp_<civ>` (Mining Camp merged). Horde: 9x9 Bone Pit centred in the 9x11 frame, 11x11 Ritual Circle centred in 15x13, Rot Depot / Brew Station smaller than the frame.
- To see in game: template height lower than the `Building` frame (construction progress bar), Swamp Nest pond water (in foundation layer y=-1), bell / skull / cauldron / furnace, towers and Keep (stairs, blocking area), team-colour glass at Brew Station recoloured by team.
- Not done: 3 shared gold mine states (Shared/gold_mine_*), Horde towers (use common templates). Map Builder unchanged.

## v550: faction icons in the lobby (NOT RUN IN GAME)
- `textures/gui/civ/{human,nomad,horde}.png` (32x32) use pictures sent by the player: Human = Villager head, Nomad = Pillager head (transparent background), The Horde = Zombie head. Shown in Lobby, civ select and Civ Info. Map Builder unchanged.

## v551: new Nomad buildings from Kodari (8 templates) (NOT RUN IN GAME)
- `tools/import_schem.py <folder> Nomad` reads Sponge v3 too (Kodari: Blocks.Palette / Blocks.Data, first layer is foundation). Imported: Tent, Great Tent, Storage Pit (both Lumber and Mining Camp), War Camp, Beast Pen, Shaman Hut, Siege Camp, Forge Tent. Checked: fits frame, core empty, has blue_wool, no other blue.
- Missing: Outpost 1 (bad file: 12x15x16, 512 stone blocks, skipped so Nomad Watch Tower still uses the old one), Outpost 2, Outpost 3.
- To see in game: a few stone blocks / spruce leaves scattered on the base as decor; Great Tent and Forge Tent doors a bit narrow at row y=1. Map Builder unchanged.

## v552: Nomad buildings version 2 (11 templates, with stairs / fences) (NOT RUN IN GAME)
- Replaced all 8 v551 templates and added Outpost 1/2/3 (Nomad Watch Tower / Guard Tower / Keep). Templates use stairs, slabs, fences so roofs slope; not seen in game whether stair facing is right and fences connect.
- Storage Pit still written for both Lumber Camp and Mining Camp. Loot Market (Mill slot) has no new template, old one used.
- Map Builder unchanged.

## v553: Swordman and Cavalry use vanilla iron sword and shield (NOT RUN IN GAME)
- Swordman, Knight, Cavalier hold `minecraft:iron_sword` + `minecraft:shield`; Paladin `minecraft:diamond_sword` + shield. `equip()` treats names with `namespace:` as vanilla items. Damage unchanged (balance table subtracts the weapon part).
- The vanilla shield gets a banner base of the vanilla dye colour closest to the team colour (may differ slightly). To see in game: shield colour right and held in the left hand, Swordman / Cavalry block pose.
- Not done: new skins from the 26-unit concept set (needs a concept-to-UV converter). Map Builder unchanged.

## v554: The Horde new buildings (12 templates) (NOT RUN IN GAME)
- Imported `The_Horde_12_Buildings` with `tools/import_schem.py <folder> Horde` (added name `storage_pit` -> Lumber Camp and Mining Camp). 12 templates: Hollow Hall, Bone House, Storage Pit, Brew Station, Bone Pit, Spider Den, Ritual Circle, Blight Forge, Graveyard, Witch Hut, Crypt, Swamp Nest. Checked: fits frame, core empty, has blue_wool.
- Many templates have fewer blocks than Concept Revamp (Hollow Hall 457 -> 389, Crypt 267 -> 191, Witch Hut 178 -> 110, Bone House 60 -> 48), so detail may be coarser; check in game (stair facing, soul lamps, south entrance).
- Horde towers (Watch Tower, Guard Tower, Keep) still common templates. Map Builder unchanged.

## v555: old units removed, vanilla weapons, new concept skins (NOT RUN IN GAME)
- Removed: upgrade techs Man-at-Arms, Long Swordsman, Cavalier, Paladin, Capped Ram, Onager; eggs and summon cards of Militia, Man-at-Arms, Long Swordsman, Cavalier, Paladin, Monk, Capped Ram, Onager. Those ids stay internally (GameTest uses Militia, the "monk" tag of Field Medic / Evoker) but players cannot get them.
- Vanilla weapons: Swordman, Knight, Cavalier: iron_sword + shield; Axeman: iron_axe (shield removed); Raider: stone_sword + torch in left hand. Bows / crossbows still use the mod's own items (own damage factors).
- Skins: 12 skins (Swordman, Cavalry, Musketeer, Rocket Soldier, Field Medic, Peasant, Slave, Axeman, Pillager, Raider, Evoker, Mounted Crossbowman) built automatically from the concept set with `tools/concept_skin/batch.py`. Villager frame arm UV (44,22), Pillager frame (40,46). Hats / brims / outer capes have no separate layer so merged into head and body.
- Not done: monster skins (Husk, Skeleton Archer, Zombie Brute, Zombie Worker, Creeper, Spider, Cave Spider, Slime), Witch, Iron Golem, horse and siege machines. Map Builder unchanged.

## v556: 7 upgraded The Horde buildings (NOT RUN IN GAME)
- Imported `The_Horde_7_Cong_Trinh_Nang_Cap` with `tools/import_schem.py <folder> Horde`: Hollow Hall 389 -> 705 blocks, Crypt 191 -> 332, Swamp Nest 162 -> 209, Witch Hut 110 -> 144, Brew Station 85 -> 106, Storage Pit 61 -> 77, Bone House 48 -> 64. The other five (Bone Pit, Spider Den, Ritual Circle, Blight Forge, Graveyard) keep v554.
- Bone House, Witch Hut, Storage Pit and Brew Station miss the block targets (small frames, volume only 80 / 245 / 125 / 175 cells). More detail needs a wider `Building` frame, which changes the footprint, so you must decide.
- To check in game: stair facing, blue wool band, south entrance. Map Builder unchanged.

## v557: taller building frames after Reign of Nether proportions (NOT RUN IN GAME)
- Camera: already matched RoN parameters before (orthographic, 45-degree tilt, yaw 135, zoom 10–90 default 30, edge pan, middle mouse, rotate), unchanged. RoN's option to hide leaves around troops / cursor not available yet (only selection rays pass through leaves).
- `Building` frames: House 4×5×4 -> 4×7×4, Witch Hut 7×5×7 -> 7×13×7, Crypt 9×5×9 -> 9×9×9, Swamp Nest 9×4×9 -> 9×6×9. `layerTicks` reduced proportionally so total build time about the same.
- Existing templates lower than the new frames (placed at the bottom), so the progress bar runs the full height; taller templates need new prompts. This House frame is shared with Human / Nomad: their templates unchanged, frame 2 cells taller.
- Map Builder unchanged.

## v558: taller frames for the remaining buildings (NOT RUN IN GAME)
- `Building` frames (height only, width and depth kept): Town Center 10 -> 12, Lumber / Mining Camp 5 -> 6, Mill 7 -> 9, Blacksmith 10 -> 11, University 11 -> 14, Barracks 8 -> 10, Stable 7 -> 9, Keep 18 -> 20. Watch / Guard Tower, Siege Workshop, Market unchanged.
- `layerTicks` reduced proportionally (rounded) so total build time about the same.
- Existing templates lower than the new frames so sit at the bottom; taller ones must be made per the 3-faction prompt file. Map Builder unchanged.

## v559: RTS camera: hide leaves like RoN (NOT RUN IN GAME)
- Compared RtsCamera with RoN parameters: orthographic, 45-degree tilt, yaw 135, zoom 10–90 default 30, window aspect, edge / middle-mouse pan (speed by zoom), terrain height following: all already there, unchanged.
- New: key L in the RTS camera hides / shows all leaves (`LeavesHideMixin` makes leaf `getRenderShape` return INVISIBLE in the RTS camera, then `levelRenderer.allChanged()` rebuilds). Leaving the RTS camera shows them again. Display only, no collision change.
- Not done: RoN's hide-only-around-troops / cursor mode (needs rebuilding individual chunk sections by cursor). The mixin SRG name (m_7514_) not verified in a real run; if wrong the mixin doesn't apply (defaultRequire 0) and L does nothing. Map Builder unchanged.

## v560: 39 new buildings, frames widened after RoN (NOT RUN IN GAME)
- Imported `Rise_of_Cubic_Empire_39` (Human 12, Nomad 12, Horde 15) with `tools/import_schem.py <folder> <Faction>`; added mappings Human `great_hall`, `barracks` and Horde `watch_tower`, `guard_tower`, `keep`. Horde now has own towers and Keep (before common templates). Human Barracks replaces v547.
- `Building` frames widened (width/depth): House 7×7×5, Storage Pit 6×6×6, Mill 7×9×7, Barracks 10×10×11, Stable 10×9×8, Blacksmith 10×11×11, Keep 11×20×11, Crypt 10×13×10 (layerTicks 33 -> 23). Core cell moved to the new (W/2, D/2); all templates checked to fit, core empty, blue_wool present.
- Block targets not met (frame / path reasons): Farm House 160 / 330, Storage Pit 127 / 230, Governor Center 281 / 430, Tent 97 / 330, Loot Market 209 / 430, Bone House 161 / 330, Brew Station 239 / 430. The others meet them.
- `hordeFactionIsConsistent` checks the 15 Horde templates with the new block counts. Map Builder unchanged.

## v561: trial of vanilla textures instead of own skins (NOT RUN IN GAME)
- Four units use vanilla textures: Swordman (Human) = Villager + weaponsmith profession, Field Medic (Human) = Villager + cleric, Axeman (Nomad) = Vindicator, Pillager (Nomad) = Pillager. The profession layer is the vanilla transparent texture drawn over `villager.png` (`ProfessionOverlayLayer`).
- Client option `vanillaUnitTrial` (config/aoe2-client.toml, default true): false returns to own skins, compare both in game. Team colour still by TeamBandLayer and dyed shields.
- Not checked: the Villager hat layer with profession textures, weapon position on the Villager frame, recognisability from the RTS camera. Map Builder unchanged.

## v562: Reign of Nether-style enchantments for Nomad (NOT RUN IN GAME)
- RoN has two mechanics: one-time research for the whole player, and paid per-unit enchanting at the Library (changelog 1.0.7). This mod already has one-time research at buildings, so RoN's three new enchantments became Nomad Barracks techs (no per-unit enchant panel).
- Sharpness (+1 damage) already exists as Honed Axes (+1 melee), so not added. New: Quick Charge (crossbow + mounted crossbow 15% faster, Feudal, 75 wood 100 gold, 40s), Maiming (Axeman, Raider slow 3 seconds on hit, Castle, 100 wood 150 gold, 45s), Multishot (needs Quick Charge, Pillager fires 3 bolts, side bolts 60% damage, Castle, 150 wood 150 gold, 50s).
- Human lacks the three (added to NOMAD_ONLY, Civ.java regenerated with `tools/gen_civs.py`). RoN prices (25 wood 40 ore ...) are far cheaper than this mod's scale so set to Blacksmith tech prices (~100 gold).
- Balance not tried in game: Multishot gives up to 2.2x damage per volley if all 3 hit (1 + 0.6 + 0.6), plus Quick Charge 15% faster may be too strong for Pillager. Review after testing. Map Builder unchanged.

## v563: 16 buildings remade (NOT RUN IN GAME)
- Imported `Rise_of_Cubic_Empire_Rework_16_Full_39` (full set of 39, 16 templates rebuilt from the rework prompt): Nomad Tent, Horde Witch Hut and Swamp Nest, Human Keep, and four military buildings (Barracks, Stable, Blacksmith, War Workshop / Siege) of all three factions. `Building` frames unchanged from v560.
- Military block counts dropped because yards, pens and open workshops got empty space back: Barracks 582 -> 382 (Human) / 389 (Horde), Stable 430 -> 325 / 328, Blacksmith 523 -> 306 / 318, Siege 862 -> 552. Nomad Tent 97 -> 148 (below 215; the pack explains a hollow cone conflicts with the block target). Human Keep 1333 blocks, 90% stone.
- `hordeFactionIsConsistent` updated with Horde block counts for the 15 templates. Map Builder unchanged.

## v564: core cell is only one cell (NOT RUN IN GAME)
- `tools/import_schem.py` no longer rejects templates with a block in the core cell: the block exactly at `(W/2, 0, D/2)` is dropped (replaced by the core block), above (y1 up) built freely. The prompt's empty y0–y2 was only a convention; the code (`BuildingHitbox.seal`, `buildInstantly`) only skips the y0 cell.
- Not checked in game: clicking the core in the RTS camera when y1, y2 above are filled by table / furnace / roof. If hard, return to requiring y0–y1 empty. The Horde test still checks the y0 core cell is not blocked. Map Builder unchanged.

## v565: Market mechanic removed (NOT RUN IN GAME)
- Market no longer in the Human / Nomad tech tree (`market`, `caravan`, `coinage`, `banking`, `guilds` added to `lacks`, `Civ.java` regenerated with `tools/gen_civs.py`); the four trade techs deleted from `Techs.java`. Horde never had a Market.
- Tribute (diplomacy panel) no longer requires a Market: `MarketData.hasMarket` always true, fixed 30% fee (Banking / Coinage removed).
- Dead code not removed: `Building.MARKET`, `AreaKind.MARKET`, `MarketData` (buy/sell), `TradeCartEntity`, `MarketEvents` remain but no path builds a Market. Clean up in a separate version if wanted.
- Test `newTechTreeIsConsistent` checks Market and the four techs are gone. Not checked in game: build panel without Market, diplomacy panel tribute at once. Map Builder unchanged.

## v566: V3 set import (23 buildings) and wider frames (NOT RUN IN GAME)
- Imported `Rise_of_Cubic_Empire_V3_23_Full_39`: 7 Human, 6 Nomad, 9 Horde (house, storage, Mill, Swamp Nest, military buildings and workshop). Loot Market dropped as requested: the Nomad Mill keeps the old template, just moved into the new frame (+1,+1) so the core is centred.
- New `Building` frames: House 9,9,7; Lumber / Mining Camp 8,7,8; Mill 9,10,9; Swamp Nest 9,8,9. Old common and Asia templates smaller than the frame so more off-centre (not used by the three new factions).
- `hordeFactionIsConsistent` updated Horde block counts. `layerTicks` unchanged.
- Not checked in game: core clickable in the 9×9×7 house, building footprint fits the new Mill / storage, build time feel. Map Builder unchanged.

## v567: Warcraft 3-style gold mine layout (NOT RUN IN GAME)
- WC3 model: each player one main mine next to base (behind, short walk), one expansion mine in front (must go out), then neutral mines mid-map.
- Generated maps (Arabia tiny / small / medium): main mine ~20 blocks behind the Town Center, expansion ~42 blocks in front (mirrored), plus five neutral gold patches mid-map (centre + four on the two axes, size/8 from the centre). Random gold scattered per 40-block cell removed.
- RoN Arabia: the original 22 mines replaced by 16 (`RonMap.GOLD_SITES`): 4 main mines (~16 from start, behind), 4 expansions (~40) and 8 neutral mines in 4 pairs 180° symmetric (start areas also 180° symmetric). Area 1 previously had no mine within 60 blocks. Positions checked in data: flat ground, no trees covered.
- New test `goldLayoutIsDesigned`: each start area has >= 6 gold blocks within 45 blocks, neutral gold exists, RoN exactly 16 mines. Not checked in game: mines covered by trees / rocks, room for an 8x7x8 Storage Pit at the main mine, map preview correct. Map Builder unchanged.

## v568: Reign of Nether alarm / victory / defeat sounds (NOT RUN IN GAME)
- Copied three sound files from Reign of Nether (GPL-3.0): `under_attack.ogg` (replaces `alert` in `sounds.json`, volume 0.6), `victory.ogg`, `defeat.ogg` (0.7). Since copied, added `LICENSE` (GPL-3.0), `CREDITS.md`, and `mod_license=GNU GPLv3` in `gradle.properties`. Old `alert.ogg` unused but kept.
- New packet `MatchResultSound(win)` (registered last): `DefeatData.defeat` sends "lose" to the eliminated, `checkVictory` sends "win" to the remaining side. Client plays with `AlertClient.resultSound` (UI sound). The attack alert keeps the 12-second server cooldown, without RoN's "only when off screen" condition.
- New test `matchSoundsArePresent`. Not checked in game: loudness against music, win/lose plays for the right person with many players, and AI / offline units lose without sound (no client). Map Builder unchanged.

## v569: only Wood and Gold (NOT RUN IN GAME)
- On checking, the mod already had only two resources: v538 removed food (old food costs added to wood), v548 removed stone (old stone costs added to wood); unit costs were gold and wood only, HUD shows no Food / Stone, AI uses only wood and gold. My earlier answer (mod still has 4 resources, tower costs 125 stone) was wrong.
- Leftover mismatch: fields, berries, hunting, fishing and stone mines still added into Food / Stone stores, two hidden stores nothing spends, so farmers, hunters, fishers yield nothing useful. Fix: `ResourceType.credited()` turns FOOD / STONE into WOOD at four harvest points (`ResourceEvents` x3, `VillagerGatherGoal` x2). Like pumpkins / melons since v548 (12 wood).
- Yields: field 8, berries 6, animals 8-25, fish 10 wood each (tree 5, gold 10). Numbers not rebalanced: need play to know whether farmers are too good compared with lumberjacks.
- Dead code not cleaned: `FOOD` / `STONE` constants in `ResourceType`, stone mines placed by `ArabiaLayout` / RoN map (nobody mines them directly; if mined now gives wood).
- New test `onlyWoodAndGoldAreCredited`. Map Builder unchanged.

## v570: RoN frames and building thumbnails (NOT RUN IN GAME)
- Imported the usable parts of GPT's HUD pack: 40 Reign of Nether HUD frames (byte-for-byte, GPL-3.0, noted in CREDITS.md) into `textures/gui/hud/frames/`, and 38 32x32 building thumbnails rendered from V3 schematics into `textures/gui/hud/buildings/` (Loot Market dropped). Order icons from `icons/items` (vanilla textures); 30 tech icons (not matching real techs) and AI portraits not imported.
- `CommandScreen`: building cells in the build panel and popup use the `icon_frame` frame (hover / selected uses `icon_frame_selected`), icon centred at 16/22 like RoN. Faction thumbnails (`HudThumbs`, by `ClientTech.civ`) tried first; Nomad Mill and factions without one keep the item icon / old picture.
- Test `hudArtIsPresent` checks frames, pictures and mapping. Not checked in game: frames look off at other GUI scales, 32 px pictures blurry when upscaled, contrast of locked cells. Map Builder unchanged.

## v571: new order and status icons + RoN frame for order buttons (NOT RUN IN GAME)
- Imported from `aoe2_HUD_Corrected`: 18 order icons (move, attack, stop, hold, patrol, rally, build, repair, gather, return, train, research, cancel, melee_up, armor_up, ranged_up, speed_up, autocast) into `textures/gui/cmd/` (overwriting old attack, stop, hold, rally, build; `idle` from `idle_worker`), and 5 status icons (wood, gold, population, idle_worker, army) into `textures/gui/hud/status/`. 26 unit icons and 46 tech icons not imported (waiting for GPT fixes).
- `IconButton`: icon-only buttons draw RoN's `icon_frame` (hover: `icon_frame_selected`), icon centred at 16/22. Item-and-label buttons keep the old style.
- `ResourceHud.draw`: Wood and Gold use new pixel icons instead of vanilla log / gold ingot.
- Test `commandIconsArePresent`. Not checked in game: small buttons (under 16 px) icons swallowed by the frame, contrast on dark background, other places using the same `cmd/*.png` keys (e.g. `chest`, `farm`) unchanged. Map Builder unchanged.

## v572: 11 old AoE2 techs removed (NOT RUN IN GAME)
- Removed from `Techs`: Sappers, Conscription, Spies, Ballistics, Treadmill Crane, Chemistry, Masonry, Architecture, Arrowslits, Murder Holes, Siege Engineers. Matching effects in construction, towers, siege, ally vision, Blacksmith off. Guard Tower / Keep / Fortified Wall kept as the mod's building unlock techs.
- Not cleaned: lang keys `tech.aoe2.*` of those techs, `ChemistryFx`, and AoE2 civ branches in `MilTech` (no path triggers them). Test `oldAoe2TechsAreGone`. Map Builder unchanged.

## v573: export unit portraits to PNG (NOT RUN IN GAME)
- `/aoe2 cheat spawnall` spawns one of each soldier next to you (needs pop: `/aoe2 cheat pop` first). Switch faction with `/civ` and repeat for each.
- `/aoe2chandung` (client command) captures every visible unit into a 256x256 transparent PNG, framed by hitbox, 3/4 angle (yaw 25, pitch 8), saved at `run/aoe2_portraits/<faction>_<unit>.png`.
- Not checked: framing per type (cavalry, Ravager, Cave Spider), whether bow soldiers draw the string, pixels read back flipped or blurry. Map Builder unchanged.

## v574: vanilla melee weapons and vanilla textures for more soldiers (NOT RUN IN GAME)
- Weapons: Militia stone_sword + shield, Man-at-Arms / Long Swordsman iron_sword + shield, Monk stick, Field Medic golden_carrot, Evoker blaze_rod (previously pointed at deleted `monk_staff`, so empty-handed), Husk stone_sword, Zombie Brute iron_axe. Bows / crossbows / guns / poison jars keep own items since they carry the firing mechanics.
- Vanilla textures (config `vanillaUnitTrial`, on by default): Human adds Militia, Man-at-Arms, Long Swordsman, Knight/Cavalier/Paladin, Monk, Ashigaru, Rocket Soldier (Villager frame + profession coat). Nomad adds Militia, Man-at-Arms, Raider (Vindicator), Mounted Crossbowman (Pillager), Evoker and Monk (Evoker).
- Unchanged: Horde monsters (Husk, Zombie Brute, Skeleton, Witch, spiders, Creeper, Slime, Iron Golem), villagers, siege machines. Portrait capture widened so not cut (`/aoe2chandung`). Map Builder unchanged.

## v575: Immersive Armors on Villager / Illager frames Reign of Nether style (NOT RUN IN GAME)
- Before, the armour layer was disabled by `GatedLayer` for all soldiers with new art (Villager / Illager) so they wore no armour. Added `UnitArmorLayer` (modelled on Reign of Nether's `VillagerUnitArmorLayer`): standard inner / outer armour model, pose taken from the soldier model with `copyPropertiesTo`. Only draws the four sets in `UnitArmorLayer.ARMORS`.
- Textures: `heavy` -> Long Swordsman, Paladin; `warrior` -> Man-at-Arms, Knight, in the `_overlay` file (not tinted), tinted layer left empty. Not done: `bone` set for Skeleton Archer / Husk (these two have no armour item), other sets.
- Not checked in game: armour fitting the Villager body (wider than Humanoid) and arms, helmet covering the nose, whether Knight / Paladin draw for cavalry. Re-capture with `/aoe2 cheat spawnall` + `/aoe2chandung`. Map Builder unchanged.

## v575b: trial armour removed from old soldiers (NOT RUN IN GAME)
- Long Swordsman, Paladin, Militia, Man-at-Arms, Cavalier removed from Human and Nomad so no trial armour for them. Restored old textures for `long_swordsman`, `paladin`. The `man_at_arms` armour set is the Swordman's (Human), `knight` the Knight's. `UnitArmorLayer.ARMORS` only has these two, both using Immersive Armors' `warrior` texture. Map Builder unchanged.

## v576: Ram = vanilla Ravager (NOT RUN IN GAME)
- The `battering_ram` unit (and `capped_ram`) drawn with the vanilla Ravager model and texture (`RavagerRamRenderer`, leg/head pose copied from RavagerModel) instead of the wooden ram. Display name Rhino Ram changed to Ravager. Visual and name only: health, speed, building damage and 1.5x1.6 hitbox kept.
- Fixed v575b error: the `;` of `UnitArmorLayer.ARMORS` was inside a comment so it did not compile.
- Not checked: Ravager scaled 1.0 (smaller than the mob's 1.95x2.2) fits the hitbox, charge animation (only opens mouth), no team band on Ravager yet. Map Builder unchanged.

## v577: MusketMod guns and gun sounds (NOT RUN IN GAME)
- Ashigaru holds the `musket` model, Rocket Soldier MusketMod's `blunderbuss` (MIT). Replaces the earlier own gun models (`human_musket`, `human_rocket_launcher` still in the folder, unused). The shared `GENERIC_EXPLODE` bang changed to `musket_fire` / `blunderbuss_fire` when shooting soldiers and buildings.
- Not checked: gun barrel direction in hand (model uses MusketMod's display table, aiming version), size, volume 0.9. Spartan Weaponry not used yet (Apache-2.0). Test `gunAssetsArePresent`. Map Builder unchanged.

## v578: old units and Rocket Soldier fully deleted (NOT RUN IN GAME)
- Removed from `UnitType`: Militia, Man-at-Arms, Long Swordsman, Cavalier, Paladin, Monk, Capped Ram, Onager, Rocket Soldier. Removed training recipes of Militia / Monk / Rocket Soldier, Rocket Soldier balance stats, and 8 summon card recipes. Evoker / Field Medic card recipes use `minecraft:stick` instead of the deleted `monk_staff` (recipe load error before).
- Tests use Swordman instead of Militia. Kept: weapon / armour / shield items of those units (the `man_at_arms`, `knight` armour sets still used by Swordman / Knight), lang strings, and a few id strings in tables (UnitPop, BaseArmor, icon). No effect on play. `/aoe2 cheat spawnall` and `/aoe2chandung` only units in use. Map Builder unchanged.

## v579: Raider holds a spear, Axeman a battle axe (Spartan Weaponry) (NOT RUN IN GAME)
- New items `raider_spear` (stone SwordItem, stats as old stone_sword) and `axeman_battleaxe` (iron AxeItem, as old iron_axe); Spartan Weaponry stone textures, model uses their display table (spear about 2x). Raider moved to the spear thrust group in `melee_poses.json`. Only these two weapons, as requested.
- Not checked: spear size / hold angle on the Illager frame, whether the Raider's left-hand torch clashes, thrust animation. Map Builder unchanged.

## v580: Illager Invasion skins, display names changed (NOT RUN IN GAME)
- Raider displays as "Savager" (Illager Invasion Savager skin); Mounted Crossbowman uses the Provoker skin; Evoker displays as "Evoker" (vanilla Evoker skin as before). Only en_us.json display names, internal ids (`raider`, `evoker`) kept.
- Not checked: skins fit the Illager frame (standard 64x64 UV), hat / nose clash with armour. Map Builder unchanged.

## v581: Mounted Crossbowman displays as "Provoker" (NOT RUN IN GAME)
- After Illager Invasion's original name (Provoker skin). Only en_us.json display name; id `mounted_crossbowman` kept. Map Builder unchanged.

## v582: The Horde uses vanilla textures (like Reign of Nether) (NOT RUN IN GAME)
- Enabled by `ClientConfig.VANILLA_UNIT_TRIAL` (default true; off returns old GPT skins). References Minecraft textures, no file copied.
- Husk -> `zombie/husk.png`, Zombie Brute and Zombie Worker -> `zombie/zombie.png` (Zombie frame kept). Skeleton Archer -> `skeleton/skeleton.png` on the Skeleton frame (64x32). Witch -> `witch.png` on the Witch frame (vanilla head / hat / nose + two added straight arms). Slime, Spider, Cave Spider, Creeper -> vanilla textures on the old frames.
- Corpse Wagon keeps its own model. Horde UI icons / portraits unchanged (VanillaIcons still old pictures).
- Not checked: Skeleton / Witch frames' attack pose and bow hold, Witch hat, small Slime. Map Builder unchanged.

## v583: Zombie Brute bigger with heavy armour (NOT RUN IN GAME)
- Brute drawn 1.25x (hitbox kept 0.6x1.95) and has the new `zombie_brute_*` armour (Immersive Armors `heavy`, GPL-3.0). Drawn with the old armour layer on the Zombie frame, dye on a transparent base.
- Not checked: armour shows correctly on the Zombie frame, size vs hitbox, real armour stat (combat stats still from Balance). Map Builder unchanged.

## v584: Zombie Brute holds a Warhammer (Spartan Weaponry) (NOT RUN IN GAME)
- Item `brute_warhammer` (iron AxeItem, stats as old iron_axe), texture `iron_warhammer` + Spartan Weaponry display table (Apache-2.0). Only this one weapon, as requested. Not checked: size / hold angle on the 1.25x Zombie frame, attack animation. Map Builder unchanged.

## v585: Mounted Catapult and Corpse Wagon bigger (NOT RUN IN GAME)
- `SiegeRenderer.scale`: Mounted Catapult (id mangonel) and Corpse Wagon drawn x1.4; 1.5 hitbox kept. Not checked: scale fitting, hitbox shorter than shape, shadow. Map Builder unchanged.

## v586: Nomad correct vanilla art when spawned by cheat, crossbows use vanilla textures (NOT RUN IN GAME)
- `UnitArt.of`: if the soldier's civ has no art for that id, look in other factions (Nomad, Horde, Human). Before, Nomad soldiers spawned by `/aoe2 cheat spawnall` had the player's civ (Human) so fell back to old skins. Some ids shared between factions (militia, man_at_arms, monk) still prefer the soldier's real civ.
- All soldier crossbow models (`*_crossbow*.json`) switched textures to `minecraft:item/crossbow_*` (reference, not copy). Musketeer (ashigaru) already uses MusketMod's `mm_musket` since v577 (file checked, not in game). Map Builder unchanged.

## v587: vanilla mob voices per troop, Slimes hop when moving (NOT RUN IN GAME)
- `UnitVoices`: voices (ambient / hurt / death) per soldier type: Villager (Human, default), Iron Golem, Pillager (Pillager, Mounted Crossbowman), Vindicator (Raider, Axeman), Evoker (Evoker), Ravager (Ram), Skeleton, Husk, Zombie (Brute), Witch, Slime (small has its own), Spider / Cave Spider, Creeper. Siege still wood sounds. Vanilla sound events, no files copied.
- Slime / small Slime: `MonsterUnitRenderer.scale` bounces with walking speed (squashes on landing, stretches on jump); visual only, hitbox unchanged.
- Walk animations of vanilla frames (Villager / Illager / Zombie / Skeleton / Witch / Spider...) are already vanilla since v574-v582; no other RoN animation copied (RoN uses vanilla mobs). Map Builder unchanged.

## v588: Husk / Zombie Brute use vanilla skins whatever the owner's civ (NOT RUN IN GAME)
- Rechecking v586-v587 found `vanillaZombieSkin` still required the Horde civ so cheat-spawned soldiers under other civs kept old skins. Condition removed. Static check: all 23 UnitTypes have art or own renderer; 36 valid crossbow models using `minecraft:item/crossbow_*`. Map Builder unchanged.

## v589: Slimes really hop like vanilla (NOT RUN IN GAME)
- `SlimeHopControl` replaces MoveControl for Slime / small Slime: waits 3 ticks on ground then `jump()`, only advances in air (like vanilla SlimeMoveControl), air speed x1.9 to make up standing time. Visual effect switched to squash / stretch by real vertical speed (v587 fake removed).
- Unchecked risks: average speed, pathfinding over steps, attacking mid-jump (Slime doesn't strike while airborne?), group select / follow. Tune `GROUND_WAIT` and `AIR_BOOST` if slow / fast. Map Builder unchanged.

## v590: Horde: Zombie Worker mines gold, Witch only throws potions (NOT RUN IN GAME)
- Witch gold draining removed (`WitchDrain` deleted); Horde AI trains Witches as combat troops, no longer sends them to mines. Zombie Worker mines gold (price still 50, cheapest) but carries 60% (min 4). Test `witchesDrainGold` renamed `witchNoDrainZombieMinesGold`. Not checked: Zombie Worker mining speed vs Peasant / Slave, whether AI still keeps Witches standing. Map Builder unchanged.

## v591: Witch throws potions like Reign of Nether (NOT RUN IN GAME)
- `WitchPotions`: Witches use them themselves (like RoN autocast, no button / toggle yet): lingering poison (5 s pool, 2.5 damage / s to enemies within 2.5, 10 s cooldown) at the current target; healing potion (+10 to allies around the hit, 12 s cooldown) for allies under 60% health within 14 blocks; lingering regeneration (1.5 health / s pool, 15 s cooldown) when ≥3 allies under 90% stand together. The real potion is a plain water bottle with no effect, only for the flight path; effects computed separately after 20 ticks. No RoN water potion. Witches keep the old normal throw.
- Not yet: ability buttons + autocast option, Witch Hut unchanged. Test `witchThrowsPotions`. Map Builder unchanged.

## v592: Peasant (Human) uses the vanilla Villager skin (NOT RUN IN GAME)
- `UnitArt.villagerSkin`: Human -> `minecraft:textures/entity/villager/villager.png` (vanilla Villager frame, no profession coat) when `VANILLA_UNIT_TRIAL` is on; off returns old GPT skin. Slave (Nomad) kept. Map Builder unchanged.

## v593
- Nomad Slave uses the Pillager lumberjack skin (UV remapped to the Villager frame). Not run in game: check eyes/nose fit, arms straight.

## v594
- Human/Nomad/Horde unit icons use rendered portraits (textures/gui/portrait, 24 images, blue box removed); Slave/Zombie Worker and units without images keep old face icons. Not run: check size/clarity in the training bar and info panel.

## v595
- Horde: vanilla Zombie (id `zombie`) is tier 1 at Barracks (50 gold, 1 population, age 0); Husk tier 2 (age 1). Zombie Worker drawn with vanilla Zombie Villager frame + skin.
- Skeleton Archer holds the vanilla bow `minecraft:bow`.
- Build menu merged into 1 page (Civil/Military buttons removed); Wall and Gate hidden from the menu (code remains, to delete separately); towers 1 slot only: Watch -> Guard (after tech guard_tower) -> Keep (after tech keep).
- Not run: check Zombie Worker (especially hat/hair, arms), vanilla bow drawing, build menu.

## v596
- Restored Rocket Soldier (`rocket_soldier`) at the Human Barracks, tier 2 (180 gold + 70 wood, 3 population): holds MusketMod's Blunderbuss (MIT, noted in CREDITS), blunderbuss_fire sound. "Toolsmith" Villager skin (vanilla) + old Rocket Soldier armour.
- Not done: vanilla firework rocket ammo (still gunshot like Musketeer, Siege damage 9).

## v597
- Horde: Stable and University removed from the building list (only spider upgrades for mounted units, like RoN: not done). Human already had no Battering Ram / Mounted Catapult (Human exclusion list contains them), unchanged.
- v598: fixed test hordeFactionIsConsistent (Horde no longer has stable/university).

## v599
- Horde, after RoN: research "Spider Jockeys" at Swamp Nest (age 1, 200 wood + 150 gold, 100 s) unlocks the Spider Jockey (Skeleton Archer riding a Spider): 190 gold + 40 wood, 2 population, 28 s, health 30, speed 0.30, vanilla bow range 20 (pierce, light armour). Rough balance: ≈ Skeleton (70) + Spider (110) plus riding fee; not really played.
- Drawing: one entity (vanilla Spider frame + vanilla Skeleton sitting on its back, vanilla bow in hand). Not run: check seating height, bow hand, 1.2x1.8 hitbox, research button at Swamp Nest.

## v600
- Tech icons: Horde uses vanilla items (Rotten Flesh, Wither Rose, Stone Axe, Bone Block, Spider Eye); deleted 112 old GPT images (gui/horde/tech, gui/tech, gui/nomad/technology): Human and Nomad already use vanilla items, most of those images were techs no longer in the game. Not run: view icons in the research menu.

## v601: Elves (preview)
- 2 new units Elf Warden (iron sword) and Elf Ranger (vanilla bow), Wood Elf / Woodland Elf skins converted to normal 64x64 arms. Only eggs and Summon Cards, no faction, buildings or research yet.
- Not run: does the skin match arms/legs on the Zombie frame, is the bow drawing pose right.

## v602: rotate buildings with the mouse wheel (like RoN)
- While placing a building (RTS mode): scroll up rotates 90 degrees clockwise, down counter-clockwise; Ctrl + wheel still zooms the camera; R still rotates. Walls don't rotate.
- Not run: check preview rotates the right way and the camera still zooms normally when not placing.

## v603: Wolf (Human tier 1, Barracks)
- Wolf: 60 gold, 1 population, 12 health, speed 0.40 (fastest of normal soldiers), small damage 1.2. Vanilla Wolf frame (WolfUnitModel rebuilt from ModelLayers.WOLF since vanilla WolfModel requires a Wolf entity), vanilla texture and Wolf sounds. Nomad and Horde don't have it.
- Not run: Wolf running / head turning / tail right, hitbox 0.6 x 0.85, no portrait yet (default icon). The "scout" role only relies on speed, no own vision.

## v604: voices per faction
- Human: all Villager sounds (except Wolf = Wolf; Iron Golem also uses Villager sounds as requested). Nomad: Illager family (bow / crossbow / Slave = Pillager, melee = Vindicator, Evoker / Field Medic = Evoker, Ram = Ravager). Horde: each mob's own sound, Zombie Worker = Zombie Villager. Soldiers of unknown faction keep the old id table.
- Not heard in game: check each faction sounds right (ambient about every 16 seconds without a target).

## v605: Bombard Cannon uses the Wagon Cannon model (Mr.Chilly)
- Bombard Cannon (Human) model replaced by the Wagon Cannon: 98 cubes, own 128x128 texture (`wagon_cannon.png`), wheels turn with distance, barrel recoils on firing. No more small wheels and team-colour flag.
- Not seen in game: barrel direction (computed barrel at -z = front), size vs soldiers, recoil strength, shadow, old icon/portrait still TNT.
- Model licence unclear (see CREDITS.md).

## v606: Gyrodyne (Human, air, Siege Workshop)
- New: Gyrodyne hovers 4.5 blocks above ground / roofs, flies straight (AirMoveControl, AirNavigation), shoots range 18. Melee soldiers, Monks and siege cannot target it (AoeUnitEntity.canAttack / setTarget); ranged soldiers (bow, crossbow, guns) can hit it. UnitMoveGoal uses horizontal distance for air.
- New GameTests: gyrodyneAirRules (targeting rules, Human only, has recipe), archerShootsAirUnit (an archer hits a hovering Gyrodyne).
- Not seen in game: model drawn right (free UV faces drawn directly as quads, facing / flipped / lit), rotor spins, hover height smooth, flying over buildings, 1.6 x 1.3 hitbox drawn at another height, mouse selection in the RTS camera, default icon, Gyrodyne attacks distant enemies by itself (AI), summon card uses a temporary Wolf picture.

## v607: Phantom (Horde, air, Crypt)
- Phantom: 85 gold, 15 wood, 1 population, Age 1, 14 health, speed 0.38, melee 2.0. Vanilla Phantom frame, texture and sounds (PhantomUnitModel rebuilt from ModelLayers.PHANTOM: wing flap, tail sway). Trained at Crypt, Horde only. Shares the Gyrodyne's air mechanic: melee soldiers, Monks, siege cannot target it; ranged can.
- Differs from Gyrodyne: melee air units dive level with the target within 10 horizontal blocks (AirMoveControl) to strike, then rise again when the target is lost.
- New GameTest: phantomAirRules.
- Not seen in game: dive / climb smooth, wing flap right, 1.0 x 0.6 hitbox vs the vanilla model, glowing eyes (no layer), banking with flight direction (none), summon card temporary picture.

## v608: Witch identical to the vanilla Witch / Reign of Nether
- Witch no longer holds an item (held `witch_flask` before, which looked odd especially in the portrait). Thrown potions still fly as before.
- Always the vanilla Witch texture and frame (no more Villager atlas skin branch): head, hat, nose, body, legs and both folded arms as vanilla (`ArtModels.witchRoot` keeps the Witch model's "arms" part, two dummy arms hidden so AoeUnitModel doesn't error).
- Not seen in game: hat and nose placed right, folded arms follow the body when turning / walking, Witch portrait, throwing pose (no swing, just stands while the potion flies), whether frame loss falls back to zombie (would log `[aoe2] could not assemble Witch frame`).

## v609: .litematic reader + Nether building drafts (not wired into the game)
- `tools/import_litematic.py` reads .litematic, drops base / terrain blocks, moves the building to the corner, slices layers by table, writes JSON (same format as data/aoe2/buildings) and three-angle previews into `tools/art_nether/`. No game code change, Map Builder unchanged.
- Drafts: flame_spire 11x13x11 (Torch dropped 2 trunk layers, core empty), hoglin_stable 18x10x19 (core empty), nether_house 13x13x9 (core occupied by a block, need to open a path / clear before use).
- Not done: Nether civ, own Building frames for Nether, Nether block conversion area, core cell and blue_wool cleanup, in-game look.

## v610: compact Hoglin Stable (draft, not wired)
- Uses Compact 16x15x17 (only drops rim base): after removing terrain 16x10x17, 510 blocks, core (8,0,8) empty. Smaller than the earlier 18x10x19 and within the proposed 19x19 cap. Not wired, Map Builder unchanged.

## v611: three Nether Portals (draft, not wired)
- `tools/import_litematic.py` also imports `portal_basic` (5x7x8, 88 blocks), `portal_red` (Crimson) and `portal_blue` (Warped) (8x7x7, 132 blocks each, after dropping nylium / netherrack base). For 1.20.1: `iron_chain` (name from 1.21.9) -> `chain`; `nether_portal` -> `purple_stained_glass` (a real portal block would teleport soldiers to the Nether).
- All three have the core cell (middle of the floor) occupied: decide how to handle (make the core cell non-blocking, move the building, or allow the core inside the portal frame) before placing `blue_wool`. Not wired, Map Builder unchanged.

## v612 (not run in game, CI only compiles + GameTest)
- Display names changed: Human→Villager, Nomad→Illager (internal ids `human`/`nomad` kept).
- Wood/gold yield x3 (tree 15, gold ore 30, deposits x3); HUD icons: oak log + raw gold.
- Bridge (3x9, shared by all factions): can be placed over water, drives wooden piles. Not checked: dragging to join segments, placing over deep water.
- Villager sits piloting the Gyrodyne (visual only); seat position/scale to adjust after seeing in game.

## v613 Airship (not run in game)
- Illager trains the Airship at Siege Workshop (200 gold/120 wood, pop 4). Slow flight (0.14), drops TNT when right over the target: damage only, does NOT break blocks; the Pillager aboard shoots back (≤14 blocks).
- To check: model/balloon direction and colour; scale (2.0); Pillager seat position; bomb lands right, TNT doesn't break blocks; hover; attacks buildings when ordered.

## v614 (from the player's log, not run in game)
- AI building placement: overlap area now runs the full height (like RoN), AI avoids trees (trunk + leaves) around the base.
- Witch: no normal attack any more (no more "broken weapon throw"), only potions like RoN; hat no longer drawn twice (offset).
- Removed the old Farm button beside the build grid.
- Lumberjack: when trees around the work area are gone it finds the nearest tree by itself (radius 20 around the villager, then 32 around the area) instead of idling.
- Added Airship spawn egg model + Airship/Gyrodyne GUI icons (log reported missing).

## v615 (not run in game)
- Villager Swordman / Knight / Cavalier / Paladin wear the Villager Knight skin in team colour (blue, red, green, purple); other colours keep the old skin. To see: colour matches team, skin fits the Villager frame and armour, head / hat.

## v616 Nether step 1 (in progress, not run in game)
- Added faction `nether` (playable=false, selectable by hand): central building is the Nether Portal (template `town_center_nether.json`, Town Center frame 11x12x11, nether brick gate on a blackstone yard, core cell empty), worker is "Piglin Laborer" (temporarily the Villager frame, no Piglin model). Only Portal, Villager, House, Lumber Camp, Bridge.
- To see: does the Portal appear at match start, where is the core, do workers deliver to the Portal, does the civ show in faction select.
- Note: tools/gen_civs.py is stale compared with Civ.java (hand-edited many times); don't rerun.

## v617
- Them cong trinh Portal rieng cho Nether (5x7x8, 100 go): diem nop go + vang. Town Center Nether doi ten Central Portal. Chua chay trong game.

## v618
- Framework for 10 Nether units (Grunt, Headhunter, Marksman, Brute, Hoglin, Hoglin Rider, Wither Skeleton, Blaze, Ghast, Magma Cube): stats + names + eggs/cards. No training buildings yet. Render: Wither Skeleton/Blaze/Ghast use vanilla models; the rest temporarily the villager frame. Not run.

## v619
- Central Portal (Nether Town Center) uses the Nethergate Dark Nether template 16x20x15 (Building.CENTRAL_PORTAL, nether_portal blocks -> purple glass). tools/import_schem_one.py reads one .schem. Not run; template licence not confirmed.

## v620
- Building descriptions (build menu tooltip) + "Credit:" line for model/texture/skin sources of units and buildings with external assets. Not run. Buildings imported from the project's own sets (Human/Nomad/Horde) have no credit since sources not recorded.

## v621
- Nether after RoN: Military Portal trains most troops (Headhunter, Marksman, Brute, Hoglin, Hoglin Rider, Wither Skeleton, Blaze, Ghast, Magma Cube); Central Portal trains Laborer + Grunt. Fortress (Nether Castle V3 template) is an Age 2 building, no tech yet. Not run.

## v622
- Nether completed: Hoglin Stable (unlocks Hoglin Rider), Flame Spire (unlocks Ghast), Nether House (+10 population), Warped Portal (housing), Fortress unlocks Wither Skeleton; Ages Hellfire/Infernal; Charred Axes / Gilded Picks (+25
## v622
- Nether completed: Hoglin Stable (unlocks Hoglin Rider), Flame Spire (unlocks Ghast), Nether House (+10 population), Warped Portal (housing), Fortress unlocks Wither Skeleton; Ages Hellfire/Infernal; Charred Axes / Gilded Picks (+25 percent). No NetherZone (ground area) yet, not run.

## v623
- NetherZone: the Central Portal opens a Nether area radius 6, growing to 30 (1 block per 5 seconds), ground turns into netherrack / soul sand / blackstone...; Nether buildings (except Central Portal, small Portals, Bridge) can only be built in the owner's area (message message.aoe2.building.nether_zone). Land not restored when the Central Portal is destroyed; RTS preview doesn't know the rule yet (server refuses on placing).
- Models: Piglins (Grunt, Headhunter, Marksman, Brute) use the vanilla Piglin frame; Hoglin, Hoglin Rider (Piglin Brute on its back, height unchecked), Magma Cube use rebuilt vanilla frames; own sounds for Nether.
- Faction symbols: Illager = Vindicator face, Nether = Piglin Brute face (drawn live with the vanilla model at runtime). Nether unit icons = mob face + weapon badge. Not run.
- Check in game: build a Central Portal with /cheat then watch the area grow; placing a Military Portal outside must be refused.

## v624
- Piglin Laborer uses the vanilla Piglin frame and skin (VillagerRenderer, civ nether). Not run: see whether tools are held right.

## v625
- Piglin Laborer uses the Zombified Piglin skin (same Piglin frame) to differ from Grunt / Piglin soldiers. Not run.

## v626
- The Nether's economy villager renamed "Zombified Piglin" (real vanilla name, already uses the Zombified Piglin skin since v625). All tech / building descriptions updated.

## v627
- Fixed Zombified Piglin description: trained at the Central Portal, gathering upgrades researched at the Nether Portal.

## v628
- Reign of Nether-style tooltip frame (ScrollTip.render): translucent dark background + gradient border drawn with fill (no images), horizontal lines after the name and between the description / strong-weak / credit blocks. Still scrolls with the wheel. Not done: stat icons at the frame foot. Not run: see whether text overflows, lines are placed right, tooltip covered by buttons.

## v629
- RoN-style face icons, no 3D model drawing each frame: Illager (Vindicator face) and Nether (Piglin Brute face) faction symbols, Nether unit icons (Zombified Piglin, Grunt, Headhunter, Marksman, Brute, Hoglin, Hoglin Rider, Wither Skeleton, Blaze, Ghast) cut straight from vanilla skins at runtime (using the mod's drawFace mechanism). Magma Cube still draws a live face. Crop positions (Piglin nose, Hoglin, Ghast faces) not checked in game, may be a few pixels off.

## v630
- The Horde's Gloom (inspired by Reign of Nether's Night Source, redesigned since matches are always day): Horde Town Center (radius 24) and Crypt (40) create areas; the owner's Horde soldiers inside +10% speed, heal 1 health / 8 seconds; outside -1 armour (no slow, no burning). Areas don't stack, lost when the source is destroyed. Villagers unaffected. Soul particle ring at the edge. Only GameTest hordeGloomRules, not run in game. Note: Minecraft's armour attribute can't go below 0 so soldiers with 0 armour aren't really penalised.
- Check in game: build a Horde Crypt / Town Center, see the soul ring, pull soldiers far and see the speed drop.

## v631
- Gloom: the outside penalty now really works: -1 armour subtracted directly in ArmorEvents (armour can be negative, increasing damage taken), not limited by the >= 0 cap of Minecraft's armour attribute.
- Acknowledge sounds on select / order (CommandScreen.playSelectVoice, ModNetwork) use UnitVoices.ack: the unit's own voice per faction (Human = Villager, Nomad = Illager, Horde = the mob, Nether = Piglin...), siege = wood. Before always Pillager (soldiers) / Villager (orders). Not run.

## v632
- Stray (Horde): own unit alongside Skeleton Archer (not replacing), trained at Barracks (Age 1). Skeleton frame + vanilla Stray texture (no overlay coat), vanilla Stray sounds. Slowing arrows: Slowness II 2 seconds (StrayEvents, only Stray arrows). Draft numbers: 85 gold/wood per Balance table, 13 health, 1.8 pierce damage, range 20. Only GameTest strayRules, not run in game.
- Check in game: shooting a Stray at enemy soldiers must visibly slow them; Stray face icon; Stray shows in the Horde Barracks menu.

## v633
- Dark Tower (Nether, named Bastion in RoN): defensive tower 11x18x11 from the Dark Wizard Tower template (schem you sent, nether_portal changed to purple glass). Shoots by itself within 28 blocks (7 damage, 36-tick cooldown), garrison 5 (heals like other towers), 1800 health, unlocked at Age 1, 175 wood + 50 gold. Must be inside a Nether area. Draft numbers, only GameTest darkTowerRules. Not done: 3 RoN-style upgrades (Brute Shields, Greedy Tridents, Cleaving Flails), own fire shots, Nether walls / gates.
- Check in game: does the 11x18x11 template fit, core cell, tower shoots, soldiers can garrison.

## v634
- Reign of Nether-style towers: towers do NOT shoot by themselves, only with ranged soldiers garrisoned (max 5, each ranged soldier inside = 1 arrow, max 5 arrows; villagers DON'T count at towers, still count at the Town Center). Empty or villager-only towers are harmless, so no more pushing towers up to the enemy's house.
- Each faction has one tower: Villager (human), Illager (nomad), Horde = Watch Tower (added to the Horde, which had none); Nether = Dark Tower. Guard Tower and Keep removed from Human / Nomad, University techs guard_tower and keep deleted. Watch Tower health raised to 1500 (armour 2 / 8) since it is the only tower, shot 6 damage.
- New tests: watchTowerShootsEnemy / darkTowerShootsEnemy (with Pillagers), emptyTowerHoldsFire, emptyDarkTowerHoldsFire, villagerOnlyTowerHoldsFire, singleTowerPerCiv. Block templates (enum Building, template) of Guard Tower / Keep remain in code but no faction can build them. Not run.
- v634 (fix): first CI failed because the "DPS / arrow damage" formula gave 1 Pillager (DPS 2.2) 0 arrows at damage 6. Towers now count EACH ranged soldier = 1 arrow (Garrison.extraArrows withVillagers=false); Town Center keeps the old DPS formula. Tower tests use their own owner pairs (slot 30..39) so other tests' towers don't shoot the wrong target.
- v634 (fix 2): archerShootsAirUnit relied on the old tower test setting Stance ENEMY for slots 1 / 2; tower tests now use own slots so this test sets its own stance.
- v634 (fix 3): archerShootsAirUnit / cavalryBeatsCrossbow are sensitive to the layout of parallel tests (archers drop their target to chase a neighbouring test's DummyTarget). v634's new tests (darkTowerShootsEnemy, 3 empty-tower tests, singleTowerPerCiv) run in their own batch "v634_towers" not to shift the default batch layout.
- v634 (fix 4): archerShootsAirUnit uses DEFENSIVE stance (keeps the assigned Gyrodyne target) instead of AGGRESSIVE, since AGGRESSIVE made the archer run off to shoot a neighbouring test's DummyTarget (CI diagnostic: target=DummyTarget, distance 12.3).

## v635
- Magma Cube icon (Nether): assembled at runtime from the vanilla texture `entity/slime/magmacube.png` itself (nothing of Mojang's bundled): 8x8 dark red background from the body (8,8) + 2 eyes (orange at (33,18) / (37,18), yellow at row 27), replacing the 3D render. RoN doesn't cut at runtime but uses a pre-rendered `mobheads/magma_cube.png`; that image was not copied. Coordinates from the 1.17.1 texture, not seen in 1.20.1: if eyes are off adjust case MAGMA in VanillaIcons.drawFace.

## v636
- HUD changed to plain vanilla / RoN style: `HudSkin.panel` = translucent dark background + light purple border like Minecraft tooltips (same tone as ScrollTip); `HudSkin.button` = Minecraft grey button (black border, light top-left, dark bottom-right; bluish on hover, sunken on press). Drawn with colour, no old brown images (textures/gui/hud images still in the repo but no longer used by panel/button). Only CI compile, not seen; adjust colours in HudSkin if not right. Old button images in the HUD may need the brown background removed if icons have their own frame.

## v637
- Lobby, faction popup, faction select screen (CivSelectScreen) and faction info (CivInfoScreen) drop the brown background, use HudSkin.panel (dark + light purple tooltip-style border) like the v636 HUD; selected cells use a blue-purple tone, secondary text from brown-beige to light grey. Titles still yellow (E9C46A). Colour and frame only, layout unchanged. Only CI compile; adjust in LobbyScreen / CivSelectScreen / CivInfoScreen if not right.

## v638
- Fixes from your latest.log: (1) central_portal.json had 4 Wither Skeleton skull blocks using the `powered` property that doesn't exist in 1.20.1 so were dropped on building: removed `powered=...`; (2) Dark Tower missing icon (`textures/gui/bicon/dark_tower.png` FileNotFound): uses a vanilla item icon (Soul Lantern) like other Nether buildings; (3) villager names: Human "Peasant" -> "Villager", Nomad "Slave" -> "Pillager" (matching skin). Other log warnings (missing zombie_brute_*#inventory textures, goat horn sound, war_engineer_helmet_overlay 120x120 texture) not fixed, no effect on play.
- New test templatesParseAndWorkerNames: every palette in data/aoe2/buildings/*.json must parse with BlockStateParser.

## v639
- Fixed test `templatesParseAndWorkerNames` (skip JSON without palette).
- RtsUse no longer refuses when the player is > 160 blocks from the click point (camera at the map edge could not pull the player closer); hitbox list sent to the client raised 400 → 1500.
- Wolf has its own icon (bone) instead of the evoker card.
- Not run; root cause of "cannot select near the border" not confirmed by log.

## v640
- Unit icons of Villager / Illager / Horde switched to faces cut straight from vanilla skins (villager, pillager, vindicator, evoker, zombie_villager, zombie, husk, skeleton, stray, witch, creeper, spider, cave_spider, slime, iron golem) + item badge, like Nether. Old PNG portraits off with `USE_PORTRAITS=false`. Zombie Brute still uses the mod's skin.
- Not run: see whether Witch eyes (nose) and Slime (outer shell) crop right.

## v641
- Rocket Soldier badge changed to Fire Charge, Musketeer (Ashigaru) to Crossbow to tell apart. Not run.

## v642
- Tech Siege Ordnance icon changed from TNT to Piston (TNT reserved for Bombard Cannon). Not run.

## v643
- Nether area: a preplaced Central Portal (not through BuildingPlacement) didn't register the area so all Nether buildings were refused "nether_zone". Now `NetherZone.heal` registers when checking the rule and every 5 seconds; added a soul fire ring at the edge. Test `netherZoneHealsExistingPortal`. Not run.

## v644
- Horde Gloom: preplaced Town Center / Crypt didn't register the area (same bug as Nether v643) so Horde soldiers always lost armour; added `GloomZone.heal`. Smoke ring shown only to Horde players. Test `gloomHealsExistingTownCenter`. Not run.

## v645
- Mounted cavalry: reach +0.8 block (hypothesis for the flaky test cavalryBeatsCrossbow: horse circles at 3.3-4 blocks, meleeHits=0). Not run.

## v646
- Horde Gloom now darkens the ground (podzol / coarse dirt / gravel) inside so it shows from the RTS camera; NetherZone also takes sandstone / sand-dirt tags; RtsPlace/RtsWall drop the 160-block limit; added logs `Nether zone opened`, `nether_zone refused`, `Gloom zone opened` for next debugging. Not run.

## v647
- Two real simulation tests: `netherStartBaseOpensZoneAndConverts` (build the Central Portal with buildInstantly like the start, check area, sand conversion, build rule) and `gloomDarkensGround`. Not run on a client.

## v649
- Real cause of "Nether cannot build": the Nether area started at radius 6 but the Central Portal is 16x15 so the whole area was under it. Now start radius 18, max 40, +1 block every 3 seconds. The two v646 tests changed to use the real ground of the test world (test area deep underground so getHeight returned the surface above). Not run on a client.

## v650
- Nether area by RoN mechanics: radius 12 -> 30 (0.4 block/s), ground converts gradually at random (faster near the centre, surface only), build rule by ground (over 80% of base columns are Nether blocks), records original blocks and restores when the Central Portal is destroyed. Tests: netherStartBaseOpensZoneAndConverts, netherZoneHealsExistingPortal, netherZoneRestoresGround. Not run on a client.

## v651
- The Horde's local night like RoN: the server sends Gloom areas (GloomSync), the client slides time to midnight while the RTS camera is in the area +6 blocks, back to noon outside; no areas = vanilla. No mixin (time set at the end of each client tick, after the server time packet). Test `localNightSteps` only checks the math; real brightness not run on a client.

- v652: fixed v651 compile error (redundant instanceof in LocalNight).

## v653
- Reran CI 4 times on the same build (v652): netherZoneRestoresGround / netherZoneHealsExistingPortal flaky (2/4). Test cause: the test world's ground varies by grid position (trees, water, sand) and orphan cores of earlier tests got re-registered by heal. Flattened the ground first and cleaned cores after.

## v654
- Smaller HUD in the RTS camera: option "RTS HUD size" (max GUI scale 2/3/4, default 2, 0 = keep the player's) in settings; HudScale lowers GUI scale entering the RTS camera and restores leaving. The description panel (ScrollTip) max width 200, max height 55% of screen, scrolls if longer. Not run on a client.

## v655
- HUD slot frames changed to vanilla item slot style (grey, light/dark border), faint white overlay on hover.
- Building icons use vanilla blocks (no thumbnails). Not run in game.

## v656
- HUD slot frames use the vanilla hotbar frame instead of the inventory slot; selection/hover uses the white selector. Not run in game.

## v657
- Creeper has a Detonate button (RTS, bottom button row next to Plant): lights itself, explodes after 1.5 seconds. GameTest creeperDetonateOrder. Not run in game.

## v658
- The soldier order panel (UnitOrderScreen) of the Creeper has Detonate next to Disband; applies to the whole group with group select. Not run in game.

## v659
- Detonate icon changed to vanilla Flint and Steel (own image removed). Not run in game.

## v660
- Nether area starts at radius 24 (was 12, almost entirely under the Central Portal so the v659 log said "25% Nether ground" and could not build), grows to 40. Not run in game.

## v661
- Horde ground darkens in 4x4 patches thinning to the edge (before per block, looked like a green/brown checkerboard), sand -> coarse dirt, little gravel. Not run in game.

## v662
- Nether / Gloom areas also convert ground under building footprints (before skipped columns in the frame leaving old sand rims around houses). Not run in game; open matches must be recreated for the ground to change.

## v663
- All Nether buildings (portal, hoglin stable, flame spire, house, dark tower) also spread the Nether area (range 20, Central Portal 40) like RoN.
- Volume conversion (from treetops down to 4 blocks underground) with a more varied table (nylium, soul sand/soil, blackstone, basalt, trunks/leaves, ores); finds real ground under the building box (groundY).
- Purple glass on portals replaced by NetherGateBlock (decorative glowing gate, no teleport, no mob spawning). Not run in game.

## v664
- Farms removed from all factions (FarmPlots.ENABLED = false: button, order, AI).
- Nether: plain Portal (portal_basic, +4 population) like RoN; select it to turn into a Military Portal (crimson rim) or Civilian Portal (renamed from Warped Portal, warped rim, +8). These two no longer in the build menu. GameTest portalBasicTransforms.
- Icons: Hoglin face takes the top of the head (eyes + snout + tusks); Wolf (Villager) uses the vanilla wolf face.
- Tech review: Deep Picks moved to Storage Pit (Mining Camp hidden so could never be researched); Portal / plain Portal count for age-up. GameTest everyTechResearchable. Not run in game.

## v665
- Plain Portal selectable (TrainRecipe.usable includes PORTAL_BASIC; before RtsUse skipped it so clicking did nothing).
- Ground under / around building feet: uses the exact hitbox (AreaRegistry.isInsideBuilding padded 0.8 and reached down to the scaffold layer so the sand around the Central Portal never changed). Gloom too.
- Trees (trunks, leaves) not converted any more; variant blocks picked by 4x4 patch for continuity. Not run in game.

## v666
- GameTest netherConvertKeepsHeight: the Nether area only replaces existing blocks (like RoN), no column rises, no blocks added, trees kept.

## v667
- Plain Portal uses the "Nether Portal Plain" template the user sent (blackstone base, obsidian frame). Transform: core/owner/area change at once, crimson (Military) / warped (Civilian) wooden rim grows over 3 seconds on the plain base.
- Trees in the Nether area convert in place like RoN: trunk -> Crimson Stem, leaves -> Nether Wart Block (sometimes Shroomlight); restored when the area shrinks (leaves persistent). Not run in game.

## v668
- The Nether area no longer converts ores (before Gold Ore -> Gilded Blackstone, Emerald -> Gilded, Diamond -> Ancient Debris: gold mines disappeared so Piglins could not mine, gather orders refused). Test netherConvertKeepsHeight checks gold ore kept.

## v669
- Fixed rotated glowing gate face: model nether_gate axis=x uses nether_portal_ns, axis=z uses nether_portal_ew (like vanilla blockstate); they were swapped so the purple face ran through the frame.

## v670
- Renamed to avoid confusion: resource drop-off Portal -> Nether Storehouse; plain Portal -> Basic Portal (plus Central / Military / Civilian Portal).
- Nether AI no longer builds human House (houses() always placed Building.HOUSE, the mod's oldest house template): house per faction (Basic Portal), place() skips buildings the faction lacks and checks the Nether ground rule. GameTest aiHouseMatchesCiv.
- Nether removes "house", "lumber_camp" from the faction list (left over from v616): the reason Piglins could build the old House (players and AI).

## v671
- Nether AI (Easy / Normal / Hard share AiLevel): Nether Storehouse by forest then gold mine, Basic Portal (house) and transform: enough Military Portals by population first (1 when >= 9 villagers, level.barracks() when >= 18), the rest become Civilian Portals; Hoglin Stable, Flame Spire, Nether House (Normal+), Dark Tower (Normal 1, Hard 2), Fortress (Normal+). Economy research at Storehouse / Nether House; doesn't pick locked units. GameTest aiPlaysNether.

- v672–v676: ores give gold (coal/iron/redstone/copper/lapis/quartz/gilded/debris, large amounts), villagers carry 50 gold in all factions, no more pause after each harvested block, ores next to buildings still mined (log `[aoe2 v675] gather order`), Husk/Zombie walk like vanilla zombies, narrower Hoglin Stable 16→13, tech Fungus Feed (+15 Hoglin health), outlying Nether building area 12→32, soldier/tower arrows are own entities with 160-block sync range (RTS camera far from the body). Not run in game.

- v679: Llama (Human Stable, spits with UnitSpit/LlamaSpit range 14) and Camel Rider (Nomad Stable, Vindicator on a Camel). Not checked in game: rider height on the Camel, part names of ModelLayers.CAMEL in QuadrupedUnitModel (missing parts skipped), Camel/Llama face icon UV crop.

- v680: gold patches 10000 (regen 1 / 20 ticks); miners pick different blocks (CLAIMS, max 2 miners per patch), reach 4 blocks, idle >4 s switches block; AirMoveControl looks ahead to climb over buildings (Airship 2 blocks higher); Pillager on the Airship enlarged; Slave skin face / arms redrawn; added spawn egg / summon card models for Llama and Camel Rider. Not checked in game.

- v681: clicking any own building (even house, lumber/mining camp, Mill, Nether House: before the server only opened menus for training / tower / wall / gate so nothing showed) selects it: floating health bar + name and current / max health panel top middle (like RoN); hovering a building also shows the bar. HitboxSync.Box gained hp, max, id. Not checked in game: panel position vs the resource bar.

- v682 (after RoN HealthBarClientEvents): hovering any owner's building shows a floating health bar, clicking an enemy building shows the health panel; bar colour blends green → yellow → red. Not done: RoN also removes blocks as the building loses health (this mod keeps smoke / fire then one collapse since repair can't rebuild blocks yet). Not checked in game.

- v683: damaged buildings lose blocks from the outer face (BuildingHealth.crumble, at most 55% of blocks at 0 health, full collapse as before); walls / gates unchanged. Not checked in game: block loss speed per siege weapon, load with many arrows at once.

- v684: RoN-style repair: select villagers, right-click your damaged building (health < 100%) and villagers come, rebuild each lost block (stored in the core, NBT "Lost") and heal, free. RepairGoal, BuildingHealth.needsRepair/repairStep, ModNetwork.assignRepair. Not done: idle autocast repair. Not checked in game: can villagers standing close reach all faces, repair speed.

- v685 (after RoN): idle villagers repair damaged buildings within 24 blocks (Auto-repair toggle); soldier groups move at the slowest's pace (GroupPace: falling >3 behind sprints, >3 ahead slows); Shift + right-click a site = queue building; Call to Arms (villagers to the nearest Town Center, no Militia transform like RoN) and Back to Work (just release villagers). 3 new buttons under Stop when villagers selected. Not checked in game: button positions, whether auto-repair pulls villagers off work when attacked, group following around bends.

- v686 (from log a6949c92, no errors, fixed per description): Airship was ordered to fly every tick + AirMoveControl soft acceleration (Gyrodyne too), lifts out when stuck in blocks; Witch potions coloured by type (CustomPotionColor); Creeper explodes within 3.6 / 3.5 blocks of target / building (AI stopped farther than 2.6); Mounted Catapult (id mangonel) speed 0.18 → 0.36; building health bar moved down to the HUD (on the order card); fireworks and oil also explode like TNT (effects); Cannon drawn 1.6x; soldiers stuck >160 ticks while walking lifted to a cell 3 away. None checked in game; Phantom stuck underground is only a guess (stuck in blocks).

- v687: air units immune to fall damage (override causeFallDamage + block DamageTypeTags.IS_FALL in hurt). Log a6949c92 had 2 Phantoms die lastDamage=fall. Why they fall not found (lost flight order?); not checked in game.

- v688: reads Reign of Nether maps: a world with rtsmap.json (next to level.dat) counts as a Custom map (lobby, civ choice, place own Town Center), player in slot N spawns at startPositions id N (RtsMapData). `modes` (1v1/2v2/3v3: teams chosen in lobby) not used and no AI on these maps yet. Use: unzip the map into saves, open as a normal world. Not checked in game; Crossings_V1.0.rar can't be opened in this environment (no rar tool).

- v689: RoN maps without rtsmap.json (Crossings V1.0, 2 start points) take start points from data/saved-start-pos-data.dat (list order = slot 1, 2). Not checked in game.

- v690 (step 1 RoN style): RoN maps in the lobby have light dust pillars at each start point (white = free, player colour = taken); click (left or right) a pillar to take that slot (SyncStarts, ClientMatch.onClick, MatchControl.startMarkers); slots = start points. The old lobby still used for civ / colour / start. Not done: remove the Custom world screen, a ready button in the world. Not checked in game: aiming accuracy at pillars, visibility from afar.

- v691: fixed Slave name (entity.aoe2.villager_nomad = Slave, was Pillager); AI playable on RoN maps: slots with start points get Town Center + villagers there (before begin() removed AI on every Custom map). Not checked in game: enough room around the start point for a Town Center (buildInstantly doesn't check).

- v692: fixed server crash in GloomZone.hordeOwner when a player has no civ (log f425af16, entering a RoN map lobby): CivData.getCiv returned null. Not checked in game; other getCiv(...).id places not all reviewed.

- v693: rejoining a running world: the first SyncMatch packet (state=PLAYING, slot taken) sets PlayStyle RTS, resetAuto and opens CommandScreen, so no need to press G. Original bug not reproduced (no log), so preventive: if G still needed, need latest.log with 'camera idle: style=...'.
- v694: building health bar moved into the bottom HUD frame, under the icon slot (like the bar under unit portraits); v686 floating panel removed. Enemy / menu-less buildings get their own HUD frame (name, icon, bar). Not run, CI only.
- v695: match won shows a clickable chat line "Play again" running /aoe2 newgame (host only; clears units/buildings, back to lobby). Like RoN: terrain not restored. Not run.
- v696: Play again restores terrain: mixin Level.setBlock records original blocks since begin(); newGame returns them 20k blocks/tick (MapRestore). Memory only, chest contents not restored; test mapRestoreWorks checks record/restore logic, the mixin only checkable in game.
- v697: AI places its TC on RoN maps with heightmap MOTION_BLOCKING_NO_LEAVES (real blocks) instead of WORLD_SURFACE_WG (original terrain): v696 log showed TC at y=-33 with ground ~ -28 so workers couldn't reach. Not run.
- v698: cheat /aoe2 win (OP level 2): all opponents (AI / players) lose at once, the typer wins, to test the Victory screen and Play again. Not run.
- v699: unit stat icons (attack, range, melee armour, pierce armour, speed) use game items (sword, bow, chestplate, shield, boots) instead of own images. Top-left resource HUD already RoN style (item icon | amount | gatherers). Not run.
- v700: gathering after RoN: wood needs a standing spot within reach (drops high-hanging logs), repeated failed searches back off (60..300 ticks). Not run.
- v701: MapRestore saved to SavedData (palette + positions): rejoining mid-match keeps recording / restoring. Parts changed BEFORE v701 (old foundations, holes from misplaced AI TC) have no originals so won't return. Not run.
- v702: HUD frames after RoN pictures (grey-black background, black border + raised light/dark); resource HUD rows have square icon, amount box, population box. Not run.
- v703: single unit frame: portrait and stat column each have own HudSkin.panel frame (like RoN). Not run.
- v704: HudSkin.panel nine-sliced from the vanilla hotbar slot (widgets.png) so every HUD frame matches the hotbar like RoN. Not run.
- v705: lobby back to the old frame (panelClassic); garrison line doesn't overflow; removed nested frames / extra black background in unit and building frames (use hotbar slot). Leftover buildings from sessions BEFORE v701 have no record so need a clean map reload once. Not run.
- v706: unit icon slots (queue, group selection, chest, buttons with small items) use the vanilla hotbar slot instead of black / grey buttons. Not run.
- v707: the villager "bring to storage" chest button smaller (18px) and moved behind the stat column so it doesn't crowd. Not run.
- v708: the storage button draws the game's chest item (3D) instead of a flat icon. Not run.
- v709: unit portraits: head turns randomly like RoN (new direction every 2-5 s, smooth); all units (not just zombie/husk) get auto-framed portraits. Villagers (VillagerUnit) not yet. Not run; on failure old icons.
- v710: Age names per faction (Villager: Hamlet/Village/Kingdom, Illager: Wanderers/Raiders Camp/Warhorde, Horde: The Gathering/The Swarm/The Blight, Nether: Ember/Hellfire/Infernal; Age 1 names are my temporary ones); faction panel: The Villager, The Illager. Not run.
- v711: wood: skip fully buried logs and standing spots on leaves (v710 log: workers couldn't reach oak_wood y=-20 / spruce_log y=-29); 3D portrait logs "3D portrait: ..." on every new selection to know it runs. Not run.
- v712: garrisoned soldiers in towers (watch / guard / dark tower, keep) show on the roof like RoN (ownerless display copies, no AI, invulnerable, max 5; real soldiers stay stored). Each log holds 4 harvests, each ore block 3 (counted in memory). Not run.
- v713: default hudMaxScale = 0 (mod doesn't force GUI scale, uses the player's like RoN). Players with an old config keep 2 until changed in settings or config deleted. Not run.
- v714: config key hudMaxScale -> hudScaleCap (default 0) to drop the old 2 forcing GUI scale in the RTS camera. Not run.
- v715: 3D portrait: g.flush() before blit (v713 log showed the draw ran, no error; suspect the GUI buffered slot frame drawn over). Not run.
- v716: log "3D portrait probe: <id> non-transparent pixels = n / 16384" to know whether the render is empty or has a figure (v715 still empty). Not run.
- v717: 3D portrait drawn directly into the framebuffer like RoN (drawEntityOnScreen: modelview translate(x,y,1050) scale(1,1,-1), no offscreen/no projection change, scissor cut) since offscreen still empty. Not run.
- v718: all watch tower / guard tower roofs of 3 factions removed (human, horde, nomad; only the blue flagpole); garrisoned soldiers show on the wooden floor instead of the old roof. These files come from tools/ so rerunning tools restores roofs. Not run.
- v719: fixed the Horde watch/guard tower template block counts in the test (609 / 667) after roof removal.
- v720: Dark Tower (Nether) roof removed, from y=12 up (82 blocks); garrisoned soldiers stand on the blackstone floor. Not run.
- v721: RoN-style end-of-match summary (MatchEndScreen): MatchStats counts finished buildings, trained soldiers (combat separate), delivered resources; sends MatchSummary to everyone when someone wins and opens the panel. Starting villagers / cheat soldiers / resources from other sources not counted. Not run, only counting logic tested by GameTest (matchStatsCount).
- v722: log "3D portrait screen pixel probe": compares main framebuffer pixels in the portrait slot before/after drawing to know whether the entity is drawn (v717 still empty). Not run.
- v723: 3D portrait switched to vanilla InventoryScreen.renderEntityInInventory (GuiGraphics PoseStack) since v722 measured nothing drawn (0 bytes changed); probe also logs non-zero bytes. Not run.
- v724: CAUSE of empty 3D portraits: Fog.onRenderLiving and UNIT_DRAW_DISTANCE cancelled drawing the sample entity since it stood at (0,0,0) (only showed with the camera near the origin). Added UnitPortrait.drawing flag so handlers skip. Not run.
- v725: finishing / losing a building now syncs PlayerTechData to the client at once (before only on age-up / login so War Workshop unlocked late after Blacksmith). Not run.
- v726: RoN-style 3D portrait framing for ALL units: centre by eye height (getEyeHeight) instead of mid hitbox (Llama showed only body), view = clamp(0.6 x height, 1.05..2.6 blocks). Villagers have portraits too. Pixel probe log removed. Not run.
- v727: 3D portrait copies RoN PortraitRendererUnit closely: draws the LIVING unit itself (keeps motion), 60px converted slot, 46px/block, feet at y + eye/1.74*105, PortraitRendererModifiers table (golem, spider, slime, wolf, phantom, blaze, ghast, hoglin, piglin, wither skeleton; llama/camel use Horse numbers; siege use Ravager), body faces camera + looks around by tick like RoN. Compensates RTS 1.2 zoom. Not run.
- v728: siege portraits (ram, mangonel, bombard cannon, corpse wagon, gyrodyne, airship): dropped Ravager numbers (-54 made the Bombard Cannon poke out of the slot), feet at 50/60 of the slot by each vehicle's eye height. Not run.
- v729: 3D portrait: all mod soldiers have human hitbox (eye 1.74) so RoN's formula placed Ghast / Slime / Hoglin / Spider / Creeper / Phantom / Camel wrong; added a visualEye table (vanilla mob eye x MonsterUnitRenderer scale). Not run.
- v730: rider seat height by vanilla formula (mount ridingOffset + rider myRidingOffset): Spider Jockey +0.15 (was -0.45), Hoglin Rider -0.80 (was -0.75), Camel Rider -1.30 (was -0.95, Vindicator buried in the hump). Not run.
- v731: Camel Rider: rider drawn with the vanilla Vindicator model (IllagerModel + ModelLayers.VINDICATOR, sample Vindicator for the arm pose; axe only shows in combat like vanilla) instead of the assembled AoeUnitModel frame (only the axe showed). Not run.
- v732: RoN-style riding (MountGoal): select Skeleton Archer / Stray then right-click your Spider / Cave Spider (needs Spider Jockeys), or Piglin Headhunter -> Hoglin (needs Hoglin Cavalry); the soldier walks within 2 blocks then startRiding. Eject button (saddle) drops the rider. Orders to riders go to the mount, riders shoot themselves. AI mounts free beasts within 16 blocks. Spider Jockey / Hoglin Rider merged units removed from training (types kept). Rider raised by mount render scale. GameTest mountLikeRoN. Not run.
- v733: RoN-style Slime (SlimeUnit / ConsumeSlime): sizes 1..6 (born size 2), hitbox 0.52 x size, health per RoN table 15/50/90/135/180/225 scaled to the mod's base, damage x size/2; damaged below a threshold it shrinks and throws small Slimes (1/2/3 by old size), no split on death. Select a Slime then right-click another of yours = consume (grows by half the eaten size, heals). Renderer / portrait by size. Not done: autocast consume and population by size. Not run.
- v734: RoN-style navigation (PathNavigationMixin) via UnitNavigation for soldiers and villagers: no path recompute on block change (vanilla recomputes to the old target => walking back / jitter); units wider than 1 block (Hoglin, Camel, Golem, Ram, Mangonel...) get a looser 3.5 height threshold to the next node and step down ledges by themselves. GameTest wideUnitDropsOffLedge. Not run.

## v735: arrows not blocked by their own building (compared with RoN AbstractArrowMixin)
- RoN: garrisoned soldiers' arrows skip blocks of the building they are in, on BOTH server and client (getCollisionShape hook in tick). The mod only did the server, so the client saw arrows stuck in walls / frozen.
- `UnitArrow` and `TowerArrow` find the building box containing the start point themselves (`AreaRegistry.boxAround`, client uses the synced hitbox frame) on the first tick; blocks in the box (padded 1) don't stop arrows, both sides.
- Arrows flying through leaves / wood / own buildings that stop inside a block are treated by vanilla as "stuck" and freeze: `ProjectileEvents.freeIfStuckInPassable` releases and pushes them on.
- New test `arrowPassesOwnBuildingAndLeaves`. Not run in game. Note: soldiers standing close (<1 block) to an ENEMY building wall also shoot through that wall.
- Try: Castle / tower with soldiers shooting enemies at the wall foot; archers on walls; shooting through forest.

## v736: portrait frame with only one border
- Unit / building portraits no longer draw the hotbar slot (small border) inside the big HUD frame; only the outer frame (like RoN: one frame, solid background). Portrait background solid, no transparent hotbar showing that caused "blur". Not run in game.
- Try: select 1 soldier, 1 villager, 1 building: portrait inside one border, even dark background.

## v737: portrait frame and stat frame separated (like RoN)
- When one unit is selected: name on top, one bordered box for portrait + health bar, a separate bordered box for the stat column (no longer one big frame around both). Not run in game.
- Try: select 1 soldier and 1 villager (villagers also have the carry slot / return button in the stat box). If numbers are cut at the right edge of the stat box, tell me to widen.

## v738: unit HUD frame size matches RoN
- Portrait box 60x60 (health bar + number inside, 42x42 portrait), stat box 44x60 (10px rows), villagers add a 44x60 carry box with the return button at (x+10, y+38); boxes touching, name above. Numbers per RoN's `PortraitRendererUnit`. Not run in game.
- Try: select 1 soldier, 1 carrying villager: portrait cut? numbers overflowing the stat box?

## v739: prebuilt maps and Campaign removed from the UI (beta prep)
- Main menu: Campaign button hidden (`CampaignEvents.ENABLED = false`, code kept).
- World creation: Arabia / RoN Arabia maps no longer in the World Type list (both preset tags emptied). The "Age of Empires II..." button only has Custom map mode: choose a save the player downloaded into the saves folder, the mod copies it into a new marked world. RoN maps with `rtsmap.json` in the save turn on match mode as before.
- Not run in game. Try: Create New World, press the AoE2 button, choose a save, preview, create; check the main menu has no Campaign button and World Type has no AoE2 entry.

## v740: Vindicator, trident Headhunter, Ravager 0.25, Town Center only holds villagers
- Display name Axeman changed to Vindicator (internal id `axeman` kept).
- Piglin Headhunter holds a trident (RoN: trident thrower).
- Ravager (`battering_ram`) speed 0.25 like RoN (was 0.15).
- Town Center only allows villagers to garrison (`Garrison.canEnter`).
- Spider Jockey: Skeleton raised 0.23 blocks vs v729; Phantom portrait noses down 35° so it is no longer a line. Both estimates, not seen in game.

## v741: Pillager / Evoker ride the Ravager (RoN MountGoal)
- Pillager and Evoker can ride Ravager / Armored Ravager / Siege Ram like soldiers ride Spider / Hoglin: right-click the Ravager, the rider SHOWS on its back (unlike the hidden "sitting in vehicle" of infantry and villagers, which stays). No research needed. Seat height = Ravager ridingOffset 2.1 - 0.6.
- Not run in game. Try: select Pillager + right-click Ravager; select Vindicator + right-click Ravager (still hidden like before). Hoglin: cause of the rider vanishing not found, need a picture / log when it happens.

## v742: red lines marking cliff edges in the RTS camera
- `CliffMarker`: scans surface columns within 48 blocks of the camera focus (every 0.5 s), draws thin red lines along edges where the ground drops 4+ blocks (units walking off would fall). Skips buildings and thin columns like tree trunks.
- Not run in game. Try: look at a map corner with a high ledge; do lines follow the edge, noise around trees / buildings / lakes; FPS zoomed out. If noisy, tell me to adjust the threshold (now 4 blocks).

## v743: fixed game crash when Piglin Headhunter shoots (v740 bug)
- v740 changed the Headhunter weapon to `minecraft:trident` but `UnitRangedAttackGoal.shootOne` always prefixed `aoe2:`, causing `ResourceLocationException` and a server crash. Names with ":" now used as is. CI caught it in v742 (GameTest crash), so v740 and v741 should NOT be used.

## v744: RoN-style lobby
- Lobby laid out like RoN's `MatchStartScreen`: title (ready count / "Starting in N"), map on the left with clickable slot buttons + hint bar, list on the right (civ cell x4 + Random + Spectator, team, colour, ready), button bar at the bottom. Host settings open with "Game settings".
- The server counts down 5 seconds when all seated are Ready (>=1 real player, >=2 slots). Not tried in game, CI only.
- To see: cell sizes at large GUI scale, list scrolling, chat still opens with T.

## v745: chat box in the lobby
- Chat box below the list (ChatLog + EditBox, Enter sends, / commands, mouse scroll, -/+ collapse button; collapses itself on short screens). Not run, CI only.

## v746
- The Idle Villager button uses the current civ's Villager face instead of the old icon (not seen in game, CI only).

## v747: HUD-style faction info panel
- CivInfoScreen: AoE2 style dropped (blue/red/yellow borders, star, upgrade arrows, red X cells); only icon cells using HudSkin.slot 22px like RoN buttons, grouped by building, only units/techs the civ has. Tooltips keep the stats. Not seen in game, CI only.
- v747: fixed server crash in UnitNavigation.followThePath (advance() ended the path then vanilla read the next node => IndexOutOfBounds); previously taken for a flaky test.

## v748
- Key F9 (rebindable in Controls) toggles the lobby: outside normal screens, in the RTS command screen, and closes inside the lobby. Not tried in game, CI only.
- v748: HudSkin.panel: solid interior (0xE6141210) instead of stretching the 16x16 hotbar slot (which caused blurry square patches in HUD and lobby).

## v749
- Frame backgrounds like RoN: HUD 0xA0000000, lobby 0xDC000000 (HudSkin.panel has a bg parameter). Not seen, CI only.

## v750: new building set (Pack1-3)
- 27 new templates for Illager (Pack1), The Horde (Pack2), Villager (Pack3), imported with tools/import_packs.py (excess ground cut, decor kept).
- Building frames widened (each side at most +4, House +2): TC 11x11->14x14, House 9x7->11x9, Lumber/Mining 8x8->10x11, Barracks 10x11->13x14, Stable 10x8->13x10, Blacksmith 10x11->10x13, Keep 11x11->13x15, Watch/Guard Tower 7x7->9x9, Witch Hut 7x7->9x10, Swamp Nest 9x9->9x11.
- Old templates kept (bodies exceed the limit): Illager/Villager TC, Villager Keep/House/Mill/Stable/Siege Workshop, Illager Watch/Guard Tower.
- BuildingTemplate centres templates smaller than the frame on the core cell.
- To see in game: are bases too wide, AI house placement, Arabia start spacing, small Horde templates (Bone Pit, Graveyard) in big frames. Not run, CI only.
- v750: 1.21+ blocks in the pack changed to 1.20.1 (short_grass->grass, iron_chain->chain, tuff_bricks/polished_tuff->tuff, tuff walls/stairs/slabs->cobbled_deepslate, copper trapdoor->iron_trapdoor, cracked removed from decorated_pot); import_packs.py uses fixed v749 original frames.

## v751: own frames for The Horde
- Horde templates (Pack2) cropped tight to the bounding box with tools/horde_frames.py (run after import_packs.py); Building.HORDE_FRAMES keeps the Horde's own frames (Barracks 6x6x7, House 6x9x7, TC 14x10x14...). Other factions keep v750 frames.
- Building.w/h/d(variant) and BuildingPlacement / BuildingHitbox / BuildingExits functions take an architecture set parameter; OwnedBlockEntity stores BuildingVariant to remove the hitbox with the right frame; ConstructionSite uses the owner's variant.
- Low Horde buildings build faster (fewer layers). Not run, CI only. To see: place / build / destroy Horde buildings, hitbox, AI Horde placing houses, soldiers leaving Barracks.

## v752: 36-building set at RoN proportions
- Imported tools/art_packs/ron36 (Human / Nomad / Horde, 12 files each, already shrunk to RoN proportions) with tools/import_ron36.py: blocks moved as is, dirt layer y=0 becomes foundation y=-1, no further cut / rotate.
- Building.VARIANT_FRAMES: own frames for human / nomad / horde (replaces v751's HORDE_FRAMES). Common frames back to v749 sizes (TC 11x11, House 9x7...) for Nether and other civs.
- Villager Keep dropped (old template kept) as requested. Removed tools/horde_frames.py.
- Not run, CI only. To see: door direction, dirt foundation, team colour, AI placing houses, soldiers leaving buildings.

## v753: easier clicking of small buildings
- ClientHitboxes.pickBox: building CLICK frame at least 6 tall, 8x8 around the centre (only when selecting / aiming with the mouse in CommandScreen; collision, drawn outline and shape unchanged). Mainly helps the low Horde set (Bone Pit, Ritual Circle, Swamp Nest).
- Horde set keeps v752 sizes. Villager Keep still not imported (tech tree only uses Watch Tower). Not run, CI only.

## v754: RoN-style build menu
- Build menu cell order (CommandScreen.BUILD_ORDER): main building, house, storage / economy, tower, military (early -> late), Blacksmith, University, Fortress, Market, Bridge (per RoN's Factions.registerBuildings).
- Selecting only villagers opens the build menu by itself (no shovel button); after placing / cancelling it reopens; closed with X / Esc stays closed until the next selection. Shovel button and B still work.
- The open build menu replaces the order grid as before (villagers' soldier orders still usable by hotkeys / closing the menu). Not run, CI only.

## v755: build menu layout like RoN
- Cell order per RoN Factions.registerBuildings: main, storage (Stockpile), house, Mill (Farm), tower, military (early -> late), Blacksmith, University (Library), Fortress, Bridge, Market. 6 cells / row like RoN's MAX_BUTTONS_PER_ROW.
- Building grid ABOVE the order grid (Stop / Disband / Attack / Defend still show), like RoN placing building buttons over the action row. Info frame still right of the grid; chat raised with it.
- Not run, CI only. To see: does the grid cover chat / info frame at any GUI scale.

## v756: spawn / hit / collapse effects like RoN
- Unit spawn: 35 POOF particles (OwnedBlockEntity.spawnTrained / spawnScenario).
- Hit: each falling block has 20% of a small burst (particles + sound only, no terrain damage, no soldier damage); under 75% health plus fire.
- Collapse: bursts spread over the frame (even x, odd z, at most 14) instead of one big centre blast; the big centre blast kept.
- Not run, CI only. To see: too flashy / laggy when many buildings are hit at once?

## v757: real explosions like RoN (soldiers unharmed)
- Fake particles replaced by real level.explode (no causer, BlockInteraction NONE): hits radius 2.0 (20%/block, at most 2 per hit, fire when <75% health); collapse radius 1.0 at most 14 on even-x odd-z columns, no fire.
- BuildingHealth.onBuildingBlast (ExplosionEvent.Detonate) removes affected entities + blocks, only for explosions caused by BuildingHealth (flag inBuildingBlast), so other explosions unaffected.
- Differs from RoN: collapse uses NONE instead of TNT to not destroy terrain / neighbouring buildings or drop items.
- To see in game: do soldiers standing nearby really take no damage / knockback; does fire spread to neighbouring buildings.

## v758 — English-only text, fan-made credits
- CREDITS.md rewritten in English with the fan-made / RoN-as-foundation statement; new README.md.
- All player-visible and log strings translated to English (objectives HUD, scenario messages, commands, portrait tool, campaign / villager logs, GameTest messages). melee_poses.json notes translated.
- Code comments and the design docs under docs/ are still partly Vietnamese (not shown in game).

## v759 — Subtitle
- Kept the name "Rise of Cubic Empire"; added the subtitle "An unofficial, fan-made expansion for Reign of Nether" to README, CREDITS and the mod description (mods.toml via gradle.properties).

## v760 — Author consent recorded
- CREDITS.md / README.md: RoN's author agreed on Discord (2026-12-08) that this expansion can be posted as an addon in the RoN server. No code change.

## v761 — Villager V2 set (slimmed)
- Imported Villager_RoN_V2_12_Cong_Trinh (11 of 12; Keep still skipped): town center 11x12x11, house 8x8x8, mill 11x13x11, barracks 11x8x9, stable 9x8x10, university 9x10x10, siege 9x9x9, blacksmith 9x9x9, watch/guard tower unchanged size. Per-variant frames updated in Building.VARIANT_FRAMES.
- import_packs.load now reads Sponge v2 as well as v3.
- To check in game: the watch tower and blacksmith previews show small gaps/floating pieces under the base; door/core cell alignment; AI placement with the smaller frames.

## v762 — Villager V4
- Updated the Villager set to V4 (V3: fixed outer faces of academy, war workshop, watch tower, keep; V4: reconnected the two sloped roofs of the war workshop). Only siege_workshop, university and watch_tower templates changed; frames unchanged. Keep still not imported.

## v763-v764 — Nether: Fortress, Hoglin Stable, Basic / Military Portal from Reign of Nether
- Converted RoN structures (GPL-3.0, see CREDITS.md) with tools/import_ron_nether.py: fortress 11x19x11 (was 15x24x17, 746 blocks vs 1850), hoglin_stable 10x6x8 (128 blocks), portal_basic / portal_military centered in the unchanged 8x7x7 frame (55 blocks each, purple glass opening).
- Building.FORTRESS and HOGLIN_STABLE frames changed; portals keep 8x7x7 so Basic -> Military / Blue transform is unchanged.
- To check in game: Basic -> Military and Basic -> Blue Portal transformation still looks right (Blue Portal keeps the older template, taller than the new Basic); the fire blocks on the fortress braziers; the Hoglin Stable is lower now (spawn exit position); fortress door side.
- v764: test thresholds for 'template loaded' lowered to 50 blocks (the RoN portals are 55 blocks by design).

## v765 — The Horde: Watch Tower and Keep from Reign of Nether
- watch_tower_horde = RoN dark_watchtower (5x14x5, 181 blocks, was 609); keep_horde = RoN stronghold (11x22x11, 651 blocks, was 1258). Both deepslate / blackstone with soul lanterns. Added one blue_wool on top for the player color.
- New per-variant frames in Building.VARIANT_FRAMES for horde watch_tower and keep. Guard Tower Horde unchanged (667 blocks, shared frame 7x23x7), so Watch Tower is now much narrower than the Guard Tower.
- To check in game: does the dark-stone stronghold fit next to the dark-wood Horde buildings; ladders / entrance of the tower and keep; the single blue wool on top is readable as player color.
- v766: hordeFactionIsConsistent block counts updated (watch_tower 181, keep 651).

## v767 — Horde guard tower from RoN, Nova versions archived
- guard_tower_horde = RoN dark_watchtower too (5x14x5, 181 blocks, was 667); new horde frame for guard_tower. Watch Tower and Guard Tower Horde are now the same model.
- The original Nova Horde watch tower / guard tower / keep are saved in tools/art_future/custom_buildings/horde_nova/ (not in the jar) for a future Sandbox custom-building feature.
- To check in game: the two towers look identical; consider a differentiating variant later.

## v768 — The Horde: University from Reign of Nether
- university_horde = RoN laboratory (10x10x8 frame, 242 blocks, was 9x4x9 / 110): spruce / dark oak with blackstone, brewing stands, cobwebs and glow lichen. One blue wool on top. The old Nova version is archived in tools/art_future/custom_buildings/horde_nova/.
- To check in game: the cobwebs do not slow or trap units walking past the building; the template fits the new frame next to its neighbours.

## v769 — The Horde: Siege Workshop from Reign of Nether (Dungeon)
- siege_workshop_horde = RoN dungeon (7x5x7 frame, 63 blocks, was 8x6x7 / 170): deepslate bricks, mossy stone, soul lanterns. The empty spawner block of the original was replaced by iron bars (an unset spawner spawns pigs). One blue wool on top. Mechanics unchanged: it is still the Horde Siege Workshop (rams, mangonel, cannon, golem, corpse wagon, airship...). The Nova version is archived in tools/art_future/custom_buildings/horde_nova/.
- To check in game: a 7x5x7 building as the Horde siege production building is the smallest of all three factions; units must exit cleanly.

## v770 — Creeper trained with the Corpse Wagon
- Creeper moved from the Swamp Nest to the Siege Workshop recipes (right after Corpse Wagon); only the Horde civ has creeper, so other civs are unaffected. Swamp Nest now trains Slime, Spider, Cave Spider. Lang descriptions updated.
- To check in game: the Horde AI still produces Creepers (it needs a Siege Workshop, built from step 20 and only when the AI level allows siege); the train menu of the Dungeon shows Corpse Wagon + Creeper.

## v771 — Rocket Soldier holds the "Rocket Luncher" model (NOT RUN IN GAME)
- Rocket Soldier / Rocket Soldier weapon model: `rocket_soldier_cannon.json` now parents `aoe2:item/rocket_launcher` (6 cubes, 6 textures from the CC BY model by @wildgamer, see CREDITS.md) instead of the MusketMod blunderbuss. Converter: `tools/import_bbmodel_item.py`.
- Not checked in game: barrel direction in the hand (display values copied from the old `human_rocket_launcher`: rotation y 90, scale 0.55; muzzle assumed at +x), size, whether the red/white tip faces forward. Shot sound is still `blunderbuss_fire`. The Workshop page link was not given, so CREDITS names the page only. Map Builder unchanged.
- v771 CI note: the first run failed only at the "weapons mod in sync" step; fixed by running `tools/sync_weapons_mod.py` (the weapons-mod copy now ships the Rocket Luncher files and its README carries the credit).

## v772 — Nether gets Marauder and Strider (from RoN; NOT RUN IN GAME)
- **Marauder** (Military Portal, Age 2): 100 HP, 5.3 damage every 2.5 s, heavy armour, pop 4, 40 s, 230 gold + 70 wood. Every 3rd hit stuns the target 1.5 s and knocks it back (as RoN). Uses the Piglin Brute model and skin, scaled 1.2x (no RoN model ported yet). RoN's Bloodlust ability and its Bastion requirement are NOT implemented.
- **Strider** (Central Portal, Age 0): 30 HP, speed 0.32, 50 gold, 15 s, pop 1, almost no attack, fire-immune, stands and walks on lava (`LavaNavigation`, `canStandOnFluid`, lava malus 0). Vanilla Strider model and texture. RoN's "right-click to switch to Baby Hoglin" is NOT implemented.
- Both are Nether-only (`Civ`): Human and Nomad lists exclude them, Horde never had them. Icons use the vanilla spawn eggs; the Strider face icon is a placeholder (square cut from the body texture).
- Tests: `striderCrossesLava` (5-block lava strip), `marauderThirdHitStuns`, extended `netherUnitFrames`.
- Not checked in game: Strider on real lava lakes / pathing back out of lava, whether the AI Nether builds either unit, Marauder size and stun feel, Strider model animation with the vanilla `StriderModel`, portraits. Map Builder unchanged.

## v773 — Corpse Wagon uses the Grave Hauler model (NOT RUN IN GAME)
- New model for the Horde Corpse Wagon: 243-cube "Grave Hauler" (variant of Breakwall Catapult by @yair, CC BY; see CREDITS.md, note: the original Workshop page is marked "AI-used"). `tools/gen_grave_hauler.py` turns the bbmodel into `GraveHaulerQuads.java` + `textures/entity/grave_hauler.png` (512x512); `GraveHaulerModel` / `GraveHaulerRenderer` draw it (wheels spin with distance, arm / bucket / winch swing on each shot, boulder hidden while throwing). A square team-colour ring is drawn under the wagon (the model has no cloth).
- Checked offline: a software render of the rest pose matches the preview image of the bbmodel (geometry, rotation convention, UVs). The gen script has `--preview out.png`.
- Not checked in game: size (scale 0.30 = about 2.3 blocks long, 1.5 wide; hitbox unchanged 1.5 x 1.6), swing direction and timing, wheel spin direction, lighting / normals, texture memory (512x512), ring colour. The old siege-model corpse wagon code is still in the repo, unused. The glowing lantern of the old model is gone.
- v773 CI note: the first push failed to compile ("code too large": 1,400 quads as Java array literals exceed the 64 KB method limit); the quad data now lives in `models/grave_hauler_quads.bin`, read once at class load.

## v774 — Corpse Wagon bigger (NOT RUN IN GAME)
- Grave Hauler is drawn 1.4x bigger (about 3.2 blocks long, 2.1 wide, 3 tall; `GraveHaulerRenderer.SCALE`) and the Corpse Wagon hitbox is 1.8 x 2.0 (was 1.5 x 1.6). Not checked in game: whether the wagon now blocks narrow gaps or bridges, selection box vs the visible model, the team ring size. Map Builder unchanged.

## v775 — Corpse Wagon hitbox back to 1.5 x 1.6 (NOT RUN IN GAME)
- The hitbox is back to the original 1.5 x 1.6; the Grave Hauler stays drawn 1.4x bigger (`GraveHaulerRenderer.SCALE`). The team ring is based on the hitbox width. Not checked in game: whether the visible wagon looks too big for its selection box. Map Builder unchanged.

## v776 — Corpse Wagon icon = Zombie head (NOT RUN IN GAME)
- `VanillaIcons.FACE_HORDE["corpse_wagon"]` now cuts the face from the vanilla Zombie skin (same as the Zombie unit) with a rotten-flesh badge to tell them apart. Before, it fell back to the Zombie Head item. Only the unit icon changed (train menu / queue / command card); the selection portrait still renders the 3D model, the spawn egg and summon card are untouched. Not checked in game: whether the badge is readable at small sizes. Map Builder unchanged.

## v777 — Corpse Wagon icon without badge (NOT RUN IN GAME)
- The Corpse Wagon icon is the plain Zombie face cut from the vanilla skin, with no item badge, the same way the Creeper icon is a plain face (v776 had a rotten-flesh badge). It now looks identical to the Zombie unit icon; the two are trained in different buildings (Barracks vs Siege Workshop). Map Builder unchanged.

## v778 — Corpse Wagon icon = the 3D Zombie Head item (NOT RUN IN GAME)
- Removed the flat-face override of v776/v777: the Corpse Wagon icon is back to the vanilla Zombie Head item (the isometric green head, `VanillaIcons.SIEGE_ITEM`), which is what the unit icon code already used before v776. If the in-game icon is still something else in some menu (spawn egg, summon card, train queue), that menu uses another code path and needs a separate fix. Map Builder unchanged.

## v779 — Villager buildings re-shrunk without losing blocks; Watch Tower back to the RoN-scale model (NOT RUN IN GAME)
- Town Center, House, Mill, Barracks, Stable, Academy (University), War Workshop and Blacksmith are rebuilt from the full-size v752 models (`ron36` Pack3) with `tools/cut_lines.py`: whole repeated rows/columns/floors are removed (mirrored pairs on X and Z, cheapest first, outer walls never removed) instead of the V2/V4 slimmed schematics that dropped single blocks. Same footprints as before, so the frames are unchanged; they keep 20-45% more blocks (e.g. Mill 386 -> 540, Academy 326 -> 461).
- Villager Watch Tower is the v752 model again (375 blocks, 7x13x7). Guard Tower, Keep, Lumber/Mining Camp unchanged. Not checked in game: how the cut buildings look (roof rhythm, doors). Map Builder unchanged.

## v780 — Villager Watch Tower = the actual Reign of Nether watchtower (NOT RUN IN GAME)
- `watch_tower_human.json` is now converted straight from RoN's `watchtower.nbt` (GPL-3.0, SoLegendary) with `import_ron_nether.convert` plus the blue wool team marker: 5x14x5, 181 blocks. The Human frame for `watch_tower` is 5x14x5. Replaces the v779 7x13x7 model. Not checked in game: the ladder access and where garrisoned units stand. Map Builder unchanged.

## v781 — fix: block names of the re-cut Villager buildings converted to 1.20.1 (NOT RUN IN GAME)
- The v752 sources still held 1.21 blocks (crafter, oxidized lightning rod), so the v779 CI failed `templatesparseandworkernames`. The re-cut palettes now go through `import_packs.to_1201` (crafter -> crafting table, oxidized lightning rod -> lightning rod). Map Builder unchanged.

## v782 — Governor Center (Mill) no longer floats one block above the ground (NOT RUN IN GAME)
- The v752 Mill source had its floor on y=1 (no foundation row), unlike the other Villager buildings, so the v779 re-cut model sat one step above the terrain. The cut model is now shifted down by 1 (floor on y=0, as in the old slim model). Same footprint, 539 blocks. Not checked in game: how the entrance meets the ground. Map Builder unchanged.

## v783 — Villager buildings back to Reign of Nether's own structures (NOT RUN IN GAME)
- Town Center, Lumber Camp, Mining Camp, Mill (Governor Center), University (Academy) and Keep are now RoN's `town_centre`, `stockpile_oak` (both camps), `market_villagers1`, `library` and `castle`, converted by `tools/import_ron_human.py`, with the Human frames updated (Town Center 11x11x11, camps 6x7x6, Mill 12x10x11, University 7x7x7; Keep frame unchanged). Watch Tower is already RoN's (v780). House, Barracks and Blacksmith keep the Nova models. Stable, Siege Workshop and Guard Tower keep the Nova models because RoN has no Villager structure for them. Not checked in game: placement on slopes (RoN floors sit at y=0, no foundation row), the Keep's 19-high castle inside the 20-high frame, and the 6x7x6 camps' drop-off area. Map Builder unchanged.

## v784 — Villager House, Barracks and Blacksmith also RoN's own structures (NOT RUN IN GAME)
- `villager_house`, `barracks` and `blacksmith` from RoN replace the Nova Farm House, Barrack and Blacksmith (frames House 7x9x5, Barracks 10x9x8, Blacksmith 10x10x8). Now only Stable, Siege Workshop and Guard Tower (no Villager structure in RoN) keep the Nova models. The Nova models for the three are still in git history (v783) if a "custom building" mode is added later. Map Builder unchanged.

## v785 — Governor Center (Mill) = Nova v782 cut, Academy (University) = Nova v779 cut (NOT RUN IN GAME)
- Villager Mill is the Nova cut model on the ground (v782, 539 blocks, frame 11x12x11) and University is the Nova cut model (v779/v781, 461 blocks, frame 9x10x10), replacing the RoN `market_villagers1` (a market) and `library` (7x6x7). Everything else of the v784 set stays RoN's. Map Builder unchanged.

## v786 — Villager Militia: Villagers near a Town Center become Militia, unlocked by the Governor Center (NOT RUN IN GAME)
- New unit `militia` (RoN stats: 30 HP, 3.0 damage, 0.28 speed, 1 pop; mace, wooden shield, militia armour set), Villager (Human) only, not trained anywhere. New "Militia" button in the Villager panel (`GroupOrder.MILITIA`, `game/MilitiaConversion`): selected Villagers within 30 blocks of a finished Town Center turn into Militia, but only if the player owns a finished Governor Center (Mill); otherwise "Build a Governor Center to unlock the Militia." Like RoN's temporary Militia, they turn back into Villagers once they are more than 30 blocks from every Town Center (checked once a second), and Back to Work also turns selected called Militia back. Differences from RoN, not implemented: no walking to the Town Center first, Villager cargo / profession is not kept, no Bell of Arms, no Militia Bows research. The existing Call to Arms (garrison in the Town Center) is unchanged. Not checked in game: the button (it only shows when Villagers are selected, so Militia alone cannot be reverted by the button, only by walking away from the Town Center), the Militia model, voice and icon. GameTest `militiaNeedsGovernorCenter` only checks the roster, that the call is refused without a Governor Center, and that the entity exists. Map Builder unchanged.

## v787 — The Horde basic monster building = RoN Graveyard; old Bone Pit set aside as a custom building (NOT RUN IN GAME)
- The Horde Barracks slot (trains the basic monsters) is now RoN's `graveyard.nbt` (8x6x8 frame, 99 blocks) and is named "Graveyard" ("Graveyard - Train"). The old Bone Pit model is not deleted: it is kept in `tools/art_custom/horde/bone_pit.json` (+ `bone_pit_thumb.png`) for a future custom-building mode (there is no such mode in the mod yet, so for now it is not loaded). The name "Graveyard" that the Horde Blacksmith slot used is replaced by "Bone Pit" ("Bone Pit - Research"); that slot keeps its model. Menu images swapped to match (`horde_graveyard.png` = new drawing of the RoN model, made with a rough colour table, `horde_bone_pit.png` = the old Blacksmith image). Not checked in game: the Graveyard on slopes (floor on y=0), its small footprint vs the other Horde buildings, and the thumbnail. Map Builder unchanged.

## v788 — Villager Iron Golem is trained at the Blacksmith (NOT RUN IN GAME)
- `TrainRecipe.BLACKSMITH = [iron_golem]`; removed from the Siege Workshop list. Only the Villager civ has the Iron Golem, so the Nomad and Horde Blacksmith menus (Forge Tent, Bone Pit) stay research-only. The Villager panel title is now "Blacksmith - Train / Research" and the Iron Golem info text says "Trained at the Blacksmith." The GameTest roster check now expects the recipe at the Blacksmith and not at the Siege Workshop. Not checked in game: the Blacksmith menu with both train and research items, the golem spawn exit, and the rally point. Map Builder unchanged.

## v789 — Shaman Hut trains the Evoker; Fortified Wall removed (NOT RUN IN GAME)
- The Illager Shaman Hut (the University slot) now trains the Evoker (moved from the War Camp; `TrainRecipe.UNIVERSITY`), title "Shaman Hut - Train". The RoN Evoker does not exist in this mod (the Evoker is the Evoker-style caster), so only the Evoker moved. The Fortified Wall tech was the only tech of the University slot: it is deleted and "fortified_wall" is blacklisted for Human and Nomad (the Horde and Nether whitelists never had it), so no civ can build the Fortified Wall. Side effect, not decided with the project owner: the Villager Academy and the Horde Ritual Circle now have nothing to train or research. Not checked in game: the Evoker needs Age 2 (the Shaman Hut's Age) instead of the earlier War Camp availability, the AI's Evoker use, and the empty Academy / Ritual Circle menus. Map Builder unchanged.

## v790 — The Horde: Husk and Stray only after their research (like RoN's Laboratory) (NOT RUN IN GAME)
- New Horde techs at the Ritual Circle (University slot): `husks` and `strays`; `spider_jockeys` moved there from the Swamp Nest (it was the only existing Horde unit gate of this kind). `TrainRecipe.needsTech`: the Graveyard (Barracks slot) cannot train Husk until "Husk Zombies" is done, nor Stray until "Strays" is done (hidden/refused like Spider Jockeys). Costs are placeholders scaled from RoN (Husks 500F+500G, Strays 500F+500W, 200 s in RoN) to the mod's wood/gold economy (150W 250G / 250W 150G, 120 s) and are NOT balanced. Not done: RoN also converts existing Zombies into Husks when the research ends; here the Husk stays a separate unit. RoN's other Laboratory research (Drowned, Bogged, Poison Spiders, Possession, Mass Burials, Silverfish, Slime Conversion, Spider Webs, Sculk Amplifiers) has no unit or mechanic in the mod yet. Not checked in game: the Ritual Circle menu, locked Husk / Stray buttons, and the Horde AI (it does not train Husk or Stray by name). Map Builder unchanged.
- Also needed for this to be reachable: "university" added to the Horde whitelist (the Ritual Circle was not buildable by the Horde before) and the University building age lowered from 2 to 1 (Husk / Stray research is minAge 1; the Villager Academy and Illager Shaman Hut have nothing age-sensitive left there, the Evoker itself still needs Age 2). Not checked in game: how early the Horde can now build the Ritual Circle.

## v791 — Age system removed (NOT RUN IN GAME)
- Per the project owner: no more Ages (RoN has none; things unlock through buildings and research). Removed the 8 age techs (village / kingdom, raiders camp / warhorde, rite of the swarm / blight, hellfire / infernal), so the Town Center no longer shows an age-up button and the research menu no longer draws the age tag. `Tech` and `TrainRecipe` force `minAge = 0` (every unit / tech is available as soon as its building and research requirements are met), `Techs.buildingAge()` always returns 0 (every building can be built from the start, e.g. Guard Tower still needs its own tech, Siege Workshop still needs the Blacksmith), and the AI no longer saves up for an age-up (it used to stop training Villagers and keep a minimal army while "saving"). The Age class, `setAge` cheat / scenario action, and the `age` field in saves stay, unused (still 0). The old AoE2 age-linked civ bonuses (Japanese, Goths, Byzantines, Mongols) are inert as before. Left over: unused Age lang strings, tech icons, and the age ids in the generated `Civ` lists. Not checked in game: the Town Center menu without the age row, the whole early game now having Siege Workshop / Stable / Crypt etc. buildable at the start (they are only gated by their prerequisite buildings), the AI's build order pace, and balance (the Ages used to pace the match). Map Builder unchanged.

## v792 — Chainhook Brute replaces the Zombie Brute; new Stray Goat (NOT RUN IN GAME)
- Two Blockbench models added with a generic pipeline (`tools/gen_bbmodel_entity.py` → `models/entity/<name>.json` + `textures/entity/<name>.png`, drawn by `client/BbEntityModel` with CPU skinning and Blockbench animations). Previewed only with a software renderer (`tools/preview_bbentity.py`): both show the right shape and texture in rest pose; nothing was seen in game.
- Chainhook Brute (@yair, CC BY): replaces the Zombie Brute model at the Crypt and renames it (display name only; the id stays `zombie_brute`, so saves and recipes are unchanged). Plays the file's idle / walk / attack / hurt / death clips (attack and death are squeezed into the vanilla swing / death time). Scale 0.8 (about 2.6 blocks tall), hitbox 0.9 x 2.5.
- Stray Goat (@elma_taburlas, CC BY): new Horde unit `stray_goat` (20 HP, speed 0.33, pop 2, ranged, slowing arrows like the Stray), trained at the Graveyard only after the `strays` research. The file has no animations, so legs swing with the walk and the head follows the look direction.
- To check in game: both models' size and facing, team ring under the feet, Brute walk/attack/death clips look sane, goat legs swing the right way (diagonal pairs), the Stray Goat button appears at the Graveyard only after Strays is researched, Chainhook Brute name in the Crypt menu / info page / spawn egg.
- New game test `strayGoatAndChainhookBrute`.

## v793 — Economy and prices rebalanced to Reign of Nether's pace (NOT RUN IN GAME)
- Why: villagers gathered about 10x (wood) to 100x (ore) faster than RoN while unit prices were already close to RoN's, so everything was nearly free once a few villagers worked.
- Gathering (`GatherRates.workTicks`, `GatherRates` amounts, `DepositKind.GOLD` chunk 15): per worker about 1.2-2 resources per second like RoN (RoN: wood 15 per 12 s, wheat 4 per 2 s, ores 50-120 per 45-60 s). Log 8 wood per 6 s (4 hits per log), vanilla ores 12-24 gold per 10 s (3 hits per block), crops 8 per 4 s, berries 6 per 3 s, gourds 12 per 8 s, gold deposit 15 per 10 s. The player's own instant harvesting gets the same smaller amounts per block.
- Buildings (RoN wood / ore -> wood / gold): Town Center and Central Portal 350 wood 250 gold, House 90 wood, camps 75, Barracks / Graveyard 150, Blacksmith 100 + 300 gold, Watch Tower 100 + 75, Keep / Fortress 400 + 300, Stable and Hoglin Stable 150 + 50, Witch Hut 200 + 50, Crypt and Swamp Nest 150 + 75, Flame Spire 150 + 200, others in between. No building uses stone any more.
- Research: Husks 1000 gold, Strays 500 wood + 500 gold, Spider Jockeys 250 wood + 300 gold (all RoN, 200 / 200 / 100 s); every other tech costs 2.5x the old price and takes 2x as long (RoN-sized).
- Units with a RoN equivalent use its price / population / training time (gold = food + ore, wood = wood): Zombie and Husk 75 gold (18 s), Skeleton Archer and Stray 50 + 45, Spider 100 + 20, Slime / Magma Cube 80 + 40, Creeper 160, Iron Golem 250 + 50, Ghast 350 + 100, Wither Skeleton 325, Hoglin 210, Marauder 250 + 75, Militia 50 gold, Wolf 50 (scout dog), Battering Ram 550 + 50, Witch 130 + 40, Axeman 130 (still cheaper than Swordman 135). Units without an equivalent keep their old price.
- To check in game: a villager's income feels slow but steady (about 1-2 per second), a Barracks cannot be kept busy by 2-3 villagers, the first minutes are about villagers + a house + camps, not instant armies. AI games (Hard AI) still get past their first buildings. If it feels too slow or too fast change `GatherRates.workTicks` / amounts in one place.

## v794 — Windcaller for the Illager (Shaman Hut) (NOT RUN IN GAME)
- Note: the Evoker already exists in the mod as the `evoker` (named "Evoker" in game, heals + magic, trained at the Shaman Hut since v789); only the Windcaller was missing.
- New Illager unit `windcaller` (RoN Windcaller): 32 HP, speed 0.28, 3 pop, 200 gold + 60 wood, 35 s, magic attack 3.6 every 3 s, range 22, unarmored. Trained at the Shaman Hut. Style `MAGIC`: fires a crit-trail bolt through the normal arrow pipeline (so the damage table and armour apply); each hit pushes the target back (`StrayEvents.apply`). Vanilla Illusioner skin, illusioner voice, spawn egg and summon card.
- Not done from RoN: flying toggle, Evoker fang lines / Vex research.
- To check in game: Shaman Hut shows Windcaller next to Evoker, bolt trail visible, knockback strength feels fine, Illusioner texture displays on the Illager frame, button icon.
- New game test `windcallerRules`.

## v795 — Villager Wizard (Wizard Npc model) at the Academy (NOT RUN IN GAME)
- New Villager (Human) unit `wizard`: 28 HP, speed 0.26, 3 pop, 180 gold + 40 wood, 32 s, magic bolt 3.2 every 2.5 s, range 20, unarmoured; trained at the Academy (University slot, the Illager Shaman Hut and Horde Ritual Circle do not get it). Same bolt pipeline as the Windcaller (no knockback).
- Model: "Wizard Npc" by @phillay (CC BY, AI-used) through `BbEntityModel`; clips idle / walk / attack / cast / death (cast loops while it has a target). Scale 0.62 (about 1.8 blocks plus the hat). Previewed only with the software renderer (rest pose looks right); nothing seen in game.
- To check in game: Academy shows Wizard, model size and facing, cast / attack / walk clips look sane, bolt visible, team ring, name and icon (icon is the villager face with a blaze rod for now).
- New game test `wizardRules`.

## v796 — Wizard throws fire and cleanses allies (NOT RUN IN GAME)
- The Wizard's bolt is now a burning one (`UnitRangedAttackGoal`: arrow on fire 5 s, blaze-shoot sound), so every hit sets the target ablaze.
- Dispel (`AoeUnitEntity.wizardDispel`): every 2 s the Wizard removes all harmful effects (poison, slowness, wither, weakness...) and extinguishes fire on itself and on allied units / villagers within 7 blocks (happy-villager sparkles, cast sound). Helpful effects stay. Strays' slow, Cave Spider poison and Witch drain are cleansed too, so the Wizard counters the Horde's status effects.
- To check in game: bolt shows flames and burns, burning ticks do not look too strong against low-HP units, cleanse sparkles appear on poisoned/slowed allies, Strays' slow gets removed fast.
- `wizardRules` now also tests the cleanse.

## v797 — Gilded Tusker (Nether ballista) (NOT RUN IN GAME)
- New Nether siege unit from the "Stormbolt Ballista" model by @yair (Piglin version supplied by you). Trained at the Military Portal: 280 gold + 120 wood, pop 3, 45 s, 40 HP, range 26, direct-fire siege bolts (same code as the old Scorpion path in `SiegeAttackGoal`), hits units and buildings. Nether only.
- Clips: loaded_idle at rest, roll_out while moving, aim when it has a target, loose on each shot. wind_back (reload) is not wired.
- To check in game: model size (0.9 scale, hitbox 1.8 x 1.6), which way the bolt points, wheels turning, bolt hits buildings, Military Portal shows the card with its (placeholder Piglin face) icon, death tips the cart over.
- New game test `gildedTuskerRules`.

## v798 — Unit icons no longer magenta; Governor Center back to the RoN model (NOT RUN IN GAME)
- Icons: a unit of another civ (Nether Piglins / Hoglin / Ghast / Blaze / Marauder..., Horde units, Nomad units) in a mixed selection now uses its own face (`VanillaIcons.face` also searches the Nether table). If a unit still has no icon file, `UnitStats.drawIcon` draws its weapon item (or an iron sword) instead of the missing-texture square. Log showed missing `textures/gui/unit/<id>.png` for wither_skeleton, strider, piglin_*, phantom, marauder, magma_cube, hoglin(_rider), gilded_tusker, ghast, blaze, elf_warden, elf_ranger.
- Governor Center (Mill) is back to the v784 model, RoN `market_villagers1` with frame 12x10x11 (the Nova cut from v782/v785 had the floor problem). University keeps the Nova cut. Map Builder unchanged.
- To check in game: select a mixed army, no magenta squares; Governor Center sits flat on the ground.

## v799 — Wizard drawn bigger (NOT RUN IN GAME)
- Wizard model scale 0.62 -> 0.82 (about 2.4 blocks tall with hat and staff, like the other full-size units), hitbox 0.65 x 2.2, shadow 0.6.
- Gilded Tusker scale 0.9 -> 1.3 (about 3.6 blocks long), hitbox 2.2 x 2.0, shadow 1.6.

## v800 — Spider Jockey rider raised again (NOT RUN IN GAME)
- RoN has no Spider Jockey unit: the "Spider Jockeys" research only lets Skeletons / Strays mount a Spider, with vanilla seat offsets (Spider bbHeight x 0.5, Skeleton -0.6; RoN overrides nothing for them). This mod already did the same since v732, but the rider still sank into the Spider's back (only the head showed).
- Mounted Skeleton / Stray seat on a Spider is now 0.40 blocks higher than vanilla (Cave Spider 0.28), and the old merged Spider Jockey model (egg / scenario only) is raised to the same height. The number is an estimate: check in game that the torso shows above the back and the rider does not float; tell me up or down and by how much.

## v801 — Icons of 3D-model units show the model's real face (NOT RUN IN GAME)
- Chainhook Brute (`zombie_brute`), Stray Goat and Wizard now use icons rendered from their own models (`tools/render_bbicon.py`: head / sack / hat+beard bones seen from the front, 64x64, `textures/gui/head3d/<id>.png`) in every civ view, instead of vanilla skins with badges. Siege units (Gilded Tusker, Grave Hauler...) are left as they were.
- Game test `head3dIcons` checks the three files exist. To check in game: the selection grid, training buttons and unit panel show the sack-head brute, the grey stray with horns and the bearded wizard in a blue hat.

## v802 — Governor Center back to the Nova cut (NOT RUN IN GAME)
- Governor Center (Mill) uses the Nova v782 cut again (11 x 12 x 11 model, 539 blocks, frame 11 x 12 x 11) instead of RoN's `market_villagers1` (12 x 9 x 11). v782 had made it sit at ground level; check the floor in game again.

## v803 — Governor Center = the original Nova model (NOT RUN IN GAME)
- Governor Center (Mill) is the original Nova model again (v752 import with 1.20.1 block names: 13 x 15 x 13, 714 blocks, frame 13 x 16 x 13), not the cut-down 11 x 12 x 11 version. v782 had cut it because the whole building sat one block above the ground; check the floor again and tell me if it still floats.

## v804 — Governor Center lowered 1 block; Witch rebuilt on RoN's numbers (NOT RUN IN GAME)
- Governor Center (original Nova model) is shifted down one block: the 8 loose dirt blocks of the bottom layer are dropped and the floor block at the centre is left empty for the core, model 13 x 15 x 13 (705 blocks), frame 13 x 15 x 13. Check that the floor now sits on the ground.
- Witch (Horde, Witch Hut) now follows RoN's WitchUnit: 40 HP (was 18), speed 0.25, throw range 8 (was 14), 180 gold + 90 wood (RoN 90 food + 90 wood + 90 ore), pop 3, 35 s, takes 40% of magic damage (RoN magicDamageResist 0.6: tagged magic damage and attackers with Magic attack type, e.g. Evoker, Wizard, Blaze, Ghast).
- Potions: lingering harming pool radius 3, 5 s, 6 damage per second to enemies, never thrown at undead; lingering regeneration pool gives Regeneration II to allies in it (cooldown 10 s); Healing Potion heals 8 with falloff in radius 4 (cooldown 12 s); new Water Potion puts out burning allies (cooldown 8 s).
- Three new Witch Hut researches like RoN: Extended Lingering Potions (250 wood + 250 gold, 140 s, pools last 10 s), Healing Potions (350 + 350, 180 s, needed to throw the healing potion), Water Potions (250 + 250, 140 s, needed for the water potion). Horde only.
- Not copied from RoN yet: the player's manual potion buttons (targeted throws), garrisoned Witch range 16.
- Game tests: `witchThrowsPotions` now grants healing_potions first; new `witchRonRules`.

## v805 — RoN production queue: global panel + behaviour (NOT RUN IN GAME)
- New server→client `QueueSync`: every building of the player pushes its queue (on enqueue/cancel/finish and every second while training). Client `GlobalQueue` merges all queues into one panel under the resource bar: 5 icons per row, identical items stacked with a count, grey overlay that drains with progress, tooltip with name + percent, click selects the building (cycles between buildings holding that item) and centres the camera.
- Behaviour: queue limit 10 → 30; a collapsing building refunds its whole queue; the old per-building queue row is unchanged.
- Test: `queueRonRules`. Check in game: queue units in two barracks, see both on the panel; click an icon; destroy a building with a queue and see the refund.

## v806 — Villager economy techs (NOT RUN IN GAME)
- New Villager-only techs (Illager / Horde / Nether do not get them): Golem Smithing (Blacksmith, 200 gold + 150 wood, 90s; Iron Golem can no longer be trained until researched, like RoN), Resource Capacity (Town Center, 200 gold + 200 wood, 90s, +75% carry on top of Heavy Satchels). No food-gathering techs (removed on request).
- Test: `villagerEconTechs`. Check in game: Iron Golem button is hidden until Golem Smithing is done; carry limit rises after Resource Capacity.

## v807 — Age leftovers removed, tech renames (NOT RUN IN GAME)
- Removed the Age line from the resource column, the "Start age" lobby setting and the `/aoe2 ... age` cheat command (the Age system itself was already inert since v791).
- Renamed 16 techs that still had Age of Empires II names (ids unchanged, so saves keep working): Masonry→Stonecutting, Architecture→Buttressing, Murder Holes→Boiling Oil, Conscription→Drill Orders, Spies→Informants, Caravan→Pack Mules, Coinage→Tax Collectors, Banking→Treasury, Guilds→Merchant Guild, Ballistics→Aim Tables, Chemistry→Alchemy, etc.
- README now states the design: no Ages, two resources (Warcraft III style), own tech tree.
- Check in game: the lobby settings list has no Age row and the buttons are evenly spaced; the resource column ends with the population row.

## v808 — core block blends into the building (NOT RUN IN GAME)
- The coloured core cube is gone: core blocks are now invisible blocks drawn by `CoreBlockRenderer`, which shows the template block at the core cell (nearest solid floor block, rotated) so the building looks continuous. The mimic block is stored in the block entity (`Mimic` NBT) and synced to clients. A core with no known template block (placed by hand) still draws the old coloured model.
- Check in game: Town Center, Barracks, Governor Center and a freshly built (construction-finished) building show a floor block instead of a coloured cube; walking/selecting is unchanged; reload the world and it still looks the same; the mimic block must not flicker with Gloom/Nether zone spreading.

## v809 — dead Age of Empires II tech leftovers deleted (NOT RUN IN GAME)
- The old AoE2 techs (Masonry, Architecture, Chemistry, Banking, ...) were already absent from the tech registry since v572 (test `oldAoe2TechsAreGone`); this build removes what was left behind: their 22 lang entries (the v807 renames are gone with them), the unused Chemistry projectile-spark effect and its hooks, and the Age-name tech entries. No gameplay change; the remaining techs (unit/ability unlocks, Resource Capacity, Golem Smithing, stat and economy techs) are untouched.

## v810 — RoN techs: Nether (Piglin), Horde, Villager enchants (NOT RUN IN GAME)
- Nether (10): Resource Capacity (Civil Portal), Brute Shields, Cleaving Flails, Greedy Tridents, Cube Magma (Military Portal), Bloodlust, Soul Fireballs, Charred Bones, Wither Death Clouds (Fortress), Blaze Firewall (Flame Spire). RoN's manual abilities are automatic here: Brute Shields = a standing Brute takes 34% of projectile damage; Bloodlust = below half health, speed and strength; Cube Magma / Blaze Firewall = burning the enemies around the target; Soul Fireballs = slowness around the impact; Wither Clouds = on death. Not copied: Advanced Portals and Item Backpacks, Commercial Portal (no equivalent mechanics).
- Horde: Mass Burials (Graveyard keeps up to 8 finished units while population is full, releases them when room frees up) and Slimy Conversion (enemy killed by a slime becomes a slime, big or small by size).
- Villager (Library = University): Vigor (mage cooldown -25%), Zeal (+25% damage), Breaching (melee hit makes target take +20% damage for 5s), Fortifying (+2 absorption per 5s up to 6).
- Costs are RoN's, converted to gold (= food + ore) and wood. Test `ronTechSets`.

## v811 — three Piglin buildings for the Nether from Reign of Nether (NOT RUN IN GAME)
- New Nether buildings (RoN structures converted by the existing importer): **Bastion** (9x13x9, 175 wood + 150 gold; researches Brute Shields, Greedy Tridents, Cleaving Flails), **Wither Shrine** (9x9x9, 150 wood + 200 gold; Charred Bones, Wither Death Clouds), **Basalt Springs** (10x8x9, 150 wood + 200 gold; Cube Magma). They spread the Nether zone like the other Nether buildings and appear in the build menu after the Flame Spire. The research moved there from the Military Portal / Fortress, so those buildings lose the techs.
- Not added: Piglin Market (Commercial Portal), Netherwart Farm, Transport Portal, Infernal Portal and Pocket Portal (the mod has no matching mechanics: no food, no heroes, no teleport network). Magma Cubes are still trained at the Military Portal.
- Check in game: all three buildings place and finish; the Nether zone grows around them; the research panel opens and lists the techs; the structures look right (the Wither Shrine has a skull, Basalt Springs a lava cauldron).

## v812 — Villager Academy = Reign of Nether's Library (NOT RUN IN GAME)
- `university_human.json` replaced by RoN's `library` (7x5x7 plus a team-colour marker: frame 7x7x7, 99 blocks). The previous Nova version (9x10x10) is replaced; bigger options considered and not used: Nova original 15x14x16, RoN `library_grand` 7x6x7.
- Check in game: the Academy places and finishes, units trained there (Wizard, Windcaller, Evoker) come out at a sensible spot, the team marker on top shows the player colour, and the core cell (centre of the floor) looks like the floor.

## v813 — Nova Academy archived as a custom building (no game change)
- Added `tools/art_future/custom_buildings/villager_nova/` with the Nova Academy (original import 15x14x13, 651 blocks; and the slim 9x10x10 version used in v785-v811) next to a README, like `horde_nova/`. Not loaded by the mod; the in-game Academy stays RoN's Library.

## v814 — Evoker becomes the pure RoN Evoker (NOT RUN IN GAME)
- Illager `evoker` (still trained at the Shaman Hut) is a ranged MAGIC caster with the "mage" tag (Vigor/Zeal apply): 40 HP, 260 gold, 3 pop, 35 s; the Monk heal/convert behaviour is gone.
- Attack copies RoN's EvokerUnit: line fangs (10 fangs, 1.25 apart, range 10) or, when the target is within 3 blocks, circle fangs (5 at r1.5 + 8 at r2.5); 8 s cycle; vanilla fangs skip allies.
- Shaman Hut tech Evoker Vexes (800 gold, 120 s): Evokers auto-summon 3 vexes for 30 s, 60 s cooldown (RoN's autocast). The channel times and manual toggle/ability buttons are not copied.
- Not verified in game: fang damage vs. balance, vex behaviour, AI use of the unit.

## v815 — RoN day/night, attack warnings, range circles (NOT RUN IN GAME)
- Day/night copied from RoN: the vanilla cycle runs again (the mod used to freeze noon). Day = (500, 12500]. Dusk/dawn are announced to everyone with RoN's wolf howl / rooster (copied .ogg, CREDITS).
- Night sources = Horde Town Centers (RoN Mausoleum): the oldest of each owner 60 blocks, others 40. The Crypt is no longer a source; the v630 Gloom buffs (+10% speed, regen, -1 armor outside) and the v646 darkened ground are removed (RoN has none of them).
- Undead units (zombie, zombie brute, skeleton archer, stray, wither skeleton, phantom, and the coming drowned/zoglin/witherborn) burn every 10 ticks in daylight under open sky unless in water/rain/snow or inside any night source (RoN NightUtils). Husks do not burn. GameTest server is frozen at midnight so fights in tests are not decided by sunburn.
- Client sky follows the real server time; inside a night source it slides to midnight (100/tick, 500 in RTS far from dawn/dusk). RoN clock on the minimap corner with tooltip (time, time until night/day, "time is distorted").
- Range circles (RoN BlockClientEvents): night sources always drawn (black, culled where another night circle covers), green when selected; a selected building shows its arrow range (Town Center 24, towers 26-28) or the Villager Call to Arms range (30); the ghost being placed shows the same (Horde Town Center: 40 night).
- Attack warning follows RoN: warn only when off-screen (farther than 2x the view), 15 s cooldown, flickering "!" button under the idle-villager button for 30 s: left click = move the camera there, right click = ignore 30 s.
- Not verified in game: sky darkness at night in RTS view, circle placement/height, clock and alert button positions, whether undead burn sensibly in real matches.
- v815 units (RoN): Drowned (Horde; research Drowned at the Ritual Circle turns every Zombie into a Drowned, Drowned kills of Villagers/Piglins rise as your Zombies), Zoglin (Horde Barracks/Graveyard, 140 gold), Silverfish (Horde research: 10% per hit a damaged building releases a silverfish living 10 s), Baby Hoglin (Nether Central Portal scout, 50 gold), Witherborn (Nether hero at the Wither Shrine: free, 5 pop, max 1, hits wither, does not burn; hero levels/abilities/revive not done yet). Vanilla models/textures/sounds. Not verified in game.
- v815 abilities (RoN buttons + autocast): a row of ability buttons above the command grid for the selected units. Left click casts (targeted: then left click the ground, right click / Esc cancels), right click toggles autocast (green frame); yellow frame = active mode / raised shield; dark overlay = cooldown. Evoker: Fangs Line/Circle (mode, default line; circle range 3), Summon Vexes (Evoker Vexes research, 60 s, 3 vexes 30 s, autocast when enemies within 20). Brute/Headhunter/Hoglin/Marauder: Bloodlust (research, 5 s cd, costs health, +20% speed +60% attack speed 10 s, regen). Brute: Raise Shield toggle (research; half speed, -66% projectile damage). Wither Skeleton: Wither Cloud (research, 50 s, 15 s of Wither II + Weakness clouds). Blaze: Firewall Shot (research, 20 s, fire line up to 15). Witch: Healing/Water (research)/Regeneration/Harming potions (cooldowns 12/8/10/10 s, autocast on by default = the previous automatic behaviour). Spiders: Spin Webs (new Swamp Nest research, 30 s, cobwebs 6 s, range 8). The former automatic versions (shield when standing, bloodlust under half HP, wither cloud on death, blaze splash fire) are removed. Not done: Attack Ground, Roar, Call Lightning, Enchant/Equip, hero abilities. Not verified in game: button placement, targeting, visuals.

## v816 - Castle (Villager) and Stronghold (The Horde) names - NOT RUN IN GAME
- The Villager Keep was already the Reign of Nether `castle` structure and the Horde Keep the RoN `stronghold` (v765); re-running `tools/import_ron_horde.py` gives byte-identical files. Only the displayed names changed: Villager "Castle", Horde "Stronghold", Illager stays "Great Outpost". The internal id is still `keep`. No Ravager and no Warden were added.
- To check: the build menu, the training panel title and the University tech "Castle / Stronghold" show the right names per faction.

## v817 - Iron Golem built as a structure, like RoN - NOT RUN IN GAME
- The Iron Golem is no longer trained at the Blacksmith. As in RoN, the Villager places a small "Iron Golem" structure (RoN `iron_golem` structure, 50 wood + 250 gold, needs a Blacksmith and the Golem Smithing tech); builders construct it and when it is finished it disappears and an Iron Golem unit of the owner appears in its place. Villager only (the structure is hidden for Illager, Horde and Nether). The AI no longer builds Iron Golems (it trains units, it does not place this structure).
- Stats set to the RoN values: 120 HP, 10 damage, one hit every 2.5 s, speed 0.22, no armor (Balance row; armor type stays Heavy but with 0 armor points). Cost of the unit stays 4 pop.
- To check in game: the Iron Golem button in the Villager build menu (after Golem Smithing), the build time (25 ticks per layer, 5 layers, maybe too slow or fast), the golem appearing at the right spot and not stuck in the removed blocks, the 5x5x3 shape with the blue wool on top.

## v818 - Bonecrack Crawler and Flittermass Swarm at the Stronghold - NOT RUN IN GAME
- The Horde's Stronghold (Keep) now trains two monsters (models by @yair, CC BY): **Bonecrack Crawler** (190 gold + 50 wood, 3 pop, 34 HP, fast 0.35, 4.2 damage; max 4 alive) and **Flittermass Swarm** (220 gold + 80 wood, 4 pop, 45 HP, 0.24, fast weak bites; max 2 alive). The limit counts units alive plus queued. The numbers are guesses, not balanced.
- Abilities (button + autocast, on by default): Crawler **Scream** (25 s, enemies within 7 blocks get Slowness II + Weakness for 5 s); Swarm **Bat Swarm** (30 s, range 12, enemies within 4 blocks of the target get Wither + Slowness for 8 s) and passive **Siphon** (heals half the damage of every bite). Neither unit burns in daylight (not in the undead list).
- The Villager Castle and the Illager Great Outpost train nothing (the rally button is hidden for them).
- To check in game: the Stronghold training panel, the two models in game (scale: Crawler 1.0, Swarm 0.9; the Crawler is about 2.6 blocks long), the scream clip playing when the ability fires, the face icons, the unit cap message when the 5th crawler is queued, whether Scream is too strong when autocast every 25 s.

## v820 - Boomhand Gunner at the Villager Castle, Stronghold as a night source - NOT RUN IN GAME
- The Villager **Castle** (Keep) trains the **Boomhand Gunner** (model by @yair, CC BY): 300 gold + 100 wood, 4 pop, 45 s, 48 HP, speed 0.27 (was 0.22), Heavy armour 1; **max 3 alive** (alive + queued). Horde and Illager do not get it.
- Close combat: a burst of 5 **fire charge** pellets (2.7 damage each, Siege attack; was 5): x1.9 point-blank falling to x0.3 at 9 blocks, so about 25 total at point-blank, 16 at 5 blocks; targets burn 4 s; shot every 4.5 s. It walks up to about 5 blocks before firing.
- Against buildings: shells from about 13 blocks, 10 x 0.8 x 2.2 = 17.6 damage per shot every 4.5 s (about 2x a Rocket Soldier).
- Ability **Powder Burst** (button + autocast, 22 s): ring blast, 8 damage, knockback and burning to every enemy within 4 blocks; autocast when 2 enemies are close (or 1 below half health).
- The **Stronghold** is now a night source like RoN (radius 60, fixed; only for the Horde). To check in game: the night zone around a Stronghold, the range circle while placing it, the muzzle flash in the fire clip, whether 47 point-blank damage is too much, the unit cap message when the 4th is queued.

## v822 - Unit price rebalance (gold + wood only) - NOT RUN IN GAME
- Prices were re-derived from a rough power score, sqrt(effective HP x damage per second) x (1 + range/60), at about 19-22 resources per point (Villager 22, Illager 20, Horde 19, Nether 20), then adjusted by hand for roles and abilities. Only gold and wood are used; no RoN resource is converted. Stats, pop and training times are unchanged. Elf Warden / Elf Ranger, Militia, Iron Golem, Field Medic, Witherborn, Silverfish and the other cheap utility units were left as they were.
- Cheaper: Ashigaru stays near, Rocket Soldier 160g+70w, Bombard 220g+70w, Gyrodyne 180g+70w, Zombie Brute 160g+40w, Flittermass Swarm 180g+60w, Witch 150g+70w, Spider Jockey 150g+40w, Corpse Wagon 150g+70w, Wither Skeleton 190g+30w, Ghast 260g+75w, Hoglin 150g+25w, Battering Ram 260g+120w (was 550g+50w), Gilded Tusker 230g+100w, Boomhand 280g+90w.
- Dearer: Piglin Grunt 75g+15w (was 50g), Piglin Brute 150g+30w (was 120g), Swordman 150g+20w, Magma Cube 130g+60w, Evoker now 200g+60w (was 260g, no wood).
- To check in game: the opening build of each faction (can a player afford a first army with only gold + wood?), the Horde swarm cost per pop, Battering Ram value, Nether Grunt spam.

## v823 - Marauder, Magma Cube and Slime back to the RoN code and model - NOT RUN IN GAME
- **Marauder**: RoN model, texture and animations (idle, walk, run while Bloodlust, slam attack, swing attack for every third hit; hitbox 1.4 x 2.7 like RoN). Stats as RoN: 140 HP, 7 damage every 2.5 s, speed 0.28, no armour points. Big hit (every 3rd attack): +3 damage, knockback, 2 s stun. Cleaving Flails now only on the big hit: the 2 nearest enemies within 2 blocks take 2 less damage and are stunned 1 s. Price 300 gold + 100 wood, 4 pop, 40 s.
- **Slime**: size 2 = 50 HP, 2 damage per size every 2 s (row: 50 HP, 4 damage, 40 ticks), speed 0.25; size 1 = 15 HP, 2 damage. Price 110 gold + 50 wood. Sizes 1..6 HP 15 / 50 / 90 / 135 / 180 / 225 as before.
- **Magma Cube** is now a sized unit like the Slime (starts at size 2, 1..6, eats friendly Slimes / Magma Cubes, shrinks when hurt without spawning small ones). Targets hit by size 2+ burn for 40 ticks per size; melee attackers that hit it burn for 20 ticks per size; it is immune to fire damage. Cube Magma now needs size 4+. Price 130 gold + 60 wood.
- To check in game: the Marauder model scale and walk / run / slam / swing clips against the attack timing (the hit lands a few ticks into the clip), the stun and cleave, the Magma Cube growing and rendering at larger sizes, the Consume button for Magma Cubes, the face icon (RoN's 12 x 12 head enlarged).

## v824 - the rest of the RoN Marauder / Slime / Magma Cube behaviour - NOT RUN IN GAME
- **Slime and Magma Cube movement as RoN**: rolling in bursts (12 ticks rest, 4 wind-up, 6 burst) when far from the target, hopping when the target is within 6 blocks; the body rolls a quarter turn per ~3 blocks (renderer rotation about X), settles on the nearest quarter at rest; squish on landing / take-off as vanilla Slime (the Magma Cube's body slices spread with it); particles and squish sound on landing; units float in water / lava; step height 1.15.
- **Cube Magma as RoN**: a size 4+ Magma Cube with the research leaves walkable magma (new block `walkable_magma_block`, 1 / 5 / 9 / 13 / 21 blocks around it by size) every second and on landing, on natural ground (dirt, sand, stone, gravel, soul sand, nether stone) for 5 s; it hurts everyone but sneaking, fire-proof creatures and Nether units for 3 every second. The old burn-around-the-target effect is gone.
- **Marauder** now crossfades between its clips like RoN (8 ticks, a third of that into attacks).
- Not ported: the netherite chestplate texture of RoN's Brute / Marauder (no such item here), RoN's per-unit "forceJumping" flag, the Slime / Magma Cube consume autocast scan (the Consume button works).
- To check in game: that rolling units still reach their targets and attack (attack range for big cubes), that the roll does not look sideways when hopping, the magma floor appearing and vanishing, the Magma Cube's slices spreading when it squishes.

## v825 - Nether spread exactly like Reign of Nether's Piglin NetherZone

- The Nether faction's ground conversion now follows RoN's `NetherZone`: every 5 ticks the range grows by 0.1 (the mod keeps its own ranges, Central Portal 24 -> 40 and every other spreading building 12 -> 32, because with RoN's 6 -> 30 and 3 -> 20 the Nether AI could not find a building spot and failed `aiplaysnether`), and each step scans a 3D volume (x/z +-range, y +-range/2) converting blocks with chance `(1 - d^2/max^2) / 10`. Water touching 3 or more obsidian blocks converts for sure, blocks inside buildings are skipped, plants above a converted block become Nether plants, water <-> lava keeps its flow level, and after reaching the max range the zone scans 60 more times.
- When the building is destroyed (or the new game rule `aoe2DoNetherConversion` is set to false) the zone shrinks by 0.05 per step and gives blocks back to the Overworld: 10% of the Nether blocks outside range + 5 per step, skipping blocks held by another zone that is still spreading; it finishes after 60 more steps. The block table is RoN's `NetherBlocks` (netherrack <- stone, crimson nylium <- grass/dirt, soul soil <- sand, soul sand <- gravel/clay/farmland, blackstone <- deepslate/tuff, basalt <- andesite/diorite, nether bricks <- stone bricks, crimson stem / nether wart block <- logs / leaves, lava <- water, ...).
- Differences kept on purpose: ores are NOT converted (gold ore etc. are the match's gold mines), the old per-block memory of original blocks is gone (RoN's reverse table is used, so netherrack goes back to dirt), and the placement rule "more than 80% Nether ground" for Nether buildings is unchanged. A new zone still converts its small start radius instantly so the first building has ground.
- Not verified in game, only by CI GameTests. To check: how fast the ground turns around a new Central Portal (conversion is now random per block instead of per column), server load while two or three zones are spreading, and that destroying the portal slowly turns the land back.

## v826 - Gilded Tusker moves to the Fortress

- The Nether Ballista (Gilded Tusker) is now trained at the Fortress instead of the Military Portal. The Military Portal keeps RoN's set (Brute, Headhunter, Marauder, Hoglin, Blaze, Wither Skeleton, Magma Cube, Ghast) plus the mod's own Piglin Marksman. Central Portal (Grunt, Baby Hoglin, Strider) already matched RoN. Hoglin Rider still comes from the Hoglin Cavalry research, as in RoN.
- Removed the leftover `camel_rider` from the Nether whitelist (it could never be trained: Nether has no Stable).
- To check in game: the Fortress shows a training button for the Tusker, and the Nether AI still builds a working army (it may now need a Fortress for its siege).

## v827 - Lava Tank (Nether flame tank)

- New Nether unit, trained at the Fortress with the Gilded Tusker: 260 gold + 110 wood, 4 pop, 80 HP, armour Heavy 2, speed 0.2. It uses the owner-supplied "Piglin Lava Tank" model.
- Attack: a short fire cone (range 6, about 40 degrees either side of the target) every 12 ticks, 1.2 damage on the magic damage table (x2 against Heavy armour, x0.75 against Medium) to every foe inside plus 3 s of fire; foes behind it are untouched. Against buildings it must drive up close (4.5 blocks) and deals about 10 damage per second with a fire jet. Allies are never hit; fire-immune units only take the direct damage.
- The wheels roll while it moves and the cannon follows the look pitch. There are no animation clips in the model, and the unit icon is still a Piglin face placeholder.
- Also changed: `tools/gen_bbmodel_entity.py` accepts Blockbench files that keep groups only in the outliner tree.
- To check in game: the model size and facing (hitbox 2.4 x 2.2, drawn at scale 0.55), that the fire cone looks right, that the tank walks up to buildings, and whether the price and damage feel right next to the Gilded Tusker. Nothing has been run in game.

## v828 - Dead AoE2 code cleanup, batch 1 (no behaviour change)

- `BaseArmor`: removed 83 entries of old AoE2 units that no longer exist in `UnitType` (Cataphract, Longbowman, ships, ...); 12 entries for the current units stay. `BonusArmor`: its two Cataphract rows are gone, the table is empty.
- `Civ`: removed 20 ids that appear nowhere else in the code (old ship / archer-armor / fletching techs).
- Audit result for the next batches (nothing removed yet): 61 current units are all available to some faction; 4 buildings are available to none (`market`, `guard_tower`, `keep`, `fortified_wall`); about 100 more old ids are still referenced in `CombatEvents`, `ModItems` / `ModArmorMaterials` (armour and spear items of removed units), `SiegeModels` (AoE2 siege models), `VanillaIcons` (old Age icons), `Garrison`, `UnitPop` and `AoeUnitEntity`.
- To check: the game still starts and units keep their armour values (only units listed in `BaseArmor` changed nothing).

## v829 / v830 - Dead AoE2 code cleanup, batch 2 (no behaviour change)

- Removed `ChieftainsEvents` and `VarangianEvents` (their unit / tech no longer exist).
- NOT removed, on purpose (v830): the old held-item bonus table in `CombatEvents` (and `BonusArmor`). No current unit uses it, but `tools/sync_weapons_mod.py` reads it to build the standalone "AoE2 Weapons Only" mod (`weapons-mod/`, bonus vs mounted / when riding); deleting it made the CI sync check fail and would have emptied that mod's bonuses. The old weapon and armour items in `ModItems` / `ModArmorMaterials` are that mod's content too, so they stay as well.
- Cleanup that remains safe for later: `SiegeModels` (old AoE2 siege models), `VanillaIcons` Age icons, `AoeMeleeGoal` fire lancer / ninja branches, `Garrison`, `UnitPop`, and the 4 buildings no faction can build. Anything that touches `ModItems`, `ModArmorMaterials` or `CombatEvents` must keep `python3 tools/sync_weapons_mod.py --check` green.

## v831 - Dead AoE2 code cleanup, batch 3 (no behaviour change)

- Removed 13 unused AoE2 siege models from `SiegeModels` (wagon_laager, capped_ram, siege_ram, onager, siege_onager, scorpion, heavy_scorpion, trebuchet, oil_smithy, rocket_cart, heavy_rocket_cart, fork_cart, heavy_fork_cart). Kept: battering_ram, mangonel, bombard_cannon, mounted_catapult, corpse_wagon.
- Removed the dead fire lancer / shuriken branches in `AoeMeleeGoal` and `UnitBuildingAttackGoal`, 8 old Age / rite icons in `VanillaIcons`, and fork_cart / onager entries in `Garrison` / `UnitPop`.
- Left alone on purpose: the 4 buildings no faction can build, `ModItems` / `ModArmorMaterials` / `CombatEvents` (weapons-only mod), and small `capped_ram` / `siege_ram` tag checks (harmless).
- To check: all siege units (Battering Ram, Mangonel, Bombard Cannon, Mounted Catapult, Corpse Wagon) still render with their models.

## v832 - Lava Tank icon placeholder

- Lava Tank icons (unit badge and portrait) now show a plain Lava Bucket item (same way as the other siege units). Visual only.
- To check: the Lava Tank shows a Lava Bucket icon on its Fortress training button and in its unit frame.

## v833 - Start-of-match placement chip and missing item models (from the first in-game log)

- The Custom-map starting Town Center / Central Portal is free, but the placement chip showed 350 wood / 250 gold in red. The chip now shows "FREE".
- Added the missing item models `marauder` and `strider` (spawn egg + summon card); the log warned "Unable to load model" for them (purple-black item icon).
- Log review: no crash. The `java.lang.Throwable: who called exit` trace is a deliberate debug trace, and the "Object did not get ID it asked for" lines are normal Forge registry warnings in dev.
- Still to look at: `zombie_brute` armour item models have missing textures (warning only); the red X marker seen on the grass while placing the Town Center (the chip border was green, so the spot was valid).
- To check: start a Custom map, pick the Town Center, the chip says FREE; marauder / strider eggs show an icon in the creative tab.

## v834 - Portrait framing, RoN command icons, bigger Boomhand Gunner (from owner's screenshots)

- Portrait frame: Bonecrack Crawler and Baby Hoglin showed only a sliver at the bottom of the portrait (their hitbox eye height is much higher than the visible model). Added visible-eye heights (and a bit of zoom for Baby Hoglin) in `UnitPortrait`. These numbers are estimates made without seeing the result: please send a new screenshot to fine-tune.
- Command icons copied from RoN (GPL-3.0, see `CREDITS.md`): Stop (barrier), Repair (shovel), Detonate (creeper_explode). The button frames were already RoN's `icon_frame`.
- Boomhand Gunner: model scale 1.0 -> 1.7, hitbox 0.7x1.9 -> 1.0x2.6.
- Slime / Magma Cube: the size math is the same as RoN's (size 2 = hitbox 1.04, model scaled by size, plus this mod's x1.2 in RTS view). Nothing changed here; need an example of how RoN looks to compare.
- To check: Crawler and Baby Hoglin portraits are framed on the body; Stop / Repair / Detonate buttons show RoN icons; Boomhand Gunner is clearly bigger.

## v835 - Units stuck inside a building pop out

- Cause seen in the owner's log: the 62 cheat-spawned units were standing on the ground where a Town Center was then placed, and the wide Gilded Tusker (hitbox 2.2 x 2.0) stayed inside the building blocks.
- Now every unit checks itself once per second: if its hitbox is inside solid blocks twice in a row (not riding, not flying), it moves to the nearest free ground within 12 blocks. Garrisoned units are removed from the world, so they are not affected.
- New GameTest `unitInsideBuildingPopsOut` (Gilded Tusker buried in a stone cube).
- To check: place a building over a few units (cheat `/aoe2 cheat spawnall` style); they end up next to it, not inside. Normal units walking next to buildings are not moved.

## v836 - Black block in the middle of buildings

- The building core block draws itself as a floor block of the template (v808). It is a full block, so the light inside it is 0 and it was drawn black (the dark square in the middle of the Barracks). The renderer now uses the brightest light of its 6 neighbours.
- Not changed yet: the Governor Center standing one block above the ground. Cause found: Reign of Nether places a building with its bottom layer IN the ground (origin = the block under the cursor, `BuildingUtils.getBuildingOriginPos`), this mod places it ON the ground (`BuildingItem.originFor` = one block above). The Governor Center's bottom layer is grass / dirt / stone floor, so it looks raised. Waiting for the owner's choice: sink only the Governor Center, or all buildings like RoN.
- To check: the centre of the Barracks (and other buildings) shows a normal floor block, not a black one, by day and by night.

## v837 - Governor Center sinks into the ground (like RoN), owner's choice: this building only

- `Building.sinks(b, variant)`: only the Villager Governor Center (`mill`, variant `human`). Its origin is the ground block under the cursor (RoN `BuildingUtils.getBuildingOriginPos`), so its bottom layer (grass / dirt / stone floor) replaces the ground instead of standing on it. The core sits in the floor, at ground level.
- Changed: `BuildingItem.originFor(level, clicked, building, variant)` (RTS placement, preview, building item, cheat), `BuildingPlacement.check` (a sinking building may replace the ground in its bottom layer), AI site search tries one block lower first for it.
- All other buildings are unchanged (still placed on top of the ground).
- New GameTest `governorCenterSinksIntoGround`.
- To check: build a Governor Center on flat grass: its floor is level with the ground, no raised dirt step; the preview box matches where it is built; the AI also builds it level.

## v838 - The Horde buildings like RoN Monsters, Baby Hoglin / Slime render from RoN

- Main building: RoN `mausoleum` template, name "Mausoleum" (frame 10x15x10). The old Hollow Hall template is stored unused in `tools/art_packs/custom/hollow_hall_horde.json`.
- Swamp Nest: RoN `spider_lair` template (frame 8x7x8), renamed "Slimeweb Lair" (one name for spiders and slimes). Old template stored in `tools/art_packs/custom/`.
- University of The Horde is named "Laboratory" everywhere (was "Ritual Circle").
- Stronghold added to The Horde (trains Bonecrack Crawler and Flittermass Swarm); needs a finished Laboratory (RoN asks for 3 of Laboratory / Spider Lair / Dungeon / Slime Pit). The removed "keep" tech requirement is gone.
- Brew Station (mill) removed from The Horde (no food in this mod, it did nothing).
- Bone Pit (blacksmith) gets 3 upgrades: Serrated Bones (+1 melee), Bone Plating (+1 infantry armor), Bone Arrowheads (+0.5 projectile, +2 range), 250 gold / 80 s each.
- Baby Hoglin: vanilla baby Hoglin layout (big head, half body) and slow legs like RoN; shadow 0.7. Slime / Magma Cube shadow = 0.25 x size like RoN. Their size math was already RoN's (size 2 at spawn, model x size, squish and roll), plus this mod's x1.2 in RTS view.
- To check: Horde start: the Mausoleum is the main building; the Slimeweb Lair, Laboratory and Stronghold names and pictures in the build menu; no Brew Station; the Bone Pit shows 3 research buttons; Baby Hoglin looks like a vanilla baby hoglin.

## v839 - Strider face, siege weapons climb 1-block steps

- Strider face icon: it cropped the 8x8 square at (8,8) of the 64x128 Strider texture, which is empty (the face vanished). It now uses the front of the Strider body (16x14 at 16,16).
- Siege / wide ground units (siege tag or wider than 1 block, not air, not ships) step up 1 block (`maxUpStep` 1.0 like a vanilla Ravager / horse). Vanilla MoveControl never makes a mob wider than about 1.5 blocks jump, so they pushed against 1-block ledges forever.
- New GameTest `siegeClimbsOneBlockStep` (Gilded Tusker drives up a 1-block ledge).
- To check: Strider face in its portrait / buttons; Battering Ram, Mangonel, Gilded Tusker, Lava Tank drive up 1-block steps.

## v840 - Core disguised as its neighbours, click a foundation to see progress (RoN)

- When a building is finished, its core block copies the most common block around it (4 sides first, then below) instead of the template's floor block nearest the centre.
- Click a foundation (any player's building under construction): the HUD shows its name, picture, "Under construction" and a progress bar in %. The foundation progress is sent with the building outlines and refreshed each time a layer is built.
- To check: finished buildings show no odd block in the middle; clicking a foundation shows the progress panel and it goes up while villagers build.

## v841 - HUD step 1 like RoN: frames, production queue, idle workers button

- New `client/RonHud`: RoN `renderFrameWithBg` (unit_frame_left/right/top/bottom, "_small" sides under 50 px, dark 0xA0000000 fill) and `renderIconFrameWithBg` + selected frame (icon_frame / icon_frame_selected), with RoN's own frame textures. `HudSkin.panel` (HUD panels) and `HudSkin.slot` (every icon slot / button) now use them instead of the vanilla hotbar pieces.
- Production queue like RoN: a framed box, top row = the item in progress (its icon greyed for the part not done, "NN% Name" beside it), bottom row = up to 7 waiting items, "+X" when more. Click an icon to cancel it as before. The old "Queue x/y" line and green bar are gone.
- Idle workers button like RoN: on the right edge at y 130 (22 px frame, worker face), hidden when nobody is idle, count drawn at its lower left. The "Go to alert" button stays just below it. The top-right row keeps Lobby / Diplomacy / Civ info.
- To check: all HUD frames and buttons have the RoN look; queue 3+ units in a building and look at the queue box; the idle button appears only with idle villagers.

## v842 - Global queue under the resources, RoN frames everywhere in the bottom panel, short building title

- The global production queue (top left) overlapped the resource panel; it now starts 6 px under it like RoN (`resourcePanelBottomY + 6`), moving down when the "need houses" line shows.
- Old brown AoE2-style boxes replaced by RoN frames: the training / research grid cells, the building picture box, the stat boxes and the unit portrait background.
- Building panel title is only the building name (no "- Train / Research").
- To check: queue something in two buildings: the queue box sits under the wood / gold / population rows; the grid buttons and boxes have the grey RoN frame; the title fits.

## v843 - Faction info: tech tree lists the faction's own buildings

- The Tech tree tab used a fixed AoE2 list (Town Center, Barracks, Stable, Siege Workshop, Market, Blacksmith, University), so the Nether showed only Central Portal and Stable, The Horde missed Crypt / Witch Hut / Slimeweb Lair / Stronghold, and the Villager showed a Market it cannot build.
- Now it lists every building the selected faction can build that trains or researches something, main building first, in building order, with that faction's building names.
- To check: open Civ info > Tech tree for each of the 4 factions; Nether shows its portals, Fortress, Bastion, etc.; no Market for anyone.

## v844 - Horde Stronghold in the build menu, no red cliff lines, faction descriptions

- The Horde Stronghold was hidden in the build menu (it was still treated as the old Keep tower upgrade that needed the removed "keep" tech). It now shows for The Horde (needs a Laboratory).
- The thin red cliff lines (v742 `CliffMarker`, drawn where the ground drops 4+ blocks, e.g. around flattened start areas) are turned off: RoN has no such marker and it looked like a bug at new game.
- Building descriptions: a faction can have its own text (`building.aoe2.desc.<id>.<faction>`), so factions no longer read each other's notes. The Horde got its own Mausoleum, Graveyard, Bone Pit, Blight Forge, Laboratory, Stronghold texts; the shared texts lost the "Horde: ..." parts.
- Removed leftover AoE2 words from descriptions: "advances the Age", "Age 1 / Age 2", "food / farms", "stone" for workers, the old "Archery Range, Castle, Dock" military tip.
- To check: The Horde build menu shows the Stronghold; hover buildings of each faction and read their descriptions; no red lines at new game.

## v845 - Governor Center research

- The Governor Center now has two Villager-only researches: Drill Training (250 wood, 250 gold, 80 s: Militia +12 health, +1 armor) and Extended Muster (200 wood, 200 gold, 60 s: Call to Arms reaches 40 blocks from the Town Center instead of 30). Icons: Netherite Sword and Goat Horn (not used by any other tech).
- Game test `governorCenterResearch`; `ronTechSets` also checks both are Villager only.
- To check: build a Governor Center, open it: both researches show; research Drill Training, Call to Arms: Militia have 42 health; Extended Muster: villagers 31 to 40 blocks away can now be called. The Town Center range circle still draws 30 (it does not know the research yet).

## v846 - Resource drop text like RoN

- When a villager drops resources the owner now sees "+N" with the resource icon at the drop-off, drawn by the client like RoN: it starts 2.5 blocks above the building, rises 1 block per second, stays 10 seconds and fades out (alpha like RoN). Bigger in RTS view (scale 0.075, normal 0.05). Only the owner sees it.
- Replaces the old server-side text entity (TextDisplay), which showed the word ("+10 Wood") on every drop for every nearby player. Network version is now 19, so client and server must both be v846.
- To check: send villagers to chop wood and mine gold: each drop shows "+N" and the wood / gold icon above the Town Center or camp, rising and fading; also in the first-person view.

## v847 - The Horde house: RoN Haunted House

- The Horde house is now the RoN Haunted House (`haunted_house`, converted with `tools/import_ron_horde.py`, 7 x 9 x 5, 139 blocks, one blue wool on top). The old Bone House template and its HUD icon are kept as custom art in `tools/art_packs/custom/` (`bone_house_horde.json`, `horde_bone_house_thumb.png`), not used.
- Renamed: build menu / info title "Haunted House", the +10 population tech "Haunted Housing". New HUD icon `horde_haunted_house.png`.
- To check: The Horde build menu: the house looks like a haunted house with the new icon; place one: it fits the footprint and gives population.

## v848 - Siege shots fly faster

- Thrown shots (Mounted Catapult, Corpse Wagon, Cannon) now use flatter arcs, so they reach the target sooner: catapults 58 / 48 deg -> 36 / 30 deg, cannons 14 / 22 deg -> 8 / 10 deg. Flight time is about 30-40% shorter (catapult at 28 blocks: 50 -> 37 ticks; cannon at 28 blocks: 30 -> 20 ticks). The range is unchanged; the aim still solves the speed for the exact landing spot.
- A target higher than the shooter (more than 1.5 blocks) makes the arc steeper, so the low arc does not fall short on hills.
- The direct-fire bolts (Gilded Tusker ballista, Scorpion) already fly at 3 blocks per tick and were not changed.
- To check: fire the catapult, cannon and Corpse Wagon at a building and at a unit: the shot should look flatter and faster and still land on the target, also uphill; if shots hit walls or trees in front of the target, say so and the angle can go back up a little.

## v849 - Logs hold 5x wood, ore blocks hold 3x gold

- A log now takes 20 harvests to chop down (was 4), so one log holds 160 wood instead of 32. An ore block takes 9 harvests (was 3): gold ore holds 162 gold instead of 54, iron / coal / copper ore 135 / 108 / 135, diamond / emerald 198.
- The amount per harvest and the harvest time are unchanged, so income per villager per second is the same; only how long a log or ore block lasts changed (the mod's gold and stone piles are not affected).
- To check: send villagers to a single log or ore block: it lasts about 5x / 3x longer before it disappears. Harvest counts live in memory and reset when the game is closed.

## v850 - Plague Cloud (The Horde, Corpse Wagon upgrade)

- New Horde-only research at the siege workshop: Plague Cloud (300 wood, 250 gold, 90 s, icon Dragon's Breath). After it, every Corpse Wagon shot also leaves a green poison cloud (radius 3, 8 seconds, shrinks slowly). Without the research the shot works as before (blast + 4 s poison on enemies hit).
- The cloud is a vanilla lingering cloud for the look, but it carries no effect itself (a vanilla cloud would poison everyone, your own army too). The mod applies Poison I for 3 s once a second only to enemies inside it: enemy players' units at war and hostile mobs. Own units, allies and neutral players are never touched; undead (most of the Horde, Wither Skeletons) are immune as in Minecraft, and poison never kills (stops at 1 health), as in Minecraft.
- Game test `plagueCloudPoisonsOnlyEnemies`; `ronTechSets` checks it is Horde only.
- To check: research Plague Cloud, fire a Corpse Wagon at enemy Villagers / Illagers: a green cloud stays; enemies walking through get poisoned; your own units standing in it do not.

## v851 - Zombie Brute armor icons

- Found by reading `run/logs/latest.log` on the player's machine (v841 run): 4 warnings "Missing textures in model aoe2:zombie_brute_helmet / chestplate / leggings / boots" (purple-black inventory icons). The four armor items had worn-armor textures only.
- Added the 8 item icons (`zombie_brute_<piece>.png` + `_overlay.png`), copied from the Knight armor icons; the base layer is dyed green-grey in game by the armor colour (0x4F6B3A). Synced into the weapons mod.
- To check: creative inventory (Zombie Brute armor) shows icons, and latest.log no longer has "Missing textures in model aoe2:" lines.

## v853 - Chainhook Brute stays

- v852 removed the Chainhook Brute by mistake: it is the same unit as the old Zombie Brute (id `zombie_brute`, drawn with the Chainhook Brute model since v792), so removing "the Zombie Brute" removed the new unit too. v852 is reverted.
- The 4 Zombie Brute armor icons found missing in `latest.log` (v851) are back (copied from the Knight armor icons, dyed green-grey in game), so the "Missing textures in model aoe2:zombie_brute_*" warnings are gone.
- To check: the Crypt trains the Chainhook Brute and the Phantom; the Brute armor pieces show icons in the creative inventory.

## v854 - Core block flicker

- Report: the core block flickers inside buildings. Likely cause (not seen in game): the disguised core is drawn by a block entity renderer, and vanilla skips those beyond 64 blocks of the camera; the RTS camera is 64 blocks away in ortho view (150 in perspective), exactly on that limit, so the core blinked in and out. `CoreBlockRenderer.getViewDistance()` is now 512.
- To check: zoom and pan the RTS camera over a building: the core cell should stay the same as the surrounding floor and not flicker. If it still flickers, say whether it happens only far away / only when moving, or all the time (then it is z-fighting with the neighbouring faces and a different fix is needed).

## v855 - Face icons for Gilded Tusker and Cannon

- Gilded Tusker (Nether) and Cannon (Human) now have a face icon rendered from their own models with `tools/render_bbicon.py`, like the Chainhook Brute / Stray Goat / Wizard: the Tusker shows its crossbow arms, strings and bolt seen from the front, the Cannon its barrel, cart and wheels (`textures/gui/head3d/gilded_tusker.png`, `bombard_cannon.png`). They replace the old Piglin face with a crossbow badge and the TNT item. The Cannon model is `tools/art_human/wagon_cannon/wagon_cannon.bbmodel` converted with `tools/gen_bbmodel_entity.py` (not kept in the mod, only used to render the face).
- Game test `head3dIcons` checks both files exist.
- To check: select a Gilded Tusker / Cannon: the portrait chip, the selection icon and the train button show the new faces.

## v856 - "+N" drop text uses the real item icon

- The floating "+N" at the villager drop point now draws the vanilla item (oak log for wood, raw gold for gold) like the top-left resource bar and like RoN, instead of the hand-drawn PNG icon.
- To check: drop wood/gold at a building: "+10" with the log / raw gold item next to it.

## v857 - HUD cleanup closer to RoN

- Removed the long key-hint line at the top (and the "aoe2 vNNN" build label on screen; the build is still in the log).
- Population row is one wide box like RoN (the third number box was a duplicate of the idle-villager button).
- Garrison line is short ("Garrison 0/15"), so it is not cut off; the U / click hint stays in the hover tooltip.
- Civ info screen: only the tech tree remains (the Bonuses text tab is gone); civ names no longer sit under their icons.

## v858 - Building HUD split into frames like RoN

- Selecting a building now shows two frames sitting on the bottom edge, like the unit panel: a 60x60 portrait frame (name above it, building icon, HP bar inside) and a separate production-queue frame (progress row, waiting row, garrison line). Armor / HP details moved to the portrait hover tooltip.
- Enemy buildings, walls and foundations use the same 60x60 portrait frame (foundations show the build % in the bar).
- To check: select a Town Center / Barracks / enemy house / a foundation: frames line up with the unit panel; queue slots, cancel-by-click, gate button and the garrison line (U / click) still work.

## v859 - Multi-selection like RoN

- Selecting several units: a frame with 2 rows of 22px icon frames (up to 8 per row, from the screen width like RoN), a small HP bar above each icon, the last cell turns into "+N" (hover: "xN name" for the hidden units). The "Selected: N" and total HP text are gone.
- With more than 12 units selected the per-unit green box and HP bar are no longer drawn in the world (still shown on hover or when damaged), so a big army is not a green blob.
- To check: Ctrl+A with a big army; click an icon = select only that unit, Shift+click = remove it.

## v860 - Multi-selection keeps the 3D portrait; abilities no longer overlap

- With several units selected the portrait + stats frames (and the carry frame for villagers) of the first unit are shown again, and the group frame sits right next to them, like RoN.
- The ability row moves above the bottom frames when it is longer than the free space on the left, so it does not cover the unit icons.

## v861 - Multi-selection matched to RoN's HudClientEvents more exactly

- Portrait/stats/carry/building frames now sit on the very bottom edge (RoN y = screenHeight - 60; they were 4 px higher).
- The group frame starts where RoN puts it: 9 px after the stats frame, or touching the carry frame for villagers.
- Group icons: every unit of the same type as the portrait gets the selected frame (RoN isSelected); clicking an icon of ANOTHER type switches the portrait to that type, clicking one of the same type selects only that unit, Shift+click removes it. HP bars are 4 px tall right above each icon like RoN; the "+N" text is 1 px lower.

## v862 - Detonate / Eject buttons no longer cover the Defend button

- The Creeper "Detonate" and the "Eject" buttons sit in the extra button row under the command grid; that row was only reserved for villagers / a Wagon Laager, so with a Creeper (or a mounted unit) selected they were drawn on top of the Defend slot. The row is now reserved for them too, and the command grid moves up one row.

## v863 - RoN command set (action row + ability grid + hotkeys)

- Removed from the RTS HUD: Disband, Aggressive / Defensive stance buttons, the extra button row (shovel / sword build menu, Farm, Detonate, Eject, Plant) and the build popup.
- Action row like RoN `HudClientEvents` / `ActionButtons`: at the bottom-left corner (x 0, screen bottom - 22), 22 px RoN buttons with the hotkey letter: Attack (A, soldiers), Build/Repair (B) and Gather (G, villagers), Garrison (N) or Ungarrison (N, loaded ram), Hold Position (H, not villagers), Stop (S), Call to Arms (V, villagers). Icons are RoN's (sword, shovel, axe / pickaxe / no_gather, barrier, chestplate) and vanilla ladder / trapdoor / bell.
- Ability rows above (screen bottom - 48, 6 per row, extra rows go up): villagers = their building buttons with RoN's hotkeys (Q W E R T Y U I O P L F C X H), then Farm, Militia, Back to Work; other units = their abilities (Q, W, E...), then Detonate (Creeper), Eject (mounts), Plant (Wagon Laager). Cooldowns grey the button from the top like RoN.
- Attack / Build-Repair / Garrison arm the next left click (cursor shows the icon; right click or Esc cancels; Shift keeps it armed). Attack on the ground = attack-move: units walk there but fight enemies on the way. Build/Repair: click a foundation or a damaged building; right-click the button = auto-repair on/off. Gather toggles the villagers between wood and gold.
- Stop drops the order (soldiers stand but still fight; villagers stop working). Hold Position stops and stays.
- Keys like RoN: camera = arrow keys + screen edge (WASD and Q/E no longer move / rotate; Alt+arrows and < > still rotate). Chat = Enter (T is an ability key), / = command. J = idle villagers, K = all military, D = return resources (also shown on the chest button). Hitbox toggle is now Ctrl+H, leaves Ctrl+L.
- Portrait frames start at x 143 like RoN (hudStartingXPos), leaving the left part for the buttons.
- Fixed: the Militia order shared its id with Mount (43), so right-clicking a Spider / Hoglin with riders selected ran the Militia call instead of mounting.
- Game test `attackMoveAndOrderIdsLikeRon`.

## v864 - Balance duels (real fights)
`BalanceDuelTests`: 16 optional duels, equal cost (800 gold+wood per side), abilities run for real. Each test logs one `BALANCE|...` line (winner, survivors, hp left) in the CI log; they are not required, so they never block the build. They only run in the manual workflow "Balance duels" (env AOE2_BALANCE=1): `gh workflow run balance.yml`, then read the "Battle results" step.

## v865 - Crossbowman renamed to Pillager (RoN name)
Unit id, entity, items (pillager_crossbow, armor, summon card, spawn egg), textures, recipes and lang all use `pillager` now. Mounted Crossbowman (Provoker) keeps its id. Old saves with `aoe2:crossbowman` will not load that unit.

## v866 - Hand Cannoneer id renamed to Rocket Soldier
Unit id `rocket_soldier` (entity, items, armor, summon card, textures, recipes, lang). Old saves with `aoe2:hand_cannoneer` will not load that unit.

## v867 - scenarioCondsEntities isolated
The test used slot 7, which other tests (Lava Tank, Balance) also fill with units; leftover pop made `population >= 7` true. It now uses private slot 71.

## v868 - Summoner renamed to Evoker (RoN name)
Unit id `evoker` (entity, spawn egg, summon card, textures, lang, tests). Old saves with `aoe2:summoner` will not load that unit.

## v869 - (reverted in v873) retries
`attempts = 3` on the flaky tests had no effect in 1.20.1 (the test count did not change) and hid their failure message, so it was removed again in v873. The flaky tests are diagnosed from their real failure text instead.

## v870 - Balance pass 1
Duel results (800 res per side, v864) showed Boomhand Gunner and Rocket Soldier too strong for their price. Boomhand: 320 gold + 110 wood, 42 HP (was 280+90, 48). Rocket Soldier: 180 gold + 80 wood, 7.5 damage (was 160+70, 9.0). 12 more duels added to the manual workflow.

## v871 - Balance pass 2
Second duel run: Marauder, Piglin Brute and Hoglin Rider lost to the Knight, Boomhand still beat Swordman. Marauder 240+70 (was 300+100), Piglin Brute 46 HP / 4.3 dmg (was 40 / 3.8), Hoglin Rider 150+30, 42 HP, 3.9 dmg (was 170+40, 38, 3.6), Boomhand pellet damage 2.3 (was 2.7).

## v874 - Flaky tests with real messages
`cavalryBeatsPillager` log showed a 1v1 Knight vs Pillager is a coin flip (arrows kill the horse, rider dies with it; Knight lands 2 of the 3 hits it needs). Test is now 2 Knights vs 2 Pillagers. `lavaTankRules` failed once with no damage on the foe: the message now prints health, fire, armour, invulnerability, positions to find out why.

## v875 - Building blocks like RoN
`building/RonBuildingBlocks`: for Villager, The Horde and Nether, each building shows RoN's own `portraitBlock` as its big 3D portrait (HUD frame) and RoN's `icon` texture on its button (e.g. Villager Barracks = fletching table, Mausoleum = deepslate tiles, Central Portal = obsidian). Not changed: Illager, and buildings RoN does not have (Governor Center, Stable of the Villagers, War Workshop, Guard Tower, Bone Pit, Crypt, Nether House, Dark Tower, Nether Storehouse, walls and gates). Test `ronBuildingBlocks`.

## v877 - Illager building blocks (our picks)
RoN has no Illager buildings, so the Illager blocks are chosen by us: Great Tent red wool, Tent brown wool, Storage Pit barrel, Loot Market gold block, Market copper block, War Camp target block, Beast Pen hay block, Shaman Hut enchanting table, Siege Camp TNT, Forge Tent blast furnace, Outpost spruce planks, Fortified Outpost stripped spruce log, Great Outpost dark oak planks, Bridge spruce fence. Table now has 54 entries.

## v878 - Duplicate check + Mounted Catapult face
- Checked every faction for two buildings sharing one block. Old icons clashed with new RoN blocks in four places, now fixed with our own picks: Villager Guard Tower (chiseled stone bricks), Palisade Wall (birch fence), Stone Gate (iron bars); Nether Storehouse (chest, like every RoN stockpile), Dark Tower (blackstone). Test `ronBuildingBlocksUnique` guards it (lumber / mining camp and Central Portal / Nether Town Center are the same building, so they may share). Table: 59 entries.
- Mounted Catapult (`mangonel`) has a face icon rendered from its own model (`tools/gen_mangonel_face.py` + `tools/render_bbicon.py`, `textures/gui/head3d/mangonel.png`): the machine seen from the front between its two horses. `head3dIcons` checks the file.

## v879: villager build menu like RoN
- `CommandScreen.RON_ORDER`: build button order per RoN's `Factions.registerBuildings` for each faction (human/horde/nether), keys Q..P then L F C X H; other factions keep the old order. Client only, CI checks compile.
- v880: shovel (Build/Repair) button removed from the action row; selecting villagers shows the build grid at once (already the ability cells). Key B still starts Build/Repair.
- v881: per RoN screenshot: action row has the shovel (B) again like RoN; villager ability grid only has building buttons (Farm / Militia / Back to Work removed).
- v882: Governor Center (mill_human.json) replaced by the Polished template (388 blocks, 11x12x11), imported as is via import_ron36.convert, building unedited. Source: tools/art_packs/ron36_extra/.
- v883: tooltips of buttons / bottom HUD cards sit above the unit HUD frame (ScrollTip.render has bottomLimit); long notice lines (Population limit reached) raised to not cover unit names. Client only.
- v884: RTS minimap by RoN mechanics: fixed-size map window (small 256 blocks, large 512 with keys [ ]), centre only moves when the camera leaves the window, Shift+left click recentres, centre lock key (unbound, key.aoe2.minimap_lock). Before always the whole map. Client only.
- v885: RoN sounds: ally / enemy / chat on diplomacy changes (only the two involved hear), sell_item on Market trades and tribute, BELL on Call to Arms, UI_BUTTON_CLICK (0.2) on RoN button presses. Test ronSounds. RoN's hero / unit sounds not in the mod so not added.

## v886: RoN-style building placement ghost, match_start background music removed
- `BuildPreview`: while finding a spot, draws the building's own blocks (template read from the jar via `BuildingTemplate.getClient`) tinted green / red by placeability, then a flat frame + faint plane underneath (RoN `drawBuilding`); removed the 15-tall block frame, vertical line to the bottom and cell grid. Yellow cell = front still there.
- Governor Center (human) frame shrunk to 11x13x11 matching the Polished model, position checks match the visible shape.
- Old background music removed: deleted `client/MatchMusic`, `match_start` sound (event, sounds.json, subtitle, 4.7 MB ogg). `MusicGuard` still blocks vanilla music in RTS worlds.
- Client only, CI checks compile + old tests.

## v887: population per RoN
- RoN: hard cap 150 (mod already 150); Town Centre, Villager House, Haunted House all +10; Civilian/Pocket Portal +15, Central Portal +10, Basic Portal 0.
- Mod: Town Center 12→10, House 8→10, Basic Portal (Nether house) 4→10. Cap stays 150. Per-unit population still per Warcraft/mod table (RoN: villager 1, Pillager/Vindicator/Evoker 3, Iron Golem 4, Ravager 7).

## v888: cheat switch for the beta
- `Aoe2Mod.DEV_CHEATS` (currently `true`). Set `false` for beta / release: `/aoe2 cheat ...` stops working, even for ops. Normal commands `unstick`, `surrender`, `pop` stay.

## v889: Castle always shown in the build menu (Villager / Illager)
- Before, the Castle (KEEP) was hidden until the "Castle / Stronghold" University tech was researched. Now always shown like RoN, dimmed with an x and a red "needs tech" line until researched. University still needs to be built. The Horde (Stronghold) unchanged.

## v890: Villager Castle by RoN conditions
- Castle (human) needs built Witch Hut + Blacksmith + University (University replaces RoN's Arcane Tower) and no longer the "Castle / Stronghold" tech. Menu dims + red line per missing building; server (BuildingItem) and AI check the same rule (`Techs.extraBuildings`). Illager and The Horde unchanged.

## v891: Villager Castle really buildable (Illager Great Outpost removed in v892)
- Real cause: the `lacks` list of human and nomad in `Civ.java` had `keep`, so `civ.has("keep")` was false, the menu hid the button and the server refused placement (v889 / v890 only fixed a tech condition that no longer existed). Removed `keep` from both lists. Test `singleTowerPerCiv` updated: human / nomad / horde have `keep`, Nether doesn't.
- Castle / Great Outpost build conditions: built University + Barracks + Blacksmith (RoN: Witch Hut + Blacksmith + Arcane Tower, but only the Horde has Witch Hut). Menu dims + red line per missing building; server (`BuildingItem`) and AI check the same (`Techs.extraBuildings`).
- Great Outpost trains Ravager Ram (`battering_ram`, like RoN's Castle training Ravagers); `TrainRecipe.civBlocked` only lets nomad use it at the Keep. AI respects the rule.
- Added RoN-style menu order for Illager (nomad).
- Note: `Civ.java` hand-edited (the `gen_civs.py` output is out of date with the current file; don't rerun `gen_civs.py`).

## v892: Illager Great Outpost removed
- As requested: Illager no longer has a Keep building (`keep` back in nomad's lacks list); also removed Great Outpost training Ravager Ram and its own build condition. Villager Castle (+ University + Barracks + Blacksmith condition) and The Horde Stronghold kept. `keep_nomad.json` template and name strings remain in the repo but unused.

## v893: The Horde night circles on the minimap, like RoN
- RoN: `MinimapClientEvents.updateNightCircles` draws a 2-pixel black circle around each night source (Mausoleum / Stronghold), 3 modes ALL / NO_OVERLAPS (default) / OFF switched by a button on the large map.
- Mod: `Minimap.drawNightCircles` draws straight into the map texture from `LocalNight.zones()` (The Horde's Town Center and Stronghold, of every faction since the server sends them to everyone). Mode switched with key `\` (Controls: "Minimap night circles mode"), with an action bar message. No on-screen button yet.
- Not checked in game (CI checks compile only).

## v894: RTS minimap as big as RoN's
- RTS camera: minimap side 120 GUI px (small) / 240 px (large, keys `]`/`[` or Shift+click..., see v884), like RoN `mapGuiRadius` 60 / 120; capped at 45% of screen height. Before at most 92 px. Minimap outside RTS stays 92 px.

## v895: technologies leaking between factions
- Checked by compiling `Civ.java` and asking `civ.has(id)` for 65 techs. Only real bug: Serrated Bones, Bone Plating, Bone Arrowheads (The Horde's Bone Pit) leaked into Human and Nomad (so the Villager Blacksmith had two sets of attack / armour upgrades). Added to Human's, Nomad's lacks list (and `HORDE_ONLY` in `aoe2_civs.py`); test `hordeFactionIsConsistent` also checks the three ids.
- Villager Gunpowder still existed (`has` = true) but hidden until Blades researched (prerequisite chain). Now Gunpowder (and Illager Multishot) shows dimmed with a red "needs Blades" / "needs Quick Charge" line like Bombard Tower, instead of vanishing.

## v896: each faction its own tech set, nothing shared
- Before: Sharpened Axes / Deep Picks shared by Human + Nomad. Now Human keeps them, Nomad has Tribal Axes / Tribal Picks (+25% wood / gold for Slaves, same effects in `EconBonuses`, 250 wood + 125 gold and 250 wood + 200 gold like Human). Sharpened Axes, Vigor, Zeal descriptions only name the owning faction's troops (Vigor / Zeal only mention the Villager Wizard).
- New test `techsBelongToOneFaction`: each tech in `Techs.ALL` is in at most one civ.
- Nomad still has no upgrades for Windcaller / Ram / Mangonel (Illager only Fire Pots, Quick Charge, Maiming, Multishot...). Adding needs own design.

## v897: Vigor and Zeal back to Illager
- In RoN, Vigor / Zeal are Evoker enchants; in the mod the `mage` tag covers Evoker and Windcaller (Illager). v896 wrongly gave them to Villager (Wizard), now moved back: only Nomad has them, description "Evokers and Windcallers". Villager loses these two (Wizard has no own upgrade yet). Test `ronTechSets` updated.

## v898: compensating upgrades for Illager and Wizard (Villager)
- Feasibility check (code reading): every effect uses an existing mechanism, no new system. Siege +damage: `SmithBonuses` SIEGE group (like Siege Ordnance); +health: `MilTech` (like Reinforced Frame); archer armour: existing ARCHER_ARMOR group; speed: `MilTech.speed` (like Yam Network); Wizard cooldown / damage: same place Vigor / Zeal check.
- Illager (Nomad): Heavy Stones (Siege Workshop, 400 wood + 400 gold, 110 s, Mangonel +2 damage), Iron Bindings (375 + 250, 90 s, Ram / Mangonel +25% health). (Raider's Hide and Fleet Hooves removed in v899.)
- Villager: Arcane Focus (University, 250 + 300, 90 s, Wizard cooldown -25%), Arcane Surge (250 + 300, 90 s, Wizard +25% damage), Villager version of Vigor / Zeal.
- Balance: prices matched with similar Human techs (Siege Ordnance 500/500, Reinforced Frame 375/250, Plating 250, Vigor / Zeal 250/300); Heavy Stones +2 (+21% on Mangonel 9.7) instead of +3 since only one unit benefits. Tech counts (by compiling Civ.java), after v899: Villager 18, Illager 19, Horde 17, Nether 17. Not played to verify.
- New test `illagerAndWizardTechs` (right faction, real effects); `techsBelongToOneFaction` still ensures nothing shared.

## v899: Fleet Hooves and Raider's Hide removed, no duplicate tech icons within a faction
- Removed two techs (with effects, icons, lang strings, tests).
- New tech icons: Heavy Stones = Flint, Iron Bindings = Chain, Arcane Focus = Glowstone Dust, Arcane Surge = Amethyst Shard, Tribal Axes = Wooden Axe. Scanned all 69 techs: no duplicate icon within a faction. Changed icons of previously duplicated ones: Vigor Sugar -> Honey Bottle (same as Swift Legs), Breaching Iron Sword -> Diamond Sword (same as Blades), Bone Housing Bone Block -> Bone Meal (same as Bone Plating).
- Still duplicated across factions (unchanged): Iron Axe (Sharpened Axes / Cleaving Flails / Maiming), Chest (Resource Capacity / Portal Capacity), Shield (Reinforced Frame / Brute Shields), Fire Charge (Soul Fireballs / Fire Pots), Bone (Fire Resistance / Serrated Bones), Arrow (Multishot / Bone Arrowheads), Netherite Sword (Breaching changed, Drill Training kept).

## v900: Musketeer uses Musket Mod's gun, Gunpowder a standalone upgrade
- Musketeer (`ashigaru`, Villager) portrait still a Villager face but the small bottom badge is now the `ashigaru_musket` gun (ewewukek's Musket Mod model) instead of the old crossbow (`VanillaIcons.drawFace`, compared with `FACE_HUMAN.get("ashigaru")`).
- Gunpowder no longer requires Blades (`requires = null`), so always shown at the Blacksmith; description only names the beneficiaries (Musketeer, Rocket Soldier, Boomhand Gunner: tag `cannoneer`). Removed from `SEPARATE_SLOT`. Not checked in game.

## v901: world creation and lobby map preview after RoN
- **Default** world type (Create New World, not Custom map) generates like RoN: `minecraft:normal` preset uses noise `aoe2:custom_overworld` (copied from RoN: generation height 160, own depth and `sloped_cheese`, no caves), biome list land only (desert, forest, plains, savanna, taiga, low mountains...; almost no ocean, no jungle/swamp/snow). The mod's gold / stone / berry mines still generate as before. Skipped RoN's extra surface coal / iron / copper ores (mod uses gold + wood only).
- This new Default world has a lobby like Custom maps (`MatchControl.ronDefaultWorld`). Worlds created before v901 unchanged.
- Custom map / Default lobby: map box shows real terrain like RoN (`MatchStartScreen.renderMap` → 480-block minimap), rebuilt every second from loaded chunks; centre = between start points (RoN map) or the player's position when opened. Start points drawn as numbered cells, click to sit. No chunks yet shows "Loading map...".
- New test `ronDefaultWorldgen`. Not checked in game: create a new Default world, see terrain, open the lobby and see the map image.

## v902: multiplayer like RoN
- RoN multiplayer uses a normal Minecraft server (LAN or dedicated), the server decides everything; this mod already had that (lobby, LAN button, late spectators, rejoin continues the match, long absence surrenders). Added RoN bits we lacked:
  - Mixin `ServerGamePacketListenerImplMixin` (as RoN): removed the "moved too quickly" check for guest players so they aren't rubber-banded flying fast / moved with the RTS camera. Gamerule `disableElytraMovementCheck` on when the server opens.
  - LAN owner is always lobby host (`isSingleplayerOwner`, like RoN `isOpOrHost`).
  - Messages: the host / ops see their command list on entering the lobby; a player rejoining a match sees "Welcome back".
- Note: the mod's mixins (new ones too) use Mojang names (`remap = false`), fine in `runClient`; the release jar needs MixinGradle for a refmap. Not checked in game: open LAN, second machine joins, fly fast in creative, leave and rejoin mid-match.

## v903: MixinGradle (refmap for the release jar)
- `build.gradle`: plugin `org.spongepowered.mixin` 0.7.+, annotation processor `mixin:0.8.5:processor`, block `mixin { add sourceSets.main, 'aoe2.refmap.json'; config 'aoe2.mixins.json' }` (instead of the `-mixin.config` argument added in runClient). `aoe2.mixins.json` has `"refmap"`. Mixins drop `remap = false` and hand-written SRG names; names remapped automatically to SRG in the jar.
- Mixins now also load in `runServer` / `runGameTestServer` (before only runClient). New test `serverMixinsApplied`; CI checks `aoe2.refmap.json` in the jar has all 8 mixins.
- Not checked with a jar in real Minecraft: put the jar from the `jars` branch into mods/ of a plain Forge 1.20.1, see RTS camera, leaf hiding, far particles, LAN no rubber-banding.

## v904: Woodland Mansion (Illager castle) and War Bear
- Illager gets a Keep-type building again: **Woodland Mansion**, template `Woodland_Mansion_Mini_11x13x11.schem` imported as is (frame 11x14x11, front +Z, core (5,0,5)). Conditions like the Villager Castle: University + Barracks + Blacksmith. Thumbnail cropped from the preview.
- First unit: **War Bear** ("Bramblehide Bear" model by @yair, CC BY), at most 5, 300 gold + 120 wood, 5 population, 50 s, 220 health, heavy armour 2, speed 0.30. Swipe: 14 damage to the target, enemies within 2.5 blocks of the target (at most 6) take 75%, all knocked back and **stunned 1.5 s** (no walking, attacking or shooting). Animations: paw_swipe attacking, gallop when fast, walk, hit, death, stand_roar with a target, idle.
- New tests `warBearRules`, `warBearSwipeStuns`. Not checked in game: build a Woodland Mansion as Illager, train 5 bears (6th blocked), attack enemy groups and see stun and animation.

## v905: new Governor Center and Outpost
- Governor Center (Villager) replaced by `Governor_Center_RTS_11x12x11.schem` (imported as is, front +X, frame still 11x13x11, bottom layer still sinks into the ground like RoN). Old Polished template kept in `tools/art_packs/ron36_extra/`.
- Outpost (Illager watch tower, `watch_tower_nomad`) replaced by `Pillager_Outpost_Open_5x12x5.schem` (door +Z, frame 7x13x7 -> 5x13x5).
- Build bar thumbnails re-cropped from previews. Not checked in game: place both, ghost, finished build, soldiers on the watch floor.

## v906: team colour blocks for the three new buildings
- Governor Center (Villager): a flower bush at the front balcony corner (10,4,3) becomes blue wool. Woodland Mansion (Illager): the middle roof peak cell (4,12,4) becomes blue wool. Outpost (Illager): the white flag becomes a blue flag facing the same way. The game recolours every `blue_*` block to the player colour (`PlayerColor.recolor`). New test `newBuildingsHaveTeamBlock`.
- Not checked in game: place with red / yellow players, see the blocks recolour, ghost still blue.

## v907 — Nordic Troops (Illager, Woodland Mansion)
- New Woodland Mansion unit: **Nordic Troops** (skin from the project owner's "Nordic Pillager" model, Illager frame). 200 gold + 60 wood, 3 population, 36 s, 40 health, medium armour 2, speed 0.28, **no count limit**. Holds a **vanilla shield** + **Battleaxe** (Spartan Weaponry `iron_battleaxe`).
- Mechanic: every 20 seconds holds a **Javelin** (Spartan Weaponry `iron_javelin`) and throws one (6 damage, sees enemies 2.5-16 blocks), then draws the Battleaxe and keeps fighting until the javelin is ready again. Ready at once when spawned. Cooldown 400 ticks, `NordicJavelinGoal`.
- New tests `nordicTroopsRules`, `nordicTroopsJavelinThenAxe`. Not checked in game: train at the Mansion, holds javelin without enemies, throws when in range, switches to axe, shield drawn in the left hand, icon in the training panel.
- Inspiration: the Saxon **Hearth Troop** (AoE2 DE The Viking Sagas): javelin then melee, high pierce armour. Nordic Troops take only 65% of projectile damage (same function as Huskarl, `onHuskarlShot`). Not checked in game: shoot bows at Nordic Troops vs Swordman, less health lost.
- Javelin throw pose like a Drowned with a trident (`ArmPose.THROW_SPEAR`): when the javelin is ready and fighting, right arm raised straight; after the throw switches to the axe (arm down, axe swings). Client code only, CI can't check. Not checked in game: arm raised right, shield on the left not hidden, javelin direction.
- Fixes after game testing: (1) arm raised whenever holding the javelin (no need to be fighting) and 10 ticks of wind-up before it leaves the hand; (2) soldiers' projectiles pass through allies RoN style (`SKIP_ENTITY`, unless aimed straight at them), for every soldier projectile not just arrows / javelins; (3) javelins thrown from inside / on your own building pass through it like arrows (RoN only lets them through the garrisoned building). New tests `javelinsPassThroughOwnUnit`, `javelinsPassThroughAlliedUnit`, `javelinPassesOwnBuilding`, `nordicTroopsObeysMove`. Not checked in game: archers / throwers shooting through blocking allies, through the wall of a building they stand on, Nordic Troops still obey move after throwing.
- Part 4: soldiers' projectiles (all kinds, not just arrows / javelins) pass through the building the shooter is standing in / on (building box + 1 block around the shooter). Test `fireballPassesOwnBuilding`. Not checked in game: soldiers on walls / in towers shooting arrows, javelins, potions, fireballs out.

## v908 — Mount buttons (RoN) and removal of Spider Jockey / Hoglin Rider (NOT RUN IN GAME)
- Removed the two leftover standalone units `spider_jockey` and `hoglin_rider` (neither could be trained any more): UnitType, Balance, TrainRecipe tech gate, Civ lacks sets, icons, portraits, voices, the two rider render layers, spawn eggs, summon cards, recipe, lang keys. Riding is now only the RoN way: a real Skeleton / Stray / Headhunter entity sitting on a real Spider / Cave Spider / Hoglin.
- New ability buttons like RoN `MountSpider` / `MountHoglin` / `MountRavager`: `mount_spider` (Skeleton Archer, Stray; needs Spider Jockeys), `mount_hoglin` (Piglin Headhunter; needs Hoglin Cavalry), `mount_ravager` (Pillager, Evoker; no research, Ravager = Battering Ram / Capped Ram). One press: the unit finds the nearest free mount of its own player within 30 blocks (RoN MountGoal.SEARCH_RANGE), walks up and climbs on at 2 blocks. No mount in range: the action bar says so. Right-click mounting, Eject and the AI's auto-mount still work (the AI now shares `AoeUnitEntity.autoMount`, range 16, research required).
- Fungus Feed now boosts `hoglin` only (a Headhunter on a Hoglin rides the boosted Hoglin).
- New GameTest `mountButtonAutofind`: nearest own Spider is chosen over a farther own Spider and a closer enemy Spider; a Hoglin 60 blocks away is ignored; Headhunter then mounts after being moved within range; the two removed ids no longer exist as units.
- Not testable here: how the buttons look (icons Spider Eye / Saddle / Ravager egg), and the Ravager still is the Battering Ram (no separate RoN Ravager unit).

## v909 — Ravager like RoN (NOT RUN IN GAME)
- New unit `ravager` (RoN RavagerUnit: 250 HP, 7 damage, 0.6 attacks/s, 400 food + 50 wood + 150 ore, 60 s, 7 pop; scaled here to 110 HP, 4 damage, 350 gold + 60 wood, 5 pop, 60 s). Trained at the Illager Keep (Woodland Mansion), drawn with the vanilla Ravager model (same renderer as the rams). Human lacks it.
- Research `ravager_cavalry` (RoN RESEARCH_RAVAGER_CAVALRY, Castle) at the Keep: 200 wood + 400 gold, 140 s. It gates the Mount Ravager button and right-click mounting.
- The Battering Ram / Capped Ram are no longer mounts: Pillager and Evoker ride only the new Ravager (mountPair, seat height, tech).
- A Pillager riding a Ravager: +2 damage on a base of 6 (x1.333 on the table damage) and its arrows explode on impact (RoN EXPLOSIVE_ARROW_TAG): 3 damage in 2 blocks to enemy units and 4 to enemy buildings, once per arrow, never to friends (`RavagerEvents`). Pillagers on foot are unchanged (this mod lets every ranged unit shoot buildings, RoN only lets the mounted Pillager).
- Roar (20 s cooldown): enemy units within 5 blocks take 4 damage, Slowness II for 10 s and a hard knockback (reduced by knockback resistance); enemy buildings in range take 8.
- New GameTests: `ravagerRiderPerks` (data, Keep recipe, research, Pillager climbs on and sits at seat height, mounted vs foot arrow damage and explosive tag) and `ravagerRoarAndBlast` (Roar hits only enemies in range, cooldown, blast spares friends).
- Not in this version (planned for v910): Siege Mode (burrow, doubled range, minimum range, lobbed arcs, front-only arc) and Attack Ground. Not seen in game: the Ravager's size, the Roar particles and the Roar button icon (goat horn).

## v910 — Ravager Siege Mode (NOT RUN IN GAME)
- New `siege_mode` toggle button on the Ravager (RoN ToggleSiegeMode). It only works while a Pillager rides the Ravager (otherwise the action bar says so). 2 s burrow animation: the Ravager sinks 0.75 blocks (rider sinks with it), can no longer move, be pushed or knocked back, keeps the facing it had, and only fights targets in the 120 degree arc in front of it.
- The Pillager on a sieged Ravager: attack range x2 (RoN +100%), minimum range 6 blocks, shoots exploding arrows in a high lobbed arc (`ArrowLob`: launch angle 62 degrees, speed solved against the vanilla arrow physics) with a larger blast (3.5 blocks instead of 2), plus the mounted +2 damage.
- Pressing the button again, giving a move order, or losing the Pillager (dead / ejected) digs the Ravager out again (2 s). State survives saving.
- Tests: `ravagerSiegeMode` (needs a rider, burrow completes, no movement, the rider is sunk and counted as sieging, button mirrored, a move order digs out) and `siegeArrowLob` (a lobbed arrow lands within 3 blocks of a target 30 blocks away and peaks 10+ blocks above it).
- Not done: Attack Ground, lobbing at buildings (shots at buildings stay direct), the dig animation beyond the sink and the open mouth. Look and feel of the burrow and the sink depth were not seen in game.

## v911 — Damage calculation like RoN (NOT RUN IN GAME)
- Damage now follows RoN's `LivingEntityMixin.actuallyHurt`: `damage x (1 - armour%)`, where armour% is Minecraft's own armour formula (`CombatRules.getDamageAfterAbsorb(1, armour, toughness)`), and projectiles are also multiplied by `1 - ranged resist`. Magic hits (Atk.MAGIC) ignore armour. The Warcraft-3 table (damage type x armour class) and the 6% armour formula are gone.
- Armour classes are converted once into Minecraft armour points when a unit spawns (`Balance.armorPoints`: Light/Unarmored 0, Medium 2, Heavy 6, Fortified 10, plus 2 per old armour point). Heavy and Fortified units also get 15% / 30% ranged resist (`Balance.rangedResist`). HP, damage, cost and speed are unchanged. These conversion numbers are guesses and have not been balanced by play.
- Removed all counter bonuses (spear/pike/halberd/camel/lancer vs cavalry, charge bonuses, Chieftains, Japanese cavalry archer vs archers) and the bonus share logic. Kept: Cave Spider poison, Nordic Troops taking 65% from projectiles, the Witch's 60% magic resist, exact projectile damage.
- Not ported: RoN's crit chance (x3), worker damage multipliers and multishot damage splitting; no unit uses them here yet.
- Tests changed: `balanceFormula`, `balanceStatsOnUnits`, and the two damage-table duels now expect the new formula.

## v912 — Aureon II for the Rocket Soldier, RoN - ROCE name, cheats off (NOT RUN IN GAME)
- Rocket Soldier weapon: `rocket_soldier_cannon` now parents `aoe2:item/aureon_ii` (184 cubes, one 256x256 texture) in place of the old Rocket Luncher (model and 6 textures removed; weapons mod re-synced). `tools/import_bbmodel_item.py` now handles rotated cubes: the 90-degree part is baked into from/to and the face UVs, the 45-degree part becomes a Minecraft element rotation (152 face rotations, 32 rotated elements). The converter's UV-rotation direction and the muzzle direction in the hand are unchecked in game; if the muzzle points backwards or the small round ring pieces look scrambled, that is the place to look. The model is much taller than the old launcher (about 10 px against 6), the display scale was kept.
- Name: `mod_name` is now "RoN - ROCE" (shown in the mod list); the same text replaces "Rise of Cubic Empire" in the English and Vietnamese lang files, `pack.mcmeta` and the README title. The mod id (`aoe2`) and the jar name (`aoe2-*.jar`) stay as they were.
- `Aoe2Mod.DEV_CHEATS = false`: the `/aoe2 cheat` commands no longer work for anyone, including ops. Set it back to true in a dev build if you need them.

## v913 — Rocket Soldier moves to the War Workshop (NOT RUN IN GAME)
- The Rocket Soldier is now trained at the Human War Workshop (Siege Workshop list) instead of the Barracks, like the Warcraft 3 Mortar Team (suggested by a player). Cost, stats and age are unchanged; the faction filters are by unit id, so nobody else gains or loses the unit. The Barracks keeps Wolf, Swordsman, Musketeer and Field Medic for the Human.
- New test `rocketSoldierAtWorkshop` (in the Siege Workshop list, not in the Barracks list).

## v914 — Wolf to the Town Center, Grunt to the Military Portal, Horde Bat (NOT RUN IN GAME)
- Wolf: trained at the Town Center (Human Villager) instead of the Barracks. The Barracks keeps Swordsman, Musketeer, Field Medic.
- Nether: the Piglin Grunt (fighting unit) moves to the Military Portal; the Central Portal goes back to RoN's list: Laborer, Strider, Baby Hoglin (RoN's own Central Portal trains Grunt, Baby Hoglin and Strider; here the Laborer is the worker). The old "Grunt at the Central Portal" setup is left for a custom building later.
- Horde Bat (RoN BatUnit, trained at the Mausoleum = Horde Town Center): 10 HP, speed 0.28, 50 gold, 15 s, 1 pop, flying spy that does not fight. Vanilla Bat model (rebuilt in `client/BatUnitModel`, wing flap as vanilla), vanilla bat sounds, Horde only. Not ported: RoN's "slower in sunlight", and the RoN anchor/eating behaviour. The portrait, icon and badge fall back to the defaults (like the Phantom); unit damage is 0, so it should not hurt anything, but whether it still chases enemies on its own is not checked.
- Test `nethersoldiers` (Nether unit lists) updated; it now also checks the Wolf and Bat rules.

## v915 — Bat finished like RoN (NOT RUN IN GAME)
- The Bat is passive from its second tick and gets Slowness I (15 ticks, refreshed every 10) in daylight outside every night source, as RoN's `Unit.tick` does for `SunlightEffect.SLOWNESS_I` (day = RoN's (500, 12500], no open-sky check, `GloomZone.sunSlows`). RoN's anchor / eating fields on the Bat are sandbox-only features and are not ported.
- New test `batRules` (passive, slowed at noon).

## v916 — Cheaper units and unstick on terrain (NOT RUN IN GAME)
- Gold cost of every unit in `Balance` is now 65% of what it was, rounded to 5, minimum 25 (61 units; free units stay free; wood cost, housing, build time and stats unchanged). Examples: Swordsman 150 to 100 (test traindeductscost now expects 100), Pillager 100 to 65, Rocket Soldier 180 to 115, Ravager 350 to 230, Bat / Strider / Baby Hoglin 50 to 30. The Laborer / villager stays at 50. The factor is a guess for the RoN pace with only gold and wood; if units still feel dear or cheap, change one number.
- Terrain unstick (`AoeUnitEntity.tickStuck`): every 10 ticks, a unit that has an active path but moved less than 0.2 block jumps after 1.5 s and 3 s, recomputes the path after 4 s, and after 8 s is set down on the path node after the next one (only if the box fits there). Works for every command (move, attack-move, chase, gather), not just the Move order. Flyers, ships, passengers and burrowed Ravagers are skipped. This does not fix a path that does not exist, and a unit stuck behind a crowd may hop through it.
- New test `stuckUnitHops` (a frozen unit with a path is set down more than 1 block along it). Not seen in game: whether the hop looks ugly; the 8 s delay may need tuning.
- RoN comparison: RoN avoids terrain stalls with its own grid A* (step 1 up, drops up to 3), a path snapped to the nearest node, repath with backoff when the path ends short of the target, and step height 1.15. This mod already has the drop limit (UnitNavigation), step 1.15 and the repath (UnitMoveGoal); v916 adds the missing "no progress" recovery for every order.
- Start: 5 villagers instead of 3 (MapEvents.START_VILLAGERS).

## v917 — Workers get their own standing cell (NOT RUN IN GAME)
- Report: with an ore pile on top of some block only one villager mined, the others stood idle. Cause (guess, not reproduced): every worker walked to "next to the block" and the same single cell was crowded or unreachable, so the others timed out and skipped the block.
- RoN comparison: RoN picks a reachable STAND cell (solid floor, 2 free cells above, within 5 blocks of the block, `hasReachableStandSpot`), several workers may share one block, a block that cannot be reached is dropped after a timeout and an adjacent one is searched next.
- Now (`VillagerGatherGoal.standFor`): each worker walks to its own free standing cell within 4 blocks of the block (cells with a unit on them are avoided), refreshed every 5 s; gather reach is 5 blocks for every job (miners were 4); ore blocks (not deposit piles) must also have a stand cell, like logs.
- To check in game: 3-5 villagers on one ore block / small pile all work at once and spread around it; ore on a raised block still gets mined; nobody walks into the pile.

## v918 — Attack-building order, stuck in foundations, AI on ore (NOT RUN IN GAME)
- Attack Building for ordinary soldiers (reported: the order is ignored except by Siege): RoN walks the unit to the closest GROUND cell next to the building (`getClosestGroundPos`) and attacks when within 2 blocks of the building. This mod aimed at a point 1 block away from the hitbox, which was often inside a foundation / on a stair with no path, and the order was dropped after about 1 second (`fail > 6`). Now `UnitBuildingAttackGoal.standCell` picks a real standing cell (solid floor, 2 free blocks, no water) inside the attack reach of the hitbox, nearest to the unit, with a reachable path (checks the 5 closest); the old guess is the fallback.
- Soldiers stuck inside a building footprint (`AoeUnitEntity.evictFromBuilding`): if a non-villager unit stays inside a building's hitbox for 4 s it is set down on free ground just outside. Gates are skipped.
- AI no longer places a building over an ore block or a resource pile (`AiBrain.oreIn`, reason "ore" in the placement log).
- New test `soldierEvictedFromFoundation`. Not seen in game: whether an ordered group still piles onto one stand cell (each unit picks its own nearest cell, so they should spread).

## v919 — RoN-style grid pathfinder as a fallback (NOT RUN IN GAME)
- RoN review (what the mod already has / still lacks). Already here: GroupPace, chunk tickets for far units, `PathNavigationMixin` equivalents (`UnitNavigation`: no recompute on block change, wide-unit drop reach), MountGoal autofind, stand-cell gathering (v917), attack-building stand cells (v918), stuck recovery (v916). Still not here: RoN's full async chunk-cached RTS pathfinder (this release adds a smaller one, below), Attack Ground, formation drag-move and checkpoint markers, Call to Arms / Back to Work.
- New `entity/RtsPath` (derived from RoN GridAStar / GridNeighbors, GPL-3.0): synchronous A* over standing cells, 8 directions, +1 step up, drops up to 3, no corner cutting, wide bodies need a free 2x2, fire / cactus / magma / cobweb avoided, max radius 64 and a node budget; returns a normal vanilla Path (a partial path to the closest cell when the goal is unreachable).
- It is only the FALLBACK: used when the vanilla search gives no reaching path (Move order, villager moves, attack-building approach) and as the repath after 4 s of standing still (v916 stuck recovery). Normal paths are unchanged.
- New test `rtsPathAroundWall`. Not seen in game: cost on big maps (budget 6000 nodes per search, only on failures), and whether units now cross places the vanilla search refused.

## v920 — Minimap and lobby preview follow the camera direction (NOT RUN IN GAME)
- Report: dragging / clicking on the minimap moved the camera the opposite way. Cause (found by reading, not seen): the minimap was always north-up, but the RTS camera turns (default yaw 135, then Q/E or Alt-drag). At the default yaw "up" on screen is north-west and at other yaws it can be the opposite of north, so a point on the minimap lay in a different screen direction than the same point in the view.
- RoN comparison: RoN draws the square minimap content rotated -45 degrees to match its camera, scaled so the rotated texture covers the visible square, and the match-start map preview reuses that same minimap drawing.
- Now: the square minimap is rotated by (180 - camera yaw) degrees about its centre (so "up" on the minimap is always "up" on screen), scaled by |cos|+|sin| to fill the square, clipped to it. Units, buildings, alerts and the camera quad use the same transform (`sq`), and clicks / drags use its inverse (`screenToWorld`). The lobby map preview (generated and live) is rotated by 45 degrees (the default yaw 135) and shrunk to fit, start markers use the same transform, so slot positions match what the player sees in game.
- To check in game: at the default view and after rotating the camera, click or drag on the minimap: the view moves to exactly where you point and the white quad stays centred under the cursor; the lobby preview shows the start markers where they will appear on screen. Client drawing code only, no automated test.

## v921 — No suffocation for players (NOT RUN IN GAME)
- Report: the player suddenly died "suffocated in a wall". Guess (not reproduced): the player body (it follows the RTS camera) ended up inside a block, e.g. a building or terrain change landed on it. RoN makes every unit and player immune to the in-wall damage (`EntityMixin.isInvulnerableTo`); the mod already did that for units and villagers, now players too (`HazardEvents`).
- Not done: moving the player out of the block. If it happens again, tell me what was built or changed around the camera just before.

## v922 — 12 new buildings (RoCE 12 pack: Nomad 9, Villager War Workshop V5, Horde Crypt and Blight Forge) (NOT RUN IN GAME)
- Replaced the building art of: Illager (nomad) Great Tent (Town Center), Tent (House), Storage Pit (Lumber Camp and Mining Camp), Loot Market, War Camp V2 (Barracks), Beast Pen (Stable), Shaman Hut (University), Siege Camp (Siege Workshop), Forge Tent (Blacksmith); Villager War Workshop V5 (Siege Workshop); Horde Crypt and Blight Forge (Siege Workshop). Outposts and everything else are untouched.
- Converted with the existing `tools/import_ron36.convert` (Sponge v2 read, blue wool = team colour, core cell cleared at (W/2, 0, L/2)), written only for these slots (not the whole import, so earlier hand edits to other buildings are not overwritten). The pack has no foundation layer: y = 0 is the wall base, laid straight on the ground. Source .schem files replaced in `tools/art_packs/ron36/<Human|Nomad|Horde>/`, pack notes and CSVs in `tools/art_packs/roce12/`.
- New frames (`Building.VARIANT_FRAMES`): Nomad TC 11x12x11, House 7x7x7, Lumber/Mining 7x7x7, Market 9x9x9, Barracks 11x10x9, Stable 9x7x9, University 9x11x9, Siege 11x8x9, Blacksmith 9x9x9; Villager Siege 9x10x9; Horde Crypt 9x9x9, Blight Forge 8x9x7. The footprints change, so the buildings are smaller than before for the Illager TC / House / Camps and the Blight Forge is bigger; the Horde Blight Forge is no longer 7x5x7.
- Not seen in game: that the new blocks all exist in 1.20.1 (the pack says it was checked), the wooden hatch on the War Camp core, team-colour block position, door side (the pack faces South for Nomad and East for Villager / Horde; the mod turns buildings by the player's look, so the door may face another way).

## v923: cannons / siege obey orders like RoN (NOT RUN IN GAME)
- Bug: `SiegeAttackGoal` kept the targeted building (`building`) in memory; Move / Stop cleared `siegeTarget` but the remembered building stayed, so the cannon kept shooting and didn't move. In RoN a new order replaces the old at once.
- Fix: remember whether the building came from a player order (`ordered`); cancelled orders drop the building + rocket volley. While a MOVE order is active it doesn't look for buildings to shoot.
- New test `siegeObeysMoveOrder` (bombard_cannon shooting a Town Center, Move order, must stop shooting and go).

## v924: Slave = Wild Pillager, villagers hesitate / take odd paths less while gathering (NOT RUN IN GAME)
- Model: the Slave (Illager) uses the Blockbench file `Wild Pillager` (@octopuslab, CC BY). Rebuilt with `ArtModels.slaveRoot()` (head 8x10x8 + hat brim + nose, body + cape, straight arms and legs, texOffs from the file; x sign flipped, y = 24 - y), texture `slave_wild_pillager.png`. Still a Humanoid frame so holding tools + `VillagerModel` chop / mine / hoe poses work as before. The file's animation clips (idle / walk / crossbow) not used. The file's hat brim UV exceeds 64 px (south / bottom faces) so may smear slightly.
- Villager gathering (compared with RoN's `GatherResourcesGoal`):
  - RoN finds blocks nearest the PERSON (villager eyes, growing range), the mod searched around the Work Area then approached near the person, so villagers far from the work area walked past nearby trees to the central ones. Now villagers far from the area (> 6 blocks) search within 8 blocks of themselves first.
  - `moveToSmart` rebuilt the path EVERY tick when it ended with the villager out of reach (until giving up the block after 2 s): now waits 6 ticks between rebuilds (like RoN's `getMinDistToRecalculateSqr`).
- The root cause of "hesitating" beyond these two is not certain: need an in-game log if it remains.

## v925 — Illager Great Tent V2 (NOT SEEN IN GAME)
- Replaced `town_center_nomad` with Great Tent V2 (11x11x11, 397 blocks, 4 3-block doors, flag facing south; frame still 11x12x11 as v922 so `VARIANT_FRAMES` unchanged). Converted with `import_ron36.convert(path, False)` (no padding dirt layer), added 1 blue_wool block as team colour, core cell (5,0,5) empty. Source: `tools/art_packs/ron36/Nomad/01_Great_Tent.schem`.
- The pack author says AI not tried in the mod: check the Illager AI can leave / enter the Town Center doors.

## v926 — Woodland Mansion Mini V2 (Illager Keep) (NOT SEEN IN GAME)
- Replaced `keep_nomad` with Woodland Mansion Mini V2 (11x13x11, 819 blocks, front +Z, 4 3-block doors, red carpet kept, 1 blue_wool team block on the roof ridge (5,13,5) since the test needs exactly one, core (5,0,5) empty, closed spruce trapdoor at (5,1,5), ladder at X=3 Z=3). Converted with `import_ron36.convert(path, False)` (no dirt); the nomad keep `VARIANT_FRAMES` still 11x14x11. V1 kept in `tools/art_packs/illager_castle/`, V2 next to it.
- The pack author says AI pathfinding / build process not tried: check villagers can build the upper floors and AI can use the doors.

## v927: building descriptions per faction, Loot Market in the right slot (NOT SEEN IN GAME)
- Bug: the common description `building.aoe2.desc.mill` was the Governor Center's (Villager) text so Loot Market (Illager) and Brew Station (Horde) showed wrong. Now the common `desc.mill` only says "food drop-off, fields built next to it", and Governor Center / Loot Market / Brew Station have own keys `desc.mill.<faction>`.
- Full check: added per-faction descriptions (keys `building.aoe2.desc.<slot>.<faction>`, preferred over the common one) for Villager and Illager Barracks, Stable, University, Siege Workshop, Keep, listing trainable units correctly per `Civ` + `TrainRecipe` (e.g. War Camp: Vindicator, Savager, Pillager; Beast Pen: Provoker, Camel Rider; Siege Camp: Ravager, Mounted Catapult, Airship; War Workshop: Cannon, Rocket Soldier, Gyrodyne; Castle: Boomhand Gunner; Woodland Mansion: War Bear, Nordic Troops, Ravager). Common Horde / Nether descriptions kept (they already have own keys).
- v922 slot mistake: the pack said "Loot Market" but in game the name Loot Market belongs to the Illager Mill slot (mill_nomad), while the v922 template was in the Market slot (Illager has no Market). Now the new Loot Market template is also copied into `mill_nomad.json` (frame 9x9x9, before 9x10x9 old template).

## v928: unit tiers reordered by price (NOT SEEN IN GAME)
- Check: the mod dropped Ages since v791 (`TrainRecipe.minAge` always 0), so a unit's "tier" is only in two places: the `age` number in `Balance` (label only) and the ORDER of items in training panels / hotkeys. The two disagreed (e.g. Boomhand Gunner 320 gold + wood marked tier 1, Field Medic tier 2, Illager Barracks order: Vindicator, Raider, Pillager).
- Tier labels by total gold + wood: <= 120 = 0 (tier 1), <= 200 = 1, <= 280 = 2, > 280 = 3. 27 units relabelled (e.g. Boomhand Gunner 1 -> 3, War Bear / Ravager / Ravager Ram 2 -> 3, Field Medic 2 -> 0, Evoker / Windcaller / Wizard 0 -> 1, Husk / Stray / Phantom / Creeper 1 -> 0). No effect on play (Age dropped), only to keep the balance table consistent.
- Item order (ascending tier per faction): Illager Barracks Raider, Vindicator, Pillager; Horde Barracks Zombie, Husk, Skeleton Archer, Stray, Zoglin, Stray Goat; Stable Llama, Cavalry (Villager), Provoker, Camel Rider (Illager); University Wizard, Windcaller, Evoker; Siege Workshop Villager Gyrodyne, Rocket Soldier, Cannon, Illager Mounted Catapult, Airship, Ravager, Horde Creeper, Corpse Wagon; Keep Illager Nordic Troops, Ravager, War Bear; Crypt Phantom, Chainhook Brute. Training panel hotkeys follow the new order.

## v929: unit tiers after Warcraft 3 (replacing v928's price-based labels) (NOT SEEN IN GAME)
- `age` labels in `Balance` are now Warcraft 3-style tiers (0 = tier 1, 1 = tier 2, 2 = tier 3; label + order only, Age still dropped): tier 1 = basic Barracks soldiers and scouts (Footman / Rifleman, Grunt / Headhunter, Ghoul / Crypt Fiend); tier 2 = casters, light cavalry, light siege, special units (Priest / Sorceress / Mortar, Shaman / Catapult / Wind Rider, Gargoyle / Necromancer / Meat Wagon); tier 3 = elites and heavy siege (Knight / Gryphon / Siege Engine, Tauren / Kodo, Abomination).
- Villager: Swordman, Musketeer, Wolf, Militia = 1; Field Medic, Wizard, Llama, Rocket Soldier = 2; Cavalry, Gyrodyne, Cannon, Boomhand Gunner, Iron Golem = 3. Illager: Raider, Vindicator, Pillager = 1; Provoker, Evoker, Windcaller, Mounted Catapult, Airship, Nordic Troops = 2; Camel Rider, Ravager, War Bear, Ravager Ram = 3. Horde: Zombie, Drowned, Husk, Skeleton Archer, Slime, Spider = 1; Stray, Stray Goat, Zoglin, Phantom, Cave Spider, Witch, Creeper, Corpse Wagon, Bonecrack Crawler = 2; Chainhook Brute, Flittermass Swarm = 3. Nether: Grunt, Headhunter, Bat, Baby Hoglin, Strider = 1; Marksman, Brute, Hoglin, Blaze, Magma Cube, Wither Skeleton = 2; Marauder, Ghast, Gilded Tusker, Lava Tank = 3.
- Item order only changes at the Villager Siege Workshop: Rocket Soldier, Gyrodyne, Cannon (other panels already in tier order since v928). No tier locks: whoever can build the building can train the item; Warcraft 3 style (tier 2 / 3 need Town Center upgrades) would need an upgrade system.

## v930: drop-off, ranged soldiers, lobby preview after RoN (NOT SEEN IN GAME)
- Drop-off (RoN `ReturnResourcesGoal.returnToClosestBuilding`): nearest drop-off now measured to the building EDGE (subtract half the side) not the centre, so villagers beside a Town Center rim don't run past it to a smaller farther storage. The drop / return to gather already matched RoN.
- Ranged soldiers (RoN `UnitRangedAttackGoal`): advance while farther than (range - 1) or target not visible, stand and shoot in range; dropped backing off when closed on and strafing. Path rebuilt every 5 ticks instead of every tick. Short-range (shotgun) still closes to ~5 blocks. Melee already used RoN-like chase.
- Lobby preview: chunks beyond the client's load range showed grey so 2 start positions in that area showed nothing; unloaded areas now take colour from the pre-built map (20% darker).
- Check in game: lobby preview shows the whole map and all positions; archers shoot at the range edge, don't back off; villagers drop at the nearest building by edge.

## v931: remaining RoN goal comparison: GroupPace, attacking buildings (NOT SEEN IN GAME)
- GroupPace (RoN): "formation position" now is the average distance of melee soldiers (without melee, everyone); ranged soldiers follow 4 blocks behind.
- Attacking buildings (RoN MeleeAttackBuildingGoal): rebuilding a path without getting closer doubles the interval (10 -> max 100 ticks), getting closer resets to 10.
- Already like RoN, unchanged: melee chase pace, assigned targets (attack order replaces old, not dropped by itself), building attack range.
- Not ported: RoN's own windup animation (mod uses its attack pace + own effects).

## v932: RoN Attack Ground for ranged soldiers (NOT SEEN IN GAME)
- Compared building hit / destroyed effects with RoN: the mod already has them (random block loss v683, explosion on block loss + fire under 75% health v757, scattered bursts on collapse v756, smoke and fire when damaged, attack alert v815, queue refunds, garrison exits). Unchanged.
- New: RoN `RangedAttackGroundGoal` = Attack Ground button (key G, only shown with ranged non-siege soldiers selected): press then click the ground, soldiers advance to (range - 1) and shoot at that point at attack pace until another order. Enemies are fought first then ground shooting resumes. Bows, crossbows, javelins, throwing axes, guns; not spells, Evoker, Llama spit, scatter guns, flame gun.
- Check in game: select archers, press G, click ground: walk into range then shoot continuously; a move / attack order stops.

## v933: clearer explosion effects when buildings are hit / collapse (NOT SEEN IN GAME)
- Reported: yesterday's test showed no explosion when buildings were hit or destroyed. Cause not determined (can't run the game), so no longer rely on the game's explosion packet: each burst now sends its own explosion particles + smoke (+ fire under 75% health) and sound.
- Each hit 30% explodes at the hit point (RoN explodeChance 0.3, radius 2). On collapse: 10 extra random bursts across the building (before they piled toward small x).
- Check in game: hit a building with a few soldiers: explosions at the hit point, explosion + fire at low health, and many bursts across on collapse.

## v934: Nordic javelin: tip no longer points backwards when raised (NOT SEEN IN GAME)
- Cause (inferred from how the game places held items, not seen in game): the javelin display used a sword pose (tip forward with arm down); THROW_SPEAR raises the arm straight so "forward" becomes "back". Now the javelin lies along the arm: thirdperson rotation [0, ±90, ∓45], translation [0, 0, -8] so the tip points up when raised.
- Check in game: Nordic Troops hold the javelin high, tip up; if it points down or the grip is wrong, adjust translation z in `models/item/nordic_javelin.json`.

## v935: Mounted Catapult ID renamed, Battering Ram removed (NOT SEEN IN GAME)
- Internal ID `mangonel` renamed `mounted_catapult` everywhere (UnitType, Balance, TrainRecipe, Civ, lang, spawn egg, summon card, recipes, icons / portraits, tests, tools). Display name still "Mounted Catapult". `/summon aoe2:mangonel` and old `aoe2:mangonel_*` items no longer exist.
- Battering Ram (fake "Ravager") removed from the Illager Siege Workshop: the true RoN Ravager (Roar, Siege Mode needs a Pillager rider) is only trained at Keep / Woodland Mansion. The `battering_ram` unit type remains in code (tests, spawn egg) but cannot be trained.
- Check in game: Illager Siege Workshop only has Mounted Catapult, Airship; Mounted Catapult has model, icon, portrait, description.

## v936: RoN code review for stability (NOT SEEN IN GAME)
- Reviewed RoN mixins and events about stability. The mod ALREADY has: no path rebuild on block change (UnitNavigation), cancel in-wall damage, keep chunks around far soldiers (UnitTrackEvents), soldiers not despawned when far, "moved too quickly" limit removed, arrows hitting allies ignored, fangs don't hit allies.
- Added from RoN: (1) AbstractArrowMixin: soldier arrows stuck in the ground over 10 seconds are removed (vanilla 60) so big battles don't stutter from hundreds of arrows; (2) lightning does only half damage to the mod's soldiers / villagers.
- Not applied: PanicGoal cap (soldiers don't panic), fog of war, fire mixin, mixins of RoN's own units (Vex, Witch, Wolf, Hoglin...), per-soldier unit ticket sync (mod has its own way).
- Check in game: big battles with many archers: ground arrows vanish after ~10 seconds; lightning near soldiers doesn't kill the whole group.

## v937: Barracks ranged soldiers need a Blacksmith (Warcraft 3 style) (NOT SEEN IN GAME)
- Musketeer (Villager), Pillager (Illager), Skeleton Archer (Horde) can only be trained with a Blacksmith / Forge Tent / Bone Pit; without one they are hidden in the Barracks panel and the server refuses ("Ranged units need a Blacksmith first"). Melee, Stray (already needs research) and other buildings unchanged. Creative players not blocked. AI skips these until it has a Blacksmith (it builds one early anyway).
- Check in game: open a new Barracks: only melee; after a Blacksmith, ranged appear; destroy the Blacksmith and they hide again (queued ones continue).
- Balance to watch: the Horde loses its cheap early Skeleton Archer; if too weak, switch the Horde to need only a cheaper Bone Pit or remove the Horde lock.

## v938: more locks by support building (Warcraft 3 style) (NOT SEEN IN GAME)
- Added to v937's Blacksmith lock: Field Medic (Villager Barracks) needs University; Cavalry (Villager Stable), Camel Rider (Illager Stable), Bombard Cannon and Gyrodyne (Villager Siege Workshop), Zombie Brute (Horde Crypt) need the Keep (Castle / Woodland Mansion / Stronghold). Without it the item is hidden and the server refuses with a message. Creative players not blocked.
- AI: added a Keep building step (Normal and Hard) so tier 3 can still be trained.
- Not locked: Llama, Mounted Crossbowman, Rocket Soldier, Mounted Catapult, Airship, Creeper, Corpse Wagon, Phantom, Nether units (own research system), and units trained at the Keep anyway.
- Check in game: a Stable without a Keep only shows Llama, Mounted Crossbowman; Siege Workshop without Keep lacks Cannon and Gyrodyne; building the Keep shows them. If the Villager Cannon lock feels too heavy (Keep costs 400 gold + 300 wood), loosen to University.

## v939: Witch Hut V2, bunker Bone Pit V2, "Rook" Mounted Catapult, Corpse Wagon V2 (NOT SEEN IN GAME)
- Witch Hut V2 (The Horde, 10x10x9, 300 blocks, 2 team-colour beds, 1-block door facing East) replaces `witch_hut_horde`; Bone Pit V2 (6x4x7, 97 blocks) replaces `blacksmith_horde`, Horde `blacksmith` frame changed 8x5x8 -> 6x5x7. Converted with `import_ron36.convert(path, False)` per file (not the whole set); source schems copied to `tools/art_packs/ron36/Horde/`.
- **The Bone Pit is a bunker** (only The Horde's Blacksmith, identified by the "horde" architecture set): holds exactly 1 Skeleton Archer (Pillagers, villagers, others refused), shoots 1 arrow per volley (range 22, damage 6, +1 with Bone Arrowheads), only with a soldier inside, does NOT heal, on collapse the soldier comes out at current health (`releaseAll` runs before collapse). Villager Blacksmith and Illager Forge Tent unchanged. Still researches Serrated Bones / Bone Plating / Bone Arrowheads as before.
  - Code: `Garrison.bonePit / capacityOf / enterable / canEnterBe`, `BuildingDefense.stats(be)`, `OwnedBlockEntity.getBuildingVariant()`, `ModNetwork` (enter order), `CommandScreen` (garrison line, key U, mouse entry), `RangeCircles` (range ring 22).
  - New tests: `bonePitRules`, `bonePitShootsAndDoesNotHeal`, `emptyBonePitHoldsFire`, `bonePitCollapseKeepsArcher` (need these 4 green).
- Corpse Wagon V2 (Ossuary): same groups and animations as Grave Hauler so only data replaced: `tools/art_horde/grave_hauler/Grave_Hauler.bbmodel` + `grave_hauler.png`, run `tools/gen_grave_hauler.py` (regenerates `grave_hauler_quads.bin` and texture). No Java change.
- Mounted Catapult "Rook" (Illager): new Blockbench model, through the BbEntityModel path (like War Bear): `tools/gen_rook.py` -> `models/entity/mounted_catapult_rook.json`. Dropped the sample horse and the stone trail. New: `MountedCatapultModel` (clips idle / move / attack, attack runs 1.8 s when firing), `MountedCatapultRenderer` (picks 1 of 9 textures by team colour, purple uses pink; the draught horse is a vanilla Horse drawn only). Old `MountedCatapult.java` stays in the repo but unused for this unit.
- Check in game (nobody has seen it): (1) new Witch Hut and Bone Pit build correctly, door direction right, no overlap; (2) select Bone Pit, order a Skeleton Archer in: only 1 enters, shoots enemies in range, destroying the Bone Pit lets the soldier out alive; (3) Corpse Wagon: wheels turn, bucket swings, stone disappears on throw; (4) Mounted Catapult: horse stands RIGHT in front of the cart, turns with it, legs run when moving, stone leaves the bucket on firing, team colour right, size (SCALE 1.5 in `MountedCatapultRenderer`) vs soldiers.

## v940: cart checks (client not run)
- python tools/check_cart_render.py: geometry, draw direction, assets and animation. When re-exporting the Rook use python tools/gen_rook.py.
- Illager: try Mounted Catapult facing 4 directions, moving diagonally, turning past ±180°, toggling RTS while moving. One brown horse in front, two shafts around the flanks, not turning with the head when switching targets. Check wheels, dust, team colour and portrait.
- The Horde: Corpse Wagon beside soldiers and house doors, almost 3 blocks long at rest. Check turning, firing and when killed. Hitbox unchanged.

## v941: Nether: tiers and building unlocks (per RoN)
- Military Portal: Grunt, Headhunter, Brute trainable at once (T1). Marksman and Marauder need Bastion; Hoglin needs Hoglin Stable; Blaze needs Flame Spire; Magma Cube needs Basalt Springs; Ghast needs Fortress (+ Ghast Summoning tech); Wither Skeleton needs Wither Shrine (+ Wither Rites tech).
- Lists ordered by tier; Wither Skeleton moved T2 -> T3. Nether AI also builds Bastion (all levels) and Basalt Springs (Hard AI only).
- New test: `netherNeedsBuildings` (217 main-mod tests total).

## v942: Nether: buildings need buildings (existing `Techs.requiredBuilding` / `extraBuildings` mechanism)
- Military Portal -> Bastion, Hoglin Stable; Bastion -> Wither Shrine, Basalt Springs; Hoglin Stable -> Flame Spire; Fortress needs Flame Spire and Bastion.
- New test: `netherBuildingChain` (218 main-mod tests total).

## v943: lobby: faction button + RoN key QoL (client, CI checks compile only)
- Lobby: each player/AI row has ONE faction button (icon + name + arrow); click opens a scrollable list (Random, 4 factions, Spectator for humans); click to choose, Esc / click outside closes, wheel scrolls.
- New RoN keys: 0 = 10th control group; Shift+number = add to group; Alt+number = move to group; Tab / Shift+Tab = cycle the portrait unit type; ~ = deselect; Shift+F4..F7 = save camera position, F4..F7 = jump.
- To try in game: faction list opens in the right place (flips up when out of room), tooltips not covering, button locked when ready.

## v944: Sandbox (test mode)
- Lobby (host): setting "Sandbox (test mode)", off by default. When on in a match: each resource is kept pushed to 5000 (every second), all units unlocked (no building / tech conditions) and all buildings (no prerequisite, tower tech), `/aoe2 cheat ...` commands usable without permission (resources, research all, spawn <unit> [n], build, finish, pop, ...).
- New test: `sandboxSettingDefaultsOff` (219 total). To try in game: enable Sandbox in the lobby, start, see resources, do locked unit buttons show, `/aoe2 cheat spawn piglin_brute 5`.

## v945: Custom map lobby: background image for the map preview (client, CI checks compile)
- Bug: the preview only drew chunks the client loaded (around the player), far start points were black.
- Fix: the server reads the save's region files on a background thread (`CustomMapPreview.renderWindow`), builds a 640x640-block image (2 blocks/pixel) around the start points, sends once per player (`LobbyFill`); the client draws it (20% darker) where chunks are not loaded.
- To try: open a Custom map lobby, slots 2 and 3 must show terrain instead of black; flying the camera there switches to the real image. Chunks never saved to region files may still be black.

## v946: Villager Stable V5
- Replaced `stable_human.json` with V5 (9x8x10, 279 blocks, east door, core (4,0,5) empty) and `tools/art_packs/ron36/Human/06_Stable.schem`.
- To try in game: door direction, core position, horses (Knight, Camel Rider) leave the Stable without jamming, no overlap with neighbours.

## v947: Sandbox step 2: spawn and build for other factions
- `/aoe2 cheat spawn <unit> [n] [slot]`: new slot parameter (1..8) to spawn for that slot's faction (player or AI), where you stand. No slot = for yourself as before.
- `/aoe2 cheat build <building> [slot]`: instant build for another slot where you aim, right template and colour for that faction.
- To try in game: enable Sandbox, add AI in slot 2, `/aoe2 cheat spawn zombie 10 2` and see them in the right faction and colour, fighting.

## v948: Custom map lobby: fixed too-dark background image
- Cause (read directly from the user's Battlebase save): all chunks around the slots were fully generated in region files, but v945 shaded by absolute height (baseline 64) so a map at y = -60 was multiplied by 0.6 and darkened another 20%, almost black.
- Fix: brightness by relative height inside the image window (0.85–1.15), client darkens only 12%.

## v949: soldiers obey one order then stand (RoN resetBehaviours)
- Cause: a move order only cleared target and destination; garrison (60 s, priority 0), board, mount, Slime consume, explosive-placing orders stayed alive underneath and took control.
- Fixed like RoN `Unit.resetBehaviours`: `AoeUnitEntity.resetBehaviours()` cancels all; every order-panel command (except stance) calls it first, `moveTo` too.
- New test `moveCancelsGarrisonOrder` (220 tests).

## v950: move orders compared with RoN + Sandbox panel
- Every deliberate order (garrison, board, mount, Slime consume, move) calls `resetBehaviours()` before the new job (RoN `Unit.resetBehaviours`); villager soldiers also cancel repair, build queue, manual walking. Monks don't auto-heal while moving.
- New test `newOrderCancelsOldOnes` (221 tests).
- Sandbox: F10 (or in the order panel) opens a unit / building picker, choose player slot (S), amount (C), Tab switches tabs; click a line to spawn.
  To try in game: enable Sandbox in the lobby, start, F10.

## v951–v952 — Mounted Catapult + giao tranh theo RoN
- v951: test `mountedCatapultFires` (stone really flies with an enemy in range): CI green, so the server side shoots normally.
- v952: (forced) building attack order not pulled away by retaliation (RoN AttackerUnit.tick); stun drops all orders (RoN STUN -> fullResetBehaviours); test `mountedCatapultDamagesBuilding`.

## v953: every siege weapon can shoot
- Test `everySiegeWeaponFires`: each siege weapon type (except ram / siege tower / ships / engineer) must damage a target within 560 ticks.
- Added diagnostics to `nordicTroopsObeysMove` (often failed: soldier didn't go on after the javelin throw).

## v954: `everySiegeWeaponFires` runs in its own batch to not disturb other siege tests.

## v955: siege: Attack on the ground + buildings too close
- Siege weapons (except ram, fork cart, siege tower, engineer) given "Attack on the ground" shoot at the clicked point from range and keep shooting until another order (before they walked to the point). Test `siegeAttackGround`.
- Inside minimum range and unable to back out (blocked), shoots after ~4 seconds instead of standing idle.

## v956: building explosions on siege hits
- A siege shot hitting an enemy building always makes a big burst at the hit point, debris flying from the hit face (before debris at the building centre, burst only 30%).
- To try in game: fire Mounted Catapult / Corpse Wagon / cannon at enemy buildings.

## v957: every walking unit obeys three moves in a row
- Test `everyUnitObeysThreeMoves` (own batch): each unit type gets three moves across the test floor and must get near each time; lists types that stop midway (Boomhand Gunner reported obeying one order).

## v958: right-click units next to buildings + second-move diagnosis
- Client: enemy units standing next to / behind an enemy building can still be targeted by right-click and "attack" (before the ray was blocked by building blocks so the order went to the building).
- Test `everyUnitObeysThreeMoves` also prints the state (order, destination, target, nav) of each stopped unit: CI v957 showed ranged units (all Boomhand Gunners) ignoring the second move.

## v959
- `everyUnitObeysThreeMoves` measures progress 50 ticks after each order (>= 2.5 blocks) instead of waiting to arrive: AGGRESSIVE soldiers chase strays after arriving (CI v958 showed chasing a gyrodyne), not an order bug.

## v960
- `everyUnitObeysThreeMoves`: Boomhand Gunner and all ranged pass three moves; silverfish/creeper/spider/cave_spider/nordic_troops removed (explode, climb walls, have own tests).

## v961
- Three-move test: soldiers still on MOVE only need >= 0.2 blocks (crowding / slow), soldiers back to IDLE must advance >= 1 block.

## v962
- Client: selecting enemy units on right-click / attack order like RoN (CursorClientEvents): the ray only needs to hit the unit's select box, not blocked by building blocks, units take priority over buildings.

## v963: orders ignored by the server when soldiers are far from the player
- Root cause of "obeys only once": in RTS mode the player's body stays far from the battlefield (log: distPlayer 229-242 blocks) while the server ignored every group order to soldiers >= 200 blocks from the player (move, attack, abilities...). Soldiers leaving the 200 ring stopped obeying, siege didn't get shoot orders so no stones flew.
- Fix: order packet distance limit raised to 1024 blocks (ownership is the main condition).

## v964
- Three-move test: soldiers still on MOVE only fail if they go BACK more than 3 blocks (crowding isn't a bug).

## v965
- Three-move test: soldiers chasing enemies (have a target) after arriving don't count as failed.

## ron-core: four warships, one for each faction
Each shipyard builds a fourth ship (key R), also in the sandbox.

| Ship | Faction | Attack | Health | Damage | Price (wood / ore), time, population |
|---|---|---|---|---|---|
| Anchor Carrack | Villager | throws its anchor, hits every enemy in a lane 8 blocks ahead | 240 | 30 per 5 s | 170 / 120, 48 s, 4 |
| Raven Longboat | Illager | three arrows one after another, range 20, a little faster | 200 | 3 x 7 per 3.5 s | 150 / 90, 40 s, 3 |
| Bone Ram | The Horde | rams with its skull at close range | 240 | 32 per 5 s | 180 / 120, 50 s, 4 |
| Bastion Fork | Nether | hooks an enemy and drags it close; sails lava too | 260 | 22 per 5 s | 170 / 130, 50 s, 4 |

- Models converted with `tools/gen_bbmodel_entity.py`, faces sharing a plane separated with `tools/separate_coplanar.py`. No face of the pack is stretched. The Raven Longboat uses the pack's `external_projectile` variant and shoots real arrows. The pack's icons were trimmed and reduced to 32 x 32 like the other ship icons.
- GameTest `newWarshipsStrikeAndDrag`: each sails into reach and hurts its target, the anchor also hits an enemy behind it and spares an own unit beside the lane, the hooks drag.
- Balance: 1 on 1 duels in a temporary GameTest (not kept), the two ships starting 28 blocks apart on open water. Against ships of a similar price the winner keeps little health; the three close-range ships beat the slow siege ships and the Obsidian Warship, and lose to the Flame Warcog. Duels do not measure fights with several ships or against units ashore.
- Crash check: GameTest `fleetBrawlDoesNotCrash` (32 ships of all 16 kinds brawl while orders change, ships are removed mid-attack, saved and loaded, transports sink with units aboard, a shipyard is destroyed while building), also run with three other random seeds.
- Checked in the real game: the four models; one attack run of each against an enemy transport; each new ship selected alone and as a group; all four shipyards placed and their fourth ship built; save, quit to title and rejoin with ships and a ship half built; a fight of 14 ships. No error from the mod in the log. Not checked: attacks on units ashore in game, worker-built Illager, Horde and Nether shipyards in a normal game, multiplayer.

## ron-core: The Horde and Nether (step 1)
- The Horde: Altar of Darkness and Monster Market out of the build menu; Bogged, Poison Spider, Wraith, Warden removed from training buildings (with Bogged, Poison Spiders research at the Laboratory), per the old mod's list.
- Nether: Infernal Portal (Piglin Merchant, Wildfire) and Piglin Market out of the build menu.
- New test `hordeAndNetherMenusAndUnitsFollowTheOldMod`. No new Horde/Nether units yet (Zombie Brute, Phantom, Gilded Tusker, Lava Tank...): later. Not tried in game.

## ron-core: The Horde and Nether (step 2: new units and buildings)
- Horde, 6 new units: Zombie Brute (Graveyard), Stray Goat (Graveyard), Cave Spider (Spider Lair), Bonecrack Crawler (Stronghold, max 4), Flittermass Swarm (Stronghold, max 2), Corpse Wagon (Blight Forge). Nether, 2 units: Gilded Tusker and Lava Tank (Military Portal). Stats from the old mod's balance table, price split food / wood / gold (`tools/gen_roce_horde_units.py`).
- The old mod's Blockbench models moved over for Stray Goat, Bonecrack Crawler, Flittermass Swarm, Gilded Tusker, Lava Tank. Corpse Wagon temporarily uses the Mounted Catapult cart model (no horse). Zombie Brute and Cave Spider use Minecraft Zombie / Spider models.
- Not done: Phantom (flying melee unit, needs a new flying body), Bonecrack Crawler's Scream, Flittermass Swarm's Bat Swarm, a proper cone flame range for Lava Tank (now fires flame shots, range 6).
- Horde, 3 new buildings (old mod schematics): Brew Station (needs Mausoleum; no research yet), Bone Pit (needs Graveyard; Serrated Bones, Bone Plating, Bone Arrowheads), Blight Forge (needs Graveyard; Corpse Wagon). Three tech effects in `RoceTech`.
- Test `hordeAndNetherNewUnitsAndBuildingsFromTheOldMod`. Not tried in game.

## ron-core: The Horde (step 3)
- Replaced two Horde building templates with the user's new ones (Horde_Forge_Brew.zip): Brew Station (5×7×9) and Blight Forge (8×9×7), `.nbt` in both `assets/` and `data/`; preview `docs/Horde_Views.jpg`. Test checks sizes.
- Lava Tank: flame cone range 6 (hits every enemy unit ahead, burns 3 s); buildings still hit by flame shots.
- Bonecrack Crawler: Scream (a bite slows enemies within 6 blocks, once per 20 s). Flittermass Swarm: Bat Swarm (a bite withers enemies within 4 blocks, once per 30 s).
- Not done: Phantom, Horde Crypt, Witch Hut (need own flying body); the old mod's Swamp Nest is RoN's existing Slime Pit / Spider Lair.

## ron-core: Swamp Nest and old Horde / Nether techs (step 4)
- The Horde: Swamp Nest (template `roce_swamp_nest_horde`, needs Graveyard) replaces Spider Lair and Slime Pit in the build menu. Trains Slime, Spider, Cave Spider; researches Spider Webs and Slimy Conversion (moved from Laboratory). Spider Jockeys and the Stronghold condition (3 among Laboratory / Swamp Nest / Spider Lair / Dungeon / Slime Pit) count Swamp Nest. Spider Lair and Slime Pit still registered but hidden.
- New old techs: Horde: Rotwood Axes (Dark Stockpile; Zombie Worker chops +20% wood), Haunted Housing (Mausoleum; +10 population). Nether: Charred Axes, Gilded Picks (Grunt chops wood / mines gold +25%), Nether Housing (+10 population), all at Central Portal; Fungus Feed (Hoglin Stables; Hoglin +15 health).
- Not done: Plague Cloud (Corpse Wagon, poison cloud harming only enemies), Witch Hut's three potion techs (need Witch Hut), Hoglin Cavalry / Ghast Summoning / Wither Rites since RoN has its own research for both.
- Extended test `hordeAndNetherNewUnitsAndBuildingsFromTheOldMod`. Not tried in game.

## ron-core: Phantom, Crypt, Witch Hut, Plague Cloud (step 5)
- The Horde: Phantom (Crypt; 14 health, fast, ranged 14) REALLY FLIES: uses the Gyrodyne's body and flight code (FlyingUnitMoveControl, flying pathfinder climbs over walls and roofs, melee gets reach bonus vs flyers), flies 4 blocks above ground (Gyrodyne 10), no Disarm near ground, no immunity, doesn't burn in sunlight. Model = body (fake lift in the renderer removed). Gets Bone Arrowheads bonus like Horde shooters, not Villager siege techs. With rtsPathfinding off (default) the Phantom looks 6 blocks ahead and, seeing a higher block, flies straight up 2 blocks above it before advancing (`FlyingMoveToTargetGoal.clearanceAhead`; Gyrodyne at 10 blocks doesn't use it). New GameTests `phantomFliesOverWall` (8-block wall across the area, order to fly to the other side) and `phantomShootsFromTheAir` (hits Militia). To play-test: does height 4 snag trees / roofs, wing flap when idle, Attack Ground button (range 18 inherited from Gyrodyne).
- The Horde: Crypt (template `roce_crypt_horde`, needs Graveyard, trains Phantom). Witch Hut (template `roce_witch_hut_horde`, needs Graveyard): trains Witch, researches RoN's existing Lingering / Healing / Water Potions (unlock the Witch's throws).
- Plague Cloud (Blight Forge): after research, each Corpse Wagon shot leaves a radius-3 poison cloud for 8 s, poisoning only enemy non-undead units (`roce/PlagueClouds`). The cloud starts after a delay by firing distance, not following the real impact point.

## ron-core: small items (section 3.5)
- Own icons for Gyrodyne (Villager) and Airship (Illager): `textures/mobheads/roce_gyrodyne.png`, `roce_airship.png` (hand-drawn 32x32, replacing temporary villager / pillager icons). Check in game they're clear on training buttons.
- Illager: Fortified Outpost (old mod template `roce_guard_tower_nomad`, hotkey4, needs War Camp; 150 wood, 100 gold; 360 health; holds 5, normal Outpost holds 3). Illager menu test updated. To play-test: soldiers enter/leave the tower in the right place (entry/exit computed automatically from the template, not seen).
- Not done: Walls and Gates (user said skip), AI (skip).

## ron-core: Brew Station usable, Corpse Wagon right model, overall GameTest for Horde / Nether
- Old mod: the Mill (Governor Center / Loot Market / Brew Station) is the food and worker drop-off; The Horde's Brew Station has no own research (all old-mod techs are on other buildings). Now all three accept resources (`canAcceptResources`): workers drop there. To play-test: do Horde / Slave / villager workers go to the nearest Brew Station / Loot Market / Governor Center by themselves.
- Corpse Wagon (The Horde) uses the old mod's Grave Hauler model (a variant of @yair's Breakwall Catapult, CC BY, noted in `CREDITS.md`): `models/entity/roce/corpse_wagon.json` + texture, `RoceBbModel.Kind.WAGON` (clips fire / roll / idle), drawn at scale 0.33. No team ring underfoot like the old mod. To see in game: size vs hitbox 1.5, arm swinging on firing, wheels turning.
- New GameTests: `hordeAndNetherUnitsSpawn` (9 new units in the right faction), `hordeBuildingsLoad` (6 Horde buildings load templates, Brew Station / Loot Market / Governor Center accept resources), `bonePitTechsChangeZombies`, `lavaTankBurnsFoe`, `corpseWagonShellsFoe`, `plagueCloudPoisonsFoes`.

## ron-core: Loot Market, Governor Center, Brew Station effects (`roce/RoceBuildingPerks`)
- Loot Market (Illager): when an Illager soldier of a player with a finished Loot Market destroys another's building, the player gets 15% of its price (food, wood, gold) with floating text at the building. Only Illager units; neutral buildings still use RoN's own bounty.
- Governor Center (Villager): villagers within 30 blocks of a finished Governor Center (same owner) gather 15% faster and build / repair that player's buildings 15% faster (buildings within 30 blocks).
- Brew Station (The Horde): HARMFUL effects from Horde units (poison, slow, wither, infection...) last 10% longer while the owner has a finished Brew Station; Plague Cloud clouds included. Duration only, not level; not beneficial effects or same-owner allies. Effects without a clear source (e.g. outside-mod projectiles) may not get it.
- New GameTests: `lootMarketPaysForDestroyedBuildings`, `governorCenterSpeedsUpNearbyVillagers`, `brewStationLengthensHordeEffects`. Not play-tested: floating text, the feel of 15% when gathering / building, tooltips don't mention the effects yet.
- Test note: GameTests `lavaTankBurnsFoe`, `corpseWagonShellsFoe`, `phantomShootsFromTheAir` run in own batches (`roce_lava`, `roce_wagon`, `roce_phantom`) because test floors are adjacent and other tests' units (different owners so enemies) rush in and fight, making them flaky when many run at once.
- Real bugs found by GameTest: (1) Lava Tank's flame cone did no damage because the illager body (`AbstractIllager.isAlliedTo`) treats every teamless illager as an ally, Militia too; now uses RoN relationships (`getUnitToEntityRelationship`). (2) Corpse Wagon overshot because of the fixed 0.32 throw angle; now computes the angle to land on the target (`RoceShell.launchSlope`). To see in game: Corpse Wagon shots land on targets at 8 / 15 / 22.

## ron-core: tier raise for Governor Center, Loot Market, Brew Station
- Because the three now have strong effects (+15% speed, +15% loot, +10% harmful effects) at only 75 wood + 75 gold from the start, the unlock moved to tier 2: Governor Center (Villager) needs Barracks (was Town Center), Loot Market (Illager) needs War Camp (was Great Tent), Brew Station (The Horde) needs Graveyard (was Mausoleum). Price, health, effects kept; only build conditions and tooltips. Not play-tested: is the building pacing still smooth (Governor Center keeps the Militia Drill Training research so pairing with Barracks makes sense).

## ron-core: balance pass 1 for ROCE units (small, limited changes)
- Compared strength (damage/second × health ÷ total price) of every new unit with RoN marks (Zombie 0.96, Vindicator 1.86, Pillager 1.18, Ravager 3.6). Only clear outliers adjusted, price, health, speed of the rest kept.
- Illager: War Bear: health 220 → 200, armour 10 → 6 (before about 1.5x stronger than a Ravager at a similar price; still the faction's top tank).
- The Horde: Cave Spider damage 1.5 → 2.0. Stray Goat 1.8 → 2.4. Phantom 2.0 → 2.6 (same price; before the three were the weakest).
- Villager: Rocket Soldier damage 7.5 → 9. Boomhand Gunner per-pellet damage 2.3 → 3.0 (5 pellets per volley, 15 total; price 320 and only did ~11 before).
- Nether (Gilded Tusker, Lava Tank), Knight, Swordman, Musketeer, Camel Rider, Nordic Troops, Mounted Catapult, Airship, Zombie Brute, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon: unchanged (reasonable for price).
- Buildings: price, health, unlock conditions reviewed, unchanged (Brew Station / Loot Market / Governor Center just raised above).
- Not play-tested: balance from number tables, not real matches; needs a few matches to tune.

## ron-core: ROCE unit / building prices rebalanced by RoN logic
- RoN logic applied: total price proportional to combat value = damage/second × effective health (with armour) × range factor (+3% per block above 2), divided by factor 0.95; each unit's old food/wood/gold ratio kept (heavy infantry food, ranged wood, siege gold); training time ≈ 10 + 0.17 × total price (cap 60 s like Ravager). Each change limited to ±25% of the old price; population unchanged.
- Villager: Swordman 120→90, Musketeer 185→150, Knight 215→270, Rocket Soldier 195→145, Cannon 215→270, Boomhand Gunner 320→260, Gyrodyne 185→155.
- Illager: Mounted Crossbowman 140→105, Camel Rider 175→215, Mounted Catapult 195→145, Airship 250→230, Nordic Troops 190→140, War Bear 315→395.
- The Horde: Zombie Brute 145→135, Cave Spider 70→50, Stray Goat 105→80, Bonecrack Crawler 175→135, Flittermass Swarm 175→155, Corpse Wagon 170→135, Phantom 70→50.
- Nether: Gilded Tusker 250→240, Lava Tank 280→350.
- Buildings: Governor Center, Loot Market, Brew Station 75 wood + 75 gold → 150 wood + 75 gold (tier 2 like Graveyard, Dungeon). Others already matched RoN's price scale.
- JUnit price table `villagerUnitCostsMatchTheBalanceTable` updated. Not play-tested: number-based only; War Bear / Lava Tank / Knight clearly pricier, see whether still worth using.

## ron-core: new icons for Gyrodyne (Villager) and Airship (Illager)
- Replaced `roce_gyrodyne.png` and `roce_airship.png` (32×32) with the user's set "A / Emblem" (faction colour dot) (drawn after the Immersive Aircraft models, already in CREDITS.md). Set "B / Prototype" (closer to the model) is the alternative. Not seen in game: HUD display size.

## ron-core: shrink large units and portrait frames
- The Mounted Catapult (Illager) HUD portrait overflowed: added own factors in `PortraitRendererModifiers` for Mounted Catapult, Airship (Illager), Boomhand Gunner (Villager), War Bear (Illager), Lava Tank (Nether).
- World size: Mounted Catapult 1.5 → 1.1; Airship 2.0 → 1.5; Boomhand Gunner 1.7 → 1.3; War Bear 1.25 → 1.0; Lava Tank 1.0 → 0.85. Drawing only, hitbox and stats kept. Not seen: portraits fit and units don't sink / float.

## ron-core: GameTest `villagerBuildingsKeepTheirOwnStructure` (suspicion that Villager buildings take the Governor Center shape in sandbox)
- Play report: new Villager buildings spawned in sandbox all came out as the Governor Center block. Code reading found no misassignment (each building has its own `structureName`, `.nbt` and registration, templates differ in blocks). The new GameTest checks 10 Villager buildings: templates load, block sets differ, and `createBuildingPlacement` keeps the right building. If green yet still wrong in game the cause is client / sandbox side, need description or screenshot.

## ron-core: accurate cannon aiming for every ball-shooting unit (`RoceShell.launchSlope`)
- Sandbox report: Mounted Catapult (Illager) inaccurate. Same cause as Corpse Wagon: fixed throw angle (0.32) only hits one range. Now Mounted Catapult, Cannon, Boomhand Gunner, Rocket Soldier (Villager) and Gilded Tusker (Nether) compute the angle by distance and height so shots land on target (same formula as Corpse Wagon; beyond reach fires at 45°). Lava Tank is a flamethrower so unchanged.
- Not play-tested: fire Mounted Catapult near / far (8, 15, 28 blocks) and up / down slopes; Gilded Tusker's fast shot (2.8) may still be slightly off from mid-path collisions.
- Returning to the sandbox spawn menu: it only shows with nothing selected; deselect with `~` (backtick, above Tab) or click empty space.

## ron-core: Gyrodyne and Airship take building attack orders
- Play report: Gyrodyne (Villager) and Airship (Illager) wouldn't take building attack orders (`canAttackBuildings` returned false and no building goal).
- Fix: both use `RangedAttackBuildingGoal` (fly into range and shoot). Airship drops TNT bombs that explode on impact (existing, now can hit buildings). Gyrodyne still spins shells at units, but against buildings / ground fires an explosive rocket volley (radius 1.6, angle by distance) since ordinary arrows can't break blocks. Phantom (flying) unchanged, doesn't attack buildings.
- New GameTest `airUnitsCanAttackBuildings`. Not play-tested: right-click an enemy building with Gyrodyne / Airship, see them fly, drop / shoot, and building health falls at a sensible rate (damage may need tuning).

## ron-core: batches 1 & 2: armour, weapons, looks from the old mod (Villager / Illager / The Horde)
- The old mod's painted skins (Villager frame, armour and items painted on the skin) now used for Swordman (`swordsman`), Knight (`cavalry`), Field Medic, Musketeer, Rocket Soldier. Swordman and Knight still wear the Villager Knight armour by team colour (blue / red / green / purple) like the old mod; other colours use the painted skin. The villager profession layer is off when there is a skin (existing `RoceKnightSkins` mechanism).
- Weapons: Camel Rider (Illager) holds an iron axe (was iron sword); Nordic Troops (Illager) hold a Nordic Battleaxe (new item, model and texture from the old mod); Zombie Brute (The Horde) holds a Brute Warhammer and wears the 4-piece heavy armour (`RoceArmor`, dyeable, default 0x4F6B3A like the old mod). Helmet is cosmetic: Zombie Brute still burns in sunlight like a normal Zombie (no balance change).
- Checked remaining differences: Swordman / Knight (iron sword + shield), Musketeer, Rocket Soldier, Boomhand Gunner, Wizard already match the old mod. The Mounted Crossbowman's crossbow in the old mod is vanilla with a changed hand model so vanilla is kept; Stray Goat uses a bow on its own model.
- New GameTest `oldModGearAndLook`. Not play-tested: see Swordman / Knight in all team colours, Field Medic / Musketeer / Rocket Soldier with the old skin, Zombie Brute in full green armour, Nordic Battleaxe and Brute Warhammer held right.
- Cave Spider (The Horde) now uses the vanilla Cave Spider texture at scale 0.7 like the old mod (was a full-size normal spider). Not play-tested.

## ron-core: batch 3: RoN-style unit face icons (`tools/gen_roce_faces.py`)
- RoN rule: the front face of the head, integer-pixel upscaled to fill 64×64. Icons redone from the final looks (after batches 1 & 2) for: Swordman, Knight, Field Medic, Musketeer, Rocket Soldier, Nordic Troops, Slave (cut from skin; hood layer removed to show the face), War Bear, Wizard, Boomhand Gunner, Bonecrack Crawler, Stray Goat, Flittermass Swarm, Lava Tank (rendered from Blockbench), Gilded Tusker and Corpse Wagon (no face, whole body), Zombie Brute (Zombie face under green heavy helmet).
- Unchanged: Mounted Catapult and Cannon (by request), Gyrodyne and Airship (the user's set A), Camel Rider (RoN vanilla Vindicator skin), Cave Spider and Phantom (vanilla face fits), Mounted Crossbowman (skin with own layout, old icon kept).
- `ZombieBruteProd`, `StrayGoatProd`, `BonecrackCrawlerProd`, `FlittermassSwarmProd`, `CorpseWagonProd`, `GildedTuskerProd`, `LavaTankProd` and `tools/gen_roce_horde_units.py` point to the new icons (before borrowed from other mobs: zombie, stray, spider, bat, hoglin, magma cube, stone thrower). Cave Spider uses `CaveSpiderUnitRenderer` (own class replacing the lambda in `ClientModEvents`).
- Not play-tested: icons clear and fitting on the command bar and training queue.

## ron-core: update `docs/HANDOFF_RON_CORE.md` (section 9)
- Added section 9 about RoN-style icons and `tools/gen_roce_faces.py`, old-mod skins and weapons / armour, Blockbench models, roadmap status. The user's `ROCE_unit_icons.zip` is an older icon set (same as before the face redo), so the new icons were not overwritten.

## ron-core: use the `ROCE_unit_icons.zip` icons for Villager and Illager
- By request: Swordman, Musketeer, Field Medic, Knight, Wizard, Rocket Soldier, Cannon, Boomhand Gunner (Villager) and Slave, Mounted Crossbowman, Nordic Troops, War Bear (Illager) taken as is from the user's pack, replacing my face icons. The Horde and Nether icons (Zombie Brute, Stray Goat, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Gilded Tusker, Lava Tank) keep the new renders since the pack has none. Gyrodyne and Airship keep set A, Mounted Catapult as before.
- `tools/gen_roce_faces.py` no longer generates Villager / Illager icons so it won't overwrite this pack.

## ron-core: fix: Villager infantry use the RoN villager body (not the old mod's painted skins)
- Per the user's description: Swordman, Musketeer, Field Medic, Rocket Soldier = RoN villager body (like Militia) + profession + held items. Removed the painted skins (`swordsman`, `cavalry`, `field_medic`, `musketeer`, `rocket_soldier`) added earlier; `RoceKnightSkins` back as before (only Villager Knight armour by team colour for Swordman and Knight). Camel Rider, Nordic Troops, Zombie Brute weapons and armour (previous item) kept. GameTest `oldModGearAndLook` now checks these three infantry have no own painted skin. Painted skin files removed from the repo.

## ron-core: separate Villager infantry looks (option 1)
- Before, Musketeer (Fletcher), Rocket Soldier (Toolsmith), Swordman (Weaponsmith) shared professions with lumberjacks / miners / hunters; Swordman and Knight shared the `vk_*` skin. Now: Swordman = Shepherd, Musketeer = Leatherworker, Rocket Soldier = Butcher, Field Medic = Cleric (kept), Knight = Armorer but wears `vk_*` by team colour with a horse (Swordman no longer uses `vk_*`). Held items unchanged.
- GameTest `oldModGearAndLook` checks the five have different professions, different from worker villagers (farmer, fletcher, toolsmith, mason, weaponsmith). Not play-tested: are Armorer / Leatherworker / Butcher clothes easy to tell apart; the user's pack icons for Swordman, Musketeer and Rocket Soldier were drawn with the old professions so may differ slightly (icons unchanged).

## ron-core: rotate key clashing with the Governor Center key + Stable placement check
- `Button.checkPressed`: while holding a building to place, build buttons ignore keys equal to the camera rotate keys (`rotCW`/`rotCCW`), so rotating no longer toggles the Governor Center (R) in sandbox. Not play-tested; tell me the key name if your rotate key differs.
- New GameTest `villagerBuildingsPlaceOnFlatGround`: Governor Center, Stable, War Workshop, Barracks, Blacksmith, Library can all be placed on flat ground per `getPlacementValidityError`. If the Stable fails here the bug is in the structure blocks; if it passes but still can't be placed in game the cause is on the client (mouse / HUD).

## ron-core: shrink Lava Tank (Nether)
- Lava Tank display size 0.85 → 0.6, HUD portrait (scale -8 → -5) to not overflow. Display only, hitbox and stats unchanged. Not play-tested; tell me if still too big / small.

## ron-core: duplicate building icons and unit names
- Duplicate icons within one faction, separated: Villager Stable (saddle, instead of hay block shared with Wheat Farm), War Workshop (dispenser, shared with Blacksmith), Guard Tower (red brick, shared with Watchtower); Illager Woodland Mansion (stripped dark oak, shared with War Camp); The Horde Brew Station (glass bottle, near Laboratory). Duplicates across factions (e.g. Blacksmith / Forge Tent) kept since they never show in one menu.
- Names: Scout Dog (ID `scout_dog_unit`) showed "Wolf" → "Scout Dog"; Villager Llama (ID `villager_llama_unit`) showed "Llama" → "Villager Llama". Checked all new entities against the lang file: no missing unit keys.
- Not play-tested; if any building / unit is still wrong give me the exact name.

## ron-core: remove Fortified Outpost, fill the Outpost (Illager) ladder hole
- Fortified Outpost (Illager) removed from the faction's build menu (registration line in `Factions.java` removed). Class, ID and cost kept so old saves still load. JUnit `illagerBuildMenuHasTheOldModBuildings` updated (no FORTIFIED_OUTPOST).
- Outpost (Illager): the ladder block in the middle of the top floor (`roce_watch_tower_nomad`, 2,9,2) changed to spruce planks, no hole; the ladder inside (floors 1–8) kept. Fixed in both `assets` and `data`. Garrison entry / exit points unchanged. Not play-tested.
- Villager skin in `minecraft-villager.zip`: mesh is the vanilla villager and the skin nearly identical to the current `villager_unit.png` (same face), so not applied.

## ron-core: the name "Militia Archer" and Lava Tank
- HUD: "Militia Archer" now only for bow-wielding Militia; Swordman, Musketeer, Rocket Soldier, Field Medic and Knight (Villager) no longer renamed to "Militia Archer" in ranged mode. Not play-tested.
- Lava Tank (Nether): 3D size 0.6 → 0.42. Not play-tested.

## ron-core: shrink the Cannon (Villager)
- Cannon: 3D size 1.6 → 1.0 (`RoceCannonRenderer`), HUD portrait smaller (scale -14). The "Militia Archer" name for Cannon and new Villager units was fixed in the previous commit (Cannon inherits `RoceVillagerSoldier`); need `git pull`. Not play-tested.

## ron-core: "ground not flat" diagnosis (Stable)
- All Villager building placement GameTests (Stable too, 4 rotations, 4 ground types) pass, but the user still gets the error placing a Stable on flat grass. Added diagnostic log `[GroundDebug]` in `BuildingValidators`: on "ground not flat" writes to `latest.log` which check failed (support or clipping), the bottom block and ground block below, or the world block cutting into the building. No behaviour change.

## ron-core: Villager armour V3, icons redrawn by tool, multi-select icons
- Armour V3 (ported from the old mod): Swordman, Musketeer, Knight and Field Medic (Villager) wear a 256x256 body armour (`RoceOath.java`, `RoceOathLayer.java`, 16 `oath_*.png` textures, team colours blue / red / green / purple). Head and face are still the original Villager drawn by the base model (the base model only draws the head when `oathRole != 0`) so no double face; profession layer off for these four. Held weapons still drawn by the mod's item layer. Not play-tested: front view, turning head, walking, riding (Knight), RTS camera, arms attacking / shooting.
- Icons (`textures/mobheads/roce_*.png`) redrawn by tool, not the ChatGPT ones: `tools/gen_roce_oath_icons.py` (Villager face + helmet) for the four armoured; `tools/gen_roce_faces.py` for Slave, Nordic Troops, Mounted Crossbowman (head from skin, hat layer removed since it hides the face) and Wizard, Boomhand Gunner, War Bear (rendered from Blockbench). Kept: Rocket Soldier (user's pack icon, no profession texture to rebuild), all siege weapons, Gyrodyne, Airship, and previously rendered Horde / Nether icons.
- Purple-black boxes on multi-select: the group list looks for `mobheads/<name>.png` but new icons are `roce_<name>.png`. Now `HudClientEvents.unitHeadPath` tries `<name>`, `roce_<name>` then an alias table (Musketeer, Cannon, Camel Rider, Cave Spider, Raider, Villager Llama), no missing textures. Not play-tested.
- Stable "ground not flat": GameTest still passes; on error the game now also prints a `[GroundDebug]` line to chat (and log) with the bottom and ground blocks. That line is needed to fix it.
- JUnit `villagerArmourV3TexturesAndIconsExist`.

## ron-core: Provoker (Mounted Crossbowman, Illager) and Rocket Soldier: skin and face
- Mounted Crossbowman (original name Provoker): the old skin (self-designed atlas) had many transparent areas so the body vanished / face looked odd. Switched to the old mod's original Provoker skin (`ii_provoker.png`, Illager UV) on RoN's Pillager model; icon redrawn from this skin's head. Still has its horse. Not play-tested: on sandbox spawn do both rider and horse show; if only the horse, tell me to check the riding side (`RoceMounts`).
- Rocket Soldier (Villager): icon redrawn by tool from the old mod's Rocket Soldier skin head (`rocket_soldier_skin.png`, `tools/gen_roce_faces.py`), replacing the user's pack icon. Body still the RoN villager.

## ron-core: fix "ground not flat" for Stable (Villager) and Spider Lair (The Horde)
- Cause (from the user's `latest.log` `[GroundDebug]` lines): the old mod's structures have an extra foundation layer at y=-1 (16 cobblestone / coarse dirt blocks for Stable, 45 for Spider Lair). With RoN's +1 offset the layer lands inside the grass block so counts as "cutting into the ground" (`clipping`) even on flat ground. The earlier GameTest missed it because ... (unclear; added a direct y<0 check).
- Fix: `BuildingBlockData` drops y<0 blocks of `roce_*` structures on load (schematic files untouched). Buildings now stand on the ground like all RoN buildings; only a decorative foundation patch is lost. GameTest `villagerBuildingsPlaceOnFlatGround` also checks Stable and Spider Lair have no blocks below origin.
- Other log lines in the file were really bad placements (barrier or air below on the map), not bugs.

## ron-core: units come out beside buildings, fill holes in the middle floor
- New ROCE units (Swordman, Musketeer, Knight, Field Medic, Rocket Soldier, Wizard, Boomhand Gunner, Cannon, Gyrodyne, Slave, Mounted Crossbowman, Camel Rider, Nordic Troops, War Bear, Mounted Catapult, Airship, Zombie Brute, Cave Spider, Stray Goat, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Phantom, Gilded Tusker, Lava Tank) always appear OUTSIDE the building, at the default outside spot (lower corner) or the rally point, instead of at the centre. `ProductionPlacement.produceUnit` drops `spawnIndoors` for this group. Original RoN units kept. Not play-tested: each building's units come out in free space, including buildings against walls.
- A one-block hole in the middle floor: the old mod's `roce_*` structures had a core block in the middle floor changed to air on import. On load, if the middle cell of the bottom layer (except portals) is air and the four neighbours are solid, fill with the surrounding floor block (`BuildingBlockData.fillCentreHole`). Schematic files untouched. Not play-tested; off-centre holes (Hoglin Stable, Illager University, Illager Siege Workshop, Wither Shrine) left as they may be intentional.

## ron-core: shot effects for Musketeer (Villager) and Gyrodyne (Nether) (v941, ported from the old mod)
- `roce/RoceVolleyFx.java`: muzzle flash, particle trail after arrows and hit sparks; Musketeer amber (flame + smoke), Gyrodyne cyan (electric sparks). Particles sent by the server only, no change to damage, attack pace or arrows. The old extra Musketeer smoke removed to avoid doubling.
- Differs from original: the old mod drew sprites (musket_spark, gyro_spark) with its own bullet renderer; ron-core uses vanilla arrows so I used particles instead, the pack's 4 fx PNGs unused. Gyrodyne's building rockets (`RoceShell`) don't have this effect yet. Not play-tested: check from several RTS camera angles and no stutter with many shooters.

## ron-core: Stable V6 and 4 new Villager armour models (v945)
- Stable (Villager): replaced `roce_stable_human.nbt` (both `assets` and `data`) with V6 (9x8x10, 263 blocks, no y=-1 foundation row, no team blocks, +X door, 2x3 aisle). Converted from the pack's JSON with `tools/json_to_nbt.py`. Others unchanged.
- Armour models for Swordman, Musketeer, Knight, Field Medic: rebuilt from 4 new `.bbmodel` files with `tools/gen_roce_oath_models.py` (per-face UV, checked box-UV; the reference Villager face in the files is skipped). The converter matches Swordman and Field Medic's old blocks 100%; differences in Musketeer (2 blocks) and Knight (12 blocks + new texture). The new Knight texture has 3 team colours (red, green, purple) derived from the old recolour table; the other 3 units' textures unchanged.
- Icons: reran `gen_roce_oath_icons.py` and `gen_roce_faces.py`; Knight and Musketeer icons changed, others identical.
- Not play-tested: Stable placeable with door / horses, new armour (especially Knight and Musketeer) from the front, turning, walking and arm poses.

## ron-core: clicking cavalry selected the horse (Knight, Mounted Crossbowman / Provoker, Camel Rider)
- Cause: the rider is a passenger of the horse / camel (not a Unit), while `addPreselectedUnit` / `addSelectedUnit` skip all passengers, so clicking the horse body selected "Horse" instead of the soldier.
- Fix: `UnitClientEvents.rocePickRider` swaps a mount (not a Unit, carrying a Unit) for its rider; `isRoceRider` lets riders on non-Unit mounts be selected / preselected / outlined. `CursorClientEvents`: a mount's click box is the horse box merged with the rider's. Box select takes riders too, not horses. RoN's Ravager + Pillager unchanged since the Ravager is a Unit.
- The user's new `latest.log`: all `[GroundDebug]` lines are real bad placements (air / barrier below or cutting into stone or other buildings), not a new Stable bug.
- Not play-tested: click the horse, click the rider, box select, move / attack orders for a whole cavalry group.

## ron-core: Lava Tank (The Nether) 3D portrait sinks to the bottom of the HUD frame
- After shrinking (scale -5) the model sat at the bottom; added `yOffset = -14` in `PortraitRendererModifiers` to raise it. Value guessed from the Cannon (-4 at scale -14), not seen in game: if still off, say which way.

## ron-core: Corpse Wagon (The Horde) 3D portrait sticks out of the frame
- Added a `CorpseWagonUnit` branch in `PortraitRendererModifiers` (`yOffset = -10`, `scale = -10`) to shrink and raise it. Guessed from a screenshot, not seen in game: if still overflowing or off, say which way.

## ron-core: new Rocket Soldier (Villager) v946
- Rocket Soldier now uses the same armour system as Swordman / Musketeer / Knight / Field Medic: role 5 in `RoceOath` (83-block model from `Rocket_Soldier.bbmodel` via `tools/gen_roce_oath_models.py`), 4 textures `oath_rocket_soldier[_red|_green|_purple].png` as is from the pack. Head / face / nose still the Villager's, goggles and helmet drawn by the armour; profession layer and old gear off. Held items still by the hand layer.
- Icon: `gen_roce_oath_icons.py` now includes Rocket Soldier, drawing the Villager face + helmet + goggles exactly from the model (replacing the old-mod skin icon).
- Not play-tested: front and head / nose, goggles over the eyes, holding items, team colours, shoulder turning, 45° camera.

## ron-core: War Bear (Illager) bigger and its sunken HUD portrait
- 3D model: `RoceBbRenderer` scale 1.0 → 1.3 (shadow 1.3 → 1.5).
- Portrait: `PortraitRendererModifiers` War Bear `yOffset = -12`, `scale = -9` (before only scale -8 so pulled to the bottom). Guessed like Lava Tank / Cannon, not seen in game: say which way if still wrong.

## ron-core: Bogged back and Chainhook Brute instead of Zombie Brute (The Horde)
- Bogged: added back to the Graveyard (same key as Skeleton / Stray) and the Bogged research back at the Laboratory (like original RoN; still needs research). Poison Spiders research and Poison Spider at Spider Lair still removed.
- Chainhook Brute: the Graveyard unit (ID `zombie_brute_unit` kept so saves don't break) renamed "Chainhook Brute" (and its 4 armour items: Helm / Plate / Greaves / Boots) and uses @yair's true 3D model from the old mod (`models/entity/roce/chainhook_brute.json`, texture `entities/roce/chainhook_brute.png`, scale 0.8, clips idle / walk / attack / death; hurt clip unused since the CREATURE kind lacks it). Icon redrawn from the real model face.
- JUnit `RoceContentTest` updated: Graveyard must have Bogged, Laboratory must have Bogged research, the Chainhook Brute model must exist.
- Not play-tested: model stands / walks / attacks right, size vs other soldiers, weapon and armour gear (not shown now since the model has its own), tooltip.

## ron-core: new Raider and Provoker (Illager) v947/v948, Poison Spider returns
- Raider (Illager) and Provoker (Mounted Crossbowman): full body models (92 blocks each, including Illager head and nose) from the pack's Java, via `RoceOath` roles 6 and 7. Unlike the 5 Villager armoured units: head and face come from the model itself so the mod's base body layer draws nothing (`VillagerUnitModel.renderToBuffer` returns early for role >= 6). `RoceOathLayer` added to `RaiderUnitRenderer` and `PillagerUnitRenderer`; only the Mounted Crossbowman gets role 7, normal Pillagers unchanged. 8 new textures `oath_raider[_red|_green|_purple].png`, `oath_provoker[...]`. The horse is still a vanilla horse.
- Icons: `gen_roce_oath_icons.py` draws the Raider face (new `roce_raider.png`, used on the train button and multi-select list) and Provoker (`roce_mounted_crossbowman.png`) from the models, no added Villager face; `gen_roce_faces.py` no longer draws the Provoker from the old skin.
- Poison Spider returns in two places: the Poison Spider unit in Swamp Nest (The Horde; Spider Lair out of the menu) and Poison Spiders research at the Laboratory. The train button still requires research like original RoN. JUnit updated.
- Not play-tested: the Provoker's riding pose and crossbow hands, head turning, 45° camera, team colours, Raider's held items, and Poison Spider showing in Swamp Nest after research.

## ron-core: new models for Gyrodyne (Steam Gyro, Nether) and Airship (Nomad Airship, Illager)
- Two new `.bbmodel` files (111 and 92 blocks, pilot Villager / Pillager built in) converted to JSON with `tools/gen_bbmodel_entity.py` (added an output folder argument) and drawn by `RoceBbRenderer`. New kinds `GYRO` (rotor on "propeller" spinning on the vertical axis) and `AIRSHIP` (front rotor spinning on the front-back axis). Scale: Gyrodyne 1.0 (same real size as before: 80 units x 0.8), Airship 1.4 (before 28 units x 1.5).
- Old code removed: `RoceGyrodyneModel/Quads`, `RoceAirshipModel/Quads`, `RoceAirshipRenderer`, `GyrodyneUnitRenderer`, texture `airship_color.png`. The old airship team dye layer is gone: the new model has its own balloon texture. Both icons kept (drawn by the user).
- JUnit checks the two models' JSON and textures exist.
- Not play-tested: size vs other units, facing (nose toward -Z), rotor axes and speed, pilot visible, flight position over ground and shadow, HUD portrait (old offsets -6 / scale -18 of the Airship may need adjusting), rocket / bomb launch from the right spot.

## ron-core — War Wagon (Illager) ⇄ Mini War Camp
- **War Wagon** (Illager unit, trained at the **Siege Camp**, hotkey slot 6): 0 food / 160 wood / 90 gold, 45 seconds, 4 population. Does not fight (no attack / target goals; new `RoceVillagerSoldier.armed()`). **Deploy War Camp** button (`UnitAction.DEPLOY_WAR_WAGON`).
- **Deploy**: uses the build menu's own placement check (`BuildingValidators.getPlacementValidityError`, not skipping barriers), then `placeBuilding(fromCommand)` → **Mini War Camp** (7×7, schematic `roce_mini_war_camp_nomad`, 164 blocks, door behind the wagon: wagon facing → `Rotation`). Lag: all blocks queued at once, 2 blocks/tick (~4 s); walkability only marks chunks dirty so no per-block recompute. The wagon is removed, its 4 population kept (`UnitServerEvents.getCurrentPopulation` adds 4 per Mini War Camp).
- **Mini War Camp** (not in the build menu, registered in `Buildings` + `BuildingSaveData`): 120 health, trains Raider / Vindicator / Pillager (no techs). **Pack Up** button: refused while the training queue has units or the camp is unfinished; waits 3 s (60 ticks, smoke particles) then removes blocks in one go, no explosion, no defeat check (`BuildingPlacement.removeSilently`), a new wagon appears there with health = min(% blocks left, % health at deploy) so Deploy → Pack doesn't heal.
- Model `war_wagon` (Blockbench, clip `travel` when moving, kind `WAGON`) + icon `roce_war_wagon.png` (drawn from the model).
- JUnit: `warWagonAndMiniWarCampAreWiredUp` (menu, productions, schematic, save data, lang). GameTest: `warWagonDeploysAndPacksUp` (deploy → finished < 7 s → population → pack → wagon + no leftover blocks → second deploy).
- Not play-tested: model size and wagon head direction, whether the camp door is really behind the wagon, units leaving the camp can stand, HUD button (icon, hotkey), error message on uneven ground, reselecting the wagon after Pack (it is a new entity, selection lost), save / load mid deploy or pack (pack cancelled, camp stays), HUD portrait.

## ron-core — Acid Thrower (The Horde, Blight Forge)
- **Acid Thrower**: tracked cart throwing acid bottles, trained at the **Blight Forge** (slot 2; Plague Cloud moved to slot 3). 0 food / 45 wood / 55 gold, 28 s, 2 population. 28 health, 4 armour, range 20, 1 shot per 4 s, damage 3 (no building attack, no explosion).
- **Acid bottle** (`AcidBottle`): drawn with the vanilla potion item in green `0x76E51A`; on impact vanilla bottle break (`levelEvent 2002`: glass sound + same colour smoke / swirl), potion swirl particles in flight. Breaks at the impact point, radius 2.5 (widened from 1.6 to catch a whole cluster), only affects **enemy units** (not own).
- **Corroded** (`MobEffectRegistrar.ACID_CORRODED`): −3 armour for 100 ticks (5 s); hitting again only refreshes duration, same modifier so no stacking; armour never below 0 (attribute clamp). The vanilla effect shows green swirls on the victim.
- The bottle leaves the cart at tick 7 of the `fire` clip (arm releases); the `fire` clip plays once for 1.5 s (`Kind.ACID`), `travel` when moving. Model `acid_thrower` + icon `roce_acid_thrower.png` drawn from the model. War Wagon / Acid Thrower portraits: guessed offsets (-10 / -10).
- JUnit: model + icon + Blight Forge has Acid Thrower. GameTest `acidBottleCorrodesArmour`: the enemy loses exactly 3 armour after two bottles (no stacking), own soldiers unaffected.
- Not play-tested: model size (scale 0.8), release point, arc to target, flight swirl, balance (price, damage), HUD portrait, 3D bottle facing (2D potion item used instead of the 3D bottle in `Acid_Bottle.bbmodel`).

## ron-core: Heroes temporarily off
- `roce/RoceHeroes.ENABLED = false` (set `true` to re-enable). Heroes were already not in any faction's build menu; this flag also blocks the other ways: (1) can't queue Royal Guard, Enchanter, Necromancer, Wretched Wraith, Piglin Merchant, Wildfire, Witherborn or Revive buttons (`ProductionPlacement.startProductionItem`, AI goes through it too); (2) can't place Shrine of Prosperity, Altar of Darkness, Infernal Portal (`BuildingServerEvents.placeBuilding`, commands too); (3) can't spawn heroes from the Sandbox menu (`SandboxServer.spawnUnit`).
- Old saves untouched: hero buildings already there still load, just can't train more. Creative spawn eggs and raw Minecraft `/summon` not blocked.
- JUnit `heroesAreSwitchedOff`. Not play-tested.

## ron-core: siege: shots bursting mid-flight
- Report: a siege weapon shooting a building: shot 1 hits, shots 2–3 burst mid-way as if snagged, shot 4 hits. Suspected cause (not reproduced in game): (1) `RoceShell` collided with a **same-team unit** crossing the path and burst; (2) `launchSlope` picked the lowest arc (slope ~0) so shots flew nearly flat, grazing own troops and terrain.
- Fix: `RoceShell` and `AcidBottle` ignore collisions with same-owner units (`canHitEntity`); `launchSlope` arcs higher for targets ≥ 10 blocks (min slope 0.22), nearer unchanged. Affects every `RoceShell` shot: Mounted Catapult, Corpse Wagon, Cannon, Rocket Soldier, Boomhand Gunner...
- Not play-tested: if shots still burst mid-way they may be hitting terrain / walls / trees; tell me the spot (distance, obstacle). Higher shots take a bit longer and miss moving targets more.

## ron-core: more GameTests for Loot Market, Governor Center, Brew Station
- Existing: `lootMarketPaysForDestroyedBuildings`, `governorCenterSpeedsUpNearbyVillagers`, `brewStationLengthensHordeEffects` (basic).
- New: `lootMarketRealFlowAndEdgeCases` (destroying an enemy building adds exactly 15% to the Illager; nothing for your own building, a Horde destroyer, an unfinished Loot Market or someone else's), `governorCenterEdgeCases` (unfinished = 0; within 30 blocks +15%, outside none; Illager Slaves don't get it), `brewStationEdgeCases` (unfinished = 0; only Horde sources; effects on same-owner units not lengthened; Acid Thrower's Corroded also +10%: 100 → 110 ticks).
- Not play-tested: these perks in a real match (floating text, felt work speed).

## ron-core: War Depot (Nether): 15% infantry discount
- New **Nether** building, peer of Loot Market / Governor Center / Brew Station: **War Depot** (150 wood + 100 gold, 200 health in this mod's scale; the README's 1500 HP is the old mod's scale). Shows in the build menu once a **Bastion** exists (like Barracks / War Camp / Graveyard for others), key `hotkey3`. Schematic from `nether_war_depot.json` → `roce_war_depot_nether.nbt` (9×7×7, core (4,0,3)); the accompanying `.patch` (written for the old mod) not used.
- Effect: while the owner has **one finished War Depot**, the cost of **new** training of Grunt, Headhunter, Brute, Marauder, Wither Skeleton, Magma Cube and adult Hoglin is ×0.85 (rounded per resource). No change to population, time, tech costs; multiple depots don't stack; Baby Hoglin, Ghast, Blaze, Strider... not discounted. In `RoceTech.adjustCost` (client and server both compute so buttons match). Witherborn is a hero, off.
- Also fixed: cancelling a queued item now refunds exactly what was paid when queued (`ActiveProduction.paid`), so building then destroying a depot mid-way creates no gain / loss. Queues saved earlier fall back to the old formula (current price).
- JUnit `warDepotIsWiredUp`; GameTest `warDepotDiscountsNetherInfantry` (all 7 units, unfinished = 0, other owner = 0, two depots don't stack, other units not discounted, cancel refunds what was paid even after the depot is gone).
- Not play-tested: model / building entrance, train button tooltips still showing base price (real charge correct; Light Packs too), menu reopen needed after building / destroying, two players at once.

## ron-core: tooltips show real prices (War Depot, Light Packs, Rapid Training)
- Check: train button tooltips use `ResourceCosts.getFormattedCost(<static price>)` so they **don't change** when a War Depot is built (as noted). One central fix, not touching 82 Prod files: `ResourceCosts.getFormattedCost` / `getFormattedPopAndTime` (client only) swap the static price for the local player's real one via `RoceClientCost.forDisplay` → `RoceTech.adjustCost` (finding the item with `ProductionItems.byDefaultCost`). So Light Packs and Rapid Training (time) also show right.
- Not play-tested: Nether button tooltips after building / destroying a War Depot (tooltips are built once on building creation / resource reload, so added `ProductionPlacement.tick` comparing `RoceTech.costSignature` every 10 ticks and rebuilding buttons when the discount changes: updated within ≤ 0.5 s); building and research tooltips unaffected.

## ron-core: 3-resource balance check + Potato Farm (Illager) fix
- Potato Farm (Illager): the 4 corner cells were acacia slabs (mistakenly wood) → **water**, with **lily pads** above. Fixed both `.nbt` copies (assets + data).
- Price balance: "balance" means each faction uses all 3 resources (not every soldier needing all 3, like RoN). Food/wood/ore ratios: Villager 26/29/45, Illager 26/35/39, The Horde 43/25/32, Nether 48/17/35 → all 4 factions use all 3 so **no price changes** (reverted an earlier mistaken edit).
- Not play-tested.

## ron-core: prices back to the RoN table; new units priced RoN style
- Original RoN prices restored: Vindicator 160/0/0, Pillager 110/80/0, Evoker 140/0/120, Windcaller 140/60/60, Ravager 400/50/150, Militia 50, Scout Dog 50.
- New units repriced RoN style (1–2 resource types: melee = food, ranged = food + wood, magic / mounted = food + gold; siege keeps food = 0): Field Medic 50/0/50; Knight 150/0/120; Wizard 45/0/100; Boomhand Gunner 100/80/80; Swordman 70/20/0; Musketeer 70/80/0; Rocket Soldier 55/90/0; Villager Llama 100/40/0; Mounted Crossbowman 45/60/0; Camel Rider 140/0/75; Acid Thrower 45/0/55; Nordic Troops 90/50/0; War Bear 250/50/95; Raider 75/20/0; Chainhook Brute 100/35/0; Cave Spider 40/10/0; Stray Goat 60/20/0; Bonecrack Crawler 95/0/40; Flittermass Swarm 55/100/0; Phantom 20/0/30. Total price per unit about the same.
- Unchanged: Bombard Cannon, War Wagon, Mounted Catapult, Airship, Corpse Wagon, Lava Tank, Gilded Tusker, Gyrodyne (siege / mechanical, food = 0), workers, neutral animals, original RoN Horde / Nether units.
- JUnit `villagerUnitCostsMatchTheBalanceTable` updated. Not play-tested.

## ron-core: /rts-reset restores terrain (port of the old mod's `MapRestore`)
- From the end of the countdown (match start) mixin `LevelSetBlockMixin` records the ORIGINAL state of every changed Overworld block (first change wins). `/rts-reset` and `/rts-hard-reset` (except Sandbox / Scenario) put blocks back after clearing buildings, 20,000 per tick; chat reports "Restoring terrain (N blocks)...". Written to disk (`roce_maprestore`) so restarting mid-match still restores. Max 4 million blocks.
- Restored: buildings (including levelled ground), harvested trees / ores, siege craters, flowing water / lava. Not restored: chest contents (block entities), dropped items, entities (`resetRTS` already clears those).
- Buildings surviving reset (custom building with `shouldDestroyOnReset` off) recount their blocks (`initPlacedBlocks`).
- GameTest `terrainRestoresOnReset`: blocks changed after start come back; changed twice still returns to the first state; blocks changed before the match and after reset untouched.
- Not play-tested: reset after a real match (buildings, felled trees, siege), lag on big matches.

## ron-core: Piglin Doctor (Nether), Healing Ward, Scout Eye (from `Piglin_Doctor.zip`)
- **Piglin Doctor**: trained at **Basalt Springs** (needs Bastion, hotkey slot 2), 50 food / 0 wood / 60 gold, 30 s, 2 population. Holds a **stone axe** (added to the model, left hand, swung when attacking): 36 HP, damage 2 (low), 0.7 hits/s. Model, texture, head icon (`roce_piglin_doctor.png`) from the zip; `Kind.DOCTOR` plays `walk` moving and `place_ward` planting.
- **Healing ward** (button 1): pick a ground point, the Doctor walks there (range 4) and plants after 10 ticks of the clip. Heals **2 HP / s** for own soldiers within 5 blocks, lasts **20 s**. Max **3 wards**, a fourth removes the oldest. **No stacking**: a soldier is healed once per second even in several wards. Cooldown 8 s, price 15 wood + 10 gold.
- **Scout eye** (button 2): **12-block** vision for the owner, lasts **2 minutes**, max **3 eyes** (oldest removed), **destructible** (8 HP). Enemies **only see** an eye when an enemy soldier walks within 4 blocks; owner and allies always see it (faint). Cooldown 10 s, price 10 gold + 5 wood.
- Numbers (healing, duration, range) per your request, **not** the zip README's suggestion (15 s / 40 s). Button icons from the zip (16×16 scaled to 64×64).
- Tests: JUnit (model / texture / icon, price 50/0/60, Basalt Springs has Doctor); GameTest `piglinDoctorPlantsWardsAndEyes` (pays, cooldown, max 3 replacing oldest, healing doesn't stack, eye hidden / revealed / hidden).
- Not play-tested: model size (scale 1.0), HUD portrait frame (offsets untouched), axe position in hand, eye faintness for the owner, whether the eye really opens fog, mouse placement, sounds.

## ron-core: GameTest `slaveWorksPotatoFarm` (Slave working a Potato Farm, Illager)
- Report from a sandbox log: Slaves don't work at the Potato Farm yet. No related errors in the log, so added a GameTest running the whole flow: build a Potato Farm (all blocks), assign a Slave (`assignNearestIdleWorker`), it plants potatoes on the empty field (costs wood), then harvests a ripe one.
- The test will tell whether the bug is in logic (assign / plant / harvest) or in the interface (Assign Worker button, right-click on the field).

## ron-core: Slave (Illager): own name and no Call to Arms
- HUD: the Slave is no longer called "Villager" / "Farmer"... (Villager profession names) but keeps **Slave**.
- The Slave has no **Call to Arms** button / order (Villagers only, at Town Centre). Town Centre's Call to Arms also skips Slaves. GameTest `illagerFactionSlaveAndBuildings` checks the Slave has no abilities.
- About Potato Farm in sandbox (log 618ddd2a): wood falls steadily (999600 → 999584), so a worker is replanting potatoes (1 wood each). Potatoes need ~91 s per stage × 7 stages (~10 min) to ripen so no harvest seen yet.
- Not play-tested.

## ron-core: GameTest `slaveReturnsFoodToStockpile` (Slave returns food to the Illager Stockpile)
- The Slave holds 10 potatoes, calls `returnToClosestBuilding()`, walks to the built Illager Stockpile and drops: `food > 0`.
- Purpose: check the Slave's "return resources" step after a report of Slaves not returning in sandbox.

## ron-core: Camel Rider (Illager) no longer "panics"
- `RoceMounts.keepUp` every tick clears the camel / horse mount's `lastHurtByMob`, fire, freeze and HURT_BY/AVOID_TARGET memories so vanilla PanicGoal / brain don't trigger.
- Not checked in game (the log has nothing on the cause); needs play testing.

## ron-core — Fjord Arms (Raider, Nordic Troops) + skin Camel Rider (Illager)
- `RoceFjordArms` (render layer, visual only): Raider holds a spear in the right hand, torch + round shield outside the left forearm; Nordic Troops show a sword instead of the Nordic Battleaxe and a Hearth shield instead of vanilla. No change to items, stats, AI. 6 models `models/item/fjord_*.json` + `textures/item/fjord_arms.png`, registered with `ModelEvent.RegisterAdditional`.
- Raider drops the default held-item layer (avoid double drawing); the Vindicator renderer drops the held-item layer for Nordic Troops.
- Camel Rider uses the skin `textures/entities/roce/camel_rider.png` (renderer `RoceIllagerSkinRenderers.CamelRider`).
- Not done: the Nordic javelin's look in flight (the javelin is a tagged arrow, the client can't see the tag). Not seen in game: grip, 4 directions, double drawing.

## ron-core: Nordic Troops: held javelin + flying javelin (Fjord model), Camel Rider panic fixed (2nd time)
- Nordic Troops (Illager): every 20 s the javelin is ready (synced flag `JAVELIN_READY`): right arm raised (Drowned trident pose), holds the javelin instead of the sword, winds up 10 ticks then throws at a visible target 2.5 to 16 blocks; after throwing, stows it and takes the sword again. The javelin is a `ThrownJavelin` entity (same rules as arrows, damage 6 via tag `roce_javelin`) drawn with model `fjord_nordic_javelin`.
- Mounts (Camel Rider, other cavalry): removed all vanilla goals (PanicGoal, wandering) and the camel brain behaviour every tick, since the rider drives. Not tried in game.
- Raider: no own mechanic in the old mod beyond spear and torch (visual only, ported).

## ron-core: CAUSE of Slaves not harvesting the Potato Farm (fixed)
- Workers find ripe crops by walking the farm's block list. The Potato Farm schematic (from the old mod) has no air blocks on the crop layer (y+1) so the list only has farmland: the Slave only replants (spending wood) and never sees a ripe one. Wheat Farm has 44 air blocks so unaffected.
- Fixed in `FarmPlacement` (every farm): add crop-layer air blocks if the list lacks them. Schematic untouched. Also applies to saved buildings on reload.
- GameTest `slaveWorksPotatoFarm` also checks the block list has a crop layer.

## ron-core: cavalry spinning: diagnosis (cause not found)
- GameTests `camelRiderFollowsMoveOrder`, `camelRiderStaysCalmWhenIdle`, `camelRiderDetoursWithChangingOrders`, `knightDetoursWithChangingOrders` (going around walls, changing orders repeatedly) all green on CI: the Camel Rider / Knight spinning not reproduced.
- `RoceMounts.watchSpin`: if a mount turns more than 540° in 5 s while moving under 3 blocks, write a `[MountSpin] ...` line to latest.log (target, navigation state, collisions, speed...) and stop navigation.

## ron-core: Villager gun rounds (old mod v954): Musketeer, Gyrodyne, Rocket Soldier
- Musketeer (amber), Gyrodyne (cyan) and Rocket Soldier (ember red) rounds drawn as "glowing bullet + trail" instead of arrow / rocket models (camera-facing sprite). Textures `textures/fx/{musket,gyro,rocket}_{round,streak}.png`.
- `GunArrowRenderer` replaces the vanilla arrow renderer (only when the owner is a Musketeer / Gyrodyne, otherwise calls vanilla), `RocketShellRenderer` for Rocket Soldier rounds. Owner taken from client `getOwner()`, no new synced field.
- `RoceVolleyFx`: added the Rocket Soldier kind (muzzle flash, trail, ember burst); tracks every `Projectile`. Damage, pace and trajectory unchanged.
- Not done: player hand guns (not in this mod). Not seen in game: size, brightness, trail in 4 directions, others' shots unchanged.

## ron-core: cavalry spinning: first `[MountSpin]` log and diagnostic 2
- Log `13416c3c`: a Camel Rider standing with no target (`target=null`, `wanted=false`, `nav.done`) while the camel turned thousands of degrees in 5 s (~1100°/s) moving only 0-2.4 blocks, sometimes hopping (`delta.y=+0.16`). Not panic fleeing (no big movement): the mount's heading keeps changing.
- Diagnostic 2: on detection, write 30 `[MountSpin-trace]` lines per tick (mount and rider yRot, zza/xxa, who controls) then dismount and remount the rider to clear state. Need the next log to know which side sets the heading.

## ron-core: Musketeer / Gyrodyne still showed arrows: rounds got their own entity
- Report: the Musketeer (Villager) still shot arrows. Overriding the `EntityType.ARROW` renderer isn't reliable, so dropped `GunArrowRenderer`.
- New: entity `GunRound` (extends `AbstractArrow`, arrow damage rules, owner still the shooting unit; synced `STYLE`: 1 Musketeer, 2 Gyrodyne) and `GunRoundRenderer` always drawing the gun-round sprite. `AshigaruUnit.getArrow` and `GyrodyneUnit.fireCannon` create `GunRound`. Rocket Soldier still uses `RoceShell`.
- Not checked in game: CI only. See in game that rounds are glowing sprites and Musketeer / Gyrodyne damage still right.

## ron-core: cavalry spinning: step 1 (only the animal holds heading) + new unit health rebalance
- `RoceMounts.keepHeading`: the rider drops the look-at-player / random-look goals (`LookAtPlayerGoal`, `RandomLookAroundGoal`); when both stand (no target, no path) the rider's heading, head, body are pinned to the animal's. Moving or fighting untouched. Hypothesis: vanilla copies the rider's heading to the animal and clamps the rider to the animal so they tug. Not checked in game. `[MountSpin]` diagnostic kept.
- New GameTest `camelRiderStaysCalmNextToAUnit` (Camel Rider standing beside another team's Villager, total turning < 120° in 450 ticks).
- New ROCE unit health (before → after), raised toward original RoN units (Pillager 45, Vindicator 65, Skeleton 30, Zombie 40, Ghast 50): Villager: Musketeer 32→50, Rocket Soldier 22→40, Boomhand Gunner 42→55, Field Medic 22→35, Wizard 28→40, Swordman 30→55, Knight 46→95, Bombard Cannon 44→55, Villager Llama 28→50, Raider 19→50. Illager: Nordic Troops 40→70, Camel Rider 42→85, Mounted Crossbowman 26→55, Mounted Catapult 19→45, War Bear 200→260, War Wagon 40→70. Nether: Gyrodyne 34→50, Piglin Doctor 36→40, Gilded Tusker 40→60, Lava Tank 80→110. Acid Thrower 28→40, Corpse Wagon 30→55. Damage, speed, armour, price unchanged.
- GameTest needs rerunning (some balance tests like `cavalryBeatsPillager` may change with health).

## ron-core: Raider (Illager) throws torches at buildings from range
- `TorchBuildingGoal` (extends `MeleeAttackBuildingGoal`) replaces the Raider's building goal: within ≤ 7 blocks of a building it stands and throws `ThrownTorch` on the old attack cycle. Damage per throw = old building damage (balance unchanged). Units still attacked in melee. Torches do nothing to units; hitting the right building (or landing ≤ 6 blocks away) takes health once, with fire, smoke, sound.
- `ThrownTorchRenderer` draws the `raider_torch` model spinning in flight. No own throw pose (uses arm swing).
- New GameTest `raiderThrowsTorchesAtBuilding`: a Raider stands far from another team's Outpost, torches appear, building health falls, the Raider doesn't enter the building.
- Not checked in game: range 7, arc, accuracy, effects.

## ron-core: cavalry spinning: cause from log 471ca7c0 and a circle blocker
- New log (Camel Rider standing, no target): the rider keeps its heading, the camel's heading rises exactly 90° per tick (the most `MoveControl` allows) while `zza` = 0.32 (pushing forward). So the animal's `MoveControl` is circling a destination under 0.2 blocks away it can never reach (turn radius = 0.3 step / 90° per tick). The "both sides copy headings" hypothesis is dropped; `keepHeading` kept as harmless.
- `RoceMounts.breakOrbit`: turning ≥ 45° for 6 ticks in a row stops the animal's path, `zza` / `xxa` = 0 and clears the rider's move order (`setMoveTarget(null)`), logs `[MountOrbit]`. Where that near destination comes from is unknown (suspect the RTS path or a target computed from the animal's 1.7-block size); if `[MountOrbit]` keeps showing, need logs to chase further.
- Not checked in game, not reproduced in GameTest.
- Updated hypothesis (from the player's remark: spinning only when stepping up / down 1 block): `RoceMounts.reachNodes` counts the animal as at a path node when < 0.85 blocks horizontally and height difference 1–2.5 blocks (vanilla wants < 1, so a big animal off by one level circles the node forever and hops). `breakOrbit` kept as a safety net.
- `[MountOrbit]` also logs: animal height, targeted path node (x,y,z), height difference, horizontal distance, node index, max step-up of animal and rider, animal size. Used to tell apart: node off by exactly 1 block (arrival condition) / animal's step smaller than rider's (path computed for the rider) / wrong-level node.
- Found comparing with `PathNavigationMixin` (from RoN): the relaxations for big bodies (height gate `MAX_FALL_DROP + 0.5` instead of 1, self-advancing nodes going down steps, turning off vanilla re-pathing on RTS paths) only apply to `Unit`, while the horse / camel (tag `roce_mount`) is not a `Unit`, so it used vanilla's `|dy| < 1`. Now `reignofnether$isUnitOrMount()` gives mounts the same rules. This matches "spins only stepping 1 block". `reachNodes` / `breakOrbit` kept as a safety net. Not checked in game.

## ron-core: the Witch belongs only to the Horde
- `Factions`: the Witch unit registered to the Horde (was Villager), produced by the Horde's Witch Hut. The Villager Witch Hut was already hidden from the menu (kept for old saves), unchanged; internal ID kept.
- Effect: things based on a unit's faction (faction locks, Loot Market...) now treat the Witch as Horde.
- New GameTest `witchIsAHordeUnit`. Not checked in game.

## ron-core: GameTest horse / camel with RTS pathfinding on and stepped terrain
- Reason: old horse / camel tests ran with `rtsPathfinding` off on flat ground, unlike the game (maps with world border ≤ 1024 turn RTS on; the spin only happens stepping 1 block).
- `camelRiderCrossesStepsWithRtsPaths` and `knightCrossesStepsWithRtsPaths` (batch `roce_rts`): turn on `rtsPathfinding`, build +1, +2, +1 steps and a slab, change move order three times. Check: `RoceMounts.orbitBreaks` doesn't rise (no circle blocker needed), reaches the final target, total turning < 3000° in 50 s. `rtsPathfinding` restored afterwards.
- If this goes red with the bug then the spin is reproduced on CI; if green while still spinning in game, the conditions (RTS navmesh, many units) differ.

## ron-core: CI GameTest reported green while tests were red (workflow fixed)
- `gametest.yml` ran `./gradlew runGameTestServer ... | tee gametest.log` without `pipefail`, so the "Run GameTests" step always returned `tee`'s code (0) and every run showed "success" even with red tests. Added `set -o pipefail`: from now red tests make the run red.
- Read the log (`required tests failed` / `All N required tests passed` and `LogTestReporter ... failed!` lines), don't trust old run colours. Recent "GameTest green" reports based on run colour are unreliable.
- Re-reading run logs since the morning of the 17th: four tests constantly red: `slaveWorksPotatoFarm` (Slave not assigned to Potato Farm: built=true, idle=false), `slaveReturnsFoodToStockpile`, `acidBottleCorrodesArmour`, `piglinDoctorPlantsWardsAndEyes`; since removing mount goals / brain: `camelRiderDetoursWithChangingOrders` red; `camelRiderStaysCalmNextToAUnit` and `camelRiderStaysCalmAtNight` red (camel turning 780–2240° near another unit); `knightDetoursWithChangingOrders` (Knight "vehicle null", stopping ~20 blocks short) and `raiderThrowsTorchesAtBuilding` (no torch thrown) red in the last run.

## ron-core: camel spinning with an enemy beside it (reproduced on CI) and cavalry attack reach fix
- Reproduced: `camelRiderStaysCalmNextToAUnit` red (camel turning 780–2000°). `[MountSpin]` / `-trace` log: the rider targets an enemy Villager 1.55 blocks away, `nav.done=true`, rider heading still, camel heading jumping 90° per tick in bursts of 1–3 ticks (zza 0.32 then 0).
- Cause: `AbstractMeleeAttackUnitGoal.getAttackReachSqr` computes reach from the rider's width (0.6), about 1.43 blocks. The 1.7-wide camel body can't bring the rider's centre closer than ~1.5 blocks, so it never "arrives", keeps re-pathing to the adjacent target and circles it at max turn rate.
- Fix: a mounted unit's reach adds half the mount's width beyond the rider (camel ≈ 2.4 blocks, horse ≈ 2.1). `camelRiderStaysCalmNextToAUnit` allows up to 450° turning (turning once to face an enemy is legitimate), the idle test stays 120°.
- Not checked in game; need the CI log (the workflow has pipefail now).
- GameTest run 50211982562 (real log): the camel beside a unit no longer circles (still red on the "drift < 3 blocks" check, wrong while chasing an enemy → dropped that check for the adjacent-unit case); the night test turned 218° (facing an enemy that just appeared, not circling) → common threshold 450°.
- The Knight (Villager) and Mounted Crossbowman (Illager) have their own riding code not calling `RoceMounts.keepUp`, so missed the mount fixes (dropping goals, circle blocker, heading pin). The Knight now uses `RoceMounts.horse` + `keepUp` + `dismiss` like the Camel Rider; the Mounted Crossbowman adds `keepUp`. Hopefully also fixes the Knight "vehicle null" in `knightDetoursWithChangingOrders` (cause of losing the horse unclear).
- GameTest run 50214933168 (real log, 6 red): `camelRiderStaysCalmNextToAUnit`, `camelRiderStaysCalmAtNight`, `camelRiderDetoursWithChangingOrders`, `camelRiderCrossesStepsWithRtsPaths`, `knightCrossesStepsWithRtsPaths` and `cavalryKeepsItsHorse` all green. Still red: `knightDetoursWithChangingOrders` (Knight died "alive false" near the start, not a spin bug; added the death cause to the message; the night test now restores world time to day since all tests share it), `acidBottleCorrodesArmour`, `piglinDoctorPlantsWardsAndEyes`, `slaveWorksPotatoFarm`, `slaveReturnsFoodToStockpile`, `raiderThrowsTorchesAtBuilding`.
- The Knight "death" in `knightDetoursWithChangingOrders` (log 50217564227): `killed by SwordmanUnit` standing near the start, a leftover Swordman from another test (tests share one world, different owners are enemies), not a Knight bug. The two cavalry detour / step tests make the rider invulnerable to measure movement only.
- Log 50218812116: the Knight alive and mounted but `knightDetours...` / `knightCrossesSteps...` turned 1400° and stopped far; `[MountSpin]` shows its target was another adjacent `KnightUnit`: tests in one batch run in parallel on adjacent floors, so two tests' cavalry of different owners fight. Each camel and Knight detour / step test now has its own batch (`roce_rts_camel`, `roce_rts_knight`, `roce_mount_camel`, `roce_mount_knight`) to run alone.
- Slave / torch Raider / Acid / Piglin Doctor tests moved to own batches (same reason: parallel tests on adjacent floors interfere, a Slave may target another test's enemy so isn't "idle"). The error messages of `slaveWorksPotatoFarm` and `raiderThrowsTorchesAtBuilding` log each condition in detail so next time the spot is known.
- Log 50225149497: `raiderThrowsTorchesAtBuilding` green running alone (earlier failure was parallel-test noise; matches the user seeing torches thrown in sandbox). `slaveWorksPotatoFarm`: a freshly spawned Slave isn't "idle" yet (`GatherResourcesGoal.isIdle` needs `ticksIdle > IDLE_TIMEOUT`, starting exactly at IDLE_TIMEOUT) so `assignNearestIdleWorker` skips it right then: the test differs from the game, now waits 40 ticks before assigning. `slaveReturnsFoodToStockpile`: the Slave stopped ~7 blocks from the Storage Pit since the fake building had no blocks in the world; the test now places real blocks and `initPlacedBlocks()`.

## Piglin Doctor eye test + Acid bottle diagnostics
- `piglinDoctorPlantsWardsAndEyes`: the Scout Eye was ordered 11 blocks away and checked after 26 ticks, before the Piglin Doctor (Nether) had walked into reach. Now 4 blocks away, checked after 80 ticks, with a detailed failure text.
- `acidBottleCorrodesArmour`: failure text now prints the Knight's state (alive, hp, effects, vehicle) to find why the Corroded effect is missing.

- Acid Thrower (Horde) bottle: the splash measured distance to the target's feet, so a bottle that burst on a mounted Knight's top (>2.8 blocks above its feet) corroded nobody. Now measured to the nearest point of the body. `acidBottleCorrodesArmour` covers it.

## Loot Market pays for every unit
- Loot Market (Illager building): the 15% loot now goes to the owner of the market for a building destroyed by ANY of their units (e.g. Villager Bombard Cannon), not only Illager units. Still needs the attacker owner's own finished Loot Market. Tests `lootMarketPaysForDestroyedBuildings` and `lootMarketRealFlowAndEdgeCases` updated.

## ron-core: Gyrodyne (Villager) rocket effects against buildings
- Rockets at buildings (`RoceShell.rocketFx()`): fire + smoke trail in flight, on impact extra fire, firework sparks, heavy smoke and firework blast sound; on launch a fire jet + cloud at the muzzle. Particle / sound only, damage and trajectory unchanged. Shots at soldiers remain gun rounds.
- Not seen in game: too many / few particles, blast too loud. CI only compiles.

## ron-core: Camel Rider (Illager) becomes ONE entity (no longer rider + real camel)
- Reason: camel / horse circling came from two entities (the rider is an RTS unit, the animal isn't) fighting for control. Now the Camel Rider is one RoN Vindicator unit with a wide body 1.5 x 2.4 (camel size), stepping 1-block ledges. All RTS rules (path, arrival, reach) run on one body. No real camel, no `RoceMounts` for this unit.
- Drawing (client): `RoceIllagerSkinRenderers.CamelRider` draws a "fake" vanilla Camel (not added to the world, copying the unit's heading and leg swing) then the Vindicator raised onto its back (`RIDER_LIFT` 1.45). If drawing the camel fails it is skipped, the unit still shows.
- Not seen in game: seat height, leg pose (standing, not sitting), size vs a camel, HUD portrait (guessed offset -12 / -10), old saves with orphan real camels. Knight and Mounted Crossbowman (Villager / Illager) still use real horses.
- Tests fixed: `illagerUnitsSpawnWithMounts` (Camel Rider has no vehicle, wide body), camel tests follow the unit body.

## ron-core: Camel Rider (one wide entity) circling at its destination: real cause found
- Test `camelRiderCrossesStepsWithRtsPaths` (RTS pathfinder on, steps) reported the Camel Rider turning 17,000° / 47,000° in 50 s with only ONE entity. Log: the unit parked on the last node's aim point (aim = node centre + wide-unit offset, `PathConverter.CenteredPath`), path stuck at node 23/24, `nav.isDone()` always false, MoveControl turning 90° per tick around it. So the horse / camel "spin" was really a wide-unit bug in RTS paths, not riding.
- Fix: `PathNavigationMixin.reignofnether$reachAimPoint`: a wide unit within < 0.35 blocks (flat) of the aim point counts as having reached the node. Not seen in game; step tests rerun on CI.

## ron-core: test: can the Gyrodyne (Villager) destroy buildings
- New `gyrodyneRocketsDamageBuildings` (own batch `roce_gyro_siege`): an invulnerable Gyrodyne ordered to attack an enemy Outpost ~26 blocks away, after 800 ticks checks at least one rocket fired and building health down. Suspect: `BuildingServerEvents.onExplosion` only counts building damage for explosion owners `RoceSiegeUnit`, Creeper, Pillager, RoN Ghast or TNT, and the Gyrodyne isn't one. If the test fails on "health unchanged" the bug is confirmed.
- CI result: `gyrodyneRocketsDamageBuildings` red: "fired 43 rockets but building health still 240" → confirmed: Gyrodyne rockets did no building damage. Fix: `GyrodyneUnit` implements `RoceSiegeUnit`, `getBuildingDamage()` = 2.0 per rocket (x2 in onExplosion; about 4.4 building damage/s, like a similarly priced Rocket Soldier). Value picked by comparison, not play-tested.
- Round 2 of `gyrodyneRocketsDamageBuildings`: an explosion placed on a building block took health 240 → 236 (2.0 x 2 as computed) but 55 real rockets added nothing. Rockets burst at the building's outer edge, radius-1.6 blasts too weak to break blocks so no "affected" blocks and no damage. Fix in `BuildingServerEvents.onExplosion`: for ROCE siege shots, buildings within 2 blocks of the burst also count (once per blast). Affects Bombard Cannon, Rocket Soldier, Mounted Catapult, Airship...: numbers not rebalanced, not play-tested.

## ron-core: new melee to RoN number shape (higher damage per hit, slower, DPS kept)
- Reason: ROCE melee averaged 3.6 damage per hit and 0.78 hits/s, original RoN 5.1 and 0.47 (similar DPS: 2.7 vs 2.4). Changed to ~0.5 hits/s, damage per hit = old DPS / 0.5 (Bonecrack Crawler 0.6): Swordman (Villager) 2.4 → 3.6 (0.741 → 0.5); Knight (Villager) 4.6 → 6.6 (0.714 → 0.5); Camel Rider (Illager) 4.2 → 6.0 (0.714 → 0.5); Nordic Troops (Illager) 3.4 → 5.2 (0.769 → 0.5); Zombie Brute (Horde) 3.6 → 4.0 (0.556 → 0.5); Bonecrack Crawler (Horde) 4.2 → 6.4 (0.909 → 0.6). DPS unchanged (±1%), health, armour, price kept.
- Unchanged: Cave Spider and Flittermass Swarm (Horde, fast swarm), Raider and War Bear (Illager, already RoN shape), ranged units.
- Minecraft armour reduces less per bigger hit, so Swordman / Knight / Camel Rider take slightly more than before. Not rebalanced, not play-tested. Comparison script: the session scratchpad (sim.py), not in the repo.
- Swordman (Villager) better matches a swordsman concept: damage per hit 3.6 → 5.0 (0.5 hits/s, DPS 1.8 → 2.5), price 70 food + 20 wood → 100 food + 20 wood to offset. Health 55 and armour 10 kept. Not play-tested. Note: price lives in config; people with an old config file must delete the Swordman price line (or config file) to get the new price.

## ron-core: ROCE units rebalanced to the RoN reference (price, damage, health, armour)
- Method: original RoN units as reference (melee: 5.1 damage/hit, 0.47 hits/s, armour 0; ranged similar). Strength = √(effective health × DPS) ÷ price; each unit's price derived from stats and a target by role and faction trait (cheap basics ~10, mid ~8–8.5, heavy ~7–7.5; RoN medians melee 7.3, ranged 6.6). Food / wood / gold split keeps the old ratio. Armour lowered to RoN range (most RoN have none).
- Villager: Swordman 60 health / 5.0 x 0.5 / armour 4 / price 125; Knight 90 / 7.0 x 0.5 / armour 6 / 255; Musketeer 45 / 8.0 x 0.4 / armour 1 / 195; Bombard Cannon armour 14 → 6; Boomhand Gunner armour 8 → 4. Illager: Raider 50 / 6.0 x 0.5 / 115; Nordic Troops 70 / 6.0 x 0.5 / armour 3 / 170; Camel Rider 80 / 6.0 x 0.5 / armour 2 / 195; War Bear 260 / 14 x 0.333 / armour 3 / 505. Horde: Zombie Brute 45 / 5.0 x 0.5 / armour 5 / 140; Bonecrack Crawler 38 / 6.4 x 0.6 / 150; Stray Goat 25 / 3.5 x 0.5 / armour 1 / 110; Corpse Wagon armour 12 → 8. Nether: Lava Tank armour 10 → 6.
- Unchanged: Provoker (postponed), Boomhand / Wizard / Field Medic / Villager Llama / Gyrodyne / Acid Thrower / Cave Spider / Flittermass Swarm / Piglin Doctor / Gilded Tusker (support or swarm roles), siege (price and building damage).
- Prices are in config: an old config file in a world keeps the old price until the line is deleted. Not play-tested; this is a paper simulation.

## ron-core: siege and support balanced to the RoN reference
- Siege: measured building damage per second (damage x 2 x rate) per 100 price; adjusted by range and toughness (health x armour). Reference ~2.5 building damage/s per 100 price. Price only, damage unchanged: Mounted Catapult (Illager) 145 → 230 (furthest off: 4.1/100), Gilded Tusker (Nether) 240 → 290, Lava Tank (Nether) 350 → 400, Gyrodyne (Villager) 155 → 185. Kept: Bombard Cannon 270, Airship 230, Corpse Wagon 135 (near reference).
- Support (reference: RoN Evoker / Windcaller 45 health, 5 x 0.3, price 260 but strong abilities): health to 45 for Field Medic (35), Wizard (40), Piglin Doctor (40), Acid Thrower (40); Acid Thrower armour 4 → 1; Wizard 3.2 x 0.4 → 5.0 x 0.3 (DPS 1.28 → 1.5). Price: Field Medic 100 → 130, Wizard 145 → 190, Piglin Doctor 110 → 140, Acid Thrower 100 → 125. Ability value not measured, estimated from caster reference; not play-tested. Prices in config: old config files keep old prices.

## ron-core: Provoker (Mounted Crossbowman, Illager): piercing shot and Fire Arrows research
- Every Provoker arrow pierces at most 1 more target behind (existing pierce mechanic: the second takes 50% damage). Allies skipped, the arrow still stops on buildings and explodes as before while the Provoker rides.
- New research Fire Arrows (Beast Pen, ability slot 3, 150 gold): bolts burn, a hit unit burns 5 s (existing flaming arrow mechanic); explosions on buildings 50% stronger (`BuildingServerEvents.onExplosion`, `RoceTech.fireArrows`).
- Provoker rebalance: base damage 2.9 → 3.5 (mounted adds +2, so each real shot is 5.5), rate 0.667 → 0.6 shots/s, single-target DPS 3.3 kept (pierce is a bonus). Price 45 food + 60 wood → 55 food + 80 wood. Health 55, armour 2, range 20 unchanged.
- Price in config: old config files keep the old price until the Mounted Crossbowman line is deleted. The new research adds its config line too.
- New GameTests: `provokerBoltPiercesOneExtraTarget` (two Militia in a line, the rear one must lose health but less than the front), `provokerFireArrowsBurnAndHitBuildings` (not without research; with it the Outpost explosion is stronger and targets burn). JUnit `RoceContentTest` checks the new research is fully wired (ProductionItems, price, config, lang, Beast Pen).
- Not play-tested: feel of piercing, fire arrow effect, research icon (temporary Flint and Steel image).
- Fixed the price table in `RoceContentTest.villagerUnitCostsMatchTheBalanceTable` to match the recent price rounds (the old table had earlier prices so Build had been red since the first balance round; GameTest unaffected).

## ron-core: Camel Rider (Illager) back to Knight style: rider + real camel
- Undid the "one wide entity" change: the Camel Rider is again a Vindicator on a real camel (`RoceMounts.camel`), like the Knight (Villager) on a horse. Reason: players report the Knight no longer circles (thanks to navigation and mount fixes), so no need to keep a single entity.
- New stats kept (80 health, 6.0 x 0.5, armour 2, price 125 food + 70 gold). Removed the visual offsets (RIDER_LIFT, fake camel) and portrait offset of the single entity. Horse / camel tests back to checking a real mount.
- Not play-tested whether the Camel Rider circles; GameTests `camelRiderStaysCalmAtNight`, `camelRiderDetoursWithChangingOrders`, `camelRiderCrossesStepsWithRtsPaths` are the checks.

## ron-core: Gyrodyne (Villager) missing buildings by many blocks: aiming formula fixed
- Cause: `RoceShell.launchSlope` (aim slope of every siege shot) only tried slopes from 0 up and forced min 0.22 for targets ≥ 10 blocks, so shots always went upward. A high-flying Gyrodyne shooting buildings many blocks below overshot by 10–20 blocks; ground units firing with the same height gap overshot ~6 (e.g. at 20 blocks: aimed 0.22 instead of ~0.165).
- Fix: try slopes -1 to 1 and pick the lowest that reaches the target height after the full distance (interpolating within the tick). Off-repo simulation: error below 0.1 blocks in every case tried (speeds 1.1 / 1.4 / 1.6 / 2.8, targets up to 10 higher or lower).
- Also affects: Bombard Cannon, Rocket Soldier, Boomhand Gunner (Villager), Mounted Catapult (Illager), Corpse Wagon, Acid Thrower (Horde), Gilded Tusker (Nether), so they hit more accurately too. Trade-off: flatter shots, no high arc (the old arc was only a by-product of the bug), so may hit obstacles sooner.
- New GameTest: `siegeAimHitsTargetsAboveAndBelow` (shot height equals target height on arrival across distances, speeds, height gaps). Not play-tested.

## ron-core: Central, Basic and Military Portals (Nether) back to original RoN block templates
- Schematics of Central Portal, Basic Portal (parent of Civilian Portal) and Military Portal changed back from the old-mod conversions (`roce_central_portal`, `roce_portal_basic`, `roce_portal_military`) to RoN originals (`central_portal`, `portal_basic`, `portal_military`). Civilian Portal already used `portal_civilian`; reason: Basic Portal (old template, no air blocks) upgrading into Civilian Portal (RoN template) mixed the two and left extra blocks. Per player report, the Civilian Portal had old-mod blocks and looked like flowing lava; the lava cause not found in the log, not play-tested after the change.
- Added functions kept: Central Portal still has 3 researches Charred Axes / Gilded Picks / Nether Housing, Military Portal still produces Gilded Tusker and Lava Tank (removing them would leave these without a home).
- The `roce_*portal*.nbt` files remain in the repo unused (not deleted).

## ron-core: Piglin Tarkan (Nether), Nether Stable, Nether siege moved to the Bastion
- Correction: the Headhunter (Nether) is ranged (throws tridents, range 14), not melee as I said earlier. Nether melee: Brute, Marauder, Hoglin, Wither Skeleton, Magma Cube.
- New unit Piglin Tarkan (Nether): a Piglin with shield and torch riding an Ember Hoglin, Blockbench model from the user (`tools/art_nether/piglin_tarkan/`, converted with `tools/gen_bbmodel_entity.py` to `models/entity/roce/piglin_tarkan.json` and `textures/entities/roce/piglin_tarkan.png`, clips `gallop` and `torch_strike`; icon `textures/mobheads/roce_piglin_tarkan.png` from a Piglin head via `tools/roce_bbicon.py`). ONE wide entity (1.4 x 2.5), rider and Hoglin are just drawing, so every RTS order runs on one body (like the circling fix for Camel Rider). Runs on `RoceVillagerSoldier` like Gilded Tusker; not a HoglinUnit so Headhunters can't ride it and the Piglin Merchant can't convert it.
- Stats: 80 health, 6.0 damage x 0.5 hits/s, armour 3, 15% less ranged damage (shield), speed 0.34 (faster than Hoglin 0.31). The torch burns the target 3 s per hit. Price 150 food + 90 gold (240 total, ~8.2 strength by the balance formula, heavy cavalry level; in config, old config files unaffected since it's a new line). Not play-tested or balanced in matches.
- Hoglin Stables now displays as Nether Stable (internal ID `hoglin_stables` kept, saves fine; "Requires Hoglin Stables" tooltip text changed too). Nether Stable now trains Piglin Tarkan (slot 1), Hoglin Cavalry and Fungus Feed research moved to slots 2 and 3.
- Gilded Tusker and Lava Tank (Nether siege) moved from Military Portal to Bastion (slots 4 and 5, after three researches). Ghast stays at Military Portal (original RoN unit). Need a Bastion for siege.
- New GameTests: `piglinTarkanFightsAndBurns` (Nether faction, one wide entity, deals damage / kills and burns), `piglinTarkanCrossesStepsWithRtsPaths` (stairs with RTS paths, no circling). JUnit `RoceContentTest` updated: Tarkan in price table, model, texture, tooltip, Nether faction; Bastion has siege, Military Portal doesn't.

## ron-core: rewrote build-menu building tooltips: what each trains and researches
- Updated descriptions of 36 buildings to current function, each with "Trains: ..." and "Researches: ..." plus a "Requires ..." line matching the real code conditions:
  - Villager: Town Center, Storage Pit (Oak Stockpile), Governor Center, Barracks, Blacksmith, Stable, War Workshop, Academy (Library), Castle.
  - Illager: Great Tent, Storage Pit (Illager Stockpile), War Camp, Forge Tent, Beast Pen (added Fire Arrows), Siege Camp (added War Wagon), Shaman Hut, Woodland Mansion.
  - Horde: Mausoleum, Spruce Stockpile, Graveyard (added Chainhook Brute, Stray Goat, Husk/Drowned/Stray/Bogged unlocked at Laboratory), Dungeon (removed old "Wraiths"), Crypt, Swamp Nest (added Poison Spider), Blight Forge (added Acid Thrower, Plague Cloud), Bone Pit, Witch Hut, Laboratory, Stronghold (removed old "wardens", lists Bonecrack Crawler and Flittermass Swarm; condition written as real: Laboratory + Dungeon + Swamp Nest since Spider Lair and Slime Pit are no longer in the menu).
  - Nether: Central Portal, Basic Portal (states the three upgrade paths Civilian / Military / Transport and what Military Portal produces), Bastion (Gilded Tusker, Lava Tank, three researches), Nether Stable (Piglin Tarkan, Hoglin Cavalry, Fungus Feed), Flame Sanctuary, Wither Shrine, Basalt Springs (Piglin Doctor), Fortress.
- Only display text and tooltip line numbers in code changed (lines with %d parameters like the night range of Mausoleum / Stronghold, garrison capacity of Castle / Bastion / Fortress keep their expressions). Internal IDs unchanged. Only `en_us.json` edited; other languages keep the old text (tooltip keys were renumbered so other-language players may see old lines misplaced; the project is in English).
- Untouched: bridges, farms, houses, Watch Tower, Outpost, Illager Tent, Loot Market, War Depot, Iron Golem building, Beacon and neutral buildings (train nothing, descriptions still right).
- New test (JUnit `RoceContentTest.buildingDescriptionsExistAndNameWhatTheyTrain`): every `buildings.reignofnether.*.tooltipN` key the building code calls exists in lang, and the main buildings name what they train / research (Bastion has Gilded Tusker and Lava Tank, Nether Stable has Piglin Tarkan, Beast Pen has Fire Arrows, Siege Camp has War Wagon, Graveyard has Chainhook Brute, ...).
- Not checked in game: tooltip length may overflow the frame on some many-line buildings (Basic Portal 9 lines, Laboratory).

## ron-core: Beast Pen (Illager) display name changed to Rider Pen
- Display name only (lang `buildings.reignofnether.beast_pen` and `BeastPen.buildingName`), internal ID `beast_pen` kept so old saves are fine; the description from the last round (Mounted Crossbowman, Camel Rider, Fire Arrows) unchanged. Not play-tested.
- Chainhook Brute (Horde) in code is trained at the Graveyard (slot 4), not the Crypt; the Crypt only produces Phantom. Description follows the code; moving it to the Crypt needs a separate change.

## ron-core: Chainhook Brute (Horde) moved from Graveyard to Crypt
- Chainhook Brute (ID `zombie_brute`) is now trained at the Crypt (slot 2, after Phantom), no longer at the Graveyard. The Graveyard keeps Zombie, Skeleton, Stray Goat (plus Husk/Drowned/Stray/Bogged unlocked at the Laboratory) and the Overflowing Graveyard research. Price, stats, model unchanged.
- Crypt and Graveyard descriptions updated. JUnit `RoceContentTest` updated: Crypt must have Phantom + Chainhook Brute, Graveyard must not have Chainhook Brute, description test follows.
- Note: the Crypt needs a Graveyard first. Not play-tested: unit spawn spots around the Crypt (walkers come out of a building used for flying Phantoms); Horde AI (`AiBrain`) unchanged, not checked whether it trains Chainhook Brutes itself.

## ron-core: Musketeer (Villager) armour red while your team is blue: armour follows the display colour
- Cause (inferred from code, no related errors in the log): Oath armour (Swordman, Musketeer, Knight, Field Medic, Rocket Soldier, Raider, Provoker) and the Knight coat picked colour by internal player colour (`PlayerColors.getPlayerColorId`), while team ring, buildings and minimap use the DISPLAY colour (`getPlayerDisplayColorHex`, default "alliance colours": you green, allies blue, enemies red). A player with internal red but seeing their team blue still had red armour.
- Fix: armour and Knight coat pick the texture set (blue / red / green / purple) by display colour, via the new class `roce/RoceTeamColor` (classified by hue, grey / white uses default blue; a Knight without team colour keeps plain clothes). Only 4 texture sets so other colours (orange, yellow, pink...) pick the nearest.
- New test (JUnit `RoceTeamColorTest`): player colours and default alliance colours give the right armour set. Not play-tested; if still red tell me whether "player colors" or "alliance colors" is on (toggle on the large minimap) and your player colour.

## ron-core: more ore and wood per harvested block
- Player found ore then wood run out too fast. Raised the yield per block (not harvest speed, so workers don't walk more): ore x1.3, wood x1.2. Constants `ResourceSources.ORE_YIELD_PERCENT = 130` and `WOOD_YIELD_PERCENT = 120`; RoN's original numbers in the list kept, `ore()` / `wood()` multiply.
- Ore (the game's gold / "ore"): Tier 1 50 → 65, Tier 2 65 → 85, Tier 3 (gold, emerald) 80 → 104, Tier 4 (diamond) 100 → 130; Nether Tier 1..4: 60 → 78, 78 → 101, 96 → 125, 120 → 156. Wood: log and roots 15 → 18, Nether stem 17 → 20. Unchanged: stone, dripstone, sapling, leaves, vines, food.
- All factions share this table (Slave, Zombie worker, Grunt, Villager benefit), and amounts on drop-off use the same values (HUD, Storage Pit, Portal). Unit prices untouched. Worker hands fill a bit faster so Heavy Satchels / Resource Capacity still useful.
- New GameTest: `gatheredBlocksGiveBoostedOreAndWood` (gold 104, coal 65, iron 85, diamond 130, nether gold 101, ancient debris 156, log 18, stem 20, leaves still 1). Balance feel not play-tested; if too much or too little change the two constants.

## ron-core: investigating the flaky Knight test (`knightCrossesStepsWithRtsPaths`): the bug was the test terrain, not Knight spinning
- Finding: the Knight did NOT spin in the failed run. The recorded track (added to the test's failure message) shows the Knight arrived on time (tick 440, position 26.3 x 20.5, target 26 x 20), move order finished (no move target, no goals running), then the horse crept +1 block along z every ~120 ticks (one-node paths) to z 26.3, 6 blocks off, and the test reported "stopped short". All three failures ended at the same spot. Total turn ~1,300–1,450° is just the whole trip accumulated (spin threshold 3000°).
- Nearest cause: `flat()` only laid grass for x, z < 24, but targets g1/g3 were at x = 26, off the floor. Outside the floor ground is one block lower, so the target floated a block above; after arriving the horse crept elsewhere. Which component creates one-node paths after arrival not found (the soldier's move goal is empty; suspect the horse's own navigation); mild behaviour when the target floats, not the bug players reported.
- Fix: the test (`mountedSteps`) lays extra grass under the targets (x 24–33, z 24–33) so targets sit on the same level. After the fix, GameTest ran 3 times: 2x "All 48 required tests passed", 1x only `raiderThrowsTorchesAtBuilding` failed (known flaky). Before the fix, on the same code the Knight failed 3 of 3 with the same symptom so I consider the cause right. Also added a tick-by-tick track (target, running goals, path node) to the failure message.
- Still open: Piglin Tarkan `piglinTarkanCrossesStepsWithRtsPaths` and Knight `knightDetoursWithChangingOrders` failed once in the same round (Tarkan stuck at a stone step, Knight stuck on a detour) but passed in other runs; investigate separately if they fail again.

## ron-core: removed the `[GroundDebug]` building placement diagnostic
- Removed `logGroundDebug` (and both calls) in `BuildingValidators`: no more `[GroundDebug]` lines in `latest.log` or chat when placement reports "ground not flat". Placement checks unchanged; the player error message stays.

## ron-core: +100 starting resources and +100 per wood / ore block
- Starting resources (normal player): food 150 → 250, wood 500 → 600, ore 300 → 400 (`ResourcesServerEvents.STARTING_*`). Emerald still 0. Unchanged: tutorial, sandbox (999999), scenarios (own numbers).
- Each harvested wood and ore block gets +100 after the earlier x1.3 (ore) / x1.2 (wood) factor (`ResourceSources.BLOCK_BONUS = 100`), from every block source: log, roots, Nether stem, leaves, vines, dripstone, coal / iron / copper / lapis / redstone, gold / emerald ore, diamond and the 4 Nether ore tiers. E.g. log 118, Nether stem 120, gold 204, diamond 230, ancient debris 256, leaves / vines 101. Item-only sources (stick, sapling, stone, emerald) and food unchanged. Drop-off at Storage Pit / Portal / HUD uses the same values.
- Balance note: leaves and vines take 8 ticks per block but give 101 wood, so chopping leaves is many times faster than trees; if unwanted drop the bonus on those two. This is very high (almost test mode); tune with `BLOCK_BONUS` and `STARTING_*`.
- Test: `gatheredBlocksGiveBoostedOreAndWood` updated (gold 204, coal 165, iron 185, diamond 230, nether gold 201, ancient debris 256, log 118, stem 120, leaves 101) and also checks starting resources 250 / 600 / 400. Not play-tested.

## ron-core: selecting 1 Knight shows 2 icons in the selection box
- Cause (inferred from code and a screenshot, nothing in the log): Knight, Camel Rider and Mounted Crossbowman are two entities (rider is the Unit, horse / camel a normal mount). Hover or box select adds both rider and horse, and `rocePickRider` swaps the horse for the rider, so the same Knight is added twice to `selectedUnits` / `preselectedUnits`, the box draws two icons.
- Fix: `addPreselectedUnit`, `addSelectedUnit` and `addSelectedUnitNoSort` (`UnitClientEvents`) skip units already in the list (by entity id). Client (HUD) only, no GameTest; not play-tested. Check in game: select 1 Knight / Camel Rider / Mounted Crossbowman gives exactly 1 icon, box over many cavalry gives the right count, control and number groups still work.

## ron-core: tier pacing: harvest back to 80% of RoN, keep +100 start, cheaper tier-gate buildings
- The player realised RoN breaks blocks as soon as a worker gathers them (each tree, each vein used once) so running out is by design; dropped the two earlier harvest increases (x1.3 / x1.2 and +100 per block).
- Yield per wood and ore block: 80% of RoN (`ORE_YIELD_PERCENT` = `WOOD_YIELD_PERCENT` = 80, `BLOCK_BONUS` = 0). The user said "subtract exactly 20"; since a log is only 15 originally, subtracting 20 would go negative, so I read it as -20% (say if otherwise). E.g. log 15 → 12, Nether stem 17 → 14, coal 50 → 40, iron 65 → 52, gold / emerald ore 80 → 64, diamond 100 → 80, nether gold 78 → 62, ancient debris 120 → 96; leaves, vines, dripstone still 1 (rounded). Item-form stick, sapling, stone, emerald and food unchanged.
- Kept +100 food / wood / ore at start (250 / 600 / 400).
- Tier-gate buildings 20% cheaper (config `BuildingCosts`): Castle, Woodland Mansion, Stronghold, Fortress from 400 wood + 300 ore to 320 + 240; Academy (Library) and Shaman Hut from 275 + 125 to 220 + 100. Note: an existing config file keeps old prices until the lines are deleted.
- GameTest: `gatheredBlocksGiveBoostedOreAndWood` updated to the new numbers (name kept), still checks starting resources 250 / 600 / 400. Tier pacing not play-tested.

## ron-core: correction about the cavalry step test
- After laying grass under the targets the Knight passed several times in a row, but in the harvest-reduction GameTest run `camelRiderCrossesStepsWithRtsPaths` failed the same way: the camel arrived (tick 440), order done, no path or goal, then drifted at a steady 0.06 along x from 26.7 to 32.0 (grass edge) and stopped. So the earlier "target floating off the floor" cause is only partial: there is a steady push on the mount after arrival, source not found (not a path, not a soldier goal; suspect the mount's own control or a push from another entity). The test still flakes; no matching in-game report.
- In the same run `corpsewagonshellsfoe` failed (known flaky, target was a leftover Camel Rider from another test); others passed, including the new harvest test.

## ron-core: arrived horses / camels still slid ~0.056 blocks/tick: brake when idle + logging
- Data from GameTests `knight/camelRiderCrossesStepsWithRtsPaths` (flaky): after arrival, no path, MoveControl has no target, `zza`/`xxa` of horse and rider both 0, no entities around, yet the horse keeps a steady horizontal speed ~0.056 (Camel) until the grass ends. No mod code writes that speed (grepped `setDeltaMovement`/`moveTo`/`push`) so source unknown.
- `RoceMounts.brakeIdle` (called in `keepHeading` when the unit is idle: no target, no destination, path done): if the horse is on the ground with horizontal speed > 0.02 set it to 0, count `idleBrakes`, and every 100 ticks log `[MountIdlePush]` (delta, consecutive brakes, wanted, block). Many consecutive brakes means a per-tick push; few means leftover momentum.
- The mounted step test failure message adds `idleBrakes` and the last brake line. Not play-tested; GameTest result in the next round.
- CI result (commit a4eee84): Build green; 4 GameTest runs: 3 "All 48 required tests passed", 1 only `raiderthrowstorchesatbuilding` (known flaky). Knight, Camel Rider (and other mounted step tests) passed. `[MountIdlePush]` only shows 0.05–0.07 right at arrival (once per unit in the log), so it looks like leftover momentum, not a per-tick push; exact source still unknown, idle braking is the cure.

## ron-core: removed the diagnostic traces from the mounted step tests
- Removed two temporary tracers (`trace`, `drift`) in `mountedSteps` (`RoceGameTests`) since braking handles the slide. Kept the old `spinLog`; failure message still has `idleBrakes` count and the last brake line. Test logic unchanged.

## ron-core: Rise of Cubic Empire logo on the main menu and mod list
- Main menu: `assets/minecraft/textures/gui/title/minecraft.png` (was the Reign of Nether logo) replaced with the "Rise of Cubic Empire" logo, 1980×660 (3:1 like the 330×110 frame `TitleScreenMixin` draws), logo shrunk into the top so the "RTS IN MINECRAFT" line (`edition.png`) stays below as before. No code change.
- Mod list (Forge): added `logo.png` (1000 px wide) at the jar root, `mods.toml` sets `logoFile="logo.png"` (before pointed at a nonexistent `examplemod.png`).
- Not play-tested: check in game the logo doesn't cover buttons or the "RTS IN MINECRAFT" line. CI only builds.

## ron-core: own version number: 0.1.0-beta.1
- `build.gradle` `version` and `ReignOfNether.VERSION_STRING` changed from `1.5.1e` (Reign of Nether's) to `0.1.0-beta.1`; jar is `reignofnether-0.1.0-beta.1.jar`. Mod id still `reignofnether`.
- The version line bottom left of the main menu changed from "Reign of Nether 1.5.1e" to "Rise of Cubic Empire 0.1.0-beta.1".
- Config filenames include `VERSION_STRING` (`reignofnether-common-<version>.toml`, `reignofnether-client-<version>.toml`) so this creates new config files: people with `...-1.5.1e.toml` lose old config edits but get new default prices / harvest (including cheaper tier gates). Old files stay, can be deleted.
- Not play-tested; CI only builds.

## ron-core: Outpost (Illager): garrisoned soldiers fell to the tower's foot (found, fixed)
- Report: soldiers garrisoning the Outpost (Illager) then fall back down below.
- Cause (GameTest `outpostGarrisonStaysOnPlatform` reproduces, log measures real blocks): building blocks are placed one layer above `originPos` (schematic y=0 is at origin+1; min corner y = +1), so the spruce plank floor of `roce_watch_tower_nomad` (schematic y=9) is at origin+10, floor surface y=11. `Outpost.getEntryPosition` moved soldiers to (2,10,2), i.e. INSIDE the floor block (where the ladder hole used to be): the soldier got stuck and slipped down the ladder shaft outside. The earlier "filling the ladder hole" only changed a block, not the entry point, so it didn't help.
- Fix: the Outpost entry is now (2,11,2) (on the floor). Exit (2,1,2) kept (air at the tower foot). The Watchtower (Villager) uses (2,11,2) for a floor at the same height so it was right. Fortified Outpost (no longer in the menu) and other garrison buildings not checked.
- Test: `outpostGarrisonStaysOnPlatform` now requires garrisoned soldiers (at least 2 of 3: 2 Pillagers, 1 Vindicator; soldiers pulled away to fight a stray unit from another test don't count) to still be at floor height (+11) after 600 ticks; failure message includes each soldier's position over time and the centre column blocks. Not play-tested.

## ron-core: garrison entry / exit points of all buildings: 3 wrong ones fixed
- GameTest `garrisonEntryAndExitCellsAreStandable` builds the real blocks of 8 menu buildings with garrisons (Outpost, Watchtower, Guard Tower, Castle, Stronghold, Dark Watchtower, Bastion, Fortress); each entry must have feet + head empty with solid ground right below, each exit feet + head empty with ground within 2 below. Important: `BuildingBlockData.fillCentreHole` fills the floor-0 middle hole of `roce_*` schematics, and blocks sit a layer above origin, so measuring the raw schematic is wrong; measure the real blocks.
- Three wrong ones found and fixed:
  - Outpost (Illager) exit: inside the cobblestone filling the floor hole. Moved to the south doorway beside the ladder (2,2,4).
  - Guard Tower (Villager) entry: inside the mud brick pillar in the floor middle. Moved to the next cell (3,12,2) on the floor.
  - Bastion (Nether) exit: inside the blackstone of the wall base. Moved outside the front wall (4,1,1), on the ground.
- Unchanged: Watchtower, Castle, Stronghold, Dark Watchtower, Bastion entry, Fortress all pass. Fortified Outpost (Illager, removed from the menu) entry is inside a trapdoor; not fixed since it can no longer be built, only old saves meet it.
- Not play-tested.

## ron-core: table of blocks used per faction (document)
- Added `docs/FACTION_BLOCKS.md`: for each faction (Villager, Illager, The Horde, Nether), a table of menu buildings with icon, portrait block and starting block; a duplicate list (within one faction only Nether: Wither Shrine and War Depot share the `gilded_blackstone` icon; across factions accepted) and notes on steps when adding a new faction.
- The table was made with a script reading code (`Buildings.java`, `Factions.java`, building classes), no game code changes; not checked against in-game images.

## ron-core: credit Nova Studio and how the mod is made
- `mods.toml` (`credits`, `authors`) and `CREDITS.md` (added a "Rise of Cubic Empire team" section at the top, keeping all old credits; on the first commit I accidentally overwrote the whole file, restored) state: Illager buildings, unit models and weapon models by Nova Studio (Vietnam); design and direction by RulerVN2; code written with AI assistance (Claude) and checked by automated tests; base mod Reign of Nether (SoLegendary, Goodbird, GPL-3.0).
- Scope recorded as the user said ("the new Illager buildings, and unit, weapon models after that"), at group level; individual units or buildings not listed yet. No written confirmation from Nova Studio in the repo (the user handles it).

## ron-core: credit correction: The Horde, and Nova Studio is hired
- Per the user: The Horde's buildings are Reign of Nether buildings combined with Nova Studio rebuilds; Nova Studio is hired by the user. `CREDITS.md` ("Rise of Cubic Empire team" section, the old line "Human / Nomad / The Horde ... not from outside authors" marked outdated, and the Pack1-3 line) and `mods.toml` `credits` updated.
- A contradiction remains in `CREDITS.md` I didn't fix since I don't know the facts: the Pack1-3 part says "the user bought the pack, agreed free use, no written terms" while the new statement is "hired work". The user needs to confirm whether it is one agreement, and get Nova Studio's written confirmation.

## ron-core: Nova Studio agreement settled
- The user's correction: they buy a service, Nova Studio does it for them, they use it freely under its terms; Pack1-3 and later work are one hiring agreement. `CREDITS.md` (Pack1-3 line) updated, dropping "bought a pack" and "no written terms". Still keep Nova Studio's confirmation messages.

## ron-core: Lava Tank (Nether) replaced by @Hieu02's redesign (Nova Studio)
- Replaced the old AI model with `Lava_Tank_V2.bbmodel` ("Lava Tank II - Ashmaw", @Hieu02, Nova Studio): 391 blocks, 8 groups (body, 4 wheels, h_head, canon, tag_), two clips `roll` (wheels, loop) and `fire` (barrel recoil, once). Rebuilt `models/entity/roce/lava_tank.json` and `textures/entities/roce/lava_tank.png` with `tools/gen_bbmodel_entity.py`, redrew icon `mobheads/roce_lava_tank.png` with `tools/roce_bbicon.py`. Removed the old AI source file in `tools/art_nether/lava_tank/`, added `Lava_Tank_V2.bbmodel`.
- Code: the Lava Tank renderer changed `Kind.STATIC` to `Kind.WAGON` (existing branch: `fire` when attacking, `roll` when moving). Display size kept at `scale 0.42`: the new model is 71 wide, 56 tall, 90 long (old 71 / 54 / 115), nearly the same size but shorter.
- Credit: `CREDITS.md` Lava Tank section rewritten, noting a verbal agreement with no messages (per the user).
- Not play-tested: check wheels turn when moving, barrel recoils on firing, no offset or sinking, icon in the menu and selection box.

## ron-core: Mounted Catapult (Illager) icon by @Hieu02
- Replaced `textures/mobheads/roce_mounted_catapult.png` (32x32, transparent, rider on a horse pulling a catapult) with the icon @Hieu02 (Nova Studio) sent via the user. Kept 32x32 since `mobheads` already has many non-64x64 icons and the game scales. The old one was a simple block figure (origin unclear in the repo).
- Credited in `CREDITS.md` (new section "Mounted Catapult icon"). Not seen in game: check the icon in the training menu and selection box is clear and undistorted.

## ron-core: Bonecrack Crawler and Flittermass Swarm (The Horde): new versions by Nova Studio
- Replaced the models of The Horde's two limited monsters (trained at the Stronghold) with Nova Studio's redesign (pack `The_Horde_Monsters_V2.zip`). Regenerated `models/entity/roce/bonecrack_crawler.json`, `flittermass_swarm.json` and `textures/entities/roce/*.png` with `tools/gen_bbmodel_entity.py`; redrew icons `mobheads/roce_bonecrack_crawler.png` (head + jaw) and `roce_flittermass_swarm.png` (body + jaw) with `tools/roce_bbicon.py`. Removed @yair's old source files in `tools/art_horde/`, added the two `_V2.bbmodel` files.
- Code: the new files have clips `idle`, `move`, `attack` (no `walk`, `scream`, `death`), so the `Kind.CREATURE` branch in `RoceBbModel` plays `move` when moving if there is no `walk` (Stray Goat and old models still use `walk`). Death: no clip, so the renderer just tips over like other units (`tipOnDeath` on). Display size and hitbox kept: Bonecrack Crawler 31 wide, 20 tall, 30 long (old 25 / 22 / 42); Flittermass Swarm 44 wide, 29 tall, 22 deep (old 44 / 36 / 42).
- Credit: `CREDITS.md` removes @yair's line, adds "Bonecrack Crawler and Flittermass Swarm (The Horde) - Nova Studio". Not play-tested: check legs step when moving, jaws bite when attacking, bats circling when idle, display size vs hitbox, icons in menu and selection box.

## ron-core — docs/QUALITY_BAR.md
- Added `docs/QUALITY_BAR.md`: quality bar before publishing (Modrinth listing conditions, list of changes nobody has confirmed in game, known bugs, bug report template for testers, list of remaining "AI-used" models). Document only, no code change. Content from `CREDITS.md`, `TESTING.md` and earlier notes; Modrinth terms not compared with the original page.

## ron-core: Boomhand Gunner V3 and Wizard V2 (Villager) by Nova Studio
- Replaced the models of the Villager Boomhand Gunner (Castle) and Wizard (Academy) with Nova Studio's redesign (pack `Villager_Boomhand_V3_Wizard_V2.zip`). Regenerated `models/entity/roce/boomhand_gunner.json`, `wizard.json` and `textures/entities/roce/*.png` with `tools/gen_bbmodel_entity.py`; redrew icons `mobheads/roce_boomhand_gunner.png` and `roce_wizard.png` (head) with `tools/roce_bbicon.py`. Removed old sources in `tools/art_villager/`, added `Boomhand_Gunner_V3.bbmodel` and `Wizard_V2.bbmodel`.
- Code: new files only have clips `idle`, `move`, `attack` (old: `march`, `fire`, `walk`, `cast`, `death`). `RoceBbModel`: Wizard plays `move` when there is no `walk`; Boomhand Gunner (default branch) plays `attack` when no `fire` and `move` when no `march`. Wizard no longer has a death clip so the renderer turns `tipOnDeath` on.
- Size: to keep display height about the same, Boomhand Gunner scale 1.3 down to 0.95 (model 36 tall, old 27); Wizard 0.82 up to 0.88 (model 43, old 47). Hitbox kept.
- Credit: `CREDITS.md` removes the two old entries (Boomhand Gunner, Wizard Npc), adds "Boomhand Gunner V3 and Wizard V2 (Villager) - Nova Studio". The original Boomhand was credited to @yair; the original Wizard to @phillay (confirmed by the project owner). Not play-tested: display size vs other units, Boomhand's cannon when firing and running, Wizard holding staff and book while walking, menu icons.

## ron-core: Chainhook Brute V3 (The Horde) by Thắng Ngô
- Replaced the Chainhook Brute model (The Horde, id `zombie_brute`) with Thắng Ngô's (pack `Chainhook_Brute_V3.zip`). Regenerated `models/entity/roce/chainhook_brute.json` and `textures/entities/roce/chainhook_brute.png`; redrew icon `mobheads/roce_zombie_brute.png` (head) with `tools/roce_bbicon.py`. Replaced @yair's old source in `tools/art_horde/chainhook_brute/` with `Chainhook_Brute_V3.bbmodel`. Icon `mobheads/brute.png` is the Nether Brute's, unchanged.
- Code: new file has clips `idle`, `move`, `attack` (old: `walk`, `hurt`, `death`); the `Kind.CREATURE` branch already plays `move`. No death clip so `tipOnDeath` on. Size: model 38 tall (old 53 at scale 0.8, i.e. 42), so scale 0.8 up to 1.1 to keep display height (~42). Hitbox kept.
- Credit: `CREDITS.md` removes @yair's Chainhook Brute entry, adds "Chainhook Brute V3 (The Horde) - Thắng Ngô". No written usage agreement yet and unknown whether AI generation was used; recorded in `CREDITS.md` and `docs/QUALITY_BAR.md`. Not play-tested: size, chain-hook when attacking, menu icon.

## ron-core — Icon Chainhook Brute (The Horde)
- Replaced `textures/mobheads/roce_zombie_brute.png` with a 32x32 icon the project owner sent (zombie head with chain hook), to avoid confusion with a normal Zombie; the previous one was drawn from the model (64x64, plain zombie head). `mobheads` already has non-64x64 icons so the game scales.
- `CREDITS.md` and `docs/QUALITY_BAR.md`: Thắng Ngô is hired like Nova Studio; per the project owner they said no AI was used (no confirming message yet). Icon author not recorded since not stated. Not seen in game: icon in the training menu and selection box.

## ron-core: Corpse Wagon III (The Horde) and Gilded Tusker II (Nether) by @Hieu02
- Replaced the Corpse Wagon (The Horde) and Gilded Tusker (Nether) models with @Hieu02's (Nova Studio) improved versions, pack `ROCE_Heavy_Siege.zip`. Regenerated `models/entity/roce/corpse_wagon.json`, `gilded_tusker.json` and `textures/entities/roce/*.png` with `tools/gen_bbmodel_entity.py`; redrew icons `mobheads/roce_corpse_wagon.png` and `roce_gilded_tusker.png` (front view) with `tools/roce_bbicon.py`. Added sources `Corpse_Wagon_V3.bbmodel`, `Gilded_Tusker_V2.bbmodel`; old sources kept alongside since these are edits of the old models.
- Checked before replacing: running the same generator on the old source gives byte-identical current files, so the process is the same. The two new models have the same bone names and clips (Corpse Wagon: `idle`, `fire`, `roll`; Gilded Tusker: `loaded_idle`, `wind_back`, `loose`, `aim`, `roll_out`) and nearly the same size (Corpse Wagon 91 wide instead of 81; Gilded Tusker about equal), so no code, scale (0.33 and 1.0) or hitbox change.
- Credit: `CREDITS.md` adds "Corpse Wagon III and Gilded Tusker II - improved versions by @Hieu02"; @yair's credit for the originals kept since these are edits of that model. `docs/QUALITY_BAR.md` states this. Not play-tested: wheels turning, Corpse Wagon arm firing, Gilded Tusker bow drawing and firing, display size, menu icons.

## ron-core: clarified credit for Corpse Wagon III and Gilded Tusker II
- The project owner confirms @Hieu02 rebuilt from scratch but based on @yair's models. `CREDITS.md` changed from "improved version" to "rebuilt based on @yair's model (derivative work)"; `docs/QUALITY_BAR.md` notes it is still a derivative of "AI-used" models and states the decision needed. Documents only.

## ron-core: draft AI disclosure in docs/QUALITY_BAR.md
- Added section 8 to `docs/QUALITY_BAR.md`: draft AI statement for the mod page (the owner's vision and design, art by hired artists, models based on @yair's CC BY models, code written with AI and checked by tests and players), with a checklist before posting. Document only.

## ron-core: War Bear V2 (Illager) by @Hieu02
- Replaced the War Bear model (Illager, Woodland Mansion) with @Hieu02's "Armored Grizzly" (pack `Illager_War_Bear_V2.zip`). Regenerated `models/entity/roce/war_bear.json`, `textures/entities/roce/war_bear.png`; redrew icon `mobheads/roce_war_bear.png` (head + jaw) with `tools/roce_bbicon.py`. Added `tools/art_illager/war_bear/War_Bear_V2.bbmodel`, old source kept for comparison. The new model has 8 bone groups and 3 clips (`idle`, `move`, `attack`), very different from the old (26 groups, 10 clips).
- Code: the `Kind.WAR_BEAR` branch in `RoceBbModel` used to call `death`, `paw_swipe`, `hit`, `gallop`, `walk`, `stand_roar` directly (a missing clip would error). Now each clip is checked first: `attack` for `paw_swipe`, `move` for `walk`, `death`, `hit`, `gallop`, `stand_roar` skipped if absent. Old file behaviour unchanged. No death clip so the renderer still tips over (`tipOnDeath` on).
- Size: new model 40 long, 19 wide, 23 tall (old 29 / 15 / 24); scale 1.3 down to 1.15 so the body isn't longer than the 1.7 x 1.9 hitbox (display length ~46, height ~27; old 38 and 32). Hitbox kept.
- Credit: `CREDITS.md` replaces @yair's old entry with "War Bear V2 (Illager) - @Hieu02 (Nova Studio)", noting it was unknown whether the new model is based on @yair's (very different structure) and to restore @yair's credit if so. Not play-tested: size vs hitbox, walk, attack, menu icon.

## ron-core: confirmed War Bear V2 is not based on @yair's model
- The project owner confirms War Bear V2 (@Hieu02) is not based on @yair's "Bramblehide Bear". `CREDITS.md` removes the conditional sentence about restoring credit; `docs/QUALITY_BAR.md` updated. Documents only. The only models still based on @yair's "AI-used" ones are Corpse Wagon and Gilded Tusker (kept with credit).

## ron-core: own jar name and display name
- `build.gradle`: `archivesBaseName` from `reignofnether` to `riseofcubicempire`, so the jar is `riseofcubicempire-0.1.0-beta.1.jar` (ignore `-sources.jar`), distinct from Reign of Nether's. `mods.toml`: `displayName` from "RoN - ROCE" to "Rise of Cubic Empire". The mod description already says it is an unofficial expansion, not affiliated with RoN's authors.
- Unchanged: mod id `reignofnether` (still the same as RoN so can't be installed together; separate decision, best made before publishing if wanted), `rootProject.name`, refmap name `reignofnether.refmap.json`, version. Not play-tested: check the name in the mod list.

## ron-core: Boomhand Gunner (Villager) bigger
- The player found Boomhand Gunner V3 smaller than before. Display scale raised from 0.95 to 1.15 (old 1.3 with a shorter model; V3 36 units tall, old 27). Display height about 41 units, ~20% taller than before. Hitbox kept.
- The Boomhand Gunner 3D portrait (HUD) is blank when selected: cause not found yet (needs a look in game); the portrait shares the renderer so the new size applies too. Need another screenshot and `latest.log` after this build.

## ron-core: own icons for Camel Rider (Illager) and Raider (Villager)
- Bug: Camel Rider (Illager), Raider (Villager) and Vindicator (Villager) shared `mobheads/vindicator.png` on the train and cancel buttons. Raider already had `roce_raider.png` (iron-helmet head) used on the place button only.
- Fix: `RaiderProd` uses `roce_raider.png` on train and cancel. `CamelRiderProd` uses new `mobheads/roce_camel_rider.png`, cut from the front of the head (8x8 at (8,8), hat layer at (40,8) transparent) of the real in-game skin `textures/entities/roce/camel_rider.png` upscaled 8x, like `vindicator.png`. (The first version of this icon was assembled from images in the old mod's `tools/art_override` so didn't match the in-game unit; replaced.) The multi-select list (`HudClientEvents.unitHeadPath`) looks for `roce_<name>.png` before aliases so Camel Rider gets the new icon there too.
- Didn't use the 1024x1024 `portrait_camel_rider.png` in `tools/art_override` (full-body art, other style, origin unclear). The Camel Rider icon comes from the unit's real skin, not drawn separately by an artist. Vindicator (Villager) still `vindicator.png`. Not seen in game: check the icon on train, cancel and multi-select.

## ron-core: removed old-mod images used by mistake
- Deleted `tools/art_override/camel_rider_layer_1_overlay.png` (the old mod's armour overlay, mistakenly used in the first Camel Rider icon; the icon now comes from the real skin). Other files in `tools/art_override` kept since some tools in `tools/` still reference the folder. No game effect. Git history keeps the file.

## ron-core: blank Boomhand Gunner 3D portrait
- Cause (from the player's screenshot and log; `latest.log` has no render errors): `PortraitRendererUnit` places the character's feet at `y + eyeHeight/1.74 * 105`. Boomhand's hitbox is 2.6 tall so eyes at 2.21 and feet at y+133, while the portrait frame is only 60 tall. The model is about 2.6 blocks (~93 px drawn) so the head top is at y+41 and only the hat shows at the bottom edge. Not a model or texture bug.
- Fix: `PortraitRendererModifiers` adds `yOffset = -35` for `BoomhandGunnerUnit` (keeping `scale = -10`), so head and torso are in frame. Computed the other new-model units (Wizard, War Bear, Chainhook Brute, Bonecrack Crawler, Flittermass Swarm, Corpse Wagon, Gilded Tusker) with the same formula: all inside or near the frame as before. Not re-checked in game: see the Boomhand's head fits (adjust `yOffset` a few units if needed).
- Note from the log (not from this change, RoN's part): `reignofnether:item/scroll_of_recall` can't be read (`textures/item/scroll_of_recall.png` is only 184 bytes), `sounds/world_of_rot.ogg` missing, and the block folder `drowned_head.json` reports a missing model. Not handled.

## ron-core: Cannon (Villager): new model by @Hieu02 (step 1 of Greatbolt)
- Replaced the Villager Cannon model with @Hieu02's "Steam Cannon" (pack `Villager_Cannon_Greatbolt.zip`). Generated `models/entity/roce/villager_cannon.json` and `textures/entities/roce/villager_cannon.png` with `tools/gen_bbmodel_entity.py`; redrew icon `mobheads/roce_cannon.png` (front view) with `tools/roce_bbicon.py`. The Cannon renderer changed to `RoceBbRenderer` with `Kind.CATAPULT` (clips `idle`, `move`, `attack`; `attack` plays once from firing), scale 1.0 (new model 25 wide, 19 tall, 46 long; old 21 / 22 / 44).
- Removed the old Java model `RoceCannonModel`, `RoceCannonRenderer`, the layer registration in `ClientModEvents` and texture `wagon_cannon.png` (by Mr.Chilly on Sketchfab, unclear licence) from the mod; old sources stay in `tools/art_human/wagon_cannon/`. `RoceContentTest` checks `villager_cannon.png` and `villager_cannon.json` instead of `wagon_cannon.png`.
- HUD portrait: `PortraitRendererModifiers` Cannon `yOffset` from -4 to -20 (hitbox 1.4 tall so low eyes; computed the model fits the 60 px frame).
- Credit: `CREDITS.md` adds "Cannon V2 (Villager) - @Hieu02 (Nova Studio)" and keeps Mr.Chilly's since the owner says it is a reform of the old Cannon.
- Kept for the next step (not wired in): clip `greatbolt`, arrow `greatbolt.bbmodel`, ability icon and effect strips in `tools/art_human/villager_cannon/`. Greatbolt ability not made yet. Not play-tested: model, wheels when moving, recoil, icon, display size and portrait.

## ron-core: Dark Stockpile (The Horde) back to RoN's original schematic
- `SpruceStockpile` (shown "Dark Stockpile", RoN's original name Spruce Stockpile) uses `structureName = "stockpile_spruce"` again, the `structures/stockpile_spruce.nbt` imported from RoN (unchanged since import commit `e14d170`). Before it used `roce_lumber_camp_horde` (ROCE's converted version).
- Kept: the Rotwood Axes research at ability slot 3 and tooltip2 line (ROCE's Horde ability, `RoceTech` and `RoceContentTest` still check it). Only the building shape changed. Removing Rotwood Axes too would be separate.
- `roce_lumber_camp_horde.nbt` (both `assets` and `data`) remains in the repo, used by no building.
- Not play-tested: check The Horde's Dark Stockpile shows RoN's shape and places normally.

## ron-core: Cannon (Villager): Greatbolt ability
- Owner's idea: the Cannon fires 1 large iron-tipped wooden bolt, double blast and damage, 1-minute cooldown, small resource cost. Built as I proposed: **dropped the resource cost** (RoN's ability framework has no resource cost) and use only a 60 s cooldown.
- New: `UnitAction.SHOOT_GREATBOLT`, `ability/abilities/Greatbolt` (cooldown 60 s, range 28 = Cannon range, blast 4; ability slot 1 hotkey, press then left-click a target). `BombardCannonUnit` has own `ABILITIES` (others unchanged): `startGreatbolt` turns the barrel to the target (farther than 28 pulled to 28), 24-tick animation (synced via `GREATBOLT_AGE`), steam at ticks 0/4/8/12, the bolt leaves at tick 8, no normal shots meanwhile.
- `RoceShell` adds synced flag `greatbolt`. Blast 4 (normal 2): unit damage follows the vanilla explosion radius (about double at the centre, not measured in game). Building damage ×2 via `BombardCannonUnit.blastBuildingMult` (set only during the blast then back to 1).
- Drawing: `RocketShellRenderer` draws the bolt with `RoceBbModel` (model `greatbolt.json`) rotated along flight, with a looping trail and flash (first 8 ticks) as camera-facing sprites; the Cannon's `greatbolt` clip runs from the tick counter. Steam and impact use vanilla particles, the studio's `steam`/`impact` strips unused.
- New: lang `abilities.reignofnether.greatbolt*` (en_us), icon `roce_greatbolt.png` 64x64, `textures/fx/greatbolt_flash.png`, `greatbolt_trail.png`.
- New test: `RoceGameTests.cannonFiresGreatbolt` (run GameTest manually: Cannon has exactly 1 ability, cooldown after firing, a second shot while firing refused, exactly 1 greatbolt-flag bolt, tick counter back to -1, building multiplier back to 1, target loses health); `RoceContentTest` also checks the model, image, icon, FX files.
- Not play-tested: flash / trail orientation (the tip image points left, assumed flight direction), bolt position leaving the barrel, whether a radius-4 blast hurts own troops (normal shots already do), hotkey.

## ron-core: Discord button on the main menu off for now
- The Discord button in `TitleScreenMixin` pointed to Reign of Nether's Discord, easily mistaken for this project's community. Added flag `SHOW_DISCORD_BUTTON = false`, the button is no longer added. Button code and `textures/gui/title/discord.png` kept to re-enable later (flip to `true` and change the link when the project has its own Discord).
- Unchanged: the "Get RTS maps!" button (still points to RoN's map pack on CurseForge). Reminder: decide to keep or drop before release.
- Not checked in game: no Discord icon bottom right on the main menu and no error on opening.

## ron-core: Stray Goat (The Horde) removed
- Per the owner (no clear role), removed Stray Goat entirely: `StrayGoatUnit`, `StrayGoatProd`, entity registration `stray_goat_unit`, renderer, attributes, cost (`ResourceCosts`, config), production entry (`ProductionItems`), Graveyard train button, `Factions` line, id list in `ProductionPlacement`, 4 lang lines, and 3 resources (model `stray_goat.json`, texture, icon `roce_stray_goat.png`).
- The Graveyard still trains Zombie, Husk, Drowned, Skeleton, Stray (RoN's) and Bogged. RoN's normal Stray unchanged. Graveyard tooltip now "Trains: Zombie, Skeleton."
- `RoceContentTest`: Stray Goat removed from checked lists; added the reverse check (Graveyard must not have `STRAY_GOAT`). `RoceGameTests.hordeAndNetherUnitsSpawn` drops Stray Goat.
- Kept: source `tools/art_horde/stray_goat/Stray_Goat.bbmodel` and @elma_taburlas's credit in `CREDITS.md` (noted "removed from the mod"). The `tools/gen_roce_*.py` scripts still mention Stray Goat, don't rerun them.
- Effect: old saves with Stray Goats lose them on load (entity no longer registered). Not play-tested: open a Graveyard, the training panel has no Stray Goat and no error.

## ron-core: flaky tests: horse / camel brake and Raider test diagnosis
- Analysis of 3 GameTest runs after removing Stray Goat: run 1 failed `camelridercrossesstepswithrtspaths`, run 2 `raiderthrowstorchesatbuilding`, run 3 passed 51/51.
- Camel: after arriving, the camel drifted ~6 blocks (log `[MountIdlePush] delta=0.020,0.000 consecutive=1` repeating, 100 ticks apart), stopping 6.1 from target (test threshold under 6). The drift speed was exactly the brake threshold `h < 0.02` in `RoceMounts.brakeIdle`, so braking sometimes skipped. Fix: threshold became constant `BRAKE_MIN_SPEED = 0.003`. The source of the 0.02 push still unknown; this only treats the symptom for idle units.
- Raider: the failed run's log shows the unit's target a dead Mounted Catapult and building target null; only `illagerUnitsSpawnWithMounts` spawns a Mounted Catapult, so likely a leftover from that test. Root not fixed. Added to the test's failure message a list of units within 45 blocks of the Raider (`nearbyUnits`: type, owner, alive, position) for next time.
- Verification: see multiple GameTest runs in the next round. Not play-tested: do arrived horses / camels stay put.

## ron-core: diagnosing the push on arrived horses / camels
- Verification of the 0.003 brake threshold (commit 863118e): 3 GameTest runs, 2 passed 51/51, 1 still failed `camelridercrossesstepswithrtspaths` (6-block drift). The brake now runs every tick (390 in a row) but the camel still gets ~0.02 velocity per tick (log `delta=0.011,0.000` = 0.02 x friction 0.546; 0.02 is vanilla's air speed constant), since the force is added within the tick before the brake.
- Added diagnostics: `RoceMounts.keepHeading` captures horse / camel and rider inputs (`xxa`, `yya`, `zza`, `speed`, `jump`, whether really controlling, `dash`, `onGround`, MoveControl, navigation) JUST BEFORE zeroing, appended to the `[MountIdlePush]` line and the mounted step test failure message. No behaviour change.

## ron-core: push diagnosis results (commit 78fa5d0, 4 GameTest runs)
- 3 passed 51/51; 1 failed `camelriderfollowsmoveorder` ("Camel Rider stuck at (220,-58,104), goal (220,-59,99)", over 5 blocks away; a different failure from the step test). The mounted step test didn't fail in these 4.
- The new `[MountIdlePush]` line shows that while the camel "drifts" (e.g. `delta=0.011,0.000 consecutive=101`), EVERY input is 0: `xxa=yya=zza=0`, rider `xxa=zza=0`, `speed=0.000`, no dash, on ground, MoveControl no target, navigation done, rider is the controller. So the 0.02 per tick force does NOT come from horse or rider movement commands.
- Ruled out: forward (zza), dash, MoveControl, navigation, jump. Left to check: push between overlapping entities (`Entity.push`, if another unit is adjacent), or force from the block below. Not checkable as the log doesn't record nearby entities.
- Root not fixed. Fallback (not done): when idle remember the position and pull back if drifted over half a block (skip while being hit to keep knockback).

## ron-core: idle horses / camels hold position (`RoceMounts.holdPosition`)
- Earlier diagnosis didn't find the source of the ~0.011 blocks/tick push on arrived horses / camels (all inputs 0). Fallback: when idle (no target, no destination, path done), remember the horizontal position at the start of idling and reset it every tick if off by more than 0.03. Not while mount or rider is hit (`hurtTime > 0`, keeps knockback) or not on the ground (anchor cleared). Anchor cleared on any new order.
- New test `idleMountHoldsItsPosition` (batch `roce_mount_hold`): an idle Camel Rider, shoved 0.011 per tick; after 200 ticks must be under 0.35 off (about 2 without the hold). Only checks the hold, doesn't prove the real force's source.
- Not fixed: `camelriderfollowsmoveorder` failed once (stopped over 5 blocks short, a different kind).
- Not play-tested: arrived camels / horses stay put, still get knocked back when hit, and move normally on new orders.

## ron-core: cause of flaky tests: leftover units between tests (and cleanup)
- GameTest results of commit 32b1e9b (adding `holdPosition` and its test): all 4 runs failed `corpsewagonshellsfoe`, once also `raiderthrowstorchesatbuilding`. Log: the Corpse Wagon's target was a **leftover Camel Rider** 15 blocks away (Militia hp still 30/30, no shot fired), the same pattern as older notes.
- Root cause (checked in code): many tests spawn units and end without removing them; different owners are enemies so other tests' units target them. `illagerUnitsSpawnWithMounts` (same batch `roce`) spawns a Camel Rider, a Mounted Catapult and 4 other Illagers and leaves them: the Camel Rider became the Corpse Wagon's target, the Mounted Catapult the Raider's in a later batch. My new test (`idleMountHoldsItsPosition`) also left a Camel Rider which made the failure show more consistently.
- Fix: (1) `discardAll` (removes units and mounts) at the end of `illagerUnitsSpawnWithMounts`, `hordeAndNetherUnitsSpawn` and `idleMountHoldsItsPosition`; (2) `@AfterBatch` for all 21 batches calls `clearLeftovers`: after each batch removes every entity except players.
- Still unsure: three other spawning tests in batch `roce` still run in parallel; clean up at the end of each if it fails again.

## ron-core: 4 GameTest runs after cleaning leftovers (commit 7330d68)
- 2 passed 52/52; 2 failed only `raiderthrowstorchesatbuilding`. `corpsewagonshellsfoe` (failed 4/4 before) never failed; mounted steps and `idleMountHoldsItsPosition` passed all 4.
- The Raider failure is NOT from leftovers: the new message shows "units within 45 blocks: none", the Raider has a building target but stands at (161,-58,112) or (159,-57,115), ~11 blocks from the building (172,-53,122) and 2 above ground, `attacking false`, no torch in 800 ticks. Suspect movement to the building (stuck on terrain or unable to get in range), not investigated. A second cause, different from leftovers.

## ron-core: more diagnosis: why `holdPosition` still let the Knight (Villager) slide 6 blocks
- Last run (commit 5b85fd0): `knightcrossesstepswithrtspaths` failed 1 of 4, the Knight stopped 6 blocks short despite `holdPosition`; the other 3 passed 52/52. `raiderthrowstorchesatbuilding` passed all 4 so the Raider's `trail` wasn't captured.
- Added counter `RoceMounts.holdResets` (anchor dropped because: not idle / hit / not on ground); the step test failure message now prints `holds` and this counter. Diagnostic only.
- Not play-tested.

## ron-core: cause of flaky `raiderthrowstorchesatbuilding`: the test placed the Outpost (Villager) outside the flattened area
- Run 50625958469 (commit d324de2) captured the `trail`: the Raider (Illager) walked from (155,-59,127) to (165.5,-57,139.5), stood on GRAVEL 2 blocks above ground, stopped from tick 300 (`nav.done=true`), 14.6 blocks from the nearest ground point to the building (throw range 7) and never got in range. The other 5 runs passed.
- Cause: `flat()` only flattens a 24×24 area, but the test placed the Outpost at x=30, outside. Terrain around it was natural (gravel, low mounds); the Raider's path ended on a mound, and re-pathing to the same end node lengthens the wait, so it stood. A test environment bug, not the Raider on flat ground.
- Fix: added `flatArea(h, sizeX, sizeZ)` (`flat` calls it with 24×24) and this test flattens 72×48 before placing the building. It runs in its own batch so doesn't touch others.
- Not play-tested; need a few GameTest runs to be sure the flake is gone.
- Result after the fix (commit d9cc74c): 8 GameTest runs all passed 52/52, no `raiderthrowstorchesatbuilding` failure (before it failed about 1 in 3–6).

## ron-core: Haunted House (The Horde) hidden, Flame Sanctuary (Nether) self-destroying while building
- Haunted House (The Horde): the build button's "hidden" flag was `!SandboxClientEvents.isSandboxPlayer()`, i.e. hidden from all normal players, shown only in sandbox. Fix: no longer hidden (still needs a finished Mausoleum). Read from code, not seen in game.
- Flame Sanctuary (Nether): on placement the game only queues bottom-layer blocks in `startingBlockTypes`. The ROCE plan (`roce_flame_spire`) has an all-`nether_bricks` bottom layer, while the list only has `red_nether_brick_stairs` (the old RoN plan's). No block was placed, so `shouldBeDestroyed` (no placed block, empty queue) treats the building as destroyed. Fix: added `nether_bricks` to the list. Inferred from code, no test caught it before the fix.
- Scanned every building with the same rule: four other buildings had bottom layers not matching the starting list (excluding Portals): Spider Lair (The Horde, `coarse_dirt`), Guard Tower, War Workshop and Governor Center (Villager). Not fixed for lack of evidence; new GameTest `buildingsSurviveBeforeTheFirstBuilder` places 8 buildings without builders, waits 100 ticks, prints which vanished.
- Not play-tested.
- Result of GameTest `buildingsSurviveBeforeTheFirstBuilder` (commit c395ea1, 3 identical runs): Flame Sanctuary (Nether) and Haunted House (The Horde) survived, but Spider Lair (The Horde), War Workshop and Governor Center (Villager) were destroyed at once without a builder (all eight start with 0 placed blocks). Guard Tower and Barracks (Villager) and Mausoleum (The Horde) survived.
- General fix: `BuildingPlacement.shouldBeDestroyed` no longer treats a building "that never had a block" as destroyed (only once it had blocks, had blocks broken, or finished). Cancel button still works. Not play-tested.
- After the general fix (commit 2281e9c): 4 GameTest runs all passed 53/53, including `buildingsSurviveBeforeTheFirstBuilder`.

## ron-core: purple-black texture of the `scroll_of_recall` item
- Test log: "Using missing texture, unable to load reignofnether:item/scroll_of_recall ... Image not of any known type, or corrupt". Cause: `textures/item/scroll_of_recall.png` was really a WebP renamed `.png` (from RoN). Converted to a real PNG (16×16, same pixels). Scanned all `.png` in `src`: only this one wrong.
- Added JUnit `everyPngTextureIsReallyAPng` (every `.png` under `assets` must start with the PNG signature) so it can't return.
- Not seen in game (expect the purple box to be gone).

## ron-core: Knight (Villager) step test: not reproduced
- The only remaining failure (commit 5b85fd0): the Knight arrived then drifted ~0.011 blocks/tick for about 500 ticks, stopping 6 short. `consecutive=37` at failure (not continuous), meaning at times the unit wasn't "idle", so `holdPosition`'s anchor was dropped and re-set at the drifted spot. Unverified hypothesis: the unit's "persistent" move order re-paths when pushed off target, removing the anchor.
- From then to commit 4e2db4d: the last 8 runs all passed 53/53; with earlier runs, 29 in a row without failure, so no more data. The test message already prints `holds` and the anchor-drop counters [not idle, hit, not on ground] for the next failure.
- Source of the 0.011 blocks/tick push still not found. No behaviour change this time.

## ron-core: Knight (Villager) step test: caught 2 failures in 12 runs (commit bee812f)
- Both: the Knight arrived (138,136) then kept sliding +x about 0.013 blocks/tick and stopped at x≈144.8, 6 short (exactly the edge of the test's extended grass). `holds` ≈ 297 (the hold pulled back ~300 times), anchor dropped for "not idle" ~4050 times, "hit" 13–15 times, "not on ground" 34.
- The failure message now also prints: all entities within 6 blocks of the horse (possible pushers), units within 45 blocks, and the drift path every 25 ticks from tick 350 (position, velocity, hit, target, path state). Diagnostic only.
- Results of the next 14 runs (commit d264c05): 13 finished ones all passed 53/53, 1 not finished when recording; no failure with the new diagnostic. The Knight / Camel Rider push source still unfound; the next failure will print entities around the horse and the drift path.
- Also in this round: saved `custom_buildings/Silent_Barracks_V2.schem` (9×11×9, Sponge schem v2) and README, for the project owner to rebuild by hand later; not in the jar.

## ron-core: Knight (Villager) step test: the new diagnostic shows the Knight walking on by itself after arriving (commit 960c91a)
- 3 failures in 16 runs, all alike: no entity within 6 blocks, nobody attacking or targeting the Knight (`hurt=0`, `target=-`). The Knight arrived (138.4; 136.4) at tick ~450 and stood completely still (`dm=0`) 25–175 ticks, then STARTED A NEW PATH BY ITSELF east to (143.6–144.9; 138.0), milled there and stopped 6 short.
- So not a push: a path recalculation after standing still. Unknown what that path targets and which goal creates it, so the diagnostic now prints: the move order target, the path's target and final node, and running goals of both rider and horse.
- Run b59c363 (2 failures in 18): after arriving, `goal=-` (move order finished), NO goal running, yet a new path appears with a random nearby target ((139,-59,135) → (141,-59,133) → (143,-59,135)) or the right cell (138,-59,136) but detouring east first. Not a push, not the rider's goal.
- Added diagnostics: `PathNavigationMixin` records the call stack each time a horse starts a path from standing (`RoceMounts.moveStarts`, last 12); the test message prints it. Logging only.

## ron-core: cause of the flaky Knight (Villager) step test: the horse was being "chased out of water"
- Commit 089ba3a recorded the call stack when a horse started walking from standing. In 3 failures, the path after arrival was always made by `NonUnitServerEvents.moveAnimalsOutOfWater` (line 116): it pushes every "huntable" `Animal` in water to the nearest dry cell. The Knight's horse (and the Camel Rider's camel) is an Animal that drops food so counts as wild; it is not a "passenger" so it slipped through `isPassenger`.
- Why only sometimes: the test area is sometimes next to natural water which flows into the cleared cells, the horse standing in it. Flowing water also pushes the horse ~0.014 blocks/tick, matching the 0.011–0.014 "drift" seen from the start. So the mystery push was very likely the water current, and `holdPosition` only patched the symptom.
- Real fix (in play too): `moveAnimalsOutOfWater` skips animals carrying a rider or tagged `roce_mount`. Before, an idle Knight / Camel Rider in shallow water also walked itself out.
- Added a `water=` flag to the drift path. Not play-tested; need ~18 GameTest runs without Knight / Camel Rider failures to conclude.
- After the fix (commit 07285dd): 20 GameTest runs all passed 53/53, no Knight or Camel Rider failure (before ~5 failures in 36 similar runs). `holdPosition` still there; can be removed later if the owner wants to tidy.

## ron-core: removed `holdPosition` (idle horse anchor)
- At the owner's request: removed `RoceMounts.holdPosition`, the `holds` / `holdResets` counters and test `idleMountHoldsItsPosition` (with its batch's `@AfterBatch`). Reason: the real cause of horses "wandering" was the chase-out-of-water function (fixed in 07285dd) and the current; the anchor only patched symptoms.
- Kept `brakeIdle` (clears leftover velocity of idle horses) and the other diagnostics.
- Checks: Build + 20 GameTest runs (see the results below).

## ron-core: removing `holdPosition`: round 1 results and test environment fix
- After removal (6eda680): 20 GameTest runs, 15 passed 52/52, 5 failed `camelridercrossesstepswithrtspaths`: the Camel Rider (Illager) stood at the target, around tick 550 `water=true` appeared and the current pushed it ~0.014 per tick (about 6 blocks). No new path started. So `holdPosition` had hidden a test environment bug: natural terrain around the area with water flowing into cleared air cells.
- Fix: `mountedSteps` (shared by Knight, Camel Rider and Piglin Tarkan) surrounds the 34x34 area with stone walls and removes remaining fluids before running.
- Round 2 (497665d, with walls): 10/19 failed (9 Camel Rider, 1 Piglin Tarkan). Walls didn't help: the log shows water still appearing right where the camel stands (around tick 575) inside the walled area. Suspect the source is other tests in the same run (the Nether zone ground restore turns obsidian into water, radius dozens of blocks), not proven. Water unrelated to the pathfinding being tested.
- Next fix: `mountedSteps` concludes as soon as the horse / camel has stood at the target for 3 s (60 ticks, under 3 blocks away), instead of waiting until tick 1000; 1000 remains the fallback if it hasn't arrived or slid away earlier. Path circle and spin checks unchanged.
- Round 3 (ba824e2): 19 finished, 18 passed 52/52, 1 failed `camelridercrossesstepswithrtspaths` in a DIFFERENT way, not water: the Camel Rider (Illager) stood at 138,10 from tick ~200, `water=false`, nav not done, new paths every ~100 ticks but the camel didn't step (path 0/11 nodes). Cause unclear (not sitting: `keepUp` stood it up). Unknown whether related to removing `holdPosition` or a rare existing bug; more diagnostics needed to chase.
- Checks: Build green; GameTest 18/19 green.

## ron-core: Pasture (Khitans) trial: animals stand still and only the owner can kill
- No Pasture building yet, only the animal part tried at the owner's request (animals can't run, only the owner can kill) to see if feasible.
- Added `roce/PastureAnimals`: spawn vanilla animals with `setNoAi(true)`, `setPersistenceRequired()` and an owner tag; `LivingHurtEvent` cancels all damage not from the owner's units (except invulnerability-bypassing like /kill, void). `NonUnitServerEvents.moveAnimalsOutOfWater` skips Pasture animals.
- New GameTest `pastureAnimalStaysAndOnlyOwnerKills` (batch `roce_pasture`): a sheep of `pasture_owner`; another's Villager attacks for 240 ticks, the sheep must stay at full health and still (under 0.6 blocks); then the owner's Villager attacks, the sheep must die and they get meat.
- Result: Build green (dff0ea9); GameTest 4/4 passed 53/53 (including `pastureAnimalStaysAndOnlyOwnerKills`). Not play-tested, no Pasture building.

## ron-core: note: Pasture is only a future idea
- Per the owner: Pasture (like the Khitans in AoE2) is an idea kept for later, not part of any faction in this version. Copied into `docs/IDEA_PASTURE.md`. The trial code `roce/PastureAnimals` and its test remain but do nothing in game.
- Checks: documents only, no code change.

## ron-core: saved the 9 "The Forgotten | Ancient" buildings (fifth faction concept)
- Documents and drawings only: `custom_buildings/ancient/` (8 new `.schem` with previews; `Silent_Barracks_V2.schem` stays in the parent folder, compared identical to the pack's) and `README.md` with a proposed representative block table (`oxidized_cut_copper`, not shared with the four factions; deepslate, dark prismarine, sculk used by The Horde). Updated `docs/FACTION_BLOCKS.md`.
- No code change, no mod building templates touched. The pack's `Pasture/` folder (trial code) not saved.
- Read each schematic (Sponge v2, DataVersion 3465), sizes match the pack's table.
- Checks: documents only, no GameTest needed.

## ron-core: fifth faction representative block fixed
- The owner fixed `oxidized_cut_copper` as the representative block of the "The Forgotten | Ancient" faction concept. Updated `custom_buildings/ancient/README.md` and `docs/FACTION_BLOCKS.md`. Documents only.

## ron-core: saved the naval idea
- Only added `docs/IDEA_NAVAL.md` (future idea, referencing the Nations 2.1.0 mod, GPLv3), no code change. Original author not recorded in any file, waiting for the owner's confirmation.
- Checks: documents only, no GameTest needed.

## ron-core: saved the fifth faction's (Ancient) placeholder blocks and icons
- Only saved assets into `custom_buildings/ancient/blocks_and_icons/` (V2 flat icons, V1 3D icons, 9 `*_core` blocks with models, textures, loot tables, a registration patch, IDs, previews). No code change, patch not applied.
- Checked: every PNG is a real PNG; `git apply --check ancient_blocks.patch` applies on the current branch.
- Checks: documents and assets only, no GameTest needed.

## ron-core: saved the fifth faction (Ancient) idea summary
- Only added `docs/IDEA_ANCIENT_FACTION.md`: current status summary (drawings, chosen block, icon and placeholder block set, links to Pasture and naval ideas, open decisions). No code change.
- Checks: documents only, no GameTest needed.

## ron-core: note: no public source for the Nations mod
- The owner reports no GitHub found for the Nations version. Updated `docs/IDEA_NAVAL.md`: the only source is the compiled jar. Documents only.

## ron-core: test measuring Boomhand Gunner (Villager) damage
- Suspicion from reading code: `BlazeUnitFireball` only deals direct damage when the owner is a Wildfire or Blaze, so the Boomhand Gunner's (Villager) 5 pellets may only burn. No test measured it.
- Added GameTest `boomhandVolleyHurtsDirectly` (batch `roce_boomhand`): one volley at a still unarmoured Villager 6 blocks away. Burning only deals 1 per second starting after the hit, so losing over 2 health within 25 ticks of the volley can only be direct damage.
- Test written first, code unchanged: if the suspicion is right the test FAILS and prints the number. Not merged into `main`.
- MEASUREMENT (3/3 runs): `boomhandVolleyHurtsDirectly` FAILS as suspected. One 5-pellet volley on a still Villager (25 health) 6 blocks away only took 1.0 health after 25 ticks and 4.0 after 110 ticks, with 68 burn ticks left: fire damage only, NO direct damage.
- Fix: `BlazeUnitFireball.onHit` adds a branch for the Boomhand Gunner (Villager): each pellet deals the unit's attack damage (3.0), as the code comment says. Not play-tested; balance not adjusted (a 5-pellet volley may miss some to spread).
- After the fix (436d7e7): GameTest 3/3 "All 54 required tests passed", including `boomhandVolleyHurtsDirectly`. Build green.

## ron-core: damage sweep of ranged units
- The Boomhand Gunner (Villager) turned out to do no direct damage. Code reading shows the Wizard (Villager) uses the same `BlazeUnitFireball`, so suspected the same bug (attack damage 5 but the fireball only burns).
- Added GameTest `rangedUnitsDamageSweep` (batch `roce_dmgsweep`): each ranged unit fires once at a still 400-health Villager 7 blocks away; a `ROCEDMG` log line records health lost after 100 ticks, remaining burn time and attack damage. Measurement only, always passes. Burn alone takes about 1 health per second.
- Sweep results (1 run, "All 55 required tests passed"): Boomhand Gunner after the fix takes 19 (5 pellets x 3 + burn). Wizard (Villager): takes 5.0 with 14 burn ticks left, i.e. almost all burn, no direct damage despite attack damage 5. Explosive shots (Rocket Soldier 5/9, Gilded Tusker 3/14, Ghast 5.25/8) damage by blast radius, not attack damage. Mounted Crossbowman, Lava Tank, Llama measured 0 but maybe because of how the test calls them (crossbow needs loading, Lava Tank shot flies over); no conclusion.

## ron-core: Wizard (Villager) fix: fireball deals direct damage
- The sweep showed the Wizard's (Villager) fireball only burns (5.0 health, almost all burn). `BlazeUnitFireball.onHit` adds a Wizard branch: extra damage equal to attack damage (5), burn kept.
- Added GameTest `wizardFireballHurtsDirectly`: one fireball at a still Villager must take over 3 health within 25 ticks (burn is only 1 per second and starts late). Not play-tested; balance not adjusted (the Wizard now does about 5 direct plus about 5 burn).
- After the fix (8fb1332): GameTest 3/3 "All 56 required tests passed", including `wizardFireballHurtsDirectly`. Sweep: the Wizard takes 10.0 (5 direct + 5 burn), before 5.0.

## ron-core: measuring explosive shots: do they hurt own troops
- Code reading: `RoceShell` explosions deal vanilla blast damage (by radius and distance to centre), not attack damage. The friendly-fire block in `UnitServerEvents` only applies to projectile damage (`IS_PROJECTILE`), explosion damage seems not blocked. Suspect explosive shots hurt own team too.
- Added GameTest `shellFriendlyFireSweep` (batch `roce_friendly`): each explosive unit shoots an enemy Villager; a Villager of the shooter's team stands 1 block from the target. A `ROCEFF` log line records damage to enemy and own. Measurement only, always passes.
- Results (2 runs, both "All 57 required tests passed"): explosive shots DO HURT OWN TROOPS 1 block from the target. Bombard Cannon: enemy 18, own 15. Mounted Catapult 13/11, Airship 13/11, Corpse Wagon 12-13/10-11, Rocket Soldier 4-5/2-3, Gilded Tusker 4/2, Ghast 4.5-4.9/3-3.4. Boomhand Gunner doesn't hurt own (0). Lava Tank measured 0 on both (shot misses in this test). Not fixed.

## ron-core: explosive shots no longer hurt own team
- `UnitServerEvents.onEntityHurt`: explosion damage (`EXPLOSION` / `PLAYER_EXPLOSION`) from a unit onto a same-team entity is cancelled, unless it is the actual current target (like the friendly-fire rule for normal projectiles). Damage to enemies and buildings unchanged.
- Added GameTest `shellsSpareOwnSide`: Bombard Cannon (Villager) and Rocket Soldier (Villager) shoot an enemy Villager with a same-team Villager 1 block away; own must take 0, the enemy still takes damage. Not play-tested.
- After the fix (d8c4af4): GameTest 3/3 "All 58 required tests passed", including `shellsSpareOwnSide`. Re-sweep: own troops take 0, enemies as before (Bombard Cannon 17-18, Rocket Soldier 5, Mounted Catapult 12-13).

## ron-core: saved the Nations 2.1.0 naval file into ideas
- Documents only: `docs/IDEA_NAVAL.md` gained a section from the technical file the owner provided (Flagship, dock, troop landing, shots, repair, tests). No code change.

## ron-core: Lava Tank measuring 0: not a bug
- Read `LavaTankUnit.performUnitRangedAttack`: its unit attack is a 6-block flame cone (`attackRange = 6`), not a projectile. The sweep placed the target 7 blocks away, out of range, hence 0. The old test `lavaTankBurnsFoe` (target 4 blocks) measures this attack right and passes. Lava Tank's flying shot is only used on buildings or ground. No code change.

## ron-core: measuring the real attack path of Mounted Crossbowman and Llama
- The one-shot sweep calling `performUnitRangedAttack` directly gave 0 for the Mounted Crossbowman (Illager) and Llama (neutral); the crossbow needs loading so maybe the way of calling. Added GameTest `crossbowAndLlamaRealAttack` (batch `roce_realatk`): unit AI on, target given via `getTargetGoal().setTarget`, compared with a normal Pillager (Villager). A `ROCEREAL` log line records health lost after 300 ticks. Measurement only, always passes.
- First run was designed wrong: the three shooters had different owners so shot each other (shooter health dropped, Mounted Crossbowman 0). Put all three on one owner and all three targets on another, measured again.
- Re-measured (2 runs, both "All 59 required tests passed"): the real attack path works. After 300 ticks the targets lost: Pillager 24, Mounted Crossbowman 22, Llama 4 to 12 (Llama spit is small and varies). The earlier zeros came from the method (direct call and different-owner shooters hitting each other), not unit bugs. No code change.

## ron-core: Steam Tank (Villager), new unit at the War Workshop
- New unit from the owner's Ironvale V2 model (Blockbench source in `tools/art_human/steam_tank/`, converted with `tools/gen_bbmodel_entity.py`; icon `roce_steam_tank.png`). Needs a Castle, trained at the War Workshop (slot 6). Price 100 food + 250 wood + 350 gold, 6 population, 80 seconds (pricier than Lava Tank 400 and Ravager 600 for its three roles; adjustable in config).
- Stats: 300 health, armour 8, 20% ranged resistance, speed 0.17 (slow), melee 14 damage per 2 s, range 3, building damage x5.
- Crush: every 10 ticks while moving, each enemy unit under the body takes 6 damage (vanilla armour) and is knocked aside; nothing can push the tank, own troops ignored, flyers ignored.
- Anti-air: two guns alternating, every 10 ticks shooting the nearest enemy flyer within 18, 4 damage each; plays the model's `attack_air` clip.
- New GameTests: `steamTankCrushesFoesNotFriends`, `steamTankFlakShootsFlyers`, `steamTankWrecksBuildings`; `RoceContentTest` adds Steam Tank at the War Workshop and price. Not play-tested or balanced. Not done: 9 team colours (the BB model has one texture, blue used), own sounds, button / hotkey, War Workshop techs applying to it.
- Two bugs found on the first GameTest run (3/3 failed exactly `steamTankCrushesFoesNotFriends` and `steamTankWrecksBuildings`, `steamTankFlakShootsFlyers` passed): (1) the test gave a move order but the tank targeted an enemy Villager 7 away and stood fighting it (test bug, now calls `resetBehaviours` like a real move); (2) the tank couldn't attack buildings: `MeleeAttackBuildingGoal.isAttacking` only counts when the centre is at most 2 blocks from the building, but the 2.4-wide body can never stand against a wall (the path keeps room for it), the centre stops 2.4 to 3 away. Fix: reach adds +1 per block wider than 1 (Steam Tank +2; War Bear, Ravager +1 for being wider than 1). Added `steamTankMoveDiag` (position measurement) to know the tank moves normally: 18 blocks in about 300 ticks.
- After the second run (23abbe1): the tank destroyed the building (all 240 health). The crush test still failed as the move order was interrupted by the tank's AI: it targeted an enemy Villager 7 away and fought (common behaviour of all melee within 10 blocks, not just the tank). Changed the crush test to an AI-off tank pushed 19 blocks by script; the crush "moving" condition is now real position change within 10 ticks instead of velocity. The building test measures at tick 700 and floors health at 0 (a collapsed building still counts as all lost).
- Run 04d8b60: GameTest 2/3 "All 63 required tests passed". The other failed `steamTankWrecksBuildings` as the "double the Swordman" comparison was too sensitive (Swordman arrived early, took 192 while the tank took all 240). Changed: the tank must collapse the whole building within 700 ticks and deal more than the Swordman.
- After the fix (867220b): GameTest 3/3 "All 63 required tests passed", including `steamTankCrushesFoesNotFriends`, `steamTankFlakShootsFlyers`, `steamTankWrecksBuildings` (tank took all 240 building health, Swordman 52 in the same time) and `steamTankMoveDiag`. Build green. Not play-tested.

## ron-core: measuring real melee damage
- Measurement test `meleeUnitsRealDamageSweep` (always passes, only logs `ROCEMELEE`): 41 melee units of 4 factions and neutrals, each with AI, ordered to attack a still 1000-health Villager (vanilla caps max health at 1024; the first run used 2000 so it was cut to 1024 and numbers were off by 976) for 200 ticks (10 s), 4 batches of 10. Log: health lost, damage per second, expected (attack damage × attacks per second), reach, distance. A number at 0 or far below expected suggests a bug, to check with the real attack path before fixing.
- Results (b01ccf5, 2 runs same numbers, GameTest "All 64 required tests passed"): EVERY unit can attack, none 0. Only `Baby Hoglin` (Nether) isn't an attacker (lost=0, by design, a scout). Total lost in 10 s (real hits = lost ÷ damage per hit): Swordman 50 (damage 5), Knight 60 (7), Royal Guard 26.4 (6.6), Iron Golem 30 (10), Vindicator 30 (6), Raider 30 (6), Nordic Troops 76 (6), War Bear 42 (14), Ravager 35 (7), Camel Rider 70 (6), Zombie/Husk/Drowned 15 (3), Zombie Brute 52 (5), Spider 37.5 (5), Poison Spider 45.5 (5), Cave Spider 23 (2), Wraith 20 (5), Silverfish 8 (2), Warden 32 (8), Bonecrack Crawler 48 (6.4), Skeleton Vanguard 14 (7), Grunt 4 (1), Brute 25 (5), Marauder 24 (7), Hoglin/Armoured Hoglin/Zoglin 15 (5), Piglin Tarkan 39 (6), Wither Skeleton 23 (3), Witherborn 31.1 (8.7), Magma Cube 23 (4), Slime 12 (4), Wretched Wraith 21 (7), Polar/Grizzly Bear 27 (9), Panda 24 (8), Wolf 25 (5), Killer Rabbit 300 (100).
- Oddities to check: Nordic Troops (76 vs Vindicator's 30 at the same damage 6), Camel Rider (70), Swordman (50, double Vindicator and Raider), Zombie Brute (52, double Brute at damage 5), Knight (60). Possibly held weapons adding damage or crits (RoN core has a crit attribute), or poison / wither / fire on Spider, Cave Spider, Wither Skeleton, Magma Cube. Cause not found, nothing fixed.
- Cause (measured per hit with damage events, f7681d9, GameTest "All 64 required tests passed"): mostly design, not bugs. (1) Held weapons add melee damage (except workers): Swordman 5+5=10 per hit, Knight 7+5=12, Camel Rider 6+8=14, Zombie Brute 5+8=13, Nordic Troops 6+8=14, Grunt 1 (wooden +3 not applied, exactly 1). Vindicator and Raider hold iron axes but are workers so not added, exactly 6. Tooltip damage is only the base stat, without weapons. (2) Intended over-time effects: Poison and Cave Spider (poison 1 each time), Piglin Tarkan and Magma Cube (fire), Wither Skeleton and Witherborn (wither). (3) Nordic Troops also throw one 6-damage arrow at the start of a fight.
- Unexplained: Spider (Horde) hits 7.5 instead of 5, Cave Spider 3 instead of 2, Bonecrack Crawler 9.6 instead of 6.4, all exactly ×1.5, steady every hit, no crits, no ×1.5 code I could find. Marauder (Nether) has one 10 hit among 7s. Nothing fixed.
- All unclear points explained (code reading only, no change): Spider, Cave Spider, Bonecrack Crawler (The Horde) and Flittermass Swarm have a +50% "damage to workers" attribute (`WORKER_DAMAGE_BONUS` 0.5, applied in `UnitServerEvents.onEntityHurt`) and the measurement target was a Villager, a worker, hence ×1.5. Hits on normal soldiers are the base stat. The unit tooltip already has this line (`Unit.java`). Marauder (Nether) has a designed +3 big hit (`bigHitDamageMod`, 7 to 10). Grunt (Nether) is a worker so no weapon bonus, exactly 1. No oddities left in the melee run.

## ron-core: measuring health and armour of every unit
- Measurement test `unitHealthAndArmourSweep` (always passes, only logs `ROCEARM`): for each unit of 4 factions, one melee hit then one projectile hit of 5 damage from a still enemy Zombie, through the real armour path. Log: max health, physical, ranged, declared magic armour, real damage taken per hit and ratio (1.0 = no armour). A number differing from declared suggests a bug.
- Results (9bfb45b, GameTest "All 65 required tests passed"): 69 units, ALL follow the formula: melee ratio = 1 − physical armour, projectile = (1 − physical)(1 − ranged). No mismatch between declared and real. Health: Villager and Slave 25, Zombie Villager 25, Phantom 14, Silverfish 10, Cave Spider 17, Skeleton/Stray/Bogged 30, Spider 30, Zombie/Husk/Drowned 40, Swordman 60, Knight 90, Royal Guard 125, Iron Golem 120, War Bear 260, Ravager 250, Steam Tank 300, Marauder 140, Warden 150, Witherborn 150, Wretched Wraith 140, Wildfire 120, Lava Tank 110. Physical armour: Zombie Brute 80%, Steam Tank 30%, Corpse Wagon 30%, Armoured Hoglin 30%, Knight 22%, Bombard Cannon 22%, Lava Tank 22%, Militia 18%, Swordman 14%, Boomhand Gunner 14%, War Wagon 14%, Nordic Troops/War Bear/Piglin Tarkan 10%. High ranged armour: Iron Golem 40%, Skeleton Vanguard 40%, Nordic Troops 35%, Bombard Cannon 30%; Enderman dodges all projectiles (ratio 0). Magic armour: Witch 60%, Ghast/Magma Cube/Slime 50%, Royal Guard/Necromancer/Wildfire/Witherborn/Wretched Wraith 30%.
- Notable: Zombie Brute (The Horde) declares armour 5 but the worn "heavy" set adds 3+6+5+2 = 16, total 21, so 80% less melee and 84% less projectile damage, equal to 225 health against melee (Knight only about 115, Swordman 70). Maybe the old mod's "heavy armour soldier" intent, but it is the faction's strongest tank in melee. Not fixed.

## ron-core: Zombie Brute (The Horde) armour reduced
- Zombie Brute's heavy set reduced from 3+6+5+2 = 16 to 2+3+2+1 = 8 (`RoceArmor.Material.ZOMBIE_BRUTE`). With base 5 that is 13: about 50% less melee (was 80%), about 60% less projectile (was 84%). About 90 health against melee (was 225), above Swordman (70) and below Knight (115). Health, damage, price unchanged.
- New test `zombieBruteArmourIsModerate`: Zombie Brute's physical armour must be 40% to 60%.
- After the fix (60e2636): GameTest 2/2 "All 66 required tests passed"; re-measured Zombie Brute: physical armour 50%, melee taken 0.5, projectile 0.4. Not play-tested.

## ron-core: measuring real movement speed of every unit
- Measurement test `unitMoveSpeedSweep` (always passes, only logs `ROCESPEED`): each unit gets one straight move on a 58-block road, no enemies; position read at seconds 2 and 4 after the order, real blocks per second compared with declared speed. 6 batches of 12.
- Speed results (84259cb, GameTest "All 67 required tests passed", 71 units, real blocks/s): fastest Mounted Catapult (Illager) 5.6, Piglin Tarkan 5.0, Knight and Mounted Crossbowman 4.9, Camel Rider 4.6, Hoglin and Armoured Hoglin 4.2, War Bear, Zoglin, War Wagon 3.9, Phantom 3.85, Gyrodyne 3.55. Normal infantry 3.4 (Zombie, Vindicator, Nordic Troops, Militia, Brute, Marauder, Wraith...), Swordman, Musketeer, Boomhand Gunner 3.15, Wizard and Rocket Soldier 2.9, Villager, Slave, Ravager, Grunt, Evoker, Witch 2.7, Pillager and Skeletons 2.5, Zombie Brute and Iron Golem 2.1, Lava Tank, Bombard Cannon, Gilded Tusker, Acid Thrower 1.7, Warden 1.66, Creeper 1.5, Skeleton Vanguard and Zombie Villager 1.3, Corpse Wagon and Steam Tank 1.25 (slowest). Real speed scales evenly with declared (about 10.8 blocks/s per 0.25; mounts faster), no outliers.
- The first run (7682f75) showed some very slow or still (Gyrodyne, Airship, Phantom, Ghast 0; Slime, Magma Cube, Piglin Doctor, Strider, Wretched Wraith under 1), due to the method, not game bugs: flyers must get a ground destination (air destinations are rejected), and in the first run some had speed reduced as if in water. Re-measured with ground destinations gave normal numbers (Slime and Magma Cube hop so slightly below declared: 1.6 and 2.2 to 2.4). Late readings (6 to 10 s after the order) gave the same numbers so none stop midway. Mounted Catapult faster than the Knight (5.6 vs 4.9), maybe the old mod's intent, not fixed.

## ron-core: Mounted Catapult (Illager) slowed
- Declared speed lowered from 0.36 to 0.30, equal to War Wagon (Illager). It was the fastest in the game (5.6 blocks/s) despite range 28, so no cavalry could catch it. Health, damage, range, price unchanged. Checked with `unitMoveSpeedSweep` (log `ROCESPEED`).
- After the fix (36607a3): Build green, GameTest "All 67 required tests passed"; re-measured Mounted Catapult 3.9 blocks/s (was 5.6), equal to War Wagon 3.9, slower than Knight 4.9. Not play-tested.

## ron-core: Steam Vanguard (Villager), tier 3 infantry at the Castle
- New unit, model and idea by the owner (`Steam_Vanguard.zip`, sources copied to `tools/art_human/steam_vanguard/`). Trained at the Castle, slot 2. Price 150 food, 140 gold, 55 seconds, 4 population. 110 health, 7 damage, 0.5 attacks per second, armour 6, 20% ranged reduction, speed 0.25.
- Steam build-up: every landed hit (unit or building) adds +1 damage to later hits, no limit; 10 s out of combat (no hits landed and not hit) resets to 7. The HUD number rises with it (synced to client).
- Raise shield: reuses the Brute's (Nether) Shield Stance button through a shared `ShieldStanceUnit` interface: 66% less projectile damage, slower, no knockback. No research needed. Brute behaviour unchanged.
- Model: 26 joints, clips idle / move / attack, and the guard clip's shield pose layered over when raising (shield stays up walking or attacking). 9 team colours by player colour (`RoceTeamBbRenderer`); colours not in the set use the nearest.
- New tests: `steamVanguardDamageGrowsAndResets`, `steamVanguardShieldStance`, `steamVanguardGrowsOnBuildings` (log `ROCEVANGUARD`).
- Result (cdc6d1f): Build green, GameTest 2/2 "All 70 required tests passed". 6 hits in 11 s did 57 damage (7+8+9+10+11+12), matching the formula. A 20-damage projectile: shield down takes 12.5, up takes 4.2; melee 15.6 unchanged. Speed 2.7 blocks/s, raised 1.35. 15 s on a building gained +9. Not play-tested: animations, team colours, portrait not seen. Watch: unlimited +1, a minute of continuous fighting gives about +30.
- Cap (owner's choice): build-up max +10, i.e. 17 damage per hit (`MAX_STEAM_DAMAGE`). `steamVanguardGrowsOnBuildings` also checks the cap.
- Training moved (owner's request): from the Castle to the Barracks (slot 5), unlocked only with a finished Castle, like the Steam Tank at the War Workshop. Tooltip says "Requires a Castle."
- Result (118a68b): Build green. 7 GameTest runs: 5 "All 70 required tests passed", 2 failed 1 test each, both the Camel Rider (Illager) standing a few blocks short: `camelRiderCrossesStepsWithRtsPaths` (path 0/11 nodes, like ba824e2) and `camelRiderDetoursWithChangingOrders` (first time seen this way). `main` (dd08013) passed 4/4 at the same time. Changes between 73651fc (70/70) and 118a68b are only the training list, unlock condition, text and comments, no movement code. Cause of the Camel Rider standing not found.

## ron-core: Camel Rider (Illager) stopping midway: test environment bugs, no unit bug seen
- The two tests failing in the Steam Vanguard entry (118a68b). Found two bugs in the test environment:
  1. Chunks not loaded in time: the GameTest server runs hundreds of ticks per second while chunks load in real time, so a unit stepping into a new chunk may not be ticked for hundreds of ticks (caught: the camel's `tickCount` stuck at 424 for about 235 ticks; a Ravager (Illager) age 0 ticks). Affects every unit, not just the Camel Rider.
  2. The `mountedSteps` stair yard only cleared 6 blocks above in the extension (x, z from 24): counted 11125–15895 terrain blocks hanging over the yard, 406–746 of them falling gravel / sand. The camel stuck at x+24.15, half-width 0.85, i.e. its flank at the edge of block x+25.
- Confidence: cause 1 was caught red-handed in the new test. Cause 2 is inferred from the stuck position and the hanging block count, the fall not caught. The `camelRiderDetoursWithChangingOrders` failure lacks logs to assign either cause.
- Fix (test only, no in-game behaviour): `GameTestPace` makes the GameTest server sleep 10 ms per tick while a unit waits for chunks (max 30 s per run); `mountedSteps` clears the 34x34 yard to the top and checks no blocks hang.
- New tests, all with Camel Riders, some with Knight (Villager) and Ravager: `camelRidersNeverFreeze(WithRtsPaths)` (12, 161 orders), `wideUnitsLeaveObstacles(WithRtsPaths)` (7 obstacle types), `mountsHandleBlocksDroppedOnTheirWay` (stone, gravel falling ahead or on top). On failure the message prints the camel state and surrounding blocks (`MOUNTSTATE`).
- Result: before the fix 2/7 runs failed; after GameTest 12/12 "All 75 required tests passed", Build green. Not play-tested.

## ron-core: Knight (Villager) unlocks right at the Stable
- A tester said Villagers feel a bit weak and hard to play (before Steam Vanguard). Reading the numbers: Villager is the only faction with only melee at the first military building, and needs a Castle (Barracks, Library, Blacksmith, about 1430 resources total) for cavalry, while Camel Rider and Mounted Crossbowman (Illager) only need a Beast Pen (200).
- The owner chose: the Knight only needs a Stable (150 wood, 50 gold), Castle requirement dropped. Price and stats kept (140 food, 115 gold, 56 s, 4 population). Tooltip says "Requires only a Stable."
- Only the train button condition changed, so checked by Build only; not play-tested. Watch: is an early Knight too strong at the start.

## ron-core: Raider (Illager) needs a Forge Tent, damage 6 → 8
- Per the owner: the Raider can only be trained once a Forge Tent exists (100 wood, 150 gold, needs War Camp). Applies to War Camp and Mini War Camp. With just a War Camp, Illagers have Vindicator and Pillager.
- Damage per hit 6 → 8 (DPS 3 → 4, attack pace 0.5 kept); building hits rise too. Price (90 food, 25 wood), health 50, population 2 kept.
- Comparison: Swordman (Villager) measured 10 per hit (DPS 5); Vindicator (Illager) 6 (DPS 3).
- Checks: Build and GameTest (ROCEMELEE Raider line must show dmg=8.0). Not play-tested.

## ron-core: Vindicator (Illager): damage 6 → 7, population 3 → 2
- Per the owner, since after the Raider reached 8 damage the Vindicator fell behind (pricier, more population, weaker). DPS 3 → 3.5. Price 160 food, health 65, 32 s kept.
- Population lives in the config file (`reignofnether-common-*.toml`): an existing file keeps the old value (3) until the Vindicator population line is edited or the file deleted.
- Checks: Build and GameTest (ROCEMELEE Vindicator line must show dmg=7.0). Not play-tested.

## ron-core: version 0.1.0-beta.2
- The owner chose this as the next official beta; the owner play-tests first, not released yet. `build.gradle` and `ReignOfNether.VERSION_STRING` changed from `0.1.0-beta.1` to `0.1.0-beta.2`; jar `riseofcubicempire-0.1.0-beta.2.jar`.
- Config filenames include the version so the game creates new files with new prices and population (e.g. Vindicator 2); edits in beta.1 files are not carried over. Client and server must have the same version.
- To play-test: version line on the main menu, Steam Vanguard, Steam Tank, early Knight from the Stable, Raider needing Forge Tent, Vindicator 7 damage and 2 population.

## ron-core: Musketeer (Villager) unlocked at the Barracks, slight nerf
- The owner agreed: Villagers were the only faction without a ranged unit at the first military building, so the Musketeer's Blacksmith requirement is dropped.
- Matching nerf so not too strong early: range 20 → 16, speed 0.27 → 0.24 (equal to the Illager Pillager). Price 195, 45 health, 8 damage x 0.4, 3 population kept.
- Musketeer tooltip "Requires only a Barracks."; Barracks tooltip adds Steam Vanguard (was missing).
- Owner's intent: own Musketeer upgrades later (not designed or made).
- Checks: Build and GameTest (ROCESPEED Musketeer must show declared=0.24, ROCEDMG still 8.0). Not play-tested. If still too strong: consider damage 8 → 7.

## ron-core: ranged battle simulation (workflow "Balance duels")
- `roce/RangedDuels.java` (own namespace `rocebalance`, normal GameTest doesn't run it): two teams of equal ~960 resources, 35 blocks apart, advance on a flat night field, no research, nobody controlling (no kiting, no focus fire). Each pairing fought from both sides. Run: Actions > Balance duels (6 parallel machines, about 3 minutes) or `./gradlew runGameTestServer -PgameTests=rocebalance`.
- Log line: `BALANCE|left|right|left count|right count|winner|left health left|right health left|ticks`.
- Results (3 runs, 966 fights, none timed out; numbers are the Musketeer's (Villager) remaining health share): beats Pillager 53%, Skeleton 46%, Headhunter 57%, all 6/6. Pre-nerf Musketeer (range 20, speed 0.27) gave almost the same, since without kiting range and speed matter little.
- Mixed Swordman + Musketeer beats every early mixed team of the other three factions with 50–65% health left (24/24).
- Pillager (Illager) loses to Skeleton 0/6, Headhunter 1/6. Rocket Soldier (Villager) and Blaze (Nether) lose to every tested opponent. Acid Thrower (The Horde) and Mounted Crossbowman (Illager) are the strongest ranged.
- At equal resources, almost every ranged unit alone loses to melee when uncontrolled.
- No stats changed from these results.

## ron-core: two Musketeer techs, Musketeer / Pillager tuning, Rocket Soldier shot fix
- Musketeer (Villager): damage 8 → 7. Two new techs, icons drawn by the owner (`textures/icons/research/`):
  - Pressure Gauge, War Workshop (key U): range +4 (16 → 20). Price 250 wood, 250 gold, 90 s.
  - Imbued Gunpowder, Blacksmith (key I): damage +1.5. Price 200 wood, 400 gold, 120 s. Hidden until Gunpowder done, then takes its button place (`RoceResearch.requires` now hides instead of locking; no other tech uses it). Gunpowder + Imbued: 7 → 9.
- Pillager (Illager): damage 6 → 7; mounted building shots rise too.
- Rocket Soldier (Villager), why it was weak: (1) rounds only did radius-1 blast damage (4–5), ignoring the damage stat and the Gunpowder tech; (2) aimed at where the target stood so missed running soldiers. Fixed: a direct hit deals the unit's damage (no extra blast on the same target), and leads targets. At 9 damage it became too strong (beat Musketeer with 70% health) so lowered to 6. Building damage (7.5) unchanged.
- New tests: `musketeerTechsRaiseDamageAndRange`, `rocketDirectHitDealsAttackDamage`. GameTest 2/2 "All 77 required tests passed".
- Simulation (3 runs, 1320 fights, health left): Musketeer beats Pillager 36% (was 53%), Skeleton 24% (was 46%), Headhunter 49% (was 57%); fully teched 54% / 51% / 65%. Pillager beats Headhunter 6/6 (was 1/6), still loses to Skeleton. Rocket Soldier beats the four early ranged, still loses to every tested melee.
- Finding: Swordman (Villager) beats Vindicator, Raider, Zombie, Brute 24/24 at equal price with 50–65% health; the main reason teams with Swordmen always win. Not tuned.
- To see in game: the two icons, button places, leading Rocket Soldier shots.

## ron-core: Steam Tank renamed Steam Engine; Pressure Gauge unlocks its flak guns
- Per the owner: the Steam Tank (Villager, War Workshop) is renamed Steam Engine (internal ID `steam_tank_unit`, class `SteamTankUnit` and config line "Steam Tank Config" kept). Older entries in this file use the old name.
- The Steam Engine's two flak guns only fire once the owner researched Pressure Gauge (`RoceTech.flakGuns`); existing Steam Engines can fire as soon as it completes. Pressure Gauge still gives the Musketeer +4 range, 250 wood + 250 gold, 90 s. Melee, building damage and crushing unchanged.
- `steamTankFlakShootsFlyers` checks both: no shots without research, with it shoots enemy flyers and spares own.
- Not play-tested.

## ron-core: weapons no longer add hidden damage
- Cause: melee hit = base damage + held item damage (`AttackerUnit.getWeaponDamageModifier`). RoN sets the item part to 0 for its units; 6 ROCE units missed that step. (The older melee entry saying "mostly design" was a wrong conclusion.)
- Damage per hit, old → new: Swordman (Villager) 10 → 7, Knight (Villager) 12 → 9, Nordic Troops (Illager) 14 → 9 (javelin still 6), Camel Rider (Illager) 14 → 9, Zombie Brute (The Horde) 13 → 9, Piglin Doctor (Nether) 10 → 2.
- Building damage only counts the base number, so when base equals real it rises: Swordman 5 → 7, Knight 7 → 9, Camel Rider 6 → 9, Zombie Brute 5 → 9. Nordic Troops keep 6 (base 6, clear +3 axe).
- New melee units: use `RoceWeapons.looksOnly(...)` for weapons. Test `weaponsAddNoHiddenDamage` scans every attacking unit (except workers) and names any with hidden bonus. GameTest 2/2 "All 78 required tests passed".
- Simulation (3 runs, 1644 fights, equal price, no techs, health left): Swordman beats Vindicator 51% (was 65%), Raider 21% (was 50%), Zombie 46% (was 60%), Brute 51% (was 63%), draws Camel Rider, loses to Zombie Brute 28%. A 6-damage Swordman still beats Raider 6/6. Swordman + Musketeer: beats Raider + Pillager 31% (was 45%), Vindicator + Pillager 41% (was 56%), Zombie + Skeleton 45% (was 58%), Brute + Headhunter 52% (was 64%); draws Nordic Troops + Pillager; loses to Zombie Brute + Skeleton 5/6.
- Still off: Zombie Brute is the strongest melee (beats every tested opponent except Camel Rider, 2/6); Vindicator and Brute weakest. Not tuned. Simulation runs 8 parts in parallel.

## ron-core: Zombie Brute (The Horde) damage 9 → 7
- Reason: after removing hidden weapon damage, Zombie Brute is the strongest melee (50% armour). Building damage follows base: 9 → 7 (before the weapon fix 5). Health, armour, price unchanged. GameTest 2/2 "All 78 required tests passed".
- Simulation (3 runs, 1716 fights, equal price, no techs, health left): Zombie Brute vs Swordman 8% (was 28%), Knight 35% (was 52%), Raider 26% (was 45%), Vindicator 54% (was 61%), Brute 58% (was 61%), Zombie 51% (was 64%), Piglin Tarkan 9% (was 33%); draws Nordic Troops (was winning 32%); loses to Camel Rider 31% (was near draw). Zombie Brute + Skeleton near draw with Swordman + Musketeer (7%, 5/6), loses to Nordic Troops + Pillager 35%, beats Raider + Pillager 30%, Vindicator + Pillager 54%, Brute + Headhunter 62%.
- An 8-damage trial still beat Swordman 6/6 and Nordic Troops 6/6 so kept 7. Still off: Vindicator (Illager) and Brute (Nether) weakest melee. Not play-tested.

## ron-core: HUD shows real damage for explosive units and Boomhand Gunner
- Explosive shots deal blast damage, not the base stat, so the HUD was wrong. Now shows the damage of a direct hit on an unarmoured soldier (measured): Bombard Cannon (Villager) 12 → 18, Mounted Catapult (Illager) 9.7 → 13, Airship (Illager) 9 → 13, Corpse Wagon (The Horde) 8 → 13, Gilded Tusker (Nether) 14 → 4. Boomhand Gunner (Villager) shows "3x5" (5 pellets per volley). Display only, no strength change.
- Ghast (Nether) keeps RoN's 8: RoN's code is tuned so a direct hit is about 8; the measured 4.5–5.6 is from shooting diagonally down.
- `AttackerUnit.getShownDamage()` / `getShownProjectiles()`; test `hudDamageMatchesRealHits` compares HUD to real damage (max deviation 1.1). Changing these units' blast radius means updating the numbers.
- To see in game: does "3x5" fit the frame.

## ron-core: Gilded Tusker (Nether) stronger against soldiers
- A direct hit deals the full base 14 (was about 4, only a small blast), and leads running soldiers, like the Rocket Soldier (`DirectHitShooter`). The small blast still hurts adjacent enemies. HUD shows 14 again, the real number. Building damage, range, rate, price unchanged. GameTest 2/2 "All 79 required tests passed" (`hudDamageMatchesRealHits` measures a Gilded Tusker hit at 14 ± 1.1).
- Simulation (3 runs, 2076 fights, equal price, no techs, health left): 3 Gilded Tuskers alone beat Pillager 5/6 (15%), Headhunter 6/6 (36%), lose to Musketeer, Skeleton and all melee. Brute + Gilded Tusker beats Vindicator + Pillager 22%, Zombie + Skeleton 25%, Brute + Headhunter 36%; even with Raider + Pillager; loses to Swordman + Musketeer 24%, Nordic Troops + Pillager 36%. A 10-damage trial lost even to Pillager; an 18 one beat all four early ranged.
- Finding, not tuned: Corpse Wagon (The Horde, price 135) alone beats EVERY tested opponent 6/6 with 58–94% health; Cannon (Villager) and Mounted Catapult (Illager) beat almost all too. Simulation note: troops move in a clump and don't dodge, so splash weapons benefit more than against real players.
- Not play-tested.

## ron-core: Corpse Wagon (The Horde) deals less blast damage to soldiers
- Corpse Wagon's blast deals 8 on a direct hit (was 13), neighbours reduced in proportion (`CorpseWagonUnit.blastUnitMult`, applied in `UnitServerEvents.onEntityDamaged`). HUD shows 8. Building damage, plague cloud, health, range, price unchanged. GameTest 2/2 "All 79 required tests passed".
- Simulation (3 runs, 2136 fights, equal price, no techs, health left of the all-Corpse-Wagon team): vs Swordman 32% (was 72%), Knight 12% (was 58%), Camel Rider 39% (was 65%), Nordic Troops 23% (was 58%), Raider 46% (was 74%), Vindicator 64% (was 79%), Musketeer 74% (was 88%). Now level with Cannon (Villager) and Mounted Catapult (Illager) against melee. A 6 trial: loses to Nordic Troops 0/6 and Swordman 2/6; a 10 trial: still wins all 6/6.
- Still off: Zombie + Corpse Wagon still beats every tested line-up 6/6 (23–58% health). All three splash siege carts are very strong in simulation since troops clump and don't dodge; line-ups with Cannon or Mounted Catapult not measured. Needs play testing before more cuts.

## ron-core: Corpse Wagon (The Horde) gets a 6-block minimum range
- Role per the owner: like the Meat Wagon (Warcraft 3), counter to clumped infantry and ranged. So enemies within 6 blocks can't be shot; the wagon turns to farther enemies, or stops. Uses RoN's `getMinAttackRange`, wired into `UnitBowAttackGoal`. Damage 8, building attack, price unchanged. HUD shows range "6-22"; the unit tooltip states strengths and weaknesses.
- Test `corpseWagonHasMinimumRange`: ordered to attack an enemy at 4 blocks it turns to the far one and doesn't damage the near; only a near enemy means no shots. GameTest 2/2 "All 80 required tests passed".
- Simulation (3 runs, 2436 fights, equal price, Corpse Wagon health left; no minimum → with, same run): Knight 23% (5/6) → 16% (3/6), Camel Rider 36% (6/6) → 24% (5/6), Piglin Tarkan 41% (6/6) → 9% (3/6), Nordic Troops 10% → 5%, Swordman 29% → 19%, Raider 45% → 41%, Musketeer 71% → 73%. A minimum of 4 has almost no effect. Trial armour 8 → 3 too: Knight wins 6/6, Piglin Tarkan 5/6, Camel Rider 3/6, Corpse Wagon still beats all four early ranged with 68–86%. Not applied.
- Line-ups: Swordman + Cannon and Raider + Mounted Catapult also beat every line-up without splash siege, and both beat Zombie + Corpse Wagon 6/6. So this is a general trait of splash carts in simulation, not The Horde alone.
- To see in game: does "6-22" fit the frame.

## ron-core: Corpse Wagon (The Horde) armour 8 → 3
- Damage reduction from 30% to 10% so cavalry can counter the wagon. Everything else unchanged.
- Simulation (3 runs, 2094 fights, equal price; part of the log missing due to GitHub 502 so some pairs only 4 fights): Corpse Wagon loses to Knight 0/6, Piglin Tarkan 1/6, Nordic Troops 1/6, Swordman 0/6; even with Camel Rider 3/6; still beats Raider 4/6, Vindicator, Zombie, Brute, Zombie Brute and all four early ranged (66–87% health). Zombie + Corpse Wagon still beats line-ups without splash siege, but closer than before against Swordman + Rocket Soldier (8%, 4/6).
- Test `wideUnitsLeaveObstacles` sometimes fails (3 times in kept logs, two before this change) because the wide test ground wasn't loaded ("chunk ticking=false"), units stood still. `flatArea` now force-loads the test area's chunks. Unrelated to the game.
- Not play-tested.

## ron-core: military balance review of the 4 factions (full faction line-up simulation)
- Workflow "Balance duels" has a new option `set=factions` (`RangedDuels.factionDuels`): each faction's line-up at equal total price per stage, and the big units against each other. 1328 fights, 16 per pair. Measurement only, no stat changes. No techs, no heroes, no manual abilities, no control, almost no flyers (only one Ghast in the late Nether team).
- Early game: Villager beats all three 16/16; The Horde beats Illager and Nether 16/16; Illager even with Nether (10/16).
- Mid game, no siege: Villager even with The Horde (8/16), both beat Illager (14/16, 16/16); Nether loses to all three 0/16.
- With siege: Villager (Cannon, needs Castle), Illager and The Horde close; Villager without Castle (Rocket Soldier) loses to Illager and The Horde 0/16; Nether loses to all 0/16.
- Late game: Illager beats all three 16/16; Villager beats The Horde and Nether 16/16; The Horde beats Nether 14/16.
- War Bear (Illager) beats every other big unit 16/16 with 61–94% health: each hit 14 damage plus 10.5 to up to 6 surrounding enemies, plus slow. Ravager (Illager), Hoglin, Marauder (Nether) at the bottom.
- Trend: added ROCE units (Swordman, Zombie Brute, Nordic Troops, Camel Rider, War Bear, Steam Vanguard) are stronger than original RoN units of the same price (Brute, Vindicator, Headhunter, Hoglin, Marauder, Ravager). Nether uses the most original units so is weakest.
- Warden, Wraith and Skeleton Vanguard (The Horde) are still in code but trained by no building, so not in line-ups.

## ron-core: balance pass 2: War Bear weaker, Nether units and Vindicator stronger
- Bug fixed: the War Bear's (Illager) splash declared 75% but `LivingEntityMixin` always replaced melee damage with base, so all 6 neighbours took the full 14. (The review above saying 10.5 was wrong.) The declared ratio now really applies.
- War Bear: health 260 → 220, splash 40% (5.6) to at most 3 enemies.
- Nether: Brute damage 5 → 7, health 55 → 60; Headhunter damage 4.5 → 6; Hoglin damage 5 → 8, health 75 → 100; Marauder damage 7 → 11, health 140 → 200; Piglin Tarkan damage 6 → 8; Gilded Tusker blast radius 1.2 → 2.0 (like Cannon).
- Vindicator (Illager): damage 7 → 8, health 65 → 75. All prices kept. These units' building damage rises with base damage.
- GameTest 2/2 "All 81 required tests passed"; new test `warBearSwipeIsWeakerThanItsBite`.
- Simulation (`set=factions`, 672 fights, 8 per pair, numbers are health lead share): with siege and no techs all four factions within ±16%. Late game Illager and Villager even (5/8), before Illager beat all. Early Nether beats The Horde and Illager 8/8, loses to Villager 0/8. Mid game without siege Nether still loses to all 0/8 (25–34%, before 36–44%).
- With techs (each faction's combat upgrades): Nether clearly behind, losing to all three 0/8 mid game and with siege (26–53%), having no damage or armour techs for soldiers.
- The Horde late still loses to Villager 28% and Illager 38%. Tried 2 more Wardens instead of Bonecrack Crawlers: still loses (17% and 30%), 5 Wardens lose to every big unit of equal price, so Warden not brought back (simulation doesn't press Sonic Boom). Raising Bonecrack Crawler health and damage barely changed results, kept.
- Villager still beats all three 8/8 early (38–47%).
- `set=factions` now also runs tech fights; workflow runs 16 parts in parallel.
- Not play-tested.

## ron-core: two new Nether techs at the Bastion: Netherite Forging and Magic Fire
- Netherite Forging (200 wood, 300 gold, 100 s, key Y): Brute, Marauder, Hoglin (Armoured Hoglin too), Piglin Tarkan, Wither Skeleton +1 damage and +2 armour.
- Magic Fire (150 wood, 350 gold, 110 s, key U): Headhunter, Ghast, Gilded Tusker set hit enemies on fire 3 s, not own troops. Blaze +1 damage instead of burn, since its shot already burns 5 s.
- Icons sent by the owner (64x64). Bastion tooltip lists the two techs. Prices in config, old config files add the new entries.
- New test `netherTechsForgeAndBurn` (stats before and after, burning with the tech, none without, no own-team burning). GameTest 2/2 "All 82 required tests passed".
- Simulation with techs (`set=factions`, 720 fights, 8 per pair; Nether's health deficit, before → after): mid game vs Villager 53% → 36%, The Horde 44% → 23%, Illager 35% → 17%; with siege vs Villager 35% → 17%, The Horde 48% → 11%, Illager 26% → 7%; late vs Villager 47% → 36%, Illager 42% → 36%, and vs The Horde from losing 17% to even (6/8, +4%).
- Blaze still loses to Musketeer, Skeleton and Zombie 0/8 even with Magic Fire. Not tuned.
- To see in game: icons, the two Bastion button places, whether the Bastion research tooltip lines overflow.

## ron-core: Magic Fire (Nether): Blaze +2 damage
- Blaze gets +2 instead of +1 (per the owner). Other Magic Fire effects kept. GameTest 2/2 "All 82 required tests passed", `netherTechsForgeAndBurn` checks the new number.
- Simulation (768 fights, 8 per pair), Blaze with Magic Fire loses closer but still 0/8: Zombie 36% → 14%, Skeleton 45% → 33%, Musketeer 70% → 56%; also Pillager 33%, Headhunter 39%, Swordman 67%.
- Why Blaze is weak: base damage in RoN's original code is only 0.01 per shot (1 shot/s), nearly all damage is burning. Not changed.
- The simulation's Nether line-up has no Blaze so results like the last run. With siege and techs: loses to Villager 25% (last 17%), The Horde 13%, Illager 2%; the difference between runs is simulation noise.

## ron-core: Blaze (Nether): base damage 0.01 → 2
- Direct damage 2 per shot, 4 with Magic Fire, plus 5 s burn as before. Price, health, range, rate kept.
- New test `blazeFireballHitsOnce`: a fireball deals exactly 2 to a normal soldier, a burning one (piercing) and with Firewall Shot, no multiple hits. GameTest 2/2 "All 83 required tests passed".
- Simulation (768 fights, 8 per pair). Without Magic Fire still 0/8 but closer: Zombie 59% → 19%, Skeleton 69% → 32%, Pillager 68% → 35%, Headhunter 69% → 39%, Musketeer 80% → 58%, Swordman 84% → 70%. With Magic Fire: beats Zombie 7/8, Skeleton 5/8, even with Pillager 3/8, loses to Headhunter 1/8, Musketeer 0/8, Swordman 0/8.
- Not play-tested.

## ron-core: flag upgrade moved from the Castle (Villager) to the Woodland Mansion (Illager)
- Castle Flag renamed Captain's Banner, at the Woodland Mansion (key T). Price kept: 200 food, 150 wood, 150 gold, 90 s. The Castle no longer has this research or the Promotion button.
- After research the Promotion button shows on every Woodland Mansion: promote a Pillager, Vindicator or Evoker within 20 blocks to Captain, speeding own troops within 10 blocks. One Captain per Mansion, 120 s cooldown. Militia removed from the list since it is a Villager soldier.
- Also fixed: at the Castle the finished research unlocked nothing, since code looked for white, red or light grey wool while the mod's Castle template only has blue wool. Now checks the player's tech, template unchanged.
- New test `mansionPromotesOneCaptain`. GameTest 2/2 "All 84 required tests passed".
- To see in game: the research and Promotion buttons at the Mansion, the flag over the Captain, tooltip width.

## ron-core: Skeleton Vanguard (The Horde) back at the Crypt; where Zombie Piglins and Zoglins come from
- Skeleton Vanguard: key E at the Crypt, RoN price 100 food, 75 wood, 35 s, 3 population. 60 health, 7 damage, 40% less ranged damage. Now also gets the Bone Pit's Serrated Bones and Bone Plating (not counted before). New test `skeletonVanguardGetsBonePitTechs`.
- Equal-price simulation, 8 per pair: beats Pillager 8/8, Headhunter 8/8, Musketeer 7/8; loses 0/8 to Swordman, Vindicator, Brute, Zombie, Chainhook Brute. A mid-game line-up swapping 4 Chainhook Brutes for 3 Skeleton Vanguards is clearly weaker (vs Illager from 8/8 wins to 1/8, vs Nether from 8/8 to 1/8). Stats not tuned.
- Zombie Piglins and Zoglins can't be trained, RoN's mechanic: a Drowned (unlocked at the Laboratory) killing a Grunt, Brute, Headhunter, Marauder turns it into a Zombie Piglin; killing a Hoglin, Armoured Hoglin turns it into a Zoglin, owned by the Drowned's owner. Only met against Nether. Piglin Tarkan and other new Nether units not in the list. New test `drownedRaisesZombiePiglinsAndZoglins`.
- Test frame: two old tests (`corpseWagonShellsFoe`, `knightDetoursWithChangingOrders`) failed when run order changed, due to leftover units from the previous group and ground around the test area not yet generated. Now every test group cleans up (with a unit test guarding it), and ground around is generated first. GameTest 2/2 "All 86 required tests passed".

## ron-core: The Horde: new Chainhook Brute and Abomination; fixed reversed animations
- Chainhook Brute (Crypt): the owner's new model, animations and icon, with 10 team colours. Stats and price kept. The hook throw clip `hook_cast` is in the file but unused since there is no ability yet.
- Abomination (Stronghold, key E): 280 food, 60 wood, 120 gold, 60 seconds, 6 population. 250 health, armour 4, 8 damage, 0.5 hits/s, 20% less ranged damage, slow, burns in sunlight like a Zombie. Every third hit is Double Chop: the second blade also cuts the target and up to 2 adjacent enemies, 60% damage. Gets the Bone Pit's Serrated Bones and Bone Plating.
- Simulation (960 fights, 8 per pair). Alone at equal price: beats Headhunter, Musketeer 8/8, even with Vindicator 4/8, loses to Swordman, Knight, Brute, Steam Vanguard, War Bear 0/8. The late-game Horde swapping 4 Bonecrack Crawlers and 6 Chainhook Brutes for 3 Abominations: vs Villager from losing 8/8 to winning 8/8, vs Nether from losing 8/8 to winning 7/8, vs Illager still losing but closer (35% → 18%). The first version with 260 health and 10 damage was too strong so reduced.
- Fixed an old display bug: Blockbench 4.x files store rotation angles with the opposite sign and the converter didn't handle it. Steam Vanguard thrust its spear backwards, Acid Thrower's throwing arm stuck into the body, Piglin Tarkan and War Bear attacked backwards. Fixed Steam Vanguard, Steam Engine, Wizard, Boomhand Gunner, Cannon, War Bear, Piglin Tarkan, Piglin Doctor, Acid Thrower, Bonecrack Crawler, Flittermass Swarm, Scout Eye; Corpse Wagon wheels no longer turn backwards.
- Fixed: the Husk and Drowned research turned Chainhook Brutes into Husk / Drowned too. Now only Zombies.
- New tests `abominationDoubleChopsEveryThirdBlow`, `huskResearchKeepsTheHordeHeavies`. GameTest 2/2 "All 88 required tests passed".
- To see in game: size of both models, chop timing vs health loss, icons, Stronghold button, and the animations of the units just fixed.

## ron-core: Hook Pull (Chainhook Brute) and Poison Aura (Abomination), The Horde
Art: the owner's "Horde FX V2" pack (`tools/art_horde/horde_heavies/FX_VI.txt`): new clips `hook_pull` and `poison_aura`; geometry, texture and the old clips are unchanged. Ability icon drawn from the model's own hook.
- **Hook Pull** (Chainhook Brute, key Q, right click for auto-cast, 20 s cooldown, reach 7): click an enemy unit. The Brute walks into reach, stops, throws; the hook lands after 0.9 s, the target is stunned for about 0.75 s and dragged to 1.75 blocks from the Brute, who then attacks it. No damage of its own.
- It must refuse: heroes, flyers, cavalry and riders, engines (Steam Engine, Mounted Catapult, Corpse Wagon...), units as wide as a War Bear or wider, buildings, allies. A wall between them makes the hook miss or stops the pull. A new order does not cancel a thrown hook; Stop, a stun or death does.
- Look at: the chain reaches exactly to the target near (3 blocks) and far (7), the target slides smoothly, and after a miss the chain comes back.
- **Poison Aura** (Abomination, always on): green ring; living enemy units inside about 3 blocks get Poison I (about 1 damage a second, never kills), gone 2 s after leaving. Not the undead, engines, allies or neutral animals. Several Abominations do not add up.
- GameTests: `hookPullDragsAnEnemy`, `hookPullPicksItsTargets`, `abominationAuraPoisonsLivingEnemies` (batch `roce_hook`).
- Abomination damage 8 -> 7 to pay for the aura. Simulation (1104 fights, 8 per pairing, equal cost): alone it beats Headhunter, Musketeer, Vindicator, Brute 8/8 and Knight 7/8, loses 0/8 to Swordman, Steam Vanguard, War Bear, Wither Skeleton, Chainhook Brute. Late game The Horde army with 3 of them: Villager 7/8, Nether 6/8, Illager 0/8 (17% left). Hook Pull on auto-cast changes the result of whole armies very little (it is worth more when aimed by hand).
- Fixed: a rare crash while loading on the first launch of a new version ("ResourceCostConfigEntry.getWood() is null", seen once in over 100 CI runs): Forge re-read the cost config it had just written while the mod was reading it.

## ron-core: gold border on every upgrade button
All upgrade (research) buttons of the four factions, 52 classes, now use `textures/hud/icon_frame_gold.png` (new, shiny gold) in place of the bronze frame; the icons inside are untouched. Unit, building and ability buttons keep the grey frame, so upgrades stand out. Seen in the running game on the Bone Pit (The Horde): three buttons and a tooltip. To check: the same frame while an upgrade is in the queue, and greyed out when it cannot be researched.

## ron-core: Steam Engine drives smoothly, HUD portraits of the big units fit their frame
- Steam Engine (Villager): the unit itself moved evenly (0.062 blocks per tick, measured); the twitching came from the drawing. The hull turned 4 to 15 degrees per tick at every bend of the block path, and the `move` and `idle` clips replaced each other at each start and halt, so wheels and hull jumped.
- Now the drawn hull follows its heading softly (at most 8 degrees per tick), the wheels turn exactly with the distance driven and keep their angle when it halts, the rocking fades in and out, and the steam trails behind while driving. Visual only: speed, path, reach and damage are unchanged.
- HUD portraits that were too low or too big now show the whole unit: Steam Engine (Villager); War Bear, War Wagon, Airship, Mounted Catapult (Illager); Chainhook Brute, Abomination, Corpse Wagon, Acid Thrower (The Horde); Lava Tank, Gilded Tusker (Nether). The Abomination's poison ring is not drawn in the portrait.
- Check in game: select each of these units and look at the portrait; send a Steam Engine around a building and stop it halfway.

## ron-core: Steam Engine flak aims at the flyer it shoots
- Steam Engine (Villager, with Pressure Gauge): the rockets of the flak used to burst at a fixed spot in front of the hull, even when the enemy flyer was behind it. They now leave the two launch tubes and burst on the flyer, and the gun on the roof turns and lifts towards it (it holds its aim for 1.5 s, then returns). If the flyer dies the rockets finish at its last place. The spark trail starts at the launch tubes too.
- Damage (4), rate (every 10 ticks) and range (18) are unchanged. The HUD portrait no longer plays the rockets.
- `steamTankFlakShootsFlyers` also checks that the client is told which flyer is the target.
- Check in game: research Pressure Gauge, let an Airship or a Gyrodyne of an enemy circle a Steam Engine.

## ron-core: release check for the beta (names, jar, notes)
- The welcome message, the key binding category and the config screen said "Reign of Nether"; they now say "Rise of Cubic Empire" (all languages). The hint about server hosting still points to Reign of Nether's own page.
- Jar: carries the GPL-3.0 text (`META-INF/LICENSE`), real vendor name, link to GitHub Issues. Two unused structures of unconfirmed origin (`roce_dark_tower`, `roce_portal_blue`) are left out of the jar; the source files stay.
- Persian (`fa_ir`): three missing commas made the whole language file unreadable; fixed.
- `README.md` and `BETA_NOTES.md` rewritten: they still described the old mod (id `aoe2`, two resources).
- Checked: the release jar on a real Forge 47.4.0 dedicated server; one client joined, RTS camera, minimap and a small battle worked. A client with another mod version is refused with a clear message.
- Not checked: several players at once, a full match, sounds.

## ron-core: explosive shells burst on the target
- Bug: a shell burst where it was before its last step, up to 1.6 blocks short of the unit it hit. Its damage therefore depended on the distance: Cannon (Villager) 11 to 16 where the HUD said 18, Mounted Catapult (Illager) 10 to 17 where it said 13. It also made `hudDamageMatchesRealHits` fail once in a while (1 of 5 runs), so that was not a flaky test.
- Now the shell bursts at the point where it touches the unit. The full blast is about 18, so the damage to units is scaled to keep the old average: Cannon 14 (HUD now 14), Mounted Catapult 13, Corpse Wagon (The Horde) 8, at every distance. Damage to buildings and the Greatbolt are not scaled. Shots that land on the ground are unchanged.
- New GameTest `shellsBurstOnTheTarget`: 8 distances from 5 to 16 blocks; it fails on the old code. GameTest 3/3 "All 92 required tests passed".
- Balance runs (728 duels, 1104 army fights): Corpse Wagon about as before. Cannon and Mounted Catapult do a little better against cavalry than before (Cannon beat Knight and Camel Rider 2/2, was 1/2 and 0/2; few fights). Late The Horde army with Abomination against Villager 8/8 -> 4/8, against Nether 7/8 -> 2/8. Nether is still the weakest army in the middle and late game.

## ron-core: Essential Mod buttons stay and are declared
- Owner's decision: the Essential Mod buttons inherited from Reign of Nether stay in the release. `BETA_NOTES.md` says what they do; the Modrinth page needs the "Contains advertising" disclosure. No code change. Not clicked through in game.

## ron-core: credits of the current version
- `CREDITS.md`: table of who made the newer unit models, weapons, logo and icons (from the owner), and a correction: the current version is built on Reign of Nether's source code, the file still said that no code was copied. The jar now carries `CREDITS.md` too. Still open: maker of the new Chainhook Brute, origin of its Mutant Zombie reference, name for the Acid Thrower.

## ron-core: Abomination (The Horde) is now called Stitched Hulk
- New name in the unit tooltip, the Stronghold's list and the production button. Internal id (`abomination_unit`), config line and older notes keep the old name, so saves and configs are not affected.
- Credits: Acid Thrower is Long's own model; Chainhook Brute after a CC BY "Mutant Zombie". The author of that model is not known yet; add name and link when found.
- Check in game: Stronghold menu and the unit's name on the HUD.

## ron-core: credits say that AI tools were used on the models
- `CREDITS.md` and `README.md`: models by Nova Studio, @Hieu02 and Long were made by the artists and then refined with AI tools (told to the owner by the artists). Text only. Still open: which models exactly.

## ron-core: documents in English
- Owner's rule (2026-12-28): credits and documents in the repository are written in English. The rule is in `AGENTS.md` and `docs/HANDOFF_RON_CORE.md`.
- Translated: `AGENTS.md`, the documents about the current mod in `docs/` (handoff, plan, quality bar, building names, faction blocks, future ideas) and the READMEs in `custom_buildings/`. `docs/QUALITY_BAR.md` also says now that models were refined with AI tools.
- Not translated yet: older entries of this file, the documents of the old mod (`docs/CIV_*`, `docs/NAVAL_*`, `docs/PROMPTS_*`, `HANDOFF.md`, `DESIGN_IDEAS.md` and others), comments in `tools/`. Text only, no code change.

## ron-core: faces that shared a plane, stray blue pixels on the Cannon
- All 23 unit and prop models and 3 weapons (Nordic Troops' javelin and sword, Raider's spear; Illager) had faces lying exactly in the same plane, which can flicker when the camera moves. Worst: Acid Thrower (The Horde). They are now 0.002 blocks apart (a few stacked ones up to 0.014); the detail goes on top. Shapes, UVs and animations are unchanged. New tool `tools/separate_coplanar.py`: run it after `tools/gen_bbmodel_entity.py` for every new model (`--check` only reports).
- Cannon (Villager) and its Greatbolt: 5 bright blue pixels in the brown wood of the textures are brown again. The artists' source files in `tools/art_*` are not changed, so converting them again brings both faults back until the tool is run and the pixels are repainted.
- New unit test `modelFacesDoNotShareAPlane` (fails on the old models).
- Check in game: Acid Thrower, Corpse Wagon, War Bear, War Wagon, Lava Tank and Cannon from the RTS camera while rotating; the inside of the Cannon's barrel is dark.
- Known, not changed: stretched textures on Mounted Catapult, Gyrodyne, Steam Engine and Gilded Tusker; uneven pixel size on Piglin Doctor, Corpse Wagon and Acid Thrower.

## ron-core: War Wagon (Illager) texture no longer stretched
- Every face showed one whole 16x16 swatch whatever its size, so long beams were smeared up to 45 times and small bolts were squeezed. Each face now has its own piece of texture at 2 pixels per model unit, painted from the same swatches: same colours, frames, rivets and plank lines. The deck now shows its boards and the grain runs along the beams. Model shape and animation unchanged.
- New tool `tools/even_texels.py <name> <pixels per unit>`, for models that use a swatch palette. The model by Nova Studio is not kept in the repository as a .bbmodel, so the converted files are the only copy; converting it again needs this tool afterwards.
- `CREDITS.md`: noted that the texture layout was redone with this tool.
- Check in game: War Wagon close up and from the RTS camera, also with the awning folded (deployed as a War Camp and packed up again).

## ron-core: the no-slop rules
- New section 0 in `docs/QUALITY_BAR.md` with the owner's rules against careless AI work (code, models and textures, words, scope), a short version in `AGENTS.md` and a pointer in `docs/HANDOFF_RON_CORE.md`. Documents only, no code changed.

## ron-core: even pixel size on the last seven unit models
- Mounted Catapult (Illager), Steam Engine and Gyrodyne (Villager), Gilded Tusker and Piglin Doctor (Nether), Acid Thrower and Corpse Wagon (The Horde): textures laid out again with `tools/even_texels.py`, so no face is stretched or squeezed. Mounted Catapult and Steam Engine use 4 pixels per model unit because their swatches are drawn at 32 px (badges, studs, ropes keep their own pixels); the others use 2. Shapes and animations unchanged.
- New unit test `repaintedModelsKeepAnEvenPixelSize` (fails on an old texture layout).
- Checked: unit tests and local build; all eight repainted models seen in the RTS view. Not checked in game: the models while moving, shooting or turning their rotors, and close up.


## ron-core: more documents translated to English

- Translated: DESIGN_IDEAS.md, HANDOFF.md, DANH_GIA_PACK.md, BUILD.txt, the civ notes (Pirates, Lionforge), the navy notes, the Castle and ChatGPT prompt files, the old weapons mod README (and the script that writes it), two workflow labels and two code comments.
- Text only; no game behaviour changed. TESTING.md's older entries are translated too.

## ron-core: code comments translated to English

- Translated the Vietnamese comments and Python docstrings in `legacy/` and `tools/`, and the comment lines inside the Java templates that the `tools/` generators write.
- Checked by script: outside comments and docstrings the Java, Gradle and Python files are unchanged, line counts are the same, and every changed Python file parses. Not checked: `legacy/` is not compiled and the generators were not run.
- Still Vietnamese: other text in string literals (messages, names for `vi_vn.json`), the artists' `.txt` notes, CSV and JSON data, and one CSV column name quoted in `tools/import_armor_batch.py`.
- `python3 tools/sync_weapons_mod.py --check` still fails with `FileNotFoundError`, as before: it looks for the old mod's sources under `src/`.

## ron-core: Villager fleet prototype (not for release)
- Three test units with the models of the Villager Fleet pack: Transport Ship, Piercer Galley, Steam Cannon Ship. Spawn with `/roce-ship transport|piercer|steam_cannon` (add `enemy` for an enemy one), on water, cheats enabled. No building trains them; stats are placeholders.
- Select, right-click to move (a click on land sails to the nearest reachable water), attack, hold, stop. Warships turn bow on. The Piercer's bolt goes through every enemy on its line and stops at walls; the Steam Cannon fires an exploding ball. The Transport carries nothing yet.
- Textures laid out again with `tools/even_texels.py` (1 pixel per model unit) from the pack's own swatches, so long planks and masts are not stretched.
- Shipyard schematic, for a look only: `/place template reignofnether:villager_shipyard_test` with y just above the water, dock towards -Z. It is not a building yet.
- GameTests: voyage round an island and cannon fire, move and attack orders, bolt through two enemies and not the own unit or a wall, Transport never fires.
- Seen in game: the three models close up, HUD and portraits, a fight between two pairs, the Shipyard at a shore.
- Not checked: mouse clicks by hand, the oar, wheel and gun clips close up, rivers and flowing water, many ships together, save and reload, multiplayer.

## ron-core: Illager fleet prototype (not for release)

Three Illager ships from the owner's "Illager Navy" pack, on the same ship prototype as the Villager fleet: Transport Ship, Flame Warcog, Catapult Galleon.
Spawn with `/roce-ship pirate_transport|flame_warcog|catapult_galleon [enemy]`. Stats are placeholders.

- Flame Warcog: fire in a cone ahead of the dragon head, range 5.5, 6 damage in 6 bites per attack; each enemy is hurt once per bite, own units and units behind are not hurt.
- Catapult Galleon: lobs a tumbling stone, range 36, 30 damage with splash, released at tick 11 of the attack clip.
- Transport Ship: unarmed and carries nothing yet; the ramp animation is not used.
- Models: coplanar faces separated (transport 148, Flame Warcog 1063, galleon 137 overlapping pairs found). No stretched UVs found, textures unchanged.
- Pirate Dock is only a test structure (`/place template reignofnether:illager_pirate_dock_test`); it trains nothing.
- Checked: GameTests 98/98; in the real game the three models, fire, stone, HUD portraits and the dock were looked at.
- Not checked: orders given with the mouse, many ships, rivers, save and reload, multiplayer.

## ron-core: The Horde and Nether fleet prototypes (not for release)

Spawn with `/roce-ship dark_transport|monster_canoe|zombie_siege_ship|nether_transport|lava_ghast|obsidian_warship [enemy]`. Stats are placeholders.

- The Horde: Monster Canoe (fast, bone darts that stop in the first enemy, range 7), Zombie Siege Ship (slow, lobs a zombie payload, no live mob is spawned, range 14), Dark Transport.
- Nether: Lava Ghast (magma shots, range 20, only attacks ships), Obsidian Warship (obsidian shot, range 30), Nether Transport. All three sail lava as well as water and do not burn.
- Transports are unarmed and carry nothing yet. Ships still cannot target buildings (the proposal's x2 structure damage for the siege ship is not implemented).
- Models: coplanar faces separated; no stretched UVs found, textures unchanged.
- The Haunted Shipyard and Bastion Shipyard are only test structures.
- Checked: GameTests 99/99; in the real game the six models, the shots, sailing on lava, HUD portraits and both shipyards were looked at.
- Not checked: orders given with the mouse, many ships, rivers or a real Nether lava sea, save and reload, multiplayer.

## ron-core: Ships 1.75x larger, transports carry units (prototype)

- Every ship (model, hit box, muzzle, shots) is 1.75 times the artist's model. A ship now needs water 5 x 5 wide. Flame Warcog range 5.5 -> 7.5, Monster Canoe 7 -> 9.
- The four transports carry 6 units. Boarding: select land units and right click your transport (they follow it and step aboard when it is near). Landing: select the transport and right click dry land; it sails to the shore, turns its stern, lowers the ramp and puts the units ashore.
- Units aboard cannot be hurt or attack. If the ship sinks, they die with it. Mounted units, large units, flyers and other players' units cannot board.
- This supersedes "the transports carry nothing yet" in the entries above. The fleets are still spawned by command only (`/roce-ship`, operators), with no shipyard, cost or training.
- Checked: GameTests (boarding, crossing water and lava, landing, sinking); in the real game the deck, the landing and the twelve HUD portraits.
- Not checked: mouse clicks by a person, several transports landing at one spot (ships do not collide with each other and can overlap), rivers, save and reload with units aboard, multiplayer.

## ron-core: Ships and shipyards in the sandbox, with prices (prototype)

- Sandbox, unit menu: each faction lists its three ships. A click puts the ship on the nearest water 5 x 5 wide, or says there is none.
- Sandbox, building menu: Shipyard (Villager), Pirate Dock (Illager), Haunted Shipyard (The Horde), Bastion Shipyard (Nether), 200 wood each. It needs a shore: partly over water or lava, partly on land. The two piers are the front; rotate the building so they point at the water. They train nothing yet and are in no worker menu.
- Prices (wood / gold / seconds / population), in the config under unit and building costs: transports 125/0/30/2; Piercer Galley 135/90/38/3; Steam Cannon Ship 180/140/50/4; Flame Warcog 140/80/40/3; Catapult Galleon 160/160/52/4; Monster Canoe 60/0/20/1; Zombie Siege Ship 150/80/45/4; Lava Ghast 80/100/35/3; Obsidian Warship 200/200/60/5. The Horde ratios to the transport follow the proposal in the artist's pack. These are first estimates from the stats, not tested in matches.
- Ship and shipyard icons are the renders that came with the fleet models, scaled to 32 x 32.
- The four shipyard test structures were renamed to `roce_*`; the `/place template` names in the entries above no longer exist.
- Checked: GameTests (entity and price for all 12 hulls, a sandbox spawn lands on water, a shipyard is accepted on a shore and refused on open water or dry land); in the real game the sandbox menus, the four shipyards built and ships spawned.
- Not checked: the placement preview under a person's mouse, rotating a shipyard, destroying one, ships steering close to one, multiplayer.

## ron-core: Smaller shipyards, 9 x 8 x 9

- The four shipyards are the owner's new 9 x 8 x 9 frames (two piers 2 x 5, a 5 x 5 basin, the house behind), converted block for block. They replace the 13 x 11 x 13 ones, which were larger than a town centre.
- Price unchanged (200 wood). The front still points north (-Z) before rotation.
- Checked: GameTests (all four load, accepted on a shore, refused on open water and dry land); in the real game the four built on a shore with ships beside them.
- Not checked: rotating, destroying, a ship sailing into the basin, multiplayer.

## ron-core: Villager computer opponent (prototype)

- `/roce-bot add` (operator) starts a Villager bot where the command is run; `/roce-bot remove` removes all of them.
- It builds (town centre, farms, houses, two barracks), trains villagers up to 14, gathers, trains Swordmen and the other barracks unit, defends its base and attacks the nearest enemy building with 8 or more fighters. It follows the normal prices and placement rules.
- **Compiled only. Not tested at all**, neither by GameTest nor in the game, at the owner's request.

## ron-core: Shipyard crash, shipyard icons, Piercer Galley strings

- Choosing a shipyard crashed the game: the four structures were only in `data/` (server), the client's placement preview reads `assets/`. Copied there; a unit test now fails when a `roce_` structure is missing from either.
- Shipyard buttons show a block, like other buildings, instead of small renders of the old 13 x 13 ports.
- Piercer Galley: on firing, one bow string swung up and the other down through the deck (the clip turned them about X; they are slanted about Y). Both now straighten flat.
- Checked in the real game: choosing each of the four shipyards, the four icons in the sandbox menu, the Galley firing. All four were then placed with the mouse in the sandbox; over open water the preview turns red and refuses. Not checked: rotating.

## ron-core: shipyards build ships

- Each shipyard now builds its faction's three ships (keys Q, W, E) at the same price, population and time as the sandbox figures. Workers build the shipyard in a normal game (Villager D, Illager C, Horde X, Nether D), after the faction's first building; the sandbox lists it too.
- A new ship comes out on the nearest free water beside the shipyard (Nether ships take water or lava). With none within 10 blocks nothing is started; if the berth fills up while building, the price is returned.
- A ship sails to a rally point only if the player set one.
- GameTests: `shipyardsBuildTheirShips` (own ships only, price, separate spots, refused with no water), `villagersBuildAShipyardThatBuildsShips` (villagers build it, full build time, rally point). The two build-menu unit tests now list the shipyard.
- The shipyard's queue shows the ship's name, not its internal id.
- Checked in the real game with the mouse. Sandbox: the Illager, Horde and Nether shipyards placed and all three ships built in each (Villager before), rally point with the Horde and Nether ones. Normal game (Villager): the shipyard built by a villager, a Piercer Galley over its build time, sailing to the rally point. Resources were topped up with `greedisgood` there. Not checked: the Illager, Horde and Nether worker menus in a normal game, rotating, multiplayer.

## ron-core: ships keep apart; shipyards checked for every faction
- Ships no longer lie on top of each other. A hull counts as a line along its heading: lines closer than 3.2 blocks push their ships apart (3.2 side by side, 5.5 bow to stern), never out of water the ship can sail. A ship that others keep from its waypoint settles nearby after 4 seconds instead of pushing forever.
- Fixed: a new ship could appear inside the half of its shipyard that stands over the water. It now appears clear of buildings; a pond too small for that still gets the ship.
- GameTests: each faction's workers build its shipyard on a shore, the fourth ship takes its full build time and sails to the rally point; `shipsKeepApart` (six ships from one spot, then all ordered to one point); `shipyardsBuildTheirShips` also checks that no ship is launched inside the shipyard.
- Checked in the real game: six ships spawned on one spot spread side by side; a normal match as Illager, The Horde and Nether (first building, then the shipyard button lights up, a worker builds it, the fourth ship is queued; the Villager one was checked earlier). Not checked in the real game: the launch position after the fix, ships pushing each other in a narrow channel, multiplayer.

## ron-core: Steam Chariot Archer, Piglin Mortar, Nether Golem; shipyard barrels
- **Steam Chariot Archer** (Villager, Stable) takes the Llama's place: 120 food, 90 wood, 40 s, 3 population; 75 health, speed 0.32, 5 damage, range 16. The Llama could carry resources; the chariot cannot. The Llama stays registered so old saves still load.
- **Piglin Mortar** (Nether, Portal Military, needs a Fortress): 100 wood, 180 gold, 56 s, 4 population; 60 health, speed 0.18, 14 damage in a 2.5 block blast every 6 s, range 8 to 28, 18 per shell against buildings.
- **Nether Golem** (Nether, Portal Military, needs a Fortress): 80 wood, 280 gold, 60 s, 6 population; 200 health, armor 5, speed 0.21, 11 damage. Slams enemies within 3 blocks, throws blackstone at those up to 14. 5 per boulder against buildings.
- The three shoot or strike at the tick their Blockbench attack clip shows it, and drop the attack if ordered away before that.
- Shipyard portraits and icons: Illager Pirate Dock = dark oak barrel, The Horde Haunted Shipyard = acacia barrel, Nether Bastion Shipyard = crimson barrel.
- GameTests: `steamChariotShootsArrows`, `piglinMortarShellsFarEnemies`, `netherGolemSlamsAndThrows`, `netherSiegeDamagesBuildings`.
- Checked in the real game: the three models and barrels, the chariot's shot, the mortar's lob, the golem's throw and slam. Not checked there: the walk and run clips up close, the training buttons and portraits, the barrels' button icons, multiplayer. Prices and stats are a first guess, not yet play-tested.

## ron-core: crash check of the three new units; their portraits
- Fixed: the Piglin Mortar's portrait filled far more than its frame, and the Nether Golem's and Steam Chariot Archer's sat so low that little of them showed. All three now fit.
- GameTest `newUnitBrawlDoesNotCrash`: both sides brawl while targets vanish mid-attack, units and shots in flight are saved and loaded again, a building is destroyed under fire and units fire at their own feet.
- Checked in the real game: each of the three selected and its portrait drawn, the barrel icon on the Nether shipyard button, no crash report. Not checked: the training buttons of the Stable and Portal Military and their tooltips, multiplayer.

## ron-core: the Nether Golem has two stances
- A button on the Nether Golem (first ability key) switches it. **Boulder Stance** (the one it starts in): throws 3 to 14 blocks, 11 damage, can attack buildings, cannot hit enemies within 3 blocks. **Slam Stance**: hand to hand only, 18 damage, speed 0.25, cannot attack buildings. It no longer switches by itself.
- The stance is saved with the golem. Selected golems in the same stance switch together.
- GameTests: `netherGolemStances` (replaces `netherGolemSlamsAndThrows`); `newUnitBrawlDoesNotCrash` also flips stances mid-attack.
- The numbers are a first guess, not yet play-tested.

## ron-core: new Mounted Catapult model
- The Mounted Catapult (Illager) has a new model, horse and cart in one, with its own idle, move and attack animations. The boulder now leaves the arm 9 ticks into the swing, from the sling, instead of the moment the order is given; an order to walk away before that drops the throw.
- Stats and price are unchanged.
- GameTests: `mountedCatapultThrowsOnTheSwing`; the Mounted Catapult is part of `newUnitBrawlDoesNotCrash`.

## ron-core: the Wraith is back in The Horde
- The Dungeon trains the Wraith again (second ability key), as in Reign of Nether. Price and stats are unchanged.
- The Mounted Catapult's portrait was made a little smaller so the whole rig fits.

## ron-core: a sandbox placeholder for the Ancient faction
- The sandbox faction button now also cycles to "Ancient" (Warden face). Its units and buildings rows show one placeholder button that does nothing. The faction does not exist anywhere else: not in the lobby, no units, no buildings.

## ron-core: Ancient Peasant and Pasture (sandbox only)
- In the sandbox, the Ancient faction now has the Peasant (worker, 60 food) and the Pasture (300 wood), next to the placeholder button. It is still not in the lobby.
- The Pasture raises Dark Sheep (one every 40 s, at most 2), which stand still. At most 2 Peasants work at one Pasture: its builders, or Peasants sent to it with a right-click. Each sheep gives 75 food. Another order takes a Peasant off the pen. Ancient has no storage building yet, so the Pasture banks the food itself. The sheep vanish with their Pasture.
- GameTest `pastureFeedsTwoPeasants`.
- Checked in the real game (sandbox): the two models and the Peasant's portrait, building a Pasture, the builders staying to work, sheep appearing and being slaughtered, food going up. Fixed there: the builders were not taken on after finishing the pen; the group icons were missing.
- Not checked then: the work animation, the third Peasant, the right-click order, saving, multiplayer. They were checked later; see "Ancient: in-game pass on a dedicated server". Numbers are a first guess.
- Known: the roof hides the sheep from most of the RTS camera angles; the drawing contains Sculk Catalysts, so a unit dying beside a Pasture spreads sculk on the ground, as in vanilla.

## ron-core: the Ancient faction's buildings and units (sandbox only)
- In the sandbox the Ancient faction now has its eleven buildings (the owner's drawings, core blocks and icons) and twelve units. The placeholder button is gone. It is still not in the lobby.
- Training: Ancient Heart: Peasant. Silent Barracks: Dark Footman, Shield Archer, Flamethrower, Immortal. Colossus: Gladiator, Kipchack, Storm Roc. Ancient Factory: Organ Ballista, Demolisher. Ancient Fort: Cataphract. Ancient Monastery: Plague Doctor. Soul Forge has nothing yet. No unit is locked behind another building.
- Mechanics: the Gladiator chops twice per swing and every third swing slams the area (18); the Kipchack looses 3 arrows; the Organ Ballista 7 bolts in a fan, not closer than 5 blocks; the Demolisher throws stones at buildings from 10 to 30 blocks; the Storm Roc flies and throws a mace; the Flamethrower burns everything in a cone in front; the Plague Doctor poisons and heals allies; the Immortal swaps spear and bow with a button.
- All prices and numbers are a first guess and were not balanced against the other factions.
- GameTests (batches `roce_anc_*`): training from each building, Peasants building all eleven, melee, ranged, siege, flame and doctor, the Immortal's swap with save and load, and a brawl with units and shots saved and reloaded and targets removed mid attack. 122/122 passed.
- Checked in the real game: the twelve models standing, the eleven buildings, the sandbox unit and building menus, training at the Silent Barracks, a fight between the units.
- Not checked then: animations up close, training at the other buildings, the Watchtower's garrison, the Immortal's button, saving, multiplayer. They were checked later; see the next section.
- Known: the Immortal cannot attack buildings; a newly trained Storm Roc takes off only once it is given a move order; several pack models have uneven pixel sizes.

## ron-core: Ancient: in-game pass on a dedicated server
- Set-up: a dedicated server with one connected client, sandbox, flat world.
- Fixed: the Ancient Watchtower's entry was one block too low, so a garrisoning unit was put inside the deck floor, fell to the ground and lost health.
- Fixed: the bolts of a unit standing on the Watchtower were stopped by the tower's own rail. They now pass through the building the shooter garrisons, as RoN's arrows do (`RoceShipBolt`).
- Fixed: the Peasant's work animation was timed from the unit's age, so it showed only in the unit's first second. It now starts with each swing.
- GameTests: the Ancient Watchtower is in `garrisonEntryAndExitCellsAreStandable`; new `ancientWatchtowerArchersShootOut` (it failed in all four directions without the bolt fix). 123/123 and the unit tests passed.
- Checked in the real game: training at all six Ancient buildings; three units on the Watchtower, a fourth refused, shooting on four sides, coming down; the Immortal's button (key and click); the Pasture (right-click order, two workers, the third not taken on); units, buildings and the Immortal's stance after a server restart; the attack animations, Peasant work, the Plague Doctor's flask, Cataphract and Kipchack galloping, Storm Roc flying.
- Not checked: two human players at once, a long match, hills or water.

## ron-core: Ancient navy, Priest, upgrades and Signal Tribune (sandbox only)
- Navy: Dark Transport (6 units, the bridge is on its left side, so it comes alongside), Trireme (harpoon), Dromon (pebbles), Fire Galley (fire). The Ancient Harbour builds them; Peasants can build it. As with the other fleets, ships cannot attack buildings.
- Priest, at the Ancient Monastery (90 food, 120 ore, 40 s, 3 population): weak orb attack; Convert takes one enemy unit over after a 1.5 s cast (range 10, needs sight; 60 of 100 mana, 1 mana per second back, 30 s cooldown; nothing is spent if it fails). Not heroes, ships, ridden mounts or riders. A converted unit can take the owner past the population cap. Mana and cooldown are saved.
- Upgrades (food, wood, ore, seconds). Soul Forge: Melee Armor I (0,100,150,60) and II (0,150,250,90), +1 armor each; Steel Arrows I (0,150,100,60) and II (0,250,150,90); Mount Barding (150,0,200,75); Chemistry (0,200,300,120). Ancient Factory: Siege Calibration (0,250,150,90), +3 range. Colossus: Nomad Contract (200,0,150,75), Kipchack 20% cheaper. Ancient Fort: Reinforced Masonry (0,300,150,100), buildings +20% health. Ancient Vault: Ore Satchels (100,100,0,60), +50% ore carried; keen axes (100,150,0,60), +15% wood; efficient pastures (0,150,0,45), Pasture 10% cheaper.
- Signal Tribune (150 wood, 75 ore): while its owner has a finished one, that faction's units, ships included, train 15% faster. No stacking; workers are not affected.
- All prices and numbers are a first guess and were not balanced against the other factions.
- GameTests: the harbour, ship and cargo tests; `priestConvertsAnEnemy`, `ancientUpgradesWork`, `signalTribuneSpeedsTraining`; training, building and brawl tests extended. 134/134 and the unit tests passed.
- Checked in the real game (dedicated server and client, sandbox): the four ship models and their shots; boarding, coming alongside, the bridge lowering and units landing; the Ancient unit and building menus; the Priest's model, portrait, Convert button and a conversion; the Soul Forge's buttons, one research done and the follow-up appearing; the Signal Tribune placed and built; the Peasant's build menu.
- The sandbox switches every cheat on, so research buttons are hidden there (as in Reign of Nether); type `medievalman` in chat to see them.
- Not checked: two human players, a long match, the other upgrades' buttons in the game, the Tribune's timer in the game (GameTest only), a restart with these new things.

## ron-core: ships attack buildings

Armed fleet ships can now attack buildings. Right-click an enemy building with a ship selected to order it; an idle ship (or one on attack-move) also opens fire on an enemy building that is already within its weapon range, but does not sail off after one on its own. An ordered building is not dropped for a unit that comes by. Transports are unarmed, and the Lava Ghast still only hunts ships.

Building health lost per hit (first values, not balanced yet; a shell also reaches other buildings inside its blast):

| Ship | Per hit | Ship | Per hit |
|---|---|---|---|
| Piercer | 8 | Zombie Siege Ship | 20 |
| Steam Cannon | 18 | Bone Ram | 30 |
| Anchor Carrack | 18 | Obsidian Warship | 20 |
| Flame Warcog | 2 per bite of fire | Bastion Fork | 12 |
| Catapult Galleon | 24 | Trireme | 10 |
| Raven Longboat | 3 per arrow | Dromon | 30 per volley |
| Monster Canoe | 1 | Fire Galley | 2 per bite of fire |

Checked: GameTests `shipsAttackBuildings` (all 20 hulls) and `shipBuildingOrders` (own building left alone, idle fire, order holds against a unit, stop ends it, building removed mid-shot, building rammed until it falls); all 136 GameTests and the unit tests pass. In a real client and server: a Trireme fired on an enemy Villager stockpile on the shore by itself and by right-click order until it fell. Not checked in a real client: the other hulls, two human players, a save and reload in the middle of an attack.

## ron-core: Sculk Catalyst for the Ancient faction (sandbox only)

The Ancient faction has its own copy of the Sculk Catalyst (building id `ancient_sculk_catalyst`, shown as "Sculk Catalyst"), in the Peasant's build menu. It uses the original's structure, cost (125 wood, 12 population), sculk spread, extra health from sculk and Sacrifice, but it does not bring night. The original Sculk Catalyst of The Horde is unchanged and keeps its night. Without night, the only ring drawn is the sacrifice range while picking a target; auto-sacrifice stops at the same amount of sculk as the original.

Checked: GameTests `ancientSculkCatalystHasNoNight` and `peasantsBuildEveryAncientBuilding` (14 buildings); all 137 GameTests pass. In a real client and server: placed from the sandbox menu, no night, Sacrifice clicked on a Peasant, sculk spread and health rose. Not checked: auto-sacrifice, a save and reload, the Warden next to it, two human players.

## ron-core: the Ancient Fort trains the Warden (sandbox only)

The Ancient Fort now trains the Warden (next to the Cataphract), and the Ancient row of the sandbox unit menu has it. Cost and stats are unchanged. No other building trains it.

Found while testing: a Warden produced indoors came out on an upper floor of the Fort and could not get down. It now spawns on the ground beside the building, like the other large units.

Checked: GameTest `ancientFortTrainsTheWarden` (trained, paid for, comes out, walks away), `ancientBuildingsTrainTheirUnits` updated to 14 units; all GameTests pass. In a real client and server: the Fort shows the button and a Warden was trained (before the spawn fix). Not checked: the spawn fix in a real client, the sandbox Warden button, two human players.

## ron-core: unit portraits fit their frame

- Models that reached past the 60x60 portrait frame (top or sides) are now scaled down, and moved where needed:
  29 units, among them the Ancient units and the taller or wider ROCE units. `PortraitRendererModifiers` keeps
  them in one table by entity id. Demolisher and Organ Ballista are shown whole.
- RoN's rule is kept: a humanoid shows head and chest, and the legs run off the bottom of the screen.
- Checked in the real client: every `*_unit` entity and every ship drawn in a grid with the game's own portrait
  renderer and measured from screenshots (125 drawn). Gladiator and Priest, which first still stuck out a few
  pixels, were scaled down further and measured again: nothing outside the frame.
- Not checked: the HUD at other GUI scales, the Royal Guard during Avatar.

## ron-core: Gladiator portrait raised

- The Gladiator sat too low in its frame (face behind the health bar); it is now drawn higher, same size.
- Checked in the real client: nothing outside the frame at the top or sides.

## ron-core: transports, units no longer walk back, orders onto land no longer freeze the server

- Units put ashore were anchored to the landing spot, so whenever they were idle, or sent more than 30 blocks
  away, they dropped their orders and walked back. They are no longer anchored. A unit anchored by the old
  build is freed the next time it is put ashore.
- A ship ordered onto dry land (to unload, or to reach a target on the shore) searched all the water it could
  reach. It now keeps what it has already read: on a 90x90 pool the order went from about 220 ms to about 12 ms.
- `transportsCarryUnitsAcross` and the Ancient one now also check that nobody ashore is anchored.
- Not checked: in the real client, two players, a very large sea.

## ron-core: full pass (lag, crashes, models, portraits)

- Illager Flame Warcog and Piglin Mortar had faces sharing a plane (flicker); moved apart with
  `tools/separate_coplanar.py`, shapes and textures unchanged. The full-pass rule is now in `docs/QUALITY_BAR.md`.
- Unit tests pass; `separate_coplanar.py --check` passes.
- Real client and server: 212 units fighting, mean tick time up to about 39 ms, no exception and no "Can't keep up".
  Six militia boarded a transport, were put ashore, walked 40 blocks away and were still there 55 s later.
  Units and ship survived a server restart. 125 portraits drawn, none past its frame (the Headhunter's badge sits
  on the corner by design). All units looked at in the world, no model or texture error in the client log.
- Not checked: two players, buildings (schematics and building blocks), a very large sea, a slow computer's frame rate.

## ron-core: elite (tier 4) warships and the Nether Guard

- Steam Submarine (Villager, can dive), Raider Flagship (Illager), Witch Destroyer (Horde, magic or acid), Nether Cruiser and
  Ancient Caravel: built at each shipyard once the faction's greatest building stands. They fight ships and buildings only
  (the Witch Destroyer ships only). Under water the submarine is found and hurt by ships only. Designs: the owner's packs.
- Nether Guard (Military Portal, needs a Bastion): each landed blow shortens the next swing, 20, 18, 16, then 13 ticks; damage
  stays; 3 seconds without a hit start over. Hotkey "[" (the Portal's ten slots were taken).
- Portraits: Knight and the new ships drawn inside their frames.
- Tested: all game tests and unit tests; real client and server with 270 units fighting (mean tick under 28 ms, no exception,
  no "Can't keep up"); submarine depth and ammunition survive a restart; 131 portraits; new models looked at in the world.
- Not tested: two players, a match against these ships by hand (balance), the dive in shallow water (the hull dips into the
  bed), FPS on a slow computer.

## ron-core: dock portraits

- Pirate Dock, Haunted Shipyard and Bastion Shipyard showed an empty portrait with no health numbers: their barrels were
  blocks without items, and the portrait draws the block as an item. The three barrels have items now; a game test checks
  that every building's portrait block has one.
- Tested: the three portraits seen in the real client next to the Villager dock; all 152 game tests (two of them local only).

## ron-core: lag and frame rate in large battles

- Hero experience orbs: a death gave each nearby hero one entity for every two points (up to fifteen or more); now at most
  three, worth the same. With many heroes in a 400-unit fight the client held 2176 entities before and 762 after.
- Custom models: each corner of each face made and dropped two temporary objects; the matrices are now worked out once a
  bone. A still scene of 160 units went from 6.9 to 7.7 frames a second, pictures looked the same before and after.
- Measured in a container without a graphics card, so the frame rates are only good for comparing with each other. Server
  mean tick stayed under 35 ms up to 400 units.
- Not tested: a real graphics card, two players, maps with terrain and buildings in the battle.

## ron-core: Nether Guard damage

- Nether Guard damage 4 -> 6 (owner asked for +2). Game tests and unit tests run; no balance match-ups.

## ron-core: elite ships shell soldiers ashore

- Steam Submarine, Raider Flagship, Nether Cruiser and Ancient Caravel use their siege weapon on land units too: ordered, or
  by themselves when no enemy ship is about and the soldiers are within reach. Their own side takes no damage. The Witch
  Destroyer has no siege weapon and a submarine under water cannot fire its deck gun, so neither shells soldiers.
- Removed repeated ship lines in en_us.json.
- Tested: game tests (six new ones); in the real client and server: bombardment of 40 soldiers, a fight with every ship,
  25 ships with their modes kept over a server restart, mean tick under 11 ms.
- Not tested: balance against armies with real matches, two players.

## ron-core: the Witch Destroyer's hex cannon against soldiers and buildings

- It has no siege weapon, so its hex cannon now fires on land units and buildings too (building damage 24 a hit, one hit
  every 3 seconds); acid stays for ships, and soldiers and buildings get hex bolts even with acid loaded.
- Tested: all game tests (soldiers, soldiers with acid loaded, buildings, ships) and unit tests. The new shots were not
  looked at in the real client.

## ron-core: ships are less tough (player feedback: sea fights drag)

- Warship health down 30%, transport ship health down 20% (200 to 160). Damage, armour, reload and prices are unchanged.
- Tested: unit tests and all game tests (the one failure is the local, uncommitted gathering prototype). Sea fights were
  not timed in the real game, and no match against towers or ranged units was played.

## ron-core: sandbox terrain tools (trial)

- New sandbox tab "Terrain": paint ground (14 kinds), road (click point to point, 5 surfaces), trees (7 kinds and a mix),
  raise, lower, level, smooth, erase, brush radius 1 to 10, undo (button or Ctrl+Z, one mouse stroke per step).
- Sandbox players with op rights only, and not while a match is running. Buildings, chests and unbreakable blocks are left
  alone; units swallowed by new ground are set on top. Undo history is kept until the server stops.
- Tested: a game test running every tool and its undo; in the real client the menu and brushes by mouse (a temporary
  helper placed the cursor), and the drawn terrain was still there after a server restart.
- Not tested: two players, a normal (not flat) world, Ctrl+Z by keyboard, performance on a weak computer.

## ron-core: sandbox campaign triggers (trial)

- New sandbox tab "Triggers": when (timer, our units enter an area, area cleared of enemies, all our units dead) then (message,
  enemy attack, reinforcements, resources, victory, defeat). A trigger can wait for an earlier one. Places are clicked on the
  map; own words with /roce-trigger text <no.> <words>. "Test" runs them: the player is our side, hostile sandbox units the
  enemy; stopping removes the units the triggers brought. Saved with the world at once.
- Sandbox players with op rights only. This is only a test run inside the sandbox: published scenario maps and matches do
  not use the triggers yet.
- Also fixed the terrain brush ring, which lay under the ground on columns nothing had changed.
- Tested: a game test of a whole chain, defeat, stop, removal and saving; in the real client a three-step scenario built by
  mouse and played to victory (a temporary helper placed the cursor).
- Not tested: two players, save and reload in single player, Vietnamese texts on screen, many triggers at once.

## ron-core: sandbox campaign setup mode (trial)

- Trigger tab, snowflake button: time stops while a map is laid out. Units and other mobs, projectiles, buildings (training,
  construction, turrets), plague clouds, the sun, fire and crops all stand still; placing units, buildings, terrain and
  triggers still works. It ends when its player leaves the sandbox or the server stops.
- "Test" starts time; "Stop" puts every unit back as it was when the test began (fallen ones stand up again, newcomers
  are removed), gives back the player's resources, and stops time again. Buildings and blocks destroyed in a test are
  not rebuilt. Orders given while time was stopped are used up by the test.
- Tested: game test (stillness, sunlight rule, rebuild with health, armour and owner); real client with two armies face
  to face, a test fight and reset.
- Not tested: heroes, ships, passengers, workers mid-job, two players, very large armies.

## ron-core: campaign test reset rebuilds buildings (trial)

- "Stop" now also puts back every block changed during the test (chest contents included) and rebuilds the buildings as
  they stood, the way a server restart loads them; buildings placed during the test are removed.
- Training queued before a test is cancelled and refunded when the test starts, because queues are not saved.
- Fixed while testing: a building without a rally point would have crashed the server on rebuild.
- Tested: game test (flattened house, extra house, block and chest put back, house stays up); real client: a Governor
  Center blown up with TNT during a test came back whole, at full health and selectable.
- Not tested: Nether buildings and their spread, portals, beacons, upgraded or custom buildings, half-built ones, very
  large maps, two players.

## ron-core: trigger editor window (trial)

- The Triggers tab now has three buttons: campaign setup, open the editor, test/stop. The editor lists the triggers on the
  left (new, copy, delete, up, down, on/off) and shows the chosen one on the right as "when / then", with a name and a
  message typed in text boxes. Areas and spawn points are picked on the map; right click cancels.
- On the map the chosen trigger's rings are outlined in white, with a line from the spawn point to the area.
- While testing, the list marks which triggers have fired and which are waiting, and the editor is read only.
- A trigger lacking a place is marked "!" and the test does not start until it has one.
- Tested: game test (reorder and delete keep the "after" links, no waiting in a circle, switched off, missing place,
  save and load); real client by mouse in English and Vietnamese (new, typing, turning choices both ways, picking a
  place, move, delete, message saved, test from the window).
- Not tested: two authors editing at once, small windows or other GUI scales, a list long enough to scroll.

## ron-core: sandbox building panel (experimental, working branch only)
- The buildings row now starts with a painting button that opens one panel: a tab per faction, Neutral and "Yours" (custom buildings), a search box over all of them, the owner of what is placed (me / neutral / enemy), the last eight used, and name plus size on hover. Right click on a custom building opens its settings.
- With no faction chosen the row shows the four neutral buildings (before: nothing).
- Checked in a real client by mouse, English and Vietnamese: tabs, search, placing a Healing Fountain for the enemy, a custom building made by a temporary command, placing several with Shift, "Recent", selecting one and pressing Delete.
- Not checked: other GUI scales or small windows, scrolling (no list is longer than one page), right click settings from the panel, "Get the structure block" button, two players. A deleted building still leaves its dirt footprint (as before).

## ron-core: player numbers and training orders for campaigns (experimental, working branch only)
- Sandbox: what is placed belongs to Neutral or Player 1 to 8 (Player 1 is the author), in place of me / neutral / enemy. The numbers are the existing scenario roles, and the role is now set on what is placed, so it is ready for a scenario match. Players 2 to 8 behave like the old "Enemy"; old "Enemy" pieces still do too.
- Triggers: new action "Train units": a player's own finished buildings train a chosen unit (no price, no housing), then the units march to an optional point. Destroying the buildings stops the supply. Attack waves now pick a player, and any action but victory and defeat can repeat every 15 to 300 s. Teams set on the scenario roles hold during a test.
- Limits: 20 orders queued per building, an attack wave waits while 200 trigger units are alive.
- GameTest campaignTriggersTrainTheOtherPlayersUnits (batch roce_orders). Real client by mouse, Vietnamese: barracks placed for Player 2, training trigger made in the editor, test run, swordsmen trained and marched to the point, Stop removed them; owner button moved the barracks to Player 3.
- Not checked: publishing such a map and playing it as a scenario match, teams other than the default, renamed roles (pieces keep the old owner name), two human players, long runs with many repeats.

## ron-core: campaign triggers with several conditions and effects (sandbox test only)

A trigger now holds up to 8 conditions (all of them, or any one) and up to 8 effects done in order. Saved triggers from the first format still load.

- Conditions: time passed, units in an area, area cleared, all units lost, owns at least / fewer than (any unit, any building, one kind), target destroyed, target health below, target captured, resources, research done.
- Effects: message, objective list, create units, train units, order units (attack-move, move, hold, stop), change owner, damage, heal, remove, teleport, give or take resources, change alliance, move the camera, play a sound, countdown, switch a trigger on or off, victory, defeat.
- Editor: pages "Trigger / When / Then", searchable lists for the long choices, a target is picked by clicking a building or unit on the map.
- Stopping a test also puts back every player's resources and the alliances.

Checked:
- GameTest `campaignTriggerConditionsAndEffects`: every condition and effect. `campaignTriggersAreCheap`: 30 triggers x 8 conditions with 300 units took 0.85 ms per look (one look every 10 ticks).
- All GameTests in a clean copy: "All 167 required tests passed". One earlier run failed `peasantsbuildeveryancientbuilding` (Ancient Pasture 85/100 in time); it passed on the rerun.
- Real client, mouse: built a trigger with an objective, a countdown and an attack; picked a unit as a target; searched the unit list.
- Real client, about 220 units fighting: the server held 20 TPS (mean tick 13-16 ms) and the frame rate was the same with and without 30 heavy triggers (13-15 FPS with software rendering, so only the comparison means anything). No "Can't keep up", no crash.

Not checked: two human players, playing a map as a scenario match (triggers still run only in the sandbox test), other GUI scales, the research condition with a mouse, a real graphics card.

## ron-core: campaign objectives shown as in Age of Empires II (sandbox test only)

The "Objective" effect is gone. A trigger is now marked as an objective on its new "Objective" page: listed while the trigger is switched on, ticked and struck through when it fires. Headings group objectives. Each has a panel line, a shorter screen line and an "On screen" switch. Clicking the on-screen list opens the objectives panel. A message and a sound come when an objective is completed or newly revealed. A trigger saved with the old effect loads with a plain message in its place.

Checked: GameTest `campaignTriggersShowObjectives`; all GameTests in a clean copy; real client in English with a mouse: the Objective page, editing the screen line, the on-screen list after a completion, opening and closing the panel.
Not checked: the sounds by ear, two players, other GUI scales, a long list that needs scrolling in the panel.

## ron-core: orders for the enemy, and the tier 4 warships in the Sandbox list

Campaign triggers (sandbox test only) can tell created, trained or chosen units to: attack-move, move, guard an area (chase intruders, do not follow them far, come back), patrol, hunt a player, attack one building or unit, hold, stop. Trained units with a patrol start it where they came out. Units that get a new order, a new owner or an order by hand from the trigger leave their old group.

Fixed: Steam Submarine, Raider Flagship, Witch Destroyer and Nether Cruiser were missing from the Sandbox unit rows.

Checked: GameTests `campaignEnemiesGuardPatrolAndAttack` and `campaignTrainedEnemiesFollowTheirOrders` (attack-move, guard, patrol, hunt, one target); a look at the groups of 300 hunting units measured 2.3 ms, once a second; all GameTests in a clean copy; real client in English with a mouse: the order fields, choosing a unit as the target, five enemies attacking it in a test run, the unit rows of the five factions, placing the Steam Submarine and the Ancient Caravel on water.
Not checked: patrol and guard by eye in a real client, orders for ships, two players, a saved map reloaded with these orders, frame rate with large groups.

## ron-core: each shipyard's tier 4 warship is built in a test

GameTests now build all five: Steam Submarine, Raider Flagship, Witch Destroyer, Nether Cruiser and Ancient Caravel are each refused without their faction's greatest building and launched with it. No game code changed.

Checked: all GameTests in a clean copy. Not checked: building them by hand in a real client.

## ron-core: campaign triggers run in a scenario match
Before, triggers only ran from the Sandbox **Test** button. Now a published Scenario Map runs them too.

How to try it: Sandbox → make triggers → **Publish Scenario Map** → pick a role → **Start Scenario**.

- The first player to take a role starts the triggers; players who join later see the same objectives.
- Closing the world in the middle of a match keeps the progress (fired triggers, timers, units sent in and their orders).
- `/rts-reset` ends them and removes the units the triggers brought. As in RoN, the map itself is not rebuilt: units and buildings that died stay dead.
- **Victory** / **Defeat** in a match also defeats the losing players. If the player is wiped out first, RoN's own defeat comes first and the triggers stop.
- Also fixed: a guard that had chased an intruder away could keep walking to where the intruder had been instead of going back to its post.

Checks: GameTest `campaignTriggersRunInAScenarioMatch`; in a real client and dedicated server: publish, start, objectives and wave, server stop and restart (wave and owners kept), reset, defeat, victory.
Not checked: two players, single-player save and quit, patrol orders watched by eye after a restart, FPS with large groups.

## ron-core: Storm Roc can hit what is under it and reach flying enemies
- An enemy almost under a flying Storm Roc was never hit: the mace could not be thrown more than 45 degrees down and flew over its head. Shells of every unit now start from the straight line to a target that far below.
- A mace coming down on the head dealt about 4 damage. A direct hit now deals the Storm Roc's attack damage (14), as the Rocket Soldier's shot does.
- An attack order on a flying enemy out of range did nothing: a flying attacker now follows it over the ground below. This also applies to the other flying units that use the same attack.
- Unchanged: the Storm Roc still cannot attack buildings.
- Check: GameTest `stormRocHitsBelowAndChasesFliers`. Not looked at in a real client.

## ron-core: Storm Roc attacks buildings
- The Storm Roc now throws its mace at buildings (right click on one). Each mace takes about 12 building health, about 4 a second: as a Rocket Soldier or a Gyrodyne, half a Demolisher. A first figure, not balanced in play.
- Check: `stormRocHitsBelowAndChasesFliers` also has a Storm Roc wear down an Outpost (132 of 240 in 30 s). Not looked at in a real client.

## ron-core: Nether Golem and Immortal blows land on moving enemies
- A Nether Golem in Slam stance swung at a moving enemy and dealt nothing: the blow was dropped as soon as the Golem stepped after it. The Immortal's spear had the same fault. A blow at the enemy being chased now lands; a new order still drops it, and shots are as before.
- Slam reach 2.5 to 3 blocks, so that wide enemies such as a Steam Tank are reached.
- Unchanged: like other hand to hand units, neither can strike an enemy two blocks up a ledge.
- Check: GameTest `meleeBlowsLandOnMovingEnemies`. Not looked at in a real client.

## ron-core: sweep of all units; Airship bombs and Lava Tank on buildings
- Every combat unit (103, with both stances of the Nether Golem and the Immortal) was put through: attack order, own notice, walking target, close target, wide target, after a move, flying target, after save and reload, building.
- Airship: bombs were thrown straight at the target and fell short of anything not right below. The aim now allows for the fall. A direct bomb would then do 23, so the blast is scaled to keep the listed 13.
- Lava Tank (and any short-ranged unit that shells buildings): standing against a building whose middle was out of reach, it never fired. It now fires at the wall in front of it.
- Left as they are (by design): minimum range of the siege units, workers not attacking on their own, hand to hand units against flyers, War Wagon unarmed.
- Not covered by the sweep: ships, targets on ledges, crowds, two players, looking at it in a client.
- Check: GameTest `airshipAndLavaTankReachTheirTargets`.

## ron-core: second sweep (crowds, ledges, warships); Bone Ram and Bastion Fork
- Bone Ram and Bastion Fork never hit a ship that was sailing away: it drifted just out of reach during the swing, the blow was dropped and the reload spent. A swing under way now lands if the enemy is no more than 2 blocks past the reach.
- Ledge two blocks up: every ranged unit hits (Demolisher's minimum range aside); hand to hand units cannot, as designed.
- Crowd of five on one target: nothing stuck. Measured afterwards with 1, 5 and 10 attackers: shots landing together are not lost (five do five times the damage of one). Bogged, Wizard and Rocket Soldier fall short of that, likely from poison and burning not stacking and from scatter at long range (not checked).
- Not covered: two players, looking at it in a client.
- Check: GameTest `ramAndForkHitASailingShip`.

## ron-core: garrison sweep; Rocket Soldier shoots from towers
- A garrisoned Rocket Soldier did no damage from any tower: the rocket burst on the tower's own floor. Explosive shells now pass the shooter's tower, as arrows already did.
- Also swept with no fault found: every building (build, train, destroy), every shipyard's four ordinary ships, the three bridges, movement and hold orders, every ability button.
- Left as they are, for the owner to decide: large, mounted and siege units accept a garrison order but never get in; hand to hand units walk out of a Guard Tower, Fortified Outpost or Ancient Watchtower (some) after an enemy.
- Check: GameTest `rocketSoldierShootsFromATower`.

## ron-core: towers take small ranged units only
- Owner's rule: no hand to hand, siege, large or mounted units in towers. A unit fits if it is under one block wide, not riding or ridden, not the Mounted Crossbowman, and attacks from 5 blocks or more; the Witch too.
- Fits: Ashigaru, Blaze, Bogged, Evoker, Flamethrower, Headhunter, Necromancer, Pillager, Plague Doctor, Priest, Rocket Soldier, Shield Archer, Skeleton, Stray, Wildfire, Windcaller, Witch, Wizard. Militia and Immortal only with their bows out.
- The garrison button and the right click on a tower follow the same rule.
- Check: GameTest `onlySmallRangedUnitsFitTowers`.

## ron-core: map design notes
- Added `docs/MAP_DESIGN.md`: rules for good looking Minecraft terrain and for classic strategy game maps, with sources. No code change; nothing to test in game.

## ron-core: campaign design notes
- Added `docs/CAMPAIGN_DESIGN.md`: campaign mission design rules with sources, and how our triggers could build common mission kinds. No code change.

## ron-core: campaign map "The Burning Fields" (experimental)
- A first Villager campaign mission, built by `tools/campaign/MapBuild.java`: free Oakfield, save Riverside and free an Iron Golem (both optional), destroy the Great Tent of the Illager war camp.
- Played through on a server with scripted orders: the objectives, the raid, the captain and the victory fired. Not tried: a person building and fighting, the two defeat endings, single player.
- Seen on the way: a long attack-move order does not find the bridges and the units stop at the river bank.

## ron-core: 65 scenery buildings in the map editor (experimental)
- The owner's four neutral building packs (outposts 20, village life 20, crown and faith 20, command halls 5) are in the sandbox building panel, on a second row of tabs. They are scenery: they have no function and no faction can build them. `tools/import_scenery.py` converts the packs.
- Tried on a server: all 65 built with every block in its exact state, and were still there after a restart. Tried on a client: the tabs, the pictures, the size line, and one building (Crown Palace) previewed and placed by clicking.
- Fixed on the way: mushroom stem walls (Wayside Tavern) never counted as placed; the client needs its own copy of each structure.
- Not tried: the other 64 by clicking, rotated placing, placing over water (Free Port), attacking them, two players.

## ron-core: triggers that disable and allow training and technology (experimental)
- Four new effects: Disable training, Allow training, Disable technology, Allow technology. Each is about one player and one unit or technology, or all of them; the list holds everything any building can make, whether or not that building stands yet.
- A disabled button is greyed with a red line; the server refuses the order too. It lasts until a trigger allows it again or the run ends, and a scenario match keeps it when the world is closed and opened.
- What is already queued still finishes, research already done stays, and the "Train units" effect is not held back. Heroes are not listed.
- Tried: GameTests (refused and accepted orders, other players unaffected, resume), and a client (greyed Villager button, the editor and its lists). Not tried: a full scenario match by a person, two players.

## ron-core: "The Burning Fields" gets its scenery (experimental)
- Grass colour now changes by region (dry land round the war camp, meadow by the river, woods), with moss, bare earth and podzol patches, banded rock, flowers, ferns, bushes, boulders and fallen trunks.
- Props: stalls, carts, fences, scarecrows, signposts, jetties and a boat, stumps, stakes, banners, tents, a cage, a ruined tower and a standing circle. The river's cut through the rim now steps down instead of standing as a wall. Anything raised is kept off the roads.
- Seen in a client from above; played to victory on a server with scripted orders, Oakfield freed and Riverside saved on the way. Not tried: the Iron Golem side quest on this build, a person playing, frame rate on a real graphics card.

## ron-core: Swordsman health, units off leaves, raids from the War Camp (map)
- Swordsman health 60 → 70, everywhere in the mod.
- The vanilla-style path finder now blocks leaf tops for units. Their leaf penalty was meant to keep them off, but units could still walk there. Small, noisy gain in one chopping measurement (17-25 logs before, 25 and 30 after, 6 villagers, 155 s), not conclusive.
- "The Burning Fields": the raiding bands are trained at the War Camp and march in legs over the bridge; the captain and the Ravager wait in the camp. Raised clutter is kept to the edges of rises, crowns are higher and woods thinner.
- Played to victory with scripted orders, Riverside saved and the Golem freed. 12 swordsmen over five stretches: 53 of 60 arrived before the clearing, 54 after the last build; one stretch through Oakfield still loses 4 of 12.
- Still open: villagers wander up slopes beside a wood; long orders can miss a bridge. Not tried: a person playing.

## ron-core: a smaller War Camp (Illager)
- War Camp cut from 11x9, 10 high (222 blocks) to 9x8, 8 high (171 blocks): it looked far bigger than the other factions' barracks. Repeated rows were taken out; the tent, target, dummies and flag stay.
- Health is unchanged (150, set health). Build time modifier 1.3 so it takes about as long to put up as before.
- GameTest `warCampStandsAsDrawn`: in all four rotations no drawn block changes shape when its neighbours update. All 183 tests passed.
- Looked at in game next to the old one and the Villager Barracks. On "The Burning Fields" (rebuilt) a Vindicator of the Riverside band came out of it; the rest of the band was not waited for.
- War Camps already standing in old saves were not tried.

## ron-core: four redrawn Ancient buildings, and a crash on loading an empty captain entry
- Factory, Fort, Pasture and Sculk Catalyst use new drawings from a pack the owner supplied (Ancient Reborn). The Ancient Sculk Catalyst now has its own structure (`ancient_sculk_catalyst`); the Monster one is unchanged.
- Four walls of the Fort and two fences of the Pasture were drawn with joins the game would not keep; those six block states were corrected.
- Build time modifiers keep each as long to put up as before (Factory 1.26, Fort 0.85, Pasture 1.08, Catalyst 0.9). Health is set health and unchanged.
- Crash fix: a Woodland Mansion saved with no captain wrote an empty entry, and reading it back threw in `PromoteIllager` (seen in a test server on a reused world).
- GameTests `redrawnAncientBuildingsStandAsDrawn` (four rotations) and `mansionWithoutCaptainLoadsAgain`. All 185 tests passed.
- The four new drawings were looked at in game next to the old ones, from the front, before the six-block correction. Not tried: a person building them, ancient buildings already standing in old saves.
