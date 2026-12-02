package br.mares.java;

import net.minecraft.item.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.potion.*;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.network.*;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import net.minecraftforge.registries.*;
import net.minecraftforge.api.distmarker.Dist;
import java.util.function.Supplier;

@Mod(MaresPort.ID)
public class MaresPort {
    public static final String ID="maresjava", KEY="maresjava";
    static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,ID);
    static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(new ResourceLocation(ID,"state"),()->"1","1"::equals,"1"::equals);
    public MaresPort(){
        for(String fruit:Catalog.FRUITS.keySet()) ITEMS.register("fruit_"+fruit,()->new PowerItem(fruit,true));
        for(String skill:Catalog.SKILLS.keySet()) ITEMS.register(skill,()->new PowerItem(skill,false));
        ITEMS.register("return_to_normal",()->new PowerItem("",false));
        ITEMS.register("training_token",()->new Item(new Item.Properties().tab(ItemGroup.TAB_MISC)));
        ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
        NET.registerMessage(0,State.class,State::encode,State::decode,State::handle);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new CreatureCompat());
    }
    static CompoundNBT data(PlayerEntity p){
        CompoundNBT root=p.getPersistentData();
        if(!root.contains(KEY))root.put(KEY,new CompoundNBT());
        return root.getCompound(KEY);
    }
    static void tell(PlayerEntity p,String s){p.displayClientMessage(new StringTextComponent(s),true);}
    static void sync(ServerPlayerEntity p){
        CompoundNBT d=data(p);
        NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new State(p.getId(),d.getString("form"),d.getString("animation"),d.getInt("animTicks")));
    }
    @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayerEntity))return;
        ServerPlayerEntity p=(ServerPlayerEntity)e.player;
        CompoundNBT d=data(p);
        if(d.getInt("animTicks")>0)d.putInt("animTicks",d.getInt("animTicks")-1);
        if(p.tickCount%20==0 && (!d.getString("form").isEmpty()||d.getInt("animTicks")>0))sync(p);
    }
    @SubscribeEvent public void clone(PlayerEvent.Clone e){e.getPlayer().getPersistentData().put(KEY,data(e.getOriginal()).copy());}
    @SubscribeEvent public void login(PlayerEvent.PlayerLoggedInEvent e){if(e.getPlayer() instanceof ServerPlayerEntity)sync((ServerPlayerEntity)e.getPlayer());}
    @SubscribeEvent public void commands(RegisterCommandsEvent e){
        e.getDispatcher().register(net.minecraft.command.Commands.literal("marescompat").executes(c->{
            boolean found=ModList.get().isLoaded("mineminenomi");
            long count=ForgeRegistries.ITEMS.getKeys().stream().filter(k->k.getNamespace().equals("mineminenomi")).count();
            c.getSource().sendSuccess(new StringTextComponent(found?"Mine Mine no Mi instalado; itens registrados: "+count+"; aliases: "+NativeBridge.ALIASES.size():"Mine Mine no Mi opcional nao instalado."),false);
            return 1;
        }));
    }
    static class PowerItem extends Item{
        final String key;final boolean fruit;
        PowerItem(String k,boolean f){super(new Item.Properties().stacksTo(f?16:1).tab(f?ItemGroup.TAB_FOOD:ItemGroup.TAB_COMBAT));key=k;fruit=f;}
        @Override public ActionResult<ItemStack> use(World w,PlayerEntity p,Hand h){
            ItemStack stack=p.getItemInHand(h);
            if(w.isClientSide)return ActionResult.success(stack);
            if(!(p instanceof ServerPlayerEntity))return ActionResult.fail(stack);
            ServerPlayerEntity sp=(ServerPlayerEntity)p;
            CompoundNBT d=data(p);
            if(fruit){
                if(!d.getString("fruit").isEmpty()){tell(p,"Voce ja possui uma fruta.");return ActionResult.fail(stack);}
                Item nativeFruit="ito".equals(key)?null:NativeBridge.fruit(key);
                if(nativeFruit!=null){
                    ItemStack replacement=new ItemStack(nativeFruit);
                    if(stack.getCount()==1){
                        tell(p,"Fruta convertida. Use a fruta nativa para obter seus poderes.");
                        return ActionResult.success(replacement);
                    }
                    stack.shrink(1);
                    if(!p.inventory.add(replacement))p.drop(replacement,false);
                    tell(p,"Fruta convertida. Consuma a fruta nativa.");
                    return ActionResult.success(stack);
                }
                d.putString("fruit",key);d.putInt("level",1);d.putInt("xp",0);
                if(!p.abilities.instabuild)stack.shrink(1);
                tell(p,Catalog.FRUITS.get(key).name);
                return ActionResult.success(stack);
            }
            if(key.isEmpty()){d.putString("form","");d.putString("animation","");d.putInt("animTicks",0);sync(sp);return ActionResult.success(stack);}
            if("ito_parasite".equals(key))return CreatureCompat.air(sp)?ActionResult.success(stack):ActionResult.fail(stack);
            int nativeResult="ito".equals(d.getString("fruit"))&&key.startsWith("ito_")?0:NativeBridge.activate(sp,key);
            if(nativeResult!=0){
                if(nativeResult<0)return ActionResult.fail(stack);
                d.putString("form","");d.putString("animation","");d.putInt("animTicks",0);sync(sp);
                return ActionResult.success(stack);
            }
            Catalog.Skill s=Catalog.SKILLS.get(key);
            if(Catalog.FRUITS.containsKey(s.fruit)&&!s.fruit.equals(d.getString("fruit"))&&!p.abilities.instabuild){tell(p,"Fruta necessaria: "+s.fruit);return ActionResult.fail(stack);}
            if(s.level>Math.max(1,d.getInt("level"))&&!p.abilities.instabuild){tell(p,"Nivel necessario: "+s.level);return ActionResult.fail(stack);}
            if(p.getCooldowns().isOnCooldown(this))return ActionResult.fail(stack);
            if(!cast(sp,s,d))return ActionResult.fail(stack);
            p.getCooldowns().addCooldown(this,Math.max(10,s.cd));
            d.putInt("xp",d.getInt("xp")+1);
            if(d.getInt("xp")>=Math.max(8,d.getInt("level")*5)){d.putInt("xp",0);d.putInt("level",Math.max(1,d.getInt("level"))+1);}
            d.putString("animation",s.mode);d.putInt("animTicks",24);sync(sp);
            tell(p,s.label);
            return ActionResult.success(stack);
        }
    }
    static boolean cast(ServerPlayerEntity p,Catalog.Skill s,CompoundNBT d){
        String m=s.mode;
        ServerWorld world=(ServerWorld)p.level;
        Vector3d look=p.getLookAngle();
        if(m.equals("transform")){
            String form=s.id.startsWith("gomu_")?s.id.substring(5):s.id;
            if(form.endsWith("_normal"))form="";
            d.putString("form",form.equals(d.getString("form"))?"":form);
            p.addEffect(new EffectInstance(Effects.DAMAGE_BOOST,200,1));
        }else if(m.contains("dash")||m.equals("portal")){
            p.setDeltaMovement(look.scale(1.15).add(0,.15,0));p.hurtMarked=true;
        }else if(m.equals("guard")||m.equals("shield")){
            p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,100,1));
        }else if(m.equals("speed")){
            p.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED,160,1));
        }else if(m.equals("vanish")){
            p.addEffect(new EffectInstance(Effects.INVISIBILITY,100));
        }else if(m.equals("float")){
            p.addEffect(new EffectInstance(Effects.SLOW_FALLING,160));
        }else if(m.equals("heal")){
            p.heal(6);
        }else if(m.equals("strength")){
            p.addEffect(new EffectInstance(Effects.DAMAGE_BOOST,120,1));
        }else if(m.equals("room")){
            d.putLong("roomUntil",world.getGameTime()+200);
        }else if(m.equals("swap")||m.equals("lift")){
            tell(p,"Habilidade especial ainda nao portada.");return false;
        }else{
            double range=Math.max(2,Math.min(32,s.range));
            for(LivingEntity target:world.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),x->x!=p&&x.isAlive())){
                Vector3d delta=target.position().subtract(p.position());
                if(delta.length()>range || ((m.contains("ray")||m.contains("rapid"))&&delta.normalize().dot(look)<.82))continue;
                target.hurt(DamageSource.playerAttack(p),Math.max(1,s.damage));
                if(m.contains("fire"))target.setSecondsOnFire(4);
                if(m.contains("freeze")||m.contains("bind"))target.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN,80,2));
                if(m.contains("toxin"))target.addEffect(new EffectInstance(Effects.POISON,80));
                if(m.contains("blind"))target.addEffect(new EffectInstance(Effects.BLINDNESS,60));
                if(m.contains("weak"))target.addEffect(new EffectInstance(Effects.WEAKNESS,80));
                if(m.contains("push")||m.contains("quake")||m.contains("pull")){
                    target.setDeltaMovement(delta.normalize().scale(m.contains("pull")?-.7:.7).add(0,.15,0));
                    target.hurtMarked=true;
                }
            }
        }
        for(int i=0;i<12;i++){
            double angle=i*Math.PI/6;
            world.sendParticles(m.contains("fire")?ParticleTypes.FLAME:m.contains("freeze")?ParticleTypes.POOF:ParticleTypes.CLOUD,
            p.getX()+Math.cos(angle)*1.4,p.getY()+.8,p.getZ()+Math.sin(angle)*1.4,2,.08,.1,.08,.015);
        }
        return true;
    }
    static class State{
        final int entity,ticks;final String form,animation;
        State(int i,String f,String a,int t){entity=i;form=f;animation=a;ticks=t;}
        static void encode(State m,PacketBuffer b){b.writeInt(m.entity);b.writeUtf(m.form);b.writeUtf(m.animation);b.writeInt(m.ticks);}
        static State decode(PacketBuffer b){return new State(b.readInt(),b.readUtf(128),b.readUtf(128),b.readInt());}
        static void handle(State m,Supplier<NetworkEvent.Context> s){
            NetworkEvent.Context c=s.get();
            if(c.getDirection().getReceptionSide().isClient())c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->ClientForms.accept(m)));
            c.setPacketHandled(true);
        }
    }
}
