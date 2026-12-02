package br.mares.addon;
import java.util.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;

/** Original, articulated species-specific insect Zoan rig. */
final class InsectZoanModel {
 static final int SHELL=0,EDGE=1,VENTRAL=2,DARK=3,YELLOW=4,BLACK=5,EYE=6,MEMBRANE=7,VEIN=8,HORN=9,CLAW=10,CLOTH=11,TRIM=12,ACCENT=13,MOUTH=14,JOINT=15;
 final boolean hornet,hybrid,slim;
 final ModelRenderer root,head,abdomen;
 final List<ModelRenderer> legs=new ArrayList<>(),shins=new ArrayList<>(),feet=new ArrayList<>(),arms=new ArrayList<>(),forearms=new ArrayList<>(),antennae=new ArrayList<>(),antennaTips=new ArrayList<>(),mandibles=new ArrayList<>(),wingRoots=new ArrayList<>(),wingTips=new ArrayList<>(),elytra=new ArrayList<>(),abdomenSegments=new ArrayList<>();
 final List<Integer> legSides=new ArrayList<>(),legRows=new ArrayList<>(),wingSides=new ArrayList<>();
 InsectZoanModel(String id){
  hornet=id.startsWith("hornet");hybrid=id.endsWith("heavy");slim=id.contains("alex");
  root=part(null,0,hybrid?-2:12,0);
  int primary=hornet?YELLOW:SHELL;
  if(hybrid){
   box(root,primary,slim?-5:-6,-7,-4,slim?10:12,14,8);
   box(root,VENTRAL,-4,-5,-4.5f,8,11,2);
   for(int i=0;i<3;i++)box(root,EDGE,-4,-4+i*4,-5,8,1,1);
   box(root,CLOTH,-5,7,-3,10,5,6);
   box(root,TRIM,-5,7,-3.5f,10,2,1);
   for(int side:new int[]{-1,1}){
    ModelRenderer arm=part(root,side*(slim?5:6),-5,0);
    int aw=slim?3:4;box(arm,primary,side<0?-aw:0,-1,-2.5f,aw,8,5);
    box(arm,hornet?BLACK:EDGE,side<0?-5:1,-2,-2,4,3,4);
    ModelRenderer fore=part(arm,side*aw/2f,6,0);
    box(fore,primary,slim?-1.5f:-2,0,-2,slim?3:4,7,4);
    box(fore,JOINT,-1.5f,6,-1.5f,3,2,3);
    for(int c=0;c<3;c++)box(fore,CLAW,-1.5f+c*1.2f,8,-2,1,2,2);
    arms.add(arm);forearms.add(fore);
    ModelRenderer leg=part(root,side*2.6f,12,0);
    box(leg,CLOTH,-2.5f,0,-2.5f,5,6,5);
    ModelRenderer shin=part(leg,0,5,0);
    box(shin,primary,-2,0,-2,4,6,4);
    box(shin,EDGE,-2.1f,1,-2.3f,4,3,1);
    ModelRenderer foot=part(shin,0,5,0);
    box(foot,JOINT,-2,0,-4,4,3,6);
    for(int c=0;c<3;c++)box(foot,CLAW,-1.5f+c*1.3f,1,-5,1,2,2);
    addLeg(leg,shin,foot,side,0);
    // Additional short articulated insect limbs on the back of the hybrid.
    for(int row=0;row<2;row++){
     ModelRenderer extra=part(root,side*4,2+row*4,3);
     box(extra,primary,side<0?-4:0,-.5f,0,4,2,2);
     ModelRenderer lower=part(extra,side*3,0,0);box(lower,JOINT,-1,0,0,2,4,2);
     ModelRenderer tip=part(lower,0,4,0);box(tip,CLAW,-1,0,-1,2,2,2);
     addLeg(extra,lower,tip,side,row+1);
    }
   }
   head=part(root,0,-8,0);
   abdomen=part(root,0,5,4);
  }else{
   if(hornet){
    box(root,YELLOW,-4,-4,-5,8,7,10);
    box(root,BLACK,-3,-5,-2,6,2,6);box(root,VENTRAL,-3,2,-4,6,2,8);
    box(root,JOINT,-2,-2,4,4,4,5);
   }else{
    box(root,SHELL,-6,-5,-7,12,9,13);box(root,EDGE,-5,-6,-6,10,2,9);
    box(root,VENTRAL,-5,3,-6,10,2,12);
    box(root,DARK,-6,-1,-7,12,2,2);
   }
   head=part(root,0,-1,hornet?-5:-7);
   abdomen=part(root,0,0,hornet?8:5);
   // Six walking legs, each with independent thigh, shin and foot.
   for(int side:new int[]{-1,1})for(int row=0;row<3;row++){
    ModelRenderer leg=part(root,side*(hornet?3.5f:5),0,-4+row*4);
    box(leg,primary,side<0?-5:0,-1,-1,5,2,2);
    ModelRenderer shin=part(leg,side*4,0,0);box(shin,JOINT,-1,0,-1,2,6,2);
    ModelRenderer foot=part(shin,0,5,0);box(foot,CLAW,-1,0,-2,2,2,4);
    addLeg(leg,shin,foot,side,row);
   }
  }
  if(hornet)buildHornet(hybrid);else buildBeetle(hybrid);
  for(int side:new int[]{-1,1}){
   ModelRenderer antenna=part(head,side*2.3f,-3,-3);
   box(antenna,JOINT,-.6f,-5,-.6f,1,5,1);
   ModelRenderer tip=part(antenna,0,-4,0);box(tip,ACCENT,-.5f,-4,-.5f,1,4,1);
   antennae.add(antenna);antennaTips.add(tip);
   ModelRenderer jaw=part(head,side*2,1,-4);
   box(jaw,MOUTH,side<0?-2:0,-1,-3,2,2,4);
   box(jaw,CLAW,side<0?-1.8f:.8f,-1,-4,1,2,2);
   mandibles.add(jaw);
  }
 }
 void addLeg(ModelRenderer thigh,ModelRenderer shin,ModelRenderer foot,int side,int row){legs.add(thigh);shins.add(shin);feet.add(foot);legSides.add(side);legRows.add(row);}
 void buildBeetle(boolean h){
  box(head,SHELL,-4,-4,-4,8,7,7);
  box(head,EDGE,-3,-5,-3,6,2,5);
  for(int side:new int[]{-1,1})box(head,EYE,side<0?-4.3f:3.3f,-2,-4.5f,1,3,3);
  // Rhinoceros horn: stepped main shaft, upturned tip, branched prongs.
  ModelRenderer horn=part(head,0,-2,-3);horn.xRot=-.13f;
  box(horn,HORN,-1.5f,-1,-8,3,3,8);
  ModelRenderer tip=part(horn,0,0,-7);tip.xRot=-.48f;
  box(tip,HORN,-1,-2,-5,2,3,5);
  for(int side:new int[]{-1,1}){
   ModelRenderer prong=part(tip,side*.7f,-1,-3);prong.zRot=side*.55f;
   box(prong,HORN,-.5f,-4,-1,1,4,2);
  }
  box(head,HORN,-1,-6,-1,2,5,2);
  int width=h?8:12,length=h?10:15;
  box(abdomen,VENTRAL,-width/2f,0,0,width,5,length);
  for(int k=0;k<4;k++)box(abdomen,EDGE,-width/2f,3,k*length/4,width,1,2);
  for(int side:new int[]{-1,1}){
   ModelRenderer cover=part(abdomen,side*.4f,-2,0);
   box(cover,SHELL,side<0?-width/2f:0,-2,0,width/2,5,length);
   box(cover,EDGE,side<0?-width/2f:width/2f-1,-2,1,1,2,length-2);
   box(cover,ACCENT,side<0?-width/2f+1:1,-3,3,width/2-2,1,length-5);
   elytra.add(cover);
   wing(side,h?12:15,9,0);
  }
 }
 void buildHornet(boolean h){
  box(head,YELLOW,-4,-4,-4,8,7,7);box(head,BLACK,-3,-5,-2,6,2,5);
  box(head,VENTRAL,-2.5f,0,-5,5,2,2);
  for(int side:new int[]{-1,1}){
   box(head,EYE,side<0?-4.5f:3.5f,-3.5f,-4.5f,1,5,5);
   box(head,BLACK,side<0?-3.5f:1.5f,-4,-4.8f,2,1,2);
  }
  ModelRenderer prev=abdomen;
  for(int i=0;i<5;i++){
   ModelRenderer seg=part(prev,0,0,i==0?0:3);int w=new int[]{5,8,9,7,4}[i];
   box(seg,i%2==0?YELLOW:BLACK,-w/2f,-w/2f,0,w,w,4);
   box(seg,VENTRAL,-w/3f,w/2f-1,1,Math.max(2,w*2/3),1,2);
   abdomenSegments.add(seg);prev=seg;
  }
  box(prev,BLACK,-1,-1,3,2,2,3);box(prev,HORN,-.5f,-.5f,5,1,1,3);
  // Two pairs, front and rear wings have different silhouettes and hinges.
  for(int side:new int[]{-1,1}){wing(side,h?16:18,7,0);wing(side,h?11:13,6,1);}
 }
 void wing(int side,int span,int depth,int row){
  ModelRenderer wing=part(root,side*(hybrid?3:2),hybrid?-3:-4,row==0?1:5);
  int half=span/2;
  box(wing,MEMBRANE,side<0?-half:0,0,0,half,1,depth);
  box(wing,VEIN,side<0?-half:0,-.15f,0,half,1,1);
  box(wing,VEIN,side<0?-half:0,-.15f,depth-2,half,1,1);
  ModelRenderer tip=part(wing,side*half,0,0);
  box(tip,MEMBRANE,side<0?-(span-half):0,0,1,span-half,1,depth-2);
  box(tip,VEIN,side<0?-(span-half):0,-.15f,1,span-half,1,1);
  wingRoots.add(wing);wingTips.add(tip);wingSides.add(side);
 }
 ModelRenderer part(ModelRenderer parent,float x,float y,float z){ModelRenderer p=new ModelRenderer(256,256,0,0);p.setPos(x,y,z);if(parent!=null)parent.addChild(p);return p;}
 void box(ModelRenderer p,int material,float x,float y,float z,int w,int h,int d){p.texOffs((material%4)*64,(material/4)*64).addBox(x,y,z,w,h,d);}
 void draw(MatrixStack m,IVertexBuilder buffer,int light,float age,float gait,float move,float yaw,float pitch,boolean air,float attack){
  root.xRot=air?(hybrid?-.08f:.12f):0;
  root.y=(hybrid?-2:12)+(float)Math.sin(age*.16)*(air?1.2f:.25f);
  head.yRot=Math.max(-.6f,Math.min(.6f,yaw*.011f));head.xRot=pitch*.01f;
  
  for(int i=0;i<legs.size();i++){
   int side=legSides.get(i),row=legRows.get(i);
   float swing=(float)Math.sin(gait+(row%2)*Math.PI+(side==1?Math.PI:0))*move;
   ModelRenderer leg=legs.get(i),shin=shins.get(i),foot=feet.get(i);
   if(hybrid&&row==0){leg.xRot=air?-.16f:swing*.66f;leg.yRot=0;leg.zRot=side*.05f;shin.xRot=air?.28f:Math.max(0,-swing)*.5f;foot.xRot=-shin.xRot*.45f;}
   else{leg.xRot=air?.16f:0;leg.yRot=air?side*.6f:side*(.15f+swing*.36f);leg.zRot=side*(air?.34f:.10f+Math.max(0,swing)*.32f);shin.xRot=air?.55f:.06f;shin.zRot=-side*(air?.5f:.22f);foot.xRot=-shin.xRot*.5f;}
  }
  for(int i=0;i<arms.size();i++){
   float swing=(float)Math.cos(gait+i*Math.PI)*move;
   arms.get(i).xRot=air?-.24f:swing*.64f-(i==0?attack*.9f:0);
   arms.get(i).zRot=(i==0?1:-1)*(air?.42f:.24f);forearms.get(i).zRot=(i==0?1:-1)*.10f;
   forearms.get(i).xRot=air?-.42f:-Math.max(0,swing)*.4f;
  }
  for(int i=0;i<antennae.size();i++){int side=i==0?-1:1;antennae.get(i).zRot=side*(.32f+.09f*(float)Math.sin(age*.21+i));antennae.get(i).xRot=.22f;antennaTips.get(i).xRot=.24f+.12f*(float)Math.sin(age*.26+i);mandibles.get(i).yRot=side*(.1f+.18f*attack+.04f*(float)Math.sin(age*.19));}
  float flap=air?(float)Math.sin(age*(hornet?1.7f:1.20f))*.72f:0;
  for(int i=0;i<wingRoots.size();i++){
   int side=wingSides.get(i);ModelRenderer wing=wingRoots.get(i);
   wing.zRot=side*(air?.18f+flap:.06f);
   wing.yRot=side*(air?.16f:hornet?1.22f:1.47f);
   wingTips.get(i).zRot=side*(air?.16f*(float)Math.sin(age*1.2-i*.2):.04f);
  }
  for(int i=0;i<elytra.size();i++){int side=i==0?-1:1;elytra.get(i).zRot=side*(air?.38f:0);elytra.get(i).yRot=side*(air?.55f:0);}
  abdomen.xRot=air?-.16f+(float)Math.sin(age*.18)*.09f:(float)Math.sin(age*.13)*.04f;
  for(int i=0;i<abdomenSegments.size();i++){ModelRenderer seg=abdomenSegments.get(i);seg.xRot=(float)Math.sin(age*.19-i*.6f)*(air?.09f:.035f);seg.yRot=(float)Math.cos(age*.15-i*.4f)*.035f;}
  root.render(m,buffer,light,OverlayTexture.NO_OVERLAY);
 }
}
