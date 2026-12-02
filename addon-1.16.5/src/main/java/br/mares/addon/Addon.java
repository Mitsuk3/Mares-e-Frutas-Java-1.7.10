package br.mares.addon;
import java.util.*;
import net.minecraft.command.Commands;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.entity.player.*;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.*;
@Mod(Addon.ID)
public final class Addon {
 public static final String ID="maresjava";
 static final DeferredRegister<Item> ITEMS=DeferredRegister.create(ForgeRegistries.ITEMS,ID);

 static final RegistryObject<Item> TRAINING=ITEMS.register("npc_training",()->new Item(new Item.Properties().stacksTo(1).tab(ItemGroup.TAB_MISC)));
 static final RegistryObject<Item> SAILBOAT=ITEMS.register("sailboat",SailboatItem::new);
 static final RegistryObject<Item> LEGACY=ITEMS.register("legacy_token",LegacyItem::new);
 public Addon(){IEventBus bus=FMLJavaModLoadingContext.get().getModEventBus();NewFruits.register();ITEMS.register(bus);MaresBosses.register(bus);OriginalForms.register(bus);NativeBar.register();bus.addListener(NativeBar::setup);bus.addGenericListener(Item.class,this::missingItems);MinecraftForge.EVENT_BUS.register(this);MinecraftForge.EVENT_BUS.register(new CreatureCompat());MinecraftForge.EVENT_BUS.register(new Progress());MinecraftForge.EVENT_BUS.register(new Harbor());MinecraftForge.EVENT_BUS.register(new OriginalForms());MinecraftForge.EVENT_BUS.register(new OriginalStructures());MinecraftForge.EVENT_BUS.register(new Diagnostics());MinecraftForge.EVENT_BUS.register(new NativeLoadout());MinecraftForge.EVENT_BUS.register(new FormPhysics());}
 void missingItems(RegistryEvent.MissingMappings<Item> e){for(RegistryEvent.MissingMappings.Mapping<Item> m:e.getMappings(ID))m.remap(LEGACY.get());}
 static void tell(PlayerEntity p,String s){p.displayClientMessage(new StringTextComponent(s),true);}
 static void chat(PlayerEntity p,String s){p.sendMessage(new StringTextComponent(s),p.getUUID());}
 @SubscribeEvent public void commands(RegisterCommandsEvent e){e.getDispatcher().register(Commands.literal("mares")
 .then(Commands.literal("status").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrException();chat(p,NativeFruit.status(p));chat(p,"Frutas registradas: "+NativeFruit.fruits().size());chat(p,"Habilidades Mares anexadas: "+NativeBar.ATTACHED.size());chat(p,Progress.status(p));return 1;}))
 .then(Commands.literal("frutas").executes(c->page(c.getSource().getPlayerOrException(),1)).then(Commands.argument("pagina",IntegerArgumentType.integer(1)).executes(c->page(c.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(c,"pagina")))))
 .then(Commands.literal("liberar").executes(c->{CreatureCompat.clear(c.getSource().getPlayerOrException());return 1;})));}
 static int page(ServerPlayerEntity p,int n){List<String> list=new ArrayList<>(NativeFruit.fruits());int max=Math.max(1,(list.size()+11)/12);if(n>max){chat(p,"Pagina inexistente.");return 0;}chat(p,"Frutas registradas: "+list.size()+" | "+n+"/"+max);for(int i=(n-1)*12;i<Math.min(n*12,list.size());i++)chat(p,list.get(i));return 1;}
 static class LegacyItem extends Item{LegacyItem(){super(new Item.Properties());}
 @Override public ActionResult<ItemStack> use(World w,PlayerEntity p,Hand h){if(!w.isClientSide)tell(p,"Item antigo desativado. Use o Mine Mine no Mi.");return ActionResult.fail(p.getItemInHand(h));}}
}
