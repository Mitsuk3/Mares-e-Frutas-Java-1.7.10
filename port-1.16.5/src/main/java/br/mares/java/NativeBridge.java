package br.mares.java;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/** Optional runtime adapter: no original models, code, or textures are bundled. */
final class NativeBridge {
    static final String MOD="mineminenomi";
    static final Map<String,String> ALIASES=new LinkedHashMap<>();
    static {
        ALIASES.put("bara_bara_festival","bara_bara_festival");
        ALIASES.put("bari_barrier","barrier");
        ALIASES.put("bari_barrier_crash","barrier_crash");
        ALIASES.put("doa_air_door","air_door");
        ALIASES.put("doa_door_door","door_door");
        ALIASES.put("doku_hydra","hydra");
        ALIASES.put("doku_venom_demon","venom_demon");
        ALIASES.put("doku_venom_road","venom_road");
        ALIASES.put("gomu_bazooka","gomu_gomu_no_bazooka");
        ALIASES.put("gomu_gatling","gomu_gomu_no_gatling");
        ALIASES.put("gomu_gear_fifth","gear_fifth");
        ALIASES.put("gomu_gear_fourth","gear_fourth");
        ALIASES.put("gomu_gear_second","gear_second");
        ALIASES.put("gomu_gear_third","gear_third");
        ALIASES.put("gomu_pistol","gomu_gomu_no_pistol");
        ALIASES.put("gomu_rocket","gomu_gomu_no_rocket");
        ALIASES.put("goro_el_thor","el_thor");
        ALIASES.put("goro_raigo","raigo");
        ALIASES.put("goro_sango","sango");
        ALIASES.put("goro_spark_step","spark_step");
        ALIASES.put("goro_vari","vari");
        ALIASES.put("hie_ice_age","ice_age");
        ALIASES.put("hie_ice_ball","ice_ball");
        ALIASES.put("hie_ice_block_pheasant","ice_block_pheasant");
        ALIASES.put("hie_ice_time","ice_time");
        ALIASES.put("horo_mini_hollow","mini_hollow");
        ALIASES.put("horo_negative_hollow","negative_hollow");
        ALIASES.put("ito_overheat","overheat");
        ALIASES.put("ito_parasite","parasite");
        ALIASES.put("jiki_attract","attract");
        ALIASES.put("jiki_punk_gibson","punk_gibson");
        ALIASES.put("jiki_repel","repel");
        ALIASES.put("kage_black_box","black_box");
        ALIASES.put("kage_brick_bat","brick_bat");
        ALIASES.put("magu_meigo","meigo");
        ALIASES.put("mera_heat_dash","heat_dash");
        ALIASES.put("mera_hibashira","hibashira");
        ALIASES.put("mera_higan","higan");
        ALIASES.put("mera_hiken","hiken");
        ALIASES.put("moku_white_blow","white_blow");
        ALIASES.put("moku_white_launcher","white_launcher");
        ALIASES.put("moku_white_out","white_out");
        ALIASES.put("moku_white_snake","white_snake");
        ALIASES.put("nikyu_pad_ho","pad_ho");
        ALIASES.put("nikyu_push","nikyu_push");
        ALIASES.put("nikyu_ursus_shock","ursus_shock");
        ALIASES.put("ope_counter_shock","counter_shock");
        ALIASES.put("ope_injection_shot","injection_shot");
        ALIASES.put("ope_room","room");
        ALIASES.put("ope_shambles","shambles");
        ALIASES.put("ope_takt","takt");
        ALIASES.put("pika_flash","flash");
        ALIASES.put("pika_light_acceleration","light_acceleration");
        ALIASES.put("pika_yasakani_no_magatama","yasakani_no_magatama");
        ALIASES.put("pika_yata_no_kagami","yata_no_kagami");
        ALIASES.put("suna_desert_spada","desert_spada");
        ALIASES.put("suna_sables","sables");
        ALIASES.put("yami_black_hole","black_hole");
        ALIASES.put("yami_dark_matter","dark_matter");
        ALIASES.put("yami_kurouzu","kurouzu");
        ALIASES.put("yami_liberation","liberation");
        ALIASES.put("neko_animal","leopard_walk_point");
        ALIASES.put("neko_hybrid","leopard_heavy_point");
        ALIASES.put("ushi_animal","bison_walk_point");
        ALIASES.put("ushi_hybrid","bison_heavy_point");
        ALIASES.put("ryu_animal","allosaurus_walk_point");
        ALIASES.put("ryu_hybrid","allosaurus_heavy_point");
        ALIASES.put("tori_animal","phoenix_fly_point");
        ALIASES.put("tori_hybrid","phoenix_assault_point");
    }
    static boolean loaded(){return ModList.get().isLoaded(MOD);}
    static Item fruit(String key){
        if(!loaded())return null;
        String name=key+"_"+key+"_no_mi";
        switch(key){
            case "neko":name="neko_neko_no_mi_model_leopard";break;
            case "ushi":name="ushi_ushi_no_mi_model_bison";break;
            case "ryu":name="ryu_ryu_no_mi_model_allosaurus";break;
            case "tori":name="tori_tori_no_mi_model_phoenix";break;
            case "inu":return null;
        }
        ResourceLocation id=new ResourceLocation(MOD,name);
        return ForgeRegistries.ITEMS.containsKey(id)?ForgeRegistries.ITEMS.getValue(id):null;
    }
    static Object unwrap(Object value)throws ReflectiveOperationException{
        if(value instanceof Optional)return ((Optional<?>)value).orElse(null);
        if(value instanceof net.minecraftforge.common.util.LazyOptional)return ((net.minecraftforge.common.util.LazyOptional<?>)value).orElse(null);
        return value;
    }
    static Object call(Object receiver,String name,Object... args)throws ReflectiveOperationException{
        Class<?> c=receiver instanceof Class?(Class<?>)receiver:receiver.getClass();
        for(Method m:c.getMethods()){
            if(!m.getName().equals(name)||m.getParameterCount()!=args.length)continue;
            if(receiver instanceof Class&&!Modifier.isStatic(m.getModifiers()))continue;
            boolean valid=true;
            for(int i=0;i<args.length;i++)if(args[i]!=null&&!m.getParameterTypes()[i].isInstance(args[i]))valid=false;
            if(!valid)continue;
            return m.invoke(receiver instanceof Class?null:receiver,args);
        }
        throw new NoSuchMethodException(c.getName()+"."+name);
    }
    static Object cap(ServerPlayerEntity player)throws ReflectiveOperationException{
        for(String name:new String[]{"AbilityCapability","AbilityDataCapability"}){
            try{
                Class<?> type=Class.forName("xyz.pixelatedw.mineminenomi.data.entity.ability."+name);
                try{return unwrap(call(type,"get",player));}
                catch(NoSuchMethodException ex){return unwrap(call(type,"getLazy",player));}
            }catch(ClassNotFoundException|NoSuchMethodException ignored){}
        }
        throw new ClassNotFoundException("Native ability capability");
    }
    static Iterable<?> equipped(Object data)throws ReflectiveOperationException{
        Object raw;
        try{raw=call(data,"getEquippedAbilities");}catch(NoSuchMethodException ex){raw=call(data,"getRawEquippedAbilities");}
        if(raw instanceof Iterable)return (Iterable<?>)raw;
        if(raw instanceof Object[])return Arrays.asList((Object[])raw);
        throw new IllegalStateException("Unsupported equipped-ability collection");
    }
    static String normalize(Object v){
        String s=String.valueOf(v).toLowerCase(Locale.ROOT);
        if(s.contains(":"))s=s.substring(s.lastIndexOf(':')+1);
        if(s.contains("."))s=s.substring(s.lastIndexOf('.')+1);
        return s.replaceAll("[^a-z0-9]","");
    }
    static boolean same(Object ability,String target){
        Object core;
        try{core=call(ability,"getCore");}catch(ReflectiveOperationException ex){core=ability;}
        if(core==null)return false;
        for(String m:new String[]{"getRegistryKey","getRegistryName","getId","getUnlocalizedName","getDisplayNameOld"}){
            try{if(normalize(call(core,m)).equals(normalize(target)))return true;}catch(ReflectiveOperationException ignored){}
        }
        return false;
    }
    // 0 = no mapping / standalone; 1 = handed off; -1 = mapped but unavailable.
    static int activate(ServerPlayerEntity player,String key){
        if(!loaded()||!ALIASES.containsKey(key))return 0;
        try{
            Object data=cap(player);
            if(data==null){MaresPort.tell(player,"Dados de habilidades nativas indisponiveis.");return -1;}
            for(Object a:equipped(data)){
                a=unwrap(a);
                if(a==null||!same(a,ALIASES.get(key)))continue;
                // Only already equipped native skills. No unlocks, no elevated permissions.
                call(a,"use",player);
                return 1;
            }
            MaresPort.tell(player,"Equipe a habilidade "+ALIASES.get(key)+" no menu nativo (R).");
            return -1;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){
            MaresPort.tell(player,"Integracao indisponivel nesta versao: "+ex.getClass().getSimpleName());
            return -1;
        }
    }
    static boolean hasEquipped(ServerPlayerEntity p,String target){
        if(!loaded())return false;
        try{
            Object d=cap(p);if(d==null)return false;
            for(Object a:equipped(d)){a=unwrap(a);if(a!=null&&same(a,target))return true;}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        return false;
    }
    static boolean ready(ServerPlayerEntity p){
        try{return loaded()&&cap(p)!=null;}catch(ReflectiveOperationException|RuntimeException|LinkageError ex){return false;}
    }
}
