package br.mares.addon;
import java.util.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.DevilFruitCapability;
import xyz.pixelatedw.mineminenomi.data.entity.devilfruit.IDevilFruit;
import xyz.pixelatedw.mineminenomi.items.AkumaNoMiItem;
final class NativeFruit {
 static String id(LivingEntity e){
  try{IDevilFruit d=DevilFruitCapability.get(e);if(d==null||!d.hasAnyDevilFruit())return "";return d.getDevilFruit().map(ResourceLocation::getPath).orElse("");}
  catch(RuntimeException|LinkageError ex){return "";}
 }
 static SortedSet<String> fruits(){
  SortedSet<String> out=new TreeSet<>();
  for(Item i:ForgeRegistries.ITEMS.getValues())if(i instanceof AkumaNoMiItem&&i.getRegistryName()!=null)out.add(i.getRegistryName().toString());
  return out;
 }
 static String status(LivingEntity e){
  try{IDevilFruit d=DevilFruitCapability.get(e);if(d==null)return "API nativa indisponivel";return d.hasAnyDevilFruit()?id(e):"Sem fruta";}
  catch(RuntimeException|LinkageError ex){return "API nativa indisponivel: "+ex.getClass().getSimpleName();}
 }
}
