package br.mares.addon;
import java.util.*;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.server.ServerWorld;
final class DragonBeam{
 static final String KEY="mares_beam_start";
 static void start(ServerPlayerEntity p){p.getPersistentData().putLong(KEY,p.level.getGameTime());}
 static void tick(ServerPlayerEntity p){
  CompoundNBT n=p.getPersistentData();if(!n.contains(KEY))return;long elapsed=p.level.getGameTime()-n.getLong(KEY);
  if(elapsed<0||elapsed>(DragonPowers.hybrid(p)?42:48)||!DragonPowers.active(p)){n.remove(KEY);return;}
  ServerWorld w=(ServerWorld)p.level;boolean giant=n.getString(OriginalForms.KEY).equals("dragon_walk");
  Vector3d dir=p.getLookAngle().normalize(),eye=p.getEyePosition(1),flat=new Vector3d(dir.x,0,dir.z).normalize(),mouth=eye.add(flat.scale(giant?5.2:.65));
  if(w.clip(new RayTraceContext(eye,mouth,RayTraceContext.BlockMode.COLLIDER,RayTraceContext.FluidMode.NONE,p)).getType()!=RayTraceResult.Type.MISS)mouth=eye;
  if(elapsed<(giant?20:19)){if(elapsed%2==0)w.sendParticles(ParticleTypes.FLAME,mouth.x,mouth.y,mouth.z,14,.25,.25,.25,.04);return;}
  if(elapsed%3!=0)return;double reach=giant?38:18,dist=reach;float radius=giant?1.2f:.5f;
  boolean grief=w.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);Set<BlockPos> checked=new HashSet<>();int broken=0;
  for(double t=.5;t<=reach;t+=.5){Vector3d q=mouth.add(dir.scale(t));BlockPos pos=new BlockPos(q);if(!w.hasChunkAt(pos)||pos.getY()<1||pos.getY()>254){dist=t;break;}if(!checked.add(pos))continue;BlockState s=w.getBlockState(pos);if(s.isAir()||!s.getFluidState().isEmpty()||s.getCollisionShape(w,pos).isEmpty())continue;float h=s.getDestroySpeed(w,pos);if(!grief||h<0||h>10||w.getBlockEntity(pos)!=null||broken>=7||!w.mayInteract(p,pos)||!breakAllowed(p,w,pos)){dist=t;break;}broken++;}
  if(grief&&broken<7){for(double t=1;t<dist&&broken<7;t+=2){Vector3d q=mouth.add(dir.scale(t));BlockPos c=new BlockPos(q);int radiusBlocks=giant?1:0;for(int dx=-radiusBlocks;dx<=radiusBlocks&&broken<7;dx++)for(int dy=-radiusBlocks;dy<=radiusBlocks&&broken<7;dy++)for(int dz=-radiusBlocks;dz<=radiusBlocks&&broken<7;dz++){BlockPos pos=c.offset(dx,dy,dz);if(checked.add(pos)&&breakTerrain(p,w,pos,10))broken++;}}}
  Vector3d end=mouth.add(dir.scale(dist));OriginalForms.NET.send(net.minecraftforge.fml.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new BeamVisual(p.getId(),mouth,end,radius));for(LivingEntity mob:w.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(reach+3),m->m instanceof IMob&&m.isAlive())){Vector3d offset=mob.getBoundingBox().getCenter().subtract(mouth);double t=offset.dot(dir);if(t>=0&&t<=dist&&offset.subtract(dir.scale(t)).length()<radius+mob.getBbWidth()*.5&&w.clip(new RayTraceContext(mouth,mob.getBoundingBox().getCenter(),RayTraceContext.BlockMode.COLLIDER,RayTraceContext.FluidMode.NONE,p)).getType()==RayTraceResult.Type.MISS)mob.hurt(DamageSource.playerAttack(p),giant?8:5);}
  Vector3d right=dir.cross(new Vector3d(0,1,0)).normalize();if(right.lengthSqr()<.01)right=new Vector3d(1,0,0);Vector3d up=right.cross(dir).normalize();
  int steps=Math.max(1,Math.min(16,(int)(dist)));
  for(int i=1;i<=steps;i++){double t=dist*i/steps;Vector3d q=mouth.add(dir.scale(t));double phase=i*.65+elapsed*.8;Vector3d spiral=q.add(right.scale(Math.cos(phase)*radius)).add(up.scale(Math.sin(phase)*radius));w.sendParticles(ParticleTypes.FLAME,q.x,q.y,q.z,1,.13,.13,.13,.01);w.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,spiral.x,spiral.y,spiral.z,1,.03,.03,.03,.005);}
  w.sendParticles(ParticleTypes.LARGE_SMOKE,end.x,end.y,end.z,7,radius,radius,radius,.03);
 }
 static boolean breakTerrain(ServerPlayerEntity p,ServerWorld w,BlockPos pos,float maxHardness){
  if(!w.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)||!w.hasChunkAt(pos)||pos.getY()<1||pos.getY()>254||!w.mayInteract(p,pos))return false;
  BlockState s=w.getBlockState(pos);float h=s.getDestroySpeed(w,pos);if(s.isAir()||h<0||h>maxHardness||w.getBlockEntity(pos)!=null||!s.getFluidState().isEmpty())return false;
  return breakAllowed(p,w,pos);
 }
 static boolean breakAllowed(ServerPlayerEntity p,ServerWorld w,BlockPos pos){
  if(!p.abilities.mayBuild||p.isSpectator())return false;
  int xp=net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(w,p.gameMode.getGameModeForPlayer(),p,pos);
  if(xp<0)return false;
  return w.destroyBlock(pos,!p.isCreative(),p);
 }
}