package br.mares.addon;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.*;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Addon.ID,value=Dist.CLIENT)
public final class BeamRender{
 static final Map<Integer,Entry> BEAMS=new HashMap<>();
 static final ResourceLocation TEX=new ResourceLocation(Addon.ID,"textures/effects/dragon_beam.png");
 static final ModelRenderer CORE=make(0),SHELL=make(16),RING=make(32);
 static ModelRenderer make(int u){ModelRenderer m=new ModelRenderer(64,64,u,0);m.addBox(-4,-4,0,8,8,8);return m;}
 static class Entry{BeamVisual v;long time;Object world;Entry(BeamVisual p,long t,Object w){v=p;time=t;world=w;}}
 static void accept(BeamVisual v){Minecraft mc=Minecraft.getInstance();if(mc.level!=null&&v.radius>0&&v.radius<=3&&v.end.subtract(v.start).length()<70)BEAMS.put(v.player,new Entry(v,mc.level.getGameTime(),mc.level));}
 @SubscribeEvent public static void render(RenderWorldLastEvent e){
  Minecraft mc=Minecraft.getInstance();if(mc.level==null){BEAMS.clear();return;}
  long now=mc.level.getGameTime();BEAMS.values().removeIf(x->x.world!=mc.level||now-x.time>5);
  if(BEAMS.isEmpty())return;
  MatrixStack m=e.getMatrixStack();Vector3d camera=mc.gameRenderer.getMainCamera().getPosition();
  IRenderTypeBuffer.Impl buffers=mc.renderBuffers().bufferSource();RenderType type=RenderType.entityCutoutNoCull(TEX);IVertexBuilder buf=buffers.getBuffer(type);
  for(Entry entry:BEAMS.values()){
   BeamVisual v=entry.v;Vector3d d=v.end.subtract(v.start);double len=d.length();if(len<.05)continue;
   double yaw=Math.atan2(d.x,d.z),pitch=-Math.atan2(d.y,Math.hypot(d.x,d.z));
   float phase=now+e.getPartialTicks();float radius=v.radius*(1+.07f*(float)Math.sin(phase*.8));
   m.pushPose();m.translate(v.start.x-camera.x,v.start.y-camera.y,v.start.z-camera.z);
   m.mulPose(Vector3f.YP.rotationDegrees((float)Math.toDegrees(yaw)));m.mulPose(Vector3f.XP.rotationDegrees((float)Math.toDegrees(pitch)));
   // Continuous solid prism, bright core, and rotating collars; not particle-only.
   m.pushPose();m.mulPose(Vector3f.ZP.rotationDegrees(phase*8));m.scale(radius*2,radius*2,(float)len*2);SHELL.render(m,buf,15728880,OverlayTexture.NO_OVERLAY);m.popPose();
   m.pushPose();m.mulPose(Vector3f.ZP.rotationDegrees(45-phase*8));m.scale(radius*1.65f,radius*1.65f,(float)len*2);CORE.render(m,buf,15728880,OverlayTexture.NO_OVERLAY);m.popPose();
   for(int i=0;i<Math.min(12,(int)len+1);i++){m.pushPose();m.translate(0,0,len*(i+.5)/Math.min(12,(int)len+1));m.mulPose(Vector3f.ZP.rotationDegrees(phase*18+i*25));m.scale(radius*2.5f,radius*2.5f,.45f);RING.render(m,buf,15728880,OverlayTexture.NO_OVERLAY);m.popPose();}
   m.popPose();
  }
  buffers.endBatch(type);
 }
}