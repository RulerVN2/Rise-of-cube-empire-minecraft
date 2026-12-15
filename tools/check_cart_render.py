"""Offline regression checks for the two actual client assets (Python 3, NumPy)."""
from pathlib import Path
import json, struct, math, re
import numpy as np
root=Path(__file__).resolve().parents[1]
client=root/'src/main/java/com/aoe2mod/client'
assets=root/'src/main/resources/assets/aoe2'
model=json.loads((assets/'models/entity/mounted_catapult_rook.json').read_text())
bones=model['bones']
names=[b['n'] for b in bones]
assert not any(k.startswith(('guide_','HORSE','flight','wake')) for k in names)
assert set(model['anims'])=={'idle','move','attack'}
for key in ('blue','red','green','cyan','orange','yellow','gray','pink','brown'):
    data=(assets/f'textures/entity/mounted_catapult_rook_{key}.png').read_bytes()
    assert struct.unpack('>II',data[16:24])==tuple(model['tex'])
def points(b):
    return np.reshape(b['q'],(-1,23))[:,:20].reshape(-1,5)[:,:3]
def rotation(ax,ay,az):
    x,y,z=np.radians([ax,ay,az])
    a,b,c=np.cos([x,y,z]);d,e,f=np.sin([x,y,z])
    return np.array([[c,-f,0],[f,c,0],[0,0,1]])@np.array([[b,0,e],[0,1,0],[-e,0,b]])@np.array([[1,0,0],[0,a,-d],[0,d,a]])
def sample(clip,t):
    states=[];out={}
    for i,b in enumerate(bones):
        n=b['n'];track=model['anims'][clip]['t'].get(n,{})
        def value(channel,default=0):
            if channel not in track:return np.full(3,default)
            times,*axes=zip(*track[channel])
            return np.array([np.interp(t,times,v) for v in axes])
        o=np.array(b['o'])
        mx=rotation(*(value('rotation')+b['r']))*value('scale',1)
        shift=o+value('position')-mx@o
        if b['p']>=0:
            assert b['p']<i
            parent,pos=states[b['p']]
            mx,shift=parent@mx,parent@shift+pos
        states.append((mx,shift))
        out[n]=points(b)@mx.T+shift
        assert np.isfinite(out[n]).all()
    return out
for clip,an in model['anims'].items():
    assert set(an['t'])<=set(names)
    frames=[sample(clip,t) for t in np.linspace(0,an['len'],round(an['len']*60)+1)]
    if an['loop']=='loop':
        for n in names:assert np.allclose(frames[0][n],frames[-1][n],atol=.002),n
    print(clip,len(frames),'samples OK')
ready=sample('attack',0)['stone'].mean(0)
end=sample('attack',.45)['stone']
assert ready[2]>10 and end.mean(0)[2]<-5 and end.mean(0)[1]>37 and np.ptp(end,axis=0).max()<.001
for wheel in ('wheel_east','wheel_west'):
    p=sample('move',0)[wheel]
    # At the lowest point a forward rolling rim moves toward the rear (+Z) relative to the axle.
    assert sample('move',.05)[wheel][p[:,1].argmin(),2]>p[p[:,1].argmin(),2]
renderer=(client/'MountedCatapultRenderer.java').read_text()
assert 'Mth.rotLerp(partialTick, e.yBodyRotO, e.yBodyRot)' in renderer
assert 'float scale = modelScale();' in renderer and 'dx = -Math.sin(rad) * LEAD * scale, dz = Math.cos(rad) * LEAD * scale' in renderer
lead=float(re.search(r'LEAD = ([.0-9]+)D',renderer)[1])/16
scale=float(re.search(r'SCALE = ([.0-9]+)F',renderer)[1])
harness=points(bones[0])
assert harness[:,2].min() < -16*lead < -26
for yaw in range(-180,180):
    for k in (scale,scale*1.2):
        a=math.radians(yaw)
        horse=np.array([-math.sin(a),0,math.cos(a)])*lead*k
        local=rotation(0,180-yaw,0).T@horse*16/k
        assert np.allclose(local,[0,0,-31])
        for s in [-1,1]:
            assert np.any((harness[:,0]*s>5)&(abs(harness[:,2]-local[2])<3))
print("Rook 720 yaw/scale cases OK; stone",ready.round(2),"->",end.mean(0).round(2))
pivots=re.findall(r'PIVOT_\w+ = \{([^}]+)',(client/'GraveHaulerQuads.java').read_text())
assert len(pivots)==9
cloud=[]
with (assets/'models/grave_hauler_quads.bin').open('rb') as f:
    for pivot in pivots:
        n=struct.unpack('>i',f.read(4))[0]
        q=np.frombuffer(f.read(n*4),dtype='>f')
        assert n==len(q) and n%23==0 and np.isfinite(q).all()
        cloud.append(points({'q':q})+np.array(list(map(float,pivot.replace('F','').split(',')))))
    assert not f.read()
s=float(re.search(r'SCALE = ([.0-9]+)F',(client/'GraveHaulerRenderer.java').read_text())[1])
size=np.ptp(np.vstack(cloud),axis=0)*s/16
print("Ossuary rest XYZ:",size.round(3))
assert np.allclose(size,[1.67,2.43,2.97],atol=.02)
