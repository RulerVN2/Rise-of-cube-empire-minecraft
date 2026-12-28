#!/usr/bin/env python3
"""Generate a new unit on the RoN frame by cloning a RoN template unit (same body / goals / model).
Use: python3 tools/gen_ron_unit.py --name Raider --template Vindicator --pkg villagers --hp 19 --speed 0.28 --dmg 6 \
        --cost 120,0,0,30,2 [--building Barracks --slot abilitySlot3] [--faction VILLAGERS]
What it does (each step inserts only if missing): Unit class, Prod class, Renderer, EntityRegistrar, CommonModEvents, ClientModEvents,
ResourceCosts + Config, ProductionItems, Factions, building.productions."""
import argparse, os, re
R = 'src/main/java/com/solegendary/reignofnether/'
ap = argparse.ArgumentParser()
ap.add_argument('--name', required=True); ap.add_argument('--template', required=True); ap.add_argument('--pkg', required=True)
ap.add_argument('--hp', type=float); ap.add_argument('--speed', type=float); ap.add_argument('--dmg', type=float)
ap.add_argument('--cost', default='100,0,0,30,2'); ap.add_argument('--building'); ap.add_argument('--slot', default='abilitySlot3')
ap.add_argument('--faction', default='VILLAGERS'); ap.add_argument('--bpkg', default='villagers')
a = ap.parse_args()
N, T = a.name, a.template
UP = re.sub(r'(?<!^)(?=[A-Z])', '_', N).upper()          # RAIDER / WAR_BEAR
LOW = UP.lower()
TUP = re.sub(r'(?<!^)(?=[A-Z])', '_', T).upper()

def rd(p): return open(R + p, encoding='utf-8').read()
def wr(p, s): open(R + p, 'w', encoding='utf-8').write(s)
def ins_after(p, anchor, text, once_check):
    s = rd(p)
    if once_check in s: return
    i = s.index(anchor); j = s.index('\n', i) + 1
    wr(p, s[:j] + text + s[j:])

# 1. Unit / Prod / Renderer classes
u = rd(f'unit/units/{a.pkg}/{T}Unit.java').replace(T + 'Unit', N + 'Unit').replace(T + 'Prod', N + 'Prod').replace('ResourceCosts.' + TUP, 'ResourceCosts.' + UP)
for k, v in (('maxHealth', a.hp), ('movementSpeed', a.speed), ('attackDamage', a.dmg)):
    if v is not None: u = re.sub(r'(final static public float %s = )[0-9.]+f' % k, r'\g<1>%sf' % v, u)
wr(f'unit/units/{a.pkg}/{N}Unit.java', u)
p = rd(f'unit/units/{a.pkg}/{T}Prod.java').replace(T + 'Unit', N + 'Unit').replace(T + 'Prod', N + 'Prod').replace('ResourceCosts.' + TUP, 'ResourceCosts.' + UP).replace(f'{TUP}_UNIT', f'{UP}_UNIT')
p = re.sub(r'itemName = "[^"]*"', 'itemName = "%s"' % re.sub(r'(?<!^)(?=[A-Z])', ' ', N), p, 1)
p = p.replace('entity.reignofnether.%s_unit' % T.lower(), 'entity.reignofnether.%s_unit' % LOW)
wr(f'unit/units/{a.pkg}/{N}Prod.java', p)
rr = f'unit/modelling/renderers/{T}UnitRenderer.java'
r = rd(rr).replace(T + 'Unit', N + 'Unit')
wr(f'unit/modelling/renderers/{N}UnitRenderer.java', r)

# 2. EntityRegistrar
tpl = re.search(r'    public static final RegistryObject<EntityType<%sUnit>> %s_UNIT = .*?build\([^;]*;\n' % (T, TUP), rd('registrars/EntityRegistrar.java'), re.S).group(0)
new = tpl.replace(T + 'Unit', N + 'Unit').replace(f'{TUP}_UNIT', f'{UP}_UNIT').replace(f'"{T.lower()}_unit"', f'"{LOW}_unit"')
s = rd('registrars/EntityRegistrar.java')
if f'{UP}_UNIT =' not in s:
    s = s.replace(tpl, tpl + '\n' + new)
    s = s.replace(f'            case {T}Prod.itemName -> EntityRegistrar.{TUP}_UNIT.get();\n', f'            case {T}Prod.itemName -> EntityRegistrar.{TUP}_UNIT.get();\n            case {N}Prod.itemName -> EntityRegistrar.{UP}_UNIT.get();\n')
    wr('registrars/EntityRegistrar.java', s)
# 3. attributes + renderer
ins_after('CommonModEvents.java', f'evt.put(EntityRegistrar.{TUP}_UNIT.get()', f'        evt.put(EntityRegistrar.{UP}_UNIT.get(), {N}Unit.createAttributes().build());\n', f'EntityRegistrar.{UP}_UNIT.get(), {N}Unit')
ins_after('ClientModEvents.java', f'evt.registerEntityRenderer(EntityRegistrar.{TUP}_UNIT.get()', f'        evt.registerEntityRenderer(EntityRegistrar.{UP}_UNIT.get(), {N}UnitRenderer::new);\n', f'{N}UnitRenderer::new')
# 4. price
c = a.cost.split(',')
ins_after('resources/ResourceCosts.java', f'public static final ResourceCost {TUP} = ', f'    public static final ResourceCost {UP} = new ResourceCost(ID, "{UP}");\n', f'ResourceCost {UP} =')
ins_after('resources/ResourceCosts.java', f'{TUP}.bakeValues(', f'        {UP}.bakeValues(ReignOfNetherCommonConfigs.UnitCosts.{UP});\n', f'{UP}.bakeValues')
ins_after('config/ReignOfNetherCommonConfigs.java', f'UnitCosts.{TUP}.define(BUILDER);', f'        UnitCosts.{UP}.define(BUILDER);\n', f'UnitCosts.{UP}.define')
ins_after('config/ReignOfNetherCommonConfigs.java', f'ResourceCostConfigEntry {TUP} = ', f'        public static final ResourceCostConfigEntry {UP} = ResourceCostConfigEntry.Unit({c[0]},{c[1]},{c[2]},{c[3]},{c[4]}, ResourceCosts.{UP}, "{N} Config");\n', f'ResourceCostConfigEntry {UP} =')
# 5. ProductionItems
ins_after('building/production/ProductionItems.java', f'public static final {T}Prod {TUP} = ', f'    public static final {N}Prod {UP} = register(ResourceLocation.fromNamespaceAndPath(ReignOfNether.MOD_ID, "{LOW}"), new {N}Prod());\n', f'{N}Prod {UP} =')
ins_after('building/production/ProductionItems.java', f'        {TUP},\n', f'        {UP},\n', f'        {UP},\n')
# 6. faction + building
ins_after('faction/Factions.java', f'registerEntity({a.faction}, EntityRegistrar.{TUP}_UNIT.get()' if f'registerEntity({a.faction}, EntityRegistrar.{TUP}_UNIT.get()' in rd('faction/Factions.java') else f'registerEntity({a.faction}, ', f'\t\tregisterEntity({a.faction}, EntityRegistrar.{UP}_UNIT.get(), ProductionItems.{UP});\n', f'EntityRegistrar.{UP}_UNIT.get()')
if a.building:
    ins_after(f'building/buildings/{a.bpkg}/{a.building}.java', 'this.productions.add(', f'        this.productions.add(ProductionItems.{UP}, Keybindings.{a.slot});\n', f'ProductionItems.{UP},')
print('ok', N)
