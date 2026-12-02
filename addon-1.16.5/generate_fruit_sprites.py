import pathlib,math,struct,zlib
root=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/maresjava/textures/item'
root.mkdir(parents=True,exist_ok=True)
specs=[["buku_buku_no_mi",[139,80,191],"book"],["mira_mira_no_mi",[103,191,230],"mirror"],["fuku_fuku_no_mi",[224,114,171],"cloth"],["kibi_kibi_no_mi",[233,179,74],"peach"],["mushi_mushi_no_mi_model_kabutomushi",[63,144,107],"beetle"],["mushi_mushi_no_mi_model_suzumebachi",[233,184,48],"hornet"],["uo_uo_no_mi_model_seiryu",[48,151,211],"dragon"]]
def chunk(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
for name,base,kind in specs:
 pix=bytearray()
 for y in range(64):
  pix.append(0)
  for x in range(64):
   X=(x-31.5)/22;Y=(y-35)/22
   if kind=='book': r=max(abs(X*.95),abs(Y*1.08))+.12*min(abs(X),abs(Y))
   elif kind=='mirror': r=math.hypot(X*1.14,Y*.93)
   elif kind=='cloth':r=math.hypot(X*(1+.22*Y),Y*.95)
   elif kind=='peach':r=math.hypot(X,Y)+.09*math.cos(X*5)*(1-Y)
   elif kind=='beetle':r=math.hypot(X*1.2,Y*.88)
   elif kind=='hornet':r=math.hypot(X*(1.12+.15*Y),Y*.95)
   else:r=math.hypot(X,Y*.95)+.07*math.cos(math.atan2(Y,X)*6)
   stem=(8<=y<=17 and abs(x-(30+int(6*math.sin((y-8)*.2))))<=2) or (5<=y<=10 and 29<=x<=40 and abs(y-(8-2*math.sin((x-29)*.28)))<2)
   if stem:col=(66,132,49,255)
   elif r<=1:
    u=x%12-6;v=y%12-6;theta=math.atan2(v,u);radius=math.hypot(u,v)
    swirl=abs(radius-(2.5+theta*.5))<.7
    shade=int(38*(1-r)-23*(X+Y)+(-28 if swirl else 0))
    if kind=='hornet' and (y//8)%2==0:shade-=22
    if kind=='dragon':shade-=18*(abs((y%7)-abs((x+(y//7%2)*4)%8-4)*.7)<.8)
    if r>.94:shade-=55
    col=tuple(max(0,min(255,a+shade)) for a in base)+(255,)
   else:col=(0,0,0,0)
   pix.extend(col)
 data=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',64,64,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(pix,9))+chunk(b'IEND',b'')
 (root/(name+'.png')).write_bytes(data)
