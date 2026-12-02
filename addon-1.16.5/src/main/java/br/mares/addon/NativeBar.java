package br.mares.addon;
import java.util.*;
import java.lang.reflect.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;
import xyz.pixelatedw.mineminenomi.api.abilities.Ability;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCategory;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
import xyz.pixelatedw.mineminenomi.api.abilities.IAbility;
import xyz.pixelatedw.mineminenomi.wypi.WyRegistry;

public final class NativeBar extends Ability {
    public static final AbilityCore<NativeBar> INSTANCE=new AbilityCore.Builder<NativeBar>("Mares Animal Threads",AbilityCategory.DEVIL_FRUITS,NativeBar::new)
        .addDescriptionLine("Command animals with the Ito Ito no Mi.").build();
    private static final org.apache.logging.log4j.Logger LOG=org.apache.logging.log4j.LogManager.getLogger("MaresNativeBar");
    public NativeBar(AbilityCore<?> core){super(core);addUseEvent(this::activate);}
    private void activate(LivingEntity entity,IAbility ability){
        if(entity instanceof ServerPlayerEntity&&CreatureCompat.useFromBar((ServerPlayerEntity)entity))this.cooldownComponent.startCooldown(entity,10);
    }
    static void register(){WyRegistry.registerAbility(INSTANCE);}
    static void setup(FMLCommonSetupEvent e){e.enqueueWork(NativeBar::attach);}
    // Use the base mod's public fruit-extension API; never create or consume a second fruit.
    static void attach(){
        Item ito=ForgeRegistries.ITEMS.getValue(new ResourceLocation("mineminenomi","ito_ito_no_mi"));
        if(ito==null){LOG.error("Ito fruit registry entry missing");return;}
        try{
            Object abilities=ito.getClass().getMethod("getAbilities").invoke(ito);
            if(abilities==null||!abilities.getClass().isArray()){
                LOG.error("Unexpected getAbilities return type; native extension not attached");return;
            }
            int n=Array.getLength(abilities);
            for(int i=0;i<n;i++)if(INSTANCE.equals(Array.get(abilities,i)))return;
            Class<?> component=abilities.getClass().getComponentType();
            if(!component.isInstance(INSTANCE)){LOG.error("Unsupported native ability array");return;}
            Object next=Array.newInstance(component,n+1);System.arraycopy(abilities,0,next,0,n);Array.set(next,n,INSTANCE);
            Method setter=ito.getClass().getMethod("setAbilities",abilities.getClass());
            setter.invoke(ito,next);
            Object verify=ito.getClass().getMethod("getAbilities").invoke(ito);
            boolean found=false;for(int i=0;i<Array.getLength(verify);i++)if(INSTANCE.equals(Array.get(verify,i)))found=true;
            LOG.info("Native Ito ability attached: "+found);
        }catch(ReflectiveOperationException|RuntimeException ex){LOG.error("Native fruit extension unavailable; no separate ability item will be enabled",ex);}
    }
}
