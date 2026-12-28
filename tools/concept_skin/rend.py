import sys
from PIL import Image
sys.path.insert(0,'.')
from conv import face_rects
def boxes(arm_uv):
    # (x,y,z,w,h,d,uv,mirror)
    return [((-4,-10,-4,8,10,8),(0,0),False),((-4,0,-3,8,12,6),(16,20),False),
            ((-8,0,-2,4,8,4),arm_uv,False),((4,0,-2,4,8,4),arm_uv,True),
            ((-4,12,-2,4,12,4),(0,22),False),((0,12,-2,4,12,4),(0,22),True),
            ((-1,-3,-6,2,4,2),(24,0),False)]
def render(skin,arm_uv,view,S=10):
    W,H=18*S,36*S; img=Image.new('RGBA',(W,H),(0,0,0,0))
    items=boxes(arm_uv)
    # painter: far to near
    def depth(b):
        (x,y,z,w,h,d),_,_=b[0],0,0
        return z
    order=sorted(items,key=lambda b:(-b[0][2] if view=='front' else b[0][2]) if view in('front','back') else b[0][0])
    for (x,y,z,w,h,d),uv,mir in order:
        R=face_rects(uv[0],uv[1],w,h,d)
        if view=='front': face='front'; ax=lambda px,py:(x+px,y+py); tw,th=w,h
        elif view=='back': face='back'; ax=lambda px,py:(x+w-1-px,y+py); tw,th=w,h
        else: face='right' ; ax=lambda px,py:(z+px,y+py); tw,th=d,h
        rx,ry,rw,rh=R[face]
        for j in range(th):
            for i in range(tw):
                ti=(rw-1-i) if (mir and view!='side') else i
                if view=='back': ti=(rw-1-i) if not mir else i
                if mir and view=='back': ti=i
                c=skin.getpixel((rx+ti,ry+j))
                if c[3]==0: continue
                X,Y=ax(i,j)
                # front view: model x increases to the image's right
                px=int((X+9)*S); py=int((Y+11)*S)
                for a in range(S):
                    for b in range(S):
                        if 0<=px+a<W and 0<=py+b<H: img.putpixel((px+a,py+b),c)
    return img
if __name__=='__main__':
    skin=Image.open(sys.argv[1]).convert('RGBA'); uv=(int(sys.argv[3]),int(sys.argv[4]))
    ims=[render(skin,uv,v) for v in ('front','side','back')]
    out=Image.new('RGBA',(sum(i.width for i in ims),ims[0].height),(221,221,221,255))
    x=0
    for i in ims: out.alpha_composite(i,(x,0)); x+=i.width
    out.save(sys.argv[2])
