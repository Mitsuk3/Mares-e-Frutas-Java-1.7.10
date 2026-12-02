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
 static final Map<String,Creature> MODELS=new HashMap<>();
 static final Map<String,AzureDragonModel> DRAGONS=new HashMap<>();
 static class Pose{String form,action="";boolean flight,reported;int seen,start;Pose(String f,int t){form=f;seen=start=t;}}
 static void accept(OriginalForms.State s){
  Minecraft mc=Minecraft.getInstance();if(mc.level==null)return;
  net.minecraft.entity.Entity entity=mc.level.getEntity(s.entity);
  if(!(entity instanceof PlayerEntity)||!entity.getUUID().equals(s.uuid)){
   if(mc.player!=null&&mc.player.getUUID().equals(s.uuid))entity=mc.player;else return;
  }
  if(!OriginalForms.VALID.contains(s.form)){STATES.remove(s.uuid);return;}
  Pose pose=STATES.get(s.uuid);
  if(pose==null||!pose.form.equals(s.form)||entity.tickCount<pose.seen)STATES.put(s.uuid,new Pose(s.form,entity.tickCount));else pose.seen=entity.tickCount;
  Pose current=STATES.get(s.uuid);current.action=s.action;current.flight=s.flight;
 }
 @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
 public static void render(RenderPlayerEvent.Pre e){
  PlayerEntity p=e.getPlayer();Pose pose=STATES.get(p.getUUID());
  if(pose==null)return;
  if(p.tickCount<pose.seen||p.tickCount-pose.seen>80){STATES.remove(p.getUUID());return;}
  if(p.isInvisible()||p.isSpectator())return;
  boolean dragon=pose.form.startsWith("dragon");
  float partial=e.getPartialRenderTick(),age=p.tickCount+partial;
  float motion=(float)Math.min(1,Math.hypot(p.getX()-p.xo,p.getZ()-p.zo)*5);
  float t=Math.max(0,Math.min(1,(age-pose.start)/12f));float scale=.65f+.35f*t*t*(3-2*t);
  float size=dragon?(pose.form.endsWith("heavy")?1.12f:1.20f):1f;
  MatrixStack m=e.getMatrixStack();m.pushPose();
  try{
   float yaw=p.yBodyRotO+(p.yBodyRot-p.yBodyRotO)*partial;
   m.mulPose(Vector3f.YP.rotationDegrees(180-yaw));m.scale(-scale*size,-scale*size,scale*size);m.translate(0,-1.5,0);
   ResourceLocation tex=new ResourceLocation(Addon.ID,"textures/forms/"+pose.form+".png");
   IVertexBuilder buffer=e.getBuffers().getBuffer(RenderType.entityCutoutNoCull(tex));
   if(dragon){AzureDragonModel model=DRAGONS.computeIfAbsent(pose.form,AzureDragonModel::new);model.draw(m,buffer,e.getLight(),age,motion,p.yHeadRot-yaw,p.xRot,pose.flight||!p.isOnGround(),pose.action,p.getAttackAnim(partial));}
   else MODELS.computeIfAbsent(pose.form,Creature::new).draw(m,buffer,e.getLight(),age,motion,p.yHeadRot-yaw,p.xRot,!p.isOnGround());
  }finally{m.popPose();}
  e.setCanceled(true);
  Minecraft mc=Minecraft.getInstance();
  if(!pose.reported&&mc.player!=null&&p.getUUID().equals(mc.player.getUUID())&&mc.getConnection()!=null){
   pose.reported=true;OriginalForms.NET.sendToServer(new OriginalForms.Rendered(pose.form));
   NativeBar.LOG.info("Mares client rendered form {}",pose.form);
  }
 }
 static final class Creature{
  final ModelRenderer root,head,leftWing,rightWing,abdomen;
  final List<ModelRenderer> legs=new ArrayList<>(),arms=new ArrayList<>(),antennae=new ArrayList<>();
  final boolean hybrid,hornet;
  Creature(String id){
   hybrid=id.endsWith("heavy");hornet=id.startsWith("hornet");
   root=part(null,0,hybrid?1:15,0);
   if(hybrid){
    box(root,0,0,-5,-4,-3,10,12,6);box(root,0,20,-4,8,-3,8,4,6);
    head=part(root,0,-4,0);box(head,40,0,-4,-7,-4,8,7,8);
    for(int side:new int[]{-1,1}){
     ModelRenderer arm=part(root,side*5,-1,0);box(arm,0,42,side<0?-3:0,-1,-2,3,10,4);arms.add(arm);
     ModelRenderer leg=part(root,side*2.3f,12,0);box(leg,20,42,-2,0,-2,4,11,4);legs.add(leg);
    }
   }else{
    box(root,0,0,-5,-5,-6,10,7,12);
    head=part(root,0,-2,-6);box(head,40,0,-4,-3,-6,8,6,6);
    for(int side:new int[]{-1,1})for(int row=0;row<3;row++){
     ModelRenderer leg=part(root,side*4,0,-4+row*4);box(leg,0,42,side<0?-7:0,-1,-1,7,2,2);
     ModelRenderer shin=part(leg,side*6,0,0);box(shin,20,42,-1,0,-1,2,5,2);legs.add(leg);
    }
   }
   abdomen=part(root,0,hybrid?6:-1,hybrid?4:5);
   box(abdomen,0,64,-5,-4,0,10,7,hornet?11:8);
   if(hornet)box(abdomen,40,64,-1,-1,10,2,2,4);
   else {box(head,44,20,-1,-2,-10,2,3,7);box(head,58,20,-1,-5,-10,2,4,2);}
   leftWing=part(root,-3,hybrid?0:-4,0);rightWing=part(root,3,hybrid?0:-4,0);
   box(leftWing,64,0,-(hornet?15:10),0,0,hornet?15:10,1,10);
   box(rightWing,64,16,0,0,0,hornet?15:10,1,10);
   for(int side:new int[]{-1,1}){
    ModelRenderer eye=part(head,side*3,-2,-4);box(eye,96,48,-1,-1,-2,2,3,2);
    ModelRenderer antenna=part(head,side*2,-4,-4);box(antenna,100,64,-.5f,-5,-.5f,1,5,1);antennae.add(antenna);
   }
  }
  ModelRenderer part(ModelRenderer parent,float x,float y,float z){ModelRenderer p=new ModelRenderer(128,128,0,0);p.setPos(x,y,z);if(parent!=null)parent.addChild(p);return p;}
  void box(ModelRenderer p,int u,int v,float x,float y,float z,int w,int h,int d){p.texOffs(u,v).addBox(x,y,z,w,h,d);}
  void draw(MatrixStack m,IVertexBuilder b,int light,float age,float move,float yaw,float pitch,boolean air){
   root.xRot=(air?.12f:0)+(float)Math.sin(age*.14)*.025f;
   head.yRot=yaw*.011f;head.xRot=pitch*.012f;
   float swing=(float)Math.cos(age*.65)*move;
   for(int i=0;i<legs.size();i++){ModelRenderer leg=legs.get(i);leg.xRot=hybrid?(i%2==0?swing:-swing):0;leg.yRot=hybrid?0:(i%2==0?swing:-swing)*.45f;leg.zRot=hybrid?0:(i<3?-.25f:.25f);}
   for(int i=0;i<arms.size();i++)arms.get(i).xRot=(i==0?-swing:swing)*.9f;
   for(int i=0;i<antennae.size();i++)antennae.get(i).zRot=(i==0?-1:1)*(.3f+(float)Math.sin(age*.18)*.08f);
   float flap=air?(float)Math.sin(age*(hornet?1.5:.95))*.85f:(float)Math.sin(age*.15)*.08f;
   leftWing.zRot=-(air?.45f:.12f)-flap;rightWing.zRot=(air?.45f:.12f)+flap;
   leftWing.yRot=air?-.35f:-.08f;rightWing.yRot=air?.35f:.08f;
   abdomen.xRot=(float)Math.sin(age*.16)*.06f+(air?.18f:0);
   root.render(m,b,light,OverlayTexture.NO_OVERLAY);
  }
 }
}
