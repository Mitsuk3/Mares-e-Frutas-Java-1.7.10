package br.mares.addon;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
final class TsunamiVisual{
 final int owner,age;final double x,y,z,yaw;
 TsunamiVisual(int o,double x,double y,double z,double a,int t){owner=o;this.x=x;this.y=y;this.z=z;yaw=a;age=t;}
 static void encode(TsunamiVisual v,PacketBuffer b){b.writeInt(v.owner);b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);b.writeDouble(v.yaw);b.writeInt(v.age);}
 static TsunamiVisual decode(PacketBuffer b){return new TsunamiVisual(b.readInt(),b.readDouble(),b.readDouble(),b.readDouble(),b.readDouble(),b.readInt());}
 static void handle(TsunamiVisual v,Supplier<NetworkEvent.Context> supplier){NetworkEvent.Context c=supplier.get();if(c.getDirection().getReceptionSide().isClient())c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->TsunamiRender.accept(v)));c.setPacketHandled(true);}
}