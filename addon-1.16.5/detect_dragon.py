import json,sys,zipfile,pathlib,re
root=pathlib.Path(__file__).resolve().parent
with zipfile.ZipFile(sys.argv[1]) as z:
 d=json.loads(z.read('assets/mineminenomi/lang/en_us.json'))
 names=set(n.split('/')[-1][:-5] for n in z.namelist() if n.startswith('assets/mineminenomi/models/item/') and n.endswith('.json'))
 keys={k.split('.')[-1]:str(v) for k,v in d.items() if k.startswith('item.mineminenomi.')}
 candidates=set()
 for key in names|set(keys):
  text=(key+' '+keys.get(key,'')).lower()
  compact=re.sub(r'[^a-z0-9]','',text)
  if 'seiryu' in compact or 'azure dragon' in text or 'azure_dragon' in text or ('uo_uo' in text and 'dragon' in text):
   candidates.add(key)
 assert len(candidates)<=1, 'Ambiguous native dragon fruit IDs: '+str(sorted(candidates))
 native=bool(candidates);chosen=next(iter(candidates),'uo_uo_no_mi_model_seiryu')
 assert re.fullmatch(r'[a-z0-9_]+',chosen)
 (root/'src/main/java/br/mares/addon/DragonTarget.java').write_text('package br.mares.addon;\nfinal class DragonTarget {static final String ID="'+chosen+'";static final boolean NATIVE='+str(native).lower()+';}\n')
 print('Dragon fruit target: '+('mineminenomi:' if native else 'maresjava:')+chosen)
 pathlib.Path('dragon-target.json').write_text(json.dumps({'id':chosen,'native':native,'candidates':sorted(candidates)},indent=2))
