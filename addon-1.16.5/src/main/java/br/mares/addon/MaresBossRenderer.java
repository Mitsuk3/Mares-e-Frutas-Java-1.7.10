package br.mares.addon;
import java.util.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
@Mod.EventBusSubscriber(modid=Addon.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class MaresBossRenderer extends EntityRenderer<MaresBossEntity>{
 static final Map<MaresBosses.Kind,ImportedKaidoModel> MODELS=new EnumMap<>(MaresBosses.Kind.class);
 static final Set<MaresBosses.Kind> FAILED=EnumSet.noneOf(MaresBosses.Kind.class);
 static final Map<UUID,ImportedKaidoModel.Playback> POSES=new WeakHashMap<>();
 MaresBossRenderer(EntityRendererManager m){super(m);shadowRadius=.65f;}
 @SubscribeEvent public static void setup(FMLClientSetupEvent e){for(MaresBosses.Kind k:MaresBosses.Kind.values())RenderingRegistry.registerEntityRenderingHandler(MaresBosses.ALL.get(k).get(),MaresBossRenderer::new);}
 @Override public ResourceLocation getTextureLocation(MaresBossEntity e){return new ResourceLocation(Addon.ID,"textures/entity/boss_"+e.kind.id+".png");}
 @Override public void render(MaresBossEntity e,float yaw,float partial,MatrixStack m,IRenderTypeBuffer buffers,int light){
  if(!e.isInvisible()){
   ImportedKaidoModel model=MODELS.get(e.kind);
   if(model==null&&!FAILED.contains(e.kind))try{model=new ImportedKaidoModel("boss_"+e.kind.id,true);MODELS.put(e.kind,model);}catch(Exception ex){FAILED.add(e.kind);NativeBar.LOG.error("Boss asset invalid {}",e.kind.id,ex);}
   if(model!=null){
    m.pushPose();try{float body=e.yBodyRotO+(e.yBodyRot-e.yBodyRotO)*partial;m.mulPose(Vector3f.YP.rotationDegrees(180-body));m.scale(-1,1,1);
    float velocity=(float)Math.hypot(e.getX()-e.xo,e.getZ()-e.zo);
    int action=e.action(),left=e.left();
    String clip= !e.isAlive()?"defeated":action==1?"punch_right":action==2?"punch_left":action==3?"power_primary":action==4?"power_secondary":action==5?"hit":action==6?"intro":velocity>.17?"run":velocity>.025?"walk":"idle";
    float time=action>=3&&action<=4?(36-left+partial)/20f:action==1||action==2?(16-left+partial)/20f:action==5?(10-left+partial)/20f:action==6?(30-left+partial)/20f:(e.tickCount+partial)/20f;
    if(!e.isAlive())time=e.deathTime/20f;
    model.drawBoss(m,buffers,light,clip,time,e.tickCount+partial,POSES.computeIfAbsent(e.getUUID(),x->new ImportedKaidoModel.Playback()));
    }finally{m.popPose();}
   }
  }
  super.render(e,yaw,partial,m,buffers,light);
 }
}