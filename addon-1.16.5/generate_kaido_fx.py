import pathlib,struct,zlib
p=pathlib.Path(__file__).resolve().parent/'src/main/resources/assets/maresjava/textures/effects/kaido_fx.png'
p.parent.mkdir(parents=True,exist_ok=True)
def c(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
raw=(bytes([0])+bytes([255,255,255,255])*32)*32
p.write_bytes(b'\x89PNG\r\n\x1a\n'+c(b'IHDR',struct.pack('>IIBBBBB',32,32,8,6,0,0,0))+c(b'IDAT',zlib.compress(raw))+c(b'IEND',b''))
