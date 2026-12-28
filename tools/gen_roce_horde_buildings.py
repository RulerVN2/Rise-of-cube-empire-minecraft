#!/usr/bin/env python3
"""ROCE: generate The Horde's buildings (using the old mod's *_horde schematics) and register them everywhere needed.
Rerunnable: the Java class is always rewritten from table B; each registration is inserted only if missing (price lines replaced).
Use: python3 tools/gen_roce_horde_buildings.py
Display names per docs/BUILDING_NAMES.md (main branch). Default price equals the Villager faction's same kind building."""
import os, re
import nbtlib

R = 'src/main/java/com/solegendary/reignofnether/'
LANG = 'src/main/resources/assets/reignofnether/lang/en_us.json'
STRUCT = 'src/main/resources/data/reignofnether/structures/'
PKG = 'com.solegendary.reignofnether.building.buildings.monsters'

B = []


def b(**k):
    B.append(k)


# kind: prod (the only kind used by The Horde here)
b(cls='BrewStation', id='brew_station', bname='Brew Station', display='Brew Station', struct='roce_mill_horde', kind='prod', dropoff=True,
  cost=(0, 75, 75, 0), hp=200, portrait='BREWING_STAND', icon='minecraft:textures/item/brewing_stand.png',
  prods=[], req=['GRAVEYARD'], tip1="The Horde's brewery: workers drop off resources here and the harmful effects of your Horde units last 10% longer.", tip2='Requires a Graveyard.')
b(cls='BonePit', id='bone_pit', bname='Bone Pit', display='Bone Pit', struct='roce_blacksmith_horde', kind='prod',
  cost=(0, 100, 150, 0), hp=300, portrait='BONE_BLOCK', icon='minecraft:textures/block/bone_block_side.png',
  prods=['RESEARCH_ROCE_SERRATED_BONES', 'RESEARCH_ROCE_BONE_PLATING', 'RESEARCH_ROCE_BONE_ARROWHEADS'], req=['GRAVEYARD'], tip1="The Horde's forge: researches bone weapons and armour.", tip2='Requires a Graveyard.')
b(cls='BlightForge', id='blight_forge', bname='Blight Forge', display='Blight Forge', struct='roce_siege_workshop_horde', kind='prod',
  cost=(0, 150, 100, 0), hp=200, portrait='CAULDRON', icon='minecraft:textures/block/cauldron_side.png',
  prods=['CORPSE_WAGON', 'RESEARCH_ROCE_PLAGUE_CLOUD'], req=['GRAVEYARD'], tip1='Builds Corpse Wagons.', tip2='Requires a Graveyard.')
b(cls='SwampNest', id='swamp_nest', bname='Swamp Nest', display='Swamp Nest', struct='roce_swamp_nest_horde', kind='prod',
  cost=(0, 150, 75, 0), hp=200, portrait='SLIME_BLOCK', icon='minecraft:textures/block/slime_block.png',
  prods=['SLIME', 'SPIDER', 'CAVE_SPIDER', 'RESEARCH_SPIDER_WEBS', 'RESEARCH_SLIME_CONVERSION'], req=['GRAVEYARD'],
  tip1='Trains Slimes, Spiders and Cave Spiders; researches Spider Webs and Slimy Conversion.', tip2='Requires a Graveyard.')
b(cls='Crypt', id='crypt', bname='Crypt', display='Crypt', struct='roce_crypt_horde', kind='prod',
  cost=(0, 150, 75, 0), hp=200, portrait='SOUL_SAND', icon='minecraft:textures/block/soul_sand.png',
  prods=['PHANTOM'], req=['GRAVEYARD'], tip1='Raises Phantoms.', tip2='Requires a Graveyard.')
b(cls='HordeWitchHut', id='horde_witch_hut', bname='Horde Witch Hut', display='Witch Hut', struct='roce_witch_hut_horde', kind='prod',
  cost=(0, 200, 50, 0), hp=200, portrait='MOSSY_COBBLESTONE', icon='minecraft:textures/block/mossy_cobblestone.png',
  prods=['WITCH', 'RESEARCH_LINGERING_POTIONS', 'RESEARCH_HEALING_POTIONS', 'RESEARCH_WATER_POTIONS'], req=['GRAVEYARD'],
  tip1='Trains Witches and researches their potions.', tip2='Requires a Graveyard.')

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
    public int getCapacity() { return 3; }

    public boolean canDestroyBlock(BlockPos relativeBp, BuildingPlacement placement) {
        return relativeBp.getY() < %d;
    }
''' % (entry + exitp + (entry[1] - 1,))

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

/** ROCE (The Horde): %(display)s. Generated by tools/gen_roce_horde_buildings.py; schematic %(struct)s from the old mod. */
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
    os.makedirs(R + 'building/buildings/monsters', exist_ok=True)
    for u in B:
        up = u['id'].upper()
        open(R + 'building/buildings/monsters/%s.java' % u['cls'], 'w').write(java(u))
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
