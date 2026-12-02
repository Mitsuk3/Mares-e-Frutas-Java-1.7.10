package br.mares.addon;
import xyz.pixelatedw.mineminenomi.items.AkumaNoMiItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import xyz.pixelatedw.mineminenomi.api.enums.FruitType;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
final class NewFruits {
 static void register(){
  GeneratedExpansion.register();
  add("buku_buku_no_mi","Buku Buku no Mi",NativeBar.BUKU,NativeBar.BUKU_REST);
  add("mira_mira_no_mi","Mira Mira no Mi",NativeBar.MIRA,NativeBar.MIRA_VEIL);
  add("fuku_fuku_no_mi","Fuku Fuku no Mi",NativeBar.FUKU,NativeBar.FUKU_LIGHT);
  add("kibi_kibi_no_mi","Kibi Kibi no Mi",NativeBar.KIBI,NativeBar.KIBI_CARE);
  addZoan("mushi_mushi_no_mi_model_kabutomushi","Mushi Mushi no Mi, Model: Kabutomushi",NativeBar.BEETLE_WALK,NativeBar.BEETLE_HYBRID,NativeBar.BEETLE_SHELL);
  addZoan("mushi_mushi_no_mi_model_suzumebachi","Mushi Mushi no Mi, Model: Suzumebachi",NativeBar.HORNET_WALK,NativeBar.HORNET_HYBRID,NativeBar.HORNET_GLIDE);
  if(!DragonTarget.NATIVE)addZoan(DragonTarget.ID,"Uo Uo no Mi, Model: Seiryu",NativeBar.DRAGON_WALK,NativeBar.DRAGON_HYBRID,NativeBar.DRAGON_BREATH,NativeBar.DRAGON_FLIGHT,NativeBar.DRAGON_DASH,NativeBar.DRAGON_ROAR,NativeBar.DRAGON_SCALES,NativeBar.DRAGON_GUNDARI);
 }
 static void add(String id,String name,AbilityCore<?>... powers){
  Addon.ITEMS.register(id,()->new SharedTabFruit(name,FruitType.PARAMECIA,powers));
 }
 static void addZoan(String id,String name,AbilityCore<?>... powers){Addon.ITEMS.register(id,()->new SharedTabFruit(name,FruitType.ZOAN,powers));}
 static final class SharedTabFruit extends AkumaNoMiItem {
  SharedTabFruit(String name,FruitType type,AbilityCore<?>... powers){super(name,2,type,powers);}
  private ItemGroup nativeTab(){
   Item reference=ForgeRegistries.ITEMS.getValue(new ResourceLocation("mineminenomi","ito_ito_no_mi"));
   if(reference instanceof AkumaNoMiItem&&reference.getItemCategory()!=null)return reference.getItemCategory();
   for(Item item:ForgeRegistries.ITEMS.getValues()){
    ResourceLocation id=item.getRegistryName();
    if(item instanceof AkumaNoMiItem&&id!=null&&"mineminenomi".equals(id.getNamespace())&&item.getItemCategory()!=null)return item.getItemCategory();
   }
   return null;
  }
  @Override public void fillItemCategory(ItemGroup tab,NonNullList<ItemStack> stacks){
   ItemGroup target=nativeTab();
   if(target==null){super.fillItemCategory(tab,stacks);return;}
   if(tab==target||tab==ItemGroup.TAB_SEARCH)stacks.add(new ItemStack(this));
  }
 }
}
