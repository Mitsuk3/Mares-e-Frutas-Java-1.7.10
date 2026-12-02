package br.mares.addon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.block.*;
import net.minecraft.util.math.vector.*;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Addon.ID,value=Dist.CLIENT)
public final class SailRender{
 @SubscribeEvent public static void render(RenderWorldLastEvent e){
  Minecraft mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
  float f=e.getPartialTicks();
  Vector3d cam=mc.gameRenderer.getMainCamera().getPosition();
  MatrixStack m=e.getMatrixStack();IRenderTypeBuffer.Impl buf=mc.renderBuffers().bufferSource();
  for(BoatEntity b:mc.level.getEntitiesOfClass(BoatEntity.class,mc.player.getBoundingBox().inflate(64),x->x.hasCustomName()&&SailboatItem.LABEL.equals(x.getCustomName().getString()))){
   m.pushPose();
   m.translate(b.xo+(b.getX()-b.xo)*f-cam.x,b.yo+(b.getY()-b.yo)*f-cam.y,b.zo+(b.getZ()-b.zo)*f-cam.z);
   m.mulPose(Vector3f.YP.rotationDegrees(-(b.yRotO+(b.yRot-b.yRotO)*f)));
   int light=LightTexture.pack(12,15);
   block(mc,m,buf,Blocks.SPRUCE_LOG.defaultBlockState(),-.065,.15,-.065,.13,2.0,.13,light);
   block(mc,m,buf,Blocks.SPRUCE_PLANKS.defaultBlockState(),-.85,1.75,-.065,1.7,.09,.13,light);
   double wind=Math.sin((b.tickCount+f)*.12)*.07;
   for(int i=0;i<9;i++){double x=-.78+i*.175;double curve=Math.sin(i*Math.PI/8)*.13+wind*Math.sin(i*Math.PI/8);
    block(mc,m,buf,Blocks.WHITE_WOOL.defaultBlockState(),x,.75,curve,.175,.98,.055,light);
    if(i==4)block(mc,m,buf,Blocks.RED_WOOL.defaultBlockState(),x,1.05,curve-.01,.175,.25,.075,light);
   }
   block(mc,m,buf,Blocks.RED_WOOL.defaultBlockState(),0,2.05,0,.48,.22,.07,light);
   m.popPose();
  }
  buf.endBatch();
 }
 static void block(Minecraft mc,MatrixStack m,IRenderTypeBuffer buf,BlockState state,double x,double y,double z,double sx,double sy,double sz,int light){
  m.pushPose();m.translate(x,y,z);m.scale((float)sx,(float)sy,(float)sz);mc.getBlockRenderer().renderSingleBlock(state,m,buf,light,OverlayTexture.NO_OVERLAY);m.popPose();
 }
}
