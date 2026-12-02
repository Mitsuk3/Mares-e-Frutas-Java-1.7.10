package br.mares.addon;
import xyz.pixelatedw.mineminenomi.items.AkumaNoMiItem;
import xyz.pixelatedw.mineminenomi.api.enums.FruitType;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
final class NewFruits {
 static void register(){
  add("buku_buku_no_mi","Buku Buku no Mi",NativeBar.BUKU,NativeBar.BUKU_REST);
  add("mira_mira_no_mi","Mira Mira no Mi",NativeBar.MIRA,NativeBar.MIRA_VEIL);
  add("fuku_fuku_no_mi","Fuku Fuku no Mi",NativeBar.FUKU,NativeBar.FUKU_LIGHT);
  add("kibi_kibi_no_mi","Kibi Kibi no Mi",NativeBar.KIBI,NativeBar.KIBI_CARE);
 }
 static void add(String id,String name,AbilityCore<?>... powers){
  Addon.ITEMS.register(id,()->new AkumaNoMiItem(name,2,FruitType.PARAMECIA,powers));
 }
}
