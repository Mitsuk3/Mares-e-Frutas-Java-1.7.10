#!/usr/bin/env python3
# Audit the installed 1.16.5 binary without including it in our artifact.
import zipfile, sys, json, pathlib, re
z=zipfile.ZipFile(sys.argv[1])
names=set(z.namelist())
aliases=dict(re.findall(r'ALIASES.put\("([^"]+)","([^"]+)"\)',pathlib.Path('port-1.16.5/src/main/java/br/mares/java/NativeBridge.java').read_text()))
language={}
for n in ('assets/mineminenomi/lang/en_us.json','assets/mineminenomi/lang/en_US.json'):
    if n in names: language=json.loads(z.read(n));break
ids={k.split('.')[-1] for k in language if k.startswith('ability.mineminenomi.') and k.count('.')==2}
report={'jar_bytes':pathlib.Path(sys.argv[1]).stat().st_size,'capabilities':[n for n in sorted(names) if '/data/entity/ability/' in n and n.endswith('Capability.class')],'reference_aliases':len(aliases),'confirmed_language_ids':{k:v for k,v in aliases.items() if v in ids},'unconfirmed_aliases':{k:v for k,v in aliases.items() if v not in ids},'model_related_classes':sum('/model/' in n and n.endswith('.class') for n in names),'animation_related_classes':sum('animation' in n.lower() and n.endswith('.class') for n in names)}
pathlib.Path('native-audit.json').write_text(json.dumps(report,indent=2))
print(json.dumps(report,indent=2))
