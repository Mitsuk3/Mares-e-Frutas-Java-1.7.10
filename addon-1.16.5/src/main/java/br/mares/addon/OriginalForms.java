package br.mares.addon;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.*;
import net.minecraft.potion.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.*;
import net.minecraftforge.fml.network.*;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import net.minecraftforge.registries.*;
public final class OriginalForms {
 static final String KEY="mares_original_form";
 static final Set<String> VALID=new HashSet<>(Arrays.asList("beetle_walk","beetle_heavy","hornet_walk","hornet_heavy"));
 static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,Addon.ID);
 static final Map<String,RegistryObject<SoundEvent>> FX=new HashMap<>();
 static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(new ResourceLocation(Addon.ID,"original_forms"),()->"1","1"::equals,"1"::equals);
 static void register(IEventBus bus){
  for(String id:new String[]{"transform","release","wings","shell","ability"})FX.put(id,SOUNDS.register(id,()->new SoundEvent(new ResourceLocation(Addon.ID,id))));
  SOUNDS.register(bus);
  NET.registerMessage(0,State.class,State::encode,State::decode,State::handle);
 }
 static void sound(ServerPlayerEntity p,String id){
  RegistryObject<SoundEvent> s=FX.get(id);if(s!=null&&s.isPresent())p.level.playSound(null,p.getX(),p.getY(),p.getZ(),s.get(),SoundCategory.PLAYERS,.65f,1f);
 }
 static boolean authorized(ServerPlayerEntity p,String form){
  String expected=form.startsWith("beetle")?"mushi_mushi_no_mi_model_kabutomushi":"mushi_mushi_no_mi_model_suzumebachi";
  return VALID.contains(form)&&expected.equals(NativeFruit.id(p));
 }
 static boolean toggle(ServerPlayerEntity p,String form){
  if(!authorized(p,form))return false;
  CompoundNBT n=p.getPersistentData();String old=n.getString(KEY);
  String next=old.equals(form)?"":form;
  n.putString(KEY,next);n.putLong(KEY+"_since",p.level.getGameTime());
  sound(p,next.isEmpty()?"release":"transform");sync(p);return true;
 }
 static void sync(ServerPlayerEntity p){NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new State(p.getId(),p.getUUID(),p.getPersistentData().getString(KEY)));}
 @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayerEntity)||e.player.tickCount%10!=0)return;
  ServerPlayerEntity p=(ServerPlayerEntity)e.player;CompoundNBT n=p.getPersistentData();String f=n.getString(KEY);
  if(f.isEmpty())return;
  if(!p.isAlive()||!authorized(p,f)||p.isInWater()||p.level.getGameTime()-n.getLong(KEY+"_since")>2400){
   n.remove(KEY);sync(p);return;
  }
  if(f.startsWith("beetle"))p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,25,0,false,false));
  else p.addEffect(new EffectInstance(Effects.SLOW_FALLING,25,0,false,false));
  if(p.tickCount%20==0)sync(p);
 }
 @SubscribeEvent public void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getPlayer() instanceof ServerPlayerEntity){ServerPlayerEntity p=(ServerPlayerEntity)e.getPlayer();p.getPersistentData().remove(KEY);sync(p);}}
 static class State{
  final int entity;final UUID uuid;final String form;
  State(int i,UUID u,String f){entity=i;uuid=u;form=f;}
  static void encode(State s,PacketBuffer b){b.writeInt(s.entity);b.writeUUID(s.uuid);b.writeUtf(s.form);}
  static State decode(PacketBuffer b){return new State(b.readInt(),b.readUUID(),b.readUtf(64));}
  static void handle(State s,Supplier<NetworkEvent.Context> supplier){
   NetworkEvent.Context c=supplier.get();
   if(c.getDirection().getReceptionSide().isClient())c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->OriginalFormRender.accept(s)));
   c.setPacketHandled(true);
  }
 }
}
