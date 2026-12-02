package br.mares.addon;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.ai.attributes.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.UUID;
final class FormPhysics {
 static final String OWN="mares_owns_flight";
 static final UUID SPEED=UUID.fromString("ca343add-2211-4112-bc19-886e920f5591"),RESIST=UUID.fromString("922efd97-0bf3-43e6-910a-4db5d5e428e2");
 static boolean flyingForm(String f){return f.startsWith("dragon")||f.startsWith("hornet");}
 static float width(String f){switch(f){case "dragon_walk":return 3.1f;case "dragon_heavy":return 1.1f;case "beetle_walk":return 1.3f;case "hornet_walk":return 1.1f;case "beetle_heavy":case "hornet_heavy":return .9f;default:return .6f;}}
 static float height(String f){switch(f){case "dragon_walk":return 3.8f;case "dragon_heavy":return 2.6f;case "beetle_walk":return 1.3f;case "hornet_walk":return 1.1f;case "beetle_heavy":case "hornet_heavy":return 2.2f;default:return 1.8f;}}
 static boolean room(ServerPlayerEntity p,String f){if(f.isEmpty())return true;double w=width(f)/2;return p.level.noCollision(p,new AxisAlignedBB(p.getX()-w,p.getY(),p.getZ()-w,p.getX()+w,p.getY()+height(f),p.getZ()+w));}
 @SubscribeEvent public void size(EntityEvent.Size e){if(!(e.getEntity() instanceof PlayerEntity))return;String f=e.getEntity().getPersistentData().getString(OriginalForms.KEY);if(!OriginalForms.VALID.contains(f))return;float h=height(f);e.setNewSize(EntitySize.scalable(width(f),h));e.setNewEyeHeight(h*.86f);}
 static void change(ServerPlayerEntity p,Attribute a,UUID id,double amount){ModifiableAttributeInstance i=p.getAttribute(a);if(i==null)return;AttributeModifier old=i.getModifier(id);if(old!=null&&old.getAmount()==amount)return;if(old!=null)i.removeModifier(id);if(amount!=0)i.addTransientModifier(new AttributeModifier(id,"Mares form",amount,a==Attributes.MOVEMENT_SPEED?AttributeModifier.Operation.MULTIPLY_TOTAL:AttributeModifier.Operation.ADDITION));}
 static void attributes(ServerPlayerEntity p,String f){change(p,Attributes.MOVEMENT_SPEED,SPEED,f.equals("dragon_walk")?-.14:f.startsWith("hornet")?.12:f.startsWith("beetle")?-.07:0);change(p,Attributes.KNOCKBACK_RESISTANCE,RESIST,f.equals("dragon_walk")?.75:f.startsWith("beetle")?.35:f.equals("dragon_heavy")?.3:0);}
 static void grant(ServerPlayerEntity p){if(!p.abilities.mayfly){p.getPersistentData().putBoolean(OWN,true);p.abilities.mayfly=true;p.onUpdateAbilities();}}
 static void release(ServerPlayerEntity p){if(p.getPersistentData().getBoolean(OWN)){p.getPersistentData().remove(OWN);if(!p.isCreative()&&!p.isSpectator()){p.abilities.mayfly=false;p.abilities.flying=false;p.onUpdateAbilities();}}}
 static void apply(ServerPlayerEntity p,String f){p.refreshDimensions();attributes(p,f);if(flyingForm(f))grant(p);else release(p);}
}