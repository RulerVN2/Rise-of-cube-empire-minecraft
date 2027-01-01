# Map design notes

Rules collected on 2027-01-01 for building maps for this mod. The pages themselves could not be opened from the build environment, so the sourced points come from web search summaries, mostly of community guides. Treat them as rules of thumb, not standards.

## 1. Making Minecraft terrain look good
- Block out the large landforms first, then high, middle and low areas, detail last. [1]
- No long straight lines in natural features: at most about seven blocks in a row. [2]
- Change height in steps with gentle bends, not one sheer wall or diagonal stair lines. [1][3]
- Break up clean grass: coarse dirt, paths and plants, most of all along river banks; swap some plain stone and gravel for dirt or granite there. [2]
- Palette: a few related blocks (about 3 to 5), ordered light to dark. A skipped shade looks blotchy. Shade matters more than hue. [4]
- Lay gradients last; they do not save a bad shape. [4]
- Leave empty space. Not every surface needs detail. [5]
- Give a few landmarks a clear silhouette readable from far away; keep their surroundings calmer. [1]
- Check the map from three distances: skyline, slopes and block mix, ground-level sight lines. [1]

## 2. Warcraft III melee maps
- Every start has a gold mine and trees close by; the mine far enough for the town hall to fit, and one mine only. [6][7]
- The mine values quoted by map makers are about 7,500 to 15,000. [7]
- An early, easily reached expansion with a medium guard. [8]
- Neutral camps get stronger toward contested ground: easy near the start, the best rewards farthest out. Green, orange and red tell the player how hard. [6][9]
- Mix unit types in a camp so one counter does not clear it. [8]
- Keep camps off the main roads: a fight should be chosen, not stumbled into. [8]
- Put expansions and shops at junctions. [10]
- Do not leave a starting base open on all sides; trees and narrow ways protect it. [8]
- Team maps: allies equally far from each other on both sides. [11]

## 3. StarCraft and other classics
- Ground distance between bases matters, not the straight line; a long ground route with a short air route creates choices. [12]
- Main base on high ground with a narrow way out toward the first expansion. [13]
- High ground favours the defender (the attacker needs vision). [14]
- Later expansions are farther and harder to hold. [12]
- Choke points create the fights; their width and ramps set how strong they are. [15]
- Mirror or rotate the layout for fairness; disguise it with different decoration. [15]
- Too few attack routes leads to a stalemate. [16]

## 4. Age of Empires II scenarios
- Set elevation before placing forests; natural hills mix several heights. [17]
- Forests in moderate patches split by other ground; mix tree and ground types to match the region. [17][18]
- Cliffs on flat ground only, or units get stuck in the gaps. [19]
- Small life (birds, props) adds atmosphere. [18]

## 5. Applying this to our mod (our own inference, not from sources; not yet tested)
- Walkable slopes rise one block at a time. Every sheer face is a wall: use it on purpose.
- The Steam Tank is 2.4 blocks wide and the War Wagon 2. A narrow pass should be at least 5 wide, a main road 9 or more.
- Ships need a water route at least 9 wide and room for a shipyard on a straight shore.
- Bridges are natural choke points; give a river two or three crossings, not one.
- Detail must not block paths: no fences, trapdoors or single raised blocks on routes, and keep building ground flat.
- Trees, crops and gold are resources here, so decoration made of them changes the economy.
- Order of work: layout on paper (bases, mines, routes), grey terrain, walk it with big units, then dress it.

## Sources
1. https://minecraftside.com/blog/how-to-build-realistic-terrain-in-minecraft/
2. https://www.minecraft.net/en-us/article/tutorial--tips-for-landscaping-and-terraforming
3. https://docs.google.com/document/d/1v2zdF124_DI8IA6MoD2FFgMUQ79h0XGg9FnvClbfSJ4/export?format=pdf
4. https://westeroscraft.com/docs/building/fundamentals/gradients
5. https://teletype.in/@minecraftarticles/improve-your-builds
6. http://classic.battle.net/mod/dev/melee.shtml
7. https://www.hiveworkshop.com/threads/how-to-create-melee-maps.187652/
8. https://www.hiveworkshop.com/threads/competitive-melee-map.252987/
9. https://classic.battle.net/war3/basics/creeping.shtml
10. https://hobbies.thombedford.com/211
11. http://www.jamesjenista.com/war3meleeCompare.php
12. https://tl.net/forum/sc2-maps/191556-proportions
13. https://wiki.hiveworkshop.com/index.php/Making_Melee_Maps
14. https://news.blizzard.com/en-us/starcraft2/4546768/game-guide-map-elements
15. https://github.com/Marchusky/RTS-Balancig/blob/master/docs/README.md
16. https://gamedev.net/forums/topic/407284-choke-points-on-rts-map/
17. https://forums.ageofempires.com/t/guide-how-to-create-a-realistic-map/85248
18. https://aoe.heavengames.com/siegeworkshop/tdadesignarticle/
19. https://aoe.heavengames.com/siegeworkshop/usingtheeditor/
