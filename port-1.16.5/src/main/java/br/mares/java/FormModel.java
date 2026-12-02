package br.mares.java;
import java.util.*;
import net.minecraft.client.renderer.model.ModelRenderer;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.texture.OverlayTexture;

public final class FormModel {
    final Map<String,Part> parts=new LinkedHashMap<>();
    static class Part{
        final ModelRenderer model;final String kind,parent;final int side;
        Part(ModelRenderer m,String k,int s,String p){model=m;kind=k;side=s;parent=p;}
    }
    public FormModel(String id){FormDefinitions.build(this,id);}
    void part(String name,float x,float y,float z,String kind,int side,String parent){
        ModelRenderer model=new ModelRenderer(512,512,0,0);
        model.setPos(x,y,z);
        parts.put(name,new Part(model,kind,side,parent));
        if(parent!=null)parts.get(parent).model.addChild(model);
    }
    void cube(String part,int u,int v,float x,float y,float z,int w,int h,int d){parts.get(part).model.texOffs(u,v).addBox(x,y,z,w,h,d);}
    static float smooth(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
    void draw(MatrixStack mat,IVertexBuilder buffer,int light,float age,float speed,float yaw,float pitch,boolean air,boolean sprint,float action,String mode){
        float step=(float)Math.cos(age*(sprint?.95:.58))*speed;
        float idle=(float)Math.sin(age*.12);
        float windup=smooth(action*3), recovery=smooth((1-action)*4);
        float swing=windup*recovery;
        int tailIndex=0;
        for(Part p:parts.values()){
            ModelRenderer m=p.model;m.xRot=0;m.yRot=0;m.zRot=0;
            switch(p.kind){
                case "head":m.xRot=pitch*.0174533f*.65f;m.yRot=yaw*.0174533f*.65f;break;
                case "leg":m.xRot=air?.25f*p.side:step*1.08f*p.side;break;
                case "arm":m.xRot=air?-.6f:-step*.85f*p.side;m.zRot=p.side*(.06f+idle*.035f);
                    if(swing>0){m.xRot-=swing*(mode.contains("rapid")?(float)(.85+Math.sin(age*2)*.6):1.35f);m.yRot=p.side*swing*.25f;}break;
                case "wing":m.zRot=p.side*(.32f+(float)Math.sin(age*(air?.45:.19))*(air?.9f:.24f));m.yRot=p.side*(air?.14f:.45f);break;
                case "tail":case "coil":m.yRot=(float)Math.sin(age*.22-tailIndex*.43)*(air?.28f:.15f+speed*.22f);m.xRot=(float)Math.sin(age*.15-tailIndex*.34)*.12f;tailIndex++;break;
                case "body":m.xRot=(air?.15f:sprint?.18f:0)+idle*.025f;m.yRot=swing*.2f;break;
                default:break;
            }
        }
        for(Part p:parts.values())if(p.parent==null)p.model.render(mat,buffer,light,OverlayTexture.NO_OVERLAY);
    }
}
