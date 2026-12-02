package br.mares.addon;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.command.Commands;
import net.minecraft.potion.*;
import net.minecraft.particles.ParticleTypes;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
final class Progress {
 static final String KEY="mares_progress_v05";
 static CompoundNBT data(ServerPlayerEntity p){
  CompoundNBT root=p.getPersistentData();
  if(!root.contains(KEY))root.put(KEY,new CompoundNBT());
  return root.getCompound(KEY);
 }
 static void record(ServerPlayerEntity p,String fruit){
  CompoundNBT n=data(p);long now=p.level.getGameTime();long last=n.getLong("last_"+fruit);
  if(n.contains("last_"+fruit)&&now-last<40)return;
  n.putLong("last_"+fruit,now);
  n.putInt("mastery_"+fruit,Math.min(1000,n.getInt("mastery_"+fruit)+1));
 }
 static boolean awake(ServerPlayerEntity p,String fruit){return data(p).getBoolean("awake_"+fruit);}
 static String status(ServerPlayerEntity p){String f=NativeFruit.id(p);CompoundNBT n=data(p);return "Maestria: "+n.getInt("mastery_"+f)+" | Despertar Mares: "+(awake(p,f)?"sim":"nao")+" | Reputacao: "+n.getInt("rep");}
 @SubscribeEvent public void clone(PlayerEvent.Clone e){if(e.getOriginal() instanceof ServerPlayerEntity&&e.getPlayer() instanceof ServerPlayerEntity)e.getPlayer().getPersistentData().put(KEY,data((ServerPlayerEntity)e.getOriginal()).copy());}
 @SubscribeEvent public void commands(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.literal("maresprogress")
   .then(Commands.literal("status").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();Addon.chat(p,status(p));return 1;}))
   .then(Commands.literal("despertar").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();String f=NativeFruit.id(p);CompoundNBT n=data(p);if(f.isEmpty()||n.getInt("mastery_"+f)<60){Addon.tell(p,"Despertar Mares requer 60 usos validos.");return 0;}n.putBoolean("awake_"+f,true);Addon.tell(p,"Despertar Mares desbloqueado.");NativeBar.ring(p,ParticleTypes.ENCHANT,2);return 1;})));
 }
}
