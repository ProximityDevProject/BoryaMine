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
  ViewPrefs.load();CompassHud.init();Outfit.init();
  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(CatWindow::icon);
  key=KeyBindingHelper.registerKeyBinding(new KeyBinding("Боря · Дневник",74,"McFriend"));
  ClientTickEvents.END_CLIENT_TICK.register(c->{while(key.wasPressed())if(c.player!=null&&c.currentScreen==null)send("menu");});
  ClientPlayNetworking.registerGlobalReceiver(Journey.Page.ID,(pkt,ctx)->ctx.client().execute(()->{
   if(pkt.data().startsWith("hud\n")){CompassHud.update(pkt.data());return;}
   if(pkt.data().split("\n",-1).length<96)return;
   if(pkt.data().endsWith("\ntick")){
    if(ctx.client().currentScreen instanceof Diary diary){
     String[] next=pkt.data().split("\n",-1);
     if(tab!=11&&(!next[79].equals(diary.d[79])||!next[80].equals(diary.d[80])||!next[45].equals(diary.d[45])||!next[48].equals(diary.d[48])||!next[50].equals(diary.d[50])||!next[41].equals(diary.d[41])||!next[32].equals(diary.d[32])||!next[35].equals(diary.d[35])||!next[24].equals(diary.d[24])))ctx.client().setScreen(new Diary(next));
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
    case "боря найди еду"->"food";case "боря возвращайся"->"recall";case "боря привет"->"talk";case "боря иди сюда"->"walkmark";case "боря это твоя кровать"->"bedmark";case "боря запомни"->"mark";case "боря поставь"->"markplace";case "боря сумка"->"bag";case "боря я голоден"->"share";default->"";};
   if(a.isEmpty())return true;send(a);return false;
  });
 }
 static int slot,category;
 static class Diary extends Screen {
  static final int INK=0x43332a,TEAL=0x225d54,RUST=0x963c2b,FAINT=0x745839;
  static final String[] tabs={"Боря","Цели","Умения","Дела","Память","Поход","Отчёт","Дом","Стиль","Сюжет"};
  static final String[] left={"Мой спутник","План на день","Мои навыки","В дорогу","Наши дни","Вылазки","Полевой отчёт","Дом Бори","Гардероб","Маяки тихой долины","Улучшения","Запись","Усадьба","Дом · запас","Проект · запас","Мой Боря","Оформление"};
  static final String[] right={"Сегодня","Выбор цели","Вместе","Забота","Особые места","В лагере","Вести","Экспедиции","У зеркала","Следующая улика","Материалы","Мои строки","Смета","Материалы","Материалы","Показать","На экране"};
  static final int[] colors={0x38695d,0x965036,0x42587c,0x8c4a49,0x755180,0x355d65,0x78623a,0x865035,0x415381,0x7d3445};
  static final int L=14,R=164,W=124;
  String choice="";
  final Map<Integer,String> drafts=new HashMap<>();
  void keepDraft(){if(edit!=null)drafts.put(slot,edit.getText());}
  String[] d;int x,y,ticks,sheet,chapter=-1;
  net.minecraft.client.gui.widget.TextFieldWidget edit;
  Diary(String[] data){super(Text.literal("Наш дневник"));d=data;}
  public boolean shouldPause(){return false;}
  public void tick(){if(++ticks%60==0)send("refresh");}
  void turn(int target){
   if(target<0||target>=left.length||target==tab)return;
   keepDraft();choice="";sheet=0;tab=target;chapter=-1;edit=null;setFocused(null);clearChildren();init();
   client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.ITEM_BOOK_PAGE_TURN,1f,.5f));
  }
  void save(){
   if(edit!=null&&ClientPlayNetworking.canSend(Journey.Memo.ID))
    ClientPlayNetworking.send(new Journey.Memo(""+slot+edit.getText()));
  }
  public boolean keyPressed(int code,int scan,int mods){
   if(edit!=null&&edit.isFocused()){
    if(code==257||code==335){save();return true;}
    if(code==256){setFocused(null);return true;}
    return super.keyPressed(code,scan,mods);
   }
   if(key.matchesKey(code,scan)){close();return true;}
   if(code==263||code==266||code==262||code==267){turn(tab+(code==263||code==266?-1:1));return true;}
   return super.keyPressed(code,scan,mods);
  }
  static class Bookmark extends ButtonWidget {
   final int shade;
   Bookmark(int x,int y,int w,String label,int shade,PressAction action){
    super(x,y,w,shade==0?16:18,Text.literal(label),action,DEFAULT_NARRATION_SUPPLIER);this.shade=shade;
   }
   protected void renderWidget(DrawContext c,int mx,int my,float delta){
    var font=MinecraftClient.getInstance().textRenderer;
    int x=getX(),y=getY(),w=getWidth(),h=getHeight();
    boolean hot=isHovered()||isFocused();
    if(shade!=0){
     c.fill(x,y+1,x+w,y+h,0xff402721);c.fill(x+1,y,x+w-1,y+h-1,hot?0xffbd703c:0xff000000|shade);
     c.fill(x+2,y+1,x+w-2,y+2,0x65fff8d8);
    }else{
     c.fill(x,y+1,x+w,y+h,hot?0xff8a4c26:0xffb18a57);
     c.fill(x+1,y,x+w-1,y+h-2,hot?0xffffcd71:0xffeed8a6);
     c.fill(x+1,y,x+w-1,y+1,0xffffefc7);
    }
    var txt=getMessage();
    if(txt.getString().startsWith("✓ ")){
     int a=x+4,b=y+h/2;
     c.fill(a,b,a+2,b+2,0xff236348);c.fill(a+2,b+2,a+4,b+4,0xff236348);
     for(int i=0;i<3;i++)c.fill(a+4+i,b-i*2,a+6+i,b+2-i*2,0xff236348);
     txt=Text.literal(txt.getString().substring(2));x+=12;w-=12;
    }
    var m=c.getMatrices();m.push();m.translate(x+w/2,y+h/2-1,0);
    float scale=Math.min(1f,(w-4f)/Math.max(1,font.getWidth(txt)));m.scale(scale,scale,1);
    c.drawText(font,txt,-font.getWidth(txt)/2,-4,shade==0?INK:0xfff9df,false);m.pop();
   }
  }
  void btn(int dx,int dy,int w,String text,String act,String help){
   boolean bookmark=dy<0;
   int t=bookmark?Integer.parseInt(act.substring(1)):0;
   boolean chosen=bookmark&&(tab==t||(tab==10||tab>=12&&tab<=14)&&t==7||tab==11&&t==4||tab>=15&&t==0);
   var btn=new Bookmark(x+dx,y+dy-(chosen?3:0),w,text,bookmark?chosen?0xb76a27:colors[t]:0,v->{
    if(act.equals("panel")){
     close();ClientPlayNetworking.send(new net.donila.friend.okno.ОкноБориОткрыть());return;
    }
    if(act.startsWith("view")||act.equals("sheet")){
     if(act.equals("sheet"))sheet=(sheet+1)%Math.max(1,(materials().length+13)/14);
     else ViewPrefs.change(act.charAt(4)-48);
     setFocused(null);clearChildren();init();return;
    }
    if(act.startsWith("slot")){category=act.charAt(4)-48;setFocused(null);clearChildren();init();return;}
    if(act.startsWith("pick")){choice=act.substring(4);setFocused(null);clearChildren();init();return;}
    if(act.equals("#9")&&tab==9){choice="";chapter=-1;setFocused(null);clearChildren();init();return;}
    if(act.startsWith("#")){turn(Integer.parseInt(act.substring(1)));return;}
    if(act.equals("save")){save();return;}
    if(act.equals("prior")||act.equals("after")){
     keepDraft();slot=Math.floorMod(slot+(act.equals("prior")?-1:1),8);edit.setText(drafts.getOrDefault(slot,d[57+2*slot]));return;
    }
    if(act.equals("backstory")||act.equals("nextstory")){
     choice="";chapter=act.equals("nextstory")&&chapter==5?num(43):Math.clamp(chapter+(act.equals("backstory")?-1:1),0,Math.min(5,num(43)));
     setFocused(null);clearChildren();init();return;
    }
    if(!act.matches("s[0-9]|j[0-9]+|next|voice|canceltrip|master|mute|off|track|base|pausebuild|dress[0-3][0-7]|design|undress|eplot|estart|epause|eabort|wear[0-4]|extend[0-2]|pauseextend|stopextend|investigate|keeper|wanderer"))close();
    send(act);
   });
   if(help!=null)btn.setTooltip(net.minecraft.client.gui.tooltip.Tooltip.of(Text.literal(help)));
   addDrawableChild(btn);
  }
  void full(int side,int dy,String text,String act,String help){btn(side,dy,W,text,act,help);}
  int num(int idx){return Integer.parseInt(d[idx]);}
  String[] materials(){return d[tab==13?88:89].split("[|]");}
  protected void init(){
   x=width/2-150;y=height/2-91;
   for(int t=0;t<tabs.length;t++)btn(1+t*30,-15,29,tabs[t],"#"+t,left[t]);
   if(tab>0)btn(L,172,26,"←","#"+(tab-1),"Назад · ←");
   if(tab<left.length-1)btn(R+W-26,172,26,"→","#"+(tab+1),"Вперёд · →");
   switch(tab){
    case 0->{
     full(L,146,"Панель и сумка","#15","Метки, инвентарь, окно Бори и настройки");
     full(R,83,"Поговорить","talk",null);full(R,102,"Угостить","gift","Яблоко, хлеб, морковь или жареная треска в руке");
     btn(R,121,60,d[11],"track",null);btn(R+64,121,60,"Лагерь","base","Записать координаты текущего места");
     btn(R,140,60,d[9],"mute",null);btn(R+64,140,60,d[10],"off",null);
    }
    case 1->{
     int cycle=num(19);
     for(int a=0;a<4;a++){
      int j=cycle*4+a;
      full(R,32+a*25,(num(20)==j?"› ":d[21].charAt(j)=='1'?"✓ ":"")+Journey.tasks[j]+" · "+Journey.goals[j],"j"+j,Journey.tasks[j]+". При смене цели прогресс сбросится.");
     }
     full(R,140,"Другие цели   "+(cycle+1)+" / 5   ›","next",null);
    }
    case 2->{
     for(int a=0;a<10;a++)full(a%2==0?L:R,44+a/2*21,(d[6].charAt(a)=='1'?"✓ ":"+ ")+Journey.perks[a],"s"+a,Journey.hints[a]);
     full(R,151,"Слаженность · "+d[26]+"/5","master","Цена — 2 очка. Боря медленнее устаёт и раньше сможет снова тебя лечить.");
    }
    case 3->{
     String[] names={"За мной","Домой","Найди еду","За дровами","Не следуй","Поделись едой","Испеки хлеб","Покорми пару","Похвалить","Успокоить","Извиниться","Пошутить"};
     String[] acts="follow home food wood stop share meal herd praise calm sorry joke".split(" ");
     for(int a=0;a<12;a++)full(a<6?L:R,32+a%6*22,names[a],acts[a],null);
    }
    case 4->{full(L,149,"Позвать в старый мир","invite","Только для одиночного мира без встречи с Борей. Сначала сделай копию мира.");full(R,149,"Мои записи","#11",null);}
    case 5->{
     String[] names={"В шахту","Короткий поход","Дрова · 16","Дрова · 64","Вернись","Поделись рудой","Сложи в бочку","Поставь фонарь"};
     String[] actions="mine shortmine wood logs recall ore sort build".split(" ");
     String[] tips={d[24].isEmpty()?"Обычная норма руды по уровню":d[24],d[24].isEmpty()?"До 6 блоков руды, если нет дождя":d[24],"Число зависит от топора","Для хорошего топора. Со слабым инструментом принесёт меньше","Отозвать из шахты или с рубки в радиусе 128 блоков","Передать часть добычи, когда доступно через R","Посмотри на закрытую бочку без замка. Складывает из рюкзака игрока только обычные блоки тех видов, что уже есть внутри. Панель быстрого доступа не затрагивается.","Возьми 2 дубовых забора и фонарь. Посмотри на верх свободного блока рядом."};
     for(int a=0;a<8;a++)full(a<4?L:R,73+a%4*24,names[a],actions[a],tips[a]);
    }
    case 6->{full(L,148,"Дом и экспедиции","#7",null);full(R,148,d[33],"voice","Обычный голос, тихий режим или отключение новых звуков.");}
    case 7->{
     if(!d[41].equals("idle")){
      boolean paused=d[41].equals("paused");
      full(L,76,paused?"Продолжить":"Пауза","pausebuild","Материалы списываются по одному.");
      if(paused)full(L,96,"Отменить стройку","abortbuild","Поставленные блоки останутся. Разметку придётся сделать заново.");
      full(R,91,"К состоянию Бори","#0",null);
     }else{
      full(L,76,"Разметить","plot","Посмотри на землю под ступенькой. Разметка держится минуту. Площадка 9×9.");
      full(L,96,"Построить","house","Проверить материалы и начать стройку. Кровать станет Бориной.");
      if(num(32)==0){
       full(R,76,"Биомы","route1","Посетите два биома и отойдите на 128 блоков. Вернитесь вместе.");
       full(R,96,"Деревня","route2","Найдите жителя в деревне за 96 блоков и вернитесь к старту.");
       full(R,116,"Вершина","route3","Поднимитесь на 32 блока вверх под открытым небом в 96 блоках от старта и вернитесь.");
      }else full(R,96,"Завершить без награды","canceltrip","Остановить экспедицию.");
     }
     full(L,116,"Материалы","#13","Смета с учётом сумки");full(L,144,"Улучшить дом","#10",null);full(R,144,"К отчёту","#6",null);
    }
    case 8->{
     int row=0;
     for(int i=0;i<Wardrobe.names[category].length;i++){
      String name=Wardrobe.names[category][i];if(name.isEmpty())continue;
      int g=Wardrobe.gate[category][i];
      String prefix=i==(num(44)>>(4*category)&15)?"✓ ":d[45].charAt(g)=='0'?"Закрыто · ":"";
      full(L,29+row++*19,prefix+name,"dress"+category+i,Wardrobe.conditions[g]);
     }
     for(int j=0;j<4;j++)full(R,31+21*j,(category==j?"✓ ":"")+Wardrobe.slots[j],"slot"+j,Wardrobe.names[j][num(44)>>(4*j)&15]);
     full(R,147,"Снять всё","undress","Все вещи останутся в гардеробе");
    }
    case 9->{
     if(chapter<0)chapter=num(43);
     if(chapter>0)btn(L,149,58,"Ранее","backstory",null);
     if(chapter<num(43))btn(L+64,149,60,"Дальше","nextstory",null);
     if(chapter==num(43)){
      if(chapter<5)full(R,143,"Исследовать","investigate","Предмет останется у тебя. Боря должен быть рядом.");
      if(chapter==5&&!choice.isEmpty()){
       full(R,122,choice.equals("keeper")?"Стать Хранителем":"Стать Следопытом",choice,"Подтвердить навсегда");
       full(R,143,"Передумать","pick",null);
      }else if(chapter==5){
       full(R,122,"Хранитель","pickkeeper","Окончательный выбор. Хлеб у дома.");
       full(R,143,"Следопыт","pickwanderer","Окончательный выбор. Опыт за экспедиции.");
      }
     }else full(R,143,"К текущей главе","#9",null);
    }
    case 10->{
     if(num(48)==0)for(int j=0;j<3;j++){
      boolean done=d[50].charAt(j)=='1';
      full(L,59+j*26,(done?"✓ ":"")+Trails.projects[j],"extend"+j,done?"Готово":Trails.costs[j]+". Нажми, чтобы начать.");
     }
     else {full(L,98,d[49].equals("На паузе")?"Продолжить":"Пауза","pauseextend","Сохранить ход работ");full(L,119,"Остановить","stopextend","Установленные блоки останутся.");}
     full(L,147,"К дому","#7",null);full(R,147,"Усадьба","#12","Загон, кузница, шахта и большой дом");
    }
    case 12->{
     if(num(79)<6){
      if(d[80].equals("idle")){
       full(L,102,"Разметить здесь","eplot","Смотри вдоль участка. Вход в трёх блоках впереди.");
       full(L,123,"Строить","estart","Спишет еду и прочность. Шахта заменит землю и камень.");
      }else{
       boolean paused=d[80].equals("pause");
       full(L,102,paused?"Продолжить":"Пауза","epause",null);
       if(paused)full(L,123,"Отменить проект","eabort","Уже поставленные блоки останутся. Еда не вернётся.");
      }
      full(R,147,"Материалы","#14","Сумка, рюкзак и остаток работ");
     }
     full(L,147,"К улучшениям","#10",null);
    }
    case 13,14->{
     full(L,147,tab==13?"К дому":"К усадьбе",tab==13?"#7":"#12",null);
     if(materials().length>14)full(R,147,"Далее · "+(sheet+1)+"/"+((materials().length+13)/14),"sheet",null);
     if(tab==13&&d[41].equals("idle"))full(L,124,"Проект · "+new String[]{"Ель","Тёмный дуб","Вишня"}[num(87)],"design","Сменить проект. Прежняя разметка сбросится.");
    }
    case 15->{
     full(L,56,"Окно Бори · H","panel","Открыть исходную панель с видом от лица Бори");
     full(L,77,"Сумка · "+d[91]+" / 9","bag","Припасы для построек и еды");
     full(L,98,"Покормить из сумки","feedbag","Хлеб, жареная треска или лосось");
     full(L,119,"Оформление","#16","Шрифт, размер стопок и HUD");
     full(L,140,"К спутнику","#0",null);
     full(R,56,"Запомнить место","mark","Посмотри на землю не дальше 6 блоков");
     full(R,77,"Иди сюда","walkmark","Идти на указанный блок");
     full(R,98,"Это твоя кровать","bedmark","Посмотри на свободную кровать");
     full(R,119,"Поставь из сумки","markplace","Первая подходящая стопка. Доски, камень, стекло, факел или фонарь.");
     btn(R,140,60,"Снять","unmark","Убрать метку");btn(R+64,140,60,"Передать","releasecat","Освободить Борю для другого игрока");
    }
    case 16->{
     var names=ViewPrefs.labels();for(int i=0;i<8;i++)full(i<4?L:R,40+24*(i%4),names[i],"view"+i,"Нажми для переключения");
     full(L,146,"К панели","#15",null);
    }
    case 11->{
     btn(L,145,57,"Ранее","prior","Черновики хранятся до закрытия дневника.");btn(L+62,145,62,"Дальше","after","Черновики хранятся до закрытия дневника.");
     keepDraft();edit=new net.minecraft.client.gui.widget.TextFieldWidget(textRenderer,x+R+2,y+48,W-5,14,Text.literal("Запись в дневнике"));
     edit.setMaxLength(64);edit.setDrawsBackground(false);edit.setEditableColor(0xfff3cf);edit.setText(drafts.getOrDefault(slot,d[57+slot*2]));
     addDrawableChild(edit);full(R,145,"Сохранить","save","Enter · Пустая строка удалит запись. Хранится в этом мире.");
    }
   }
  }
  void fill(DrawContext c,int a,int b,int w,int h,int color){c.fill(x+a,y+b,x+a+w,y+b+h,color);}
  void text(DrawContext c,int dx,int dy,int w,String s,int color){
   if(s.isEmpty())return;
   var m=c.getMatrices();m.push();m.translate(x+dx,y+dy,0);
   float f=Math.min(ViewPrefs.letters/100f,(float)w/Math.max(1,textRenderer.getWidth(s)));m.scale(f,f,1);
   c.drawText(textRenderer,s,0,0,color,false);m.pop();
  }
  void line(DrawContext c,int side,int dy,String s,int color){text(c,side,dy,W,s,color);}
  void para(DrawContext c,int side,int dy,int limit,String s,int color){
   var rows=textRenderer.wrapLines(Text.literal(s),W);
   float f=Math.min(ViewPrefs.letters/100f,limit/(float)Math.max(1,rows.size()));
   var m=c.getMatrices();m.push();m.translate(x+side,y+dy,0);m.scale(f,f,1);
   if(f!=1)rows=textRenderer.wrapLines(Text.literal(s),(int)(W/f));
   int row=0;for(var txt:rows)c.drawText(textRenderer,txt,0,14*row++,color,false);m.pop();
  }
  void bar(DrawContext c,int dy,String label,int value,int max,int tint){
   line(c,L,dy,label+"   "+(value<0?"—":value+"/"+max),INK);
   fill(c,L,dy+11,W,4,0xffd9c49b);fill(c,L,dy+11,W*Math.clamp(value,0,max)/Math.max(1,max),4,0xff000000|tint);
   for(int a=1;a<10;a++)fill(c,L+W*a/10,dy+11,1,4,0xfffaebc9);
  }
  void paper(DrawContext c){
   fill(c,-6,-5,312,209,0x990c0908);fill(c,-5,-6,310,206,0xff321e18);fill(c,-4,-5,308,204,0xff78412d);
   for(int j=0;j<300;j+=6)fill(c,j,196,3,1,0xffe6ad67);
   fill(c,-1,1,302,194,0xffab774b);fill(c,0,0,300,193,0xffffedc4);fill(c,1,2,298,190,0xffcbb084);
   c.fillGradient(x+2,y,x+298,y+190,0xfffff4d8,0xfff7e6bf);
   for(int j=0;j<12;j++){
    fill(c,149-j,0,1,191,((75-j*6)<<24)|0x704126);
    fill(c,150+j,0,1,191,((95-j*8)<<24)|0x704126);
   }
   fill(c,149,0,1,193,0xff875832);fill(c,151,1,1,187,0x66fff7dd);
   for(int j=7;j<187;j+=19){fill(c,148,j,4,2,0xff825e46);fill(c,147,j,6,1,0xffe4c08c);}
   for(int page=0;page<2;page++){
    int side=page==0?L:R;
    for(int row=0;row<11;row++)fill(c,side-8,28+14*row,W+11,1,0x407499a5);
    fill(c,side-4,5,1,176,0x5bc26b58);fill(c,side,24,W,1,0xffc99363);
    Hearth.paw(c,x+side+5,y+14,0xff994431,-12,.95f);
    text(c,side+15,10,89,page==0?left[tab]:tab==9&&chapter>=6?"Эпилог":right[tab],RUST);
    text(c,side+49,175,48,"— "+(2*tab+page+1)+" —",FAINT);
   }
   fill(c,268,-1,9,20,0xff963a34);fill(c,270,0,1,17,0xffcc7252);
   for(int i=0;i<4;i++){fill(c,268+i,19,1,4-i,0xff963a34);fill(c,276-i,19,1,4-i,0xff963a34);}
  }
  public void render(DrawContext c,int mx,int my,float delta){
   c.fillGradient(0,0,width,height,0x550d1018,0x9a0f0b0c);paper(c);
   switch(tab){
    case 0->{
     c.drawTexture(net.minecraft.util.Identifier.of("boryajourney","face.png"),x+L,y+31,0,0,24,24,24,24);
     text(c,L+29,32,95,d[0],TEAL);text(c,L+29,46,95,d[1],INK);
     bar(c,61,"Здоровье",num(37),num(38),0xb74732);
     bar(c,83,"Сытость",num(39),10,0xc57826);
     bar(c,105,"Силы",num(40),10,0x367466);
     line(c,L,130,d[92].isEmpty()?d[23]:d[92],FAINT);
     line(c,R,32,"День "+d[42]+" · "+d[8].substring(d[8].indexOf("Вместе")),RUST);line(c,R,46,d[3].equals("—")?"Отдыхает":d[3],TEAL);
     line(c,R,60,d[2],INK);line(c,R,72,d[5],FAINT);
    }
    case 1->{para(c,L,32,3,d[5],TEAL);para(c,L,88,3,d[22],INK);para(c,L,130,2,"За четыре разные цели получишь подарок.",FAINT);}
    case 2->{line(c,L,32,"Очки · "+d[7],TEAL);line(c,R,32,"Навык стоит 1 очко",FAINT);line(c,L,151,"Слаженность · 2 очка",RUST);}
    case 3->{}
    case 4->{
     for(int i=0;i<6;i++)for(int col=0;col<2;col++){
      String entry=d[(col==0?13:51)+i];int side=col==0?L:R;int dy=32+18*i;
      if(entry.isBlank()){if(i==0)line(c,side,dy,"Здесь будут воспоминания",FAINT);continue;}
      line(c,side,dy,entry,i==0?TEAL:INK);
      if(mx>=x+side&&mx<x+side+W&&my>=y+dy&&my<y+dy+14)c.drawTooltip(textRenderer,Text.literal(entry),mx,my);
     }
    }
    case 5->{para(c,L,32,3,d[3],TEAL);para(c,R,32,3,d[25],INK);}
    case 6->{
     para(c,L,32,3,d[29].isBlank()?"Поручений ещё не было":d[29],INK);para(c,L,74,2,d[27]+" "+d[3],TEAL);
     para(c,L,102,3,d[28],FAINT);para(c,R,32,3,d[30],d[30].startsWith("Нужна")?RUST:TEAL);
     para(c,R,74,3,d[31],INK);para(c,R,116,2,"Лагерь · "+(d[12].isEmpty()?"не отмечен":d[12]),FAINT);
    }
    case 7->{para(c,L,32,3,d[34],TEAL);para(c,R,32,3,d[31],INK);}
    case 8->{
     para(c,R,117,2,d[47].isBlank()?"Выбери категорию и вещь.":d[47],RUST);
    }
    case 9->{
     line(c,L,32,Trails.titles[chapter],TEAL);para(c,L,46,7,Trails.story[chapter],INK);
     para(c,R,32,6,Trails.goals[chapter],INK);
     if(chapter<num(43)&&chapter<6)line(c,R,119,"Пройдено · "+d[73+chapter],TEAL);
     else if(chapter!=5)para(c,R,116,2,d[47],RUST);
    }
    case 10->{
     line(c,L,32,"У дома · вблизи Бори",TEAL);
     if(num(48)>0){line(c,L,60,Trails.projects[num(48)-1],TEAL);para(c,L,74,3,d[49],RUST);}
     for(int j=0;j<3;j++){line(c,R,32+j*42,Trails.projects[j],TEAL);para(c,R,46+j*42,2,Trails.costs[j],INK);}
     line(c,L,135,d[47],RUST);
    }
    case 12->{
     int j=num(79);
     line(c,L,32,(j==6?"":(j+1)+"/6 · ")+Estate.names[j],TEAL);
     if(j==6){
      para(c,L,60,5,"Все шесть проектов готовы. В гардеробе открыта корона долины.",INK);
      for(int a=0;a<6;a++){line(c,R,32+a*22,Estate.names[a],TEAL);line(c,R,43+a*22,d[a<4?83+a:89+a],INK);}
     }else{
      para(c,L,46,2,d[81],INK);
      para(c,L,74,2,d[82].isBlank()?d[47]:d[82],RUST);
      line(c,R,32,Estate.width[j]+" × "+Estate.length[j]+" · высота "+Estate.height[j],TEAL);
      line(c,R,46,"Хлеб / рыба × "+Supplies.meals[j+1]+(j==0?" + 16 пшеницы":""),INK);
      line(c,R,60,Estate.tools[j],INK);line(c,R,74,"Износ · "+8*(j+2),INK);
      para(c,R,88,4,j==2?"Кот выроет спуск на 8 блоков. Проверь породу под участком.":"Сначала три улучшения. Встань лицом к площадке в 48 блоках от дома.",RUST);
     }
    }
    case 13,14->{
     var rows=materials();if(sheet*14>=rows.length)sheet=0;
     for(int i=0;i<14&&i+sheet*14<rows.length;i++){
      var r=rows[i+sheet*14];if(!r.isEmpty())line(c,i<7?L:R,30+(i%7)*13,r.substring(1),r.startsWith("+")?TEAL:RUST);
     }
     line(c,R,128,"Есть / нужно · с сумкой",FAINT);
     if(tab==14)line(c,L,128,"Запас включён в смету",TEAL);
    }
    case 15->{
     line(c,L,32,d[92].isBlank()?d[0]:d[92],TEAL);line(c,R,32,d[90],RUST);
    }
    case 16->{
     para(c,R,136,2,"Изменения сохраняются на этом устройстве.",TEAL);
    }
    case 11->{
     line(c,L,32,"Лист "+(slot+1)+" из 8",TEAL);line(c,L,46,d[58+2*slot],FAINT);
     para(c,L,60,6,d[57+2*slot].isBlank()?"Пока нет записи.":d[57+2*slot],INK);
     line(c,R,32,edit.getText().length()+" / 64 · "+(edit.getText().equals(d[57+2*slot])?"На листе":"Черновик"),TEAL);
     fill(c,R,45,W,16,0xff453128);para(c,R,74,4,edit.getText(),INK);
     line(c,R,131,"Пустая строка удалит запись",RUST);
    }
   }
   super.render(c,mx,my,delta);
  }
  public void renderBackground(DrawContext c,int x,int y,float delta){}
 }
}
