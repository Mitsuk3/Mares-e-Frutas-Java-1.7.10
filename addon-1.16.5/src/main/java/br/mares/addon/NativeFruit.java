package br.mares.addon;
import java.util.*;
import java.lang.reflect.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.registries.ForgeRegistries;
final class NativeFruit {
 static final String BASE="xyz.pixelatedw.mineminenomi.";
 static Object unwrap(Object o){if(o instanceof Optional)return ((Optional<?>)o).orElse(null);if(o instanceof LazyOptional)return ((LazyOptional<?>)o).orElse(null);return o;}
 static Object call(Object o,String n,Object... a)throws ReflectiveOperationException{
  if(o==null)throw new NoSuchMethodException(n);
  Class<?> c=o instanceof Class?(Class<?>)o:o.getClass();
  for(Method m:c.getMethods()){if(!m.getName().equals(n)||m.getParameterCount()!=a.length||o instanceof Class&&!Modifier.isStatic(m.getModifiers()))continue;boolean ok=true;for(int i=0;i<a.length;i++)if(a[i]!=null&&!m.getParameterTypes()[i].isInstance(a[i]))ok=false;if(ok)return unwrap(m.invoke(o instanceof Class?null:o,a));}throw new NoSuchMethodException(c.getName()+"."+n);
 }
 static Object data(LivingEntity e)throws ReflectiveOperationException{
  Class<?> c=Class.forName(BASE+"data.entity.devilfruit.DevilFruitCapability");
  try{return call(c,"get",e);}catch(NoSuchMethodException ex){return call(c,"getLazy",e);}
 }
 static String id(LivingEntity e){
  try{Object d=data(e);if(d==null)return "";
   for(String method:new String[]{"getDevilFruitItem","getDevilFruit"}){
    try{Object v=call(d,method);if(v instanceof Item){ResourceLocation x=((Item)v).getRegistryName();if(x!=null)return x.getPath();}if(v instanceof ResourceLocation)return ((ResourceLocation)v).getPath();if(v instanceof String){String s=(String)v;return s.contains(":")?s.substring(s.indexOf(':')+1):s;}}catch(ReflectiveOperationException|RuntimeException ignored){}
   }
  }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}return "";
 }
 static SortedSet<String> fruits(){SortedSet<String> out=new TreeSet<>();for(Item i:ForgeRegistries.ITEMS.getValues()){for(Class<?> c=i.getClass();c!=null;c=c.getSuperclass())if(c.getName().equals(BASE+"items.AkumaNoMiItem")){if(i.getRegistryName()!=null)out.add(i.getRegistryName().toString());break;}}return out;}
 static String status(LivingEntity e){try{Object d=data(e);if(d==null)return "API nativa indisponivel";String s=id(e);return s.isEmpty()?"Sem fruta identificada":s;}catch(ReflectiveOperationException|RuntimeException|LinkageError ex){return "API nativa indisponivel: "+ex.getClass().getSimpleName();}}
}
