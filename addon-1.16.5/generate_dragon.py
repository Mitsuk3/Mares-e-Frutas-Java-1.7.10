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
for name in ['dragon_walk','dragon_heavy']:
 def tex(x,y):
  u,v=x/4,y/4
  # distinct UV regions: azure scales, ochre belly, ivory horns, dark mane, amber eyes.
  if 104<=u<112 and v<12:base=(247,164,37);shade=24*math.sin(u*.8)
  elif 112<=u<134 and v<54:base=(229,213,167);shade=14*math.cos(v*.7)
  elif 112<=u<140 and 54<=v<62:base=(217,184,115);shade=9*math.sin(u)
  elif 96<=u<130 and 64<=v<95:base=(25,42,65);shade=16*math.sin((u+v*.3)*1.3)
  elif (44<=u<70 and 96<=v<115) or (0<=u<42 and 30<=v<43):
   base=(212,171,99);shade=14*math.sin(v*.8)-25*(int(v)%5==0)
  else:
   base=(43,129,184) if name.endswith('walk') else (36,110,168)
   col=(u+(int(v/5)%2)*3)%6;row=v%5;edge=abs(row-abs(col-3)*.55)<.42
   shade=18*math.sin(col*.78)+11*math.cos(row*.9)+8*math.sin(u*.15+v*.1)-28*edge
  return tuple(max(0,min(255,int(a+shade))) for a in base)+(255,)
 png(root/'textures/forms'/(name+'.png'),1024,1024,tex)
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
