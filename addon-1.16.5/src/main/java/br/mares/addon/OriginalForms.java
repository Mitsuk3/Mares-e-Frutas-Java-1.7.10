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
 static final SimpleChannel NET=NetworkRegistry.newSimpleChannel(new ResourceLocation(Addon.ID,"original_forms"),()->"7","7"::equals,"7"::equals);
 static void register(IEventBus bus){
  for(String id:new String[]{"transform","release","wings","shell","ability","dragon_roar","dragon_breath","dragon_shift","dragon_cloud"})FX.put(id,SOUNDS.register(id,()->new SoundEvent(new ResourceLocation(Addon.ID,id))));
  SOUNDS.register(bus);
  NET.registerMessage(0,State.class,State::encode,State::decode,State::handle);
  NET.registerMessage(1,Rendered.class,Rendered::encode,Rendered::decode,Rendered::handle);
  NET.registerMessage(2,BeamVisual.class,BeamVisual::encode,BeamVisual::decode,BeamVisual::handle);
  NET.registerMessage(3,TsunamiVisual.class,TsunamiVisual::encode,TsunamiVisual::decode,TsunamiVisual::handle);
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
  if(!FormPhysics.room(p,next)){Addon.tell(p,"Sem espaco para esta transformacao.");return false;}
  n.putString(KEY,next);n.putLong(KEY+"_since",p.level.getGameTime());FormPhysics.apply(p,next);n.remove("mares_rendered_form");n.remove("mares_rendered_at");
  n.remove(DragonBeam.KEY);n.remove(DragonPowers.FLIGHT);n.remove(DragonPowers.ACT);n.remove(DragonPowers.UNTIL);n.remove(DragonPowers.START);sound(p,next.isEmpty()?"release":next.startsWith("dragon")?"dragon_shift":"transform");sync(p);Addon.tell(p,next.isEmpty()?"Forma normal":"Forma selecionada: "+next+" (render pendente)");return true;
 }
 static void sync(ServerPlayerEntity p){NET.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(()->p),new State(p.getId(),p.getUUID(),p.getPersistentData().getString(KEY),p.getPersistentData().getLong(DragonPowers.UNTIL)>p.level.getGameTime()?p.getPersistentData().getString(DragonPowers.ACT):"",p.abilities.flying,(int)Math.max(0,Math.min(200,p.level.getGameTime()-p.getPersistentData().getLong(DragonPowers.START)))));}
 @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayerEntity))return;
  ServerPlayerEntity p=(ServerPlayerEntity)e.player;CompoundNBT n=p.getPersistentData();String f=n.getString(KEY);
  TsunamiPower.tick(p);
  if(n.contains("mares_silence_until")&&n.getLong("mares_silence_until")<=p.level.getGameTime()){n.remove("mares_silence_until");p.setSilent(false);}
  if(f.isEmpty()){n.remove(DragonPowers.FLIGHT);if(p.tickCount%20==0){FormPhysics.release(p);FormPhysics.attributes(p,"");}return;}
  if(!p.isAlive()||!authorized(p,f)||p.isInWater()){
   n.remove(KEY);n.remove(DragonPowers.FLIGHT);n.remove(DragonPowers.ACT);n.remove(DragonPowers.UNTIL);n.remove(DragonPowers.START);FormPhysics.apply(p,"");sync(p);return;
  }
  if(FormPhysics.flyingForm(f)){FormPhysics.grant(p);if(p.abilities.flying)p.fallDistance=0;}
  if(f.startsWith("dragon"))DragonPowers.tick(p);
  if(p.tickCount%10!=0)return;
  if(f.startsWith("beetle")||f.startsWith("dragon"))p.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,25,0,false,false));
  else p.addEffect(new EffectInstance(Effects.SLOW_FALLING,25,0,false,false));
  if(p.tickCount%20==0){FormPhysics.attributes(p,f);sync(p);}
 }
 @SubscribeEvent public void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getPlayer() instanceof ServerPlayerEntity){ServerPlayerEntity p=(ServerPlayerEntity)e.getPlayer();p.getPersistentData().remove(KEY);p.getPersistentData().remove(DragonPowers.FLIGHT);FormPhysics.apply(p,"");sync(p);}}
 static class Rendered{
  final String form;Rendered(String f){form=f;}
  static void encode(Rendered m,PacketBuffer b){b.writeUtf(m.form);}
  static Rendered decode(PacketBuffer b){return new Rendered(b.readUtf(64));}
  static void handle(Rendered m,Supplier<NetworkEvent.Context> supplier){NetworkEvent.Context c=supplier.get();ServerPlayerEntity p=c.getSender();if(p!=null)c.enqueueWork(()->{CompoundNBT n=p.getPersistentData();if(VALID.contains(m.form)&&m.form.equals(n.getString(KEY))&&authorized(p,m.form)){n.putString("mares_rendered_form",m.form);n.putLong("mares_rendered_at",p.level.getGameTime());}});c.setPacketHandled(true);}
 }
 static class State{
  final int entity;final UUID uuid;final String form,action;final boolean flight;final int elapsed;
  State(int i,UUID u,String f,String a,boolean fly,int t){entity=i;uuid=u;form=f;action=a;flight=fly;elapsed=t;}
  static void encode(State s,PacketBuffer b){b.writeInt(s.entity);b.writeUUID(s.uuid);b.writeUtf(s.form);b.writeUtf(s.action);b.writeBoolean(s.flight);b.writeVarInt(s.elapsed);}
  static State decode(PacketBuffer b){return new State(b.readInt(),b.readUUID(),b.readUtf(64),b.readUtf(32),b.readBoolean(),b.readVarInt());}
  static void handle(State s,Supplier<NetworkEvent.Context> supplier){
   NetworkEvent.Context c=supplier.get();
   if(c.getDirection().getReceptionSide().isClient())c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->OriginalFormRender.accept(s)));
   c.setPacketHandled(true);
  }
 }
}
