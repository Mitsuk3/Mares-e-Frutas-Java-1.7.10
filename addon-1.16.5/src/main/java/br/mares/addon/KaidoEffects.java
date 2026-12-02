package br.mares.addon;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;
final class KaidoEffects{
 static final ResourceLocation TEX=new ResourceLocation(Addon.ID,"textures/effects/kaido_fx.png");
 static final ModelRenderer BAR=piece(),CORE=piece();
 static ModelRenderer piece(){ModelRenderer m=new ModelRenderer(32,32,0,0);m.addBox(-4,-4,-4,8,8,8);return m;}
 static void bar(MatrixStack m,IVertexBuilder b,double x,double y,double z,float sx,float sy,float sz,float yaw,float roll,float r,float g,float blue){
  m.pushPose();m.translate(x,y,z);m.mulPose(Vector3f.YP.rotationDegrees(yaw));m.mulPose(Vector3f.ZP.rotationDegrees(roll));m.scale(sx*2,sy*2,sz*2);BAR.render(m,b,15728880,OverlayTexture.NO_OVERLAY,r,g,blue,1);m.popPose();
 }
 static void ring(MatrixStack m,IVertexBuilder b,double x,double y,double z,float radius,float phase,float r,float g,float blue,int n){
  for(int i=0;i<n;i++){double a=phase+i*Math.PI*2/n;bar(m,b,x+Math.cos(a)*radius,y,z+Math.sin(a)*radius,.16f,.16f,Math.max(.22f,radius*6.4f/n),(float)Math.toDegrees(-a),0,r,g,blue);}
 }
 static float[] point(ImportedKaidoModel model,ImportedKaidoModel.Mat[] mats,String bone,float floor){
  ImportedKaidoModel.Bone b=model.named.get(bone);if(b==null)return new float[]{0,1,0};float[] p=mats[b.index].point(0,0,0);return new float[]{p[0]/16,(p[1]-floor)/16,p[2]/16};
 }
 static void draw(MatrixStack m,IRenderTypeBuffer buffers,ImportedKaidoModel model,ImportedKaidoModel.Mat[] mats,float floor,String action,float t){
  IVertexBuilder out=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
  float phase=t*8;
  if(action.equals("tatsumaki")){
   for(int level=0;level<6;level++)ring(m,out,0,.5+level*.78,0,1.7f+level*.4f,phase+level*.55f,.68f,.90f,1,10);
  }else if(action.equals("kaen_daiko")){
   int count=0;for(ImportedKaidoModel.Bone b:model.bones)if(b.name.equals("head")||b.name.equals("body_center")||b.name.matches("body_[0-9]+")){if(count++%3!=0)continue;float[] p=point(model,mats,b.name,floor);for(int k=0;k<4;k++){double a=phase+k*Math.PI/2;bar(m,out,p[0]+Math.cos(a)*1.15,p[1]+.45+Math.sin(a)*.55,p[2]+Math.sin(a)*.9,.36f,.95f,.40f,phase*20+k*90,k*17,1,.35f,.04f);}}
  }else if(action.equals("kaifu")){
   float[] p=point(model,mats,"jaw",floor);for(int k=0;k<4;k++){float travel=(t*7+k*2)%8;for(int i=0;i<6;i++){double a=(i-2.5)*.26;bar(m,out,p[0]+Math.sin(a)*1.6,p[1]+Math.cos(a)*.5,p[2]-travel,.10f,.24f,.48f,0,(float)Math.toDegrees(a),.55f,.95f,.8f);}}
  }else if(action.equals("conqueror_roar")){
   float[] p=point(model,mats,"head",floor);for(int i=0;i<3;i++){float radius=.5f+(t*5+i*2)%6;ring(m,out,p[0],p[1]-.7+i*.35,p[2],radius,phase,.55f,.16f,1,12);}
  }else if(model.hybrid&&!action.equals("boro_breath")){
   float[] p=point(model,mats,"hand_right",floor);for(int i=0;i<8;i++){double a=phase+i*Math.PI/4;float length=.55f+.2f*(float)Math.sin(phase+i);bar(m,out,p[0]+Math.cos(a)*.55,p[1]+Math.sin(a*2)*.45,p[2]+Math.sin(a)*.55,.10f,length,.10f,phase*40+i*45,(i%2==0?45:-45),.69f,.13f,1);}
  }
 }
}