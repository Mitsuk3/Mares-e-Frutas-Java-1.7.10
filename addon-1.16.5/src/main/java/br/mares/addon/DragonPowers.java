package br.mares.addon;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.*;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
final class DragonPowers{
 static final String FLIGHT="mares_dragon_flight_until",ACT="mares_dragon_action",UNTIL="mares_dragon_action_until",START="mares_dragon_action_start";
 static boolean active(ServerPlayerEntity p){return DragonTarget.ID.equals(NativeFruit.id(p))&&p.getPersistentData().getString(OriginalForms.KEY).startsWith("dragon")&&!p.isInWater();}
 static boolean hybrid(ServerPlayerEntity p){return "dragon_heavy".equals(p.getPersistentData().getString(OriginalForms.KEY));}
 static boolean ready(ServerPlayerEntity p){if(!active(p)){Addon.tell(p,"Transforme-se em dragao primeiro.");return false;}if(p.getPersistentData().getLong(UNTIL)>p.level.getGameTime()){Addon.tell(p,"Aguarde o fim da animacao atual.");return false;}return true;}
 static void action(ServerPlayerEntity p,String action,int ticks){CompoundNBT n=p.getPersistentData();long now=p.level.getGameTime();n.putString(ACT,action);n.putLong(START,now);n.putLong(UNTIL,now+ticks);OriginalForms.sync(p);}
 static boolean launch(ServerPlayerEntity p,String a,int duration){if(!ready(p))return false;action(p,a,duration);OriginalForms.sound(p,a.equals("boro_breath")?"dragon_breath":a.equals("conqueror_roar")?"dragon_roar":"ability");return true;}
 // Keep old registry IDs, change their actions according to form, and keep native flight automatic.
 static boolean flight(ServerPlayerEntity p){return launch(p,hybrid(p)?"daiitoku_raimei":"tatsumaki",hybrid(p)?44:64);}
 static boolean dash(ServerPlayerEntity p){return launch(p,hybrid(p)?"raimei_hakke":"kaifu",hybrid(p)?36:40);}
 static boolean scales(ServerPlayerEntity p){return launch(p,hybrid(p)?"kosanze_ragnaraku":"kaen_daiko",hybrid(p)?48:120);}
 static boolean roar(ServerPlayerEntity p){return launch(p,hybrid(p)?"haki_punch":"conqueror_roar",hybrid(p)?44:52);}
 static boolean gundari(ServerPlayerEntity p){if(!hybrid(p)){Addon.tell(p,"Gundari Ryuseigun exige a forma hibrida.");return false;}return launch(p,"gundari_ryuseigun",48);}
 static boolean breath(ServerPlayerEntity p){if(!launch(p,"boro_breath",hybrid(p)?56:64))return false;DragonBeam.start(p);return true;}
 static void tick(ServerPlayerEntity p){
  CompoundNBT n=p.getPersistentData();long now=p.level.getGameTime();
  if(n.contains(ACT)&&n.getLong(UNTIL)<=now){n.remove(ACT);n.remove(UNTIL);n.remove(START);OriginalForms.sync(p);}
  if(n.contains(ACT)&&active(p)){
   int t=(int)(now-n.getLong(START));String a=n.getString(ACT);
   switch(a){
    case "kaifu":if(t==8||t==16||t==24||t==32)strike(p,20,1.8,6,5,false);break;
    case "tatsumaki":if(t>=6&&t%8==0)area(p,7,5,5,false);break;
    case "kaen_daiko":if(t==1)p.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE,120,0));if(t>=10&&t%10==0)area(p,6,6,6,true);break;
    case "conqueror_roar":if(t==19){area(p,10,5,7,false);for(LivingEntity m:p.level.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(10),x->x instanceof IMob&&x.isAlive()))m.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN,80,1));}break;
    case "haki_punch":if(t==17)strike(p,6,1.8,10,6,false);break;
    case "raimei_hakke":if(t==14)strike(p,8,2.0,11,7,false);break;
    case "kosanze_ragnaraku":if(t==21)area(p,5,12,8,false);break;
    case "daiitoku_raimei":if(t==19){p.setDeltaMovement(p.getLookAngle().scale(.8).add(0,.10,0));p.hurtMarked=true;strike(p,9,2.1,10,7,false);}break;
    case "gundari_ryuseigun":if(t==5||t==11||t==17||t==23||t==29||t==35||t==41||t==47)strike(p,5,1.6,4,3,false);break;
    default:break;
   }
  }
  DragonBeam.tick(p);
 }
 static void strike(ServerPlayerEntity p,int range,double radius,float damage,int budget,boolean fire){
  ServerWorld w=(ServerWorld)p.level;Vector3d dir=p.getLookAngle().normalize(),start=p.getEyePosition(1).add(0,-.7,0);double reach=range;
  int count=0;java.util.Set<BlockPos> seen=new java.util.HashSet<>();
  for(double d=.75;d<=range;d+=.75){BlockPos pos=new BlockPos(start.add(dir.scale(d)));if(!w.hasChunkAt(pos)){reach=d;break;}if(!seen.add(pos))continue;net.minecraft.block.BlockState s=w.getBlockState(pos);if(!s.isAir()&&!s.getCollisionShape(w,pos).isEmpty()){if(count<budget&&DragonBeam.breakTerrain(p,w,pos,8))count++;else {reach=d;break;}}}
  for(LivingEntity m:w.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range+2),x->x instanceof IMob&&x.isAlive())){Vector3d off=m.getBoundingBox().getCenter().subtract(start);double d=off.dot(dir);if(d>0&&d<=reach&&off.subtract(dir.scale(d)).length()<radius+m.getBbWidth()*.5&&w.clip(new RayTraceContext(start,m.getBoundingBox().getCenter(),RayTraceContext.BlockMode.COLLIDER,RayTraceContext.FluidMode.NONE,p)).getType()==RayTraceResult.Type.MISS){m.hurt(DamageSource.playerAttack(p),damage);if(fire)m.setSecondsOnFire(3);}}
  Vector3d end=start.add(dir.scale(reach));w.sendParticles(fire?ParticleTypes.FLAME:ParticleTypes.CRIT,end.x,end.y,end.z,10,.4,.4,.4,.02);
 }
 static void area(ServerPlayerEntity p,int radius,float damage,int budget,boolean fire){
  ServerWorld w=(ServerWorld)p.level;
  for(LivingEntity m:w.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),x->x instanceof IMob&&x.isAlive()))if(m.distanceTo(p)<=radius&&w.clip(new RayTraceContext(p.getEyePosition(1),m.getBoundingBox().getCenter(),RayTraceContext.BlockMode.COLLIDER,RayTraceContext.FluidMode.NONE,p)).getType()==RayTraceResult.Type.MISS){m.hurt(DamageSource.playerAttack(p),damage);if(fire)m.setSecondsOnFire(3);}
  int broken=0;double phase=p.tickCount*.32;for(int i=0;i<24&&broken<budget;i++){double a=phase+i*Math.PI/12;int rr=1+(i%Math.max(1,radius));BlockPos pos=new BlockPos(p.getX()+Math.cos(a)*rr,p.getY()+((i/8)%2),p.getZ()+Math.sin(a)*rr);if(DragonBeam.breakTerrain(p,w,pos,8))broken++;}
 }
}