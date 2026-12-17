package borya;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.codec.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.*;
import net.minecraft.nbt.*;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.text.Text;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.*;
import net.minecraft.item.*;
import net.minecraft.block.*;
import net.minecraft.stat.Stats;
import net.minecraft.particle.ParticleTypes;
import net.donila.friend.entity.*;
import net.donila.friend.task.Уход;
import net.donila.friend.wheel.*;
import java.util.*;
import static net.minecraft.server.command.CommandManager.*;
import com.mojang.brigadier.arguments.StringArgumentType;

public class Journey implements ModInitializer {
 public record Page(String data) implements CustomPayload {
  public static final Id<Page> ID=new Id<>(Identifier.of("mcfriend","journey"));
  static final PacketCodec<RegistryByteBuf,Page> CODEC=PacketCodec.tuple(PacketCodecs.STRING,Page::data,Page::new);
  public Id<Page> getId(){return ID;}
 }
 public record Memo(String data) implements CustomPayload {
  public static final Id<Memo> ID=new Id<>(Identifier.of("mcfriend","memo"));
  static final PacketCodec<RegistryByteBuf,Memo> CODEC=PacketCodec.tuple(PacketCodecs.STRING,Memo::data,Memo::new);
  public Id<Memo> getId(){return ID;}
 }
 static class Book extends PersistentState {
  NbtCompound root;
  Book(NbtCompound n){root=n;}
  static final Type<Book> TYPE=new Type<>(()->new Book(new NbtCompound()),(n,r)->new Book(n),null);
  public NbtCompound writeNbt(NbtCompound n,RegistryWrapper.WrapperLookup r){return n.copyFrom(root);}
 }
 public void onInitialize(){
  Voice.init();
  PayloadTypeRegistry.playC2S().register(Memo.ID,Memo.CODEC);
  ServerPlayNetworking.registerGlobalReceiver(Memo.ID,(packet,ctx)->{
   String content=packet.data();
   if(content.isEmpty()||content.length()>65||content.charAt(0)<'0'||content.charAt(0)>'7'||content.chars().anyMatch(c->Character.isISOControl(c)||c==167))return;
   var life=new Life(ctx.player());
   String value=content.substring(1).strip();char slot=content.charAt(0);
   life.n.putString("memo"+slot,value);
   life.n.putString("date"+slot,value.isBlank()?"":"День "+life.day+" · "+life.p.getBlockPos().toShortString());
   life.page(true);
  });

  ServerLifecycleEvents.SERVER_STARTED.register(s->{
   var world=s.getOverworld();
   var book=world.getPersistentStateManager().getOrCreate(Book.TYPE,"borya_journey");
   if(!book.root.contains("legacy")){
    book.root.putBoolean("legacy",world.getTime()>1200&&java.nio.file.Files.notExists(s.getSavePath(net.minecraft.util.WorldSavePath.ROOT).resolve("data/mcfriend_borya_appeared.dat")));
    book.markDirty();
   }
  });
  net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DAMAGE.register((e,source,base,taken,blocked)->{
   if(!blocked&&taken>0&&e instanceof BoryaEntity&&source.getAttacker() instanceof ServerPlayerEntity player){
    var l=new Life(player);if(l.b==e)l.hurt(true);
   }
  });
  PayloadTypeRegistry.playS2C().register(Page.ID,Page.CODEC);
  CommandRegistrationCallback.EVENT.register((d,r,e)->d.register(literal("bfriend")
   .executes(c->new Life(c.getSource().getPlayerOrThrow()).act("menu"))
   .then(argument("action",StringArgumentType.word()).executes(c->new Life(c.getSource().getPlayerOrThrow()).act(StringArgumentType.getString(c,"action"))))));
  ServerTickEvents.END_SERVER_TICK.register(s->{
   if(s.getTicks()%4==0)for(var player:s.getPlayerManager().getPlayerList())if(player.fallDistance>3&&!player.isSpectator()){
    Life l=new Life(player);if(l.near&&!l.active("hurt")&&l.yes("s7")&&!l.yes("off"))l.buff(StatusEffects.SLOW_FALLING,70);
   }
   if(s.getTicks()%5==0)for(var player:s.getPlayerManager().getPlayerList()){
    if(!player.isAlive()||player.isSpectator())continue;
    var book=s.getOverworld().getPersistentStateManager().getOrCreate(Book.TYPE,"borya_journey");
    boolean building=book.root.getCompound(player.getUuidAsString()).getBoolean("building");
    var playerBook=book.root.getCompound(player.getUuidAsString());
    boolean estate=playerBook.getBoolean("estateRun")&&!playerBook.getBoolean("estatePause");
    if(s.getTicks()%20==0||building||estate||s.getTicks()%10==0&&book.root.getCompound(player.getUuidAsString()).getInt("annex")>0){
     var life=new Life(player);
     if(s.getTicks()%20==0)Companion.tick(life);
     if(Companion.busy(life)&&life.b!=null&&life.near)Companion.claim(life);
     if(building)Lodge.step(life);
     if(estate)life.n.putString("estateWait",new Estate(life).step());
     if(life.i("annex")>0)new Trails(life).build();
     if(s.getTicks()%20==0&&ServerPlayNetworking.canSend(player,Page.ID))life.hud();
    }
   }
   if(s.getTicks()%40==0)for(var p:s.getPlayerManager().getPlayerList())
   if(p.isAlive()&&!p.isSpectator())new Life(p).tick();});
 }
 static final String[] ranks={"Знакомые","Приятели","Друзья","Верные друзья","Лучшие друзья","Семья"};
 static final String[] types={"Следопыт","Соня","Лакомка","Заботливый","Шутник","Садовник","Рудознатец","Тихоня"};
 static final String[] perks={"Садовод","Пастух","Повар","Рыболов","Проводник","Находки","Выносливость","Ловкость","Светлячок","Лекарь"};
 static final String[] hints={"Пересадка зрелых грядок рядом с Борей","Покормить пару животных из ваших запасов","3 пшеницы → хлеб у костра с бонусом","Опыт за улов и удача у воды","Скорость в совместном походе","Опыт за добычу руды вместе","Снижение усталости Бори в пути","Мягкое падение при опасном спуске","Ночное зрение в глубоких пещерах","Восстановление при тяжёлом ранении"};
 static final String[] tasks={"Пройти пешком вместе","Подняться на высоту Y 105","Побывать в трёх биомах","Выловить рыбу","Развести животных","Проплыть вместе","Обменяться с жителем","Спуститься до Y −15","Собрать урожай вместе","Добыть руду вместе","Проплыть на лодке","Посадить саженцы","Применить ножницы","Использовать костёр","Побывать в Нижнем мире","Зачаровать предмет","Найти цветы разных видов","Осмотреть деревню с Борей","Полетать на элитрах","Побывать в Крае"};
 static final int[] goals={180,1,3,3,2,60,3,1,8,12,350,5,3,4,1,1,4,1,300,1};
 static class Life {
  final ServerPlayerEntity p; final ServerWorld w; final BoryaEntity b; final NbtCompound n;
  final long now,day; final boolean near; final int kind;
  Life(ServerPlayerEntity player){
   p=player;w=p.getServerWorld();now=w.getTime();day=w.getTimeOfDay()/24000+1;
   var book=w.getServer().getOverworld().getPersistentStateManager().getOrCreate(Book.TYPE,"borya_journey");
   String key=p.getUuidAsString();if(!book.root.contains(key))book.root.put(key,new NbtCompound());
   n=book.root.getCompound(key);book.markDirty();b=Wheel.ближний(p);
   near=b!=null&&b.distanceTo(p)<24&&!b.погиб()&&!b.вОбмороке()&&!b.isSleeping();
   if(!yes("diary14")){
    n.remove("traditions");n.remove("tradition");n.remove("invitation");
    for(int k=0;k<6;k++)if(n.getString("m"+k).contains("Наша традиция · "))n.putString("m"+k,n.getString("m"+k).replace("Наша традиция · ","Цель · "));
    n.putBoolean("diary14",true);
   }
   if(!n.contains("personality"))n.putInt("personality",Math.floorMod(Long.hashCode(w.getSeed())+p.getUuid().hashCode(),yes("hello")?6:8));
   kind=Math.clamp(i("personality"),0,7);
  }
  int i(String k){return n.getInt(k);}
  boolean yes(String k){return n.getBoolean(k);}
  void add(String k,int x){n.putInt(k,i(k)+x);}
  boolean ready(String k,long delay){
   if(n.contains(k)&&now-n.getLong(k)<delay)return false;
   n.putLong(k,now);return true;
  }
  void say(String s){Voice.play(this,s);p.sendMessage(Text.literal("§6Боря §8› §f"+s),true);}
  void note(String s){
   for(int a=5;a>0;a--)n.putString("m"+a,n.getString("m"+(a-1)));
   n.putString("m0","День "+day+" · "+s);
  }
  void love(int x){
   int old=rank();n.putInt("bond",Math.clamp(i("bond")+x,0,100));
   if(near)b.meters().set("отношения",Math.clamp(b.meters().value("отношения")+x*.05,0,10));
   if(rank()>old){say("Теперь мы — "+ranks[rank()].toLowerCase()+"!");note(ranks[rank()]);}
   if(near&&x>0&&!active("hurt")&&!b.злится())w.spawnParticles(ParticleTypes.HEART,b.getX(),b.getBodyY(1)+.3,b.getZ(),3,.2,.1,.2,0);
  }
  int rank(){return i("bond")/20;}
  int job(){return i("job")-1;}
  static final String[] traits={
   "Раньше замечает угрозы. Любит высоту и новые биомы.",
   "Быстро набирается сил. Не любит работать ночью.",
   "Ценит угощение. Еда и рыбалка поднимают настроение.",
   "Быстрее лечит тебя. Беспокоится, когда ты ранен.",
   "Быстрее мирится. Любит шутки и поездки на лодке.",
   "Чаще пересаживает урожай. Любит ростки и животных.",
   "Любит пещеры. Лучше ищет руду и даёт за неё опыт.",
   "Осторожен. Раньше отступает и ценит поддержку."
  };
  static final String[][] voices={
   {"Давай проверим, что за тем холмом?","Если заблудимся, найдём новую дорогу.","Я запомнил обратный путь по солнцу."},
   {"Тихо тут. Можно я прилягу?","Хочу кровать с видом на закат.","Давай хоть сегодня пораньше домой."},
   {"У нас ещё остался хлеб?","Слышишь? Это у меня в животе.","Как думаешь, рыба любит яблоки?"},
   {"У тебя всё хорошо?","Если станет тяжело, позови меня.","Вместе спокойнее. Не отставай."},
   {"Всё под контролем! Почти.","Я тебя не потерял. Я тебя искал.","Мне кажется, тот куст за нами следит."},
   {"Посадим дуб у входа?","Пахнет землёй. Скоро урожай.","Хочу однажды вырастить целый лес."},
   {"Кажется, за стеной пещера.","Мне нравится, как звенит кирка.","Уголь тоже сокровище, когда темно."},
   {"Давай сначала проверим выход.","Ты слышал шаги?","Я с тобой. Только не спеши."}
  };
  boolean active(String k){return n.getLong(k)>now;}
  void feel(String text,int ticks){n.putString("feeling",text);n.putLong("feelUntil",now+ticks);}
  void speak(String text){
   if(near&&!yes("silent")&&!yes("soft")&&!b.bubble().говорит()&&!Wheel.ждётОтвета(b)){
    b.eyes().глядетьГоловой(p.getEyePos(),28);
    b.bubble().сказать(text,Voice.mood(text));
    n.putLong("voiceUntil",now+38);
   }
   say(text);
  }
  String mood(){
   if(b==null)return "В пути";
   if(b.вОбмороке())return "В обмороке";
   if(b.isSleeping())return "Спит";
   if(b.getHealth()<8)return "Ранен";
   if(b.бежитОтЗлого())return "Испуган";
   if(b.злится()||active("hurt"))return "Обижен";
   if(b.meters().value("сытость")<4)return "Голоден";
   if(b.meters().value("энергия")<3)return "Устал";
   if(kind==3&&p.getHealth()<9)return "Встревожен";
   if(active("feelUntil"))return n.getString("feeling");
   if(b.свояШахта().вПоходе()||b.дрова()!=null)return "Сосредоточен";
   if(w.isThundering())return "Встревожен";
   if(kind==1&&!w.isDay())return "Сонный";
   return rank()>2?"Счастлив":rank()>0?"Доволен":"Любопытен";
  }
  void hurt(boolean hit){
   if(!near||!ready("lastHurt",40))return;
   boolean again=active("hurt");
   int duration=(hit?1600:700)+(again?600:0)+(kind==7?300:kind==4?-200:0);
   n.putLong("hurt",now+duration);n.putLong("space",now+(again?400:120));
   b.обиделсяДо(Math.max(b.обиделсяДо(),now+duration));
   love(hit?(again?-7:-4):-2);note(hit?"Ссора после удара":"Поссорились из-за работы");
   w.spawnParticles(ParticleTypes.ANGRY_VILLAGER,b.getX(),b.getBodyY(1)+.3,b.getZ(),4,.2,.1,.2,0);
   Voice.react(this,net.minecraft.sound.SoundEvents.ENTITY_CAT_HISS);
   say(hit?(again?"Опять?! Дай мне побыть одному.":"Ай! Мне больно. Дай мне немного времени."):"Ты уже просил. Мне тоже нужен отдых.");
  }
  void interact(String a){
   if(!ready("chat",35))return;
   if(active("hurt")||b.злится()){
    if(!a.equals("sorry")){say("Сначала давай помиримся.");return;}
    if(active("space")){say("Я пока не готов. Дай мне ещё "+((n.getLong("space")-now+19)/20)+" с.");return;}
    if(b.замуровал()!=null){say("Освободи мне проход, пожалуйста.");return;}
    n.remove("hurt");b.обиделсяДо(0);feel("С облегчением",800);note("Помирились");
    speak("Ладно. Давай начнём сначала.");return;
   }
   if(a.equals("sorry")){speak("Всё хорошо. Мы же друзья.");return;}
   if(ready("care",9000))love((kind==4&&a.equals("joke"))||(kind==7&&a.equals("calm"))?3:1);
   switch(a){
    case "praise"->{feel("Гордится собой",800);Voice.react(this,Voice.silas);say(rank()<1?"Правда? Я старался.":"Мы с тобой отличная команда!");}
    case "calm"->{feel("Спокоен",1000);Voice.react(this,Voice.purr);say(w.isThundering()?"Я знаю, это просто гром. Посиди со мной.":"Спасибо. С тобой легче.");}
    case "joke"->{feel("Веселится",600);b.eyes().моргнутьСейчас();speak(w.random.nextBoolean()?"Я не потерялся. Изучаю обходные пути!":"Гравий — это песок, который решил стать камнем.");}
    default->{String memory=n.getString("m"+w.random.nextInt(6));speak(!memory.isBlank()&&w.random.nextInt(4)==0?"Помнишь? "+memory:voices[kind][w.random.nextInt(3)]);}
   }
  }
  void celebrate(int j){
   boolean favorite=switch(kind){
    case 0->j==1||j==2;case 1->j==0||j==17;case 2->j==3||j==13;case 3->j==4||j==6;
    case 4->j==10||j==18;case 5->j==8||j==11;case 6->j==7||j==9;default->j==16||j==12;};
   if(near&&!active("hurt")&&!b.злится()){feel(favorite?"В восторге":"Радуется",1200);if(favorite){love(1);speak("Это моё любимое дело! Ещё бы разок.");}}
  }
  String status(){
   if(yes("estateRun"))return Estate.status(this);
   if(i("annex")>0)return "Дом · "+Trails.projects[i("annex")-1]+" "+i("part")+"/4";
   if(yes("building"))return Lodge.progress(this);
   if(b==null)return "Боря далеко";
   var m=b.свояШахта().поход();var r=b.дрова();
   if(m!=null)return "Руда "+m.всего()+"/"+m.норма+" · "+m.шаг;
   if(b.свояШахта().ждётДождя())return "В шахту после дождя";
   if(r!=null)return "Дерево "+r.нарублено+"/"+(r.сколько>0?r.сколько:"…")+" · "+r.шаг;
   if(b.найдиЕды()!=null)return "В поисках еды";
   return b.tasks().now().replace("nothing to do","Отдыхает");
  }
  String reason(String id){
   if(b==null)return "Подойди к Боре.";
   if(id.equals(Wheel.В_ШАХТУ)&&!net.donila.friend.skills.MineProgress.взят("сам"))return "K → Шахта → Сам ходит в шахту. Сначала спуститесь вместе.";
   for(var choice:Wheel.ответы(p,b,null))if(choice.id().equals(id))return choice.можно()?"":choice.почему().isBlank()?"Сейчас нельзя. Проверь R.":choice.почему();
   return "Сейчас недоступно. Проверь ответы в R.";
  }
  void order(String a){
   boolean mine=a.equals("mine")||a.equals("shortmine"),wood=a.equals("wood")||a.equals("logs");
   var m=b.свояШахта().поход();var r=b.дрова();
   if(a.equals("recall")){
    if(m!=null&&p.getUuid().equals(m.чей)){
     if(m.бросил.isEmpty())m.бросил="ты уходишь";
     say("Возвращаюсь, как только выберусь.");return;
    }
    if(r!=null&&p.getUuid().equals(r.чей)){r.бросил="хватит";say("Заканчиваю с деревом.");return;}
    say("Сейчас нет похода за рудой или деревом.");return;
   }
   String cmd=switch(a){case "home"->Wheel.ДОМОЙ;case "follow"->Wheel.ИДИ;case "wood","logs"->Wheel.ДЕРЕВО;case "food"->Wheel.ЕДЫ;case "ore"->Wheel.ОТДАЙ_РУДУ;case "stop"->Wheel.НЕ_ХОДИ;default->Wheel.В_ШАХТУ;};
   boolean labor=mine||wood||a.equals("food");
   if(labor){
    if(i("route")!=0){say("Давай сначала завершим экспедицию.");return;}
    if(active("hurt")||b.злится()){say("Я обижен. Давай сначала поговорим.");return;}
    if(m!=null&&m.идёт()||r!=null&&r.идёт()||b.найдиЕды()!=null||b.свояШахта().ждётДождя()){
     if(!active("pressure"))n.putInt("asks",0);
     n.putLong("pressure",now+400);add("asks",1);
     if(i("asks")>=4){hurt(false);n.putInt("asks",0);}else say("Я уже занят. "+status());
     return;
    }
    if(b.getHealth()<b.getMaxHealth()*(kind==7?.7:.5)||b.meters().value("энергия")<3){say("Дай мне отдохнуть и восстановиться.");return;}
    if(!a.equals("food")&&b.meters().value("сытость")<3){say("Хочу перекусить. Угости меня перед походом.");return;}
    if(kind==1&&!w.isDay()&&!a.equals("food")){say("Уже ночь. Пойдём утром?");return;}
    if(mine&&w.getRegistryKey()!=World.OVERWORLD){say("Свою шахту я копаю в обычном мире.");return;}
   }
   if(wood){String size=Wheel.ДЕРЕВО+":"+ (a.equals("logs")?64:16);if(Wheel.ответы(p,b,null).stream().anyMatch(c->c.id().equals(size)))cmd=size;}
   String why=reason(cmd);if(!why.isBlank()){say(why);return;}
   if(!Wheel.выбрал(p,new WheelPick(cmd,Long.MIN_VALUE))){say("Сейчас не получится. Проверь R.");return;}
   if(!labor)return;
   m=b.свояШахта().поход();r=b.дрова();
   if(mine&&m==null&&b.свояШахта().ждётДождя()){say("Пережду дождь. Потом пойду по обычному плану.");return;}
   if(mine&&m==null||wood&&r==null||a.equals("food")&&b.найдиЕды()==null){say("Пока не вышел. Посмотри, о чём я прошу в R.");return;}
   if(mine&&a.equals("shortmine")&&m.всего()==0){
    m.норма=Math.min(6,m.норма);
    for(int k=0;k<3;k++)m.доля[k]=m.норма/3+(k<m.норма%3?1:0);
   }
   Voice.play(this,mine?"Возьму кирку и поищу руду.":wood?"Схожу за деревом. Скоро вернусь.":"Пойду поищу еды.");
   n.putLong("startTrip",now);n.putString("details","");n.remove("duration");
   n.putString("assignment",mine?"Руда":wood?"Дерево":"Еда");n.putInt("yield",0);n.putInt("asks",0);
   feel("Воодушевлён",320);note("Поручение · "+n.getString("assignment"));say(status());
  }
  String clock(long ticks){
   long seconds=Math.max(0,ticks/20);
   return seconds/60+" мин "+seconds%60+" с";
  }
  String elapsed(){
   if(b!=null&&b.свояШахта().поход()!=null)return clock(now-b.свояШахта().поход().начат);
   return n.contains("startTrip")?clock(now-n.getLong("startTrip")):n.getString("duration");
  }
  String oreList(){
   if(b==null||b.свояШахта().поход()==null)return n.getString("details");
   var m=b.свояШахта().поход();
   var ores=net.donila.friend.task.ПодЗемлёй.Руда.values();
   var values=new StringJoiner(", ");
   for(int a=0;a<ores.length;a++){
    int total=0;for(int j=a;j<m.виды.length;j+=ores.length)total+=m.виды[j];
    if(total>0)values.add(ores[a].метка+" ×"+total);
   }
   return values.length()>0?values.toString():"Пока нет зачётной руды";
  }
  void signal(){
   if(b==null||b.погиб())return;
   if(b.getHealth()>=b.getMaxHealth()*.6){
    if(active("distress")&&b.distanceTo(p)<8){note("Снова в безопасности · "+pos());if(!yes("mute"))say("Мне уже лучше. Спасибо, что рядом.");}
    n.remove("distress");return;
   }
   if(b.getHealth()<=b.getMaxHealth()*.35&&b.distanceTo(p)>=16&&ready("lastAlert",1800)){
    n.putLong("distress",now+1800);n.putString("beacon",pos());note("Нужна помощь · "+pos());
    Voice.play(this,"Я ранен! Помоги мне!");say("§cЯ ранен! §f"+pos()+" · J → Отчёт");
    p.sendMessage(Text.literal("§c! Боря ранен · "+pos()),true);
   }
  }
  void watch(){
   if(b==null)return;
   var m=b.свояШахта().поход();var r=b.дрова();
   String task=n.getString("assignment");
   if(m!=null&&m.идёт()&&p.getUuid().equals(m.чей)&&m.бросил.isEmpty()&&!yes("off")&&
      (b.getHealth()<b.getMaxHealth()*(kind==7?.55:.35)||b.meters().value("энергия")<1.2)){
    m.бросил="устал";note("Возвращение из шахты · "+pos());say("Останавливаю добычу. Пора выбираться.");
   }
   if(task.isBlank())return;
   if(task.equals("Руда")&&m!=null)n.putString("details",oreList());
   if(task.equals("Дерево")&&r!=null)n.putString("details","Срублено брёвен: "+r.нарублено);
   if(task.equals("Руда")&&m!=null&&m.идёт()){n.putInt("yield",m.всего());return;}
   if(task.equals("Дерево")&&r!=null&&r.идёт()){n.putInt("yield",r.нарублено);return;}
   if(task.equals("Еда")&&b.найдиЕды()!=null)return;
   String result=task.equals("Еда")?"Поиск еды завершён":task+" · замечено добытых блоков: "+i("yield");
   n.putString("duration",elapsed());n.remove("startTrip");n.putString("lastReport",result);
   n.remove("assignment");note(result);if(!yes("mute"))say(result);
   if(i("yield")>0)feel("Гордится собой",900);
  }
  String pos(){return b==null?"Вне радиуса 128 блоков":b.getBlockPos().toShortString()+" · "+(int)b.distanceTo(p)+" м";}
  void hud(){
   int j=job();
   String task=active("distress")?"SOS · "+n.getString("beacon"):yes("building")?Lodge.progress(this):yes("estateRun")?Estate.status(this):i("route")>0?Expedition.status(this):j>=0?tasks[j]+" · "+i("progress")+"/"+goals[j]:status();
   if(b==null&&!yes("building")&&!active("distress"))return;
   var msg=String.join("\n","hud",mood(),b==null?"—":(int)b.distanceTo(p)+" м",task,
    b==null?"-1":""+(int)b.getHealth(),b==null?"20":""+(int)b.getMaxHealth(),
    b==null?"-1":""+(int)b.meters().value("сытость"),b==null?"-1":""+(int)b.meters().value("энергия"),
    ""+i("bond"),""+(yes("building")?i("built"):yes("estateRun")?i("estateStep"):j>=0?i("progress"):0),""+(yes("building")?i("total"):yes("estateRun")?i("estateSize"):j>=0?goals[j]:0),""+(b==null?-1:b.getId()),""+Wardrobe.visible(this));
   ServerPlayNetworking.send(p,new Page(msg));
  }
  void page(boolean refresh){
   String bits="";for(int a=0;a<10;a++)bits+=yes("s"+a)?"1":"0";
   int j=job();
   var lines=new ArrayList<>(List.of(types[kind]+" · "+mood(),ranks[rank()]+" · "+i("bond")+"/100",pos(),
    status(),b==null?"—":"Здоровье "+(int)b.getHealth()+"   Еда "+(int)b.meters().value("сытость")+"   Силы "+(int)b.meters().value("энергия"),
    j<0?"Выбери цель на сегодня":tasks[j]+"  "+i("progress")+"/"+goals[j],
    bits,""+i("points"),"Выполнено "+i("done")+" · Вместе "+i("days")+" дн.",yes("mute")?"Вкл. речь":"Тише",yes("off")?"Вкл. помощь":"Выкл. помощь",yes("track")?"Скрыть путь":"Где Боря?",n.getString("base")));
   for(int a=0;a<6;a++)lines.add(n.getString("m"+a));
   lines.add(""+i("cycle"));lines.add(""+j);
   StringBuilder wins=new StringBuilder();for(int a=0;a<tasks.length;a++)wins.append(yes("win"+a)?'1':'0');
   lines.add(wins.toString());
   lines.add(chapter());
   lines.add(traits[kind]);lines.add(reason(Wheel.В_ШАХТУ));
   lines.add(active("hurt")?"Обиду отпустит через "+((n.getLong("hurt")-now+19)/20)+" с":"Зови на работу рядом с Борей");
   lines.add(""+i("master"));lines.add(elapsed());lines.add(oreList());
   lines.add(n.contains("assignment")?"В пути · "+n.getString("assignment"):n.getString("lastReport"));
   lines.add(active("distress")?"Нужна помощь · "+n.getString("beacon"):"Нет сигнала бедствия");
   lines.add(Expedition.status(this));
   lines.add(""+i("route"));
   lines.add(yes("silent")?"Голос · выкл":yes("soft")?"Голос · тихо":"Голос · вкл");
   lines.add(yes("building")?Lodge.progress(this):active("permit")?"Разметка · "+((n.getLong("permit")-now+19)/20)+" с":n.contains("cabin")?"Дом · "+BlockPos.fromLong(n.getLong("cabin")).toShortString():"Нужен ровный участок 9×9");
   lines.add(""+active("permit"));lines.add(""+i("bond"));
   lines.add(b==null?"-1":""+(int)b.getHealth());lines.add(b==null?"20":""+(int)b.getMaxHealth());
   lines.add(b==null?"-1":""+(int)b.meters().value("сытость"));lines.add(b==null?"-1":""+(int)b.meters().value("энергия"));
   lines.add(yes("building")?(yes("paused")?"paused":"building"):"idle");
   new Trails(this).append(lines);Estate.append(this,lines);
   lines.add(""+i("blueprint"));
   lines.add(Supplies.forBook(this,false).lines());
   lines.add(i("estate")>=6?"":Supplies.forBook(this,true).lines());
   lines.add(n.contains("waypoint")?BlockPos.fromLong(n.getLong("waypoint")).toShortString():"Метки нет");
   lines.add(""+Companion.bag(this).getHeldStacks().stream().filter(stack->!stack.isEmpty()).count());
   lines.add(b!=null&&!Companion.free(p,b)?"С другим игроком":"");
   for(int a=4;a<6;a++)lines.add(n.contains("estateAt"+a)?BlockPos.fromLong(n.getLong("estateAt"+a)).toShortString():"");
   lines.add(refresh?"tick":"open");
   if(ServerPlayNetworking.canSend(p,Page.ID))ServerPlayNetworking.send(p,new Page(String.join("\n",lines)));
   else say(pos()+" · "+lines.get(5));
  }
  int act(String a){
   if(a.equals("refresh")){page(true);return 1;}
   if(a.equals("menu")){page(false);return 1;}
   if(!p.isAlive()||p.isSpectator())return 0;
   if(a.equals("design")&&!yes("building")){
    n.putInt("blueprint",(i("blueprint")+1)%3);n.remove("permit");page(false);return 1;
   }
   if(a.equals("bag")){String tip=Companion.command(this,a);if(!tip.isBlank())say(tip);return 1;}
   if(!a.matches("s[0-9]|j[0-9]+|next|mute|voice|master|off|track|base|invite|where|canceltrip")){
    if(b==null||!Companion.claim(this)){say("Боря далеко или занят с другим игроком");return 0;}
   }
   if(a.matches("bedmark|walkmark|markplace|mark|unmark|feedbag|releasecat")){
    if(Companion.busy(this)&&!a.equals("unmark")){say("Сначала закончи стройку");return 0;}
    String tip=Companion.command(this,a);if(!tip.isEmpty())say(tip);return 1;
   }
   if(yes("estateRun")&&Set.of("house","plot","wood","logs","mine","shortmine","home","food","follow","route1","route2","route3","extend0","extend1","extend2").contains(a)){say("Сначала заверши стройку усадьбы.");return 0;}
   if(new Trails(this).handle(a))return 1;
   if(Set.of("mute","off","track").contains(a)){n.putBoolean(a,!yes(a));page(false);return 1;}
   if(yes("building")){
    if(a.equals("pausebuild")){n.putBoolean("paused",!yes("paused"));page(false);return 1;}
    if(a.equals("abortbuild")&&yes("paused")){Lodge.stop(this);say("Остановился. Поставленные блоки оставлю на месте.");page(false);return 1;}
    if(Set.of("wood","logs","mine","shortmine","home","food","follow","route1","route2","route3").contains(a)){say("Сначала надо закончить стройку.");return 0;}
   }

   if(a.equals("voice")){
    if(yes("silent"))n.remove("silent");
    else if(yes("soft")){n.remove("soft");n.putBoolean("silent",true);}
    else n.putBoolean("soft",true);
    if(!yes("silent")){n.remove("voiceUntil");Voice.play(this,"Я здесь! Слышишь меня?");}
    page(false);return 1;
   }
   if(a.equals("canceltrip")){Expedition.finish(this,true);page(false);return 1;}
   if(a.equals("where")){say(pos());return 1;}
   if(a.equals("base")){n.putString("base",p.getBlockPos().toShortString()+" · "+w.getRegistryKey().getValue().getPath());note("Наш лагерь · "+p.getBlockPos().toShortString());page(false);return 1;}
   if(a.matches("s[0-9]")){
    if(!yes(a)&&i("points")>0){add("points",-1);n.putBoolean(a,true);note("Навык · "+perks[a.charAt(1)-48]);}
    page(false);return 1;
   }
   if(a.equals("master")){
    if(i("points")>=2&&i("master")<5){
     add("points",-2);add("master",1);note("Слаженность · "+i("master"));say("Слаженность "+i("master")+"/5. Силы восстанавливаются быстрее!");
    }else say("Для слаженности нужны два очка. Предел — пять уровней.");
    page(false);return 1;
   }
   if(a.equals("next")){n.putInt("cycle",(i("cycle")+1)%5);page(false);return 1;}
   if(a.matches("j[0-9]{1,2}")){
    int j=Integer.parseInt(a.substring(1));if(j>=tasks.length)return 0;
    if(j!=job()){
     n.putInt("job",j+1);n.putInt("progress",0);n.remove("seen");baseline();
     say(tasks[j]+" — договорились!");
    }page(false);return 1;
   }
   if(a.equals("invite")&&!w.getServer().getOverworld().getPersistentStateManager().getOrCreate(Book.TYPE,"borya_journey").root.getBoolean("legacy")){
    say("Позвать можно в старый мир, где раньше не было мода.");return 0;
   }
   if(a.equals("invite")&&w.getServer().isSingleplayer()&&w.getRegistryKey()==World.OVERWORLD&&b==null&&!yes("met")&&!yes("invited")&&w.getTime()>1200){
    for(var world:w.getServer().getWorlds())if(!world.getEntitiesByType(ModEntities.BORYA,e->true).isEmpty()){say("Я уже в этом мире!");return 0;}
    if(!Уход.ушёл(w)&&Появление.появиться(p)!=null){n.putBoolean("invited",true);say("Вот и встретились!");}return 1;
   }
   if(a.equals("recall")&&b!=null){order(a);return 1;}
   if(!near){say("Подойди поближе, когда я проснусь. "+pos());return 0;}
   if((active("hurt")||b.злится())&&Set.of("meal","herd","share","sort","build","plot","house","route1","route2","route3").contains(a)){say("Сначала помиримся?");return 0;}
   switch(a){
    case "praise","calm","sorry","joke","talk"->interact(a);
    case "home","follow","wood","logs","food","stop","mine","shortmine","recall","ore"->order(a);
    case "route1","route2","route3"->Expedition.start(this,a.charAt(5)-48);
    case "plot","house"->Lodge.request(this,a.equals("house"));
    case "sort","build"->camp(a);
    case "meal"->{if(!yes("s2")||!around(Blocks.CAMPFIRE)||p.getInventory().main.stream().filter(s->s.isOf(Items.WHEAT)).mapToInt(ItemStack::getCount).sum()<3){say("Нужны навык повара, костёр рядом и 3 пшеницы.");break;}
     consume(Items.WHEAT,3);give(Items.BREAD,1);p.getHungerManager().add(2,.3f);say("Горячий хлеб и немного на пробу!");}
    case "herd"->herd();
    case "share"->{if(!share())say("Мне тоже нужно оставить немного еды.");}
    case "gift"->{if(active("hurt")||b.злится()){say("Давай сначала помиримся.");break;}var stack=p.getMainHandStack();if(!Set.of(Items.APPLE,Items.BREAD,Items.CARROT,Items.COOKED_COD).contains(stack.getItem())||!ready("gift",6000)){say("Возьми в руку яблоко, хлеб, морковь или жареную треску. Угощай раз в пять минут.");break;}
     stack.decrement(1);b.meters().set("сытость",Math.min(10,b.meters().value("сытость")+3));feel("Благодарен",1000);love(kind==2?4:2);note("Разделили обед");Voice.react(this,Voice.purr);say("М-м, спасибо!");}
    default->say("Я здесь! Нажми J.");
   }
   return 1;
  }
  void camp(String action){
   if(!Companion.allowed(this)||!p.getAbilities().allowModifyWorld||p.isCreative()||b.distanceTo(p)>7){say("Подойди ко мне в режиме выживания.");return;}
   if(!(p.raycast(4.5,1,false) instanceof net.minecraft.util.hit.BlockHitResult hit)||hit.getType()!=net.minecraft.util.hit.HitResult.Type.BLOCK){say("Посмотри на блок в пределах четырёх шагов.");return;}
   var q=hit.getBlockPos();
   if(!w.canPlayerModifyAt(p,q)||p.currentScreenHandler!=p.playerScreenHandler)return;
   if(action.equals("sort")){
    if(!(w.getBlockEntity(q) instanceof net.minecraft.block.entity.BarrelBlockEntity barrel)||!barrel.checkUnlocked(p)||barrel.getLootTable()!=null||w.getBlockState(q).get(BarrelBlock.OPEN)){say("Посмотри на свою закрытую бочку без замка.");return;}
    int moved=0;
    for(int k=9;k<36;k++){
     var stack=p.getInventory().getStack(k);
     if(stack.isEmpty()||!(stack.getItem() instanceof BlockItem)||!stack.getComponentChanges().isEmpty())continue;
     for(int j=0;j<barrel.size();j++){
      var slot=barrel.getStack(j);
      if(!ItemStack.areItemsAndComponentsEqual(stack,slot)||slot.isEmpty())continue;
      int count=Math.min(stack.getCount(),slot.getMaxCount()-slot.getCount());
      if(count<=0)continue;
      slot.increment(count);stack.decrement(count);moved+=count;if(stack.isEmpty())break;
     }
    }
    if(moved>0){barrel.markDirty();p.getInventory().markDirty();p.playerScreenHandler.sendContentUpdates();}
    say("Дополнил стопки в бочке. Перенёс блоков: "+moved);return;
   }
   if(hit.getSide()!=Direction.UP||!w.getBlockState(q).isSideSolidFullSquare(w,q,Direction.UP)){say("Нужна ровная твёрдая поверхность.");return;}
   for(int a=1;a<=3;a++){
    var at=q.up(a);
    if(w.isOutOfHeightLimit(at)||!w.isAir(at)||!w.canPlayerModifyAt(p,at)||!w.getOtherEntities(null,new Box(at)).isEmpty()){say("Оставь три свободных блока над опорой.");return;}
   }
   if(p.getInventory().main.stream().filter(s->s.isOf(Items.OAK_FENCE)).mapToInt(ItemStack::getCount).sum()<2||p.getInventory().main.stream().noneMatch(s->s.isOf(Items.LANTERN))){say("Нужны два дубовых забора и фонарь.");return;}
   for(int a=1;a<=3;a++){
    Block block=a==3?Blocks.LANTERN:Blocks.OAK_FENCE;
    if(!w.setBlockState(q.up(a),net.minecraft.block.Block.postProcessState(block.getDefaultState(),w,q.up(a))))break;
    consume(block.asItem(),1);
    if(a==3){note("Фонарь · "+q.toShortString());speak("Теперь издалека видно дорогу домой!");}
   }
  }
  void give(Item it,int amount){p.getInventory().offerOrDrop(new ItemStack(it,amount));}
  void consume(Item it,int count){for(var s:p.getInventory().main)if(s.isOf(it)){int take=Math.min(count,s.getCount());s.decrement(take);count-=take;if(count==0)return;}}
  boolean around(Block block){for(var q:BlockPos.iterateOutwards(p.getBlockPos(),4,2,4))if(w.getBlockState(q).isOf(block))return true;return false;}
  boolean share(){
   if(b.meters().value("сытость")<5)return false;
   for(int a=0;a<27;a++){var s=b.bag().getStack(a);
    if(s.getCount()>1&&Set.of(Items.BREAD,Items.APPLE,Items.COOKED_BEEF,Items.COOKED_CHICKEN,Items.BAKED_POTATO,Items.COOKED_COD,Items.CARROT).contains(s.getItem())){
     p.getInventory().offerOrDrop(b.bag().removeStack(a,1));say("Держи, у меня есть запас.");return true;
    }
   }return false;
  }
  void herd(){
   if(yes("s1"))for(Item food:List.of(Items.WHEAT,Items.CARROT,Items.WHEAT_SEEDS)){
    if(p.getInventory().main.stream().filter(s->s.isOf(food)).mapToInt(ItemStack::getCount).sum()<2)continue;
    var animals=w.getNonSpectatingEntities(AnimalEntity.class,p.getBoundingBox().expand(5));
    for(var x:animals)if(x.getBreedingAge()==0&&!x.isInLove()&&x.isBreedingItem(new ItemStack(food))&&x.canSee(p))
     for(var y:animals)if(x!=y&&x.getType()==y.getType()&&y.getBreedingAge()==0&&!y.isInLove()&&y.canSee(p)){
      consume(food,2);x.lovePlayer(p);y.lovePlayer(p);say("Пара накормлена!");return;
     }
   }say("Нужны навык пастуха, пара взрослых животных и две порции корма.");
  }
  void farm(){
   if(!Companion.allowed(this)||!w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING))return;
   for(var q:BlockPos.iterateOutwards(b.getBlockPos(),3,1,3)){
    var state=w.getBlockState(q);
    if(!(state.getBlock() instanceof CropBlock c)||!c.isMature(state)||!w.canPlayerModifyAt(p,q))continue;
    Item seed=c.asItem();if(c==Blocks.WHEAT)seed=Items.WHEAT_SEEDS;if(c==Blocks.BEETROOTS)seed=Items.BEETROOT_SEEDS;
    var loot=Block.getDroppedStacks(state,w,q,null,b,ItemStack.EMPTY);
    for(var s:loot)if(s.isOf(seed)&&!s.isEmpty()){
     if(!w.setBlockState(q,c.withAge(0)))return;
     s.decrement(1);for(var item:loot)if(!item.isEmpty())p.getInventory().offerOrDrop(item);
     w.spawnParticles(ParticleTypes.HAPPY_VILLAGER,q.getX()+.5,q.getY()+.5,q.getZ()+.5,4,.2,.1,.2,0);
     if(job()==8)add("progress",1);return;
    }
   }
  }
  int stat(Identifier id){return p.getStatHandler().getStat(Stats.CUSTOM.getOrCreateStat(id));}
  int mined(Block...blocks){int v=0;for(Block block:blocks)v+=p.getStatHandler().getStat(Stats.MINED.getOrCreateStat(block));return v;}
  int used(Item...items){int v=0;for(Item item:items)v+=p.getStatHandler().getStat(Stats.USED.getOrCreateStat(item));return v;}
  int ore(){return mined(Blocks.COAL_ORE,Blocks.IRON_ORE,Blocks.COPPER_ORE,Blocks.DIAMOND_ORE,Blocks.GOLD_ORE,Blocks.DEEPSLATE_IRON_ORE,Blocks.DEEPSLATE_DIAMOND_ORE,Blocks.DEEPSLATE_GOLD_ORE,Blocks.REDSTONE_ORE,Blocks.LAPIS_ORE,Blocks.DEEPSLATE_REDSTONE_ORE,Blocks.DEEPSLATE_LAPIS_ORE);}
  int count(){return switch(job()){
   case 0->stat(Stats.WALK_ONE_CM)+stat(Stats.SPRINT_ONE_CM);
   case 3->stat(Stats.FISH_CAUGHT);case 4->stat(Stats.ANIMALS_BRED);case 5->stat(Stats.SWIM_ONE_CM);
   case 6->stat(Stats.TRADED_WITH_VILLAGER);case 8->mined(Blocks.WHEAT,Blocks.CARROTS,Blocks.POTATOES,Blocks.BEETROOTS);
   case 9->ore();case 10->stat(Stats.BOAT_ONE_CM);
   case 11->used(Items.OAK_SAPLING,Items.BIRCH_SAPLING,Items.SPRUCE_SAPLING,Items.CHERRY_SAPLING,Items.DARK_OAK_SAPLING,Items.JUNGLE_SAPLING,Items.ACACIA_SAPLING);
   case 12->used(Items.SHEARS);case 13->stat(Stats.INTERACT_WITH_CAMPFIRE);
   case 15->stat(Stats.ENCHANT_ITEM);case 18->stat(Stats.AVIATE_ONE_CM);default->0;};}
  void baseline(){n.putInt("before",count());n.putInt("cm",0);}
  void discover(String id){String seen=n.getString("seen");if(!seen.contains("|"+id+"|")){add("progress",1);n.putString("seen",seen+"|"+id+"|");}}
  String chapter(){
   int u=i("unique");
   return u==20?"Легенды · 20/20":u<4?"Первые тропы · "+u+"/4":u<8?"За порогом · "+u+"/8":u<12?"Следопыты · "+u+"/12":u<16?"Дальний путь · "+u+"/16":"Легенды · "+u+"/20";
  }
  void award(){
   String name=chapter().split(" · ")[0];add("unique",1);
   if(i("unique")%4!=0)return;
   Item item=switch(i("unique")){case 4->Items.COMPASS;case 8->Items.SPYGLASS;case 12->Items.SADDLE;case 16->Items.NAME_TAG;default->Items.ELYTRA;};
   var prize=new ItemStack(item);
   prize.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME,Text.literal("§6"+name+" · от Бори"));
   p.getInventory().offerOrDrop(prize);note("★ "+name);say("Глава «"+name+"» пройдена. У меня для тебя подарок!");
  }
  void progress(){
   int j=job();if(j<0)return;
   int v=count(),delta=Math.max(0,v-i("before"));n.putInt("before",v);
   if(!near&&(j==0||j==5||j==8||j==9||j==17))return;
   switch(j){
    case 0,5,10,18->{delta+=i("cm");n.putInt("cm",delta%100);add("progress",delta/100);}
    case 1,7,14,19,17->{if(switch(j){case 1->p.getY()>=105;case 7->p.getY()<=-15;case 14->w.getRegistryKey()==World.NETHER;case 19->w.getRegistryKey()==World.END;default->w.isNearOccupiedPointOfInterest(p.getBlockPos())&&!w.getNonSpectatingEntities(VillagerEntity.class,p.getBoundingBox().expand(24)).isEmpty();})add("progress",1);}
    case 2->w.getBiome(p.getBlockPos()).getKey().ifPresent(k->discover(k.getValue().toString()));
    case 16->{for(var s:p.getInventory().main)if(s.isIn(net.minecraft.registry.tag.ItemTags.SMALL_FLOWERS))discover(s.getItem().toString());}
    default->add("progress",delta);
   }
   if(i("progress")>=goals[j]){
    n.putInt("job",0);add("done",1);note("✓ "+tasks[j]);
    boolean fresh=!yes("win"+j);n.putBoolean("win"+j,true);
    if(fresh){award();celebrate(j);n.putLong("repeat",now);}
    if(fresh||ready("repeat",12000)){
     if(fresh)add("points",1);
     if(near&&!active("hurt")&&!b.злится())love(fresh?6:2);
     p.addExperience(fresh?30:8);give(fresh&&i("unique")%5==0?Items.GOLDEN_APPLE:Items.BREAD,1);
     say("✓ "+tasks[j]+(fresh?"! +1 очко навыков · J":"! +8 опыта и хлеб."));
    }else say("✓ "+tasks[j]+"! За повтор награда раз в 10 минут.");
   }
  }
  void tick(){
   if(b!=null&&!Companion.free(p,b)){progress();return;}
   new Trails(this).tick();
   if(!yes("hello")){n.putBoolean("hello",true);n.putInt("points",2);say("Нажми J — у нас есть планы и два очка навыков!");}
   signal();watch();progress();Expedition.tick(this);Lodge.smoke(this);
   if(active("permit")&&w.getRegistryKey()==World.OVERWORLD&&p.getBlockPos().isWithinDistance(BlockPos.fromLong(n.getLong("site")),12))Lodge.saved(this).preview();
   if(b==null)return;
   if((yes("track")&&!yes("returning"))||active("distress")){
    double angle=Math.atan2(b.getZ()-p.getZ(),b.getX()-p.getX())*180/Math.PI-90-p.getYaw();
    p.sendMessage(Text.literal("§e"+"↑↗→↘↓↙←↖".charAt(Math.floorMod((int)Math.round(angle/45),8))+" Боря · "+pos()),true);
   }
   if(!near)return;
   if(n.contains("away")&&now-n.getLong("away")>12000&&ready("reunion",24000)){
    feel("Соскучился",900);note("Снова вместе · "+pos());if(!yes("mute"))speak("Ты вернулся! У меня столько новостей.");
   }
   n.putLong("away",now);
   if(!yes("met")){n.putBoolean("met",true);note("Встреча · "+pos());}
   if(day>n.getLong("today")){
    n.putLong("today",day);add("days",1);if(!active("hurt")&&!b.злится())love(2);
    if(rank()>0&&!yes("mute"))say("Доброе утро! "+(job()<0?"Загляни в журнал J.":tasks[job()]));
   }
   int fish=stat(Stats.FISH_CAUGHT),ores=ore();
   if(!yes("off")&&n.contains("fish")){
    if(yes("s3")&&fish>i("fish"))p.addExperience(5);
    if((yes("s5")||kind==6)&&ores>i("ores"))p.addExperience(Math.min(5,ores-i("ores")));
   }
   n.putInt("fish",fish);n.putInt("ores",ores);
   if(yes("off"))return;
   if(kind==1&&b.цельХода()==null&&b.meters().value("энергия")<7)b.meters().set("энергия",b.meters().value("энергия")+.018);
   if(active("hurt")||b.злится())return;
   if(p.getHealth()<8&&ready("scared",3600)){feel("Переживает за тебя",460);if(!yes("mute"))speak("Ты ранен! Давай отойдём в укрытие.");}
   if(w.isThundering()&&ready("thunder",12000)){feel(kind==7?"Испуган":"Встревожен",700);if(!yes("mute"))speak(kind==7?"Давай под крышу. Я боюсь грома.":"Гроза. Не стой под деревом!");}
   if(!yes("firstDeep")&&p.getY()<=-15&&w.getRegistryKey()==World.OVERWORLD){
    n.putBoolean("firstDeep",true);note("Впервые на глубине · "+pos());feel(kind==6?"В восторге":"Насторожен",700);
    if(!yes("mute"))speak(kind==6?"Наконец-то глубина! Посмотри, как блестит камень.":"Далеко забрались. Оставим метки на обратный путь?");
   }
   if(!b.свояШахта().вПоходе()&&b.getHealth()<7&&b.дом().дом()!=null&&!b.вПутиДомой()&&ready("retreat",2400)){b.домой();note("Отступление · "+pos());say("Мне надо домой, я ранен.");}
   var goal=b.цельХода();
   if(goal!=null&&!b.свояШахта().вПоходе()&&!b.стоит()&&!b.подЗемлёйКопает()&&!b.isTouchingWater()){
    if(b.getBlockPos().asLong()==n.getLong("last")&&goal.asLong()==n.getLong("target"))add("stuck",1);else n.putInt("stuck",0);
    n.putLong("last",b.getBlockPos().asLong());n.putLong("target",goal.asLong());
    if(i("stuck")>=10&&ready("retry",1200)){b.tasks().прервать(b,"Нет движения");b.stop();n.putInt("stuck",0);note("Путь закрыт · "+pos());if(!yes("mute"))say("Тут не пройти. Попробую иначе.");}
   }else n.putInt("stuck",0);
   if(p.getHungerManager().getFoodLevel()<9&&ready("feed",1200))share();
   if(yes("s0")&&b.distanceTo(p)<8&&ready("farm",kind==5?80:160))farm();
   if(yes("s3")&&p.fishHook!=null)buff(StatusEffects.LUCK,120);
   if(yes("s4")&&p.isSprinting())buff(StatusEffects.SPEED,80);
   if((yes("s6")||i("master")>0)&&b.meters().value("энергия")<7)b.meters().set("энергия",b.meters().value("энергия")+(yes("s6")?.008:0)+i("master")*.001);
   
   if(yes("s8")&&p.getY()<25&&!w.isSkyVisible(p.getBlockPos()))buff(StatusEffects.NIGHT_VISION,320);
   if((yes("s9")||rank()>=4)&&p.getHealth()<=7&&ready("heal",(kind==3?2100:3000)-i("master")*100)){buff(StatusEffects.REGENERATION,200);note("Спасение · "+pos());say("Держись, я рядом!");}
   if(rank()>=2&&p.getAir()<80&&p.isSubmergedInWater()&&ready("air",1800))buff(StatusEffects.WATER_BREATHING,200);
   if(rank()>=3&&p.isOnFire()&&ready("fire",3600))buff(StatusEffects.FIRE_RESISTANCE,140);
   if(rank()==5&&p.getHealth()<5&&ready("shield",4800))buff(StatusEffects.ABSORPTION,400);
   if(!yes("mute")&&now-n.getLong("warn")>1200&&!w.getNonSpectatingEntities(HostileEntity.class,p.getBoundingBox().expand(kind==0?12:8)).stream().filter(e->e.getTarget()==p).toList().isEmpty()){
    feel("Насторожен",340);say("Осторожно, за тобой хвост!");n.putLong("warn",now);
   }
   if(!yes("mute")&&ready("story",9000)&&i("days")>1)speak(w.isRaining()?"Дождь. Может, переждём у костра?":voices[kind][w.random.nextInt(3)]);
  }
  void buff(net.minecraft.registry.entry.RegistryEntry<StatusEffect> effect,int time){p.addStatusEffect(new StatusEffectInstance(effect,time,0,true,false,true));}
 }
}
