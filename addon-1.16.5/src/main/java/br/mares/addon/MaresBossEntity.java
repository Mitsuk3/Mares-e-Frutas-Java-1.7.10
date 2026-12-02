package br.mares.addon;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.datasync.*;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraft.network.IPacket;
public final class MaresBossEntity extends MonsterEntity{
 static final DataParameter<Integer> ACTION=EntityDataManager.defineId(MaresBossEntity.class,DataSerializers.INT),LEFT=EntityDataManager.defineId(MaresBossEntity.class,DataSerializers.INT);
 final MaresBosses.Kind kind;
 final BossNativePowers nativePowers=new BossNativePowers(this);
 int nextPower=50;boolean initialized=false;int sequence;
 MaresBossEntity(EntityType<? extends MonsterEntity> type,World world,MaresBosses.Kind k){super(type,world);kind=k;setPersistenceRequired();}
 @Override protected void defineSynchedData(){super.defineSynchedData();entityData.define(ACTION,0);entityData.define(LEFT,0);}
 @Override protected void registerGoals(){goalSelector.addGoal(0,new SwimGoal(this));goalSelector.addGoal(2,new MeleeAttackGoal(this,1.05,true));goalSelector.addGoal(5,new WaterAvoidingRandomWalkingGoal(this,.75));goalSelector.addGoal(6,new LookAtGoal(this,PlayerEntity.class,12));goalSelector.addGoal(7,new LookRandomlyGoal(this));targetSelector.addGoal(1,new HurtByTargetGoal(this));targetSelector.addGoal(2,new NearestAttackableTargetGoal<>(this,PlayerEntity.class,true));}
 int action(){return entityData.get(ACTION);}int left(){return entityData.get(LEFT);}
 void animate(int a,int ticks){entityData.set(ACTION,a);entityData.set(LEFT,ticks);}
 @Override public boolean doHurtTarget(Entity target){if(action()>=3)return false;animate((sequence++%2==0)?1:2,16);return super.doHurtTarget(target);}
 @Override public boolean hurt(DamageSource src,float amount){boolean hit=super.hurt(src,amount);if(hit&&!level.isClientSide&&action()==0)animate(5,10);return hit;}
 @Override public void aiStep(){
  super.aiStep();if(level.isClientSide||!isAlive())return;
  if(!initialized){initialized=true;nativePowers.initialize();if(tickCount<10)animate(6,30);}
  nativePowers.tick();
  if(left()>0){entityData.set(LEFT,left()-1);if(action()>=3&&action()<=4){getNavigation().stop();LivingEntity t=getTarget();if(t!=null)getLookControl().setLookAt(t,30,30);if(left()==24&&t!=null&&t.isAlive()&&distanceTo(t)<=24&&hasLineOfSight(t)){if(!nativePowers.fire(action()==4))BossNativePowers.fallback(this,t,action()==4);}}if(left()<=0)entityData.set(ACTION,0);}
  LivingEntity t=getTarget();if(t==null||!t.isAlive())return;if(nextPower>0)nextPower--;
  if(nextPower==0&&action()==0&&distanceTo(t)<20&&hasLineOfSight(t)){animate(sequence++%2==0?3:4,36);nextPower=80+random.nextInt(60);}
 }
 @Override public IPacket<?> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
 @Override public void addAdditionalSaveData(CompoundNBT n){super.addAdditionalSaveData(n);n.putInt("MaresBossSequence",sequence);}
 @Override public void readAdditionalSaveData(CompoundNBT n){super.readAdditionalSaveData(n);sequence=n.getInt("MaresBossSequence");}
}