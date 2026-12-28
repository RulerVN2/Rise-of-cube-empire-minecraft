#!/usr/bin/env python3
"""Rebuild the weapons-mod/ folder (mod "AoE2 Weapons Only", mod id aoe2weapons) from the main Rise of Cubic Empire mod.

Run:  python3 tools/sync_weapons_mod.py          (overwrites weapons-mod/)
       python3 tools/sync_weapons_mod.py --check  (no writing, exit code 1 if weapons-mod/ is stale vs the main mod: used in CI)

Rule: an item in ModItems made as SwordItem / SpearItem / ArcherBowItem / UnitCrossbowItem / HandCannonItem / JavelinItem
(or in EXTRA_WEAPONS) is a weapon and is copied. Every shield (registerShield) and armour set (registerArmorSet) too. Eggs, summon cards, buildings, siege shots... are NOT copied.
New weapons added to ModItems appear in the weapons mod automatically after running this script.
"""
import json, os, re, shutil, sys, filecmp, tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'src/main')
TPL = os.path.join(ROOT, 'tools/weapons_template')
OUT = os.path.join(ROOT, 'weapons-mod')
OLD_NS, NEW_NS = 'aoe2', 'aoe2weapons'
OLD_PKG, NEW_PKG = 'com.aoe2mod', 'com.aoe2weapons'
WEAPON_CLASSES = ('SwordItem', 'SpearItem', 'ArcherBowItem', 'UnitCrossbowItem', 'HandCannonItem', 'JavelinItem')
EXTRA_WEAPONS = ('ninja_shuriken', 'elite_ninja_shuriken')       # thrown weapons that are plain Items
COPY_CLASSES = ('item/TintedArmorItem', 'item/TintedShieldItem', 'item/ModArmorMaterials', 'item/SpearItem', 'item/ArcherBowItem', 'item/UnitCrossbowItem', 'item/HandCannonItem', 'item/JavelinItem',
                'item/RangedBoost', 'item/ModTiers', 'entity/ThrownJavelin')


def read(p):
    with open(p, encoding='utf-8') as f:
        return f.read()


def match_paren(s, i):
    """i points at '('; returns the index of the matching ')' (skipping strings)."""
    depth = 0
    j = i
    in_str = False
    while j < len(s):
        c = s[j]
        if in_str:
            if c == '\\':
                j += 1
            elif c == '"':
                in_str = False
        else:
            if c == '"':
                in_str = True
            elif c == '(':
                depth += 1
            elif c == ')':
                depth -= 1
                if depth == 0:
                    return j
        j += 1
    raise ValueError('ngoặc không khớp')


def find_items():
    """Returns the list in ModItems order: ('weapon', const, id, statement) | ('shield', None, id, statement) | ('armor', None, prefix, statement)."""
    text = read(os.path.join(SRC, 'java/com/aoe2mod/registry/ModItems.java'))
    found = []
    for m in re.finditer(r'public static final RegistryObject<Item> (\w+) = ITEMS\.register\(', text):
        start = m.end() - 1
        end = match_paren(text, start)
        body = text[start:end + 1]
        idm = re.match(r'\(\s*"(\w+)"', body)
        if not idm:
            continue
        iid = idm.group(1)
        cm = re.search(r'->\s*new (\w+)\(', body)
        cls = cm.group(1) if cm else ''
        if cls in WEAPON_CLASSES or iid in EXTRA_WEAPONS:
            found.append((m.start(), 'weapon', m.group(1), iid, 'public static final RegistryObject<Item> %s = ITEMS.register%s;' % (m.group(1), body)))
    for kind, fn in (('shield', 'registerShield'), ('armor', 'registerArmorSet')):
        for m in re.finditer(r'(?<!\w)%s\(' % fn, text):           # skip function declarations (preceded by "void")
            line_start = text.rfind('\n', 0, m.start()) + 1
            if 'void' in text[line_start:m.start()]:
                continue
            start = m.end() - 1
            end = match_paren(text, start)
            body = text[start:end + 1]
            idm = re.match(r'\(\s*"(\w+)"', body)
            if idm:
                found.append((m.start(), kind, None, idm.group(1), fn + body + ';'))
    found.sort(key=lambda x: x[0])
    return [f[1:] for f in found]


def rewrite_java(s):
    s = re.sub(r'[ \t]*// AOE2-ONLY-BEGIN.*?// AOE2-ONLY-END\n', '', s, flags=re.S)      # v907: code that needs the main mod (buildings, projectile events) is not copied
    s = s.replace(' implements com.aoe2mod.event.ProjectileEvents.StuckAccess', '')
    return s.replace(OLD_PKG, NEW_PKG).replace('import com.aoe2weapons.Aoe2Mod;', 'import com.aoe2weapons.WeaponsMod;').replace('Aoe2Mod.MODID', 'WeaponsMod.MODID')


def model_closure(item_id, models, textures):
    stack = ['item/' + item_id]
    seen = set()
    while stack:
        ref = stack.pop()
        if ref in seen:
            continue
        seen.add(ref)
        p = os.path.join(SRC, 'resources/assets/aoe2/models', ref + '.json')
        if not os.path.exists(p):
            continue
        models.add(ref)
        j = json.loads(read(p))
        par = j.get('parent', '')
        if par.startswith('aoe2:'):
            stack.append(par[5:])
        for o in j.get('overrides', []):
            mm = o.get('model', '')
            if mm.startswith('aoe2:'):
                stack.append(mm[5:])
        for v in j.get('textures', {}).values():
            if isinstance(v, str) and v.startswith('aoe2:'):
                textures.add(v[5:])


def build(out):
    entries = find_items()
    weapons = [(c, i, s) for k, c, i, s in entries if k == 'weapon']
    wids = [w[1] for w in weapons]
    ids = []                                  # every item (weapons, shields, 4 armour pieces per set) in registration order
    for k, c, i, s in entries:
        ids += [i] if k != 'armor' else ['%s_%s' % (i, p) for p in ('helmet', 'chestplate', 'leggings', 'boots')]
    w_set = set(ids)
    n_shield = sum(1 for e in entries if e[0] == 'shield')
    n_armor = sum(1 for e in entries if e[0] == 'armor')
    # ---- keep only weapons with a model (the shuriken without a model is still registered, with a warning)
    os.makedirs(out, exist_ok=True)
    jdir = os.path.join(out, 'src/main/java/com/aoe2weapons')
    rdir = os.path.join(out, 'src/main/resources')

    def w(path, content):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, 'w', encoding='utf-8', newline='\n') as f:
            f.write(content)

    # ---- Java copied from the main mod
    for c in COPY_CLASSES:
        src = read(os.path.join(SRC, 'java/com/aoe2mod', c + '.java'))
        src = rewrite_java(src)
        src = src.replace('com.aoe2weapons.registry.ModItems', 'com.aoe2weapons.registry.ModItems').replace('com.aoe2weapons.registry.ModEntities', 'com.aoe2weapons.registry.ModEntities')
        w(os.path.join(jdir, c + '.java'), src)

    # ---- ModItems has weapons only
    items = ['package com.aoe2weapons.registry;', '',
             'import com.aoe2weapons.WeaponsMod;', 'import com.aoe2weapons.item.*;',
             'import net.minecraft.tags.ItemTags;', 'import net.minecraft.world.item.ArmorItem;', 'import net.minecraft.world.item.Item;',
             'import net.minecraft.world.item.Items;', 'import net.minecraft.world.item.SwordItem;', 'import net.minecraft.world.item.crafting.Ingredient;',
             'import net.minecraftforge.registries.DeferredRegister;', 'import net.minecraftforge.registries.ForgeRegistries;',
             'import net.minecraftforge.registries.RegistryObject;', '', 'import java.util.ArrayList;', 'import java.util.List;', 'import java.util.function.Supplier;', '',
             '/** AUTO-GENERATED by tools/sync_weapons_mod.py from ModItems of the main mod. Do not edit by hand: edit the main mod and rerun the script. */',
             'public class ModItems {',
             '    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, WeaponsMod.MODID);',
             '    /** Dyeable armour and shields (client item colours, cauldron washing). */',
             '    public static final List<RegistryObject<Item>> DYEABLE_ARMOR = new ArrayList<>();',
             '    private static final Supplier<Ingredient> WOOD = () -> Ingredient.of(ItemTags.PLANKS);',
             '    private static final Supplier<Ingredient> IRON = () -> Ingredient.of(Items.IRON_INGOT);', '']
    for k, c, i, stmt in entries:
        if k == 'weapon':
            items.append('    ' + stmt)
        else:
            items.append('    static { ' + stmt + ' }')
    items += ['',
              '    private static void registerArmorSet(String prefix, ModArmorMaterials material) {',
              '        for (ArmorItem.Type type : ArmorItem.Type.values()) {',
              '            RegistryObject<Item> obj = ITEMS.register(prefix + "_" + type.getName(),',
              '                    () -> new TintedArmorItem(material, type, material.getDefaultColor(), new Item.Properties()));',
              '            DYEABLE_ARMOR.add(obj);',
              '        }',
              '    }', '',
              '    private static void registerShield(String name, ModArmorMaterials material, int durability, Supplier<Ingredient> repair) {',
              '        DYEABLE_ARMOR.add(ITEMS.register(name, () -> new TintedShieldItem(',
              '                new Item.Properties().durability(durability), material.getDefaultColor(), repair)));',
              '    }', '}', '']
    w(os.path.join(jdir, 'registry/ModItems.java'), '\n'.join(items))

    # ---- id list (for tests) + counter table
    combat = read(os.path.join(SRC, 'java/com/aoe2mod/event/CombatEvents.java'))
    pat = re.compile(r'weapon\.is\(ModItems\.(\w+)\.get\(\)\)\s*&&\s*(isMounted\(target\)|attacker\.getVehicle\(\) instanceof AbstractHorse)\)\s*\{\s*bonus\(event,\s*([0-9.]+F)\)')
    const_to_id = {c: i for c, i, _ in weapons}
    mat_names = dict(re.findall(r'\b([A-Z_]+)\("(\w+)",\s*\d+,\s*new int', read(os.path.join(SRC, 'java/com/aoe2mod/item/ModArmorMaterials.java'))))
    mounted, riding = [], []
    for m in pat.finditer(combat):
        if m.group(1) not in const_to_id:
            continue
        (mounted if m.group(2).startswith('isMounted') else riding).append((const_to_id[m.group(1)], m.group(3)))
    lst = ['package com.aoe2weapons;', '', 'import java.util.Map;', '',
           '/** AUTO-GENERATED by tools/sync_weapons_mod.py. */', 'public final class WeaponList {',
           '    private WeaponList() {}', '',
           '    /** Every mod item (weapons, shields, armour). */',
           '    public static final String[] IDS = {%s};' % ', '.join('"%s"' % i for i in ids), '',
           '    /** Weapons only. */',
           '    public static final String[] WEAPONS = {%s};' % ', '.join('"%s"' % i for i in wids), '',
           '    /** Damage multiplier when the target is a horse or a mounted rider (spear, pike, halberd, camel). */',
           '    public static final Map<String, Float> VS_MOUNTED = Map.ofEntries(%s);' % ', '.join('Map.entry("%s", %s)' % e for e in mounted), '',
           '    /** Damage multiplier when the wielder is mounted (charging lance, cavalry sword). */',
           '    public static final Map<String, Float> WHEN_RIDING = Map.ofEntries(%s);' % ', '.join('Map.entry("%s", %s)' % e for e in riding), '}', '']
    w(os.path.join(jdir, 'WeaponList.java'), '\n'.join(lst))

    # ---- hand written classes in tools/weapons_template
    for root, _, files in os.walk(TPL):
        for fn in files:
            rel = os.path.relpath(os.path.join(root, fn), TPL)
            data = read(os.path.join(root, fn))
            if fn.endswith('.java'):
                w(os.path.join(jdir, rel), data)
            else:
                w(os.path.join(out, rel), data)

    # ---- resources: models, textures, lang, recipes
    models, textures = set(), set()
    missing = []
    for iid in ids:
        before = len(models)
        model_closure(iid, models, textures)
        if len(models) == before:
            missing.append(iid)
    for ref in sorted(models):
        j = read(os.path.join(SRC, 'resources/assets/aoe2/models', ref + '.json'))
        w(os.path.join(rdir, 'assets', NEW_NS, 'models', ref + '.json'), j.replace('aoe2:', NEW_NS + ':'))
    for ref in sorted(textures):
        base = os.path.join(SRC, 'resources/assets/aoe2/textures', ref)
        for ext in ('.png', '.png.mcmeta'):
            if os.path.exists(base + ext):
                dst = os.path.join(rdir, 'assets', NEW_NS, 'textures', ref + ext)
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copyfile(base + ext, dst)
    armor_dir = os.path.join(SRC, 'resources/assets/aoe2/textures/models/armor')
    n_layers = 0
    for k, c, i, s in entries:
        if k != 'armor':
            continue
        mat = re.search(r'ModArmorMaterials\.(\w+)', s).group(1)
        name = mat_names[mat]
        for lay in ('layer_1', 'layer_2', 'layer_1_overlay', 'layer_2_overlay'):
            sp = os.path.join(armor_dir, '%s_%s.png' % (name, lay))
            if os.path.exists(sp):
                dst = os.path.join(rdir, 'assets', NEW_NS, 'textures/models/armor', '%s_%s.png' % (name, lay))
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copyfile(sp, dst)
                n_layers += 1
    lang = json.loads(read(os.path.join(SRC, 'resources/assets/aoe2/lang/en_us.json')))
    new_lang = {'creativetab.%s.weapons_tab' % NEW_NS: 'AoE2 Weapons & Armor'}
    for iid in ids:
        k = 'item.aoe2.' + iid
        if k in lang:
            new_lang['item.%s.%s' % (NEW_NS, iid)] = lang[k]
    w(os.path.join(rdir, 'assets', NEW_NS, 'lang/en_us.json'), json.dumps(new_lang, ensure_ascii=False, indent=2) + '\n')
    n_recipes = 0
    for iid in ids:
        p = os.path.join(SRC, 'resources/data/aoe2/recipes', iid + '.json')
        if not os.path.exists(p):
            continue
        txt = read(p)
        refs = set(re.findall(r'"aoe2:(\w+)"', txt))
        if refs - w_set:                      # recipes using non weapons (armour, buildings...): dropped
            continue
        w(os.path.join(rdir, 'data', NEW_NS, 'recipes', iid + '.json'), txt.replace('aoe2:', NEW_NS + ':'))
        n_recipes += 1
    empty = os.path.join(SRC, 'resources/data/aoe2/structures/empty.nbt')      # empty frame for GameTest
    if os.path.exists(empty):
        dst = os.path.join(rdir, 'data', NEW_NS, 'structures/empty.nbt')
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copyfile(empty, dst)
    # ---- gradle
    bg = read(os.path.join(ROOT, 'build.gradle'))
    bg = re.sub(r"\s*args '-mixin\.config=aoe2\.mixins\.json'[^\n]*", '', bg)
    bg = re.sub(r"\s*'MixinConfigs'[^\n]*", '', bg)
    bg = re.sub(r"\n    id 'org\.spongepowered\.mixin'[^\n]*", '', bg)              # v903: the weapons mod has no Mixin
    bg = re.sub(r"\nmixin \{[^}]*\}\n", '\n', bg)
    bg = re.sub(r"\n    annotationProcessor 'org\.spongepowered[^\n]*", '', bg)
    w(os.path.join(out, 'build.gradle'), bg)
    w(os.path.join(out, 'settings.gradle'), read(os.path.join(ROOT, 'settings.gradle')).replace("'aoe2-mod'", "'aoe2-weapons-only'"))
    gp = read(os.path.join(ROOT, 'gradle.properties'))
    gp = re.sub(r'mod_id=.*', 'mod_id=' + NEW_NS, gp)
    gp = re.sub(r'mod_name=.*', 'mod_name=AoE2 Weapons & Armor', gp)
    gp = re.sub(r'mod_group_id=.*', 'mod_group_id=' + NEW_PKG, gp)
    gp = re.sub(r'mod_description=.*', 'mod_description=Only the Age of Empires II weapons, shields and dyeable armor of Rise of Cubic Empire. No units, no buildings.', gp)
    w(os.path.join(out, 'gradle.properties'), gp)
    mt = read(os.path.join(SRC, 'resources/META-INF/mods.toml'))
    mt = re.sub(r'\n\[\[mixins\]\]\nconfig="[^"]*"\n?', '\n', mt)
    w(os.path.join(rdir, 'META-INF/mods.toml'), mt)
    w(os.path.join(rdir, 'pack.mcmeta'), '{\n  "pack": {\n    "description": "AoE2 Weapons Only resources",\n    "pack_format": 15\n  }\n}\n')
    w(os.path.join(out, 'README.md'),
      '# AoE2 Weapons & Armor (mod id `aoe2weapons`)\n\nA mod with only the **dyeable AoE2 weapons, shields and armour** of Rise of Cubic Empire (%d items), no soldiers / buildings. **This folder is generated** from the main mod by '
      '`python3 tools/sync_weapons_mod.py`; do not edit by hand (except `tools/weapons_template/`).\n\nTo try: `cd weapons-mod && ../gradlew runClient`.\n\n## Credits\nAll third-party assets are listed in the main repository `CREDITS.md`. Notably: the Rocket Soldier weapon model "Aureon II" (supplied by the project owner; modified: converted, scaled), and MusketMod models / sounds (MIT, ewewukek).\n' % len(ids))
    return ids, missing, n_recipes, mounted, riding, (len(wids), n_shield, n_armor, n_layers)


def tree_files(d):
    r = []
    for root, _, files in os.walk(d):
        for f in files:
            r.append(os.path.relpath(os.path.join(root, f), d))
    return sorted(r)


def main():
    if '--check' in sys.argv:
        tmp = tempfile.mkdtemp()
        tgt = os.path.join(tmp, 'weapons-mod')
        build(tgt)
        skip = ('build/', '.gradle/', 'run/', 'run-data/')
        a = [f for f in tree_files(tgt) if not f.startswith(skip)]
        b = [f for f in (tree_files(OUT) if os.path.isdir(OUT) else []) if not f.startswith(skip)]
        bad = [f for f in set(a) | set(b)
               if f not in a or f not in b or open(os.path.join(tgt, f), 'rb').read() != open(os.path.join(OUT, f), 'rb').read()]
        shutil.rmtree(tmp, ignore_errors=True)
        if bad:
            print('weapons-mod/ đã CŨ so với mod chính (%d file khác). Chạy: python3 tools/sync_weapons_mod.py' % len(bad))
            for f in sorted(bad)[:20]:
                print('  ', f)
            sys.exit(1)
        print('weapons-mod/ khớp với mod chính.')
        return
    for sub in ('src', 'build.gradle', 'settings.gradle', 'gradle.properties', 'README.md'):
        p = os.path.join(OUT, sub)
        if os.path.isdir(p):
            shutil.rmtree(p)
        elif os.path.exists(p):
            os.remove(p)
    ids, missing, n_recipes, mounted, riding, cnt = build(OUT)
    print('Đã tạo weapons-mod/: %d món (%d vũ khí, %d khiên, %d bộ giáp, %d texture giáp), %d công thức, %d bonus vs ngựa, %d bonus khi cưỡi.' % (len(ids), cnt[0], cnt[1], cnt[2], cnt[3], n_recipes, len(mounted), len(riding)))
    if missing:
        print('CẢNH BÁO: vũ khí chưa có model (sẽ hiện khối tím-đen): ' + ', '.join(missing))


if __name__ == '__main__':
    main()
