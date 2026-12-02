package br.mares.addon;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
public final class SailboatItem extends Item{
 static final String LABEL="Mares Sailboat";
 public SailboatItem(){super(new Item.Properties().stacksTo(1).tab(ItemGroup.TAB_TRANSPORTATION));}
 @Override public ActionResult<ItemStack> use(World w,PlayerEntity p,Hand hand){
  ItemStack s=p.getItemInHand(hand);
  BlockRayTraceResult hit=getPlayerPOVHitResult(w,p,RayTraceContext.FluidMode.ANY);
  if(hit.getType()!=RayTraceResult.Type.BLOCK)return ActionResult.pass(s);
  if(!w.getFluidState(hit.getBlockPos()).is(FluidTags.WATER))return ActionResult.fail(s);
  Vector3d pos=hit.getLocation();
  BoatEntity boat=new BoatEntity(w,pos.x,pos.y,pos.z);
  boat.setType(BoatEntity.Type.SPRUCE);boat.yRot=p.yRot;
  boat.setCustomName(new StringTextComponent(LABEL));boat.setCustomNameVisible(false);
  if(!w.noCollision(boat,boat.getBoundingBox().deflate(.1)))return ActionResult.fail(s);
  if(!w.isClientSide){if(!w.addFreshEntity(boat))return ActionResult.fail(s);if(!p.abilities.instabuild)s.shrink(1);}
  return ActionResult.sidedSuccess(s,w.isClientSide);
 }
}
