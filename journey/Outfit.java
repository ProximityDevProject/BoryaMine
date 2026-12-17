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
  int neck=style&15,hat=style>>4&15,coat=style>>8&15,pack=style>>12&15;
  if(coat>0&&coat<=5){
   int color=new int[]{0,0x337352,0xb33337,0xf5b52b,0x844022,0x203b70}[coat];
   int trim=coat==2?0xfcebd1:coat==4?0x393038:0xf9cf68;
   box(m,v,light,0,6,0,8.6f+2*z,11.8f,4.6f+2*z,color);
   box(m,v,light,0,10,0,8.8f+2*z,1,4.8f+2*z,trim);
   if(coat==2)for(int y=3;y<=8;y+=3)box(m,v,light,0,y,0,8.8f+2*z,1,4.8f+2*z,trim);
   else if(coat==4){
    box(m,v,light,0,6,-2.5f-z,5,4,.5f,0x522d23);
    for(int a:new int[]{-1,1})box(m,v,light,a*2,2,-2.5f-z,1,4,.4f,trim);
   }else for(int y=3;y<=9;y+=3)box(m,v,light,0,y,-2.5f-z,.8f,.8f,.4f,trim);
   if(coat!=1&&coat!=4)for(int a:new int[]{-1,1}){
    m.pop();m.push();(a<0?getContextModel().rightArm:getContextModel().leftArm).rotate(m);
    box(m,v,light,a,3,0,4.5f+2*z,9.9f,4.5f+2*z,color);
    box(m,v,light,a,8,0,4.6f+2*z,1.3f,4.6f+2*z,trim);
   }
   m.pop();m.push();getContextModel().body.rotate(m);z+=.45f;
  }
  if(pack==1||pack==2){
   int leather=pack==1?0x854224:0x225673;
   box(m,v,light,0,5,4+z,7,pack==1?8:5,4,leather);
   box(m,v,light,0,3,6+z,7.3f,2,1,pack==1?0xcca15a:0xf1dfbb);
   box(m,v,light,0,5,6.6f,2,2,.6f,0xffc247);
   for(int a:new int[]{-1,1})box(m,v,light,2.7f*a,4,0,1,8,5.1f+2*z,leather);
  }else if(pack==3){
   box(m,v,light,0,3,4+z,10,3.8f,3.8f,0x3c8472);
   for(int a:new int[]{-1,1})box(m,v,light,3*a,3,4+z,1,4,4,0xe1b979);
  }
  if(neck==2){
   for(int a:new int[]{-1,1})box(m,v,light,2*a,1.7f,-3-z,3,3,1.7f,0x36bec7);
   box(m,v,light,0,1.7f,-3.6f-z,2,2,1.6f,0xffbc41);
  }else if(neck>0){
   int col=switch(neck){case 1->0xc93b35;case 5->0x34bfa3;case 6->0xac6bd1;case 7->0xe88421;default->0x344c89;};
   box(m,v,light,0,1,0,9.3f+2*z,2.5f,6.2f+2*z,col);
   box(m,v,light,-2,4.4f,-2.9f-z,2.3f,5.2f,1,col);
   box(m,v,light,-2,6.7f,-3-z,2.4f,.9f,1.15f,0xffcc66);
   if(neck==4){
    box(m,v,light,1.3f,2,-3.3f-z,3,1,.6f,0xffc93a);
    box(m,v,light,1.3f,2,-3.3f-z,1,3,.65f,0xffdc52);
   }
  }
  m.pop();

  if(hat==0||hat>6)return;
  m.push();getContextModel().head.rotate(m);
  if(!who.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD).isEmpty())m.translate(0,-.08f,0);
  int color=new int[]{0,0xe8b957,0xbd3742,0x487fb0,0x242135,0xf19622,0xffc639}[hat];
  if(hat==6){
   box(m,v,light,0,-8,0,9,1.6f,9,color);
   for(int x=-4;x<=4;x+=4)for(int z1:new int[]{-4,4})box(m,v,light,x,-9.6f,z1,1.3f,2,1.3f,color);
   box(m,v,light,0,-8.6f,-4.7f,1.8f,1.8f,.6f,0x2cdac1);
  }else{
   float brim=hat==1?13:hat==4?11:9;
   box(m,v,light,0,-8,0,brim,1,brim,color);
   int high=hat==4?6:hat==2?2:3;
   box(m,v,light,hat==2?1:0,-8-high/2f,0,hat==2?9:8,high,8,color);
   box(m,v,light,0,-8.8f,0,8.4f,1,8.4f,hat==3?0xffefcf:hat==4?0xba253e:0x683824);
   if(hat==2)for(int i=0;i<3;i++)box(m,v,light,3+i,-10-i,-2,1.5f,2,1,0xfcde90);
   if(hat==3)box(m,v,light,0,-12,0,2.5f,2.5f,2.5f,0xffefcf);
   if(hat==5){
    box(m,v,light,0,-9,-4.6f,3,3,1,0x443630);
    box(m,v,0xf000f0,0,-9,-5.3f,2,2,.6f,0xffeda1);
   }
  }
  m.pop();
 }
}
