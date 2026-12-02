import pathlib,struct,zlib,math
root=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/maresjava/textures'
def png(path,w,h,fn):
 path.parent.mkdir(parents=True,exist_ok=True)
 def ch(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
 pix=bytearray()
 for y in range(h):
  pix.append(0)
  for x in range(w):pix.extend(fn(x,y))
 path.write_bytes(b'\x89PNG\r\n\x1a\n'+ch(b'IHDR',struct.pack('>IIBBBBB',w,h,8,6,0,0,0))+ch(b'IDAT',zlib.compress(pix,9))+ch(b'IEND',b''))
def tex(x,y):
 u=x/8;v=y/8;mat=int(u//32)+2*int(v//32);a=u%32;b=v%32
 base=[(21,92,158),(35,145,205),(72,193,223),(222,248,250)][mat]
 streak=math.sin(a*.55+b*.29+1.6*math.sin(b*.39));ripple=math.sin(b*1.4+math.sin(a*.5)*2)
 shade=14*streak+9*ripple
 if mat!=3 and ripple>.83:shade+=17
 return tuple(max(0,min(255,int(c+shade))) for c in base)+(255,)
png(root/'effects/tsunami.png',512,512,tex)
def icon(x,y):
 dx=x-15.5;dy=y-15.5
 if math.hypot(dx,dy)>15:return (0,0,0,0)
 if abs(dy-(3+4*math.sin(dx*.27)))<1.8 or (dx>0 and abs(math.hypot(dx-4,dy+4)-5)<1.6):return (219,249,255,255)
 if dy>3+4*math.sin(dx*.27):return (36,145,209,255)
 return (19,39,66,255)
png(root/'abilities/gura_tsunami.png',32,32,icon)
