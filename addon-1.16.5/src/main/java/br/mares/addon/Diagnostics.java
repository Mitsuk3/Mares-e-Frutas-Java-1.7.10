package br.mares.addon;
import java.util.*;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import xyz.pixelatedw.mineminenomi.data.entity.ability.*;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.*;
import xyz.pixelatedw.mineminenomi.api.abilities.*;
final class Diagnostics {
 @SubscribeEvent public void commands(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.literal("mares").then(Commands.literal("diagnostico").executes(c->report(c.getSource().getPlayerOrException()))));
 }
 static int report(ServerPlayerEntity p){
  IDevilFruit fruit=DevilFruitCapability.get(p);
  IAbilityData data=AbilityDataCapability.get(p);
  Addon.chat(p,"Fruta identificada: "+NativeFruit.id(p));
  if(fruit!=null){Item item=fruit.getDevilFruitItem();Addon.chat(p,"ID salvo: "+fruit.getDevilFruit().map(ResourceLocation::toString).orElse("nenhum")+" | item: "+(item==null?"nenhum":String.valueOf(item.getRegistryName())));}
  List<AbilityCore<NativeBar>> cores=NativeBar.ATTACH.getOrDefault(NativeFruit.id(p),Collections.emptyList());
  int unlocked=0,equipped=0;
  if(data!=null)for(AbilityCore<NativeBar> core:cores){if(data.hasUnlockedAbility(core))unlocked++;if(data.hasEquippedAbility(core))equipped++;}
  Addon.chat(p,"Poderes Mares: "+cores.size()+" | desbloqueados: "+unlocked+" | equipados: "+equipped);
  Addon.chat(p,"Forma: "+p.getPersistentData().getString(OriginalForms.KEY)+" | ultimo poder: "+p.getPersistentData().getString("mares_last_activated"));
  String seen=p.getPersistentData().getString("mares_rendered_form");Addon.chat(p,"Render do cliente: "+(seen.isEmpty()?"ainda nao confirmado":seen)+" (use F5 para ver a forma).");
  if(equipped==0&&unlocked>0)Addon.chat(p,"Abra o menu nativo de habilidades e equipe um poder na barra.");
  return 1;
 }
}
