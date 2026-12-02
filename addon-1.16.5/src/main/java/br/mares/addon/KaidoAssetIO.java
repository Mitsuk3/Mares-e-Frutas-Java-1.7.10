package br.mares.addon;
import java.io.*;
import java.nio.file.*;
import net.minecraftforge.fml.ModList;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
final class KaidoAssetIO{
 static InputStream open(String path)throws IOException{
  String full="assets/maresjava/"+path;
  InputStream input=KaidoAssetIO.class.getResourceAsStream("/"+full);
  if(input!=null)return input;
  try{
   Path file=ModList.get().getModFileById(Addon.ID).getFile().findResource(full.split("/"));
   if(Files.isRegularFile(file))return Files.newInputStream(file);
  }catch(RuntimeException|LinkageError ex){NativeBar.LOG.warn("Direct mod file access failed for {}",path,ex);}
  return Minecraft.getInstance().getResourceManager().getResource(new ResourceLocation(Addon.ID,path)).getInputStream();
 }
}