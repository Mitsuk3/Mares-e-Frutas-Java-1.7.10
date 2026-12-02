#!/usr/bin/env python3
# Original UV textures and synthesized sound effects. No copyrighted samples.
import math,struct,zlib,pathlib,wave,subprocess,tempfile,random
root=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/maresjava'
def png(path,w,h,fn):
 path.parent.mkdir(parents=True,exist_ok=True)
 def c(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
 pixels=bytearray()
 for y in range(h):
  pixels.append(0)
  for x in range(w):pixels.extend(fn(x,y))
 path.write_bytes(b'\x89PNG\r\n\x1a\n'+c(b'IHDR',struct.pack('>IIBBBBB',w,h,8,6,0,0,0))+c(b'IDAT',zlib.compress(pixels,9))+c(b'IEND',b''))
for name in ['beetle_walk','beetle_heavy','hornet_walk','hornet_heavy']:
 hornet=name.startswith('hornet');hybrid=name.endswith('heavy')
 def tex(x,y):
  u,v=x/4,y/4
  wave1=math.sin(u*.48+math.sin(v*.3)*.65);wave2=math.cos(v*.47+math.sin(u*.2))
  if u>=64 and v<40:
   base=(192,211,185) if hornet else (60,112,98)
   vein=abs(math.sin(u*.45+v*.15))<.09 or abs(math.sin(v*.55-u*.12))<.08
   shade=22 if vein else -6+12*wave1
  elif v>=64 and u>=40:base=(52,31,25) if hornet else (45,69,39);shade=15*wave1
  elif u>=92 and v>=45:base=(235,213,100) if hornet else (240,130,51);shade=14*wave2
  else:
   if hornet:base=(231,167,41) if int(v/5)%2==0 else (58,40,29)
   else:base=(54,109,76) if not hybrid else (68,92,52)
   shade=18*wave1+10*wave2
   if (int(u)%8==0 or int(v)%8==0):shade-=15
  return tuple(max(0,min(255,int(k+shade))) for k in base)+(255,)
 png(root/'textures/forms'/(name+'.png'),512,512,tex)
sounds={'transform':(1.7,120,460),'release':(1.1,480,120),'wings':(1.5,90,150),'shell':(.8,160,70),'ability':(.48,440,710)}
out=root/'sounds';out.mkdir(parents=True,exist_ok=True)
for name,(duration,lo,hi) in sounds.items():
 rate=44100;rng=random.Random(name);phase=0
 with tempfile.TemporaryDirectory() as tmp:
  path=pathlib.Path(tmp)/'effect.wav'
  with wave.open(str(path),'wb') as wf:
   wf.setnchannels(1);wf.setsampwidth(2);wf.setframerate(rate);frames=bytearray()
   for i in range(int(rate*duration)):
    t=i/rate;s=t/duration;freq=lo+(hi-lo)*s
    phase+=2*math.pi*freq/rate
    env=min(1,t/.035)*max(0,1-s)**1.4
    if name=='wings':value=(.52*math.sin(phase)+.19*math.sin(phase*2)+.08*(rng.random()*2-1))*(.55+.45*math.sin(t*math.tau*17))
    elif name=='shell':value=.50*math.sin(phase)+.24*math.sin(phase*2.77)+.1*(rng.random()*2-1)
    else:value=.45*math.sin(phase)+.20*math.sin(phase*1.5)+.08*math.sin(phase*2.01)
    frames.extend(struct.pack('<h',int(24000*env*value)))
   wf.writeframes(frames)
  subprocess.run(['ffmpeg','-y','-loglevel','error','-i',str(path),'-c:a','libvorbis','-q:a','5',str(out/(name+'.ogg'))],check=True)
