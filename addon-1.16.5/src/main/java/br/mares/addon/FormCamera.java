package br.mares.addon;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Addon.ID,value=Dist.CLIENT)
public final class FormCamera {
 static Method move,zoom;static boolean failed=false;
 @SubscribeEvent public static void camera(EntityViewRenderEvent.CameraSetup e){
  Minecraft mc=Minecraft.getInstance();ActiveRenderInfo info=e.getInfo();if(failed||mc.player==null||info.getEntity()!=mc.player||!info.isDetached())return;
  String f=mc.player.getPersistentData().getString(OriginalForms.KEY);if(!OriginalForms.VALID.contains(f))return;
  if(f.startsWith("dragon")&&ImportedKaidoModel.get(f.endsWith("heavy"))==null)return;
  double extra=f.equals("dragon_walk")?22:f.endsWith("heavy")?4:2;
  try{
   if(move==null){move=ObfuscationReflectionHelper.findMethod(ActiveRenderInfo.class,"func_216782_a",double.class,double.class,double.class);zoom=ObfuscationReflectionHelper.findMethod(ActiveRenderInfo.class,"func_216779_a",double.class);}
   double clear=(Double)zoom.invoke(info,extra);move.invoke(info,-Math.max(0,clear),0d,0d);
  }catch(ReflectiveOperationException|RuntimeException ex){failed=true;NativeBar.LOG.warn("Mares camera extension unavailable",ex);}
 }
}