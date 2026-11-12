import struct, zlib, io, os, glob, sys
import nbtlib
ROOT=glob.glob('x/*/')[0]
def chunks(rx,rz,sub='region'):
    p=f'{ROOT}{sub}/r.{rx}.{rz}.mca'
    if not os.path.exists(p) or os.path.getsize(p)<8192: return
    d=open(p,'rb').read()
    for i in range(1024):
        o=struct.unpack('>I',d[i*4:i*4+4])[0]
        if o==0: continue
        off=(o>>8)*4096
        ln=struct.unpack('>I',d[off:off+4])[0]; comp=d[off+4]
        raw=d[off+5:off+4+ln]
        raw=zlib.decompress(raw) if comp==2 else raw
        yield rx*32+(i%32), rz*32+(i//32), nbtlib.File.parse(io.BytesIO(raw))
