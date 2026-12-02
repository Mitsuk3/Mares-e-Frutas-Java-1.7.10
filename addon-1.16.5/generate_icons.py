#!/usr/bin/env python3
# Original 32x32 ability icons; no third-party files.
import math, struct,zlib,pathlib
base=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/maresjava/textures/abilities'
base.mkdir(parents=True,exist_ok=True)
specs=[["animal_threads",[238,238,245],[126,180,218]],["thread_glide",[210,230,250],[110,168,230]],["silent_step",[178,156,232],[84,57,130]],["sand_step",[240,211,120],[172,119,53]],["smoke_veil",[208,213,222],[104,115,134]],["blue_recovery",[87,224,248],[35,108,205]],["barrier_shelter",[121,233,182],[42,131,112]],["book_study",[238,195,110],[119,67,35]],["book_refuge",[245,224,154],[155,100,50]],["mirror_reflection",[188,241,255],[65,128,175]],["mirror_veil",[199,207,255],[70,80,166]],["clothing_warmth",[255,167,159],[157,65,77]],["light_outfit",[241,211,251],[132,78,155]],["animal_harmony",[246,210,110],[169,103,40]],["animal_care",[245,167,194],[154,60,100]],["beetle_walk",[164,219,183],[45,101,79]],["beetle_heavy",[213,175,98],[100,68,46]],["beetle_shell",[211,222,174],[94,116,63]],["hornet_walk",[255,214,77],[156,97,32]],["hornet_heavy",[246,191,88],[124,74,31]],["hornet_glide",[245,231,175],[104,99,62]],["dragon_walk",[65,194,240],[25,71,135]],["dragon_heavy",[100,203,238],[36,83,130]],["dragon_breath",[255,207,103],[191,67,28]],["dragon_flight",[244,172,95],[194,89,61]],["dragon_dash",[167,218,255],[52,99,179]],["dragon_roar",[245,226,141],[123,94,50]],["dragon_scales",[108,207,206],[31,102,135]],["dragon_gundari",[214,153,255],[98,43,163]]]
def chunk(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
for idx,(name,light,dark) in enumerate(specs):
    pix=bytearray()
    for y in range(32):
        pix.append(0)
        for x in range(32):
            dx=x-15.5;dy=y-15.5;rad=math.hypot(dx,dy);angle=math.atan2(dy,dx)
            if rad>15: pix.extend((0,0,0,0));continue
            col=(17,26,43) if rad<13 else tuple(dark)
            if idx==0: ink=abs(dy-5*math.sin(dx*.32))<1.4 or abs(dx+5*math.sin(dy*.3))<1
            elif idx==1: ink=abs(dy+.55*dx-3*math.sin(dx*.3))<1.8 or (dx>5 and abs(dy+4)<2)
            elif idx==2: ink=abs(rad-8)<1.5 and abs(math.sin(angle*2))>.3
            elif idx==3: ink=abs(dy+3*math.sin(dx*.48))<1.7 or abs(dy-5+2*math.sin(dx*.6))<1
            elif idx==4: ink=abs(rad-(7+3*math.sin(angle*3)))<1.8
            elif idx==5: ink=abs(dx)<(9-abs(dy+2)*.5) and dy>-10 and dy<10 and (abs(dx)>2 or dy>1)
            else: ink=abs(rad-8)<1.8 or abs(dx)<1.2 and abs(dy)<5
            if ink: col=tuple(light)
            pix.extend((*col,255))
    data=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',32,32,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(pix,9))+chunk(b'IEND',b'')
    (base/(name+'.png')).write_bytes(data)
