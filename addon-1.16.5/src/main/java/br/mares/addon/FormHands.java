package br.mares.addon;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.*;
import net.minecraft.util.math.vector.Vector3f;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Addon.ID,value=Dist.CLIENT)
public final class FormHands{
 static final Map<String,ModelRenderer> MODELS=new HashMap<>();
 static void box(ModelRenderer m,int mat,float x,float y,float z,int w,int h,int d){m.texOffs(mat%4*64,mat/4*64).addBox(x,y,z,w,h,d);}
 static ModelRenderer make(String f){
  boolean dragon=f.startsWith("dragon"),giant=f.equals("dragon_walk"),hornet=f.startsWith("hornet"),slim=f.contains("alex");
  int skin=dragon?12:hornet?4:0,claw=dragon?5:10,accent=dragon?0:1;
  int w=giant?10:dragon?(slim?5:6):slim?3:4,depth=giant?8:dragon?6:4;
  ModelRenderer arm=new ModelRenderer(256,256,0,0);box(arm,skin,-w/2f,0,-depth/2f,w,giant?13:10,depth);
  box(arm,accent,-w/2f,giant?11:8,-depth/2f,w,4,depth);
  int fingers=dragon?4:3;for(int k=0;k<fingers;k++){float x=-w/2f+.3f+k*(w-1f)/fingers;box(arm,skin,x,giant?14:11,-depth/2f,giant?2:1,giant?4:3,depth-1);box(arm,claw,x,giant?17:13,-depth/2f-1,giant?2:1,giant?3:2,2);}
  return arm;
 }
 @SubscribeEvent public static void hand(RenderHandEvent e){
  Minecraft mc=Minecraft.getInstance();if(mc.player==null||!e.getItemStack().isEmpty())return;
  String f=mc.player.getPersistentData().getString(OriginalForms.KEY);if(!OriginalForms.VALID.contains(f))return;
  boolean giant=f.equals("dragon_walk"),slim=!f.startsWith("dragon")&&f.endsWith("heavy")&&"slim".equals(mc.player.getModelName());
  if(f.endsWith("_walk")&&!giant){e.setCanceled(true);return;}
  if(!giant&&e.getHand()!=Hand.MAIN_HAND){e.setCanceled(true);return;}
  int side=e.getHand()==Hand.MAIN_HAND?1:-1;if(mc.player.getMainArm()==HandSide.LEFT)side=-side;
  ImportedKaidoModel imported=f.startsWith("dragon")?ImportedKaidoModel.get(!giant):null;
  if(imported!=null){MatrixStack ms=e.getMatrixStack();ms.pushPose();try{ms.translate(side*(giant?.78:.62),-(giant?.86:.70),-(giant?1.35:1.05));float s=giant?.92f:.75f;ms.scale(s,s,s);OriginalFormRender.Pose pose=OriginalFormRender.STATES.get(mc.player.getUUID());String a=pose==null?"":pose.action;float t=pose==null?0:Math.max(0,(mc.player.tickCount-pose.actionStart)/20f);imported.drawHand(ms,e.getBuffers(),e.getLight(),side<0,slim,e.getSwingProgress(),a,t);}finally{ms.popPose();}e.setCanceled(true);return;}
  if(f.startsWith("dragon"))return;
  String variant=slim?f.replace("_heavy","_alex_heavy"):f;
  ModelRenderer arm=MODELS.computeIfAbsent(variant,FormHands::make);
  MatrixStack m=e.getMatrixStack();m.pushPose();float swing=e.getSwingProgress();float bob=(float)Math.sin(mc.player.tickCount*.18)*.018f;
  m.translate(side*(giant?.78:.66),-(giant?.96:.88)+bob,-(giant?1.12:.82));
  m.mulPose(Vector3f.XP.rotationDegrees(-78-swing*32));m.mulPose(Vector3f.ZP.rotationDegrees(side*(giant?12:18)));m.scale(giant?1.7f:1.1f,giant?1.7f:1.1f,giant?1.7f:1.1f);
  arm.render(m,e.getBuffers().getBuffer(RenderType.entityCutoutNoCull(new ResourceLocation(Addon.ID,"textures/forms/"+variant+".png"))),e.getLight(),OverlayTexture.NO_OVERLAY);m.popPose();e.setCanceled(true);
 }
}