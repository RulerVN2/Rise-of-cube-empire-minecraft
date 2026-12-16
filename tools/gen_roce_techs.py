#!/usr/bin/env python3
"""ROCE: đưa công nghệ của mod cũ (legacy/.../tech/Techs.java, tên và mô tả trong lang tech.aoe2.*) sang hệ nghiên cứu của RoN.
Mỗi công nghệ = một RoceResearch (research/researchItems/RoceResearch.java), hiệu ứng ở roce/RoceTech.java.
Chạy lại được. Dùng: python3 tools/gen_roce_techs.py
Giá (lương thực, gỗ, vàng, giây) theo Techs.java (mod cũ không có lương thực nên lương thực = 0).
Công nghệ của Illager gắn vào công trình qua bảng của tools/gen_roce_illager_buildings.py (chạy lại script đó sau script này)."""
import json, re

R = 'src/main/java/com/solegendary/reignofnether/'
LANG = 'src/main/resources/assets/reignofnether/lang/en_us.json'

# id, name, description, (food, wood, gold, seconds), icon, building class (Villager: file under buildings/villagers; Illager: class of the generator), requires
T = [
    # Villager
    ('sharpened_axes', 'Sharpened Axes', 'Villagers chop wood 25% faster.', (0, 250, 125, 60), 'minecraft:textures/item/iron_axe.png', 'V:OakStockpile', None),
    ('deep_picks', 'Deep Picks', 'Villagers mine gold 25% faster.', (0, 250, 200, 60), 'minecraft:textures/item/iron_pickaxe.png', 'V:OakStockpile', None),
    ('heavy_satchels', 'Heavy Satchels', 'Villagers carry 50% more.', (0, 250, 125, 60), 'minecraft:textures/item/bundle.png', 'V:TownCentre', None),
    ('civil_guard', 'Civil Guard', 'Villagers: +12 health and +1 armor.', (0, 250, 250, 80), 'minecraft:textures/item/iron_helmet.png', 'V:TownCentre', None),
    ('blades', 'Blades', 'Infantry and cavalry: +1 melee attack.', (0, 0, 250, 80), 'minecraft:textures/item/iron_sword.png', 'V:Blacksmith', None),
    ('plating', 'Plating', 'Infantry: +1 armor.', (0, 0, 250, 80), 'minecraft:textures/item/iron_chestplate.png', 'V:Blacksmith', None),
    ('gunpowder', 'Gunpowder', 'Musketeers, Rocket Soldiers and Boomhand Gunners: +0.5 projectile damage.', (0, 0, 500, 120), 'minecraft:textures/item/gunpowder.png', 'V:Blacksmith', None),
    ('rapid_training', 'Rapid Training', 'Units train 20% faster.', (0, 250, 250, 80), 'minecraft:textures/item/feather.png', 'V:Barracks', None),
    ('siege_ordnance', 'Siege Ordnance', 'Cannons: +3 damage to buildings.', (0, 500, 500, 120), 'minecraft:textures/item/fire_charge.png', 'V:WarWorkshop', None),
    ('reinforced_frame', 'Reinforced Frame', 'Cannons: +25% health.', (0, 375, 250, 90), 'minecraft:textures/item/iron_ingot.png', 'V:WarWorkshop', None),
    ('arcane_focus', 'Arcane Focus', 'Wizards cast 25% faster.', (0, 250, 300, 90), 'minecraft:textures/item/amethyst_shard.png', 'V:Library', None),
    ('arcane_surge', 'Arcane Surge', 'Wizards deal 25% more damage.', (0, 250, 300, 90), 'minecraft:textures/item/glowstone_dust.png', 'V:Library', None),
    ('breaching', 'Breaching', "Melee hits weaken the target's armor, so it takes 20% more damage for 5 seconds.", (0, 250, 300, 90), 'minecraft:textures/item/flint.png', 'V:Library', None),
    ('fortifying', 'Fortifying', 'Soldiers slowly gain absorption health, up to 6.', (0, 250, 300, 90), 'minecraft:textures/item/golden_apple.png', 'V:Library', None),
    ('drill_training', 'Drill Training', 'Militia called by Call to Arms get +12 health and +1 armor.', (0, 250, 250, 80), 'minecraft:textures/item/leather_chestplate.png', 'V:GovernorCenter', None),
    # Illager
    ('tribal_axes', 'Tribal Axes', 'Slaves chop wood 25% faster.', (0, 250, 125, 60), 'minecraft:textures/item/stone_axe.png', 'I:IllagerStockpile', None),
    ('tribal_picks', 'Tribal Picks', 'Slaves mine gold 25% faster.', (0, 250, 200, 60), 'minecraft:textures/item/stone_pickaxe.png', 'I:IllagerStockpile', None),
    ('swift_legs', 'Swift Legs', 'Slaves run 10% faster.', (0, 200, 125, 60), 'minecraft:textures/item/leather_boots.png', 'I:GreatTent', None),
    ('tent_expansion', 'Tent Expansion', '+10 population capacity.', (0, 375, 125, 80), 'minecraft:textures/block/white_wool.png', 'I:GreatTent', None),
    ('light_packs', 'Light Packs', 'Units cost 10% less.', (0, 250, 250, 80), 'minecraft:textures/item/leather.png', 'I:GreatTent', None),
    ('honed_axes', 'Honed Axes', 'Infantry and cavalry: +1 melee attack.', (0, 0, 250, 80), 'minecraft:textures/item/iron_axe.png', 'I:ForgeTent', None),
    ('hide_armor', 'Hide Armor', 'Infantry: +1 armor.', (0, 0, 250, 80), 'minecraft:textures/item/leather_chestplate.png', 'I:ForgeTent', None),
    ('bolt_tips', 'Bolt Tips', 'Pillagers and Mounted Crossbowmen: +0.5 damage and +2 blocks range.', (0, 0, 250, 80), 'minecraft:textures/item/arrow.png', 'I:ForgeTent', None),
    ('beast_plating', 'Beast Plating', 'Cavalry: +1 armor.', (0, 0, 300, 90), 'minecraft:textures/item/iron_horse_armor.png', 'I:ForgeTent', None),
    ('vigor', 'Vigor', 'Evokers and Windcallers attack 25% faster.', (0, 250, 300, 90), 'minecraft:textures/item/sugar.png', 'I:ShamanHut', None),
    ('zeal', 'Zeal', 'Evokers and Windcallers deal 25% more damage.', (0, 250, 300, 90), 'minecraft:textures/item/blaze_powder.png', 'I:ShamanHut', None),
    ('fire_pots', 'Fire Pots', 'Mounted Catapult stones burn their targets.', (0, 375, 250, 90), 'minecraft:textures/item/fire_charge.png', 'I:SiegeCamp', None),
    ('heavy_stones', 'Heavy Stones', 'Mounted Catapults: +2 damage to buildings.', (0, 400, 400, 110), 'minecraft:textures/block/cobblestone.png', 'I:SiegeCamp', None),
    ('iron_bindings', 'Iron Bindings', 'Mounted Catapults: +25% health.', (0, 375, 250, 90), 'minecraft:textures/item/chain.png', 'I:SiegeCamp', None),
    ('plunder', 'Plunder', 'Defeating an enemy unit earns 3 gold.', (0, 250, 375, 90), 'minecraft:textures/item/gold_nugget.png', 'I:WarCamp', None),
    ('quick_charge', 'Quick Charge', 'Pillagers and Mounted Crossbowmen reload 15% faster.', (0, 200, 250, 80), 'minecraft:textures/item/crossbow_standby.png', 'I:WarCamp', None),
    # The Horde (Bone Pit)
    ('serrated_bones', 'Serrated Bones', 'Infantry and cavalry: +1 melee attack.', (0, 0, 250, 80), 'minecraft:textures/item/bone.png', 'H:BonePit', None),
    ('bone_plating', 'Bone Plating', 'Infantry: +1 armor.', (0, 0, 250, 80), 'minecraft:textures/item/bone_meal.png', 'H:BonePit', None),
    ('bone_arrowheads', 'Bone Arrowheads', 'Skeletons, Strays and other ranged units: +0.5 projectile damage and +2 blocks range.', (0, 0, 250, 80), 'minecraft:textures/item/arrow.png', 'H:BonePit', None),
    ('plague_cloud', 'Plague Cloud', 'Corpse Wagon shots leave a poison cloud for 8 seconds (radius 3). It poisons only enemies. Undead are immune.', (0, 300, 250, 90), 'minecraft:textures/item/spider_eye.png', 'H:BlightForge', None),
    # The Horde, more (old mod): placed by hand in SpruceStockpile / HauntedHouse
    ('rotwood_axes', 'Rotwood Axes', 'Zombie Workers chop wood 20% faster.', (0, 250, 125, 60), 'minecraft:textures/item/stone_axe.png', 'X:SpruceStockpile', None),
    ('bone_housing', 'Haunted Housing', '+10 population capacity.', (0, 375, 125, 80), 'minecraft:textures/item/bone_meal.png', 'X:HauntedHouse', None),
    # Nether (old mod): placed by hand in CentralPortal / HoglinStables
    ('charred_axes', 'Charred Axes', 'Grunts chop wood 25% faster.', (0, 250, 125, 60), 'minecraft:textures/item/golden_axe.png', 'X:CentralPortal', None),
    ('gilded_picks', 'Gilded Picks', 'Grunts mine gold 25% faster.', (0, 250, 200, 60), 'minecraft:textures/item/golden_pickaxe.png', 'X:CentralPortal', None),
    ('nether_housing', 'Nether Housing', '+10 population capacity.', (0, 375, 125, 80), 'minecraft:textures/block/nether_bricks.png', 'X:CentralPortal', None),
    ('fungus_feed', 'Fungus Feed', 'Hoglins: +15 health.', (0, 300, 250, 80), 'minecraft:textures/block/red_mushroom.png', 'X:HoglinStables', None),
    ('maiming', 'Maiming', 'Vindicators and Raiders slow the enemy they hit for 3 seconds.', (0, 250, 375, 90), 'minecraft:textures/block/cobweb.png', 'I:WarCamp', None),
]
# old mod "Multishot" = RoN's own Multishot Crossbows (Pillagers fire 3 bolts): put in the War Camp after Quick Charge, at the old price
MULTISHOT = ('RESEARCH_PILLAGER_CROSSBOWS', (0, 375, 375, 100))


def C(id): return 'RESEARCH_ROCE_' + id.upper()


def rd(p): return open(R + p, encoding='utf-8').read()
def wr(p, s): open(R + p, 'w', encoding='utf-8').write(s)


def ins_after(p, anchor, text, once_check):
    s = rd(p)
    if once_check in s: return
    i = s.index(anchor); j = s.index('\n', i) + 1
    wr(p, s[:j] + text + s[j:])


def set_cfg(const, f, w, g, sec, label):
    p = 'config/ReignOfNetherCommonConfigs.java'
    s = rd(p)
    line = '        public static final ResourceCostConfigEntry %s = ResourceCostConfigEntry.Research(%d,%d,%d, %d, ResourceCosts.%s, "%s Research Config");\n' % (const, f, w, g, sec, const, label)
    pat = r'        public static final ResourceCostConfigEntry %s = [^\n]*\n' % const
    if re.search(pat, s):
        s = re.sub(pat, lambda m: line, s, count=1)
    else:
        a = s.index('        public static final ResourceCostConfigEntry RESEARCH_EVOKER_VEXES = ')
        s = s[:a] + line + s[a:]
    wr(p, s)


def villager_building(cls, const):
    p = 'building/buildings/villagers/%s.java' % cls
    s = rd(p)
    if 'ProductionItems.%s,' % const in s: return
    used = set(int(x) for x in re.findall(r'Keybindings\.abilitySlot(\d+)', s))
    if cls == 'OakStockpile': used |= {1, 2}         # AbstractStockpile: Resource Capacity, Item Backpacks
    free = [i for i in range(1, 11) if i not in used]
    if free:
        key = 'abilitySlot%d' % free[0]
    else:                                             # full row (Library): use the next free hotkey
        usedh = set(int(x) for x in re.findall(r'Keybindings\.hotkey(\d+)', s))
        key = 'hotkey%d' % next(i for i in range(1, 11) if i not in usedh)
    line = '        this.productions.add(ProductionItems.%s, Keybindings.%s); // ROCE tech (tools/gen_roce_techs.py)\n' % (const, key)
    adds = list(re.finditer(r'        this\.productions\.add\([^\n]*\n', s))
    if adds:
        i = adds[-1].end()
    else:
        m = re.search(r'        this\.maxHealth = [^\n]*\n', s)
        i = m.end()
    s = s[:i] + line + s[i:]
    for imp in ['import com.solegendary.reignofnether.building.production.ProductionItems;', 'import com.solegendary.reignofnether.keybinds.Keybindings;']:
        if imp not in s:
            s = s.replace('\nimport ', '\n' + imp + '\nimport ', 1)
    wr(p, s)


lang = {}
illager = {}
horde = {}
for (id, name, desc, (f, w, g, sec), icon, b, req) in T:
    const = C(id)
    ns, path = icon.split(':')
    ins_after('building/production/ProductionItems.java', 'public static final ResearchEvokerVexes RESEARCH_EVOKER_VEXES = ',
              '    public static final com.solegendary.reignofnether.research.researchItems.RoceResearch %s = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "%s"), new com.solegendary.reignofnether.research.researchItems.RoceResearch("%s", "%s", ResourceCosts.%s, ResourceLocation.fromNamespaceAndPath("%s", "%s"), null));\n' % (const, id, id, name, const, ns, path),
              ' %s = register(' % const)
    ins_after('resources/ResourceCosts.java', 'public static final ResourceCost RESEARCH_EVOKER_VEXES = ', '    public static final ResourceCost %s = new ResourceCost(ID, "%s");\n' % (const, const), 'ResourceCost %s =' % const)
    ins_after('resources/ResourceCosts.java', 'RESEARCH_EVOKER_VEXES.bakeValues(', '        %s.bakeValues(ReignOfNetherCommonConfigs.ResearchCosts.%s);\n' % (const, const), '%s.bakeValues' % const)
    ins_after('config/ReignOfNetherCommonConfigs.java', 'ResearchCosts.RESEARCH_EVOKER_VEXES.define(BUILDER);', '        ResearchCosts.%s.define(BUILDER);\n' % const, 'ResearchCosts.%s.define' % const)
    set_cfg(const, f, w, g, sec, name)
    lang['research.reignofnether.%s' % id] = name
    lang['research.reignofnether.%s.tooltip1' % id] = desc
    side, cls = b.split(':')
    if side == 'V':
        villager_building(cls, const)
    elif side == 'X':
        pass
    elif side == 'H':
        horde.setdefault(cls, []).append(const)
    else:
        illager.setdefault(cls, []).append(const)

set_cfg(MULTISHOT[0], *MULTISHOT[1], 'Pillager Crossbows')
illager.setdefault('WarCamp', []).append(MULTISHOT[0])

# Illager buildings: extend the prods lists of the building generator table
p = 'tools/gen_roce_illager_buildings.py'
s = open(p, encoding='utf-8').read()
for cls, consts in illager.items():
    m = re.search(r"b\(cls='%s'.*?prods=\[([^\]]*)\]" % cls, s, re.S)
    cur = [x.strip().strip("'") for x in m.group(1).split(',') if x.strip()]
    new = cur + [c for c in consts if c not in cur]
    s = s[:m.start(1)] + ', '.join("'%s'" % x for x in new) + s[m.end(1):]
open(p, 'w', encoding='utf-8').write(s)

p = 'tools/gen_roce_horde_buildings.py'
s = open(p, encoding='utf-8').read()
for cls, consts in horde.items():
    m = re.search(r"b\(cls='%s'.*?prods=\[([^\]]*)\]" % cls, s, re.S)
    cur = [x.strip().strip("'") for x in m.group(1).split(',') if x.strip()]
    new = cur + [c for c in consts if c not in cur]
    s = s[:m.start(1)] + ', '.join("'%s'" % x for x in new) + s[m.end(1):]
open(p, 'w', encoding='utf-8').write(s)

s = open(LANG, encoding='utf-8').read()
for k, v in lang.items():
    vv = json.dumps(v, ensure_ascii=False)
    pat = re.compile(r'^    "%s": .*?,?$' % re.escape(k), re.M)
    if pat.search(s):
        s = pat.sub(lambda m: '    "%s": %s%s' % (k, vv, ',' if m.group(0).rstrip().endswith(',') else ''), s, 1)
    else:
        i = s.index('{') + 1
        s = s[:i] + '\n    "%s": %s,' % (k, vv) + s[i:]
json.loads(s)
open(LANG, 'w', encoding='utf-8').write(s)
print('ok', len(T), 'techs;', ', '.join('%s +%d' % (k, len(v)) for k, v in illager.items()))
