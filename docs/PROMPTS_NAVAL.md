# Prompt Gemini cho hải quân — để dành

Xem thiết kế ở `docs/NAVAL_DESIGN.md`. Hai loại: (A) ảnh tham chiếu mô hình để dựng model tàu (pixel art, nhìn ngang, nền magenta), (B) icon (tranh minh họa, không pixel). Sau khi có ảnh: cắt ô, xóa magenta và dấu sao Gemini.

## A. Ảnh tham chiếu mô hình
Khối chung (dán đầu mỗi prompt):
(Ghi chú: trong game lá buồm sẽ đổi theo màu người chơi, buồm trơn không họa tiết; ảnh tham chiếu chỉ để lấy hình dáng thân tàu.)
Pixel art ship concept sheet for a Minecraft mod, flat solid pure magenta background (#FF00FF), no water, no waves, no sea, no shadows, no text, no watermark, no grid lines. Each ship is drawn in a clean SIDE VIEW (profile), bow pointing to the RIGHT, centered in its own cell, all ships in one sheet drawn at the same scale (bigger ships larger). Crisp pixel art, hard 1px near-black outline, about 12 colors per ship, top-left lighting, no anti-aliasing. Medieval wooden ships, sails and flags in neutral white and cream with a small red banner so they can be tinted later.

1) Tàu cá và vận tải (2 ô, mỗi ô 256x192, tổng 512x192):
Cell 1 "Fishing Ship": a small open wooden fishing boat with a short mast and a small square sail, a fishing net piled in the middle, a basket of fish, two oars, plain and humble.
Cell 2 "Transport Ship": a broad, deep, round-bellied wooden cargo ship with a single mast and a wide square sail, an open hold with crates and barrels on deck, a high stern, sturdy and slow looking.

2) Dòng Galley (3 ô, tổng 768x192): archer-ship family: oars, archers on deck.
Cell 1 "Galley": a slim low wooden galley with one bank of oars on each side, a single small square sail, a small raised platform at the bow with an archer, a simple pointed prow.
Cell 2 "War Galley": a longer galley with two banks of oars, a larger mast and sail, shields hung along the rail, two archer platforms (bow and stern), an iron-reinforced prow.
Cell 3 "Galleon": a large ship with two masts, a tall stern castle, a second deck with many archers behind wooden rails with shields, a carved figurehead, a big banner at the stern, richer than the War Galley.

3) Dòng Fire (3 ô, tổng 768x192): fire-ship family: bronze fire siphons that spout flames at the bow.
Cell 1 "Fire Galley": a small low galley with a bronze brazier and a short flame tube on the bow, oars on both sides, a single small sail, soot-stained wood.
Cell 2 "Fire Ship": a larger galley with a long bronze siphon at the bow with flames shooting forward, barrels of oil on deck, a dark-red sail with scorch marks.
Cell 3 "Fast Fire Ship": a sleek, narrow fast ship with twin bronze siphons at the bow spouting flames, a streamlined hull, a dark sail, glowing coals and embers.

4) Dòng Hulk (3 ô, tổng 768x192): boarding-ship family: round, sturdy hulls, grappling hooks and ropes.
Cell 1 "Hulk": a broad round-hulled cog with one mast and a square sail, grappling hooks and coiled ropes along the side rail, a high stern, plain planks.
Cell 2 "War Hulk": the same cog reinforced with iron plates along the hull, spiked boarding hooks on long ropes, a raised bow castle with shields, a bigger sail.
Cell 3 "Carrack": a large three-masted carrack with a tall stern and bow castles, iron-banded hull, many grappling lines and boarding platforms, a heavy figurehead and a big banner, the most imposing of the three.

5) Tàu công thành (2 ô, tổng 512x192): two siege ships built on a wide, stable galleon hull with a flat main deck.
Cell 1 "Catapult Galleon": a wide galleon with a large wooden catapult (mounted_catapult-style, throwing arm raised) mounted on the open deck, stacks of round stones, reinforced rails, two masts.
Cell 2 "Cannon Galleon": a wide galleon with three black bronze cannons on the side and one on the bow, gunports open in the hull, barrels of gunpowder and cannonballs stacked on deck, two masts.

6) Longship (2 ô, tổng 512x192): Viking longships: long, low, clinker-built hulls with a high curved prow.
Cell 1 "Longship": a slim clinker-built longship with a carved dragon head on the bow, a row of round shields along the rail, oars through ports, a single large square striped sail (red and cream), a simple stern post.
Cell 2 "Elite Longship": the elite version: a larger longship with a gilded dragon head and gold trim, painted round shields in red and gold along the rail, a richer striped sail with Norse knotwork, a banner on the mast, clearly more imposing than Cell 1 and in the same silhouette family.

## B. Icon (tranh minh họa, không pixel; 1 ảnh mỗi tàu)
Khối chung:
Square portrait icon, 512x512 px, in the style of the official Age of Empires II: Definitive Edition unit portraits: a detailed hand-painted digital illustration (NOT pixel art). A medieval wooden ship seen at a 3/4 angle from the front-left, sailing on a dark choppy sea with a little foam, dramatic cold-blue sky with warm-orange rim lighting from the top-left, painterly texture. No frame, no text, no watermark, no logo.

Dòng mô tả theo tàu (dán sau khối chung):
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

## C. Icon theo nhóm tàu (tranh minh họa, một ảnh = một nhóm, nền magenta để cắt ô) - v415
Dùng cho các tàu đã có trong mod: Fishing Ship; dòng Galley (Galley, War Galley, Galleon); dòng Fire (Fire Galley, Fire Ship, Fast Fire Ship); dòng Hulk (Hulk, War Hulk, Carrack). Mỗi ảnh có các tàu cùng nhóm xếp ngang, cùng góc nhìn, cùng tỉ lệ để ba cấp trông là một họ. Buồm TRƠN một màu (đỏ), không sọc / họa tiết, vì trong game buồm theo màu người chơi.

Khối chung (dán đầu mỗi prompt):
Hand-painted digital illustration icons in the style of the official Age of Empires II: Definitive Edition unit portraits (NOT pixel art, painterly texture). Each icon is a medieval wooden ship seen at a 3/4 angle from the front-left, bow pointing to the left, filling its own square cell. Flat solid pure magenta background (#FF00FF) behind every ship, NO sea, NO sky, NO waves, NO foam, NO shadows on the background, so the ship can be cut out cleanly. Warm-orange rim lighting from the top-left, cool blue fill. Every sail is a single plain muted-red color with no stripes, no emblems, no patterns, and a small plain red pennant on the mast. No frame, no text, no watermark, no logo, no grid lines. All ships in one sheet drawn at the same scale and the same camera angle; the higher tier is clearly larger and richer but keeps the same silhouette family as the lower tier.

1) Fishing Ship (1 ô, 512x512):
One cell. "Fishing Ship": a small, humble open wooden fishing boat with a short mast and a small square plain red sail, a net hanging over the side, a wicker basket of fish in the middle, a fisherman hauling the net, two oars. Clearly the smallest and plainest ship, no weapons.

2) Dòng Galley (3 ô, tổng 1536x512): archer ships with oars.
Cell 1 "Galley": a slim low wooden galley with one bank of oars on each side, one small square plain red sail, a small raised platform at the bow with one archer, a simple pointed prow.
Cell 2 "War Galley": the same galley but longer, two banks of oars, a larger sail, round shields hung along the rail, two archer platforms (bow and stern), an iron-reinforced prow.
Cell 3 "Galleon": a large two-masted ship with a tall stern castle, a second deck with many archers behind shielded wooden rails, a carved figurehead, plain red sails, the richest of the three.

3) Dòng Fire (3 ô, tổng 1536x512): fire ships with bronze siphons.
Cell 1 "Fire Galley": a small low galley with a bronze brazier and a short flame tube at the bow with a small flame, oars on both sides, soot-stained planks, one small plain red sail.
Cell 2 "Fire Ship": a larger galley with a long bronze siphon at the bow spouting a stream of fire forward, barrels of oil on deck, scorch marks on the wood and on the plain red sail, smoke and embers.
Cell 3 "Fast Fire Ship": a sleek, narrow, fast ship with twin bronze siphons at the bow both spouting flames, a streamlined hull, glowing coals, a plain dark-red sail, the most dangerous looking of the three.

4) Dòng Hulk (3 ô, tổng 1536x512): boarding ships with grappling hooks.
Cell 1 "Hulk": a broad round-hulled cog with one mast and a plain red square sail, grappling hooks and coiled ropes along the side rail, a high stern, plain planks, sailors ready to board.
Cell 2 "War Hulk": the same cog reinforced with iron plates along the hull, spiked boarding hooks on long ropes, a raised bow castle with shields, a bigger sail.
Cell 3 "Carrack": a large three-masted carrack with tall stern and bow castles, an iron-banded hull, many grappling lines and boarding platforms, a heavy carved figurehead, plain red sails, the most imposing of the three.

Sau khi có ảnh: cắt ô, xóa magenta và dấu sao Gemini, thu về 32x32 (xem `tools/gen_naval_art.py`: icon tạm đang đặt ở `textures/gui/unit/<id>.png`, tên file đúng id tàu như galley.png, war_galley.png, galleon.png, fire_galley.png, fire_ship.png, fast_fire_ship.png, hulk.png, war_hulk.png, carrack.png, fishing_ship.png). Bạn gửi ảnh về, mình cắt và thay vào mod.
