import sys,zipfile,json,pathlib,re,struct,zlib,math
root=pathlib.Path(__file__).resolve().parent
assets=root/'src/main/resources/assets/maresjava'
candidates=[["chiyu_chiyu_no_mi","Chiyu Chiyu no Mi","healing","Cura restauradora","Heal nearby allies and animals.",[245,130,174],["healing fruit","heal heal fruit"]],["kobu_kobu_no_mi","Kobu Kobu no Mi","encouragement","Encorajamento","Encourage allies with temporary strength.",[230,142,62],["pump pump fruit"]],["riki_riki_no_mi","Riki Riki no Mi","strength","Força colossal","Gain temporary strength and resistance.",[201,63,67],["strong strong fruit"]],["giro_giro_no_mi","Giro Giro no Mi","vision","Visão penetrante","Reveal nearby creatures.",[135,83,190],["glare glare fruit"]],["hiso_hiso_no_mi","Hiso Hiso no Mi","animal_voice","Voz dos animais","Interact with nearby animals.",[84,182,106],["whisper whisper fruit"]],["guru_guru_no_mi","Guru Guru no Mi","propeller","Propulsão giratória","Spin upward and glide.",[81,174,210],["spin spin fruit"]],["awa_awa_no_mi","Awa Awa no Mi","soap","Bolhas de sabão","Weaken hostile creatures nearby.",[223,156,220],["bubble bubble fruit"]],["ami_ami_no_mi","Ami Ami no Mi","net","Rede de captura","Immobilize nearby hostile creatures briefly.",[119,155,81],["net net fruit"]],["nagi_nagi_no_mi","Nagi Nagi no Mi","silence","Campo silencioso","Mute the user's sounds for a short time.",[112,118,173],["calm calm fruit"]],["mosa_mosa_no_mi","Mosa Mosa no Mi","growth","Crescimento vegetal","Accelerate nearby crop growth.",[86,158,53],["grow grow fruit"]],["wapu_wapu_no_mi","Wapu Wapu no Mi","warp","Teletransporte","Move to a safe nearby visible location.",[115,73,207],["warp warp fruit"]],["woshu_woshu_no_mi","Woshu Woshu no Mi","wash","Lavagem purificadora","Remove negative potion effects.",[164,200,219],["wash wash fruit"]]]
catalog=["gomu_gomu_no_mi","bara_bara_no_mi","sube_sube_no_mi","bomu_bomu_no_mi","kiro_kiro_no_mi","hana_hana_no_mi","doru_doru_no_mi","baku_baku_no_mi","mane_mane_no_mi","supa_supa_no_mi","toge_toge_no_mi","ori_ori_no_mi","bane_bane_no_mi","ito_ito_no_mi","noro_noro_no_mi","doa_doa_no_mi","awa_awa_no_mi","beri_beri_no_mi","sabi_sabi_no_mi","shari_shari_no_mi","horo_horo_no_mi","yomi_yomi_no_mi","kage_kage_no_mi","suke_suke_no_mi","nikyu_nikyu_no_mi","toshi_toshi_no_mi","jiki_jiki_no_mi","ope_ope_no_mi","shiro_shiro_no_mi","wara_wara_no_mi","oto_oto_no_mi","garu_garu_no_mi","horu_horu_no_mi","choki_choki_no_mi","gura_gura_no_mi","kira_kira_no_mi","poke_poke_no_mi","woshu_woshu_no_mi","fuwa_fuwa_no_mi","deka_deka_no_mi","mato_mato_no_mi","fuku_fuku_no_mi","hobi_hobi_no_mi","buki_buki_no_mi","guru_guru_no_mi","beta_beta_no_mi","zushi_zushi_no_mi","bari_bari_no_mi","nui_nui_no_mi","giro_giro_no_mi","ato_ato_no_mi","jake_jake_no_mi","pamu_pamu_no_mi","sui_sui_no_mi","ton_ton_no_mi","hira_hira_no_mi","ishi_ishi_no_mi","fude_fude_no_mi","nagi_nagi_no_mi","chiyu_chiyu_no_mi","maki_maki_no_mi","soru_soru_no_mi","mira_mira_no_mi","pero_pero_no_mi","bisu_bisu_no_mi","bata_bata_no_mi","buku_buku_no_mi","kuri_kuri_no_mi","shibo_shibo_no_mi","memo_memo_no_mi","mochi_mochi_no_mi","hoya_hoya_no_mi","netsu_netsu_no_mi","kuku_kuku_no_mi","gocha_gocha_no_mi","oshi_oshi_no_mi","kobu_kobu_no_mi","kibi_kibi_no_mi","toki_toki_no_mi","juku_juku_no_mi","shiku_shiku_no_mi","wapu_wapu_no_mi","riki_riki_no_mi","nomi_nomi_no_mi","shima_shima_no_mi","gabu_gabu_no_mi","muchi_muchi_no_mi","nori_nori_no_mi","tsutsu_tsutsu_no_mi","iku_iku_no_mi","aro_aro_no_mi","iba_iba_no_mi","moku_moku_no_mi","suna_suna_no_mi","mera_mera_no_mi","goro_goro_no_mi","hie_hie_no_mi","yami_yami_no_mi","pika_pika_no_mi","magu_magu_no_mi","susu_susu_no_mi","numa_numa_no_mi","gasu_gasu_no_mi","yuki_yuki_no_mi","mori_mori_no_mi","ushi_ushi_no_mi_model_bison","hito_hito_no_mi","tori_tori_no_mi_model_falcon","inu_inu_no_mi_model_dachshund","mogu_mogu_no_mi","inu_inu_no_mi_model_jackal","uma_uma_no_mi","neko_neko_no_mi_model_leopard","inu_inu_no_mi_model_wolf","zou_zou_no_mi","ushi_ushi_no_mi_model_giraffe","hebi_hebi_no_mi_model_king_cobra","hebi_hebi_no_mi_model_anaconda","tama_tama_no_mi","kame_kame_no_mi","sara_sara_no_mi_model_axolotl","mushi_mushi_no_mi_model_kabutomushi","mushi_mushi_no_mi_model_suzumebachi","tori_tori_no_mi_model_albatross","inu_inu_no_mi_model_tanuki","batto_batto_no_mi","rako_rako_no_mi","inu_inu_no_mi_model_hound","ryu_ryu_no_mi_model_allosaurus","zou_zou_no_mi_model_mammoth","ryu_ryu_no_mi_model_spinosaurus","ryu_ryu_no_mi_model_pteranodon","ryu_ryu_no_mi_model_brachiosaurus","ryu_ryu_no_mi_model_pachycephalosaurus","ryu_ryu_no_mi_model_triceratops","kumo_kumo_no_mi_model_rosamygale_grauvogeli","neko_neko_no_mi_model_saber_tiger","hito_hito_no_mi_model_nika","tori_tori_no_mi_model_phoenix","hito_hito_no_mi_model_daibutsu","uo_uo_no_mi_model_seiryu","inu_inu_no_mi_model_kyubi_no_kitsune","hebi_hebi_no_mi_model_yamata_no_orochi","hito_hito_no_mi_model_onyudo","inu_inu_no_mi_model_okuchi_no_makami","uma_uma_no_mi_model_pegasus","ryu_ryu_no_mi_model_kirin","risu_risu_no_mi_model_ratatoskr","ryu_ryu_no_mi_model_nidhoggr","goe_goe_no_mi","kachi_kachi_no_mi","toro_toro_no_mi","ame_ame_no_mi","noko_noko_no_mi","modo_modo_no_mi","mosa_mosa_no_mi","goru_goru_no_mi","raki_raki_no_mi","nuke_nuke_no_mi","gasha_gasha_no_mi","bijo_bijo_no_mi","uta_uta_no_mi","hiso_hiso_no_mi","kama_kama_no_mi","atsu_atsu_no_mi","ami_ami_no_mi","peto_peto_no_mi","koro_koro_no_mi","moa_moa_no_mi","kyubu_kyubu_no_mi","jara_jara_no_mi","iro_iro_no_mi"]
addon=set(['buku_buku_no_mi','mira_mira_no_mi','fuku_fuku_no_mi','kibi_kibi_no_mi','mushi_mushi_no_mi_model_kabutomushi','mushi_mushi_no_mi_model_suzumebachi','uo_uo_no_mi_model_seiryu'])
def norm(s):return re.sub('[^a-z0-9]','',str(s).lower())
with zipfile.ZipFile(sys.argv[1]) as z:
 lang=json.loads(z.read('assets/mineminenomi/lang/en_us.json'))
 names={n.rsplit('/',1)[-1][:-5] for n in z.namelist() if n.startswith('assets/mineminenomi/models/item/') and n.endswith('.json')}
 vals={k.split('.')[-1]:v for k,v in lang.items() if k.startswith('item.mineminenomi.')}
 known={norm(k) for k in names|set(vals)}
 labels={norm(v) for v in vals.values()}
def present(id,aliases=()):
 key=norm(id)
 return key in known or key in labels or any(norm(a) in labels for a in aliases)
selected=[x for x in candidates if x[0] not in addon and not present(x[0],[x[1]]+x[6])]
status={k:('existing_addon' if k in addon else 'native_exact_match' if present(k) else 'new_implementation' if k in {x[0] for x in selected} else 'review_required') for k in catalog}
status['hito_hito_no_mi_model_nika']='alias_review_do_not_duplicate_gomu'
report={'scope':'named fruit candidate index from canon and anime/film; verify aliases and actual powers manually; not a complete implementation','selected':[x[0] for x in selected],'status':status}
pathlib.Path('fruit-expansion-audit.json').write_text(json.dumps(report,indent=2))
def png(path,w,h,fn):
 path.parent.mkdir(parents=True,exist_ok=True)
 def chunk(t,d):return struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d)&0xffffffff)
 buf=bytearray()
 for y in range(h):
  buf.append(0)
  for x in range(w):buf.extend(fn(x,y))
 path.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',w,h,8,6,0,0,0))+chunk(b'IDAT',zlib.compress(buf,9))+chunk(b'IEND',b''))
def write(path,text):
 path.parent.mkdir(parents=True,exist_ok=True);path.write_text(text,encoding='utf-8')
java=['package br.mares.addon;','final class GeneratedExpansion {',' static void register(){']
translations={}
for id,name,kind,pt,desc,color,aliases in selected:
 ability='Expansion '+kind.replace('_',' ').title()
 key='mares_'+ability.lower().replace(' ','_')
 java.append('  NewFruits.add('+json.dumps(id)+','+json.dumps(name)+',NativeBar.make('+json.dumps('Mares '+ability)+','+json.dumps(id)+','+json.dumps('exp_'+kind)+',180,'+json.dumps(desc)+'));')
 for locale,label in [('en_us',ability),('pt_br',pt)]:
  tr=translations.setdefault(locale,{})
  tr['item.maresjava.'+id]=name
  for ns in ('mineminenomi','maresjava'):tr['ability.'+ns+'.'+key]=label
 def sprite(x,y):
  X=(x-31.5)/23;Y=(y-35)/22;r=math.hypot(X,Y)
  if 5<y<17 and abs(x-(31+int(5*math.sin(y*.3))))<2:return (53,143,63,255)
  if r>1:return (0,0,0,0)
  swirl=math.sin(math.atan2(y%12-6,x%12-6)*2+math.hypot(x%12-6,y%12-6)*1.4)
  shade=25*(1-r)-20*(X+Y)+13*swirl
  return tuple(max(0,min(255,int(a+shade))) for a in color)+(255,)
 png(assets/'textures/item'/(id+'.png'),64,64,sprite)
 write(assets/'models/item'/(id+'.json'),json.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'maresjava:item/'+id}}))
 def icon(x,y):
  r=math.hypot(x-15.5,y-15.5)
  if r>15:return (0,0,0,0)
  shade=25*math.cos(r*.7)+15*math.sin((x+y)*.3)
  if abs(x-15.5)<2 or abs(y-15.5)<2:shade+=45
  return tuple(max(0,min(255,int(a+shade))) for a in color)+(255,)
 png(assets/'textures/abilities'/('exp_'+kind+'.png'),32,32,icon)
java+=[' }','}']
write(root/'src/main/java/br/mares/addon/GeneratedExpansion.java','\n'.join(java)+'\n')
for locale,extra in translations.items():
 path=assets/'lang'/(locale+'.json');d=json.loads(path.read_text());d.update(extra);write(path,json.dumps(d,ensure_ascii=False,indent=2))
print('Selected expansion fruits:',[x[0] for x in selected])
