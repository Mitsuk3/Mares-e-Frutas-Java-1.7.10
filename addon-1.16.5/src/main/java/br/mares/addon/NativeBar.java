package br.mares.addon;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.particles.*;
import net.minecraft.potion.*;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;
import xyz.pixelatedw.mineminenomi.api.abilities.Ability;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCategory;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
import xyz.pixelatedw.mineminenomi.api.abilities.IAbility;
import xyz.pixelatedw.mineminenomi.items.AkumaNoMiItem;
import xyz.pixelatedw.mineminenomi.wypi.WyRegistry;

public final class NativeBar extends Ability {
    static final Map<String,List<AbilityCore<NativeBar>>> ATTACH=new LinkedHashMap<>();
    static final Set<String> ATTACHED=new LinkedHashSet<>();
    static final org.apache.logging.log4j.Logger LOG=org.apache.logging.log4j.LogManager.getLogger("MaresNativeBar");
    static final AbilityCore<NativeBar> THREADS=make("Mares Animal Threads","ito_ito_no_mi","animal_threads",10,"Command nearby animals. Sneak to release or cycle.");
    static final AbilityCore<NativeBar> SKY=make("Mares Thread Glide","ito_ito_no_mi","thread_glide",100,"Glide forward on a thread for a short time.");
    static final AbilityCore<NativeBar> SILENT=make("Mares Silent Step","suke_suke_no_mi","silent_step",240,"Temporary invisibility and quiet movement speed.");
    static final AbilityCore<NativeBar> SAND=make("Mares Sand Step","suna_suna_no_mi","sand_step",120,"A brief desert travel boost.");
    static final AbilityCore<NativeBar> SMOKE=make("Mares Smoke Veil","moku_moku_no_mi","smoke_veil",200,"Create a short-lived smoke veil and movement boost.");
    static final AbilityCore<NativeBar> PHOENIX=make("Mares Blue Flame Recovery","tori_tori_no_mi_model_phoenix","blue_recovery",400,"Recover health with blue-flame visual effects.");
    static final AbilityCore<NativeBar> BARRIER=make("Mares Barrier Shelter","bari_bari_no_mi","barrier_shelter",280,"A short defensive shield with a ring of particles.");
    static final AbilityCore<NativeBar> BUKU=make("Mares Book Study","buku_buku_no_mi","book_study",160,"Study and reveal nearby creatures for a short time.");
    static final AbilityCore<NativeBar> BUKU_REST=make("Mares Book Refuge","buku_buku_no_mi","book_refuge",280,"Temporary regeneration and resistance while resting.");
    static final AbilityCore<NativeBar> MIRA=make("Mares Mirror Reflection","mira_mira_no_mi","mirror_reflection",220,"Reflective defensive stance.");
    static final AbilityCore<NativeBar> MIRA_VEIL=make("Mares Mirror Veil","mira_mira_no_mi","mirror_veil",240,"Brief optical disguise.");
    static final AbilityCore<NativeBar> FUKU=make("Mares Clothing Warmth","fuku_fuku_no_mi","clothing_warmth",200,"Temporary protective outfit effect.");
    static final AbilityCore<NativeBar> FUKU_LIGHT=make("Mares Light Outfit","fuku_fuku_no_mi","light_outfit",180,"Light clothing grants a movement boost.");
    static final AbilityCore<NativeBar> KIBI=make("Mares Animal Harmony","kibi_kibi_no_mi","animal_harmony",200,"Calm nearby animals and briefly guide them.");
    static final AbilityCore<NativeBar> KIBI_CARE=make("Mares Animal Care","kibi_kibi_no_mi","animal_care",240,"Recover health of nearby animals.");
    static final AbilityCore<NativeBar> BEETLE_WALK=make("Mares Beetle Walk Point","mushi_mushi_no_mi_model_kabutomushi","beetle_walk",20,"Toggle a fully articulated beetle animal form.");
    static final AbilityCore<NativeBar> BEETLE_HYBRID=make("Mares Beetle Heavy Point","mushi_mushi_no_mi_model_kabutomushi","beetle_heavy",20,"Toggle the beetle hybrid form.");
    static final AbilityCore<NativeBar> BEETLE_SHELL=make("Mares Beetle Shell","mushi_mushi_no_mi_model_kabutomushi","beetle_shell",200,"Briefly reinforce the shell.");
    static final AbilityCore<NativeBar> HORNET_WALK=make("Mares Hornet Fly Point","mushi_mushi_no_mi_model_suzumebachi","hornet_walk",20,"Toggle a winged hornet form.");
    static final AbilityCore<NativeBar> HORNET_HYBRID=make("Mares Hornet Heavy Point","mushi_mushi_no_mi_model_suzumebachi","hornet_heavy",20,"Toggle the hornet hybrid form.");
    static final AbilityCore<NativeBar> HORNET_GLIDE=make("Mares Hornet Glide","mushi_mushi_no_mi_model_suzumebachi","hornet_glide",100,"A controlled forward glide.");
    static final AbilityCore<NativeBar> DRAGON_WALK=make("Mares Azure Dragon Form",DragonTarget.ID,"dragon_walk",20,"Transform into a long azure dragon.");
    static final AbilityCore<NativeBar> DRAGON_HYBRID=make("Mares Azure Dragon Hybrid",DragonTarget.ID,"dragon_heavy",20,"Transform into the humanoid dragon hybrid.");
    static final AbilityCore<NativeBar> DRAGON_BREATH=make("Mares Dragon Flame Breath",DragonTarget.ID,"dragon_breath",160,"Animated flame beam with permitted block destruction.");
    static final AbilityCore<NativeBar> DRAGON_FLIGHT=make("Mares Flame Cloud Flight",DragonTarget.ID,"dragon_flight",40,"Tatsumaki in dragon form; Daiitoku Raimei in hybrid form. Double tap jump to fly.");
    static final AbilityCore<NativeBar> DRAGON_DASH=make("Mares Cloud Dash",DragonTarget.ID,"dragon_dash",100,"Kaifu in dragon form; Raimei Hakke in hybrid form.");
    static final AbilityCore<NativeBar> DRAGON_ROAR=make("Mares Dragon Roar",DragonTarget.ID,"dragon_roar",220,"Conqueror Roar in dragon form; Haki Punch in hybrid form.");
    static final AbilityCore<NativeBar> DRAGON_SCALES=make("Mares Azure Scales",DragonTarget.ID,"dragon_scales",240,"Kaen Daiko in dragon form; Kosanze Ragnaraku in hybrid form.");
    static final AbilityCore<NativeBar> DRAGON_GUNDARI=make("Mares Gundari Ryuseigun",DragonTarget.ID,"dragon_gundari",140,"Hybrid-only repeating fictional energy attack with the original animation.");
    static final AbilityCore<NativeBar> TSUNAMI=make("Mares Tsunami","gura_gura_no_mi","gura_tsunami",500,"Raise a traveling giant tidal wave with modeled water and foam.");
    public static final AbilityCore<NativeBar> INSTANCE=THREADS;
    final String fruit,kind;
    final int cooldown;
    private NativeBar(AbilityCore<?> c,String f,String k,int ticks){super(c);this.isNew=true;fruit=f;kind=k;cooldown=ticks;addUseEvent(this::activate);}
    static AbilityCore<NativeBar> make(String n,String f,String k,int ticks,String desc){
        AbilityCore<NativeBar> core=new AbilityCore.Builder<NativeBar>(n,AbilityCategory.DEVIL_FRUITS,c->new NativeBar(c,f,k,ticks))
          .setIcon(new ResourceLocation("maresjava","textures/abilities/"+k+".png"))
          .addDescriptionLine(desc).build();
        ATTACH.computeIfAbsent(f,x->new ArrayList<>()).add(core);
        return core;
    }
    private void activate(LivingEntity entity,IAbility ability){
        if(!(entity instanceof ServerPlayerEntity))return;
        ServerPlayerEntity p=(ServerPlayerEntity)entity;
        if(!fruit.equals(NativeFruit.id(p))){Addon.tell(p,"Fruta necessaria: "+fruit+" | fruta atual: "+NativeFruit.id(p));LOG.warn("Mares ability {} blocked for fruit {}",kind,NativeFruit.id(p));return;}
        if(apply(p)){p.getPersistentData().putString("mares_last_activated",kind);p.getPersistentData().putLong("mares_last_activation_tick",p.level.getGameTime());LOG.debug("Mares ability activated: {}",kind);this.cooldownComponent.startCooldown(entity,cooldown);Progress.record(p,fruit);if(!kind.endsWith("_walk")&&!kind.endsWith("_heavy"))OriginalForms.sound(p,"ability");if(Progress.awake(p,fruit)){p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED,40,0));ring(p,ParticleTypes.ENCHANT,1.7);}}
    }
    boolean apply(ServerPlayerEntity p){
      switch(kind){
        case "animal_threads": return CreatureCompat.useFromBar(p);
        case "thread_glide": p.addEffect(new EffectInstance(Effects.SLOW_FALLING,100,0));p.setDeltaMovement(p.getLookAngle().scale(.65).add(0,.35,0));p.hurtMarked=true;ring(p,ParticleTypes.END_ROD,1.2);return true;
        case "silent_step": p.addEffect(new EffectInstance(Effects.INVISIBILITY,120,0));p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED,120,0));ring(p,ParticleTypes.CLOUD,.8);return true;
        case "sand_step": p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED,100,1));ring(p,ParticleTypes.CLOUD,1.3);return true;
        case "smoke_veil": p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED,60,0));ring(p,ParticleTypes.LARGE_SMOKE,2.3);ring(p,ParticleTypes.CAMPFIRE_COSY_SMOKE,1.1);return true;
        case "blue_recovery": p.addEffect(new EffectInstance(Effects.REGENERATION,100,1));ring(p,ParticleTypes.SOUL_FIRE_FLAME,1.5);return true;
        case "barrier_shelter": p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,100,1));ring(p,ParticleTypes.END_ROD,2.0);return true;
        case "book_study": for(LivingEntity x:p.level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(12),x->x!=p&&x.isAlive()))x.addEffect(new EffectInstance(Effects.GLOWING,80,0));ring(p,ParticleTypes.ENCHANT,1.4);return true;
        case "book_refuge": p.addEffect(new EffectInstance(Effects.REGENERATION,80,0));p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,80,0));ring(p,ParticleTypes.ENCHANT,1.2);return true;
        case "mirror_reflection": p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,100,1));ring(p,ParticleTypes.END_ROD,1.5);return true;
        case "mirror_veil": p.addEffect(new EffectInstance(Effects.INVISIBILITY,100,0));ring(p,ParticleTypes.END_ROD,.8);return true;
        case "clothing_warmth": p.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE,160,0));ring(p,ParticleTypes.CLOUD,1);return true;
        case "light_outfit": p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED,140,1));p.addEffect(new EffectInstance(Effects.SLOW_FALLING,80,0));ring(p,ParticleTypes.CLOUD,1);return true;
        case "animal_harmony": return CreatureCompat.useFromBar(p);
        case "animal_care": for(net.minecraft.entity.passive.AnimalEntity x:p.level.getEntitiesOfClass(net.minecraft.entity.passive.AnimalEntity.class,p.getBoundingBox().inflate(8),x->x.isAlive()))x.heal(3);ring(p,ParticleTypes.HEART,2);return true;
        case "beetle_walk": return OriginalForms.toggle(p,"beetle_walk");
        case "beetle_heavy": return OriginalForms.toggle(p,"beetle_heavy");
        case "beetle_shell": p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,120,1));OriginalForms.sound(p,"shell");ring(p,ParticleTypes.CRIT,1.3);return true;
        case "hornet_walk": return OriginalForms.toggle(p,"hornet_walk");
        case "hornet_heavy": return OriginalForms.toggle(p,"hornet_heavy");
        case "hornet_glide": p.addEffect(new EffectInstance(Effects.SLOW_FALLING,100,0));p.setDeltaMovement(p.getLookAngle().scale(.8).add(0,.3,0));p.hurtMarked=true;OriginalForms.sound(p,"wings");return true;
        case "gura_tsunami": return TsunamiPower.start(p);
        case "dragon_walk": return OriginalForms.toggle(p,"dragon_walk");
        case "dragon_heavy": return OriginalForms.toggle(p,"dragon_heavy");
        case "dragon_breath": return DragonPowers.breath(p);
        case "dragon_flight": return DragonPowers.flight(p);
        case "dragon_dash": return DragonPowers.dash(p);
        case "dragon_roar": return DragonPowers.roar(p);
        case "dragon_scales": return DragonPowers.scales(p);
        case "dragon_gundari": return DragonPowers.gundari(p);
        default:return ExpansionPowers.apply(p,kind);
      }
    }
    static void ring(ServerPlayerEntity p,IParticleData particle,double radius){
        ServerWorld world=(ServerWorld)p.level;
        for(int i=0;i<24;i++){double angle=i*Math.PI/12;world.sendParticles(particle,p.getX()+Math.cos(angle)*radius,p.getY()+.8+.22*Math.sin(2*angle),p.getZ()+Math.sin(angle)*radius,1,0,.04,0,.005);}
    }
    static void register(){for(List<AbilityCore<NativeBar>> list:ATTACH.values())for(AbilityCore<NativeBar> a:list)WyRegistry.registerAbility(a);}
    static void setup(FMLCommonSetupEvent e){e.enqueueWork(NativeBar::attach);}
    static void attach(){
      for(Map.Entry<String,List<AbilityCore<NativeBar>>> entry:ATTACH.entrySet()){
        ResourceLocation id=new ResourceLocation("mineminenomi",entry.getKey());
        if(!ForgeRegistries.ITEMS.containsKey(id))id=new ResourceLocation(Addon.ID,entry.getKey());
        Item item=ForgeRegistries.ITEMS.getValue(id);
        if(!(item instanceof AkumaNoMiItem)){LOG.warn("Native fruit unavailable: "+entry.getKey());continue;}
        AkumaNoMiItem fruit=(AkumaNoMiItem)item;
        AbilityCore<?>[] current=fruit.getAbilities();
        List<AbilityCore<?>> result=new ArrayList<>();
        if(current!=null)Collections.addAll(result,current);
        for(AbilityCore<NativeBar> a:entry.getValue())if(!result.contains(a))result.add(a);
        fruit.setAbilities(result.toArray(new AbilityCore<?>[0]));
        for(AbilityCore<NativeBar> a:entry.getValue())if(Arrays.asList(fruit.getAbilities()).contains(a))ATTACHED.add(a.getId());
      }
      LOG.info("Mares ability attachments verified in native arrays: "+ATTACHED.size());
    }
}
