"""Dữ liệu nền văn minh (nguồn duy nhất). Sinh Civ.java + lang bằng tools/gen_civs.py.

player: bonus lên chính người chơi: (thuộc tính, lượng, kiểu) với kiểu "add" hoặc "mult" (nhân theo %).
units : bonus cho lính của người chơi, chọn theo tag (xem UnitType.tags). hp/dmg/speed là phân số (0.2 = +20%),
        armor cộng thẳng, range cộng block tầm bắn, rate = bắn nhanh hơn bao nhiêu % (0.25 = nhanh hơn 25%).
lacks : id đơn vị (huấn luyện) / công nghệ KHÔNG có trong cây công nghệ của civ (đối chiếu aoe2techtree data.json). Civ không có mục này
        thì không huấn luyện / nghiên cứu được ở công trình.
kit   : vật phẩm nhận một lần khi chọn civ lần đầu (hiện để trống: không tặng lính khởi đầu cho cân bằng).
Bonus kinh tế đã làm (v188): Britons (TC -50% gỗ, người chăn +25%), Mongols (thợ săn +40%), Franks (Castle -15%, tech Mill không tốn thức ăn), Byzantines (Imperial -33%), Goths (thịt thú săn +20%).
Nguồn bonus gốc AoE2:DE: ageofnotes.com / wiki; phần "player" là bonus tự đặt cho Minecraft (placeholder, chỉnh được).
"""

CIVS = [
    dict(id="britons", en="Britons", vi="Người Anh", color=0x2F56A6, unique_en="Longbowman", unique_vi="Cung Thủ Cung Dài",
         player=[("max_health", 4.0, "add")],
         units=[dict(tags=["foot_archer"], range=4.0)],
         lacks=['cavalry_archer', 'hand_cannoneer', 'camel_rider', 'heavy_cavalry_archer', 'hussar', 'heavy_camel_rider', 'paladin', 'redemption', 'atonement', 'heresy', 'stone_shaft_mining', 'crop_rotation', 'siege_onager', 'siege_ram', 'bombard_cannon'],
         kit=[],
         lines_en=["Foot archers (not Skirmishers): +4 blocks range",
                   "Unique siege: Oil Smithy (Siege Workshop), oils foes so foot archers and Trebuchets hit harder",
                   "Player: +2 hearts (placeholder)",
                   "Team bonus: Archery Ranges work 20% faster (you and your allies)",
                   "Town Centers cost 50% less wood",
                   "Shepherds (hunters taking livestock) work 25% faster"],
         lines_vi=["Cung thủ đi bộ (trừ Lính Phóng Lao): tầm bắn +4 block",
                   "Vũ khí công thành riêng: Xe Dầu Sôi (Siege Workshop), tẩm dầu để cung thủ và Trebuchet đánh đau hơn",
                   "Người chơi: +2 tim (tạm thời)",
                   "Bonus đồng đội: Archery Range làm nhanh hơn 20% (bạn và đồng minh)",
                   "Town Center rẻ hơn 50% gỗ",
                   "Người chăn (thợ săn lấy gia súc) làm nhanh hơn 25%"]),
    dict(id="mongols", en="Mongols", vi="Người Mông Cổ", color=0x3F8F9B, unique_en="Mangudai", unique_vi="Kỵ Cung Mangudai",
         player=[("movement_speed", 0.08, "mult")],
         units=[dict(tags=["cavalry_archer"], rate=0.25),
                dict(tags=["light_cavalry", "steppe_lancer"], hp=0.30)],
         lacks=['hand_cannoneer', 'paladin', 'halberdier', 'plate_barding_armor', 'ring_archer_armor', 'guilds', 'block_printing', 'sanctity', 'illumination', 'theocracy', 'redemption', 'two_man_saw', 'crop_rotation', 'bombard_cannon'],
         kit=[],
         lines_en=["Cavalry Archers fire 25% faster",
                   "Scout Cavalry, Hussars and Steppe Lancers: +30% HP",
                   "Player: +8% movement speed (placeholder)",
                   "Smoke Bomber (mod-only, Archery Range, Imperial Age): support infantry, deals no damage, throws a smoke bomb every 6s that makes an enemy deal 30% less damage for 5s",
                   "Hunters work 40% faster",
                   "From Imperial Age: destroyed Houses keep their population room (was the Nomads tech)",
                   "Team bonus: Scout Cavalry, Light Cavalry and Hussars see 2 tiles (4 blocks) farther (you and your allies; unverified vs. the original game)"],
         lines_vi=["Kỵ Cung bắn nhanh hơn 25%",
                   "Kỵ Binh Trinh Sát, Hussar, Kỵ Thương Thảo Nguyên: +30% máu",
                   "Người chơi: +8% tốc độ chạy (tạm thời)",
                   "Lính Ném Bom Khói (chỉ có trong mod, Archery Range, Imperial Age): lính hỗ trợ, không gây sát thương, 6 giây ném một bom khói làm địch gây ít sát thương hơn 30% trong 5 giây",
                   "Thợ săn làm nhanh hơn 40%",
                   "Từ Imperial Age: nhà bị phá vẫn giữ chỗ ở (trước là tech Du Mục)",
                   "Bonus đồng đội: Trinh Sát, Kỵ Binh Nhẹ, Hussar nhìn xa thêm 2 ô (4 block) (bạn và đồng minh; chưa đối chiếu game gốc)"]),
    dict(id="franks", en="Franks", vi="Người Frank", color=0x2B4C9E, unique_en="Throwing Axeman", unique_vi="Lính Ném Rìu",
         player=[("armor", 2.0, "add")],
         units=[dict(tags=["cavalry"], hp=0.20)],
         lacks=['cavalry_archer', 'camel_rider', 'arbalester', 'heavy_cavalry_archer', 'hussar', 'heavy_camel_rider', 'bracer', 'ring_archer_armor', 'guilds', 'redemption', 'atonement', 'stone_shaft_mining', 'two_man_saw', 'siege_onager', 'siege_ram'],
         kit=[],
         lines_en=["All cavalry (not Cavalry Archers): +20% HP",
                   "Player: +2 armor (placeholder)",
                   "Castles cost 15% less",
                   "Mill technologies (Horse Collar, Heavy Plow, Crop Rotation) cost no food",
                   "Team bonus: Knights, Cavaliers and Paladins see 2 tiles (4 blocks) farther (you and your allies)"],
         lines_vi=["Mọi kỵ binh (trừ Kỵ Cung): +20% máu",
                   "Người chơi: +2 giáp (tạm thời)",
                   "Castle rẻ hơn 15%",
                   "Tech Mill (Horse Collar, Heavy Plow, Crop Rotation) không tốn thức ăn",
                   "Bonus đồng đội: Knight, Cavalier, Paladin nhìn xa thêm 2 ô (4 block) (bạn và đồng minh)"]),
    dict(id="byzantines", en="Byzantines", vi="Người Byzantine", color=0x6B2E8A, unique_en="Cataphract", unique_vi="Kỵ Binh Cataphract",
         player=[("max_health", 2.0, "add"), ("armor", 1.0, "add")],
         units=[dict(tags=["camel", "skirmisher", "pike"], armor=1.0)],
         lacks=['blast_furnace', 'herbal_medicine', 'heavy_scorpion', 'siege_onager'],
         kit=[],
         lines_en=["Camel Riders, Skirmishers, Pikemen and Halberdiers: +1 armor (stands in for the 25% cheaper cost)",
                   "Player: +1 heart, +1 armor (placeholder)",
                   "Team bonus: Monasteries work 20% faster (you and your allies)",
                   "Advancing to the Imperial Age costs 33% less",
                   "Buildings have +10% / +20% / +30% / +40% HP in the Dark / Feudal / Castle / Imperial Age"],
         lines_vi=["Kỵ Lạc Đà, Lính Phóng Lao, Lính Thương Dài, Lính Kích: +1 giáp (thay cho giảm 25% giá)",
                   "Người chơi: +1 tim, +1 giáp (tạm thời)",
                   "Bonus đồng đội: Monastery làm nhanh hơn 20% (bạn và đồng minh)",
                   "Lên Imperial Age rẻ hơn 33%",
                   "Công trình có thêm 10% / 20% / 30% / 40% máu ở Dark / Feudal / Castle / Imperial"]),
    dict(id="celts", en="Celts", vi="Người Celt", color=0x2E8B57, unique_en="Woad Raider", unique_vi="Chiến Binh Woad",
         player=[("max_health", 2.0, "add")],
         units=[dict(tags=["infantry"], speed=0.15),
                dict(tags=["siege"], rate=0.25)],
         lacks=['hand_cannoneer', 'bombard_cannon', 'camel_rider', 'heavy_camel_rider', 'arbalester', 'steppe_lancer', 'elite_steppe_lancer', 'crop_rotation', 'architecture', 'treadmill_crane', 'bombard_tower', 'plate_barding_armor', 'bracer', 'squires', 'two_man_saw', 'block_printing', 'illumination', 'redemption', 'atonement', 'bloodlines', 'theocracy'],
         kit=[],
         lines_en=["Infantry (incl. Woad Raiders) move 15% faster",
                   "Lumberjacks work 15% faster",
                   "Enemy sheep and pigs near your soldiers (12 blocks) switch to you",
                   "Siege weapons fire 25% faster",
                   "Barracks: Two-Handed Swordsman upgrades to Highlander instead of Champion (every 3rd hit strikes twice, the 2nd at 50% damage)",
                   "Unique unit: Woad Raider (Castle); unique techs: Stronghold (Castle) and Furor Celtica (Imperial)",
                   "Player: +1 heart (placeholder)",
                   "Team bonus: Siege Workshops work 20% faster (you and your allies)"],
         lines_vi=["Bộ binh (cả Chiến Binh Woad) chạy nhanh hơn 15%",
                   "Thợ rừng làm nhanh hơn 15%",
                   "Cừu và lợn của địch gần lính của bạn (12 block) chuyển sang phe bạn",
                   "Vũ khí công thành bắn nhanh hơn 25%",
                   "Barracks: Kiếm Sĩ Hai Tay lên Highlander thay cho Champion (đòn thứ 3 đánh 2 lần, lần 2 gây 50% sát thương)",
                   "Đơn vị riêng: Chiến Binh Woad (Castle); tech riêng: Stronghold (Castle), Furor Celtica (Imperial)",
                   "Người chơi: +1 tim (tạm thời)",
                   "Bonus đồng đội: Siege Workshop làm nhanh hơn 20% (bạn và đồng minh)"]),
    dict(id="chinese", en="Chinese", vi="Người Hoa", color=0xC0392B, unique_en="Chu Ko Nu", unique_vi="Liên Nỏ Chu Ko Nu",
         player=[],
         units=[],
         lacks=['hand_cannoneer', 'camel_rider', 'heavy_camel_rider', 'hussar', 'heavy_cavalry_archer', 'paladin', 'redemption', 'heresy', 'guilds', 'crop_rotation', 'gambesons', 'hoardings', 'siege_engineers', 'mangonel', 'onager', 'siege_onager', 'bombard_cannon', 'battering_ram', 'capped_ram', 'siege_ram'],
         kit=[],
         lines_en=["Start with +3 villagers, but -200 food and -50 wood",
                   "Technologies cost 5% / 10% / 15% less in the Feudal / Castle / Imperial Age",
                   "Town Centers provide +15 population space",
                   "Unique unit: Chu Ko Nu (Castle), a repeating crossbowman that fires 3 bolts per volley; unique techs: Great Wall (Castle) and Rocketry (Imperial)",
                   "Archery Range also trains the Tiger Gunner (Imperial): shotgun-like gunpowder infantry, the closer the target the harder it hits",
                   "Siege Workshop builds the Fork Cart (Castle) and Heavy Fork Cart (Imperial) instead of the Ram line: frailer than a ram, but its damage vs buildings grows after every 3rd hit",
                   "Siege Workshop also builds the Rocket Cart (Castle) and Heavy Rocket Cart (Imperial): a rack of rockets that looses a whole volley, a 'nest of bees'",
                   "Barracks also trains the Fire Lancer (Castle) and Elite Fire Lancer (Imperial): fire-lance infantry, big bonus vs cavalry, sets targets on fire",
                   "Team bonus: farms +10% food (you and your allies)",
                   "Town Centers see 7 tiles (14 blocks) farther",
                   "Not implemented: Fire Ship speed (no ships yet)"],
         lines_vi=["Bắt đầu thêm 3 dân làng nhưng -200 thức ăn và -50 gỗ",
                   "Công nghệ rẻ hơn 5% / 10% / 15% ở Feudal / Castle / Imperial",
                   "Town Center cho thêm 15 chỗ ở",
                   "Đơn vị riêng: Chu Ko Nu (Castle), kỵ nỏ liên châu bắn 3 mũi mỗi loạt; tech riêng: Great Wall (Castle), Rocketry (Imperial)",
                   "Archery Range còn có Hỏa Hổ Thủ (Imperial): lính súng bắn như shotgun, càng gần càng đau",
                   "Siege Workshop còn có Rocket Cart (Castle) và Heavy Rocket Cart (Imperial): giá tên lửa bắn cả loạt, kiểu 'tổ ong'",
                   "Lính Barracks còn có Fire Lancer (Castle) và Elite Fire Lancer (Imperial): bộ binh giáo lửa, khắc kỵ binh, đốt cháy mục tiêu",
                   "Bonus đồng đội: ruộng +10% thức ăn (bạn và đồng minh)",
                   "Town Center nhìn xa thêm 7 ô (14 block)",
                   "Chưa làm: tốc độ Fire Ship (chưa có tàu)"]),
    dict(id="goths", en="Goths", vi="Người Goth", color=0x1F4E9C, unique_en="Huskarl", unique_vi="Huskarl",
         player=[],
         units=[],
         lacks=['arbalester', 'siege_ram', 'siege_onager', 'paladin', 'camel_rider', 'heavy_camel_rider', 'plate_barding_armor', 'plate_mail_armor', 'gambesons', 'arson', 'hoardings', 'gold_shaft_mining', 'redemption', 'atonement', 'heresy', 'block_printing', 'arrowslits', 'guard_tower', 'keep', 'bombard_tower', 'stone_wall', 'fortified_wall', 'stone_gate', 'cavalier', 'hand_cannoneer', 'bombard_cannon'],
         kit=[],
         lines_en=["Infantry cost 15% / 20% / 25% / 30% less in the Dark / Feudal / Castle / Imperial Age",
                   "Loom is researched instantly",
                   "Hunters carry +15 food",
                   "+10 population space in the Imperial Age",
                   "Unique unit: Huskarl (Castle; Barracks too after Anarchy): heavily armored infantry, nearly immune to arrows, bonus vs archers; unique techs: Anarchy (Castle), Perfusion (Imperial: Barracks work twice as fast)",
                   "Infantry +1 / +2 / +3 attack vs buildings in the Feudal / Castle / Imperial Age",
                   "Team bonus: Barracks work 20% faster (you and your allies)",
                   "Wild game gives 20% more meat (stands in for 'hunting lasts 20% longer')"],
         lines_vi=["Bộ binh rẻ hơn 15% / 20% / 25% / 30% ở Dark / Feudal / Castle / Imperial",
                   "Loom nghiên cứu xong ngay lập tức",
                   "Thợ săn mang thêm 15 thức ăn",
                   "+10 chỗ ở dân số ở thời Imperial",
                   "Đơn vị riêng: Huskarl (Castle; Barracks cũng train được sau Anarchy): bộ binh giáp dày, gần như miễn nhiễm mũi tên, khắc xạ thủ; tech riêng: Anarchy (Castle), Perfusion (Imperial: Barracks làm việc nhanh gấp đôi)",
                   "Bộ binh +1 / +2 / +3 sát thương lên công trình ở Feudal / Castle / Imperial",
                   "Bonus đồng đội: Barracks làm nhanh hơn 20% (bạn và đồng minh)",
                   "Thú săn hoang cho nhiều thịt hơn 20% (thay cho \"săn lâu hơn 20%\")"]),
    dict(id="japanese", en="Japanese", vi="Người Nhật", color=0xA3202F, unique_en="Samurai", unique_vi="Samurai",
         player=[],
         units=[],
         lacks=[],
         kit=[],
         lines_en=["Infantry attack 33% faster from the Feudal Age",
                   "Mills, Lumber Camps and Mining Camps cost 50% less",
                   "Cavalry Archers deal +2 damage to archers (not Skirmishers)",
                   "Unique units: Ninja (Barracks, Castle Age), shock infantry that deals bonus damage to cheap gold-free units (Scouts, Spearmen, Skirmishers) and throws shuriken at Skirmishers; Samurai (Castle), a fast-slashing swordsman with a huge bonus vs other civs' unique units; unique techs: Yasama (Castle: towers fire 2 extra arrows) and Kataparuto (Imperial: Trebuchets pack / unpack 4x faster and fire 33% faster)",
                   "Complete Archery Range and Barracks tech trees; no Siege Ram / Siege Onager / Bombard Cannon, no Hussar / Paladin / Camels, no Plate Barding Armor",
                   "Not implemented: Fishing Ships bonus and the Galley line team bonus (no ships in the mod yet)"],
         lines_vi=["Bộ binh đánh nhanh hơn 33% từ Feudal Age",
                   "Mill, Lumber Camp và Mining Camp rẻ hơn 50%",
                   "Kỵ Cung gây thêm +2 sát thương lên cung thủ (trừ Lính Phóng Lao)",
                   "Đơn vị riêng: Ninja (Barracks, Castle Age), bộ binh xung kích khắc đơn vị rẻ không tốn vàng (Scout, Spearman, Skirmisher) và ném phi tiêu vào Skirmisher; Samurai (Castle), kiếm sĩ chém rất nhanh, sát thương cực lớn lên đơn vị riêng của civ khác; tech riêng: Yasama (Castle: tháp bắn thêm 2 mũi tên), Kataparuto (Imperial: Trebuchet tháo / lắp nhanh gấp 4 và bắn nhanh hơn 33%)",
                   "Đủ cây Archery Range và Barracks; không có Siege Ram / Siege Onager / Bombard Cannon, không Hussar / Paladin / Lạc Đà, không Plate Barding Armor",
                   "Chưa làm: bonus Tàu Đánh Cá và bonus đồng đội Galley (chưa có tàu trong mod)"]),
    dict(id="vikings", en="Vikings", vi="Người Viking", color=0x2F7F6F, unique_en="Berserk", unique_vi="Chiến Binh Berserk",
         player=[],
         units=[dict(tags=["infantry", "!pike"], hp=0.15)],
         lacks=['militia', 'man_at_arms', 'long_swordsman', 'two_handed_swordsman', 'champion', 'archer', 'crossbowman', 'arbalester', 'halberdier', 'thumb_ring', 'hand_cannoneer', 'parthian_tactics', 'cavalry_archer', 'heavy_cavalry_archer', 'hussar', 'paladin', 'camel_rider', 'heavy_camel_rider', 'bloodlines', 'husbandry', 'siege_onager', 'bombard_cannon', 'plate_barding_armor', 'keep', 'bombard_tower', 'arrowslits', 'redemption', 'atonement', 'heresy', 'theocracy', 'cannon_galleon', 'elite_cannon_galleon', 'stone_shaft_mining', 'guilds', 'incendiaries', 'shipwright'],
         kit=[],
         lines_en=["Infantry (not Spearmen / Pikemen) +15% HP (stands in for +10% / +15% / +20% in the Feudal / Castle / Imperial Age)",
                   "Warships cost 10% / 15% / 20% less in the Feudal / Castle / Imperial Age",
                   "Wheelbarrow and Hand Cart are free (research time 1 tick) in the Feudal / Castle Age",
                   "Unique ship: Longship (Dock, Castle Age; Elite Longship in the Imperial Age): fast, fires 4 arrows per volley; Catapult Galleon instead of Cannon Galleon",
                   "Team bonus: Docks cost 15% less (you and your allies)",
                   "Unique unit: Berserk (Castle), a fast axeman that heals itself; Elite Berserk (Imperial). Own lines: Raider / Axe Raider / Bearded Axeman / Great Axeman / Hirdman (axes, instead of Militia-line) and Norse Bowman / Hird Bowman / Marksman of the Hird (instead of Archer-line)",
                   "Unique techs: Chieftains (Castle: infantry +5 damage vs cavalry, +4 vs camels; gold for killing villagers, monks, trade carts), Bogsveigar (Imperial: foot archers and Longships +1 pierce attack)"],
         lines_vi=["Bộ binh (trừ lính giáo) +15% máu (thay cho +10% / +15% / +20% ở Feudal / Castle / Imperial)",
                   "Tàu chiến rẻ hơn 10% / 15% / 20% ở Feudal / Castle / Imperial",
                   "Wheelbarrow và Hand Cart miễn phí (thời gian nghiên cứu 1 tick) ở Feudal / Castle",
                   "Tàu riêng: Longship (Dock, Castle Age; Elite Longship ở Imperial): nhanh, mỗi loạt bắn 4 mũi tên; dùng Catapult Galleon thay Cannon Galleon",
                   "Bonus đồng đội: Dock rẻ hơn 15% (bạn và đồng minh)",
                   "Đơn vị riêng: Berserk (Castle), rìu chạy nhanh, tự hồi máu; Elite Berserk (Imperial). Dòng riêng: Raider / Axe Raider / Bearded Axeman / Great Axeman / Hirdman (rìu, thay Militia-line) và Norse Bowman / Hird Bowman / Marksman of the Hird (thay Archer-line)",
                   "Tech riêng: Chieftains (Castle: bộ binh +5 sát thương lên kỵ, +4 lên lạc đà; nhận vàng khi hạ dân làng, Monk, xe buôn), Bogsveigar (Imperial: cung thủ đi bộ và Longship +1 sát thương tên)"]),
]


# ---- v90: Castle + dòng tháp + tech University (đối chiếu aoe2techtree data.json: civ nào KHÔNG có id nào)
# Đơn vị unique chỉ huấn luyện được ở Castle của đúng civ: các civ khác "thiếu" unit và nâng cấp Elite của civ kia.
UNIQUE = {"britons": "longbowman", "mongols": "mangudai", "franks": "throwing_axeman", "byzantines": "cataphract", "celts": "woad_raider", "chinese": "chu_ko_nu", "goths": "huskarl", "japanese": "samurai", "vikings": "berserk"}
# v111: unique tech (Castle, Imperial) của từng civ; civ khác không có. Steppe Lancer chỉ Mongols có (trong 4 civ này).
UNIQUE_TECHS = {"britons": ["yeomen", "warwolf"], "mongols": ["yam_network", "drill"], "franks": ["ordonnance_companies", "chivalry"],
                "byzantines": ["greek_fire", "logistica"], "celts": ["stronghold", "furor_celtica"], "chinese": ["great_wall", "rocketry"], "goths": ["anarchy", "perfusion"], "japanese": ["yasama", "kataparuto"], "vikings": ["chieftains", "bogsveigar"]}
# Tech Barracks / Archery Range / Stable vắng mặt (nhớ theo AoE2 DE, CHƯA kiểm chứng): Franks không Thumb Ring / Parthian,
# Britons không Parthian (không có kỵ cung).
# Update 185872 (09/2026): Britons, Franks có Mounted Crossbowman thay cho Cavalry Archer; Mongols, Byzantines giữ Cavalry Archer.
# Cranequins (Imperial, thay Parthian Tactics) chỉ cho civ có Mounted Crossbowman.
MIL_LACKS = {"britons": ["parthian_tactics", "steppe_lancer", "elite_steppe_lancer"],
             "mongols": ["mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins"],
             "franks": ["thumb_ring", "parthian_tactics", "steppe_lancer", "elite_steppe_lancer"],
             "byzantines": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "parthian_tactics"],   # v300: Byzantines không có Parthian Tactics
             # Celts (Update 185872): có Mounted Crossbowman, không còn Cavalry Archer / Heavy Cavalry Archer; thiếu Bloodlines, Bracer, Squires...
             "celts": ["cavalry_archer", "heavy_cavalry_archer", "parthian_tactics", "thumb_ring", "cranequins"],
             # Chinese (data.json): không Steppe Lancer / Mounted Crossbowman, Parthian Tactics, Cranequins
             "chinese": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "parthian_tactics"],
             # Goths (data.json): Cavalry Archer (không Mounted Crossbowman), không Steppe Lancer, Thumb Ring, Parthian Tactics
             "goths": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "thumb_ring", "parthian_tactics"],
             # Japanese (cây công nghệ do người dùng gửi): không Steppe Lancer; Cavalry Archer (không Mounted Crossbowman), có Thumb Ring + Parthian
             "japanese": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins"],
             # Vikings (docs/CIV_VIKINGS.md): Mounted Crossbowman (không Cavalry Archer), không Steppe Lancer
             "vikings": ["steppe_lancer", "elite_steppe_lancer"]}
EXTRA_LACKS = {
    "britons": ["bombard_tower"],
    "mongols": ["architecture", "treadmill_crane", "arrowslits", "keep", "bombard_tower"],
    "franks": ["keep", "bombard_tower", "bloodlines"],   # v325: Franks không có Bloodlines
    "byzantines": ["masonry", "architecture", "siege_engineers", "sappers", "bloodlines"],   # v325: Byzantines không có Bloodlines
    "celts": ["champion"],      # Celts: Two-Handed Swordsman -> Highlander thay cho Champion
    "chinese": [],
    "goths": [],
    "vikings": [],
    # Japanese: thiếu Hussar, Paladin, Lạc Đà; Siege Ram, Siege Onager, Bombard Cannon; Plate Barding; Architecture, Heated Shot, Bombard Tower; Heresy, Herbal Medicine; Sappers; Crop Rotation, Stone Shaft Mining, Guilds
    "japanese": ["hand_cannoneer", "hussar", "paladin", "camel_rider", "heavy_camel_rider", "siege_ram", "siege_onager", "bombard_cannon", "plate_barding_armor", "architecture",
                 "bombard_tower", "heresy", "herbal_medicine", "sappers", "crop_rotation", "stone_shaft_mining", "guilds"],
}
# v115: Oil Smithy (Siege Workshop) chỉ Britons có
SIEGE_UNIQUE = {"britons": ["oil_smithy"], "goths": ["wagon_laager"]}
# Highlander (Barracks, Imperial): nâng cấp riêng của Celts thay Champion; civ khác không có
# v425 QUY LUẬT HIỂN THỊ: dòng/đơn vị của civ THAY cho dòng chính phổ thông thì GHI ĐÈ ĐÚNG Ô của nó (không để ô gốc bị gạch X kèm một ô mới ở chỗ khác).
# Cặp (đơn vị bị thay, đơn vị thay thế); các ảnh tổng hợp (tt/units.py, tt/civ.py) và bảng hiển thị trong game đều theo bảng này.
REPLACES = [("champion", "highlander"), ("cavalier", "royal_saiones"), ("cavalry_archer", "mounted_crossbowman"), ("heavy_cavalry_archer", "heavy_mounted_crossbowman"),
            ("hand_cannoneer", "ashigaru"), ("hand_cannoneer", "huo_hu_gunner"), ("battering_ram", "fork_cart"), ("capped_ram", "heavy_fork_cart"),
            ("mangonel", "rocket_cart"), ("onager", "heavy_rocket_cart"),
            # Vikings
            ("militia", "raider"), ("man_at_arms", "axe_raider"), ("long_swordsman", "bearded_axeman"), ("two_handed_swordsman", "great_axeman"), ("champion", "hirdman"),
            ("archer", "norse_bowman"), ("crossbowman", "hird_bowman"), ("arbalester", "marksman_of_the_hird"),
            ("cannon_galleon", "catapult_galleon"), ("cannon_galleon", "dromon"), ("cannon_galleon", "lou_chuan"), ("fast_fire_ship", "dragon_ship")]
CIV_ONLY_UPGRADES = {"britons": ["watchman", "elite_watchman"], "japanese": ["ninja", "elite_ninja", "ashigaru", "taiko_drummer"], "celts": ["highlander", "carnyx_player"], "chinese": ["war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship"], "goths": ["royal_saiones", "camara"], "mongols": ["smoke_bomber"], "franks": ["oriflamme_bearer", "scara"], "vikings": ["longship", "elite_longship", "catapult_galleon"] + ['raider', 'axe_raider', 'bearded_axeman', 'great_axeman', 'hirdman', 'norse_bowman', 'hird_bowman', 'marksman_of_the_hird', 'berserk', 'elite_berserk'], "byzantines": ["xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon"]}
# v425: đơn vị có chủ chính trong CIV_ONLY_UPGRADES nhưng civ khác cũng có (không bị đưa vào `lacks` của civ đó): Vikings cũng có Varangian Guard
SHARED_UPGRADES = {"vikings": ["varangian_guard", "elite_varangian_guard"], "goths": ["dromon"]}   # Varangian Guard: Varangians, Vikings, Danes, Saxons, Byzantines (docs/VARANGIAN_GUARD_INFO.md); thêm civ Bắc Âu mới vào đây

# v427 Cây công nghệ hải quân từng civ (docs/NAVAL_CIV_TREES.md, người dùng cung cấp). Heavy Warships thiếu ở Goths / Franks; Fast Fire Ship thiếu ở Celts / Chinese (Chinese có Dragon Ship);
# Cannon Galleon / Elite Cannon Galleon thay bằng Dromon (Byzantines, Goths), Lou Chuan (Chinese), Catapult Galleon (Vikings); Demolition Ship chưa có trong mod.
NAVAL_LACKS = {
    "britons": ["elite_cannon_galleon", "incendiaries"],
    "goths": ["heavy_warships", "fast_fire_ship", "dry_dock", "shipwright", "siphons", "incendiaries", "clinker_construction", "cannon_galleon", "elite_cannon_galleon", "bracer"],
    "celts": ["fast_fire_ship", "elite_cannon_galleon", "shipwright", "siphons", "incendiaries", "clinker_construction"],
    "japanese": ["elite_cannon_galleon", "shipwright", "incendiaries"],
    "chinese": ["fast_fire_ship", "cannon_galleon", "elite_cannon_galleon", "incendiaries"],
    "mongols": ["dry_dock", "elite_cannon_galleon", "clinker_construction", "incendiaries"],
    "byzantines": ["shipwright", "cannon_galleon", "elite_cannon_galleon"],
    "vikings": ["shipwright", "incendiaries", "cannon_galleon", "elite_cannon_galleon"],
    "franks": ["heavy_warships", "fast_fire_ship", "shipwright", "elite_cannon_galleon", "clinker_construction"],
}
for _c in CIVS:
    _l = list(_c["lacks"]) + EXTRA_LACKS[_c["id"]] + MIL_LACKS[_c["id"]] + NAVAL_LACKS.get(_c["id"], [])
    for _civ, _us in SIEGE_UNIQUE.items():
        if _civ != _c["id"]:
            _l += _us
    for _civ, _us in CIV_ONLY_UPGRADES.items():
        if _civ != _c["id"]:
            _l += [_u for _u in _us if _u not in SHARED_UPGRADES.get(_c["id"], [])]
    for _civ, _ts in UNIQUE_TECHS.items():
        if _civ != _c["id"]:
            _l += _ts
    for _civ, _u in UNIQUE.items():
        if _civ != _c["id"]:
            _l += [_u, "elite_" + _u]
    _c["lacks"] = list(dict.fromkeys(_l))
