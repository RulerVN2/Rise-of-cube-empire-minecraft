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

# ---- The Horde (phe thứ ba, Witch thu phục quái vật). HORDE_ONLY = mọi id CHỈ phe này có; Human / Nomad thêm vào `lacks`.
# HORDE_HAS = mọi id Horde có (danh sách trắng: id không nằm đây là Horde KHÔNG có). Thêm id ở mỗi lát khi cơ chế đã làm xong.
HORDE_ONLY = ['witch_hut', 'crypt', 'swamp_nest', 'rite_of_the_swarm', 'rite_of_the_blight', 'rotwood_axes', 'bone_housing', 'skeleton_archer', 'husk', 'zombie_brute', 'witch', 'slime', 'slime_small', 'spider', 'cave_spider', 'creeper', 'corpse_wagon', 'serrated_bones', 'bone_plating', 'bone_arrowheads']
HUMAN_ONLY = ['swordman', 'field_medic', 'iron_golem']      # id riêng của Human (Iron Golem thêm sau)
NOMAD_ONLY = ['axeman', 'evoker', 'quick_charge', 'multishot', 'maiming']   # v562: phù phép kiểu RoN (công nghệ Barracks của Nomad)
OLD_SHARED = ['militia', 'man_at_arms', 'long_swordsman', 'monk', 'market', 'caravan', 'coinage', 'banking', 'guilds']   # v565: Market bỏ   # id cũ dùng chung: không phe nào còn dùng
HORDE_SHARED = ['town_center', 'house', 'lumber_camp', 'mill', 'barracks', 'stable', 'blacksmith', 'university', 'siege_workshop', 'villager']
HORDE_HAS = HORDE_ONLY + HORDE_SHARED

CIVS = [
    # Phe Human (Villager). Tạm dùng id đơn vị cũ làm chỗ giữ: militia/man_at_arms/long_swordsman = Swordman, ashigaru = Musketeer,
    # rocket_soldier = Rocket Soldier, knight/cavalier/paladin = Cavalry, monk = Field Medic. Iron Golem chưa có đơn vị. Đổi tên/id ở bước cuối.
    dict(id="human", en="Human", vi="Con Người", color=0x2F56A6, unique_en="Iron Golem", unique_vi="Người Sắt (Iron Golem)",
         player=[],
         units=[],
         lacks=['spearman', 'pikeman', 'archer', 'longbowman', 'elite_longbowman', 'throwing_axeman', 'elite_throwing_axeman', 'chu_ko_nu', 'elite_chu_ko_nu', 'highlander', 'raider', 'axe_raider', 'bearded_axeman', 'great_axeman', 'hirdman', 'norse_bowman', 'hird_bowman', 'marksman_of_the_hird', 'berserk', 'elite_berserk', 'watchman', 'elite_watchman', 'varangian_guard', 'elite_varangian_guard', 'war_engineer', 'woad_raider', 'elite_woad_raider', 'cataphract', 'elite_cataphract', 'mangudai', 'elite_mangudai', 'light_cavalry', 'smoke_bomber', 'carnyx_player', 'oriflamme_bearer', 'taiko_drummer', 'royal_saiones', 'scara', 'skirmisher', 'scout_cavalry', 'pillager', 'elite_skirmisher', 'cavalry_archer', 'mounted_crossbowman', 'camel_rider', 'steppe_lancer', 'two_handed_swordsman', 'champion', 'halberdier', 'huskarl', 'elite_huskarl', 'ninja', 'elite_ninja', 'samurai', 'elite_samurai', 'fire_lancer', 'elite_fire_lancer', 'arbalester', 'heavy_cavalry_archer', 'huo_hu_gunner', 'hussar', 'heavy_camel_rider', 'elite_steppe_lancer', 'heavy_mounted_crossbowman', 'battering_ram', 'capped_ram', 'siege_ram', 'fork_cart', 'heavy_fork_cart', 'mounted_catapult', 'onager', 'siege_onager', 'scorpion', 'heavy_scorpion', 'trebuchet', 'rocket_cart', 'heavy_rocket_cart', 'wagon_laager', 'oil_smithy', 'fishing_ship', 'galley', 'war_galley', 'galleon', 'fire_galley', 'fire_ship', 'fast_fire_ship', 'hulk', 'war_hulk', 'carrack', 'transport_ship', 'catapult_galleon', 'cannon_galleon', 'longship', 'elite_longship', 'elite_cannon_galleon', 'dromon', 'lou_chuan', 'camara', 'dragon_ship', 'thumb_ring', 'parthian_tactics', 'cranequins', 'anarchy', 'perfusion', 'yasama', 'kataparuto', 'chieftains', 'bogsveigar', 'yeomen', 'warwolf', 'yam_network', 'drill', 'ordonnance_companies', 'chivalry', 'greek_fire', 'logistica', 'great_wall', 'rocketry', 'stronghold', 'furor_celtica', 'fishing_lines', 'gillnets', 'medium_warships', 'heavy_warships', 'careening', 'dry_dock', 'shipwright', 'carvel_hull', 'clinker_construction', 'siphons', 'fletching', 'bodkin_arrow', 'bracer', 'padded_archer_armor', 'leather_archer_armor', 'ring_archer_armor', 'scale_barding_armor', 'chain_barding_armor', 'plate_barding_armor', 'raiders_camp_age', 'warhorde_age', 'honed_axes', 'hide_armor', 'bolt_tips', 'swift_legs', 'tent_expansion', 'beast_plating', 'fire_pots', 'plunder', 'light_packs'],
         kit=[],
         lines_en=["Villager-led kingdom with a strong economy",
                   "Gunpowder: Musketeers and Rocket Soldiers",
                   "Cavalry and Field Medics support the line",
                   "Bombard Cannon and Iron Golem siege (Iron Golem coming)"],
         lines_vi=["Vương quốc do dân làng dẫn dắt, kinh tế mạnh",
                   "Thuốc súng: Lính Súng Hỏa Mai và Lính Tên Lửa",
                   "Kỵ binh và Quân Y hỗ trợ tuyến đầu",
                   "Đại bác Bombard và Người Sắt công thành (Người Sắt sắp có)"]),
    # Phe Nomad (Pillager). Tạm dùng id đơn vị cũ làm chỗ giữ: militia/man_at_arms = Axeman, pillager = Pillager,
    # mounted_crossbowman, monk = Evoker, raider = Raider, battering_ram/capped_ram = Rhino Ram, mounted_catapult/onager = Mounted Catapult. Đổi tên/id ở bước cuối.
    dict(id="nomad", en="Nomad", vi="Du Mục", color=0xA4503F, unique_en="Rhino Ram", unique_vi="Tê Giác Công Thành",
         player=[],
         units=[],
         lacks=['spearman', 'long_swordsman', 'pikeman', 'archer', 'longbowman', 'elite_longbowman', 'throwing_axeman', 'elite_throwing_axeman', 'chu_ko_nu', 'elite_chu_ko_nu', 'highlander', 'axe_raider', 'bearded_axeman', 'great_axeman', 'hirdman', 'norse_bowman', 'hird_bowman', 'marksman_of_the_hird', 'berserk', 'elite_berserk', 'watchman', 'elite_watchman', 'varangian_guard', 'elite_varangian_guard', 'war_engineer', 'woad_raider', 'elite_woad_raider', 'cataphract', 'elite_cataphract', 'mangudai', 'elite_mangudai', 'light_cavalry', 'cavalier', 'smoke_bomber', 'carnyx_player', 'oriflamme_bearer', 'taiko_drummer', 'royal_saiones', 'scara', 'skirmisher', 'scout_cavalry', 'elite_skirmisher', 'cavalry_archer', 'knight', 'camel_rider', 'steppe_lancer', 'two_handed_swordsman', 'champion', 'halberdier', 'huskarl', 'elite_huskarl', 'ninja', 'elite_ninja', 'samurai', 'elite_samurai', 'fire_lancer', 'elite_fire_lancer', 'arbalester', 'heavy_cavalry_archer', 'rocket_soldier', 'huo_hu_gunner', 'ashigaru', 'paladin', 'hussar', 'heavy_camel_rider', 'elite_steppe_lancer', 'heavy_mounted_crossbowman', 'siege_ram', 'fork_cart', 'heavy_fork_cart', 'siege_onager', 'scorpion', 'heavy_scorpion', 'bombard_cannon', 'trebuchet', 'rocket_cart', 'heavy_rocket_cart', 'wagon_laager', 'oil_smithy', 'fishing_ship', 'galley', 'war_galley', 'galleon', 'fire_galley', 'fire_ship', 'fast_fire_ship', 'hulk', 'war_hulk', 'carrack', 'transport_ship', 'catapult_galleon', 'cannon_galleon', 'longship', 'elite_longship', 'elite_cannon_galleon', 'dromon', 'lou_chuan', 'camara', 'dragon_ship', 'thumb_ring', 'parthian_tactics', 'cranequins', 'anarchy', 'perfusion', 'yasama', 'kataparuto', 'chieftains', 'bogsveigar', 'yeomen', 'warwolf', 'yam_network', 'drill', 'ordonnance_companies', 'chivalry', 'greek_fire', 'logistica', 'great_wall', 'rocketry', 'stronghold', 'furor_celtica', 'fishing_lines', 'gillnets', 'medium_warships', 'heavy_warships', 'careening', 'dry_dock', 'shipwright', 'village_age', 'kingdom_age', 'blades', 'plating', 'gunpowder', 'heavy_satchels', 'civil_guard', 'rapid_training', 'reinforced_frame', 'siege_ordnance'],
         kit=[],
         lines_en=["Nomad raiders led by Pillagers and Illagers",
                   "Slaves work fast and carry light",
                   "Crossbows, mounted crossbowmen and torch-wielding Raiders",
                   "Rhino Ram and Mounted Catapult siege",
                   "Raids buildings for a little extra loot"],
         lines_vi=["Bộ tộc du mục do Pillager và Illager dẫn đầu",
                   "Slave làm việc nhanh, mang ít",
                   "Nỏ, kỵ nỏ và Raider cầm đuốc",
                   "Công thành bằng Tê Giác và máy bắn đá cơ động",
                   "Cướp nhẹ tài nguyên khi phá công trình"]),
]

for _c in CIVS:                      # Human / Nomad không có đồ của Horde, id cũ dùng chung, và đồ riêng của phe kia
    _extra = HORDE_ONLY + OLD_SHARED + (NOMAD_ONLY + ['cavalier', 'paladin'] if _c["id"] == "human" else HUMAN_ONLY)
    _c["lacks"] = list(_c["lacks"]) + [x for x in _extra if x not in _c["lacks"]]
CIVS.append(dict(id="horde", en="The Horde", vi="The Horde", color=0x5C7A2E, unique_en="Necromancer-Witch", unique_vi="Necromancer-Witch (Phù thủy gọi hồn)",
                 player=[], units=[], only=HORDE_HAS, playable=False, lacks=[], kit=[],
                 lines_en=["Witches have bound the monsters of the night to their will",
                           "Cheap, weak units that win through numbers and bad effects",
                           "Zombie Workers chop wood and fight; Witches drain gold from mines",
                           "Very weak defense, hard economy to manage"],
                 lines_vi=["Các Witch đã thu phục quái vật ban đêm bắt chúng nghe lệnh",
                           "Quân rẻ, yếu từng con, thắng nhờ số lượng và hiệu ứng xấu",
                           "Zombie Worker vừa chặt gỗ vừa chiến đấu; Witch hút vàng từ mỏ",
                           "Phòng thủ rất yếu, kinh tế khó điều chỉnh"]))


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
    "japanese": ["rocket_soldier", "hussar", "paladin", "camel_rider", "heavy_camel_rider", "siege_ram", "siege_onager", "bombard_cannon", "plate_barding_armor", "architecture",
                 "bombard_tower", "heresy", "herbal_medicine", "sappers", "crop_rotation", "stone_shaft_mining", "guilds"],
}
# v115: Oil Smithy (Siege Workshop) chỉ Britons có
SIEGE_UNIQUE = {"britons": ["oil_smithy"], "goths": ["wagon_laager"]}
# Highlander (Barracks, Imperial): nâng cấp riêng của Celts thay Champion; civ khác không có
# v425 QUY LUẬT HIỂN THỊ: dòng/đơn vị của civ THAY cho dòng chính phổ thông thì GHI ĐÈ ĐÚNG Ô của nó (không để ô gốc bị gạch X kèm một ô mới ở chỗ khác).
# Cặp (đơn vị bị thay, đơn vị thay thế); các ảnh tổng hợp (tt/units.py, tt/civ.py) và bảng hiển thị trong game đều theo bảng này.
REPLACES = [("champion", "highlander"), ("cavalier", "royal_saiones"), ("cavalry_archer", "mounted_crossbowman"), ("heavy_cavalry_archer", "heavy_mounted_crossbowman"),
            ("rocket_soldier", "ashigaru"), ("rocket_soldier", "huo_hu_gunner"), ("battering_ram", "fork_cart"), ("capped_ram", "heavy_fork_cart"),
            ("mounted_catapult", "rocket_cart"), ("onager", "heavy_rocket_cart"),
            # Vikings
            ("militia", "raider"), ("man_at_arms", "axe_raider"), ("long_swordsman", "bearded_axeman"), ("two_handed_swordsman", "great_axeman"), ("champion", "hirdman"),
            ("archer", "norse_bowman"), ("pillager", "hird_bowman"), ("arbalester", "marksman_of_the_hird"),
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

