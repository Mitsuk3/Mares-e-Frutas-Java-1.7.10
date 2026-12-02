package br.mares.java;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.*;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;

final class CreatureCompat {
    static final String NPC="mares_npc_fruit";
    static final double RANGE=28;
    static final int MAX=4;
    enum Mode { FOLLOW, STAY, MOVE }
    static class Link {
        final AnimalEntity animal;
        Mode mode=Mode.FOLLOW;
        Vector3d destination;
        Link(AnimalEntity a){animal=a;destination=a.position();}
    }
    static class Session {
        final LinkedHashMap<UUID,Link> links=new LinkedHashMap<>();
        UUID selected;
        Link current(){return links.get(selected);}
        void cycle(){
            List<UUID> ids=new ArrayList<>(links.keySet());
            selected=ids.isEmpty()?null:ids.get((ids.indexOf(selected)+1)%ids.size());
        }
    }
    static final Map<UUID,Session> sessions=new HashMap<>();
    static final Map<UUID,UUID> owners=new HashMap<>();
    static boolean tool(ItemStack stack){
        return stack.getItem() instanceof MaresPort.PowerItem && !((MaresPort.PowerItem)stack.getItem()).fruit && "ito_parasite".equals(((MaresPort.PowerItem)stack.getItem()).key);
    }
    static boolean allowed(ServerPlayerEntity p){
        return p.abilities.instabuild||"ito".equals(MaresPort.data(p).getString("fruit"))||NativeBridge.hasEquipped(p,"parasite");
    }
    static boolean mca(Entity e){
        ResourceLocation id=e.getType().getRegistryName();
        return e instanceof MobEntity && id!=null && id.getNamespace().equals("mca") &&
            (id.getPath().equals("male_villager")||id.getPath().equals("female_villager")||id.getPath().equals("villager"));
    }
    static boolean canTarget(ServerPlayerEntity p,AnimalEntity a){
        if(!a.isAlive()||a.level!=p.level||a.distanceToSqr(p)>RANGE*RANGE)return false;
        if(a instanceof TameableEntity){
            UUID owner=((TameableEntity)a).getOwnerUUID();
            if(owner!=null&&!owner.equals(p.getUUID()))return false;
        }
        UUID owner=owners.get(a.getUUID());
        return owner==null||owner.equals(p.getUUID());
    }
    static void release(UUID owner,Session s,UUID id){
        Link l=s.links.remove(id);
        if(l!=null){owners.remove(id,owner);l.animal.getNavigation().stop();}
        if(id.equals(s.selected))s.cycle();
    }
    static void clear(ServerPlayerEntity p){
        Session s=sessions.remove(p.getUUID());
        if(s!=null)for(UUID id:new ArrayList<>(s.links.keySet()))release(p.getUUID(),s,id);
    }
    static boolean air(ServerPlayerEntity p){
        if(!allowed(p)){MaresPort.tell(p,"Ito Ito no Mi necessaria.");return false;}
        Session s=sessions.get(p.getUUID());
        if(s==null||s.links.isEmpty()){MaresPort.tell(p,"Use Parasite em um animal.");return false;}
        if(p.isShiftKeyDown()){s.cycle();MaresPort.tell(p,"Selecionado: "+s.current().animal.getName().getString());}
        else {Link l=s.current();l.mode=l.mode==Mode.FOLLOW?Mode.STAY:Mode.FOLLOW;l.destination=l.animal.position();MaresPort.tell(p,l.mode==Mode.FOLLOW?"Seguir":"Esperar");}
        p.swing(net.minecraft.util.Hand.MAIN_HAND,true);
        return true;
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void interact(PlayerInteractEvent.EntityInteract e){
        if(!(e.getPlayer() instanceof ServerPlayerEntity))return;
        ServerPlayerEntity p=(ServerPlayerEntity)e.getPlayer();
        ItemStack stack=e.getItemStack();Entity target=e.getTarget();
        if(tool(stack)&&target instanceof AnimalEntity){
            e.setCanceled(true);e.setCancellationResult(ActionResultType.SUCCESS);
            if(!allowed(p)){MaresPort.tell(p,"Ito Ito no Mi necessaria.");return;}
            AnimalEntity a=(AnimalEntity)target;
            if(!canTarget(p,a)){MaresPort.tell(p,"Animal indisponivel.");return;}
            Session s=sessions.computeIfAbsent(p.getUUID(),u->new Session());
            UUID id=a.getUUID();
            if(s.links.containsKey(id)){
                if(p.isShiftKeyDown()){release(p.getUUID(),s,id);MaresPort.tell(p,"Animal liberado.");}
                else {s.selected=id;MaresPort.tell(p,"Animal selecionado.");}
            }else{
                if(s.links.size()>=MAX){MaresPort.tell(p,"Limite de quatro animais.");return;}
                s.links.put(id,new Link(a));owners.put(id,p.getUUID());s.selected=id;
                MaresPort.tell(p,"Parasite conectado: "+a.getName().getString());
            }
            p.swing(e.getHand(),true);
            return;
        }
        if(!mca(target)||!p.isShiftKeyDown()||!(stack.getItem() instanceof MaresPort.PowerItem))return;
        MaresPort.PowerItem fruit=(MaresPort.PowerItem)stack.getItem();
        if(!fruit.fruit||!Catalog.FRUITS.containsKey(fruit.key))return;
        e.setCanceled(true);e.setCancellationResult(ActionResultType.SUCCESS);
        CompoundNBT tag=target.getPersistentData();
        if(tag.contains(NPC)){MaresPort.tell(p,"NPC ja possui fruta.");return;}
        tag.putString(NPC,fruit.key);
        if(!p.abilities.instabuild)stack.shrink(1);
        p.swing(e.getHand(),true);
        MaresPort.tell(p,target.getName().getString()+" recebeu "+Catalog.FRUITS.get(fruit.key).name);
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void move(PlayerInteractEvent.RightClickBlock e){
        if(!(e.getPlayer() instanceof ServerPlayerEntity)||!tool(e.getItemStack()))return;
        ServerPlayerEntity p=(ServerPlayerEntity)e.getPlayer();
        if(!allowed(p))return;
        Session s=sessions.get(p.getUUID());
        if(s==null||s.current()==null)return;
        Link l=s.current();
        Vector3d dest=Vector3d.atBottomCenterOf(e.getPos().relative(e.getFace()));
        if(dest.distanceTo(p.position())>RANGE)return;
        l.mode=Mode.MOVE;l.destination=dest;
        e.setCanceled(true);e.setCancellationResult(ActionResultType.SUCCESS);
        p.swing(e.getHand(),true);MaresPort.tell(p,"Destino marcado.");
    }
    @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayerEntity))return;
        ServerPlayerEntity p=(ServerPlayerEntity)e.player;
        Session s=sessions.get(p.getUUID());
        if(s==null)return;
        if(!p.isAlive()||(p.tickCount%40==0&&!allowed(p))){clear(p);return;}
        for(UUID id:new ArrayList<>(s.links.keySet())){
            Link l=s.links.get(id);AnimalEntity a=l.animal;
            if(!canTarget(p,a)){release(p.getUUID(),s,id);continue;}
            if(p.tickCount%5==0){
                if(l.mode==Mode.FOLLOW){
                    if(a.distanceToSqr(p)>9)a.getNavigation().moveTo(p,1.15);
                    else a.getNavigation().stop();
                }else{
                    if(a.position().distanceToSqr(l.destination)>1.5)a.getNavigation().moveTo(l.destination.x,l.destination.y,l.destination.z,1.1);
                    else{a.getNavigation().stop();if(l.mode==Mode.MOVE)l.mode=Mode.STAY;}
                }
                Vector3d start=p.getEyePosition(1).add(0,-.35,0),end=a.position().add(0,a.getBbHeight()*.65,0);
                ServerWorld w=(ServerWorld)p.level;
                int points=Math.min(40,Math.max(8,(int)(start.distanceTo(end)*3)));
                for(int i=0;i<=points;i++){
                    double t=(double)i/points;
                    Vector3d v=start.add(end.subtract(start).scale(t)).add(0,-.2*Math.sin(t*Math.PI)+.025*Math.sin(t*18-p.tickCount*.25),0);
                    w.sendParticles(ParticleTypes.END_ROD,v.x,v.y,v.z,1,0,0,0,0);
                }
            }
        }
        if(s.links.isEmpty())sessions.remove(p.getUUID());
    }
    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getPlayer() instanceof ServerPlayerEntity)clear((ServerPlayerEntity)e.getPlayer());}
    @SubscribeEvent public void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getPlayer() instanceof ServerPlayerEntity)clear((ServerPlayerEntity)e.getPlayer());}
    // Passive native-AI extension: preserve the MCA entity, its brain, family and model.
    @SubscribeEvent public void npc(LivingEvent.LivingUpdateEvent e){
        LivingEntity n=e.getEntityLiving();
        if(n.level.isClientSide||!mca(n)||n.tickCount%100!=0)return;
        String fruit=n.getPersistentData().getString(NPC);
        if(fruit.isEmpty())return;
        if(n.getHealth()<n.getMaxHealth()*.5f){
            if("tori".equals(fruit)||"hito".equals(fruit))n.addEffect(new EffectInstance(Effects.REGENERATION,100,0));
            else if("suke".equals(fruit))n.addEffect(new EffectInstance(Effects.INVISIBILITY,80,0));
            else if("gomu".equals(fruit)||"bari".equals(fruit))n.addEffect(new EffectInstance(Effects.DAMAGE_RESISTANCE,100,0));
            else if("pika".equals(fruit))n.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED,100,1));
            else if("mera".equals(fruit)||"magu".equals(fruit))n.addEffect(new EffectInstance(Effects.FIRE_RESISTANCE,100,0));
            else return;
            ((ServerWorld)n.level).sendParticles(ParticleTypes.ENCHANT,n.getX(),n.getY()+1,n.getZ(),12,.4,.5,.4,.05);
        }
    }
}
