package br.mares.addon;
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
 @SubscribeEvent public static void hand(RenderHandEvent e){
  Minecraft mc=Minecraft.getInstance();if(mc.player==null||!e.getItemStack().isEmpty())return;
  String f=mc.player.getPersistentData().getString(OriginalForms.KEY);if(!OriginalForms.VALID.contains(f))return;
  boolean dragon=f.startsWith("dragon"),slim="slim".equals(mc.player.getModelName());int side=e.getHand()==Hand.MAIN_HAND?1:-1;if(mc.player.getMainArm()==HandSide.LEFT)side=-side;
  if(f.endsWith("_walk")){e.setCanceled(true);return;}
  String tex=slim?f.replace("_heavy","_alex_heavy"):f;
  ModelRenderer arm=new ModelRenderer(256,256,0,0);int w=slim?3:4;
  arm.texOffs(f.startsWith("hornet")?0:0,f.startsWith("hornet")?64:0).addBox(-w/2f,0,-2,w,12,4);
  arm.texOffs(dragon?64:128,dragon?64:128).addBox(-w/2f,10,-2,w,3,4);
  for(int k=0;k<w;k++)arm.texOffs(dragon?64:128,dragon?64:128).addBox(-w/2f+k,12,-2,1,2,2);
  MatrixStack m=e.getMatrixStack();m.pushPose();m.translate(side*.54,-.7,-.82);m.mulPose(Vector3f.XP.rotationDegrees(-65-e.getSwingProgress()*30));m.mulPose(Vector3f.ZP.rotationDegrees(side*15));m.scale(1.2f,1.2f,1.2f);
  arm.render(m,e.getBuffers().getBuffer(RenderType.entityCutoutNoCull(new ResourceLocation(Addon.ID,"textures/forms/"+tex+".png"))),e.getLight(),OverlayTexture.NO_OVERLAY);m.popPose();e.setCanceled(true);
 }
}