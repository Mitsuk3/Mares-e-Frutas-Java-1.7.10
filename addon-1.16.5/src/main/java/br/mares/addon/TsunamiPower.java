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
import net.minecraftforge.fml.network.PacketDistributor;
final class TsunamiPower{
 static final String KEY="mares_tsunami",FRUIT="gura_gura_no_mi";
 static final int DURATION=100;static final double SPEED=.48,WIDTH=22,HEIGHT=10;
 static boolean start(ServerPlayerEntity p){
  if(!FRUIT.equals(NativeFruit.id(p))||p.isInWater())return false;
  Vector3d d=p.getLookAngle();double yaw=Math.atan2(d.x,d.z);CompoundNBT n=new CompoundNBT();
  n.putLong("start",p.level.getGameTime());n.putDouble("x",p.getX());n.putDouble("y",p.getY());n.putDouble("z",p.getZ());n.putDouble("yaw",yaw);n.putString("dimension",p.level.dimension().location().toString());p.getPersistentData().put(KEY,n);
  OriginalForms.sound(p,"dragon_roar");NativeBar.ring(p,ParticleTypes.CLOUD,2.5);publish(p,n,0);return true;
 }
 static void publish(ServerPlayerEntity p,CompoundNBT n,int age){
  OriginalForms.NET.send(PacketDistributor.NEAR.with(()->new PacketDistributor.TargetPoint(n.getDouble("x"),n.getDouble("y"),n.getDouble("z"),96,p.level.dimension())),new TsunamiVisual(p.getId(),n.getDouble("x"),n.getDouble("y"),n.getDouble("z"),n.getDouble("yaw"),age));
 }
 static double distance(double age){return 3+Math.max(0,age-16)*SPEED;}
 static double rise(double age){return Math.min(1,age/16)*Math.min(1,(DURATION-age)/18);}
 static void tick(ServerPlayerEntity p){
  CompoundNBT all=p.getPersistentData();if(!all.contains(KEY))return;CompoundNBT n=all.getCompound(KEY);
  long age=p.level.getGameTime()-n.getLong("start");
  if(age<0||age>=DURATION||!p.isAlive()||!FRUIT.equals(NativeFruit.id(p))||!n.getString("dimension").equals(p.level.dimension().location().toString())){all.remove(KEY);return;}
  if(age%5==0)publish(p,n,(int)age);
  if(age<16||age%3!=0)return;
  ServerWorld w=(ServerWorld)p.level;double yaw=n.getDouble("yaw"),dist=distance(age),height=HEIGHT*rise(age);
  Vector3d d=new Vector3d(Math.sin(yaw),0,Math.cos(yaw)),right=new Vector3d(d.z,0,-d.x);
  Vector3d center=new Vector3d(n.getDouble("x"),n.getDouble("y"),n.getDouble("z")).add(d.scale(dist));
  for(LivingEntity m:w.getEntitiesOfClass(LivingEntity.class,new AxisAlignedBB(center.x-WIDTH,center.y-2,center.z-WIDTH,center.x+WIDTH,center.y+height+2,center.z+WIDTH),x->x instanceof IMob&&x.isAlive())){
   Vector3d off=m.position().subtract(center);if(Math.abs(off.dot(right))<=WIDTH/2&&Math.abs(off.dot(d))<2.3){m.hurt(DamageSource.playerAttack(p),7);m.setDeltaMovement(m.getDeltaMovement().add(d.scale(.65)).add(0,.28,0));}
  }
  if(w.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)&&p.abilities.mayBuild&&!p.isSpectator()){
   Set<BlockPos> visited=new HashSet<>();int broken=0;
   // Bounded budget, sampled across the advancing front; no permanent water placement.
   for(int i=0;i<24&&broken<12;i++){
    int band=(int)((age/3+i)%11)-5;int layer=(int)((age/3+i/11)%Math.max(1,(int)height));Vector3d q=center.add(right.scale(band*2)).add(0,layer,0);BlockPos pos=new BlockPos(q);
    if(visited.add(pos)&&DragonBeam.breakTerrain(p,w,pos,4))broken++;
   }
  }
  if(age%6==0)for(int i=-5;i<=5;i++){Vector3d q=center.add(right.scale(i*2)).add(0,height*.85,0);w.sendParticles(ParticleTypes.CLOUD,q.x,q.y,q.z,2,.35,.3,.35,.02);}
 }
}