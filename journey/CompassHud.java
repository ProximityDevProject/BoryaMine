package borya;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Util;

final class CompassHud {
 static int mode;
 static String[] d;
 static long updated;
 static void init(){
  var toggle=KeyBindingHelper.registerKeyBinding(new KeyBinding("Боря · Вид панели",79,"McFriend"));
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   if(c.player==null){d=null;Outfit.entity=-1;Outfit.style=0;}
   while(toggle.wasPressed()){mode=(mode+1)%3;ViewPrefs.save();}
  });
  HudRenderCallback.EVENT.register((c,dt)->draw(c));
 }
 static void update(String s){d=s.split("\n",-1);updated=Util.getMeasuringTimeMs();if(d.length>=13){Outfit.entity=val(11);Outfit.style=val(12);}}
 static int val(int i){return Integer.parseInt(d[i]);}
 static void bar(DrawContext c,int x,int y,int w,int v,int max,int col){
  c.fill(x,y,x+w,y+2,0xff35495a);
  if(v>0)c.fill(x,y,x+Math.min(w,w*v/Math.max(1,max)),y+2,col);
 }
 static void draw(DrawContext c){
  var mc=MinecraftClient.getInstance();
  if(d==null||d.length<11||mode==2||mc.currentScreen!=null||mc.options.hudHidden||mc.getDebugHud().shouldShowDebugHud()||mc.player==null||mc.player.isSpectator()||Util.getMeasuringTimeMs()-updated>3800)return;
  var f=mc.textRenderer;var m=c.getMatrices();m.push();
  float k=ViewPrefs.hud/100f;var win=mc.getWindow();
  m.translate(ViewPrefs.corner%2==0?6:win.getScaledWidth()-151*k-6,ViewPrefs.corner<2?6:win.getScaledHeight()-51*k-30,0);m.scale(k,k,1);
  int h=mode==1?19:51;
  boolean alarm=d[3].startsWith("SOS")||val(4)>=0&&val(4)<=5;
  int color=alarm?0xffff8778:0xff8adcd8;
  c.fillGradient(1,0,151,h,0xe719344f,0xea081728);
  c.fill(0,1,2,h-1,color);c.fill(2,0,151,1,0x88669bb6);
  Hearth.paw(c,12,10,0xffffce7b,-10,.9f);
  c.drawTextWithShadow(f,f.trimToWidth("Боря · "+d[1],94),22,5,0xf5fbff);
  c.drawTextWithShadow(f,d[2],145-f.getWidth(d[2]),5,color);
  if(mode==0){
   int[] idx={4,6,7,8},colors={0xfff57a74,0xffffc168,0xff84e5c4,0xffafa3ff};
   String[] names={"HP ","Еда ","Силы ","♥ "};
   for(int a=0;a<4;a++){
    int x=7+a*35,v=val(idx[a]);
    var text=names[a]+(v<0?"—":v);
    m.push();m.translate(x,19,0);float factor=Math.min(.91f,31f/f.getWidth(text));m.scale(factor,factor,1);
    c.drawTextWithShadow(f,text,0,0,colors[a]);m.pop();
    bar(c,x,29,31,v,a==0?val(5):a==3?100:10,colors[a]);
   }
   c.drawTextWithShadow(f,f.trimToWidth(d[3],138),7,36,alarm?0xff997e:0xf4ddae);
   if(val(10)>0)bar(c,7,47,137,val(9),val(10),color);
  }
  m.pop();
 }
}
