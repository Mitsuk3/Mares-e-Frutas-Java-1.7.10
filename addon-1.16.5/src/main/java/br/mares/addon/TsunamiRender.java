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
public final class TsunamiRender{
 static final ResourceLocation TEX=new ResourceLocation(Addon.ID,"textures/effects/tsunami.png");
 static final Map<Integer,Entry> WAVES=new HashMap<>();
 static final ModelRenderer DEEP=piece(0,0),FACE=piece(32,0),LIP=piece(0,32),FOAM=piece(32,32);
 static ModelRenderer piece(int u,int v){ModelRenderer m=new ModelRenderer(64,64,u,v);m.addBox(-4,-4,-4,8,8,8);return m;}
 static class Entry{TsunamiVisual v;long tick;Object world;Entry(TsunamiVisual p,long t,Object w){v=p;tick=t;world=w;}}
 static void accept(TsunamiVisual v){Minecraft mc=Minecraft.getInstance();if(mc.level!=null&&v.age>=0&&v.age<100)WAVES.put(v.owner,new Entry(v,mc.level.getGameTime(),mc.level));}
 static void part(MatrixStack m,IVertexBuilder b,ModelRenderer model,double x,double y,double z,float w,float h,float d,float angle,int light){
  m.pushPose();m.translate(x,y,z);m.mulPose(Vector3f.XP.rotationDegrees(angle));m.scale(w*2,h*2,d*2);model.render(m,b,light,OverlayTexture.NO_OVERLAY);m.popPose();
 }
 @SubscribeEvent public static void render(RenderWorldLastEvent e){
  Minecraft mc=Minecraft.getInstance();if(mc.level==null){WAVES.clear();return;}long now=mc.level.getGameTime();
  WAVES.values().removeIf(x->x.world!=mc.level||x.v.age+now-x.tick>=100||now-x.tick>12);
  if(WAVES.isEmpty())return;
  Vector3d cam=mc.gameRenderer.getMainCamera().getPosition();MatrixStack m=e.getMatrixStack();
  IRenderTypeBuffer.Impl buffers=mc.renderBuffers().bufferSource();RenderType rt=RenderType.entityCutoutNoCull(TEX);IVertexBuilder b=buffers.getBuffer(rt);
  for(Entry en:WAVES.values()){
   TsunamiVisual v=en.v;double age=v.age+Math.max(0,now-en.tick)+e.getPartialTicks(),rise=Math.max(0,TsunamiPower.rise(age));if(rise<.01)continue;
   double dist=TsunamiPower.distance(age),height=10*rise;int light=15728880;
   m.pushPose();m.translate(v.x-cam.x+Math.sin(v.yaw)*dist,v.y-cam.y,v.z-cam.z+Math.cos(v.yaw)*dist);m.mulPose(Vector3f.YP.rotationDegrees((float)Math.toDegrees(v.yaw)));
   // Eleven connected wave sections with an animated curved cross-section and curling white crest.
   for(int i=-5;i<=5;i++){
    float x=i*2, h=(float)(height*(.78+.22*Math.cos(i*.25)+.035*Math.sin(age*.19+i*.62)));
    double curl=Math.sin(age*.13+i*.35)*.34;
    part(m,b,DEEP,x,h*.16,-.95,2.05f,h*.32f,4.2f,0,light);
    part(m,b,FACE,x,h*.47,-.25,2.05f,h*.38f,2.7f,-12,light);
    part(m,b,FACE,x,h*.72,.50,2.05f,h*.25f,2.1f,-28,light);
    part(m,b,LIP,x,h*.88,1.25+curl,2.05f,h*.17f,2.0f,-47,light);
    part(m,b,LIP,x,h*.86,2.05+curl,2.05f,h*.13f,1.6f,-78,light);
    part(m,b,FOAM,x,h*.95,1.75+curl,2.05f,.44f,1.35f,-35,light);
    for(int k=0;k<2;k++){float phase=(float)((age*.09+i*.17+k*.5)%1);part(m,b,FOAM,x+(k-.5)*.6,h*(.97+phase*.11),2+phase*2,.30f+phase*.12f,.25f,.48f,0,light);}
   }
   m.popPose();
  }
  buffers.endBatch(rt);
 }
}