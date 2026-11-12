import numpy as np, math, pickle, sys
sys.path.insert(0,'.')
from rd import *
def unpack(longs, plen, n=4096):
    bits=max(4,math.ceil(math.log2(max(2,plen)))); per=64//bits
    a=np.array([int(v)&0xFFFFFFFFFFFFFFFF for v in longs],dtype=np.uint64)
    idx=np.arange(n); w=a[idx//per]; sh=((idx%per)*bits).astype(np.uint64)
    return ((w>>sh)&np.uint64((1<<bits)-1)).astype(np.int32)
names={}   # block name -> id
def nid(n):
    return names.setdefault(n,len(names))
nid('minecraft:air')
cols={}   # (x,z)-> list of (y,id) non-air
for rx in range(-2,2):
  for rz in range(-2,2):
    for cx,cz,t in chunks(rx,rz):
      if str(t['Status'])!='full' and True: pass
      for s in t['sections']:
        if 'block_states' not in s: continue
        y0=int(s['Y'])*16
        bs=s['block_states']; pal=[str(p['Name']) for p in bs['palette']]
        if len(pal)==1:
            if pal[0]=='minecraft:air': continue
            d=np.zeros(4096,dtype=np.int32)
        else: d=unpack(bs['data'],len(pal))
        ids=np.array([nid(p) for p in pal])[d].reshape(16,16,16)   # y,z,x
        nz=np.argwhere(ids!=0)
        for yy,zz,xx in nz:
            cols.setdefault((cx*16+xx,cz*16+zz),[]).append((y0+int(yy),int(ids[yy,zz,xx])))
pickle.dump((names,cols),open('cols.pkl','wb'))
print(len(cols), len(names))
xs=[k[0] for k in cols]; zs=[k[1] for k in cols]
print(min(xs),max(xs),min(zs),max(zs))
