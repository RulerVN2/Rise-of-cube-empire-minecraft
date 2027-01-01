# Campaign map design notes

Collected on 2027-01-01 from web search summaries (the pages could not be opened from the build environment), mostly commentary and community guides rather than statements from the games' designers. Rules of thumb, not standards. Terrain rules are in `MAP_DESIGN.md`.

## What the sources say
- Decide first how a mission should feel to play, then steer the player there. [1]
- Teach gradually: start with the small units and unlock the bigger ones mission by mission. StarCraft II builds missions around a new unit. [2][3]
- A new mechanic can first appear in a hard spot, with the counter introduced later. [4]
- Not every mission should be "build a base and destroy the enemy": mix in hero or small squad sections with no building, and let them lead into base play. [2][3][5]
- Write the objective and the win condition on screen. Players get stuck when they have to guess what fires the ending. [6]
- Attack waves work as set pieces; waves that are too weak ruin the pacing. Offer a harder setting. [6][7]
- Playtest the ending: a mission that does not end after its objectives is a common bug. [7]
- Side content should be skippable without punishing a slow player. [8]
- Vary the ground; flat ground is dull, too much noise looks bumpy. [9]
- Guide with soft cues (worn paths, fences, lines of torches, a landmark in each area) more than with signs. [10][11]
- Light tells the mood: torches welcome, darkness threatens. [12]

## For our trigger system (our own inference, not yet tested)
Conditions available: timer, units in area, area cleared, all lost, own at least or fewer, destroyed, health below, captured, resource, researched. Effects include messages, spawning and training, orders, camera, sound, countdown, switching triggers, victory and defeat.

| Mission kind | Built from |
|---|---|
| Hold out until relief | countdown, timed waves, reinforcements, victory on timer |
| Small squad, no base | spawn squad, units in area opens the next step, defeat on all lost |
| Escort | unit in area wins, that unit destroyed loses |
| Capture points | captured, then reinforce or enable the next trigger |
| Race for a target | destroyed or captured before a countdown ends |
| Defend two places | health below warns, destroyed loses |

Missing as far as the trigger files show: difficulty levels.

A mission should have: one main objective and at most two side ones; a quiet opening; a first small fight on the way; a rising set of enemy waves; a final push; and an ending that has been played through both ways.

## Sources
1. https://www.illiteracyhasdownsides.com/p/pacing-problems-in-rts-campaigns
2. https://chamomilehasa.blog/2023/11/20/rts-tutorial-campaigns-are-in-reverse/
3. https://en.wikipedia.org/wiki/StarCraft_II:_Wings_of_Liberty
4. https://gamedesignskills.com/game-design/real-time-strategy/
5. https://www.pcgamer.com/playing-an-updated-widescreen-warcraft-3-in-2018-is-surreal/
6. https://steamcommunity.com/app/813780/discussions/0/1743391865796710156
7. https://steamcommunity.com/sharedfiles/filedetails/comments/138398217
8. https://hiveworkshop.com/threads/warcraft-3-re-reforged-prologue-campaign.323114
9. https://world-editor-tutorials.thehelper.net/cinconan.php
10. https://github.com/ndragun92/gamedev-craft/blob/main/skills/gamedev-craft-level-design/SKILL.md
11. https://minecraft.how/blog/post/make-adventure-map-minecraft
12. https://www.minecraftforum.net/forums/mapping-and-modding-java-edition/maps/maps-discussion/1559153-tutorial-the-complete-guide-to-making-and
