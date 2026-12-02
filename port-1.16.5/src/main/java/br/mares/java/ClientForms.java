package br.mares.java;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import com.mojang.blaze3d.matrix.MatrixStack;

@Mod.EventBusSubscriber(modid=MaresPort.ID,value=Dist.CLIENT)
public final class ClientForms {
    static final Set<String> FORMS=new HashSet<>(Arrays.asList("gear_second","gear_third","gear_fourth","gear_fifth","gear_snake","neko_animal","neko_hybrid","inu_animal","inu_hybrid","ushi_animal","ushi_hybrid","ryu_animal","ryu_hybrid","tori_animal","tori_hybrid","hito_animal","hito_hybrid"));
    static final Map<String,FormModel> MODELS=new HashMap<>();
    static void accept(MaresPort.State s){
        if(Minecraft.getInstance().level==null)return;
        Entity e=Minecraft.getInstance().level.getEntity(s.entity);
        if(!(e instanceof PlayerEntity))return;
        net.minecraft.nbt.CompoundNBT d=MaresPort.data((PlayerEntity)e);
        if(!s.form.equals(d.getString("form")))d.putInt("formStart",e.tickCount);
        d.putString("form",s.form);d.putString("animation",s.animation);
        d.putInt("animEnd",e.tickCount+s.ticks);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void render(RenderPlayerEvent.Pre e){
        PlayerEntity p=e.getPlayer();
        net.minecraft.nbt.CompoundNBT d=MaresPort.data(p);
        String form=d.getString("form");
        if(!FORMS.contains(form)||p.isInvisible())return;
        FormModel model=MODELS.computeIfAbsent(form,FormModel::new);
        float partial=e.getPartialRenderTick(),age=p.tickCount+partial;
        float motion=(float)Math.min(1,Math.sqrt(Math.pow(p.getX()-p.xo,2)+Math.pow(p.getZ()-p.zo,2))*5);
        float blend=FormModel.smooth((age-d.getInt("formStart"))/10f);
        float action=Math.max(0,Math.min(1,(d.getInt("animEnd")-age)/24f));
        MatrixStack mat=e.getMatrixStack();mat.pushPose();
        try{
            float yaw=p.yBodyRotO+(p.yBodyRot-p.yBodyRotO)*partial;
            mat.mulPose(Vector3f.YP.rotationDegrees(180-yaw));
            mat.scale(-1,-1,1);
            mat.translate(0,-1.5,0);
            mat.scale(.75f+blend*.25f,.75f+blend*.25f,.75f+blend*.25f);
            ResourceLocation texture=new ResourceLocation(MaresPort.ID,"textures/forms/"+form+".png");
            model.draw(mat,e.getBuffers().getBuffer(RenderType.entityCutoutNoCull(texture)),e.getLight(),age,motion,p.yHeadRot-yaw,p.xRot,!p.isOnGround(),p.isSprinting(),action,d.getString("animation"));
        }finally{mat.popPose();}
        e.setCanceled(true);
    }
}
