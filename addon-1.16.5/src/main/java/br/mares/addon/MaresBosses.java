package br.mares.addon;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.attributes.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.*;
final class MaresBosses{
 enum Kind{
  AKAINU("akainu","magu_magu_no_mi",1.35f,2.9f,220,"dai_funka","meigo","ryusei_kazan"),
  BLACKBEARD("blackbeard","yami_yami_no_mi",1.9f,2.8f,300,"kurouzu","black_hole"),
  DOFLAMINGO("doflamingo","ito_ito_no_mi",1.1f,3.1f,200,"tamaito","overheat","kumo_no_sugaki"),
  KAIDO("kaido","",2.2f,3.8f,420),
  BIG_MOM("big_mom","soru_soru_no_mi",3f,3.6f,400);
  final String id,fruit;final float width,height;final double hp;final Set<String> powers;
  Kind(String i,String f,float w,float h,double health,String... ids){id=i;fruit=f;width=w;height=h;hp=health;powers=new LinkedHashSet<>(Arrays.asList(ids));}
  String fruitId(){return this==KAIDO?DragonTarget.ID:fruit;}
 }
 static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.ENTITIES,Addon.ID);
 static final Map<Kind,RegistryObject<EntityType<MaresBossEntity>>> ALL=new EnumMap<>(Kind.class);
 static{for(Kind k:Kind.values())ALL.put(k,TYPES.register(k.id,()->EntityType.Builder.<MaresBossEntity>of((type,world)->new MaresBossEntity(type,world,k),EntityClassification.MONSTER).sized(k.width,k.height).clientTrackingRange(10).build(Addon.ID+":"+k.id)));}
 static void register(IEventBus bus){TYPES.register(bus);bus.addListener(MaresBosses::attributes);}
 static void attributes(EntityAttributeCreationEvent e){for(Kind k:Kind.values())e.put(ALL.get(k).get(),net.minecraft.entity.monster.MonsterEntity.createMonsterAttributes().add(Attributes.MAX_HEALTH,k.hp).add(Attributes.MOVEMENT_SPEED,.25).add(Attributes.ATTACK_DAMAGE,9).add(Attributes.FOLLOW_RANGE,32).add(Attributes.KNOCKBACK_RESISTANCE,.65).build());}
}