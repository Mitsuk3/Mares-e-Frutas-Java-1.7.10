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
for name in ['beetle_walk','beetle_heavy','hornet_walk','hornet_heavy','beetle_alex_heavy','hornet_alex_heavy']:
 hornet=name.startswith('hornet');hybrid=name.endswith('heavy')
 # Each 64x64 logical UV region is a specific material, not an overlapping color band.
 def tex(x,y):
  u,v=x/4,y/4;mat=int(u//64)+4*int(v//64);u%=64;v%=64
  palette=[(46,83,61),(92,139,88),(156,143,95),(34,44,36),(242,179,46),(39,32,30),(70,36,18),(190,216,214),(124,164,155),(101,72,43),(232,218,173),(49,59,60),(177,141,62),(111,163,111),(76,45,33),(61,72,50)]
  if hybrid:palette[0]=(53,100,74);palette[11]=(54,67,73)
  if hornet:
   palette[1]=(183,117,37);palette[2]=(218,174,103);palette[6]=(39,31,43);palette[9]=(67,47,29);palette[13]=(245,194,84);palette[15]=(75,47,32)
  base=palette[mat];a=255
  if mat in (0,1,3,4,5,13,15):
   shade=12*math.sin(u*.43+math.sin(v*.4)) + 9*math.cos(v*.31)+4*math.sin((u+v)*1.2)
   if mat==0:shade+=17*math.exp(-((u%24-12)/5)**2)
   if mat==4:shade+=6*math.sin(v*.55)
  elif mat==6:
   row=int(v/3);col=(u+(row%2)*1.5)%3
   shade=29*math.cos(col*1.3)+10*math.cos(v*.3)
  elif mat==7:
   vein=abs(math.sin(u*.51+v*.22))<.08 or abs(math.sin(v*.68-u*.15))<.08
   shade=-29 if vein else 14*math.sin(u*.18)+7*math.cos(v*.25)
   # Cutout stipple lets light through membrane while solid veins retain the silhouette.
   a=255 if vein or ((x+2*y)%7!=0) else 0
  elif mat in (9,10,12):shade=15*math.sin(u*.68)+7*math.cos(v*.32)
  elif mat==11:shade=6*math.sin(u*1.7)+5*math.cos(v*1.5)
  else:shade=10*math.sin(u*.37)+7*math.cos(v*.22)
  return tuple(max(0,min(255,int(k+shade))) for k in base)+(a,)
 png(root/'textures/forms'/(name+'.png'),1024,1024,tex)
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
