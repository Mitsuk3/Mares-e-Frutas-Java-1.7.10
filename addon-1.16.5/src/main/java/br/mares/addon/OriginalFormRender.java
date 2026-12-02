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
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Addon.ID,value=Dist.CLIENT)
public final class OriginalFormRender{
 static final Map<UUID,Pose> STATES=new HashMap<>();
 static final Map<String,InsectZoanModel> MODELS=new HashMap<>();
 static final Map<String,AzureDragonModel> DRAGONS=new HashMap<>();
 static class Pose{String form,action="";boolean flight,reported;int seen,start,lastStep=-1;float gait,previousGait,walk,coil,previousCoil;final ImportedKaidoModel.Playback imported=new ImportedKaidoModel.Playback();Pose(String f,int t){form=f;seen=start=t;}}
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
  Pose current=STATES.get(s.uuid);current.action=s.action;current.flight=s.flight;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
 public static void render(RenderPlayerEvent.Pre e){
  PlayerEntity p=e.getPlayer();Pose pose=STATES.get(p.getUUID());
  if(pose==null)return;
  if(p.tickCount<pose.seen||p.tickCount-pose.seen>80){STATES.remove(p.getUUID());p.getPersistentData().remove(OriginalForms.KEY);p.refreshDimensions();return;}
  if(p.isInvisible()||p.isSpectator())return;
  boolean dragon=pose.form.startsWith("dragon");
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
   ImportedKaidoModel imported=dragon?ImportedKaidoModel.get(pose.form.endsWith("heavy")):null;
   if(imported!=null){float importedScale=scale*(pose.form.endsWith("heavy")?.78f:1f);m.scale(-importedScale,importedScale,importedScale);imported.draw(m,e.getBuffers(),e.getLight(),age,gait,motion,p.yHeadRot-yaw,p.xRot,pose.flight||!p.isOnGround(),pose.action,p.getAttackAnim(partial),pose.previousCoil+(pose.coil-pose.previousCoil)*partial,slim,pose.imported);}
   else {
   m.scale(-scale*size,-scale*size,scale*size);m.translate(0,-1.5,0);
   String variant=slim?pose.form.replace("_heavy","_alex_heavy"):pose.form;
   ResourceLocation tex=new ResourceLocation(Addon.ID,"textures/forms/"+variant+".png");
   IVertexBuilder buffer=e.getBuffers().getBuffer(RenderType.entityCutoutNoCull(tex));
   if(dragon){AzureDragonModel model=DRAGONS.computeIfAbsent(variant,AzureDragonModel::new);model.draw(m,buffer,e.getLight(),age,gait,motion,p.yHeadRot-yaw,p.xRot,pose.flight||!p.isOnGround(),pose.action,p.getAttackAnim(partial),pose.previousCoil+(pose.coil-pose.previousCoil)*partial);}
   else MODELS.computeIfAbsent(variant,InsectZoanModel::new).draw(m,buffer,e.getLight(),age,gait,motion,p.yHeadRot-yaw,p.xRot,pose.flight||!p.isOnGround(),p.getAttackAnim(partial));
   }
  }finally{m.popPose();}
  e.setCanceled(true);
  Minecraft mc=Minecraft.getInstance();
  if(!pose.reported&&mc.player!=null&&p.getUUID().equals(mc.player.getUUID())&&mc.getConnection()!=null){
   pose.reported=true;OriginalForms.NET.sendToServer(new OriginalForms.Rendered(pose.form));
   NativeBar.LOG.info("Mares client rendered form {}",pose.form);
  }
 }
}
