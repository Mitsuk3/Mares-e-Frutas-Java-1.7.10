package br.mares.addon;
import java.util.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
/** Original cuboid rig. UV material cells are 64x64 logical texels in a 256 atlas. */
final class AzureDragonModel {
 static final int SCALE=0,BELLY=1,MANE=2,HORN=3,FIN=4,CLAW=5,CLOTH=6,EYE=7,PUPIL=8,SNOUT=9,GOLD=10,MOUTH=11,TEAL=12,LIGHT=13;
 final ModelRenderer root,head,jaw;
 final List<ModelRenderer> chain=new ArrayList<>(),neck=new ArrayList<>(),limbs=new ArrayList<>(),knees=new ArrayList<>(),whiskers=new ArrayList<>(),manes=new ArrayList<>(),fins=new ArrayList<>();
 final List<Integer> limbSide=new ArrayList<>(),limbKind=new ArrayList<>();
 final boolean hybrid,slim;
 AzureDragonModel(String id){
  hybrid=id.endsWith("heavy");slim=id.contains("alex");
  root=part(null,0,hybrid?-2:11,0);
  if(hybrid){
   box(root,SCALE,slim?-6:-7,-7,-4,slim?12:14,14,8);
   box(root,TEAL,-6,6,-3,12,5,6);
   box(root,CLOTH,-6,10,-4,12,5,8);
   for(int k=0;k<4;k++)box(root,BELLY,-4,-6+k*3,-4.5f,8,3,2);
   box(root,GOLD,-6,9,-4.5f,12,2,2);box(root,GOLD,-2,9,-6,4,4,2);
   for(int side:new int[]{-1,1}){
    ModelRenderer shoulder=part(root,side*(slim?6:7),-5,0);
    int aw=slim?5:7;box(shoulder,SCALE,side<0?-aw:0,-1,-3.5f,aw,8,7);box(shoulder,TEAL,side<0?-aw:1,-2,-3,aw-1,3,6);
    box(shoulder,FIN,side<0?-6:1,-3,-1,5,3,5);
    ModelRenderer fore=part(shoulder,side*aw/2f,7,0);
    int fw=slim?5:6;box(fore,TEAL,-fw/2f,0,-3,fw,8,6);box(fore,GOLD,-fw/2f,5,-3.4f,fw,2,7);
    box(fore,SCALE,-fw/2f,8,-3,fw,3,6);
    for(int c=0;c<4;c++)box(fore,CLAW,-fw/2f+.4f+c*(fw-1)/4f,10,-3,1,3,2);
    addLimb(shoulder,fore,side,0);
    ModelRenderer leg=part(root,side*3.3f,13,0);
    box(leg,CLOTH,-3,0,-3,6,6,6);
    ModelRenderer shin=part(leg,0,5,0);box(shin,SCALE,-2.5f,0,-2.5f,5,6,5);
    box(shin,BELLY,-2,1,-3,4,4,1);
    box(shin,TEAL,-3,5,-5,6,3,7);
    for(int c=0;c<3;c++)box(shin,CLAW,-2+c*1.5f,6,-6,1,2,2);
    addLimb(leg,shin,side,1);
    ModelRenderer sash=part(root,side*5,11,-3);box(sash,CLOTH,side<0?-4:0,0,-1,4,8,1);box(sash,GOLD,side<0?-4:0,7,-1.2f,4,1,1);
    sash.zRot=side*.14f;
   }
   head=part(root,0,-8,0);
   tail(root,0,10,4,8);
  }else{
   box(root,SCALE,-6,-5,-7,12,10,15);box(root,BELLY,-4,4,-7,8,2,15);
   for(int i=0;i<3;i++)spine(root,-5+i*5,5,2);
   ModelRenderer prev=root;
   for(int i=0;i<3;i++){
    ModelRenderer n=part(prev,0,i==0?-1:0,i==0?-7:-5);
    int w=11-i;
    box(n,SCALE,-w/2f,-w/2f,-6,w,w,7);box(n,BELLY,-w/3f,w/2f-1,-6,Math.max(3,w*2/3),2,6);
    spine(n,-3,w/2,1);
    neck.add(n);prev=n;
   }
   head=part(prev,0,-1,-6);
   tail(root,0,0,7,26);
   for(int side:new int[]{-1,1})for(int row=0;row<2;row++){
    ModelRenderer parent=row==0?root:chain.get(3);
    ModelRenderer leg=part(parent,side*(row==0?5:4),1,row==0?-3:2);
    box(leg,SCALE,side<0?-5:0,0,-2,5,5,4);
    ModelRenderer foot=part(leg,side*4,4,0);box(foot,TEAL,-2,0,-2,4,6,4);box(foot,SCALE,-2,5,-5,4,2,7);
    for(int c=0;c<3;c++)box(foot,CLAW,-1+c,6,-6,1,1,2);
    addLimb(leg,foot,side,row+2);
   }
  }
  // Broad, stepped face and articulated lower jaw.
  box(head,hybrid?14:SCALE,-5,-6,-5,10,9,8);
  if(!hybrid){box(head,SNOUT,-4.5f,-2,-12,9,5,8);box(head,SNOUT,-3.5f,-1,-14,7,3,3);}else{box(head,14,-1,-2,-6,2,3,2);box(head,SCALE,-5,-1,-4.5f,2,3,2);box(head,SCALE,3,-1,-4.5f,2,3,2);box(head,MANE,-5,-7,-5,10,3,8);box(head,MANE,-4,1,-5,8,2,2);for(int side:new int[]{-1,1}){box(head,EYE,side<0?-3.6f:1.5f,-3.5f,-5.2f,2,1,1);box(head,MANE,side<0?-4:1,-4.5f,-5.3f,3,1,1);box(head,MANE,side<0?-5:3,0,-5,2,7,2);}}
  box(head,MANE,-4,-7,-2,8,2,5);box(head,LIGHT,-3,-8,-1,6,2,3);
  jaw=part(head,0,2,-5);if(!hybrid){box(jaw,BELLY,-4,0,-8,8,2,9);box(jaw,MOUTH,-3.5f,-.5f,-7,7,1,6);}else{box(jaw,14,-3,0,-1,6,2,2);box(jaw,MANE,-2,1,-1,4,3,2);box(jaw,CLAW,-2,-.3f,-2,1,1,1);box(jaw,CLAW,1,-.3f,-2,1,1,1);}
  for(int side:new int[]{-1,1}){
   if(!hybrid){box(head,MANE,side<0?-5.3f:3.3f,-4.8f,-7,2,2,4);
   box(head,EYE,side<0?-5.5f:4.5f,-3.9f,-8,1,2,4);
   box(head,PUPIL,side<0?-5.65f:5.35f,-3.7f,-7,1,2,1);
   box(head,MANE,side<0?-3.5f:1.5f,-2.1f,-14.3f,2,1,1);
   for(int i=0;i<4;i++){
    box(jaw,CLAW,side<0?-3.7f:2.7f,-1.4f,-7+i*2,1,2,1);
    box(head,CLAW,side<0?-4:3,2,-11+i*2,1,i==0?3:2,1);
   }}
   ModelRenderer horn=part(head,side*3.2f,-5,0);horn.zRot=side*.36f;horn.xRot=-.12f;
   box(horn,HORN,-1.4f,-7,-1.5f,3,7,3);
   ModelRenderer hornTip=part(horn,0,-6,0);hornTip.zRot=side*.20f;
   box(hornTip,HORN,-1,-6,-1,2,6,2);
   ModelRenderer branch=part(horn,0,-5,0);branch.zRot=side*.80f;box(branch,HORN,-1,-5,-1,2,5,2);
   ModelRenderer branch2=part(hornTip,0,-3,0);branch2.xRot=.60f;box(branch2,HORN,-.5f,-4,-.5f,1,4,1);
   ModelRenderer whisker=part(head,side*4,0,hybrid?-5:-11);int a=hybrid?3:8;box(whisker,LIGHT,side<0?-a:0,-.5f,-.5f,a,1,1);
   ModelRenderer mid=part(whisker,side*a,0,0);mid.yRot=side*.58f;int w2=hybrid?2:7;box(mid,LIGHT,side<0?-w2:0,-.5f,-.5f,w2,1,1);
   ModelRenderer tip=part(mid,side*w2,0,0);tip.zRot=side*.40f;int w3=hybrid?2:5;box(tip,LIGHT,side<0?-w3:0,-.5f,-.5f,w3,1,1);whiskers.add(whisker);
   for(int k=0;k<6;k++){
    ModelRenderer hair=part(head,side*(4+k%2),-6+k,-1+k);
    box(hair,k%2==0?MANE:FIN,side<0?-4:0,-2,-1,4,5,4);
    hair.zRot=side*.43f;manes.add(hair);
   }
  }
  for(int k=0;k<5;k++)box(head,k%2==0?MANE:FIN,-2,-9+k*.55f,-3+k*1.5f,4,4,3);
 }
 void addLimb(ModelRenderer a,ModelRenderer b,int side,int kind){limbs.add(a);knees.add(b);limbSide.add(side);limbKind.add(kind);}
 void spine(ModelRenderer parent,int z,int height,int level){
  ModelRenderer fin=part(parent,0,-height,z);box(fin,FIN,-1.5f,-4,0,3,4,4);box(fin,LIGHT,-.5f,-5,1,1,2,2);
  fin.xRot=-.20f;fins.add(fin);
  if(level>1)for(int side:new int[]{-1,1})box(parent,TEAL,side<0?-5:3,-height+1,z,2,2,4);
 }
 void tail(ModelRenderer parent,float x,float y,float z,int count){
  int len=hybrid?5:7;
  for(int i=0;i<count;i++){
   int w=Math.max(3,(int)((hybrid?8:12)-(hybrid?.65f:.35f)*i));
   ModelRenderer seg=part(parent,i==0?x:0,i==0?y:0,i==0?z:len);
   box(seg,SCALE,-w/2f,-w/2f,0,w,w,len+1);
   box(seg,BELLY,-w/3f,w/2f-1,0,Math.max(2,w*2/3),2,len);
   spine(seg,1,w/2,i<6?2:1);
   chain.add(seg);parent=seg;
  }
  for(int i=0;i<5;i++)box(parent,i%2==0?FIN:LIGHT,-3+i,-4+i%3,len-1+i,6-i,3,4);
 }
 ModelRenderer part(ModelRenderer parent,float x,float y,float z){ModelRenderer p=new ModelRenderer(256,256,0,0);p.setPos(x,y,z);if(parent!=null)parent.addChild(p);return p;}
 void box(ModelRenderer p,int material,float x,float y,float z,int w,int h,int d){p.texOffs((material%4)*64,(material/4)*64).addBox(x,y,z,w,h,d);}
 void draw(MatrixStack m,IVertexBuilder b,int light,float age,float gait,float move,float yaw,float pitch,boolean air,String action,float attack,float coil){
  boolean speaking="breath".equals(action)||"roar".equals(action),dash="dash".equals(action);
  coil=hybrid?0:Math.max(0,Math.min(1,coil));
  float phaseBase=air?age*.22f:gait*.65f;
  root.xRot=hybrid?(air?-.10f:0):(air?-.10f:0)+(float)Math.sin(age*.12)*.025f;
  root.y=(hybrid?-2:11+coil*6)+(float)Math.sin(age*.15)*(air?1.6f:.25f);
  root.zRot=air?(float)Math.sin(age*.12)*.06f:0;
  for(int i=0;i<neck.size();i++){
   ModelRenderer n=neck.get(i);n.xRot=-(i==0?.44f:i==1?.34f:.15f)+(float)Math.sin(age*.12+i*.6f)*.04f+(dash?.10f:0);
   n.yRot=(float)Math.sin(age*.10-i*.45f)*.06f;
  }
  head.yRot=Math.max(-.65f,Math.min(.65f,yaw*.012f));head.xRot=(hybrid?0:.55f)+pitch*.009f+(speaking?-.14f:0);
  jaw.xRot=speaking?.56f+.12f*(float)Math.sin(age*.8):.035f+.025f*(float)Math.sin(age*.18)+attack*.28f;
  for(int i=0;i<chain.size();i++){
   ModelRenderer seg=chain.get(i);float phase=phaseBase-i*.49f;
   float traveling=(float)Math.sin(phase)*(air?.23f:.04f+move*.19f)+(hybrid?.045f:0);
   // Inward spiral: increasing curvature as the tapered body approaches the center.
   float resting=.27f+i*.016f;seg.yRot=traveling*(1-coil)+resting*coil;
   float wave=(float)Math.cos(phase)*(air?.15f:.018f+move*.025f)+(hybrid&&i==0?.28f:0);
   seg.xRot=wave*(1-coil)+coil*.015f;
   seg.zRot=air?(float)Math.sin(age*.15-i*.3)*.05f:0;
  }
  for(int i=0;i<limbs.size();i++){
   ModelRenderer limb=limbs.get(i),knee=knees.get(i);int side=limbSide.get(i),kind=limbKind.get(i);
   float swing=(float)Math.cos(gait+(side==1?Math.PI:0)+(kind==0||kind==3?Math.PI:0))*move;
   limb.xRot=air?(hybrid?-.12f:.22f):swing*(hybrid?.65f:.40f);
   limb.zRot=hybrid&&kind==0?-side*(air?.43f:.23f+.04f*move):air?side*.18f:0;
   knee.xRot=air?(kind==0?-.25f:.36f):kind==0?-.10f-Math.max(0,swing)*.20f:Math.max(0,-swing)*.58f;
   knee.zRot=hybrid&&kind==0?-side*.12f:0;
   if(!hybrid){limb.xRot=limb.xRot*(1-coil)-.42f*coil;limb.zRot=limb.zRot*(1-coil)-side*.44f*coil;knee.xRot=knee.xRot*(1-coil)+.86f*coil;knee.zRot=side*.72f*coil;}
   if(hybrid&&kind==0&&side==-1)limb.xRot-=attack*1.1f;
  }
  for(int i=0;i<whiskers.size();i++)whiskers.get(i).yRot=(i==0?-1:1)*(.18f+.12f*(float)Math.sin(age*.21));
  for(int i=0;i<manes.size();i++)manes.get(i).xRot=(float)Math.sin(age*.24+i*.4)*.10f;
  for(int i=0;i<fins.size();i++)fins.get(i).xRot=-.20f+(float)Math.sin(age*.18-i*.3)*.08f;
  root.render(m,b,light,OverlayTexture.NO_OVERLAY);
 }
}
