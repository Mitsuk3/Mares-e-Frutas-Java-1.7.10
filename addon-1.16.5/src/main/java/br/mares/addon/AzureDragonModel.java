package br.mares.addon;
import java.util.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
final class AzureDragonModel{
 final ModelRenderer root,head,jaw;
 final List<ModelRenderer> chain=new ArrayList<>(),limbs=new ArrayList<>(),whiskers=new ArrayList<>(),manes=new ArrayList<>();
 final boolean hybrid;
 AzureDragonModel(String id){
  hybrid=id.endsWith("heavy");root=part(null,0,hybrid?-6:8,0);
  if(hybrid){
   box(root,0,0,-7,-6,-4,14,15,8);box(root,40,0,-5,9,-3,10,4,6);
   head=part(root,0,-6,0);
   for(int side:new int[]{-1,1}){
    ModelRenderer arm=part(root,side*7,-4,0);box(arm,0,48,side<0?-5:0,-1,-3,5,12,6);
    ModelRenderer fore=part(arm,side*2,10,0);box(fore,32,48,-2,0,-2,4,8,4);
    for(int c=0;c<3;c++)box(fore,112,36,-2+c*1.4f,7,-3,1,3,2);
    limbs.add(arm);
    ModelRenderer leg=part(root,side*3.3f,12,0);box(leg,0,74,-3,0,-3,6,11,6);box(leg,32,74,-3,10,-5,6,3,7);
    for(int c=0;c<3;c++)box(leg,112,36,-2+c*1.5f,12,-6,1,1,2);
    limbs.add(leg);
   }
   tail(root,0,8,4,6);
  }else{
   box(root,0,0,-6,-5,-9,12,10,18);
   box(root,0,30,-4,4,-8,8,2,16);
   head=part(root,0,-3,-9);
   for(int side:new int[]{-1,1})for(int row=0;row<2;row++){
    ModelRenderer leg=part(root,side*5,1,-5+row*11);box(leg,0,48,side<0?-5:0,0,-2,5,5,4);
    ModelRenderer foot=part(leg,side*4,4,0);box(foot,32,48,-2,0,-2,4,6,4);box(foot,0,74,-2,5,-5,4,2,7);
    for(int c=0;c<3;c++)box(foot,112,36,-1+c,6,-6,1,1,2);
    limbs.add(leg);
   }
   tail(root,0,0,9,12);
  }
  box(head,64,0,-5,-6,-6,10,9,8);box(head,64,20,-4,-2,-13,8,5,8);
  box(head,104,0,-6,-3,-7,2,3,3);box(head,104,0,4,-3,-7,2,3,3);
  box(head,104,12,-3,-3,-14,2,1,2);box(head,104,12,1,-3,-14,2,1,2);
  jaw=part(head,0,2,-5);box(jaw,64,40,-4,0,-8,8,2,9);
  for(int i=0;i<4;i++){box(jaw,112,36,-3, -1,-7+i*2,1,2,1);box(jaw,112,36,2,-1,-7+i*2,1,2,1);}
  for(int side:new int[]{-1,1}){
   ModelRenderer horn=part(head,side*3,-5,-1);horn.zRot=side*.38f;
   box(horn,112,0,-1,-8,-1,2,8,3);box(horn,112,0,-1,-11,0,2,3,4);
   ModelRenderer whisker=part(head,side*4,0,-10);box(whisker,112,54,side<0?-10:0,-.5f,-.5f,10,1,1);
   ModelRenderer tip=part(whisker,side*9,0,0);box(tip,112,54,side<0?-6:0,-.5f,-.5f,6,1,1);tip.yRot=side*.45f;whiskers.add(whisker);
   for(int k=0;k<5;k++){ModelRenderer hair=part(head,side*(3+k%2),-5+k,-1+k);box(hair,96,64,side<0?-4:0,-3,-1,4,6,3);hair.zRot=side*.4f;manes.add(hair);}
  }
  for(int k=0;k<5;k++)box(head,96,64,-2,-9+k*.4f,-4+k*1.5f,4,4,3);
 }
 void tail(ModelRenderer parent,float x,float y,float z,int count){
  for(int i=0;i<count;i++){
   float width=Math.max(3,10-i*.6f);int wi=(int)width;int len=hybrid?5:8;
   ModelRenderer seg=part(parent,i==0?x:0,i==0?y:0,i==0?z:len);
   box(seg,0,96,-wi/2f,-wi/2f,0,wi,wi,len+1);
   box(seg,44,96,-wi/3f,wi/2f-1,0,Math.max(2,wi*2/3),2,len);
   box(seg,96,64,-1,-wi/2f-3,2,2,3,4);
   chain.add(seg);parent=seg;
  }
  box(parent,96,64,-4,-3,hybrid?4:7,8,4,5);box(parent,96,64,-2,-4,hybrid?8:11,4,5,4);
 }
 ModelRenderer part(ModelRenderer parent,float x,float y,float z){ModelRenderer p=new ModelRenderer(256,256,0,0);p.setPos(x,y,z);if(parent!=null)parent.addChild(p);return p;}
 void box(ModelRenderer p,int u,int v,float x,float y,float z,int w,int h,int d){p.texOffs(u,v).addBox(x,y,z,w,h,d);}
 void draw(MatrixStack m,IVertexBuilder b,int light,float age,float move,float yaw,float pitch,boolean air,String action,float attack){
  boolean speaking="breath".equals(action)||"roar".equals(action);
  float speed=air?.28f:.13f+move*.2f;
  root.xRot=(air?-.12f:0)+(float)Math.sin(age*.12)*.035f;
  root.y= (hybrid?-6:8)+(float)Math.sin(age*.15)*(air?1.8f:.3f);
  head.yRot=Math.max(-.65f,Math.min(.65f,yaw*.012f));head.xRot=pitch*.009f+(speaking?-.12f:0);
  jaw.xRot=speaking?.65f+.1f*(float)Math.sin(age*.8):.06f+.035f*(float)Math.sin(age*.18)+attack*.3f;
  for(int i=0;i<chain.size();i++){ModelRenderer seg=chain.get(i);seg.yRot=(float)Math.sin(age*speed-i*.55f)*(air?.22f:.08f+move*.09f);seg.xRot=(float)Math.cos(age*speed-i*.50f)*(air?.18f:.05f);seg.zRot=air?(float)Math.sin(age*.15-i*.3)*.08f:0;}
  for(int i=0;i<limbs.size();i++){ModelRenderer limb=limbs.get(i);float swing=(float)Math.cos(age*(.45f+move*.32f)+i*Math.PI/2)*move;limb.xRot=air?(hybrid?.18f:.32f):swing*.8f;limb.zRot=air?(i<2?-.3f:.3f):0;if(hybrid&&i==0)limb.xRot-=attack*1.2f;}
  for(int i=0;i<whiskers.size();i++)whiskers.get(i).yRot=(i==0?-1:1)*(.2f+.12f*(float)Math.sin(age*.23));
  for(int i=0;i<manes.size();i++)manes.get(i).xRot=(float)Math.sin(age*.25+i*.4)*.12f;
  root.render(m,b,light,OverlayTexture.NO_OVERLAY);
 }
}
