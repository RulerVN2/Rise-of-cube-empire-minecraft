# Gemini prompts for the navy: for later

See the design in `docs/NAVAL_DESIGN.md`. Two kinds: (A) model reference pictures for building ship models (pixel art, side view, magenta background), (B) icons (illustrations, not pixel art). Once the pictures arrive: cut the cells and remove the magenta and the Gemini star.

## A. Model reference pictures
Common block (paste at the start of every prompt):
(Note: in game the sails take the player colour and are plain; the reference picture is only for the hull shape.)
Pixel art ship concept sheet for a Minecraft mod, flat solid pure magenta background (#FF00FF), no water, no waves, no sea, no shadows, no text, no watermark, no grid lines. Each ship is drawn in a clean SIDE VIEW (profile), bow pointing to the RIGHT, centered in its own cell, all ships in one sheet drawn at the same scale (bigger ships larger). Crisp pixel art, hard 1px near-black outline, about 12 colors per ship, top-left lighting, no anti-aliasing. Medieval wooden ships, sails and flags in neutral white and cream with a small red banner so they can be tinted later.

1) Fishing and transport ships (2 cells, each 256x192, total 512x192):
Cell 1 "Fishing Ship": a small open wooden fishing boat with a short mast and a small square sail, a fishing net piled in the middle, a basket of fish, two oars, plain and humble.
Cell 2 "Transport Ship": a broad, deep, round-bellied wooden cargo ship with a single mast and a wide square sail, an open hold with crates and barrels on deck, a high stern, sturdy and slow looking.

2) Galley line (3 cells, total 768x192): archer-ship family: oars, archers on deck.
Cell 1 "Galley": a slim low wooden galley with one bank of oars on each side, a single small square sail, a small raised platform at the bow with an archer, a simple pointed prow.
Cell 2 "War Galley": a longer galley with two banks of oars, a larger mast and sail, shields hung along the rail, two archer platforms (bow and stern), an iron-reinforced prow.
Cell 3 "Galleon": a large ship with two masts, a tall stern castle, a second deck with many archers behind wooden rails with shields, a carved figurehead, a big banner at the stern, richer than the War Galley.

3) Fire line (3 cells, total 768x192): fire-ship family: bronze fire siphons that spout flames at the bow.
Cell 1 "Fire Galley": a small low galley with a bronze brazier and a short flame tube on the bow, oars on both sides, a single small sail, soot-stained wood.
Cell 2 "Fire Ship": a larger galley with a long bronze siphon at the bow with flames shooting forward, barrels of oil on deck, a dark-red sail with scorch marks.
Cell 3 "Fast Fire Ship": a sleek, narrow fast ship with twin bronze siphons at the bow spouting flames, a streamlined hull, a dark sail, glowing coals and embers.

4) Hulk line (3 cells, total 768x192): boarding-ship family: round, sturdy hulls, grappling hooks and ropes.
Cell 1 "Hulk": a broad round-hulled cog with one mast and a square sail, grappling hooks and coiled ropes along the side rail, a high stern, plain planks.
Cell 2 "War Hulk": the same cog reinforced with iron plates along the hull, spiked boarding hooks on long ropes, a raised bow castle with shields, a bigger sail.
Cell 3 "Carrack": a large three-masted carrack with a tall stern and bow castles, iron-banded hull, many grappling lines and boarding platforms, a heavy figurehead and a big banner, the most imposing of the three.

5) Siege ships (2 cells, total 512x192): two siege ships built on a wide, stable galleon hull with a flat main deck.
Cell 1 "Catapult Galleon": a wide galleon with a large wooden catapult (mounted_catapult-style, throwing arm raised) mounted on the open deck, stacks of round stones, reinforced rails, two masts.
Cell 2 "Cannon Galleon": a wide galleon with three black bronze cannons on the side and one on the bow, gunports open in the hull, barrels of gunpowder and cannonballs stacked on deck, two masts.

6) Longships (2 cells, total 512x192): Viking longships: long, low, clinker-built hulls with a high curved prow.
Cell 1 "Longship": a slim clinker-built longship with a carved dragon head on the bow, a row of round shields along the rail, oars through ports, a single large square striped sail (red and cream), a simple stern post.
Cell 2 "Elite Longship": the elite version: a larger longship with a gilded dragon head and gold trim, painted round shields in red and gold along the rail, a richer striped sail with Norse knotwork, a banner on the mast, clearly more imposing than Cell 1 and in the same silhouette family.

## B. Icons (illustration, not pixel art; 1 picture per ship)
Common block:
Square portrait icon, 512x512 px, in the style of the official Age of Empires II: Definitive Edition unit portraits: a detailed hand-painted digital illustration (NOT pixel art). A medieval wooden ship seen at a 3/4 angle from the front-left, sailing on a dark choppy sea with a little foam, dramatic cold-blue sky with warm-orange rim lighting from the top-left, painterly texture. No frame, no text, no watermark, no logo.

Per-ship description line (paste after the common block):
- Fishing Ship: a small fishing boat with a net, a basket of fish, a fisherman hauling the net.
- Galley: a slim galley with one bank of oars and an archer at the bow platform.
- War Galley: a longer galley with two banks of oars, shields along the rail, archers at bow and stern.
- Galleon: a large two-masted ship with a tall stern castle and many archers behind shielded rails.
- Fire Galley: a small galley with a bronze brazier and a flame tube at the bow, soot-stained.
- Fire Ship: a larger ship with a long bronze siphon at the bow spouting flames, barrels of oil on deck, smoke and embers.
- Fast Fire Ship: a sleek narrow ship with twin bronze siphons spouting flames, a streamlined hull, glowing embers.
- Hulk: a broad round-hulled cog with grappling hooks and coiled ropes, sailors ready to board.
- War Hulk: an iron-reinforced cog with spiked boarding hooks on long ropes and a bow castle with shields.
- Carrack: a large three-masted carrack with tall castles, iron bands, many grappling lines.
- Catapult Galleon: a wide galleon with a large catapult mid-throw, a rock flying through the air.
- Cannon Galleon: a wide galleon firing its cannons, white smoke and flashes from the gunports.
- Transport Ship: a broad cargo ship with soldiers and crates on deck.
- Longship: a Viking longship with a carved dragon head, round shields along the rail, a red-and-cream striped sail.
- Elite Longship: a larger Viking longship with a gilded dragon head, painted red-and-gold shields, a knotwork sail; more imposing than the Longship.

## C. Icons by ship group (illustration, one picture = one group, magenta background for cutting) - v415
For ships already in the mod: Fishing Ship; Galley line (Galley, War Galley, Galleon); Fire line (Fire Galley, Fire Ship, Fast Fire Ship); Hulk line (Hulk, War Hulk, Carrack). Each picture shows the ships of one group side by side, same angle, same scale, so the three tiers read as one family. PLAIN one-colour sails (red), no stripes or pattern, because in game sails take the player colour.

Common block (paste at the start of every prompt):
Hand-painted digital illustration icons in the style of the official Age of Empires II: Definitive Edition unit portraits (NOT pixel art, painterly texture). Each icon is a medieval wooden ship seen at a 3/4 angle from the front-left, bow pointing to the left, filling its own square cell. Flat solid pure magenta background (#FF00FF) behind every ship, NO sea, NO sky, NO waves, NO foam, NO shadows on the background, so the ship can be cut out cleanly. Warm-orange rim lighting from the top-left, cool blue fill. Every sail is a single plain muted-red color with no stripes, no emblems, no patterns, and a small plain red pennant on the mast. No frame, no text, no watermark, no logo, no grid lines. All ships in one sheet drawn at the same scale and the same camera angle; the higher tier is clearly larger and richer but keeps the same silhouette family as the lower tier.

1) Fishing Ship (1 cell, 512x512):
One cell. "Fishing Ship": a small, humble open wooden fishing boat with a short mast and a small square plain red sail, a net hanging over the side, a wicker basket of fish in the middle, a fisherman hauling the net, two oars. Clearly the smallest and plainest ship, no weapons.

2) Galley line (3 cells, total 768x192): archer-ship family: oars, archers on deck.
Cell 1 "Galley": a slim low wooden galley with one bank of oars on each side, one small square plain red sail, a small raised platform at the bow with one archer, a simple pointed prow.
Cell 2 "War Galley": the same galley but longer, two banks of oars, a larger sail, round shields hung along the rail, two archer platforms (bow and stern), an iron-reinforced prow.
Cell 3 "Galleon": a large two-masted ship with a tall stern castle, a second deck with many archers behind shielded wooden rails, a carved figurehead, plain red sails, the richest of the three.

3) Fire line (3 cells, total 768x192): fire-ship family: bronze fire siphons that spout flames at the bow.
Cell 1 "Fire Galley": a small low galley with a bronze brazier and a short flame tube at the bow with a small flame, oars on both sides, soot-stained planks, one small plain red sail.
Cell 2 "Fire Ship": a larger galley with a long bronze siphon at the bow spouting a stream of fire forward, barrels of oil on deck, scorch marks on the wood and on the plain red sail, smoke and embers.
Cell 3 "Fast Fire Ship": a sleek, narrow, fast ship with twin bronze siphons at the bow both spouting flames, a streamlined hull, glowing coals, a plain dark-red sail, the most dangerous looking of the three.

4) Hulk line (3 cells, total 768x192): boarding-ship family: round, sturdy hulls, grappling hooks and ropes.
Cell 1 "Hulk": a broad round-hulled cog with one mast and a plain red square sail, grappling hooks and coiled ropes along the side rail, a high stern, plain planks, sailors ready to board.
Cell 2 "War Hulk": the same cog reinforced with iron plates along the hull, spiked boarding hooks on long ropes, a raised bow castle with shields, a bigger sail.
Cell 3 "Carrack": a large three-masted carrack with tall stern and bow castles, an iron-banded hull, many grappling lines and boarding platforms, a heavy carved figurehead, plain red sails, the most imposing of the three.

Once the pictures arrive: cut the cells, remove the magenta and the Gemini star, shrink to 32x32 (see `tools/gen_naval_art.py`: the temporary icons are in `textures/gui/unit/<id>.png`, file names matching the ship ids, such as galley.png, war_galley.png, galleon.png, fire_galley.png, fire_ship.png, fast_fire_ship.png, hulk.png, war_hulk.png, carrack.png, fishing_ship.png). Send the pictures and they will be cut and put into the mod.
