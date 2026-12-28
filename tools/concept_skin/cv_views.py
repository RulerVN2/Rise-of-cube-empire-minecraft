import numpy as np, sys
from PIL import Image
def load(p):
    im=Image.open(p).convert('RGB'); a=np.asarray(im).astype(int)
    h,w,_=a.shape
    bg=np.median(np.concatenate([a[:6,:6].reshape(-1,3),a[:6,-6:].reshape(-1,3)]),axis=0)
    diff=np.abs(a-bg).sum(axis=2)>40
    return a,diff
def views(p):
    a,m=load(p); h,w=m.shape
    m2=m.copy(); m2[int(h*0.86):]=False   # drop the palette strip
    cols=m2.any(axis=0); runs=[];s=None;gap=0
    for x in range(w):
        if cols[x]:
            if s is None:s=x
            gap=0;e=x
        elif s is not None:
            gap+=1
            if gap>14: runs.append((s,e)); s=None
    if s is not None: runs.append((s,e))
    out=[]
    for s,e in runs:
        rows=m2[:,s:e+1].any(axis=1); ys=np.where(rows)[0]; out.append((s,e,ys[0],ys[-1]))
    return a,m,out
if __name__=='__main__':
    for p in sys.argv[1:]:
        a,m,v=views(p); print(p.split('/')[-1],[(s,e,y0,y1,e-s+1,y1-y0+1) for s,e,y0,y1 in v])
