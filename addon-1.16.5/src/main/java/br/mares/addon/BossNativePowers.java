package br.mares.addon;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.particles.ParticleTypes;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.network.PacketDistributor;
import xyz.pixelatedw.mineminenomi.items.AkumaNoMiItem;
import xyz.pixelatedw.mineminenomi.api.abilities.*;
import xyz.pixelatedw.mineminenomi.api.helpers.AbilityHelper;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.*;
import xyz.pixelatedw.mineminenomi.data.entity.ability.*;
final class BossNativePowers{
 final MaresBossEntity owner;final List<Ability> active=new ArrayList<>();final Set<String> refused=new HashSet<>();int cursor;
 BossNativePowers(MaresBossEntity o){owner=o;}
 void initialize(){
  try{
   IDevilFruit d=DevilFruitCapability.get(owner);IAbilityData data=AbilityDataCapability.get(owner);if(d==null||data==null)return;
   String id=owner.kind.fruitId();Item item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("mineminenomi",id));if(!(item instanceof AkumaNoMiItem))item=ForgeRegistries.ITEMS.getValue(new ResourceLocation(Addon.ID,id));if(!(item instanceof AkumaNoMiItem))return;
   AkumaNoMiItem fruit=(AkumaNoMiItem)item;if(!d.hasAnyDevilFruit())d.setDevilFruit(fruit);
   for(AbilityCore<?> c:fruit.getAbilities()){
    if(!owner.kind.powers.contains(c.getId())||AbilityHelper.verifyIfAbilityIsBanned(c))continue;
    IAbility instance=c.createAbility();if(!(instance instanceof Ability)||!((Ability)instance).isNew)continue;
    active.add((Ability)instance);
   }
   NativeBar.LOG.info("Boss {}: {} candidate native abilities (LivingEntity API)",owner.kind.id,active.size());
  }catch(RuntimeException|LinkageError ex){NativeBar.LOG.warn("Boss native capability unavailable: {}",owner.kind.id,ex);}
 }
 void tick(){
  for(Ability a:active)if(!refused.contains(a.getCore().getId()))try{a.tick((LivingEntity)owner);}catch(RuntimeException|LinkageError ex){refused.add(a.getCore().getId());NativeBar.LOG.warn("NPC ability tick incompatible: {}",a.getCore().getId(),ex);}
 }
 boolean fire(boolean secondary){
  if(owner.isInWater())return false;
  for(int i=0;i<active.size();i++){
   Ability a=active.get(Math.floorMod(cursor++,active.size()));String id=a.getCore().getId();
   if(refused.contains(id))continue;
   try{if(a.canUse((LivingEntity)owner).isFail())continue;long before=a.getLastUseGametime();a.use((LivingEntity)owner);if(a.getLastUseGametime()!=before){NativeBar.LOG.debug("Boss {} used native {}",owner.kind.id,id);return true;}}
   catch(RuntimeException|LinkageError ex){refused.add(id);NativeBar.LOG.warn("NPC ability requires unsupported player context: {}",id,ex);}
  }
  return false;
 }
 // Temporary game-only fallback where the dependency does not provide NPC-compatible abilities.
 static void fallback(MaresBossEntity p,LivingEntity t,boolean second){
  if(p.isInWater())return;
  ServerWorld w=(ServerWorld)p.level;Vector3d start=p.getEyePosition(1),end=t.getBoundingBox().getCenter(),delta=end.subtract(start);
  double len=delta.length();if(len<.1||len>24||!p.hasLineOfSight(t))return;
  switch(p.kind){
   case AKAINU:for(int i=0;i<18;i++){Vector3d v=start.add(delta.scale(i/18d));w.sendParticles(ParticleTypes.FLAME,v.x,v.y,v.z,3,.16,.16,.16,.01);}t.hurt(DamageSource.mobAttack(p),8);t.setSecondsOnFire(3);break;
   case BLACKBEARD:for(int i=0;i<20;i++){Vector3d v=start.add(delta.scale(i/20d));w.sendParticles(second?ParticleTypes.END_ROD:ParticleTypes.LARGE_SMOKE,v.x,v.y,v.z,2,.22,.22,.22,.015);}t.hurt(DamageSource.mobAttack(p),7);t.setDeltaMovement(t.getDeltaMovement().add(delta.normalize().scale(second?.7:-.45)));break;
   case DOFLAMINGO:for(int i=0;i<24;i++){Vector3d v=start.add(delta.scale(i/24d));w.sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z,1,.02,.02,.02,0);}t.hurt(DamageSource.mobAttack(p),6);break;
   case KAIDO:OriginalForms.NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new BeamVisual(p.getId(),start,end,.75f));t.hurt(DamageSource.mobAttack(p),9);break;
   case BIG_MOM:for(int i=0;i<18;i++){Vector3d v=start.add(delta.scale(i/18d));w.sendParticles(second?ParticleTypes.EFFECT:ParticleTypes.FLAME,v.x,v.y,v.z,2,.25,.25,.25,.03);}t.hurt(DamageSource.mobAttack(p),8);break;
  }
 }
}