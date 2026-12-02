package br.mares.addon;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.command.Commands;
import net.minecraft.block.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
final class Harbor {
 static final String OWNER="mares_crew_owner";
 static boolean companion(Entity e){return e instanceof net.minecraft.entity.passive.VillagerEntity||CreatureCompat.mca(e);}
 static List<MobEntity> near(ServerPlayerEntity p){return p.level.getEntitiesOfClass(MobEntity.class,p.getBoundingBox().inflate(20),m->companion(m)&&m.isAlive());}
 static List<MobEntity> crew(ServerPlayerEntity p){List<MobEntity> all=near(p);all.removeIf(m->!m.getPersistentData().hasUUID(OWNER)||!m.getPersistentData().getUUID(OWNER).equals(p.getUUID()));return all;}
 @SubscribeEvent public void commands(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.literal("marestripulacao")
   .then(Commands.literal("convidar").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();if(crew(p).size()>=4){Addon.tell(p,"Limite local: quatro companheiros.");return 0;}MobEntity m=near(p).stream().filter(x->x.distanceToSqr(p)<16&&!x.isBaby()&&!x.getPersistentData().hasUUID(OWNER)).min(Comparator.comparingDouble(x->x.distanceToSqr(p))).orElse(null);if(m==null){Addon.tell(p,"Aproxime-se de um aldeao adulto.");return 0;}if(!p.abilities.instabuild){int slot=-1;for(int i=0;i<p.inventory.getContainerSize();i++){if(p.inventory.getItem(i).getItem()==net.minecraft.item.Items.EMERALD){slot=i;break;}}if(slot<0){Addon.tell(p,"Recrutamento custa uma esmeralda.");return 0;}p.inventory.getItem(slot).shrink(1);}m.getPersistentData().putUUID(OWNER,p.getUUID());if(!m.getPersistentData().getBoolean("mares_crew_rewarded")){m.getPersistentData().putBoolean("mares_crew_rewarded",true);Progress.data(p).putInt("rep",Progress.data(p).getInt("rep")+5);}Addon.tell(p,"Companheiro registrado: "+m.getName().getString());return 1;}))
   .then(Commands.literal("seguir").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();for(MobEntity m:crew(p))m.getPersistentData().putBoolean("mares_crew_follow",true);return 1;}))
   .then(Commands.literal("esperar").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();for(MobEntity m:crew(p)){m.getPersistentData().putBoolean("mares_crew_follow",false);m.getNavigation().stop();}return 1;}))
   .then(Commands.literal("liberar").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();for(MobEntity m:crew(p)){m.getPersistentData().remove(OWNER);m.getPersistentData().remove("mares_crew_follow");m.getNavigation().stop();}return 1;})));
  e.getDispatcher().register(Commands.literal("maresconstruir").requires(s->s.hasPermission(2))
   .then(Commands.literal("porto").executes(c->build(c.getSource().getPlayerOrException(),false)))
   .then(Commands.literal("ilha").executes(c->build(c.getSource().getPlayerOrException(),true))));
 }
 @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayerEntity)||e.player.tickCount%20!=0)return;ServerPlayerEntity p=(ServerPlayerEntity)e.player;for(MobEntity m:crew(p))if(m.getPersistentData().getBoolean("mares_crew_follow")&&m.distanceToSqr(p)>16)m.getNavigation().moveTo(p,1.05);}
 static int build(ServerPlayerEntity p,boolean island){
  ServerWorld w=(ServerWorld)p.level;BlockPos origin=p.blockPosition().offset(0,-1,9);Map<BlockPos,BlockState> plan=new LinkedHashMap<>();
  if(island){
   for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)if(x*x+z*z<=40){plan.put(origin.offset(x,0,z),Blocks.SAND.defaultBlockState());if(x*x+z*z<24)plan.put(origin.offset(x,-1,z),Blocks.SANDSTONE.defaultBlockState());}
   for(int y=1;y<5;y++)plan.put(origin.offset(2,y,2),Blocks.JUNGLE_LOG.defaultBlockState());
   for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)plan.put(origin.offset(2+x,5,2+z),Blocks.JUNGLE_LEAVES.defaultBlockState());
  }else{
   for(int x=-2;x<=2;x++)for(int z=0;z<11;z++)plan.put(origin.offset(x,0,z),Blocks.SPRUCE_PLANKS.defaultBlockState());
   for(int z=0;z<11;z+=5)for(int x:new int[]{-2,2}){for(int y=-2;y<=0;y++)plan.put(origin.offset(x,y,z),Blocks.SPRUCE_LOG.defaultBlockState());plan.put(origin.offset(x,1,z),Blocks.SPRUCE_FENCE.defaultBlockState());plan.put(origin.offset(x,2,z),Blocks.LANTERN.defaultBlockState());}
  }
  for(BlockPos pos:plan.keySet()){if(!w.hasChunkAt(pos)||pos.getY()<1||pos.getY()>254){Addon.tell(p,"Area indisponivel.");return 0;}BlockState old=w.getBlockState(pos);if(!old.isAir()&&old.getBlock()!=Blocks.WATER){Addon.tell(p,"Area ocupada; nenhuma alteracao feita.");return 0;}}
  for(Map.Entry<BlockPos,BlockState> x:plan.entrySet())w.setBlock(x.getKey(),x.getValue(),3);
  Addon.tell(p,island?"Ilha pequena criada.":"Porto criado.");return 1;
 }
}
