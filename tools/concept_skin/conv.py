import numpy as np, sys
from PIL import Image
sys.path.insert(0,'/tmp/claude-0/-home-claude/f33c7f63-4839-5d4d-a3f4-c0bb48891b73/scratchpad')
from cv_views import views
BLUE=(31,79,191)
class Sheet:
    def __init__(s,path):
        s.a,s.m,v=views(path); s.v=v[:3]
        f0=s.v[0]; s.v=[tuple(v) if i==0 or (v[1]-v[0]+1)<=1.25*(f0[1]-f0[0]+1) else (v[0],v[0]+(f0[1]-f0[0]),v[2],v[3]) for i,v in enumerate(s.v)]
        f,sd,b=s.v; s.H=f[3]-f[2]+1; s.W=f[1]-f[0]+1
        s.mounted=(sd[1]-sd[0]+1)>0.7*s.H
    def cell(s,x0,y0,x1,y1):
        x0,x1=int(round(min(x0,x1))),int(round(max(x0,x1))); y0,y1=int(round(min(y0,y1))),int(round(max(y0,y1)))
        x1=max(x1,x0+1); y1=max(y1,y0+1)
        c=s.a[y0:y1,x0:x1].reshape(-1,3); m=s.m[y0:y1,x0:x1].reshape(-1)
        if m.mean()<0.45: return (0,0,0,0)
        c=c[m]; q=(c>>4); key=q[:,0]*256+q[:,1]*16+q[:,2]
        vals,cnt=np.unique(key,return_counts=True); k=vals[cnt.argmax()]
        col=tuple(int(t) for t in c[key==k].mean(axis=0))
        if sum(abs(col[i]-BLUE[i]) for i in range(3))<70: col=BLUE
        return col+(255,)
    def view(s,i):
        x0,x1,y0,y1=s.v[i]; return x0,x1,y0,y1
def face_rects(u,v,w,h,d):
    return {'top':(u+d,v,w,d),'bottom':(u+d+w,v,w,d),'right':(u,v+d,d,h),'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+2*d+w,v+d,w,h)}
def paint(skin,rect,fn,flipx=False):
    x,y,w,h=rect
    for j in range(h):
        for i in range(w):
            skin.putpixel((x+(w-1-i if flipx else i),y+j),fn(i,j,w,h))
def convert(path,arm_uv):
    S=Sheet(path); skin=Image.new('RGBA',(64,64),(0,0,0,0))
    F,SD,B=S.v; H=S.H
    def reg(view,cx_frac0,cx_frac1,r0,r1):
        x0,x1,y0,y1=S.view(view); W=x1-x0+1; c=(x0+x1)/2
        return (c+cx_frac0*S.W, y0+r0*H, c+cx_frac1*S.W, y0+r1*H)
    def fx(view,fr,i,w,j,h,flip=False):
        X0,Y0,X1,Y1=fr; cw=(X1-X0)/w; ch=(Y1-Y0)/h
        ii=(w-1-i) if flip else i
        return S.cell(X0+ii*cw,Y0+j*ch,X0+(ii+1)*cw,Y0+(j+1)*ch)
    HEAD=(-.275,.275,0,.355); BODY=(-.25,.25,.355,.745)
    def box(uv,size,front_fr,back_fr,side_fr,top_fr,bot_fr,sidemode):
        u,v=uv; w,h,d=size; R=face_rects(u,v,w,h,d)
        paint(skin,R['front'],lambda i,j,W_,H_:fx(0,front_fr,i,W_,j,H_))
        if back_fr: paint(skin,R['back'],lambda i,j,W_,H_:fx(2,back_fr,i,W_,j,H_))
        # top / bottom: top / bottom row of the front view, same colour through depth
        X0,Y0,X1,Y1=front_fr; ch=(Y1-Y0)/h
        paint(skin,R['top'],lambda i,j,W_,H_:S.cell(X0+i*(X1-X0)/W_,Y0,X0+(i+1)*(X1-X0)/W_,Y0+max(ch,3)))
        paint(skin,R['bottom'],lambda i,j,W_,H_:S.cell(X0+i*(X1-X0)/W_,Y1-max(ch,3),X0+(i+1)*(X1-X0)/W_,Y1))
        if sidemode=='view' and not S.mounted and side_fr:
            paint(skin,R['right'],lambda i,j,W_,H_:fx(1,side_fr,i,W_,j,H_))
            paint(skin,R['left'],lambda i,j,W_,H_:fx(1,side_fr,i,W_,j,H_,flip=True))
        else:
            # sides: stretch the left / right edge column of the front view through depth
            xl=(X0,Y0,X0+(X1-X0)*0.25,Y1); xr=(X1-(X1-X0)*0.25,Y0,X1,Y1)
            paint(skin,R['right'],lambda i,j,W_,H_:fx(0,(xl[0],xl[1],xl[2],xl[3]),0,1,j,H_))
            paint(skin,R['left'],lambda i,j,W_,H_:fx(0,(xr[0],xr[1],xr[2],xr[3]),0,1,j,H_))
    # head: sides taken from the side view (without the nose part on the right)
    sx0,sx1,sy0,sy1=S.view(1); sw=sx1-sx0+1
    head_side=(sx0,sy0,sx0+sw*0.86,sy0+0.355*H)
    body_side=(sx0+sw*0.18,sy0+0.355*H,sx0+sw*0.82,sy0+0.745*H)
    hf=reg(0,*HEAD); hb=reg(2,*HEAD)
    box((0,0),(8,10,8),hf,hb,head_side,None,None,'view')
    bf=reg(0,*BODY); bb=reg(2,*BODY)
    box((16,20),(8,12,6),bf,bb,body_side,None,None,'view')
    # nose
    nf=reg(0,-.0625,.0625,.25,.385); nc=S.cell(*nf)
    for k,r in face_rects(24,0,2,4,2).items():
        paint(skin,r,(lambda i,j,w,h:S.cell(*nf)) if k=='front' else (lambda i,j,w,h:nc))
    # arms: the entity's right arm = left of the front image, right of the back image
    af=reg(0,-.5,-.25,.355,.745); ab=reg(2,.25,.5,.355,.745)
    box(arm_uv,(4,8,4),af,ab,None,None,None,'ext')
    # legs
    lf=reg(0,-.25,0,.745,1.0); lb=reg(2,0,.25,.745,1.0)
    box((0,22),(4,12,4),lf,lb,None,None,None,'ext')
    return skin,S
if __name__=='__main__':
    sk,S=convert(sys.argv[1],(int(sys.argv[3]),int(sys.argv[4])))
    sk.save(sys.argv[2])
