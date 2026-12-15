#!/usr/bin/env python3
"""Mounted Catapult (mounted_catapult) face icon: bakes tools/art_nomad/mounted_catapult/mounted_catapult.json into a temporary models/entity/mounted_catapult.json (one bone, rest pose),
then render it with: python3 tools/render_bbicon.py mounted_catapult src/main/resources/assets/aoe2/textures/gui/head3d/mounted_catapult.png root 0.08 ; and delete the temporary json. Usage: gen_mounted_catapult_face.py <repo root>"""
import json, math, numpy as np, sys
ROOT=sys.argv[1]
d=json.load(open(ROOT+'/tools/art_nomad/mounted_catapult/mounted_catapult.json'))
parts=d['parts']
def rot(rx,ry,rz):
    X=np.array([[1,0,0],[0,math.cos(rx),-math.sin(rx)],[0,math.sin(rx),math.cos(rx)]])
    Y=np.array([[math.cos(ry),0,math.sin(ry)],[0,1,0],[-math.sin(ry),0,math.cos(ry)]])
    Z=np.array([[math.cos(rz),-math.sin(rz),0],[math.sin(rz),math.cos(rz),0],[0,0,1]])
    return Z@Y@X
cache={}
def world(n):
    if n in cache: return cache[n]
    p=parts[n]; M=np.eye(4); M[:3,3]=p['at']; R=np.eye(4); R[:3,:3]=rot(*p['rot'])
    M=(world(p['parent']) if p['parent'] else np.eye(4))@M@R
    cache[n]=M; return M
q=[]
HORSE_V=216
for c in d['cubes']:
    if c['part'].startswith('cloth_') : pass
    M=world(c['part'])
    u,v=c['uv']; 
    if c['texture'].startswith('nomad_horse'): v+=HORSE_V
    fx,fy,fz=c['x'],c['y'],c['z']; tx,ty,tz=fx+c['w'],fy+c['h'],fz+c['d']
    w,h,dd=c['w'],c['h'],c['d']
    faces={
     'north':([(tx,ty,fz),(fx,ty,fz),(fx,fy,fz),(tx,fy,fz)],(u+dd,v+dd,u+dd+w,v+dd+h),(0,0,-1)),
     'south':([(fx,ty,tz),(tx,ty,tz),(tx,fy,tz),(fx,fy,tz)],(u+2*dd+w,v+dd,u+2*dd+2*w,v+dd+h),(0,0,1)),
     'east':([(tx,ty,tz),(tx,ty,fz),(tx,fy,fz),(tx,fy,tz)],(u,v+dd,u+dd,v+dd+h),(1,0,0)),
     'west':([(fx,ty,fz),(fx,ty,tz),(fx,fy,tz),(fx,fy,fz)],(u+dd+w,v+dd,u+2*dd+w,v+dd+h),(-1,0,0)),
     'up':([(fx,ty,fz),(tx,ty,fz),(tx,ty,tz),(fx,ty,tz)],(u+dd,v,u+dd+w,v+dd),(0,1,0)),
     'down':([(fx,fy,tz),(tx,fy,tz),(tx,fy,fz),(fx,fy,fz)],(u+dd+w,v,u+dd+2*w,v+dd),(0,-1,0)),
    }
    for f,(pts,(u1,v1,u2,v2),n) in faces.items():
        if w==0 and f in('up','down'): continue
        uvs=[(u1,v1),(u2,v1),(u2,v2),(u1,v2)]
        for p,uv in zip(pts,uvs):
            wp=(M@np.array([*p,1]))[:3]; q+= [round(float(wp[0]),3),round(float(wp[1]),3),round(float(wp[2]),3),uv[0],uv[1]]
        nn=M[:3,:3]@np.array(n,float); q+=[round(float(nn[0]),3),round(float(nn[1]),3),round(float(nn[2]),3)]
json.dump({'tex':[128,280],'bones':[{'n':'root','p':-1,'o':[0,0,0],'r':[0,0,0],'q':q}],'anims':{}},open(ROOT+'/src/main/resources/assets/aoe2/models/entity/mounted_catapult.json','w'))
print(len(q)//23,'quads')
