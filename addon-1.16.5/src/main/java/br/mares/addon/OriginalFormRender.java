package br.mares.addon;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Addon.ID,value=Dist.CLIENT)
public final class OriginalFormRender{
 static final Map<UUID,Pose> STATES=new HashMap<>();
 static final Map<String,InsectZoanModel> MODELS=new HashMap<>();
 static class Pose{String form,action="";boolean flight,reported,diagnosed;int seen,start,lastStep=-1,actionStart;float gait,previousGait,walk,coil,previousCoil;final ImportedKaidoModel.Playback imported=new ImportedKaidoModel.Playback();Pose(String f,int t){form=f;seen=start=t;}}
 static void accept(OriginalForms.State s){
  Minecraft mc=Minecraft.getInstance();if(mc.level==null)return;
  net.minecraft.entity.Entity entity=mc.level.getEntity(s.entity);
  if(!(entity instanceof PlayerEntity)||!entity.getUUID().equals(s.uuid)){
   if(mc.player!=null&&mc.player.getUUID().equals(s.uuid))entity=mc.player;else return;
  }
  if(!OriginalForms.VALID.contains(s.form)){STATES.remove(s.uuid);entity.getPersistentData().remove(OriginalForms.KEY);entity.refreshDimensions();return;}
  if(!s.form.equals(entity.getPersistentData().getString(OriginalForms.KEY))){entity.getPersistentData().putString(OriginalForms.KEY,s.form);entity.refreshDimensions();}
  Pose pose=STATES.get(s.uuid);
  if(pose==null||!pose.form.equals(s.form)||entity.tickCount<pose.seen)STATES.put(s.uuid,new Pose(s.form,entity.tickCount));else pose.seen=entity.tickCount;
  Pose current=STATES.get(s.uuid);current.action=s.action;current.flight=s.flight;current.actionStart=entity.tickCount-s.elapsed;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
 public static void render(RenderPlayerEvent.Pre e){
  PlayerEntity p=e.getPlayer();Pose pose=STATES.get(p.getUUID());
  if(pose==null)return;
  if(p.tickCount<pose.seen||p.tickCount-pose.seen>80){STATES.remove(p.getUUID());p.getPersistentData().remove(OriginalForms.KEY);p.refreshDimensions();return;}
  if(p.isInvisible()||p.isSpectator())return;
  boolean dragon=pose.form.startsWith("dragon");
  if(dragon){ImportedKaidoModel imported=ImportedKaidoModel.get(pose.form.endsWith("heavy"));if(imported!=null)e.setCanceled(true);return;}
  float partial=e.getPartialRenderTick(),age=p.tickCount+partial;
  float distance=(float)Math.hypot(p.getX()-p.xo,p.getZ()-p.zo);
  if(pose.lastStep!=p.tickCount){pose.lastStep=p.tickCount;pose.previousGait=pose.gait;pose.gait+=Math.min(distance,.9f)*5;pose.walk+=(Math.min(1,distance*5)-pose.walk)*.42f;pose.previousCoil=pose.coil;float target=pose.form.equals("dragon_walk")&&p.isOnGround()&&!pose.flight&&distance<.025f?1:0;pose.coil+=(target-pose.coil)*(target>0?.14f:.30f);}
  float gait=pose.previousGait+(pose.gait-pose.previousGait)*partial;float motion=pose.walk;
  float t=Math.max(0,Math.min(1,(age-pose.start)/12f));float scale=.65f+.35f*t*t*(3-2*t);
  float size=dragon?(pose.form.endsWith("heavy")?1.35f:4.5f):1f;
  MatrixStack m=e.getMatrixStack();m.pushPose();
  try{
   float yaw=p.yBodyRotO+(p.yBodyRot-p.yBodyRotO)*partial;
   m.mulPose(Vector3f.YP.rotationDegrees(180-yaw));
   boolean slim=pose.form.endsWith("heavy")&&p instanceof net.minecraft.client.entity.player.AbstractClientPlayerEntity&&"slim".equals(((net.minecraft.client.entity.player.AbstractClientPlayerEntity)p).getModelName());
   m.scale(-scale*size,-scale*size,scale*size);m.translate(0,-1.5,0);
   String variant=slim?pose.form.replace("_heavy","_alex_heavy"):pose.form;
   ResourceLocation tex=new ResourceLocation(Addon.ID,"textures/forms/"+variant+".png");
   IVertexBuilder buffer=e.getBuffers().getBuffer(RenderType.entityCutoutNoCull(tex));
   MODELS.computeIfAbsent(variant,InsectZoanModel::new).draw(m,buffer,e.getLight(),age,gait,motion,p.yHeadRot-yaw,p.xRot,pose.flight||!p.isOnGround(),p.getAttackAnim(partial));
  }finally{m.popPose();}
  e.setCanceled(true);
  Minecraft mc=Minecraft.getInstance();
  if(!pose.reported&&mc.player!=null&&p.getUUID().equals(mc.player.getUUID())&&mc.getConnection()!=null){
   pose.reported=true;OriginalForms.NET.sendToServer(new OriginalForms.Rendered(pose.form));
   NativeBar.LOG.info("Mares client rendered form {}",pose.form);
  }
 }

 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void world(RenderWorldLastEvent e){
  Minecraft mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
  float partial=e.getPartialTicks();Vector3d cam=mc.gameRenderer.getMainCamera().getPosition();MatrixStack stack=e.getMatrixStack();
  IRenderTypeBuffer.Impl buffers=mc.renderBuffers().bufferSource();
  for(PlayerEntity p:mc.level.players()){
   Pose pose=STATES.get(p.getUUID());
   String form=p.getPersistentData().getString(OriginalForms.KEY);
   if(pose==null&&form.startsWith("dragon")){pose=new Pose(form,p.tickCount);STATES.put(p.getUUID(),pose);}
   if(pose==null||!pose.form.startsWith("dragon")||p.isInvisible()||p.isSpectator())continue;
   if(p.tickCount<pose.seen||p.tickCount-pose.seen>100){STATES.remove(p.getUUID());continue;}
   boolean hybrid=pose.form.endsWith("heavy");
   ImportedKaidoModel imported=ImportedKaidoModel.get(hybrid);
   if(imported==null){if(p==mc.player&&!pose.diagnosed){pose.diagnosed=true;String key=hybrid?"kaido_hybrid":"kaido_dragon";String error=ImportedKaidoModel.ERRORS.getOrDefault(key,"recursos ainda nao carregados");p.displayClientMessage(new net.minecraft.util.text.StringTextComponent("Mares: falha no modelo Gemini: "+error),false);}continue;}
   if(p==mc.player&&!mc.gameRenderer.getMainCamera().isDetached())continue;
   double x=p.xo+(p.getX()-p.xo)*partial,y=p.yo+(p.getY()-p.yo)*partial,z=p.zo+(p.getZ()-p.zo)*partial;
   if(new Vector3d(x,y,z).distanceTo(cam)>112)continue;
   float age=p.tickCount+partial,distance=(float)Math.hypot(p.getX()-p.xo,p.getZ()-p.zo);
   if(pose.lastStep!=p.tickCount){pose.lastStep=p.tickCount;pose.previousGait=pose.gait;pose.gait+=Math.min(distance,.9f)*5;pose.walk+=(Math.min(1,distance*5)-pose.walk)*.42f;pose.previousCoil=pose.coil;float target=!hybrid&&p.isOnGround()&&!pose.flight&&distance<.025f?1:0;pose.coil+=(target-pose.coil)*(target>0?.14f:.30f);}
   float gait=pose.previousGait+(pose.gait-pose.previousGait)*partial,coil=pose.previousCoil+(pose.coil-pose.previousCoil)*partial;
   stack.pushPose();
   try{
    stack.translate(x-cam.x,y-cam.y,z-cam.z);
    float yaw=p.yBodyRotO+(p.yBodyRot-p.yBodyRotO)*partial;
    stack.mulPose(Vector3f.YP.rotationDegrees(180-yaw));stack.scale(-1,1,1);
    int light=WorldRenderer.getLightColor(mc.level,p.blockPosition());
    imported.draw(stack,buffers,light,age,gait,pose.walk,p.yHeadRot-yaw,p.xRot,pose.flight||!p.isOnGround(),pose.action,Math.max(0,(age-pose.actionStart)/20f),p.getAttackAnim(partial),coil,false,pose.imported);
    if(!pose.reported&&p==mc.player&&mc.getConnection()!=null){pose.reported=true;OriginalForms.NET.sendToServer(new OriginalForms.Rendered(pose.form));p.displayClientMessage(new net.minecraft.util.text.StringTextComponent("Gemini: "+(hybrid?"forma hibrida":"dragao completo")+" renderizado ("+imported.bones.size()+" ossos)"),true);}
   }catch(RuntimeException|LinkageError ex){if(!pose.diagnosed){pose.diagnosed=true;NativeBar.LOG.error("Gemini draw failure",ex);if(p==mc.player)p.displayClientMessage(new net.minecraft.util.text.StringTextComponent("Mares: erro ao desenhar Gemini: "+ex.getClass().getSimpleName()),false);}}
   finally{stack.popPose();}
   buffers.endBatch(RenderType.entityCutoutNoCull(imported.texture));
   buffers.endBatch(RenderType.entityCutoutNoCull(KaidoEffects.TEX));
  }
 }
}
