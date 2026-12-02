import pathlib,zipfile,json,hashlib
base=pathlib.Path(__file__).resolve().parent
pack=base.parent/'Mares_Kaido_Recursos_V089.zip'
if not pack.exists():
 print('No embedded Kaido resource pack. The mod can load the exact pack from Minecraft resourcepacks; procedural models remain fallback.')
else:
 with zipfile.ZipFile(pack) as z:
  hashes=json.loads(z.read('kaido-source-sha256.json'))
  expected={f'assets/maresjava/{folder}/kaido_{form}{suffix}' for form in ('dragon','hybrid') for folder,suffix in [('geo','.geo.json'),('animations','.animation.json'),('textures/entity','.png')]}
  assert set(hashes)==expected
  for name,sha in hashes.items():
   content=z.read(name);assert hashlib.sha256(content).hexdigest()==sha,name
   out=base/'src/main/resources'/name;out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(content)
 print('Embedded and verified all six supplied Kaido assets.')
