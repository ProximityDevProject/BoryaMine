package borya;
import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.*;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

final class Outfit extends FeatureRenderer<WalkerEntity,PlayerEntityModel<WalkerEntity>> {
 static int entity=-1,style;
 static void init(){
  LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type,renderer,helper,context)->{
   if(renderer instanceof BoryaRenderer br)helper.register(new Outfit(br));
  });
 }
 final ModelPart cube;
 Outfit(BoryaRenderer r){
  super(r);var data=new ModelData();
  data.getRoot().addChild("cloth",ModelPartBuilder.create().uv(0,0).cuboid(-.5f,-.5f,-.5f,1,1,1),ModelTransform.NONE);
  cube=TexturedModelData.of(data,4,2).createModel().getChild("cloth");
 }
 void box(MatrixStack m,VertexConsumer v,int light,float x,float y,float z,float w,float h,float depth,int color){
  m.push();m.translate(x/16,y/16,z/16);m.scale(w,h,depth);
  cube.render(m,v,light,OverlayTexture.DEFAULT_UV,0xff000000|color);m.pop();
 }
 public void render(MatrixStack m,VertexConsumerProvider provider,int light,WalkerEntity who,float f,float g,float delta,float time,float yaw,float pitch){
  if(who.getId()!=entity||style==0||who.isInvisible())return;
  var v=provider.getBuffer(RenderLayer.getEntityCutout(Identifier.ofVanilla("textures/block/white_wool.png")));
  m.push();getContextModel().body.rotate(m);
  float z=who.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST).isEmpty()?0:1;
  if(style==3){
   box(m,v,light,0,5,4+z,7,8,4,0x854224);
   box(m,v,light,0,3,6+z,7.3f,3,1,0xcca15a);
   box(m,v,light,0,5,6.6f,2,2,.6f,0xffc247);
   for(int a:new int[]{-1,1})box(m,v,light,2.7f*a,4,0,1.2f,8,5.1f+2*z,0xb36f3e);
  }else if(style==2){
   for(int a:new int[]{-1,1})box(m,v,light,2*a,1.7f,-3-z,3,3,1.7f,0x36bec7);
   box(m,v,light,0,1.7f,-3.6f-z,2,2,1.6f,0xffbc41);
  }else{
   int col=style==1?0xc93b35:0x344c89;
   box(m,v,light,0,1,0,9.3f+2*z,2.5f,6.2f+2*z,col);
   box(m,v,light,-2,4.4f,-2.9f-z,2.3f,5.2f,1,col);
   box(m,v,light,-2,6.7f,-3-z,2.4f,.9f,1.15f,0xffcc66);
   if(style==4){
    box(m,v,light,1.3f,2,-3.3f-z,3,1,.6f,0xffc93a);
    box(m,v,light,1.3f,2,-3.3f-z,1,3,.65f,0xffdc52);
   }
  }
  m.pop();
 }
}
