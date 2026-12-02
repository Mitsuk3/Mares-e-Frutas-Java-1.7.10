#!/usr/bin/env python3
import pathlib, zipfile, json, re, sys, subprocess
jar=sys.argv[1]
with zipfile.ZipFile(jar) as z:
    names=z.namelist()
    lang={}
    for n in names:
        if n.startswith('assets/mineminenomi/lang/') and n.lower().endswith('en_us.json'):
            lang=json.loads(z.read(n));break
    native={k.split('.')[-1] for k in lang if k.startswith('ability.mineminenomi.')}
    reference=pathlib.Path('port-1.16.5/src/main/java/br/mares/java/NativeBridge.java').read_text()
    aliases=dict(re.findall(r'ALIASES.put\("([^"]+)","([^"]+)"\)',reference))
    candidates=[]
    with zipfile.ZipFile('Mares_Java_V02_Modelos_Fontes.zip') as old:
        n=next(n for n in old.namelist() if n.endswith('/Catalog.java'))
        src=old.read(n).decode(errors='replace')
        pathlib.Path('catalog-reference.txt').write_text(src)
        ids=set(re.findall(r'"([a-z][a-z0-9]+_[a-z0-9_]+)"',src))
        for k in sorted(ids):
            options={k,aliases.get(k,''),k.split('_',1)[1]}
            if options & native:continue
            candidates.append(k)
    pathlib.Path('native-diff.json').write_text(json.dumps({'native_ability_ids':sorted(native),'previous_aliases':aliases,'unmatched_catalog_candidates':candidates,'warning':'Candidate strings, not proof of missing powers; check semantic equivalents.'},indent=2))
    classes=[n[:-6].replace('/','.') for n in names if n.endswith('.class') and n.rsplit('/',1)[-1] in ('AkumaNoMiItem.class','AbilityCore.class','AbilityCore$Builder.class','Ability.class','IAbilityData.class','AbilityDataCapability.class','IDevilFruit.class','DevilFruitCapability.class','WyRegistry.class')]
    with open('native-api.txt','w') as out:
        for c in classes:
            subprocess.run(['javap','-public','-classpath',jar,c],stdout=out,stderr=subprocess.STDOUT,check=False)
