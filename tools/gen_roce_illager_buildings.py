#!/usr/bin/env python3
"""ROCE: generate the Illager faction's buildings (using the old mod's *_nomad schematics) and register them everywhere needed.
Rerunnable: the Java class is always rewritten from table B; each registration is inserted only if missing (price lines replaced).
Use: python3 tools/gen_roce_illager_buildings.py
Display names per docs/BUILDING_NAMES.md (main branch). Default price equals the Villager faction's same kind building."""
import os, re
import nbtlib

R = 'src/main/java/com/solegendary/reignofnether/'
LANG = 'src/main/resources/assets/reignofnether/lang/en_us.json'
STRUCT = 'src/main/resources/data/reignofnether/structures/'
PKG = 'com.solegendary.reignofnether.building.buildings.illagers'

B = []


def b(**k):
    B.append(k)


# kind: capitol | prod | house | stockpile | farm | garrison
# cost = (food, wood, gold, pop); req = list of Buildings constants needed (all must be finished)
b(cls='GreatTent', id='great_tent', bname='Great Tent', display='Great Tent', struct='roce_town_center_nomad', kind='capitol',
  cost=(0, 350, 250, 10), hp=380, portrait='DARK_OAK_LOG', icon='minecraft:textures/block/dark_oak_log.png',
  prods=['SLAVE', 'RESEARCH_ROCE_SWIFT_LEGS', 'RESEARCH_ROCE_TENT_EXPANSION', 'RESEARCH_ROCE_LIGHT_PACKS'], req=[],
  tip1='The Illager capital: trains Slaves and takes in resources.', tip2='')
b(cls='IllagerTent', id='illager_tent', bname='Illager Tent', display='Tent', struct='roce_house_nomad', kind='house',
  cost=(0, 90, 0, 10), hp=125, portrait='GRAY_WOOL', icon='minecraft:textures/block/gray_wool.png',
  prods=[], req=['GREAT_TENT'], tip1='A tent that raises the population limit.', tip2='Requires a Great Tent.')
b(cls='IllagerStockpile', id='illager_stockpile', bname='Illager Stockpile', display='Storage Pit', struct='roce_lumber_camp_nomad', kind='stockpile',
  cost=None, hp=95, portrait='BARREL', icon='reignofnether:textures/icons/blocks/chest.png',
  prods=['RESEARCH_ROCE_TRIBAL_AXES', 'RESEARCH_ROCE_TRIBAL_PICKS'], req=['GREAT_TENT'], tip1='Slaves drop off wood, gold and food here.', tip2='Requires a Great Tent.')
b(cls='PotatoFarm', id='potato_farm', bname='Potato Farm', display='Potato Farm', struct='roce_potato_farm_illager', kind='farm',
  cost=(0, 150, 0, 0), hp=65, portrait='COMPOSTER', icon='minecraft:textures/item/potato.png',
  prods=[], req=['GREAT_TENT'], tip1='A potato field that Slaves harvest to collect food.', tip2='Requires a Great Tent.')
b(cls='WarCamp', id='war_camp', bname='War Camp', display='War Camp', struct='roce_barracks_nomad', kind='prod',
  cost=(0, 150, 0, 0), hp=150, portrait='SPRUCE_PLANKS', icon='minecraft:textures/block/dark_oak_planks.png',
  prods=['RAIDER', 'VINDICATOR', 'PILLAGER', 'RESEARCH_ROCE_PLUNDER', 'RESEARCH_ROCE_QUICK_CHARGE', 'RESEARCH_ROCE_MAIMING', 'RESEARCH_PILLAGER_CROSSBOWS'], req=['GREAT_TENT'],
  tip1='Trains Raiders, Vindicators and Pillagers.', tip2='Requires a Great Tent.')
b(cls='BeastPen', id='beast_pen', bname='Beast Pen', display='Beast Pen', struct='roce_stable_nomad', kind='prod',
  cost=(0, 150, 50, 0), hp=150, portrait='HAY_BLOCK', icon='minecraft:textures/block/hay_block_side.png',
  prods=['MOUNTED_CROSSBOWMAN', 'CAMEL_RIDER'], req=['GREAT_TENT'], tip1='Trains Mounted Crossbowmen and Camel Riders.',
  tip2='Requires a Great Tent.')
b(cls='ShamanHut', id='shaman_hut', bname='Shaman Hut', display='Shaman Hut', struct='roce_university_nomad', kind='prod',
  cost=(0, 275, 125, 0), hp=200, portrait='BOOKSHELF', icon='minecraft:textures/block/bookshelf.png',
  prods=['EVOKER', 'WINDCALLER', 'RESEARCH_EVOKER_VEXES', 'RESEARCH_UPGRADED_WINDCALLERS', 'RESEARCH_ROCE_VIGOR', 'RESEARCH_ROCE_ZEAL'], req=['WAR_CAMP'],
  tip1='Trains Evokers and Windcallers and researches their magic.', tip2='Requires a War Camp.')
b(cls='SiegeCamp', id='siege_camp', bname='Siege Camp', display='Siege Camp', struct='roce_siege_workshop_nomad', kind='prod',
  cost=(0, 150, 100, 0), hp=200, portrait='OAK_LOG', icon='minecraft:textures/block/oak_log.png',
  prods=['MOUNTED_CATAPULT', 'AIRSHIP', 'RESEARCH_ROCE_FIRE_POTS', 'RESEARCH_ROCE_HEAVY_STONES', 'RESEARCH_ROCE_IRON_BINDINGS'], req=['WAR_CAMP'], tip1='Builds Mounted Catapults and Airships.', tip2='Requires a War Camp.')
b(cls='ForgeTent', id='forge_tent', bname='Forge Tent', display='Forge Tent', struct='roce_blacksmith_nomad', kind='prod',
  cost=(0, 100, 150, 0), hp=300, portrait='SMITHING_TABLE', icon='minecraft:textures/block/smithing_table_front.png',
  prods=['RESEARCH_ROCE_HONED_AXES', 'RESEARCH_ROCE_HIDE_ARMOR', 'RESEARCH_ROCE_BOLT_TIPS', 'RESEARCH_ROCE_BEAST_PLATING'], req=['WAR_CAMP'], tip1='The Illager forge, needed for the Woodland Mansion.', tip2='Requires a War Camp.')
b(cls='LootMarket', id='loot_market', bname='Loot Market', display='Loot Market', struct='roce_mill_nomad', kind='prod', dropoff=True,
  cost=(0, 75, 75, 0), hp=200, portrait='BARREL', icon='minecraft:textures/block/barrel_side.png',
  prods=[], req=['WAR_CAMP'], tip1='Where the Illagers trade their loot. Slaves drop off resources here, and destroying an enemy building pays you 15% of its cost.', tip2='Requires a War Camp.')
b(cls='WoodlandMansion', id='woodland_mansion', bname='Woodland Mansion', display='Woodland Mansion', struct='roce_keep_nomad', kind='prod',
  cost=(0, 400, 300, 0), hp=800, portrait='DARK_OAK_PLANKS', icon='minecraft:textures/block/dark_oak_planks.png',
  prods=['NORDIC_TROOPS', 'RAVAGER', 'WAR_BEAR', 'RESEARCH_RAVAGER_CAVALRY'], req=['SHAMAN_HUT', 'WAR_CAMP', 'FORGE_TENT'],
  tip1='The Illager stronghold: trains Nordic Troops, Ravagers and War Bears.', tip2='Requires a Shaman Hut, a War Camp and a Forge Tent.')
b(cls='Outpost', id='outpost', bname='Outpost', display='Outpost', struct='roce_watch_tower_nomad', kind='garrison',
  cost=(0, 100, 75, 0), hp=240, portrait='DARK_OAK_LOG', icon='minecraft:textures/block/cobblestone.png',
  prods=[], req=['GREAT_TENT'], tip1='A wooden lookout. Units inside get longer range.', tip2='Requires a Great Tent.')
b(cls='FortifiedOutpost', id='fortified_outpost', bname='Fortified Outpost', display='Fortified Outpost', struct='roce_guard_tower_nomad', kind='garrison',
  cost=(0, 150, 100, 0), hp=360, portrait='STONE_BRICKS', icon='minecraft:textures/block/stone_bricks.png',
  prods=[], req=['WAR_CAMP'], tip1='A taller, tougher stone tower that garrisons 5 units.', tip2='Requires a War Camp.')

SLOTS = ['abilitySlot%d' % i for i in range(1, 11)]


def structure_info(name):
    f = nbtlib.load(STRUCT + name + '.nbt')
    pal = [str(p['Name']).split(':')[1].upper() for p in f['palette']]
    blocks = [(int(x['pos'][0]), int(x['pos'][1]), int(x['pos'][2]), pal[int(x['state'])]) for x in f['blocks']]
    solid = [x for x in blocks if x[3] not in ('AIR', 'CAVE_AIR', 'WATER', 'STRUCTURE_VOID')]
    ymin = min(x[1] for x in solid)
    from collections import Counter
    low = Counter(x[3] for x in solid if x[1] == ymin).most_common(3)
    return [n for n, _ in low], blocks, [int(v) for v in f['size']]


def garrison_positions(blocks, size):
    """entry = standing spot on the highest floor near the middle column, exit = ground in front of the middle."""
    occ = {(x, y, z): n for x, y, z, n in blocks if n not in ('AIR', 'CAVE_AIR')}
    cx, cz = size[0] // 2, size[2] // 2
    best = None
    for y in range(size[1] - 1, 0, -1):
        for dx, dz in [(0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1), (1, -1), (-1, 1)]:
            x, z = cx + dx, cz + dz
            if (x, y - 1, z) in occ and (x, y, z) not in occ and (x, y + 1, z) not in occ:
                best = (x, y, z)
                break
        if best:
            break
    return best or (cx, size[1] - 1, cz), (cx, 1, cz)


def req_lambda(req):
    if not req:
        return '() -> true'
    return '() -> ' + ' && '.join('BuildingClientEvents.hasFinishedBuilding(Buildings.%s)' % r for r in req) + ' ||\n                        ResearchClient.hasCheat("modifythephasevariance")'


def icon_rl(s):
    ns, path = s.split(':')
    return 'ResourceLocation.fromNamespaceAndPath("%s", "%s")' % (ns, path)


def java(u):
    up = u['id'].upper()
    start, blocks, size = structure_info(u['struct'])
    kind = u['kind']
    base = {'capitol': 'ProductionBuilding', 'prod': 'ProductionBuilding', 'house': 'Building', 'stockpile': 'AbstractStockpile',
            'farm': 'AbstractFarm', 'garrison': 'Building'}[kind]
    impl = ' implements GarrisonableBuildingAddon' if kind == 'garrison' else ''
    if kind == 'stockpile':
        ctor = 'super(structureName);'
        costDecl = '    public final static ResourceCost cost = ResourceCosts.STOCKPILE;\n'
    else:
        ctor = 'super(structureName, cost, %s);' % ('true' if kind == 'capitol' else 'false')
        costDecl = '    public final static ResourceCost cost = ResourceCosts.%s;\n' % up
    body = []
    body.append('this.name = buildingName;')
    body.append('this.portraitBlock = Blocks.%s;' % u['portrait'])
    body.append('this.icon = %s;' % icon_rl(u['icon']))
    body.append('this.maxHealth = %.1fd;' % u['hp'])
    if u.get('dropoff'):
        body.append('this.canAcceptResources = true; // old mod Mill: workers drop off food here')
    if kind == 'capitol':
        body.append('this.buildTimeModifier = 0.328f; // like the Town Center: 60 s with 3 workers')
        body.append('this.canAcceptResources = true;')
    if kind == 'house':
        body.append('this.buildTimeModifier = 0.8f;')
    if kind == 'farm':
        body.append('this.explodeChance = 0;')
    for s in start:
        body.append('this.startingBlockTypes.add(Blocks.%s);' % s)
    i = 2 if kind == 'stockpile' else 0   # AbstractStockpile already uses slots 1 and 2
    for p in u['prods']:
        body.append('this.productions.add(ProductionItems.%s, Keybindings.%s);' % (p, SLOTS[i]))
        i += 1
    if kind == 'garrison':
        body.append('setActiveAddon(GarrisonableBuildingAddon.class, this, true);')
    body = '\n'.join('        ' + x for x in body)

    tips = ['Component.translatable("buildings.reignofnether.%s").withStyle(Style.EMPTY.withBold(true)).getVisualOrderText()' % u['id']]
    if kind == 'farm':
        tips.append('Component.translatable("buildings.reignofnether.%s.tooltip0", cost.wood, ResourceCosts.REPLANT_WOOD_COST).withStyle(MyRenderer.iconStyle).getVisualOrderText()' % u['id'])
    else:
        tips.append('ResourceCosts.getFormattedCost(cost)')
    if kind in ('capitol', 'house'):
        tips.append('ResourceCosts.getFormattedPop(cost)')
    tips.append('fcs("")')
    tips.append('Component.translatable("buildings.reignofnether.%s.tooltip1").getVisualOrderText()' % u['id'])
    if u['tip2']:
        tips.append('Component.translatable("buildings.reignofnether.%s.tooltip2").getVisualOrderText()' % u['id'])
    tips = ',\n                        '.join(tips)

    extra = ''
    if kind == 'garrison':
        entry, exitp = garrison_positions(blocks, size)
        extra = '''
    public int getAttackRange() { return 24; }

    public int getExternalAttackRangeBonus() { return 10; }

    @Override
    public BlockPos getEntryPosition(BuildingPlacement placement) {
        return placement.originPos.offset(BuildingUtils.rotatePos(new BlockPos(%d, %d, %d), placement.rotation));
    }

    @Override
    public BlockPos getExitPosition(BuildingPlacement placement) {
        return placement.originPos.offset(BuildingUtils.rotatePos(new BlockPos(%d, %d, %d), placement.rotation));
    }

    @Override
    public int getCapacity() { return %d; }

    public boolean canDestroyBlock(BlockPos relativeBp, BuildingPlacement placement) {
        return relativeBp.getY() < %d;
    }
''' % (entry + exitp + (5 if u['id'] == 'fortified_outpost' else 3, entry[1] - 1))

    return '''package %(pkg)s;

import com.solegendary.reignofnether.api.ReignOfNetherRegistries;
import com.solegendary.reignofnether.building.*;
import com.solegendary.reignofnether.building.addon.GarrisonableBuildingAddon;
import com.solegendary.reignofnether.building.buildings.shared.AbstractFarm;
import com.solegendary.reignofnether.building.buildings.shared.AbstractStockpile;
import com.solegendary.reignofnether.building.production.ProductionBuilding;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.keybinds.Keybinding;
import com.solegendary.reignofnether.keybinds.Keybindings;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.resources.ResourceCost;
import com.solegendary.reignofnether.resources.ResourceCosts;
import com.solegendary.reignofnether.util.MyRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import static com.solegendary.reignofnether.util.MiscUtil.fcs;

/** ROCE (Illager): %(display)s. Generated by tools/gen_roce_illager_buildings.py; schematic %(struct)s from the old mod. */
public class %(cls)s extends %(base)s%(impl)s {

    public final static String buildingName = "%(bname)s";
    public final static String structureName = "%(struct)s";
%(costDecl)s
    public %(cls)s() {
        %(ctor)s
%(body)s
    }

    public BuildingPlaceButton getBuildButton(Keybinding hotkey) {
        return new BuildingPlaceButton(
                Component.translatable("buildings.reignofnether.%(id)s").getString(),
                %(icon)s,
                hotkey,
                () -> BuildingClientEvents.getBuildingToPlace() == Buildings.%(up)s,
                () -> false,
                %(req)s,
                List.of(
                        %(tips)s
                ),
                this
        );
    }
%(extra)s}
''' % dict(pkg=PKG, display=u['display'], struct=u['struct'], cls=u['cls'], base=base, impl=impl, bname=u['bname'],
           costDecl=costDecl, ctor=ctor, body=body, id=u['id'], icon=icon_rl(u['icon']), up=up, req=req_lambda(u['req']),
           tips=tips, extra=extra)


def patch(path, anchor, text, key=None, after=True):
    s = open(path, encoding='utf-8').read()
    if (key or text.strip()) in s:
        return
    i = s.index(anchor)
    if after:
        i += len(anchor)
    s = s[:i] + text + s[i:]
    open(path, 'w', encoding='utf-8').write(s)


def set_line(path, pattern, line, anchor):
    s = open(path, encoding='utf-8').read()
    m = re.search(pattern, s)
    if m:
        s = s[:m.start()] + line + s[m.end():]
        open(path, 'w', encoding='utf-8').write(s)
    else:
        patch(path, anchor, line)


def lang(u):
    import json
    s = open(LANG, encoding='utf-8').read()
    j = json.loads(s)
    keys = {'buildings.reignofnether.%s' % u['id']: u['display'],
            'buildings.reignofnether.%s.tooltip1' % u['id']: u['tip1']}
    if u['tip2']:
        keys['buildings.reignofnether.%s.tooltip2' % u['id']] = u['tip2']
    if u['kind'] == 'farm':
        keys['buildings.reignofnether.%s.tooltip0' % u['id']] = '  %d  +  %d  per  crop  planted'
    add = ''.join('    %s: %s,\n' % (json.dumps(k), json.dumps(v)) for k, v in keys.items() if k not in j)
    for k, v in keys.items():
        if k in j and j[k] != v:
            s = s.replace('%s: %s' % (json.dumps(k), json.dumps(j[k], ensure_ascii=False)), '%s: %s' % (json.dumps(k), json.dumps(v)))
    if add:
        i = s.index('{') + 1
        s = s[:i] + '\n' + add.rstrip('\n').rstrip(',') + ',' + s[i:]
    open(LANG, 'w', encoding='utf-8').write(s)


def main():
    os.makedirs(R + 'building/buildings/illagers', exist_ok=True)
    for u in B:
        up = u['id'].upper()
        open(R + 'building/buildings/illagers/%s.java' % u['cls'], 'w').write(java(u))
        patch(R + 'building/Buildings.java', '    public static final Stable STABLE = ',
              '    public static final %s.%s %s = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "%s"), new %s.%s());\n' % (PKG, u['cls'], up, u['id'], PKG, u['cls']),
              key=' %s = register(' % up, after=False)
        patch(R + 'building/BuildingSaveData.java', '            case Stable.buildingName -> building = Buildings.STABLE;\n',
              '            case %s.%s.buildingName -> building = Buildings.%s;\n' % (PKG, u['cls'], up))
        if u['cost'] is not None:
            f, w, g, pop = u['cost']
            patch(R + 'resources/ResourceCosts.java', '    public static final ResourceCost STABLE = new ResourceCost(ID, "STABLE");\n',
                  '    public static final ResourceCost %s = new ResourceCost(ID, "%s");\n' % (up, up))
            patch(R + 'resources/ResourceCosts.java', '        STABLE.bakeValues(ReignOfNetherCommonConfigs.BuildingCosts.STABLE);\n',
                  '        %s.bakeValues(ReignOfNetherCommonConfigs.BuildingCosts.%s);\n' % (up, up))
            cfg = R + 'config/ReignOfNetherCommonConfigs.java'
            patch(cfg, '        BuildingCosts.STABLE.define(BUILDER);\n', '        BuildingCosts.%s.define(BUILDER);\n' % up)
            set_line(cfg, r'        public static final ResourceCostConfigEntry %s = ResourceCostConfigEntry\.Building\([^\n]*\n' % up,
                     '        public static final ResourceCostConfigEntry %s = ResourceCostConfigEntry.Building(%d,%d,%d, %d, ResourceCosts.%s, "%s Config");\n' % (up, f, w, g, pop, up, u['display']),
                     '        public static final ResourceCostConfigEntry STABLE = ResourceCostConfigEntry.Building(0,150,50, 0, ResourceCosts.STABLE, "Stable Config");\n')
        lang(u)
    print('ok', len(B))


if __name__ == '__main__':
    main()
