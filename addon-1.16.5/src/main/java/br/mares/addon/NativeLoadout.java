package br.mares.addon;
import java.util.*;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import xyz.pixelatedw.mineminenomi.api.abilities.*;
import xyz.pixelatedw.mineminenomi.api.helpers.AbilityHelper;
import xyz.pixelatedw.mineminenomi.data.entity.ability.*;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncAbilityDataPacket;
import xyz.pixelatedw.mineminenomi.wypi.WyNetwork;
final class NativeLoadout {
 static final String KEY="mares_native_loadout_v082";
 @SubscribeEvent public void tick(TickEvent.PlayerTickEvent event){
  if(event.phase!=TickEvent.Phase.END||!(event.player instanceof ServerPlayerEntity)||event.player.tickCount%20!=0)return;
  ServerPlayerEntity p=(ServerPlayerEntity)event.player;
  String fruit=NativeFruit.id(p);
  CompoundNBT n=p.getPersistentData();
  if(fruit.isEmpty()){n.remove(KEY);return;}
  if(fruit.equals(n.getString(KEY)))return;
  List<AbilityCore<NativeBar>> cores=NativeBar.ATTACH.get(fruit);
  if(cores==null||cores.isEmpty())return;
  if(repair(p,false))n.putString(KEY,fruit);
 }
 @SubscribeEvent public void commands(RegisterCommandsEvent event){
  event.getDispatcher().register(Commands.literal("mares").then(Commands.literal("barra").executes(c->repair(c.getSource().getPlayerOrException(),true)?1:0)));
 }
 static boolean repair(ServerPlayerEntity p,boolean manual){
  String fruit=NativeFruit.id(p);List<AbilityCore<NativeBar>> cores=NativeBar.ATTACH.get(fruit);
  IAbilityData data=AbilityDataCapability.get(p);
  if(data==null||cores==null||cores.isEmpty()){if(manual)Addon.tell(p,"Nenhum poder complementar para a fruta atual.");return false;}
  boolean changed=false;int unlocked=0,equipped=0,added=0;
  for(AbilityCore<NativeBar> core:cores){
   if(AbilityHelper.verifyIfAbilityIsBanned(core))continue;
   if(!data.hasUnlockedAbility(core)){
    if(AbilityHelper.checkAndUnlockAbility(p,core))changed=true;
   }
   if(!data.hasUnlockedAbility(core))continue;
   unlocked++;
   if(data.hasEquippedAbility(core)){equipped++;continue;}
   int limit=data.getRawEquippedAbilities().size();
   for(int slot=0;slot<limit;slot++){
    if(data.getEquippedAbility(slot)!=null)continue;
    NativeBar instance=core.createAbility();
    if(data.setEquippedAbility(slot,instance)){
     instance.onEquip(p);changed=true;equipped++;added++;break;
    }
   }
  }
  if(changed||manual)WyNetwork.sendTo(new SSyncAbilityDataPacket(p.getId(),data),p);
  if(manual||added>0)Addon.chat(p,"Mares: "+unlocked+" poderes desbloqueados, "+equipped+" equipados na barra nativa; "+added+" novos.");
  return unlocked>0;
 }
}
