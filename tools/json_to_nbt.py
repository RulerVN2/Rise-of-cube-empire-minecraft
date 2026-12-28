#!/usr/bin/env python3
"""Convert the old mod's building JSON (size/palette/blocks) to RoN's structure .nbt files (vanilla structure template).
Use: python3 tools/json_to_nbt.py <json folder> <target folder>   (target name: roce_<name>.nbt)"""
import json, re, sys, os
import nbtlib
from nbtlib import Compound, List, Int, String

def state(s):
    m = re.fullmatch(r'([^\[]+)(?:\[(.*)\])?', s)
    c = Compound({'Name': String(m.group(1))})
    if m.group(2):
        c['Properties'] = Compound({k: String(v) for k, v in (p.split('=', 1) for p in m.group(2).split(','))})
    return c

def convert(src, dst):
    j = json.load(open(src, encoding='utf-8'))
    f = nbtlib.File({
        'size': List[Int]([Int(v) for v in j['size']]),
        'entities': List[Compound]([]),
        'palette': List[Compound]([state(s) for s in j['palette']]),
        'blocks': List[Compound]([Compound({'pos': List[Int]([Int(b[0]), Int(b[1]), Int(b[2])]), 'state': Int(b[3])}) for b in j['blocks']]),
        'DataVersion': Int(3120),
    }, gzipped=True)
    f.save(dst)

if __name__ == '__main__':
    a, b = sys.argv[1], sys.argv[2]
    os.makedirs(b, exist_ok=True)
    n = 0
    for fn in sorted(os.listdir(a)):
        if fn.endswith('.json'):
            convert(os.path.join(a, fn), os.path.join(b, 'roce_' + fn[:-5] + '.nbt')); n += 1
    print('converted', n)
