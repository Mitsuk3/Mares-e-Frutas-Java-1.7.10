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
 static final Set<String> VALID=new HashSet<>(Arrays.asList("beetle_walk","beetle_heavy","hornet_walk","hornet_heavy","dragon_walk","dragon_heavy"));
 static final DeferredRegister<SoundEvent> SOUNDS=DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,Addon.ID);
 static final Map<String,RegistryObject<SoundEvent>> FX=new HashMap<>();
 static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(new ResourceLocation(Addon.ID,"original_forms"),()->"3","3"::equals,"3"::equals);
 static void register(IEventBus bus){
  for(String id:new String[]{"transform","release","wings","shell","ability","dragon_roar","dragon_breath","dragon_shift","dragon_cloud"})FX.put(id,SOUNDS.register(id,()->new SoundEvent(new ResourceLocation(Addon.ID,id))));
  SOUNDS.register(bus);
  NET.registerMessage(0,State.class,State::encode,State::decode,State::handle);
  NET.registerMessage(1,Rendered.class,Rendered::encode,Rendered::decode,Rendered::handle);
 }
 static void sound(ServerPlayerEntity p,String id){
  RegistryObject<SoundEvent> s=FX.get(id);if(s!=null&&s.isPresent())p.level.playSound(null,p.getX(),p.getY(),p.getZ(),s.get(),SoundCategory.PLAYERS,.65f,1f);
 }
 static boolean authorized(ServerPlayerEntity p,String form){
  String expected=form.startsWith("dragon")?DragonTarget.ID:form.startsWith("beetle")?"mushi_mushi_no_mi_model_kabutomushi":"mushi_mushi_no_mi_model_suzumebachi";
  return VALID.contains(form)&&expected.equals(NativeFruit.id(p));
 }
 static boolean toggle(ServerPlayerEntity p,String form){
  if(!authorized(p,form)){Addon.tell(p,"Fruta incompativel com esta forma.");return false;}
  if(p.isInWater()){Addon.tell(p,"Saia da agua para se transformar.");return false;}
  CompoundNBT n=p.getPersistentData();String old=n.getString(KEY);
  String next=old.equals(form)?"":form;
  n.putString(KEY,next);n.putLong(KEY+"_since",p.level.getGameTime());n.remove("mares_rendered_form");n.remove("mares_rendered_at");
  n.remove(DragonPowers.FLIGHT);n.remove(DragonPowers.ACT);n.remove(DragonPowers.UNTIL);sound(p,next.isEmpty()?"release":next.startsWith("dragon")?"dragon_shift":"transform");sync(p);Addon.tell(p,next.isEmpty()?"Forma normal":"Transformacao ativada: "+next);return true;
 }
 static void sync(ServerPlayerEntity p){NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new State(p.getId(),p.getUUID(),p.getPersistentData().getString(KEY),p.getPersistentData().getLong(DragonPowers.UNTIL)>p.level.getGameTime()?p.getPersistentData().getString(DragonPowers.ACT):"",p.getPersistentData().getLong(DragonPowers.FLIGHT)>p.level.getGameTime()));}
 @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayerEntity))return;
  ServerPlayerEntity p=(ServerPlayerEntity)e.player;CompoundNBT n=p.getPersistentData();String f=n.getString(KEY);
  if(f.isEmpty()){n.remove(DragonPowers.FLIGHT);return;}
  if(!p.isAlive()||!authorized(p,f)||p.isInWater()||p.level.getGameTime()-n.getLong(KEY+"_since")>2400){
   n.remove(KEY);n.remove(DragonPowers.FLIGHT);n.remove(DragonPowers.ACT);n.remove(DragonPowers.UNTIL);sync(p);return;
  }
  if(f.startsWith("dragon"))DragonPowers.tick(p);
  if(p.tickCount%10!=0)return;
  if(f.startsWith("beetle")||f.startsWith("dragon"))p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,25,0,false,false));
  else p.addEffect(new EffectInstance(Effects.SLOW_FALLING,25,0,false,false));
  if(p.tickCount%20==0)sync(p);
 }
 @SubscribeEvent public void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getPlayer() instanceof ServerPlayerEntity){ServerPlayerEntity p=(ServerPlayerEntity)e.getPlayer();p.getPersistentData().remove(KEY);p.getPersistentData().remove(DragonPowers.FLIGHT);sync(p);}}
 static class Rendered{
  final String form;Rendered(String f){form=f;}
  static void encode(Rendered m,PacketBuffer b){b.writeUtf(m.form);}
  static Rendered decode(PacketBuffer b){return new Rendered(b.readUtf(64));}
  static void handle(Rendered m,Supplier<NetworkEvent.Context> supplier){NetworkEvent.Context c=supplier.get();ServerPlayerEntity p=c.getSender();if(p!=null)c.enqueueWork(()->{CompoundNBT n=p.getPersistentData();if(VALID.contains(m.form)&&m.form.equals(n.getString(KEY))&&authorized(p,m.form)){n.putString("mares_rendered_form",m.form);n.putLong("mares_rendered_at",p.level.getGameTime());}});c.setPacketHandled(true);}
 }
 static class State{
  final int entity;final UUID uuid;final String form,action;final boolean flight;
  State(int i,UUID u,String f,String a,boolean fly){entity=i;uuid=u;form=f;action=a;flight=fly;}
  static void encode(State s,PacketBuffer b){b.writeInt(s.entity);b.writeUUID(s.uuid);b.writeUtf(s.form);b.writeUtf(s.action);b.writeBoolean(s.flight);}
  static State decode(PacketBuffer b){return new State(b.readInt(),b.readUUID(),b.readUtf(64),b.readUtf(32),b.readBoolean());}
  static void handle(State s,Supplier<NetworkEvent.Context> supplier){
   NetworkEvent.Context c=supplier.get();
   if(c.getDirection().getReceptionSide().isClient())c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->OriginalFormRender.accept(s)));
   c.setPacketHandled(true);
  }
 }
}
