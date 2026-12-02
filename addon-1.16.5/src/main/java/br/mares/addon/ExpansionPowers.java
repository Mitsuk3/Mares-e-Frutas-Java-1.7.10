package br.mares.addon;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.block.*;
import net.minecraft.potion.*;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
final class ExpansionPowers{
 static boolean apply(ServerPlayerEntity p,String key){
  ServerWorld w=(ServerWorld)p.level;
  List<LivingEntity> nearby=w.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(7),m->m.isAlive()&&m!=p);
  switch(key){
   case "exp_healing":p.heal(5);for(LivingEntity m:nearby)if(m instanceof AnimalEntity||p.isAlliedTo(m))m.heal(5);NativeBar.ring(p,ParticleTypes.HEART,2);return true;
   case "exp_encouragement":p.addEffect(new EffectInstance(Effects.DAMAGE_BOOST,200,0));for(LivingEntity m:nearby)if(p.isAlliedTo(m))m.addEffect(new EffectInstance(Effects.DAMAGE_BOOST,200,0));NativeBar.ring(p,ParticleTypes.HAPPY_VILLAGER,2);return true;
   case "exp_strength":p.addEffect(new EffectInstance(Effects.DAMAGE_BOOST,180,2));p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,180,0));NativeBar.ring(p,ParticleTypes.CRIT,1.5);return true;
   case "exp_vision":for(LivingEntity m:nearby)m.addEffect(new EffectInstance(Effects.GLOWING,160,0));p.addEffect(new EffectInstance(Effects.NIGHT_VISION,220,0));return true;
   case "exp_animal_voice":for(LivingEntity m:nearby)if(m instanceof AnimalEntity){m.addEffect(new EffectInstance(Effects.GLOWING,100,0));m.heal(2);}NativeBar.ring(p,ParticleTypes.HEART,1.5);return true;
   case "exp_propeller":p.addEffect(new EffectInstance(Effects.SLOW_FALLING,140,0));p.setDeltaMovement(p.getLookAngle().scale(.45).add(0,.7,0));p.hurtMarked=true;NativeBar.ring(p,ParticleTypes.CLOUD,1.2);return true;
   case "exp_soap":for(LivingEntity m:nearby)if(m instanceof IMob)m.addEffect(new EffectInstance(Effects.WEAKNESS,120,1));NativeBar.ring(p,ParticleTypes.BUBBLE_POP,2);return true;
   case "exp_net":for(LivingEntity m:nearby)if(m instanceof IMob&&m.distanceTo(p)<4)m.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN,100,5));NativeBar.ring(p,ParticleTypes.END_ROD,2);return true;
   case "exp_silence":p.getPersistentData().putLong("mares_silence_until",w.getGameTime()+160);p.setSilent(true);return true;
   case "exp_growth":{int count=0;for(BlockPos pos:BlockPos.betweenClosed(p.blockPosition().offset(-3,-1,-3),p.blockPosition().offset(3,1,3))){if(!w.mayInteract(p,pos))continue;BlockState s=w.getBlockState(pos);if(s.getBlock() instanceof CropsBlock){CropsBlock c=(CropsBlock)s.getBlock();if(!c.isMaxAge(s)){c.growCrops(w,pos,s);if(++count>=16)break;}}}NativeBar.ring(p,ParticleTypes.HAPPY_VILLAGER,2);return count>0;}
   case "exp_warp":{Vector3d start=p.getEyePosition(1),dir=p.getLookAngle();for(int d=8;d>=2;d--){Vector3d target=p.position().add(dir.scale(d));if(w.clip(new RayTraceContext(start,start.add(dir.scale(d)),RayTraceContext.BlockMode.COLLIDER,RayTraceContext.FluidMode.NONE,p)).getType()!=RayTraceResult.Type.MISS)continue;if(w.noCollision(p,p.getBoundingBox().move(target.subtract(p.position())))){p.teleportTo(target.x,target.y,target.z);NativeBar.ring(p,ParticleTypes.PORTAL,1.2);return true;}}return false;}
   case "exp_wash":for(EffectInstance e:new ArrayList<>(p.getActiveEffects()))if(!e.getEffect().isBeneficial())p.removeEffect(e.getEffect());NativeBar.ring(p,ParticleTypes.BUBBLE_POP,1.6);return true;
   default:return false;
  }
 }
}