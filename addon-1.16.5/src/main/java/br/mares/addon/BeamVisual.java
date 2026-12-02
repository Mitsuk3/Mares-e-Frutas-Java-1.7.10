package br.mares.addon;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
final class BeamVisual{
 final int player;final Vector3d start,end;final float radius;
 BeamVisual(int p,Vector3d s,Vector3d e,float r){player=p;start=s;end=e;radius=r;}
 static void encode(BeamVisual v,PacketBuffer b){b.writeInt(v.player);for(Vector3d p:new Vector3d[]{v.start,v.end}){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}b.writeFloat(v.radius);}
 static BeamVisual decode(PacketBuffer b){int id=b.readInt();return new BeamVisual(id,new Vector3d(b.readDouble(),b.readDouble(),b.readDouble()),new Vector3d(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat());}
 static void handle(BeamVisual v,Supplier<NetworkEvent.Context> supplier){NetworkEvent.Context c=supplier.get();if(c.getDirection().getReceptionSide().isClient())c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->BeamRender.accept(v)));c.setPacketHandled(true);}
}