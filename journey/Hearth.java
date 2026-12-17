package borya;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.*;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.*;
import net.minecraft.util.*;
import net.minecraft.util.math.RotationAxis;
import java.util.*;

public final class Hearth {
 static final Identifier VIEW=Identifier.of("boryajourney","textures/gui/evening.png");
 static final Identifier BRAND=Identifier.of("boryajourney","summit");
 static void brand(DrawContext c,net.minecraft.client.font.TextRenderer font,int cx,int top,int wide){
  var name=Text.literal("BoryaCraft").styled(t->t.withFont(BRAND));
  var m=c.getMatrices();m.push();m.translate(cx,top,0);
  float unit=wide/155f;m.scale(unit,unit,1);
  m.push();float f=153f/font.getWidth(name);m.scale(f,f,1);
  int x=-font.getWidth(name)/2;
  for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++)c.drawText(font,name,x+dx,dy+1,0x0b192c,false);
  c.drawText(font,name,x,1,0x6699bb,false);c.drawText(font,name,x,0,0xf5fbff,false);m.pop();
  m.translate(0,39,0);m.scale(1.43f,1.43f,1);c.drawCenteredTextWithShadow(font,"Боря • 2.2.0",0,-4,0xffdb91);m.pop();
 }
 static final String[] PAW={"...##.##...","...##.##...",".#.##.##.#.","##.......##","##..###..##",".#.#####.#.","..#######..",".#########.",".#########.","..###.###.."};
 static final String[] GLOBE={"...#####...","..#..#..#..",".#..#.#..#.","#...#.#...#","#..#...#..#","###########","#..#...#..#","#...#.#...#",".#..#.#..#.","..#..#..#..","...#####..."};
 static final String[] HUMAN={"....###....","....###....","...........","###########","...#####...","....###....","....###....","...##.##...","...#...#...","..##...##..",".##.....##."};
 static final String[] PLAY={"##.......","####.....","######...","########.","#########","########.","######...","####.....","##......."};
 static final String[] PARTY={"..##...##..",".####.####.",".####.####.","..##...##..","...........",".####..###.","######.####","######.####","######.####"};
 static final String[] CROWN={".....#.....","#...###...#","##..###..##","###.###.###","###########",".#########.",".#########.","...........",".#########."};
 public static void icon(DrawContext c,String[] shape,int x,int y,int color){
  for(int row=0;row<shape.length;row++){
   int start=-1;var s=shape[row];
   for(int i=0;i<=s.length();i++){
    if(i<s.length()&&s.charAt(i)=='#'){if(start<0)start=i;}
    else if(start>=0){c.fill(x+start,y+row,x+i,y+row+1,color);start=-1;}
   }
  }
 }
 public static void paw(DrawContext c,int x,int y,int color,float angle,float scale){
  var m=c.getMatrices();m.push();m.translate(x,y,0);m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));m.scale(scale,scale,1);icon(c,PAW,-5,-5,color);m.pop();
 }
 record Mark(int x,int y,long when,float turn){}
 final ArrayDeque<Mark> trail=new ArrayDeque<>();
 final Map<ClickableWidget,String> controls=new LinkedHashMap<>();
 int width,height,left,wide,top,step,bh,cx;
 float scale;
 static String key(ClickableWidget w){return w.getMessage().getContent() instanceof TranslatableTextContent tr?tr.getKey():"";}
 public Hearth(TitleScreen screen){
  width=screen.width;height=screen.height;
  wide=Math.clamp((int)(width*.33),138,214);
  step=Math.clamp((int)(height*.104),24,32);bh=step-4;
  scale=Math.min(1.02f,wide/218f);
  left=Math.max(14,(int)(width*.214)-wide/2);
  if(width<375)left=14;
  cx=left+wide/2;scale=Math.min(scale,(cx-6)/128f);
  top=(height-(int)(scale*71)-step*4-18)/2;
  int start=top+(int)(scale*71)+19;
  int half=(wide-4)/2;
  for(var el:screen.children())if(el instanceof ClickableWidget w){
   String k=key(w);int row=switch(k){
    case "menu.singleplayer","menu.playdemo"->0;
    case "menu.multiplayer","menu.resetdemo"->1;
    case "menu.online"->2;
    case "menu.options","menu.quit"->3;
    default->-1;
   };
   if(row>=0)w.setDimensionsAndPosition(row==3?half:wide,bh,left+(k.equals("menu.quit")?half+4:0),start+row*step);
   else if(k.equals("options.language")||k.equals("options.accessibility")||k.startsWith("accessibility.onboarding."))w.setDimensionsAndPosition(20,20,width-(k.equals("options.language")?54:29),9);
   else if(w instanceof PressableTextWidget){w.setPosition(width-w.getWidth()-7,height-14);k="credits";}
   else continue;
   controls.put(w,k);
  }
 }
 public static void tile(DrawContext c,int x,int y,int w,int h,boolean gold,boolean hover){
  int rim=hover?0xffffedaa:gold?0xffefb551:0xff597493;
  c.fill(x+2,y+2,x+w-2,y+h+2,0x990c0908);
  c.fill(x+1,y,x+w-1,y+h,0xff081526);c.fill(x,y+1,x+w,y+h-1,0xff081526);
  c.fill(x+1,y+1,x+w-1,y+h-1,rim);
  c.fillGradient(x+2,y+2,x+w-2,y+h-3,gold?(hover?0xffffe593:0xffffcf70):(hover?0xff366883:0xf7233d56),gold?0xffe99438:(hover?0xff214764:0xf50c1c31));
  c.fill(x+2,y+2,x+w-2,y+3,gold?0xffffedaa:0x42ffdead);
  c.fill(x+1,y+h-3,x+w-1,y+h-1,gold?0xffa65724:0xff0b182c);
 }
 void drawControl(ClickableWidget w,String k,DrawContext c,int mx,int my){
  if(!w.visible)return;
  var font=MinecraftClient.getInstance().textRenderer;
  int x=w.getX(),y=w.getY(),ww=w.getWidth(),h=w.getHeight();
  boolean hover=w.isMouseOver(mx,my)||w.isFocused();
  if(k.equals("credits")){c.drawTextWithShadow(font,w.getMessage(),x,y,hover?0xffdc86:0xd9cbb4);return;}
  boolean main=k.equals("menu.singleplayer")||k.equals("menu.playdemo");
  tile(c,x,y,ww,h,main,hover);
  if(ww==20){
   icon(c,k.equals("options.language")?GLOBE:HUMAN,x+5,y+4,hover?0xffffd477:0xfffcebc9);
   if(hover)c.drawTooltip(font,w.getMessage(),mx,my);
   return;
  }
  boolean full=ww==wide;
  if(full){
   int tint=main?0xff5d300f:0xffffcd79;
   icon(c,main?PLAY:k.equals("menu.online")?CROWN:PARTY,x+9,y+(h-9)/2-1,tint);
   if(hover||main)paw(c,x+ww-14,y+h/2,tint,15,.9f);
  }
  var label=w.getMessage();
  float f=Math.min(1f,(ww-(full?48:7))/(float)Math.max(1,font.getWidth(label)));
  var m=c.getMatrices();m.push();m.translate(x+ww*.5f,y+h*.5f-1,0);m.scale(f,f,1);
  c.drawText(font,label,-font.getWidth(label)/2,-4,!w.active?0x9a8b7d:main?0x351e0c:0xe6f4ff,!main);m.pop();
 }
 public void render(TitleScreen screen,DrawContext c,int mx,int my,float delta,SplashTextRenderer splash){
  int imgW=Math.max(width,(height*16+8)/9),imgH=(imgW*9+15)/16;
  c.drawTexture(VIEW,(int)((width-imgW)*.54),(height-imgH)/2,0,0,imgW,imgH,imgW,imgH);
  // Slow twilight cycle and sparks in the meadow.
  long clock=Util.getMeasuringTimeMs();
  float night=.5f-.5f*(float)Math.cos((clock%120000)*Math.PI/60000);
  c.fillGradient(0,0,width,height,((int)(night*165)<<24)|0x10193f,((int)(night*112)<<24)|0x19142f);
  for(int j=0;j<24;j++){
   int px=(int)(width*(.43+.56*((j*79)%101)/101.)+Math.sin(j*5+clock/1800.)*5);
   int py=(int)(height*(.45+.45*((j*17)%47)/47.)+Math.cos(j*7+clock/1130.)*4);
   int alpha=(int)((.5+.5*Math.sin(j+clock/640.))*(60+175*night));
   c.fill(px-1,py-1,px+2,py+2,(alpha/5<<24)|0xffcd48);
   c.fill(px,py,px+1,py+1,(alpha<<24)|0xffefa4);
  }
  int end=left+wide+50;
  for(int x=0;x<end;x+=3){
   float t=(float)x/end;
   int a=(int)(195*(1-t*t*(3-2*t)));
   c.fill(x,0,x+3,height,(a<<24)|0x08162a);
  }
  c.fillGradient(0,height-42,width,height,0x00140709,0xb0110906);
  var mc=MinecraftClient.getInstance();var font=mc.textRenderer;
  brand(c,font,cx,top-5,wide);
  var m=c.getMatrices();m.push();m.translate(cx+wide*.565,top+wide*.206,0);
  m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-14));
  float pulse=1.03f+.045f*(float)Math.sin(Util.getMeasuringTimeMs()*.005);
  m.scale(pulse,pulse,1);c.drawCenteredTextWithShadow(font,"By GG_godd",0,-4,0xffff59);m.pop();
  int band=top+(int)(scale*71)+4;
  c.fill(left,band,cx-12,band+1,0xaa99d4e6);c.fill(cx+12,band,left+wide,band+1,0xaa99d4e6);
  paw(c,cx,band,0xffa4efed,-12,.95f);
  long time=Util.getMeasuringTimeMs();
  for(int i=0;i<5;i++){
   int ax=width-24-i*15,ay=height-35-(i%2)*10-i*3;
   paw(c,ax+1,ay+1,0x88170706,-55+i*5,.95f);
   paw(c,ax,ay,((int)(155+52*Math.sin(time/550.0+i))<<24)|0xffe3ab,-55+i*5,.95f);
  }
  while(!trail.isEmpty()&&time-trail.peekFirst().when>850)trail.removeFirst();
  Mark last=trail.peekLast();
  if(mx>left+wide+15&&my>36&&my<height-34&&(last==null||Math.hypot(last.x-mx,last.y-my)>26)){
   if(last!=null||mx!=lastX||my!=lastY)trail.add(new Mark(mx,my,time,trail.size()%2==0?18:-18));
   lastX=mx;lastY=my;
  }
  for(var a:trail){int alpha=(int)(175*(1-(time-a.when)/850f));paw(c,a.x,a.y,(alpha<<24)|0xffdf95,a.turn,.95f);}
  for(var e:screen.children())if(e instanceof ClickableWidget w){
   String k=controls.get(w);if(k!=null)drawControl(w,k,c,mx,my);else w.render(c,mx,my,delta);
  }
  c.drawTextWithShadow(font,width<465?"Боря 2.2":"1.21.1  /  Fabric  ·  Боря 2.2",7,height-14,0xf5dfbc);
 }
 int lastX=-1,lastY=-1;
}
