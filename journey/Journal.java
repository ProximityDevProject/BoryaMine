package borya;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import java.util.*;
public class Journal implements ClientModInitializer {
 static int tab; static KeyBinding key;
 static void send(String a){var p=MinecraftClient.getInstance().player;if(p!=null)p.networkHandler.sendChatCommand("bfriend "+a);}
 public void onInitializeClient(){
  CompassHud.init();
  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(CatWindow::icon);
  key=KeyBindingHelper.registerKeyBinding(new KeyBinding("Боря · Дневник",74,"McFriend"));
  ClientTickEvents.END_CLIENT_TICK.register(c->{while(key.wasPressed())if(c.player!=null&&c.currentScreen==null)send("menu");});
  ClientPlayNetworking.registerGlobalReceiver(Journey.Page.ID,(pkt,ctx)->ctx.client().execute(()->{
   if(pkt.data().startsWith("hud\n")){CompassHud.update(pkt.data());return;}
   if(pkt.data().endsWith("\ntick")){
    if(ctx.client().currentScreen instanceof Diary diary){
     String[] next=pkt.data().split("\n",-1);
     if(!next[41].equals(diary.d[41])||!next[32].equals(diary.d[32])||!next[35].equals(diary.d[35])||!next[24].equals(diary.d[24]))ctx.client().setScreen(new Diary(next));
     else diary.d=next;
    }
    return;
   }
   if(ctx.client().currentScreen==null||ctx.client().currentScreen instanceof Diary||ctx.client().currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen)
    ctx.client().setScreen(new Diary(pkt.data().split("\n",-1)));
  }));
  ClientSendMessageEvents.ALLOW_CHAT.register(msg->{
   String a=switch(msg.toLowerCase(Locale.ROOT).replaceAll("[,.!?]","").trim()){
    case "боря ты где","боря где ты"->"where";case "боря домой","боря пойдём домой"->"home";
    case "боря спасибо","боря молодец"->"praise";case "боря прости"->"sorry";
    case "боря за мной"->"follow";case "боря в шахту","боря сходи в шахту"->"mine";case "боря за деревом","боря добудь дерева"->"wood";
    case "боря найди еду"->"food";case "боря возвращайся"->"recall";case "боря привет"->"talk";case "боря я голоден"->"share";default->"";};
   if(a.isEmpty())return true;send(a);return false;
  });
 }
 static class Diary extends Screen {
  String[] d;int x,y;int ticks;
  public void tick(){if(++ticks%60==0)send("refresh");}
  Diary(String[] data){super(Text.literal("Наш дневник"));d=data;}
  public boolean shouldPause(){return false;}
  public boolean keyPressed(int code,int scan,int mods){
   if(key.matchesKey(code,scan)){close();return true;}
   return super.keyPressed(code,scan,mods);
  }
  static class TabButton extends ButtonWidget {
   final boolean selected;
   TabButton(int x,int y,int w,String label,boolean selected,PressAction action){
    super(x,y,w,18,Text.literal(label),action,DEFAULT_NARRATION_SUPPLIER);this.selected=selected;
   }
   protected void renderWidget(DrawContext c,int mx,int my,float delta){
    var font=MinecraftClient.getInstance().textRenderer;
    Hearth.tile(c,getX(),getY(),getWidth(),18,selected,isHovered()||isFocused());
    var txt=getMessage();var m=c.getMatrices();m.push();m.translate(getX()+getWidth()/2,getY()+8,0);
    float scale=Math.min(1f,(getWidth()-6f)/Math.max(1,font.getWidth(txt)));m.scale(scale,scale,1);
    c.drawText(font,txt,-font.getWidth(txt)/2,-4,selected?0x41200c:0xecfaff,!selected);m.pop();
   }
  }
  void button(int dx,int dy,int w,String text,String act,String help){
   var btn=new TabButton(x+dx,y+dy,w,text,act.equals("#"+tab)||(tab==7&&act.equals("#6")),v->{
    if(act.startsWith("#")){tab=act.charAt(1)-48;clearChildren();init();return;}
    if(!act.matches("s[0-9]|j[0-9]+|next|voice|canceltrip|master|mute|off|track|base|pausebuild"))close();
    send(act);
   });
   if(help!=null)btn.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.literal(help)));
   addDrawableChild(btn);
  }
  protected void init(){
   x=width/2-148;y=height/2-105;
   int t=0;for(String s:List.of("Боря","Цели","Умения","Дела","Память","Поход","Отчёт")){
    button(5+t*41,24,40,s,"#"+t,null);t++;}
   switch(tab){
    case 0->{button(9,148,90,"Поговорить","talk",null);button(102,148,90,"Угостить","gift","Яблоко, хлеб, морковь или жареная треска в руке");button(195,148,90,d[11],"track",null);
     button(9,169,90,d[9],"mute",null);button(102,169,90,d[10],"off",null);button(195,169,90,"Лагерь","base","Записать координаты текущего места");}
    case 1->{int cycle=Integer.parseInt(d[19]);for(int a=0;a<4;a++){
     int j=cycle*4+a;button(10,73+a*22,276,(d[20].equals(""+j)?"§e› ":d[21].charAt(j)=='1'?"§a✓ ":"")+Journey.tasks[j]+" · "+Journey.goals[j],"j"+j,"Выбрать цель. Прогресс другой цели сбросится.");}
     button(10,164,276,"Другие маршруты  "+(cycle+1)+" / 5   ›","next",null);}
    case 2->{button(10,169,276,"Слаженность · "+d[26]+"/5  (цена 2 очка)","master","Расходует два очка. Боря медленнее устаёт и раньше сможет снова тебя лечить.");for(int a=0;a<10;a++)button(10+a%2*140,67+a/2*20,136,(d[6].charAt(a)=='1'?"§a✓ ":"+ ")+Journey.perks[a],"s"+a,Journey.hints[a]);}
    case 3->{String[] names={"За мной","Домой","Найди еду","За дровами","Не следуй","Поделись едой","Испеки хлеб","Покорми пару","Похвалить","Успокоить","Извиниться","Пошутить"};
     String[] acts="follow home food wood stop share meal herd praise calm sorry joke".split(" ");
     for(int a=0;a<12;a++)button(10+a%2*140,51+a/2*23,136,names[a],acts[a],null);}
    case 6->{
     button(10,166,135,"Дом и экспедиции","#7","Разметить дом или выбрать маршрут");
     button(150,166,136,d[33],"voice","Кошачий голос в новых репликах. Обычный, тихий или выключен.");
    }
    case 7->{
     if(d.length>=43&&!d[41].equals("idle")){
      boolean paused=d[41].equals("paused");
      button(10,68,135,paused?"Продолжить":"Пауза","pausebuild","Материалы списываются по одному во время работы.");
      if(paused)button(150,68,136,"Отменить стройку","abortbuild","Поставленные блоки останутся. Разметку придётся сделать заново.");
      else button(150,68,136,"Запасы","supplies","Проверить оставшиеся материалы");
     }else{
     button(10,68,135,"Разметить","plot","Встань перед участком и посмотри на землю. Передняя ступенька появится на выбранном блоке. Разметка держится минуту.");
     button(150,68,136,"Построить","house","Проверить материалы и построить дом на размеченном участке. Кровать станет Бориной.");}
     if(d.length>=43&&!d[41].equals("idle")){button(10,112,276,"К состоянию Бори","#0",null);}else if(d[32].equals("0")){
      button(10,112,89,"Биомы","route1","Посетите два биома и отойдите на 128 блоков от старта. Вернитесь вместе.");
      button(103,112,89,"Деревня","route2","Найдите жителя в деревне за 96 блоков и вернитесь к старту.");
      button(196,112,90,"Вершина","route3","Поднимитесь на 32 блока вверх под открытым небом в 96 блоках от старта и вернитесь.");
     }else button(10,112,276,"Завершить без награды","canceltrip","Остановить текущую экспедицию.");
     button(10,166,135,"Материалы","supplies","Показать список в чате");button(150,166,136,"К отчёту","#6",null);
    }
    case 5->{
     String[] names={"В шахту","Короткий поход","Дрова · 16","Дрова · 64","Вернись","Поделись рудой","Сложи в бочку","Поставь фонарь"};
     String[] actions="mine shortmine wood logs recall ore sort build".split(" ");
     String[] tips={d[24].isEmpty()?"Обычная норма руды по уровню":d[24],d[24].isEmpty()?"До 6 блоков руды, если нет дождя":d[24],"Число зависит от топора","Для хорошего топора. Со слабым инструментом принесёт меньше","Отозвать из шахты или с рубки в радиусе 128 блоков","Передать часть добычи, когда доступно через R","Посмотри на закрытую бочку без замка. Складывает из рюкзака игрока только обычные блоки тех видов, что уже есть внутри. Панель быстрого доступа не затрагивается.","Возьми 2 дубовых забора и фонарь. Посмотри на верх свободного блока рядом."};
     for(int a=0;a<8;a++)button(10+a%2*140,88+a/2*24,136,names[a],actions[a],tips[a]);
    }
    case 4->button(10,167,276,"Позвать в старый мир","invite","Только одиночная игра без встречи. Сначала сделай копию мира. Для миров, в которых раньше не было мода.");
   }
  }
  void meter(DrawContext c,int dx,int dy,int w,int value,int max,int tint){
   int v=Math.clamp(value,0,Math.max(1,max));
   c.fill(x+dx,y+dy,x+dx+w,y+dy+4,0xff2b445d);
   c.fill(x+dx,y+dy,x+dx+w*v/Math.max(1,max),y+dy+4,tint);
   for(int a=1;a<10;a++){int xx=x+dx+w*a/10;c.fill(xx,y+dy,xx+1,y+dy+4,0xff0b192a);}
  }
  void stat(DrawContext c,int dx,String name,int index,int max,int tint){
   int value=Integer.parseInt(d[index]);
   c.drawTextWithShadow(textRenderer,name+" "+(value<0?"—":value+"/"+max),x+dx,y+77,0xe7f6ff);
   meter(c,dx,89,86,value,max,tint);
  }
  void line(DrawContext c,int off,String s,int color){
   float scale=Math.clamp(274f/Math.max(1,textRenderer.getWidth(s)),.8f,1f);
   var m=c.getMatrices();m.push();m.translate(x+11,y+off,0);m.scale(scale,scale,1);
   c.drawTextWithShadow(textRenderer,textRenderer.trimToWidth(s,(int)(274/scale)),0,0,color);m.pop();
  }
  public void render(DrawContext c,int mx,int my,float delta){
   c.fillGradient(0,0,width,height,0x55081625,0x99081226);
   c.fill(x-2,y-2,x+298,y+212,0xff081422);c.fill(x-1,y-1,x+297,y+211,0xff78bdce);
   c.fillGradient(x,y,x+296,y+210,0xff193a55,0xff102238);
   c.fill(x+6,y+46,x+290,y+190,0xff0b192a);
   Hearth.paw(c,x+14,y+11,0xffffce7e,-12,1);
   c.drawTextWithShadow(textRenderer,"НАШ ДНЕВНИК",x+26,y+8,0xffdc92);
   c.drawTextWithShadow(textRenderer,d[8],x+284-textRenderer.getWidth(d[8]),y+8,0xbde8fa);
   int light=0xe7f6ff,green=0x8eebe4;
   if(tab==0){
    if(d.length>=42){
     line(c,54,d[0],green);
     c.drawTextWithShadow(textRenderer,d[1],x+284-textRenderer.getWidth(d[1]),y+54,light);
     meter(c,12,67,272,Integer.parseInt(d[36]),100,0xffffbc50);
     stat(c,12,"Здоровье",37,Integer.parseInt(d[38]),0xffed7961);
     stat(c,105,"Сытость",39,10,0xffffbe60);
     stat(c,198,"Силы",40,10,0xff93d4ac);
    }else{line(c,52,d[0],light);line(c,66,d[1],green);line(c,80,d[4],light);}
    line(c,101,d[3],light);line(c,115,d[2],light);line(c,131,d[5],green);
   }
   if(tab==1)line(c,54,d[5],green);
   if(tab==2)line(c,54,"Свободно очков · "+d[7]+"    /    1 за навык",green);
   if(tab==4){line(c,54,"Лагерь · "+d[12],green);for(int a=0;a<6;a++)line(c,71+15*a,d[13+a],light);}
   if(tab==5){line(c,52,d[3],green);line(c,68,d[25],light);}
   if(tab==6){
    line(c,52,d[30],d[30].startsWith("Нужна")?0xff8575:green);
    line(c,67,d[29].isBlank()?"Поручений ещё не было":d[29],light);
    line(c,82,d[27].isEmpty()?d[3]:d[27]+" · "+d[3],light);
    int dy=98;
    for(var l:textRenderer.wrapLines(Text.literal(d[28]),270)){c.drawTextWithShadow(textRenderer,l,x+11,y+dy,green);dy+=11;if(dy>130)break;}
    line(c,141,d[31],0xffe6a1);
   }
   if(tab==7){
    line(c,51,d[34],green);line(c,95,d[31],0xffe6a1);
    line(c,140,"Вместе · держись ближе 24 блоков",light);
    line(c,152,"После первой ночи откроется следование",light);
   }
   line(c,195,new String[]{d[23],d[22]+" · 4 цели = подарок","Наведи курсор, чтобы узнать эффект","Для просьб подойди к Боре","Последние шесть событий","Условия и материалы · наведи на кнопку","Руда в зачёт · сверх нормы не учитывается","Дом · проверка свободного участка 9×9"}[tab],0x9cbed4);
   super.render(c,mx,my,delta);
  }
  public void renderBackground(DrawContext c,int x,int y,float delta){}
 }
}
