package br.mares.addon;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import com.google.gson.*;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;

/** Bedrock/Gecko format subset: numeric pivots, per-face UVs, rotated cubes, position/rotation keys and Catmull-Rom. */
final class ImportedKaidoModel {
 static final Map<String,ImportedKaidoModel> CACHE=new HashMap<>();
 static final Map<String,Long> RETRY=new HashMap<>();
 static final float[] ZERO={0,0,0};
 static final String[] SIDES={"north","south","west","east","down","up"};
 static final int[][] CORNERS={{0,2,3,1},{5,7,6,4},{4,6,2,0},{1,3,7,5},{4,0,1,5},{2,6,7,3}};
 static final float[][] NORMALS={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
 final boolean hybrid;final float tw,th;final ResourceLocation texture;
 final List<Bone> bones=new ArrayList<>();final Map<String,Bone> named=new HashMap<>();final Map<String,Clip> clips=new HashMap<>();
 static ImportedKaidoModel get(boolean hybrid){
  String key=hybrid?"kaido_hybrid":"kaido_dragon";Minecraft mc=Minecraft.getInstance();
  ImportedKaidoModel cached=CACHE.get(key);if(cached!=null)return cached;
  long now=System.currentTimeMillis();if(RETRY.getOrDefault(key,0L)>now)return null;
  try{ImportedKaidoModel m=new ImportedKaidoModel(key,hybrid);CACHE.put(key,m);NativeBar.LOG.info("Mares loaded imported {} ({} bones, {} clips)",key,m.bones.size(),m.clips.size());return m;}
  catch(IOException|RuntimeException ex){RETRY.put(key,now+5000);NativeBar.LOG.debug("Optional Kaido resources not loaded: {}",key);return null;}
 }
 static JsonObject read(String path)throws IOException{
  ResourceLocation id=new ResourceLocation(Addon.ID,path);
  try(InputStream in=Minecraft.getInstance().getResourceManager().getResource(id).getInputStream();Reader reader=new InputStreamReader(in,StandardCharsets.UTF_8)){
   return new JsonParser().parse(reader).getAsJsonObject();
  }
 }
 ImportedKaidoModel(String key,boolean h)throws IOException{
  hybrid=h;texture=new ResourceLocation(Addon.ID,"textures/entity/"+key+".png");
  JsonObject geo=read("geo/"+key+".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
  JsonObject desc=geo.getAsJsonObject("description");tw=desc.get("texture_width").getAsFloat();th=desc.get("texture_height").getAsFloat();
  for(JsonElement element:geo.getAsJsonArray("bones")){
   JsonObject obj=element.getAsJsonObject();Bone b=new Bone(obj);b.index=bones.size();bones.add(b);named.put(b.name,b);
  }
  for(Bone b:bones){b.parent=b.parentName==null?null:named.get(b.parentName);if(b.parentName!=null&&b.parent==null)throw new IllegalArgumentException("Missing parent");}
  JsonObject anim=read("animations/"+key+".animation.json").getAsJsonObject("animations");
  for(Map.Entry<String,JsonElement> e:anim.entrySet())clips.put(e.getKey().substring(e.getKey().lastIndexOf('.')+1),new Clip(e.getValue().getAsJsonObject()));
  try(InputStream in=Minecraft.getInstance().getResourceManager().getResource(texture).getInputStream()){if(in.read()<0)throw new IOException("Empty texture");}
 }
 static float[] vector(JsonElement e){if(e==null)return ZERO;if(e.isJsonObject())e=e.getAsJsonObject().get("vector");if(e==null||!e.isJsonArray()||e.getAsJsonArray().size()!=3)throw new IllegalArgumentException("Unsupported vector");JsonArray a=e.getAsJsonArray();return new float[]{a.get(0).getAsFloat(),a.get(1).getAsFloat(),a.get(2).getAsFloat()};}
 static float[] mix(float[] a,float[] b,float t){return new float[]{a[0]+(b[0]-a[0])*t,a[1]+(b[1]-a[1])*t,a[2]+(b[2]-a[2])*t};}
 static final class Track{
  final float[] times;final float[][] values;final boolean[] smooth;
  Track(JsonElement src){
   if(src.isJsonArray()){times=new float[]{0};values=new float[][]{vector(src)};smooth=new boolean[]{false};return;}
   TreeMap<Float,JsonElement> sorted=new TreeMap<>();for(Map.Entry<String,JsonElement> e:src.getAsJsonObject().entrySet())sorted.put(Float.parseFloat(e.getKey()),e.getValue());
   times=new float[sorted.size()];values=new float[times.length][];smooth=new boolean[times.length];int i=0;
   for(Map.Entry<Float,JsonElement> e:sorted.entrySet()){times[i]=e.getKey();JsonElement v=e.getValue();values[i]=vector(v);smooth[i]=v.isJsonObject()&&v.getAsJsonObject().has("lerp_mode")&&"catmullrom".equals(v.getAsJsonObject().get("lerp_mode").getAsString());i++;}
  }
  float[] at(float t){
   int n=times.length;if(n==0)return ZERO;if(t<=times[0])return values[0];if(t>=times[n-1])return values[n-1];
   int i=0;while(i+1<n&&times[i+1]<t)i++;float f=(t-times[i])/(times[i+1]-times[i]);
   if(!smooth[i]&&!smooth[i+1])return mix(values[i],values[i+1],f);
   float[] a=values[Math.max(0,i-1)],b=values[i],c=values[i+1],d=values[Math.min(n-1,i+2)],out=new float[3];float f2=f*f,f3=f2*f;
   for(int k=0;k<3;k++)out[k]=.5f*(2*b[k]+(-a[k]+c[k])*f+(2*a[k]-5*b[k]+4*c[k]-d[k])*f2+(-a[k]+3*b[k]-3*c[k]+d[k])*f3);
   return out;
  }
 }
 static final class Channels{Track rot,pos;Channels(JsonObject j){if(j.has("rotation"))rot=new Track(j.get("rotation"));if(j.has("position"))pos=new Track(j.get("position"));}}
 static final class Clip{
  final float length;final boolean loop;final Map<String,Channels> tracks=new HashMap<>();
  Clip(JsonObject obj){length=obj.get("animation_length").getAsFloat();loop=obj.has("loop")&&obj.get("loop").isJsonPrimitive()&&obj.get("loop").getAsJsonPrimitive().isBoolean()&&obj.get("loop").getAsBoolean();for(Map.Entry<String,JsonElement> e:obj.getAsJsonObject("bones").entrySet())tracks.put(e.getKey(),new Channels(e.getValue().getAsJsonObject()));}
  float time(float t){return loop?t%length:Math.max(0,Math.min(length,t));}
  float[] sample(String name,float t,boolean rotation){Channels c=tracks.get(name);Track a=c==null?null:rotation?c.rot:c.pos;return a==null?ZERO:a.at(time(t));}
 }
 static final class Bone{
  final String name,parentName;final float[] pivot,rotation;final List<Cube> cubes=new ArrayList<>();Bone parent;int index;
  Bone(JsonObject o){name=o.get("name").getAsString();parentName=o.has("parent")?o.get("parent").getAsString():null;pivot=vector(o.get("pivot"));rotation=vector(o.get("rotation"));if(o.has("cubes"))for(JsonElement c:o.getAsJsonArray("cubes"))cubes.add(new Cube(c.getAsJsonObject(),pivot));}
 }
 static final class Face{final float u,v,w,h;Face(JsonObject j){JsonArray a=j.getAsJsonArray("uv"),b=j.getAsJsonArray("uv_size");u=a.get(0).getAsFloat();v=a.get(1).getAsFloat();w=b.get(0).getAsFloat();h=b.get(1).getAsFloat();}}
 static final class Cube{
  final float[][] vertices=new float[8][],normals=new float[6][];final Face[] faces=new Face[6];
  Cube(JsonObject j,float[] bone){
   float[] o=vector(j.get("origin")),s=vector(j.get("size")),p=j.has("pivot")?vector(j.get("pivot")):bone,rot=vector(j.get("rotation"));
   Mat m=Mat.transform(p[0]-bone[0],p[1]-bone[1],p[2]-bone[2],rot,1);
   for(int i=0;i<8;i++)vertices[i]=m.point(o[0]+((i&1)!=0?s[0]:0)-p[0],o[1]+((i&2)!=0?s[1]:0)-p[1],o[2]+((i&4)!=0?s[2]:0)-p[2]);
   JsonObject uv=j.getAsJsonObject("uv");
   for(int i=0;i<6;i++){normals[i]=m.normal(NORMALS[i]);if(uv.has(SIDES[i]))faces[i]=new Face(uv.getAsJsonObject(SIDES[i]));}
  }
 }
 /** Affine matrix in model units; bone and cube transforms are independent of render scale. */
 static final class Mat{
  final float[] m;Mat(float[] v){m=v;}
  static Mat transform(float x,float y,float z,float[] r,float sx){
   double a=Math.toRadians(r[0]),b=Math.toRadians(r[1]),c=Math.toRadians(r[2]);float ca=(float)Math.cos(a),sa=(float)Math.sin(a),cb=(float)Math.cos(b),sb=(float)Math.sin(b),cc=(float)Math.cos(c),sc=(float)Math.sin(c);
   return new Mat(new float[]{cc*cb*sx,cc*sb*sa-sc*ca,cc*sb*ca+sc*sa,x,sc*cb*sx,sc*sb*sa+cc*ca,sc*sb*ca-cc*sa,y,-sb*sx,cb*sa,cb*ca,z});
  }
  Mat mul(Mat other){float[] n=new float[12],b=other.m;for(int i=0;i<3;i++){int k=i*4;for(int j=0;j<3;j++)n[k+j]=m[k]*b[j]+m[k+1]*b[j+4]+m[k+2]*b[j+8];n[k+3]=m[k]*b[3]+m[k+1]*b[7]+m[k+2]*b[11]+m[k+3];}return new Mat(n);}
  float[] point(float x,float y,float z){return new float[]{m[0]*x+m[1]*y+m[2]*z+m[3],m[4]*x+m[5]*y+m[6]*z+m[7],m[8]*x+m[9]*y+m[10]*z+m[11]};}
  float y(float[] p){return m[4]*p[0]+m[5]*p[1]+m[6]*p[2]+m[7];}
  float[] normal(float[] p){float x=m[0]*p[0]+m[1]*p[1]+m[2]*p[2],y=m[4]*p[0]+m[5]*p[1]+m[6]*p[2],z=m[8]*p[0]+m[9]*p[1]+m[10]*p[2];float l=(float)Math.sqrt(x*x+y*y+z*z);return l<.0001?new float[]{0,1,0}:new float[]{x/l,y/l,z/l};}
 }
 static final class Playback{
  String action="",clip="";float start=-1,attackStart=-100,prevAttack=0,changed=-100;float[][] previousRot,previousPos,lastRot,lastPos;
 }
 Clip clip(String name){Clip c=clips.get(name);if(c==null)throw new IllegalArgumentException("Missing animation "+name);return c;}
 void draw(MatrixStack stack,IRenderTypeBuffer buffers,int light,float age,float gait,float movement,float yaw,float pitch,boolean air,String action,float attack,float coil,boolean slim,Playback state){
  if(!action.equals(state.action)){state.action=action;state.start=age;}
  if(hybrid&&attack>.02&&state.prevAttack<=.02)state.attackStart=age;state.prevAttack=attack;
  String active=null;float duration=1;
  if("breath".equals(action)){active="boro_breath";duration=24;}
  else if("roar".equals(action)&&!hybrid){active="conqueror_roar";duration=30;}
  else if("dash".equals(action)&&hybrid){active="daiitoku_raimei";duration=14;}
  else if("dash".equals(action)){active="kaifu";duration=14;}
  else if("scales".equals(action)&&!hybrid){active="kaen_daiko";duration=20;}
  else if(hybrid&&age-state.attackStart<16){active="haki_punch";duration=16;}
  float locomotion=Math.max(0,Math.min(1,movement));float idleT=age/20f;
  Clip idle=clip(hybrid?"idle_imperial":"idle_coiled"),move=clip(hybrid?"walk_heavy":"fly");
  float moveT=air?idleT:gait*.12f;
  float blend=hybrid?(air?.15f:locomotion):(air?1:1-coil);
  Clip effect=active==null?null:clip(active);
  float effectT=effect==null?0:Math.max(0,Math.min(effect.length,(age-("haki_punch".equals(active)?state.attackStart:state.start))*effect.length/duration));
  String tag=active==null?"locomotion":active;
  if(!tag.equals(state.clip)){state.previousRot=state.lastRot;state.previousPos=state.lastPos;state.changed=age;state.clip=tag;}
  float fade=Math.max(0,Math.min(1,(age-state.changed)/5f));
  float[][] rotations=new float[bones.size()][],positions=new float[bones.size()][];
  Mat[] transforms=new Mat[bones.size()];
  for(Bone b:bones){
   String name=b.name;float[] rot=mix(idle.sample(name,idleT,true),move.sample(name,moveT,true),blend),pos=mix(idle.sample(name,idleT,false),move.sample(name,moveT,false),blend);
   if(!hybrid&&!air&&name.matches("(front|hind)_leg_.*")){
    float sign=name.contains("left")?1:-1;if(name.startsWith("hind"))sign=-sign;float s=(float)Math.sin(gait+sign*1.57f)*locomotion*(1-coil);rot=rot.clone();rot[0]+=name.endsWith("upper")?s*26:name.endsWith("lower")?Math.max(0,s)*28:-s*12;
   }
   if(!hybrid&&!air&&name.startsWith("body_")&&!name.equals("body_center")&&name.matches("body_[0-9]+")){rot=rot.clone();rot[0]*=.35f+.65f*coil;}
   if(hybrid&&air&&name.startsWith("leg_")){rot=rot.clone();rot[0]+=(name.endsWith("upper")?-12:18);}
   if(effect!=null){Channels c=effect.tracks.get(name);if(c!=null){if(c.rot!=null)rot=effect.sample(name,effectT,true);if(c.pos!=null)pos=effect.sample(name,effectT,false);}}
   if(name.equals("head")&&effect==null){rot=rot.clone();rot[0]+=pitch*.35f;rot[1]-=Math.max(-45,Math.min(45,yaw))*.45f;}
   if(fade<1&&state.previousRot!=null){rot=mix(state.previousRot[b.index],rot,fade);pos=mix(state.previousPos[b.index],pos,fade);}
   rotations[b.index]=rot;positions[b.index]=pos;
  }
  state.lastRot=rotations;state.lastPos=positions;
  for(Bone b:bones)resolve(b,transforms,rotations,positions,slim);
  float floor=hybrid?0:32;
  if(!hybrid&&!air){float min=Float.MAX_VALUE;for(Bone b:bones)if(!b.name.startsWith("cloud"))for(Cube c:b.cubes)for(float[] p:c.vertices)min=Math.min(min,transforms[b.index].y(p));if(min!=Float.MAX_VALUE)floor=min;}
  IVertexBuilder out=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
  for(Bone b:bones)if(air||!b.name.startsWith("cloud"))for(Cube c:b.cubes)emit(stack,out,light,c,transforms[b.index],floor);
 }
 Mat resolve(Bone b,Mat[] mats,float[][] rot,float[][] pos,boolean slim){
  if(mats[b.index]!=null)return mats[b.index];float[] p=b.parent==null?ZERO:b.parent.pivot,a=rot[b.index],v=pos[b.index];float[] r={b.rotation[0]+a[0],b.rotation[1]+a[1],b.rotation[2]+a[2]};
  Mat local=Mat.transform(b.pivot[0]-p[0]+v[0],b.pivot[1]-p[1]+v[1],b.pivot[2]-p[2]+v[2],r,slim&&b.name.matches("arm_.*_upper")?.82f:1);
  return mats[b.index]=b.parent==null?local:resolve(b.parent,mats,rot,pos,slim).mul(local);
 }
 void emit(MatrixStack stack,IVertexBuilder out,int light,Cube cube,Mat mat,float floor){
  float[][] transformed=new float[8][];for(int i=0;i<8;i++){float[] q=cube.vertices[i];transformed[i]=mat.point(q[0],q[1],q[2]);}
  MatrixStack.Entry entry=stack.last();
  for(int i=0;i<6;i++){Face face=cube.faces[i];if(face==null)continue;float[] normal=mat.normal(cube.normals[i]);for(int k=0;k<4;k++){float[] p=transformed[CORNERS[i][k]];float u=(face.u+((k==2||k==3)?face.w:0))/tw,v=(face.v+((k==0||k==3)?face.h:0))/th;
    out.vertex(entry.pose(),p[0]/16,(p[1]-floor)/16,p[2]/16).color(255,255,255,255).uv(u,v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(entry.normal(),normal[0],normal[1],normal[2]).endVertex();
   }}
 }
 void drawBoss(MatrixStack stack,IRenderTypeBuffer buffers,int light,String name,float time,float age,Playback state){
  Clip c=clip(name);if(!name.equals(state.clip)){state.previousRot=state.lastRot;state.previousPos=state.lastPos;state.changed=age;state.clip=name;}
  float fade=Math.max(0,Math.min(1,(age-state.changed)/4f));float[][] rot=new float[bones.size()][],pos=new float[bones.size()][];
  Mat[] mats=new Mat[bones.size()];
  for(Bone b:bones){float[] r=c.sample(b.name,time,true),v=c.sample(b.name,time,false);if(fade<1&&state.previousRot!=null){r=mix(state.previousRot[b.index],r,fade);v=mix(state.previousPos[b.index],v,fade);}rot[b.index]=r;pos[b.index]=v;}
  state.lastRot=rot;state.lastPos=pos;for(Bone b:bones)resolve(b,mats,rot,pos,false);
  IVertexBuilder out=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));for(Bone b:bones)for(Cube cube:b.cubes)emit(stack,out,light,cube,mats[b.index],0);
 }
 void drawHand(MatrixStack stack,IRenderTypeBuffer buffers,int light,boolean left,boolean slim,float swing){
  String name=hybrid?"arm_"+(left?"left":"right")+"_lower":"front_leg_"+(left?"left":"right")+"_lower";
  Bone base=named.get(name);if(base==null)return;IVertexBuilder out=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
  stack.pushPose();stack.scale(slim?.82f:1,1,1);stack.mulPose(Vector3f.XP.rotationDegrees(90+swing*25));
  drawHandBone(stack,out,light,base,Mat.transform(0,0,0,ZERO,1));stack.popPose();
 }
 void drawHandBone(MatrixStack stack,IVertexBuilder out,int light,Bone b,Mat m){
  for(Cube c:b.cubes)emit(stack,out,light,c,m,0);
  for(Bone child:bones)if(child.parent==b&&!child.name.contains("kanabo"))drawHandBone(stack,out,light,child,m.mul(Mat.transform(child.pivot[0]-b.pivot[0],child.pivot[1]-b.pivot[1],child.pivot[2]-b.pivot[2],child.rotation,1)));
 }
}
