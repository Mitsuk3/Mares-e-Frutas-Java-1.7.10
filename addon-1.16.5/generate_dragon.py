#!/usr/bin/env python3
# Original dragon UV textures, fruit texture, and synthesized audio.
import math,struct,zlib,pathlib,wave,subprocess,tempfile,random
root=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/maresjava'
def png(path,w,h,fn):
 path.parent.mkdir(parents=True,exist_ok=True)
 def c(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
 buf=bytearray()
 for y in range(h):
  buf.append(0)
  for x in range(w):buf.extend(fn(x,y))
 path.write_bytes(b'\x89PNG\r\n\x1a\n'+c(b'IHDR',struct.pack('>IIBBBBB',w,h,8,6,0,0,0))+c(b'IDAT',zlib.compress(buf,9))+c(b'IEND',b''))
for name in ['dragon_walk','dragon_heavy','dragon_alex_heavy']:
 def tex(x,y):
  u,v=x/4,y/4;mat=int(u//64)+4*int(v//64);u%=64;v%=64
  palette=[(33,111,175),(224,184,111),(24,46,77),(214,177,96),(78,180,214),(236,226,194),(33,48,79),(247,173,44),(16,22,32),(42,119,171),(207,162,66),(102,38,43),(30,136,156),(165,221,231),(165,126,93),(65,112,163)]
  base=palette[mat];shade=0
  if mat in (0,9,12,14,15):
   row=int(v/4);col=(u+(row%2)*3)%6;vv=v%4
   edge=abs(vv-abs(col-3)*.5)<.38
   shade=20*math.sin(col*.84)+12*math.cos(vv*.9)-30*edge+5*math.sin(u*.35+v*.26)
  elif mat==1:shade=13*math.sin(v*.62)-22*(int(v)%5==0)
  elif mat in (2,4,13):shade=18*math.sin(u*.87+math.sin(v*.14)*.6)+7*math.cos(v*.30)
  elif mat in (3,5,10):shade=12*math.sin(u*.65)+10*math.cos(v*.36)
  elif mat==6:shade=7*math.cos(u*.31)+5*math.sin(v*.6)
  elif mat==7:shade=20*math.cos(v*.2)
  return tuple(max(0,min(255,int(a+shade))) for a in base)+(255,)
 png(root/'textures/forms'/(name+'.png'),1024,1024,tex)
def beamtex(x,y):
 u=x/4;v=y/4;phase=math.sin(v*.8+u*.65)
 base=(255,241,153) if u<16 else (244,100,22) if u<32 else (255,177,49)
 return tuple(max(0,min(255,int(c+phase*12))) for c in base)+(255,)
png(root/'textures/effects/dragon_beam.png',256,256,beamtex)
def fruit(x,y):
 u,v=x/4,y/4;row=int(v/4);col=(u+(row%2)*2)%4;curve=v%4-abs(col-2)*.5
 shade=18*math.sin(u*.8)+12*math.cos(v*.7)-30*(abs(curve)<.4)
 return tuple(max(0,min(255,int(a+shade))) for a in (44,131,190))+(255,)
png(root/'textures/item/dragon_fruit.png',256,256,fruit)
out=root/'sounds';out.mkdir(parents=True,exist_ok=True)
for name,duration,f0,f1 in [('dragon_roar',2.8,90,43),('dragon_breath',1.45,230,100),('dragon_shift',2.1,90,620),('dragon_cloud',1.1,340,590)]:
 rate=44100;rng=random.Random(name);phase=0;low=0
 with tempfile.TemporaryDirectory() as tmp:
  p=pathlib.Path(tmp)/'sound.wav'
  with wave.open(str(p),'wb') as w:
   w.setnchannels(1);w.setsampwidth(2);w.setframerate(rate);frames=bytearray()
   for i in range(int(rate*duration)):
    t=i/rate;s=t/duration;phase+=math.tau*(f0+(f1-f0)*s+8*math.sin(t*8))/rate;low=.93*low+.07*(rng.random()*2-1)
    env=min(1,t/.12)*(1-s)**1.1
    if name=='dragon_roar':v=(.40*math.sin(phase)+.20*math.sin(phase*2.02)+.18*math.sin(phase*.51)+.4*low)*(.8+.2*math.sin(t*math.tau*13))
    elif name=='dragon_breath':v=.65*low+.18*math.sin(phase)+.07*math.sin(phase*3)
    else:v=.34*math.sin(phase)+.18*math.sin(phase*1.5)+.13*math.sin(phase*2.01)+.16*low
    frames.extend(struct.pack('<h',int(max(-1,min(1,v*env))*29000)))
   w.writeframes(frames)
  subprocess.run(['ffmpeg','-y','-loglevel','error','-i',str(p),'-c:a','libvorbis','-q:a','5',str(out/(name+'.ogg'))],check=True)
