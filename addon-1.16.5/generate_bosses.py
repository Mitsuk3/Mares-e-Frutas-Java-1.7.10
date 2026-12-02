import pathlib, json, math, struct, zlib
from collections import OrderedDict
ROOT=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/maresjava'
palette=OrderedDict(skin=(220,143,90),skin_dark=(154,81,48),black=(29,23,35),hair=(32,25,29),white=(235,229,223),gold=(228,167,36),red=(139,25,36),scarlet=(199,35,44),pink=(232,82,143),pink_light=(255,151,181),purple=(82,45,128),green=(70,84,60),cream=(245,218,167),teal=(31,144,132),blue=(33,83,169),magma=(255,104,16),magma_glow=(255,219,65),dark_red=(95,23,36),gray=(76,78,91),eye=(253,248,234),shadow=(88,52,43),yellow=(247,215,67),orange=(205,100,32),violet=(145,69,207))
def write(path,data):
 p=ROOT/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(data,separators=(',',':')),encoding='utf8')
def texture(name):
 p=ROOT/f'textures/entity/boss_{name}.png';p.parent.mkdir(parents=True,exist_ok=True)
 def chunk(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
 raw=bytearray()
 for y in range(128):
  raw.append(0)
  for x in range(128):
   idx=x//16+8*(y//16);base=list(palette.values())[idx%len(palette)]
   light=5 if (x%16+y%16)%7==0 else -5 if (x%16-y%16)%9==0 else 0
   raw.extend(tuple(max(0,min(255,v+light)) for v in base)+(255,))
 p.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',128,128,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(raw,9))+chunk(b'IEND',b''))
def build(name):
 # dimensions (shoulder half-width, hip half-width, leg height, chest height, head size, depth)
 w,hip,leg,ch,hd,depth={'akainu':(10,6,15,17,9,8),'blackbeard':(15,12,10,18,10,14),'doflamingo':(8,5,19,16,9,7),'kaido':(17,11,13,22,11,13),'big_mom':(20,23,8,23,12,20)}[name]
 colors={'akainu':('red','red','white'),'blackbeard':('skin','green','black'),'doflamingo':('skin','pink','pink'),'kaido':('skin','green','purple'),'big_mom':('pink','pink','white')}
 shirt,pants,coat=colors[name];y=leg+ch
 bones=OrderedDict()
 def bone(n,p,point):
  o={'name':n,'pivot':list(point),'cubes':[]}
  if p:o['parent']=p
  bones[n]=o
 def box(n,origin,size,mat,rotation=None,pivot=None):
  idx=list(palette).index(mat);u=(idx%8)*16;v=(idx//8)*16
  c={'origin':list(origin),'size':list(size),'uv':{f:{'uv':[u,v],'uv_size':[16,16]} for f in ('north','south','west','east','up','down')}}
  if rotation:c['rotation']=rotation;c['pivot']=pivot or list(origin)
  bones[n]['cubes'].append(c)
 bone('root',None,(0,0,0));bone('body','root',(0,leg,0))
 box('body',(-hip,leg,-depth/2),(hip*2,ch*.38,depth),shirt)
 box('body',(-w+2,leg+ch*.33,-depth*.55),((w-2)*2,ch*.67,depth*1.1),shirt)
 box('body',(-hip-1,leg-1,-depth/2-1),(2*hip+2,3,depth+2),'gold' if name=='blackbeard' else 'purple' if name=='kaido' else 'dark_red')
 bone('head','body',(0,y,0));box('head',(-hd/2,y,-hd/2),(hd,hd,hd),'skin')
 # Face faces north (-Z); separately modeled nose, eyes, brows, mouth, jaw
 box('head',(-1,y+hd*.37,-hd/2-1.1),(2,2.5,1.4),'skin_dark')
 for side in (-1,1):
  ex=side*hd*.24
  box('head',(ex-1.35,y+hd*.58,-hd/2-.3),(2.7,1.4,.5),'eye')
  box('head',(ex-.4,y+hd*.57,-hd/2-.85),(.8,1.5,.5),'black')
  box('head',(ex-1.6,y+hd*.76,-hd/2-.6),(3.2,.65,.8),'black',[0,0,-side*12],[ex,y+hd*.76,-hd/2])
 box('head',(-hd*.29,y+hd*.19,-hd/2-.5),(hd*.58,1.5,.7),'black')
 box('head',(-hd*.24,y+hd*.27,-hd/2-.86),(hd*.48,.65,.4),'white')
 for side,label in [(-1,'right'),(1,'left')]:
  sx=side*w;armw=5 if name=='doflamingo' else 8 if name in ('kaido','big_mom','blackbeard') else 6;upper=ch*.48;lower=ch*.40
  bone('arm_'+label+'_upper','body',(sx,y-2,0))
  box('arm_'+label+'_upper',(sx-armw/2,y-2-upper,-armw/2),(armw,upper,armw),'skin' if name in ('kaido','big_mom') else shirt)
  bone('arm_'+label+'_lower','arm_'+label+'_upper',(sx,y-2-upper,0))
  box('arm_'+label+'_lower',(sx-armw/2,y-2-upper-lower,-armw/2),(armw,lower,armw),'magma' if name=='akainu' and side==-1 else 'skin' if name in ('kaido','big_mom') else shirt)
  bone('hand_'+label,'arm_'+label+'_lower',(sx,y-2-upper-lower,0))
  box('hand_'+label,(sx-armw*.53,y-2-upper-lower-armw*.52,-armw*.53),(armw*1.06,armw*.58,armw*1.06),'magma_glow' if name=='akainu' and side==-1 else 'black' if name=='akainu' else 'skin')
  for i in range(4):box('hand_'+label,(sx-armw*.48+i*armw*.24,y-2-upper-lower-armw*.55,-armw*.55),(armw*.21,armw*.35,armw*.21),'magma' if name=='akainu' and side==-1 else 'skin_dark' if name!='akainu' else 'black')
  box('arm_'+label+'_lower',(sx-armw*.54,y-2-upper-lower+1,-armw*.55),(armw*1.08,1.8,armw*1.1),'gold' if name in ('blackbeard','big_mom','kaido') else 'white')
  lx=side*hip*.47;lw=hip*.87
  bone('leg_'+label+'_upper','root',(lx,leg,0));box('leg_'+label+'_upper',(lx-lw/2,leg*.48,-lw/2),(lw,leg*.52,lw),pants)
  bone('leg_'+label+'_lower','leg_'+label+'_upper',(lx,leg*.48,0));box('leg_'+label+'_lower',(lx-lw*.45,2,-lw*.46),(lw*.9,leg*.48-2,lw*.92),pants)
  box('leg_'+label+'_lower',(lx-lw*.54,0,-lw*.78),(lw*1.08,3,lw*1.48),'dark_red' if name=='big_mom' else 'black')
  bone('cape_'+label,'body',(sx*.8,y-1,depth*.45))
  box('cape_'+label',(min(0,sx)-2,leg*.45,depth*.53),(abs(sx)+3,y-leg*.45-1,2.2),coat)
  box('cape_'+label',(min(0,sx)-2,leg*.45,depth*.2),(abs(sx)+3,1.8,2.5),'gold' if name=='blackbeard' else 'white' if name=='big_mom' else coat)
  if name in ('akainu','blackbeard','big_mom'):
   box('cape_'+label',(sx-armw*.65,y-1.5,-armw*.58),(armw*1.3,2.5,armw*1.5),'gold')
   for i in range(5):box('cape_'+label',(sx-armw*.6+i*armw*.25,y-5,-armw*.65),(armw*.2,3.5,1.5),'gold')
 # Costume geometry and distinctive silhouettes
 if name=='akainu':
  box('head',(-hd*.6,y+hd-1,-hd*.58),(hd*1.2,3.5,hd*1.2),'white')
  box('head',(-hd*.65,y+hd-1.5,-hd*.9),(hd*1.3,1,hd*.52),'white')
  for i in range(3):box('head',(-3+i*2.2,y+hd+.1,-hd*.59),(1.3,1.7,.5),'blue')
  for i in range(3):
   for s in (-1,1):box('body',(s*3-.6,leg+4+i*4,-depth*.56-.4),(1.5,1.5,.7),'gold')
  for i in range(5):box('body',(2+math.cos(i*math.tau/5),y-5+math.sin(i*math.tau/5),-depth*.56-.8),(1.5,1.5,.6),'pink_light')
  for i in range(12):
   x=-w-3+(i%4)*2;y0=leg+2+(i//4)*3
   box('arm_right_lower',(x,y0,-4+(i%3)*3),(1.8,2,1.8),'magma_glow' if i%3==0 else 'scarlet')
 elif name=='blackbeard':
  box('head',(-hd*.65,y+hd-2,-hd*.6),(hd*1.3,4,hd*1.2),'black')
  box('head',(-hd*1.1,y+hd+1,-hd*.8),(hd*2.2,2,hd*1.5),'black')
  box('head',(-hd*.68,y+hd+2,-hd*.55),(hd*1.36,4,hd*1.1),'gold')
  box('head',(-hd*.55,y+hd+3,-hd*.56),(hd*1.1,4,hd*1.02),'black')
  for i in range(6):box('head',(-hd*.48+i*hd*.18,y-2-(i%2),-hd*.55),(hd*.2,5,3),'hair')
  for s in (-1,1):
   for i in range(4):box('body',(s*(w-3)-1,leg+3+i*4,-depth*.57),(2,2,1),'gold')
  for i in range(9):box('body',(-7+i*1.75,y-4-abs(4-i)*-.45,-depth*.57-.7),(1.5,1.5,1.2),'teal' if i%2 else 'gold')
 elif name=='doflamingo':
  for i in range(7):box('head',(-hd*.5+i*hd/7,y+hd-.5,-hd*.35+(i%2)),(1.7,2.5+i%3,hd*.8),'yellow',[0,0,(i-3)*5],[-hd*.5+i*hd/7,y+hd,0])
  for s in (-1,1):
   box('head',(s*hd*.24-2,y+hd*.53,-hd*.57),(4,2.4,1),'white',[0,0,-s*15],[s*hd*.24,y+hd*.6,-hd*.6])
   box('head',(s*hd*.24-1.6,y+hd*.68-.8,-hd*.69),(3.2,1.4,.8),'scarlet',[0,0,-s*15],[s*hd*.24,y+hd*.6,-hd*.6])
   n='cape_'+('left' if s==1 else 'right')
   for i in range(24):
    xx=s*(5+(i%4)*3);yy=y-2-(i//4)*4
    box(n,(xx-1.8,yy,depth*.3+(i%3)),(3.8,5.5,3),'pink_light' if i%3==0 else 'pink',[10,0,-s*(18+i%4*8)],[xx,yy,depth*.4])
 elif name=='kaido':
  for s in (-1,1):
   for i in range(5):
    xx=s*(hd*.4+i*2);yy=y+hd-1+i*1.8
    box('head',(xx-1.4,yy,-1.5),(3,4,3),'cream',[0,0,-s*(30-i*6)],[xx,yy,0])
   for i in range(5):
    box('head',(s*(hd*.48+i*.75)-1,y+hd-2-i*1.4,2),(3,4.5,4),'hair')
    box('head',(s*(2+i*.55)-1,y-1-i*1.7,-hd*.55),(2,3,1.5),'hair')
   n='cape_'+('left' if s==1 else 'right')
   for i in range(20):
    xx=s*(8+i%4*3);yy=y-3-i//4*4
    box(n,(xx-1.7,yy,depth*.45+i%3),(3.8,5,3),'purple',[0,0,-s*22],[xx,yy,depth*.5])
  for i in range(7):box('body',(-9+i*2.7,leg+1,-depth*.7),(3.2,2.8,2.5),'white',[0,0,(-1)**i*20],[-9+i*2.7,leg+2,-depth*.7])
  for i in range(5):box('arm_left_upper',(w-3+(i%2)*2,y-4-i*1.8,-4),(2,2,1.2),'orange')
 elif name=='big_mom':
  # stepped skirt: broad base, taper to the waist
  for i in range(6):
   r=hip-i*1.8;yy=2+i*3.5
   box('body',(-r,yy,-depth*.55-i*.1),(2*r,3.7,depth*1.2),'pink')
   for k in range(6):box('body',(-r+1+k*(2*r-5)/6,yy+.7,-depth*.55-i*.1-.55),(2.5,2.3,.6),'scarlet')
  box('head',(-hd*.85,y+hd-1,-hd*.65),(hd*1.7,4,hd*1.2),'red')
  box('head',(-hd*.9,y+hd+2,-hd*.6),(hd*1.8,1.8,hd*1.2),'gold')
  box('head',(-hd*.65,y+hd+3,-hd*.6),(hd*1.3,4,hd),'red')
  box('head',(-2,y+hd+4,-hd*.62),(4,3,.7),'white')
  for s in (-1,1):
   for i in range(14):
    xx=s*(hd*.5+(i%4)*1.6);yy=y+hd-3-(i//4)*2.6
    box('head',(xx-1.6,yy,1+(i%3)),(3.7,3.7,4.5),'pink_light' if i%2 else 'pink',[0,0,s*20],[xx,yy,2])
 # Keyframes include neutral arm separation, heavy gait, cloth follow-through, individualized power gesture.
 neutral={'arm_right_upper':[0,0,-10],'arm_left_upper':[0,0,10],'arm_right_lower':[-7,0,0],'arm_left_lower':[-7,0,0]}
 def track(vals):return {str(round(t,4)):{'vector':v,'lerp_mode':'catmullrom'} for t,v in vals}
 def clip(tag,length,loop,rots,positions=None):
  d={'animation_length':length,'loop':loop,'bones':{}}
  for n,ks in rots.items():d['bones'][n]={'rotation':track(ks)}
  for n,ks in (positions or {}).items():d['bones'].setdefault(n,{})['position']=track(ks)
  return 'animation.boss_'+name+'.'+tag,d
 clips={}
 def add(*a,**kw):k,v=clip(*a,**kw);clips[k]=v
 idle={n:[(0,v),(.8,[v[0]+3,v[1],v[2]]),(1.6,v)] for n,v in neutral.items()}
 idle.update({'head':[(0,[0,-2,0]),(.8,[2,2,0]),(1.6,[0,-2,0])],'cape_left':[(0,[0,0,0]),(.8,[4,0,2]),(1.6,[0,0,0])],'cape_right':[(0,[0,0,0]),(.8,[4,0,-2]),(1.6,[0,0,0])]})
 add('idle',1.6,True,idle,{'body':[(0,[0,0,0]),(.8,[0,.5,0]),(1.6,[0,0,0])]})
 for tag,length,amp in [('walk',1.2,26),('run',.75,43)]:
  rots={}
  for label,sign in [('left',1),('right',-1)]:
   rots['leg_'+label+'_upper']=[(0,[sign*amp,0,0]),(length/2,[-sign*amp,0,0]),(length,[sign*amp,0,0])]
   rots['leg_'+label+'_lower']=[(0,[max(0,-sign*amp),0,0]),(length/2,[max(0,sign*amp),0,0]),(length,[max(0,-sign*amp),0,0])]
   rots['arm_'+label+'_upper']=[(0,[-sign*amp*.6,0,sign*10]),(length/2,[sign*amp*.6,0,sign*10]),(length,[-sign*amp*.6,0,sign*10])]
   rots['cape_'+label]=[(0,[8,0,0]),(length/2,[15,0,0]),(length,[8,0,0])]
  add(tag,length,True,rots,{'body':[(0,[0,0,0]),(length/4,[0,.6,0]),(length/2,[0,0,0]),(length*.75,[0,.6,0]),(length,[0,0,0])]})
 for tag,label,sign in [('punch_right','right',-1),('punch_left','left',1)]:
  add(tag,.8,False,{'arm_'+label+'_upper':[(0,[0,0,sign*10]),(.2,[35,0,sign*15]),(.4,[-86,0,sign*6]),(.8,[0,0,sign*10])],'arm_'+label+'_lower':[(0,[-7,0,0]),(.2,[-80,0,0]),(.4,[-5,0,0]),(.8,[-7,0,0])],'body':[(0,[0,0,0]),(.2,[0,sign*16,0]),(.4,[5,-sign*20,0]),(.8,[0,0,0])]})
 gesture={'akainu':(-100,-25),'blackbeard':(-78,-78),'doflamingo':(-92,-40),'kaido':(-120,-80),'big_mom':(-75,-110)}[name]
 for tag,second in [('power_primary',False),('power_secondary',True)]:
  rots={'body':[(0,[0,0,0]),(.4,[-8,0,0]),(.65,[8,0,0]),(1.8,[0,0,0])],'head':[(0,[0,0,0]),(.4,[-12,0,0]),(.65,[4,0,0]),(1.8,[0,0,0])]}
  for i,(label,sign) in enumerate([('right',-1),('left',1)]):
   reach=gesture[1-i if second else i]
   rots['arm_'+label+'_upper']=[(0,[0,0,sign*10]),(.35,[-35,0,sign*28]),(.6,[reach,0,sign*15]),(1.2,[reach*.75,0,sign*16]),(1.8,[0,0,sign*10])]
   rots['arm_'+label+'_lower']=[(0,[-7,0,0]),(.35,[-65,0,0]),(.6,[-12,0,0]),(1.8,[-7,0,0])]
   rots['cape_'+label]=[(0,[0,0,0]),(.6,[24,0,sign*7]),(1.8,[0,0,0])]
  add(tag,1.8,False,rots)
 add('hit',.5,False,{'body':[(0,[0,0,0]),(.12,[-12,0,5]),(.5,[0,0,0])]})
 add('intro',1.5,False,{'head':[(0,[20,0,0]),(.5,[-8,0,0]),(1.5,[0,0,0])],'cape_left':[(0,[25,0,0]),(1.5,[0,0,0])],'cape_right':[(0,[25,0,0]),(1.5,[0,0,0])]})
 add('defeated',1,False,{'root':[(0,[0,0,0]),(1,[0,0,82])]})
 geo={'format_version':'1.12.0','minecraft:geometry':[{'description':{'identifier':'geometry.mares.boss_'+name,'texture_width':128,'texture_height':128,'visible_bounds_width':8,'visible_bounds_height':8,'visible_bounds_offset':[0,2,0]},'bones':list(bones.values())}]}
 assert all(b.get('parent') in bones or 'parent' not in b for b in bones.values())
 assert all(n in bones for c in clips.values() for n in c['bones'])
 write(f'geo/boss_{name}.geo.json',geo);write(f'animations/boss_{name}.animation.json',{'format_version':'1.8.0','animations':clips});texture(name)
 return {'bones':len(bones),'cubes':sum(len(x['cubes']) for x in bones.values()),'animations':len(clips)}
report={n:build(n) for n in ('akainu','blackbeard','doflamingo','kaido','big_mom')}
write('bosses/model-audit.json',report)
print(json.dumps(report,indent=2))
