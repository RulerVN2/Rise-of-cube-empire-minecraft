"""Civilization data (single source). Generate Civ.java + lang with tools/gen_civs.py.

player: bonuses on the player: (attribute, amount, kind) with kind "add" or "mult" (percent).
units : bonuses for the player's soldiers, selected by tag (see UnitType.tags). hp/dmg/speed are fractions (0.2 = +20%),
        armor added directly, range adds blocks, rate = percent faster firing (0.25 = 25% faster).
lacks : unit (training) / tech ids NOT in the civ's tech tree (checked against aoe2techtree data.json). Civs without this entry
        can't train / research them at the building.
kit   : items received once when first picking a civ (currently empty: no starting soldiers, for balance).
Economy bonuses done (v188): Britons (TC -50% wood, herder +25%), Mongols (hunters +40%), Franks (Castle -15%, Mill techs cost no food), Byzantines (Imperial -33%), Goths (game meat +20%).
Original AoE2:DE bonus sources: ageofnotes.com / wiki; the "player" part is our own Minecraft bonus (placeholder, adjustable).
"""

# ---- The Horde (third faction, the Witch tames monsters). HORDE_ONLY = every id ONLY this faction has; added to Human / Nomad `lacks`.
# HORDE_HAS = every id the Horde has (whitelist: ids not here the Horde does NOT have). Add ids per slice as mechanics are done.
HORDE_ONLY = ['witch_hut', 'crypt', 'swamp_nest', 'rite_of_the_swarm', 'rite_of_the_blight', 'rotwood_axes', 'bone_housing', 'skeleton_archer', 'husk', 'zombie_brute', 'witch', 'slime', 'slime_small', 'spider', 'cave_spider', 'creeper', 'corpse_wagon', 'serrated_bones', 'bone_plating', 'bone_arrowheads']
HUMAN_ONLY = ['swordman', 'field_medic', 'iron_golem']      # Human's own ids (Iron Golem added later)
NOMAD_ONLY = ['axeman', 'evoker', 'quick_charge', 'multishot', 'maiming']   # v562: RoN style enchants (Nomad Barracks techs)
OLD_SHARED = ['militia', 'man_at_arms', 'long_swordsman', 'monk', 'market', 'caravan', 'coinage', 'banking', 'guilds']   # v565: Market removed   # old shared ids: no faction uses them
HORDE_SHARED = ['town_center', 'house', 'lumber_camp', 'mill', 'barracks', 'stable', 'blacksmith', 'university', 'siege_workshop', 'villager']
HORDE_HAS = HORDE_ONLY + HORDE_SHARED

CIVS = [
    # Human faction (Villager). Temporarily uses old unit ids as placeholders: militia/man_at_arms/long_swordsman = Swordman, ashigaru = Musketeer,
    # rocket_soldier = Rocket Soldier, knight/cavalier/paladin = Cavalry, monk = Field Medic. No Iron Golem unit yet. Rename ids last.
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
    # Nomad faction (Pillager). Temporarily uses old unit ids as placeholders: militia/man_at_arms = Axeman, pillager = Pillager,
    # mounted_crossbowman, monk = Evoker, raider = Raider, battering_ram/capped_ram = Rhino Ram, mounted_catapult/onager = Mounted Catapult. Rename ids last.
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

for _c in CIVS:                      # Human / Nomad have no Horde things, old shared ids, or the other faction's own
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


# ---- v90: Castle + tower line + University techs (checked against aoe2techtree data.json: which civ lacks which id)
# Unique units only trainable at the right civ's Castle: other civs "lack" the unit and Elite upgrade.
UNIQUE = {"britons": "longbowman", "mongols": "mangudai", "franks": "throwing_axeman", "byzantines": "cataphract", "celts": "woad_raider", "chinese": "chu_ko_nu", "goths": "huskarl", "japanese": "samurai", "vikings": "berserk"}
# v111: each civ's unique techs (Castle, Imperial); others lack them. Steppe Lancer only Mongols (of these 4 civs).
UNIQUE_TECHS = {"britons": ["yeomen", "warwolf"], "mongols": ["yam_network", "drill"], "franks": ["ordonnance_companies", "chivalry"],
                "byzantines": ["greek_fire", "logistica"], "celts": ["stronghold", "furor_celtica"], "chinese": ["great_wall", "rocketry"], "goths": ["anarchy", "perfusion"], "japanese": ["yasama", "kataparuto"], "vikings": ["chieftains", "bogsveigar"]}
# Barracks / Archery Range / Stable techs absent (from memory of AoE2 DE, UNVERIFIED): Franks no Thumb Ring / Parthian,
# Britons no Parthian (no cavalry archers).
# Update 185872 (09/2026): Britons, Franks have Mounted Crossbowman instead of Cavalry Archer; Mongols, Byzantines keep Cavalry Archer.
# Cranequins (Imperial, replaces Parthian Tactics) only for civs with Mounted Crossbowman.
MIL_LACKS = {"britons": ["parthian_tactics", "steppe_lancer", "elite_steppe_lancer"],
             "mongols": ["mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins"],
             "franks": ["thumb_ring", "parthian_tactics", "steppe_lancer", "elite_steppe_lancer"],
             "byzantines": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "parthian_tactics"],   # v300: Byzantines lack Parthian Tactics
             # Celts (Update 185872): have Mounted Crossbowman, no Cavalry Archer / Heavy Cavalry Archer; lack Bloodlines, Bracer, Squires...
             "celts": ["cavalry_archer", "heavy_cavalry_archer", "parthian_tactics", "thumb_ring", "cranequins"],
             # Chinese (data.json): no Steppe Lancer / Mounted Crossbowman, Parthian Tactics, Cranequins
             "chinese": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "parthian_tactics"],
             # Goths (data.json): Cavalry Archer (no Mounted Crossbowman), no Steppe Lancer, Thumb Ring, Parthian Tactics
             "goths": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins", "thumb_ring", "parthian_tactics"],
             # Japanese (tech tree sent by the user): no Steppe Lancer; Cavalry Archer (no Mounted Crossbowman), has Thumb Ring + Parthian
             "japanese": ["steppe_lancer", "elite_steppe_lancer", "mounted_crossbowman", "heavy_mounted_crossbowman", "cranequins"],
             # Vikings (docs/CIV_VIKINGS.md): Mounted Crossbowman (no Cavalry Archer), no Steppe Lancer
             "vikings": ["steppe_lancer", "elite_steppe_lancer"]}
EXTRA_LACKS = {
    "britons": ["bombard_tower"],
    "mongols": ["architecture", "treadmill_crane", "arrowslits", "keep", "bombard_tower"],
    "franks": ["keep", "bombard_tower", "bloodlines"],   # v325: Franks lack Bloodlines
    "byzantines": ["masonry", "architecture", "siege_engineers", "sappers", "bloodlines"],   # v325: Byzantines lack Bloodlines
    "celts": ["champion"],      # Celts: Two-Handed Swordsman -> Highlander thay cho Champion
    "chinese": [],
    "goths": [],
    "vikings": [],
    # Japanese: lack Hussar, Paladin, Camels; Siege Ram, Siege Onager, Bombard Cannon; Plate Barding; Architecture, Heated Shot, Bombard Tower; Heresy, Herbal Medicine; Sappers; Crop Rotation, Stone Shaft Mining, Guilds
    "japanese": ["rocket_soldier", "hussar", "paladin", "camel_rider", "heavy_camel_rider", "siege_ram", "siege_onager", "bombard_cannon", "plate_barding_armor", "architecture",
                 "bombard_tower", "heresy", "herbal_medicine", "sappers", "crop_rotation", "stone_shaft_mining", "guilds"],
}
# v115: Oil Smithy (Siege Workshop) Britons only
SIEGE_UNIQUE = {"britons": ["oil_smithy"], "goths": ["wagon_laager"]}
# Highlander (Barracks, Imperial): Celts' own upgrade replacing Champion; other civs lack it
# v425 DISPLAY RULE: a civ's line/unit that REPLACES a common line OVERRIDES its exact SLOT (no crossed out original slot plus a new slot elsewhere).
# Pairs (replaced, replacement); composite images (tt/units.py, tt/civ.py) and the in-game view follow this table.
REPLACES = [("champion", "highlander"), ("cavalier", "royal_saiones"), ("cavalry_archer", "mounted_crossbowman"), ("heavy_cavalry_archer", "heavy_mounted_crossbowman"),
            ("rocket_soldier", "ashigaru"), ("rocket_soldier", "huo_hu_gunner"), ("battering_ram", "fork_cart"), ("capped_ram", "heavy_fork_cart"),
            ("mounted_catapult", "rocket_cart"), ("onager", "heavy_rocket_cart"),
            # Vikings
            ("militia", "raider"), ("man_at_arms", "axe_raider"), ("long_swordsman", "bearded_axeman"), ("two_handed_swordsman", "great_axeman"), ("champion", "hirdman"),
            ("archer", "norse_bowman"), ("pillager", "hird_bowman"), ("arbalester", "marksman_of_the_hird"),
            ("cannon_galleon", "catapult_galleon"), ("cannon_galleon", "dromon"), ("cannon_galleon", "lou_chuan"), ("fast_fire_ship", "dragon_ship")]
CIV_ONLY_UPGRADES = {"britons": ["watchman", "elite_watchman"], "japanese": ["ninja", "elite_ninja", "ashigaru", "taiko_drummer"], "celts": ["highlander", "carnyx_player"], "chinese": ["war_engineer", "fire_lancer", "elite_fire_lancer", "rocket_cart", "heavy_rocket_cart", "huo_hu_gunner", "fork_cart", "heavy_fork_cart", "lou_chuan", "dragon_ship"], "goths": ["royal_saiones", "camara"], "mongols": ["smoke_bomber"], "franks": ["oriflamme_bearer", "scara"], "vikings": ["longship", "elite_longship", "catapult_galleon"] + ['raider', 'axe_raider', 'bearded_axeman', 'great_axeman', 'hirdman', 'norse_bowman', 'hird_bowman', 'marksman_of_the_hird', 'berserk', 'elite_berserk'], "byzantines": ["xenon_hospital", "varangian_guard", "elite_varangian_guard", "dromon"]}
# v425: units with a main owner in CIV_ONLY_UPGRADES that other civs also have (not put in that civ's `lacks`): Vikings also have Varangian Guard
SHARED_UPGRADES = {"vikings": ["varangian_guard", "elite_varangian_guard"], "goths": ["dromon"]}   # Varangian Guard: Varangians, Vikings, Danes, Saxons, Byzantines (docs/VARANGIAN_GUARD_INFO.md); add new Norse civs here

# v427 Each civ's naval tech tree (docs/NAVAL_CIV_TREES.md, from the user). Heavy Warships lacking in Goths / Franks; Fast Fire Ship lacking in Celts / Chinese (Chinese have Dragon Ship);
# Cannon Galleon / Elite Cannon Galleon replaced by Dromon (Byzantines, Goths), Lou Chuan (Chinese), Catapult Galleon (Vikings); Demolition Ship not in the mod yet.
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

