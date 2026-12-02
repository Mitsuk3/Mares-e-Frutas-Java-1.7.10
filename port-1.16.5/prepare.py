"""Recover only the project's own V0.2 catalog, articulated geometry and textures."""
from pathlib import Path
import zipfile, json, shutil
root = Path(__file__).resolve().parent
src = root/'src/main'
out = src/'java/br/mares/java'
out.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(root.parent/'Mares_Java_V02_Modelos_Fontes.zip') as z:
    names = z.namelist()
    for filename in ['Catalog.java','FormDefinitions.java']:
        hits=[n for n in names if n.endswith('/br/mares/java/'+filename)]
        if not hits: raise RuntimeError('Missing V0.2 source: '+filename)
        (out/filename).write_bytes(z.read(hits[0]))
    asset = src/'resources/assets/maresjava'
    for n in names:
        marker='assets/maresjava/'
        if marker not in n or n.endswith('/'): continue
        rel=Path(n.split(marker,1)[1])
        if '..' in rel.parts or rel.is_absolute(): continue
        dest=asset/rel
        dest.parent.mkdir(parents=True,exist_ok=True)
        dest.write_bytes(z.read(n))
    for lang in ['pt_BR','en_US']:
        original=asset/'lang'/ (lang+'.lang')
        if not original.exists(): continue
        translations={}
        for line in original.read_text(encoding='utf-8',errors='replace').splitlines():
            if '=' in line and line.startswith('item.') and '.name=' in line:
                key,value=line.split('=',1)
                translations['item.maresjava.'+key[5:-5]]=value
        (asset/'lang'/(lang.lower()+'.json')).write_text(json.dumps(translations,ensure_ascii=False),encoding='utf-8')
    old=asset/'textures/items'
    new=asset/'textures/item'
    if old.exists():
        shutil.copytree(old,new,dirs_exist_ok=True)
        models=asset/'models/item';models.mkdir(parents=True,exist_ok=True)
        for p in new.glob('*.png'):
            (models/(p.stem+'.json')).write_text(json.dumps({'parent':'item/generated','textures':{'layer0':'maresjava:item/'+p.stem}}))
    forms=asset/'textures/forms'
    print('Recovered',len(list(forms.glob('*.png'))),'form textures and',len(list(new.glob('*.png'))),'item textures')
    if len(list(forms.glob('*.png'))) < 17: raise RuntimeError('Incomplete form textures')
