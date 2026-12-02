import sys,zipfile,json
with zipfile.ZipFile(sys.argv[1]) as z:
 n=set(z.namelist())
 d=json.loads(z.read('assets/mineminenomi/lang/en_us.json'))
 for k in ['buku_buku_no_mi','mira_mira_no_mi','fuku_fuku_no_mi','kibi_kibi_no_mi','mushi_mushi_no_mi_model_kabutomushi','mushi_mushi_no_mi_model_suzumebachi']:
  assert 'item.mineminenomi.'+k not in d and 'assets/mineminenomi/models/item/'+k+'.json' not in n, 'Duplicate native fruit: '+k
print('No candidate fruit duplicates in official translation/model index')
