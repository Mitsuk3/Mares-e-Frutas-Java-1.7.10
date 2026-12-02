package br.mares.addon;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
final class OriginalStructures{
 @SubscribeEvent public void commands(RegisterCommandsEvent e){
  e.getDispatcher().register(Commands.literal("maresconstruir").requires(s->s.hasPermission(2))
   .then(Commands.literal("fortaleza").executes(c->build(c.getSource().getPlayerOrException(),0)))
   .then(Commands.literal("farol").executes(c->build(c.getSource().getPlayerOrException(),1)))
   .then(Commands.literal("galeao").executes(c->build(c.getSource().getPlayerOrException(),2))));
 }
 static class Plan{
  final Map<BlockPos,BlockState> blocks=new LinkedHashMap<>();final BlockPos o;
  Plan(BlockPos o){this.o=o;}
  void at(int x,int y,int z,Block b){blocks.put(o.offset(x,y,z),b.defaultBlockState());}
  void rect(int x1,int y,int z1,int x2,int z2,Block b){for(int x=x1;x<=x2;x++)for(int z=z1;z<=z2;z++)at(x,y,z,b);}
 }
 static int build(ServerPlayerEntity p,int type){
  ServerWorld world=(ServerWorld)p.level;Plan q=new Plan(p.blockPosition().offset(0,0,20));
  if(type==0){
   q.rect(-10,0,-10,10,10,Blocks.STONE_BRICKS);
   for(int y=1;y<=6;y++)for(int i=-10;i<=10;i++){
    q.at(-10,y,i,Blocks.STONE_BRICKS);q.at(10,y,i,Blocks.STONE_BRICKS);q.at(i,y,10,Blocks.STONE_BRICKS);
    if(Math.abs(i)>2||y>4)q.at(i,y,-10,Blocks.STONE_BRICKS);
   }
   for(int i=-10;i<=10;i+=2){q.at(-10,7,i,Blocks.STONE_BRICKS);q.at(10,7,i,Blocks.STONE_BRICKS);q.at(i,7,10,Blocks.STONE_BRICKS);q.at(i,7,-10,Blocks.STONE_BRICKS);}
   for(int cx:new int[]{-8,8})for(int cz:new int[]{-8,8}){
    for(int y=1;y<=10;y++)for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)if(Math.abs(x)==2||Math.abs(z)==2)q.at(cx+x,y,cz+z,Blocks.STONE_BRICKS);
    q.rect(cx-2,10,cz-2,cx+2,cz+2,Blocks.SPRUCE_PLANKS);
    q.at(cx,11,cz,Blocks.LANTERN);
   }
   q.rect(-4,1,-4,4,4,Blocks.SMOOTH_STONE);for(int x:new int[]{-4,4})for(int z:new int[]{-4,4}){for(int y=2;y<=5;y++)q.at(x,y,z,Blocks.DARK_OAK_LOG);q.at(x,6,z,Blocks.LANTERN);}
   q.rect(-5,6,-5,5,5,Blocks.SPRUCE_PLANKS);
  }else if(type==1){
   q.rect(-4,0,-4,4,4,Blocks.STONE_BRICKS);
   for(int y=1;y<=18;y++)for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)if(Math.max(Math.abs(x),Math.abs(z))==3&&!(z==-3&&x==0&&y<3))q.at(x,y,z,y%6<3?Blocks.WHITE_CONCRETE:Blocks.RED_CONCRETE);
   for(int y=4;y<19;y+=4)q.rect(-2,y,-2,2,2,Blocks.SPRUCE_PLANKS);
   q.rect(-4,19,-4,4,4,Blocks.STONE_BRICKS);
   for(int y=20;y<=22;y++)for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)if(Math.max(Math.abs(x),Math.abs(z))==3)q.at(x,y,z,Blocks.GLASS);
   q.rect(-1,20,-1,1,1,Blocks.GLOWSTONE);q.rect(-4,23,-4,4,4,Blocks.DARK_OAK_PLANKS);
  }else{
   for(int z=-15;z<=15;z++){int width=Math.max(1,6-Math.max(0,Math.abs(z)-7)/2);
    for(int x=-width;x<=width;x++){q.at(x,0,z,Blocks.SPRUCE_PLANKS);if(Math.abs(x)==width){q.at(x,1,z,Blocks.DARK_OAK_PLANKS);q.at(x,2,z,Blocks.SPRUCE_FENCE);}else q.at(x,1,z,Blocks.SPRUCE_PLANKS);}
   }
   for(int z:new int[]{-8,1,9}){
    for(int y=2;y<13;y++)q.at(0,y,z,Blocks.SPRUCE_LOG);
    for(int x=-4;x<=4;x++)q.at(x,11,z,Blocks.DARK_OAK_LOG);
    for(int y=5;y<=10;y++)for(int x=-4;x<=4;x++)q.at(x,y,z+1+(Math.abs(x)<3?1:0),Blocks.WHITE_WOOL);
    q.at(0,13,z,Blocks.RED_WOOL);q.at(1,13,z,Blocks.RED_WOOL);
   }
   for(int y=2;y<=5;y++)for(int x=-3;x<=3;x++)for(int z=10;z<=13;z++)if(Math.abs(x)==3||z==13)q.at(x,y,z,Blocks.DARK_OAK_PLANKS);
   q.rect(-4,6,9,4,14,Blocks.SPRUCE_PLANKS);
  }
  for(BlockPos pos:q.blocks.keySet()){
   if(!world.hasChunkAt(pos)||pos.getY()<1||pos.getY()>254){Addon.tell(p,"Carregue a area antes de construir.");return 0;}
   BlockState old=world.getBlockState(pos);if(!old.isAir()&&old.getBlock()!=Blocks.WATER){Addon.tell(p,"Area ocupada: nenhuma alteracao feita.");return 0;}
  }
  for(Map.Entry<BlockPos,BlockState> cell:q.blocks.entrySet())world.setBlock(cell.getKey(),cell.getValue(),3);
  Addon.tell(p,"Estrutura criada: "+q.blocks.size()+" blocos.");return 1;
 }
}
