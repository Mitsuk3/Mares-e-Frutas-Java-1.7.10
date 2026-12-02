package br.mares.addon;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.command.Commands;
import net.minecraft.potion.*;
import net.minecraft.particles.ParticleTypes;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import xyz.pixelatedw.mineminenomi.data.entity.ability.AbilityDataCapability;
import xyz.pixelatedw.mineminenomi.data.entity.ability.IAbilityData;
import xyz.pixelatedw.mineminenomi.api.abilities.Ability;
import xyz.pixelatedw.mineminenomi.api.abilities.IAbility;
import java.util.Locale;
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
 static String status(ServerPlayerEntity p){String f=NativeFruit.id(p);CompoundNBT n=data(p);return "Maestria: "+n.getInt("mastery_"+f)+" | Despertar Mares: "+(awake(p,f)?"sim":"nao")+" | Reputacao: "+n.getInt("rep")+" | Treino de Haki: "+n.getInt("haki_mastery");}
 @SubscribeEvent public void observeNative(TickEvent.PlayerTickEvent event){
  if(event.phase!=TickEvent.Phase.END||!(event.player instanceof ServerPlayerEntity)||event.player.tickCount%5!=0)return;
  ServerPlayerEntity p=(ServerPlayerEntity)event.player;
  IAbilityData data=AbilityDataCapability.get(p);if(data==null)return;
  IAbility last=data.getPreviouslyUsedAbility();if(!(last instanceof Ability))return;
  Ability a=(Ability)last;long time=a.getLastUseGametime();
  if(time<=0||Math.abs(p.level.getGameTime()-time)>20)return;
  CompoundNBT n=data(p);String id=a.getCore().getId();
  if(n.getLong("last_native_time")==time&&id.equals(n.getString("last_native_id")))return;
  n.putLong("last_native_time",time);n.putString("last_native_id",id);
  String category=String.valueOf(a.getCategory()).toUpperCase(Locale.ROOT);
  if(category.contains("DEVIL")&&!(a instanceof NativeBar)){
   String fruit=NativeFruit.id(p);if(!fruit.isEmpty())record(p,fruit);
  }
  if(category.contains("HAKI")){
   int xp=Math.min(1000,n.getInt("haki_mastery")+1);n.putInt("haki_mastery",xp);
   if(xp==25||xp==75||xp==150)Addon.tell(p,"Treinamento Haki: nivel "+(xp==25?1:xp==75?2:3));
   if(xp>=25){String key=id.toLowerCase(Locale.ROOT);
    if(key.contains("kenbun")||key.contains("observation"))p.addEffect(new EffectInstance(Effects.NIGHT_VISION,240,0));
    else if(key.contains("buso")||key.contains("buso")||key.contains("armament"))p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,60,0));
    else if(key.contains("hao")||key.contains("conquer"))NativeBar.ring(p,ParticleTypes.ENCHANT,2.0);
   }
  }
 }
 @SubscribeEvent public void clone(PlayerEvent.Clone e){if(e.getOriginal() instanceof ServerPlayerEntity&&e.getPlayer() instanceof ServerPlayerEntity)e.getPlayer().getPersistentData().put(KEY,data((ServerPlayerEntity)e.getOriginal()).copy());}
 @SubscribeEvent public void commands(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.literal("maresprogress")
   .then(Commands.literal("status").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();Addon.chat(p,status(p));return 1;}))
   .then(Commands.literal("despertar").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();String f=NativeFruit.id(p);CompoundNBT n=data(p);if(f.isEmpty()||n.getInt("mastery_"+f)<60){Addon.tell(p,"Despertar Mares requer 60 usos validos.");return 0;}n.putBoolean("awake_"+f,true);Addon.tell(p,"Despertar Mares desbloqueado.");NativeBar.ring(p,ParticleTypes.ENCHANT,2);return 1;})));
 }
}
