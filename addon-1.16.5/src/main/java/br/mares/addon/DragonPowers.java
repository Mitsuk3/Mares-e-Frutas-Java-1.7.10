package br.mares.addon;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.*;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.server.ServerWorld;
final class DragonPowers{
 static final String FLIGHT="mares_dragon_flight_until",ACT="mares_dragon_action",UNTIL="mares_dragon_action_until";
 static boolean active(ServerPlayerEntity p){return DragonTarget.ID.equals(NativeFruit.id(p))&&p.getPersistentData().getString(OriginalForms.KEY).startsWith("dragon")&&!p.isInWater();}
 static boolean ready(ServerPlayerEntity p){if(active(p))return true;Addon.tell(p,"Transforme-se em dragao primeiro.");return false;}
 static void action(ServerPlayerEntity p,String action,int ticks){CompoundNBT n=p.getPersistentData();n.putString(ACT,action);n.putLong(UNTIL,p.level.getGameTime()+ticks);OriginalForms.sync(p);}
 static boolean flight(ServerPlayerEntity p){
  if(!ready(p))return false;CompoundNBT n=p.getPersistentData();long now=p.level.getGameTime();
  if(n.getLong(FLIGHT)>now){n.remove(FLIGHT);p.addEffect(new EffectInstance(Effects.SLOW_FALLING,100,0));}
  else{n.putLong(FLIGHT,now+240);p.setDeltaMovement(p.getDeltaMovement().add(0,.42,0));p.hurtMarked=true;OriginalForms.sound(p,"dragon_cloud");}
  OriginalForms.sync(p);return true;
 }
 static void tick(ServerPlayerEntity p){
  CompoundNBT n=p.getPersistentData();long now=p.level.getGameTime();
  if(n.contains(FLIGHT)&&(n.getLong(FLIGHT)<=now||p.isShiftKeyDown()||p.isInWater())){n.remove(FLIGHT);p.addEffect(new EffectInstance(Effects.SLOW_FALLING,100,0));OriginalForms.sync(p);}
  if(n.getLong(FLIGHT)>now){
   Vector3d look=p.getLookAngle();Vector3d v=p.getDeltaMovement();Vector3d target=look.scale(.43).add(0,.05,0);
   if(p.getY()>245&&target.y>0)target=new Vector3d(target.x,0,target.z);
   p.setDeltaMovement(v.scale(.58).add(target.scale(.42)));p.fallDistance=0;p.hurtMarked=true;
   if(p.tickCount%4==0)((ServerWorld)p.level).sendParticles(ParticleTypes.CLOUD,p.getX(),p.getY()-.2,p.getZ(),5,.55,.12,.55,.02);
  }
  if(n.contains(ACT)&&n.getLong(UNTIL)<=now){n.remove(ACT);n.remove(UNTIL);OriginalForms.sync(p);}
 }
 static boolean dash(ServerPlayerEntity p){if(!ready(p))return false;p.setDeltaMovement(p.getLookAngle().scale(1.05).add(0,.22,0));p.hurtMarked=true;p.addEffect(new EffectInstance(Effects.SLOW_FALLING,80,0));OriginalForms.sound(p,"dragon_cloud");action(p,"dash",14);return true;}
 static boolean scales(ServerPlayerEntity p){if(!ready(p))return false;p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,140,1));p.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE,140,0));NativeBar.ring(p,ParticleTypes.ENCHANT,1.6);OriginalForms.sound(p,"shell");action(p,"scales",20);return true;}
 static boolean roar(ServerPlayerEntity p){if(!ready(p))return false;for(LivingEntity mob:p.level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(7),m->m instanceof IMob&&m.isAlive()))mob.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN,80,1));NativeBar.ring(p,ParticleTypes.CLOUD,3);OriginalForms.sound(p,"dragon_roar");action(p,"roar",30);return true;}
 static boolean breath(ServerPlayerEntity p){
  if(!ready(p))return false;ServerWorld w=(ServerWorld)p.level;Vector3d start=p.getEyePosition(1),look=p.getLookAngle();
  for(int i=1;i<=16;i++){Vector3d point=start.add(look.scale(i*.5));w.sendParticles(ParticleTypes.FLAME,point.x,point.y,point.z,7,.12*i/5,.12*i/5,.12*i/5,.015);}
  for(LivingEntity mob:w.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(9),m->m instanceof IMob&&m.isAlive())){
   Vector3d offset=mob.getBoundingBox().getCenter().subtract(start);double length=offset.length();if(length<=8&&length>.01&&look.dot(offset.normalize())>.87&&w.clip(new RayTraceContext(start,mob.getBoundingBox().getCenter(),RayTraceContext.BlockMode.COLLIDER,RayTraceContext.FluidMode.NONE,p)).getType()==RayTraceResult.Type.MISS)mob.hurt(DamageSource.playerAttack(p),Progress.awake(p,DragonTarget.ID)?9f:6f);
  }
  OriginalForms.sound(p,"dragon_breath");action(p,"breath",24);return true;
 }
}
