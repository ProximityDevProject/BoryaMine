package borya;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.enums.BedPart;
import net.minecraft.item.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import static net.minecraft.block.Blocks.*;

final class Trails {
 static final String[] titles={"Алый лепесток","Чернила реки","Высокий берег","Звук в камне","Свет в окне","Две дороги","Хранитель","Следопыт"};
 static final String[] story={
  "В переплёте застрял рыжий волосок и отпечаток лапы. Боря узнал запах мака. Такие цветы росли у старой переправы.",
  "На лепестке проступило имя — Искра. Рыжая кошка носила письма через реку. На обороте осталась половина карты.",
  "У воды на бумаге проявились три точки. Смотрители зажигали фонари, чтобы путники видели отмель с высокого берега.",
  "Стрелка дрогнула над пропастью. Боря вспомнил звон под скалой. Искра прятала записки в полых кристаллах.",
  "В аметисте отозвался голос реки. В ночь паводка Искра сняла последний фонарь и ушла с ним через лес.",
  "Искра вела за собой тех, кто отстал. На карте остались два знака. Огонёк у двери или след на тропе? Реши, что беречь.",
  "Вы зажгли свет для тех, кто ищет дорогу домой. По утрам у порога видны маленькие следы. Рыжий волосок остался в книге.",
  "Вы вышили на шарфе знак переправы. На другом берегу кто-то ответил тремя вспышками. Теперь и вы носите свет в дорогу."
 };
 static final String[] goals={
  "Покажи Боре мак. Возьми его в основную руку и нажми «Исследовать».",
  "У открытой воды покажи лист бумаги. Подойди к воде на два блока.",
  "С компасом поднимись под открытое небо на Y 95 или выше.",
  "Спустись на Y 32 или ниже с осколком аметиста в руке.",
  "С заката до рассвета принеси фонарь к кровати в доме Бори. Построй дом во вкладке «Дом».",
  "Выбор навсегда. Хранитель получает хлеб у дома, Следопыт — опыт за экспедиции.",
  "С золотым шарфом заходи домой за хлебом раз в игровой день.",
  "С золотым шарфом завершай экспедиции. Дополнительные 12 опыта раз в игровой день."
 };
 static final String[] clothes={"Без украшений","Алый шарф","Морской бант","Походный ранец","Золотая звезда"};
 static final String[] locks={"Снять аксессуар","После первой главы","После второй главы","Заверши экспедицию","После финала истории"};
 static final String[] projects={"Кладовая","Сад","Мастерская"};
 static final String[] costs={"2 булыжника, бочка, фонарь","2 булыжника, компостер, дубовые листья","2 булыжника, стол кузнеца, фонарь"};
 static final Block[][] stations={{COBBLESTONE,BARREL,COBBLESTONE,LANTERN},{COBBLESTONE,COMPOSTER,COBBLESTONE,OAK_LEAVES},{COBBLESTONE,SMITHING_TABLE,COBBLESTONE,LANTERN}};
 final Journey.Life l;
 Trails(Journey.Life life){l=life;}
 int chapter(){return Math.clamp(l.i("legend"),0,7);}
 boolean unlocked(int id){return switch(id){case 0->true;case 1,2->chapter()>=id;case 3->l.i("trips")>0;case 4->chapter()>=6;default->false;};}
 boolean nearby(){return l.near&&l.b.distanceTo(l.p)<9&&!l.b.злится()&&!l.active("hurt")&&!l.b.бежитОтЗлого();}
 boolean home(){
  if(!l.n.contains("cabin")||l.w.getRegistryKey()!=World.OVERWORLD)return false;
  var q=BlockPos.fromLong(l.n.getLong("cabin"));
  if(!q.isWithinDistance(l.p.getPos(),14)||!l.w.isChunkLoaded(q))return false;
  var s=l.w.getBlockState(q);
  return s.getBlock() instanceof BedBlock&&s.get(BedBlock.PART)==BedPart.HEAD;
 }
 void archive(String text){
  for(int j=5;j>0;j--)l.n.putString("kept"+j,l.n.getString("kept"+(j-1)));
  l.n.putString("kept0","День "+l.day+" · "+text+" · "+l.p.getBlockPos().toShortString());
  l.note(text);
 }
 void remember(String id,String event,String reply){
  var q=l.p.getBlockPos();var n=l.n;
  if(!n.contains("place"+id)){
   n.putLong("place"+id,q.asLong());n.putLong("when"+id,l.day);archive(event);
  }else if(l.day>n.getLong("when"+id)&&BlockPos.fromLong(n.getLong("place"+id)).isWithinDistance(q,9)&&l.ready("nostalgia",6000)){
   n.putLong("when"+id,l.day);
   l.feel("Вспоминает",300);
   if(!l.yes("mute"))l.speak(reply);
  }
 }
 void tick(){
  if(Companion.busy(l)||!nearby()||l.w.getRegistryKey()!=World.OVERWORLD||l.yes("building")||l.b.свояШахта().вПоходе()||l.b.дрова()!=null)return;
  var p=l.p;var b=l.b;
  remember("first","Наша встреча","Вот тут мы впервые встретились. Я тогда боялся подойти.");
  if(l.yes("off"))return;
  if(p.getY()>=95&&l.w.isSkyVisible(p.getBlockPos()))remember("peak","Вид с вершины","С этой высоты я впервые увидел нашу тропу.");
  if(home()){
   remember("porch","У нашего порога","Помнишь, как ставили первый фонарь?");
   if(chapter()==6&&l.i("outfit")==4&&l.ready("loaf",24000)){
    l.give(Items.BREAD,1);l.note("Хлеб Хранителя");
   }
  }
  if(b.getHealth()<8||b.getTarget()!=null||b.isTouchingWater()||l.active("habitUntil"))return;
  var stack=p.getMainHandStack();
  String habit="";
  if(stack.isOf(Items.STRING)&&b.distanceTo(p)<5&&b.isOnGround()){
   habit="Ловит нитку";b.eyes().глядетьГоловой(p.getEyePos(),32);b.swingHand(Hand.MAIN_HAND);
   b.setVelocity(0,.29,0);b.velocityModified=true;
  }else if(stack.isIn(net.minecraft.registry.tag.ItemTags.SMALL_FLOWERS)&&b.distanceTo(p)<5){
   habit="Нюхает цветок";b.eyes().глядетьГоловой(p.getEyePos().add(0,-.55,0),45);
   l.w.spawnParticles(ParticleTypes.HAPPY_VILLAGER,b.getX(),b.getEyeY(),b.getZ(),4,.24,.13,.24,.01);
  }else if(stack.isOf(Items.COD)||stack.isOf(Items.SALMON)){
   habit="Просит рыбку";b.eyes().глядетьГоловой(p.getEyePos(),40);Voice.react(l,Voice.silas);
  }else if(b.цельХода()==null&&l.w.isDay()&&!l.w.isRaining()&&l.w.isSkyVisible(b.getBlockPos())&&l.w.random.nextInt(18)==0){
   habit="Греется на солнце";b.eyes().моргнутьСейчас();Voice.react(l,Voice.purr);
   b.meters().set("энергия",Math.min(10,b.meters().value("энергия")+.15));
  }
  if(!habit.isEmpty()){
   l.n.putLong("habitUntil",l.now+600);l.feel(habit,160);l.n.putString("lastHabit",habit);
   if(!l.yes("seen"+habit)){l.n.putBoolean("seen"+habit,true);archive(habit);}
  }
 }
 boolean water(){
  var pos=l.p.getBlockPos();
  for(var q:BlockPos.iterate(pos.add(-2,-2,-2),pos.add(2,1,2)))
   if(l.w.getBlockState(q).isOf(WATER)&&l.w.isAir(q.up()))return true;
  return false;
 }
 String investigate(String action){
  int ch=chapter();
  if(ch>=6)return "История завершена.";
  boolean asleep=ch==4&&l.b!=null&&l.b.isSleeping()&&!l.b.погиб()&&!l.b.вОбмороке()&&l.b.distanceTo(l.p)<9;
  if(l.w.getRegistryKey()!=World.OVERWORLD||(!nearby()&&!asleep))return "Подойди к Боре в обычном мире.";
  var q=l.p.getBlockPos();var hand=l.p.getMainHandStack();
  boolean ok=switch(ch){
   case 0->hand.isOf(Items.POPPY);
   case 1->hand.isOf(Items.PAPER)&&water();
   case 2->hand.isOf(Items.COMPASS)&&q.getY()>=95&&l.w.isSkyVisible(q)&&l.b.getY()>=90;
   case 3->hand.isOf(Items.AMETHYST_SHARD)&&q.getY()<=32&&l.b.getY()<=37;
   case 4->hand.isOf(Items.LANTERN)&&home()&&l.w.getTimeOfDay()%24000>=11000&&l.w.getTimeOfDay()%24000<23000;
   default->action.equals("keeper")||action.equals("wanderer");
  };
  if(!ok||ch<5&&!action.equals("investigate"))return goals[ch];
  int next=ch==5&&action.equals("wanderer")?7:ch+1;
  l.n.putInt("legend",next);l.n.putLong("stamp"+ch,q.asLong());
  archive("Глава · "+titles[ch]);l.love(2);l.p.addExperience(ch==5?35:8);
  if(ch==5){Wardrobe.look(l);l.n.putInt("outfit",4);l.feel("Гордится тобой",1600);}
  l.w.spawnParticles(ParticleTypes.END_ROD,l.b.getX(),l.b.getY()+1,l.b.getZ(),20,.45,.6,.45,.025);
  return "Открыто · "+titles[next];
 }
 BlockPos spot(int id,int k){
  var head=BlockPos.fromLong(l.n.getLong("cabin"));
  var in=l.w.getBlockState(head).get(BedBlock.FACING);
  int side=id==2?1:-1,z=id==0?1:id==1?4:2;
  return head.offset(in.rotateYClockwise(),side*5+2).offset(in,z-5+k/2).up(k%2-1);
 }
 String blocked(BlockPos q){
  if(!l.w.isChunkLoaded(q)||l.w.isOutOfHeightLimit(q)||!l.w.getWorldBorder().contains(q)||!l.w.canPlayerModifyAt(l.p,q)||!l.w.isAir(q))return "Освободи "+q.toShortString();
  if(!l.w.getOtherEntities(null,new Box(q),e->!e.isSpectator()).isEmpty())return "Отойди от "+q.toShortString();
  return "";
 }
 boolean safe(){return home()&&nearby()&&Companion.allowed(l)&&l.p.getAbilities().allowModifyWorld&&!l.yes("building")&&l.b.дрова()==null&&!l.b.свояШахта().вПоходе();}
 String start(int id){
  if(!safe())return "Нужны дом, Боря и свободный участок рядом.";
  if(l.i("annex")!=0||l.yes("upgrade"+id))return "Улучшение уже начато или готово.";
  for(int k=0;k<4;k++){
   var q=spot(id,k);String error=blocked(q);if(!error.isEmpty())return error;
   if(k%2==0&&!l.w.getBlockState(q.down()).isSideSolidFullSquare(l.w,q.down(),Direction.UP))return "Нужна опора · "+q.down().toShortString();
  }
  l.n.remove("annexPaused");l.n.putInt("annex",id+1);l.n.putInt("part",0);l.n.putString("upgradeWait","");
  l.n.putInt("annexDir",l.w.getBlockState(BlockPos.fromLong(l.n.getLong("cabin"))).get(BedBlock.FACING).getHorizontal());
  return "Начинаю · "+projects[id];
 }
 void build(){
  int id=l.i("annex")-1;if(id<0||id>=stations.length)return;
  if(l.yes("annexPaused"))return;
  if(!safe()){l.n.putString("upgradeWait","Жду у дома");return;}
  if(l.n.getInt("annexDir")!=l.w.getBlockState(BlockPos.fromLong(l.n.getLong("cabin"))).get(BedBlock.FACING).getHorizontal()){l.n.putString("upgradeWait","Кровать перенесена");return;}
  int k=l.i("part");var q=spot(id,k);var block=stations[id][k];
  var error=blocked(q);
  if(error.isEmpty()&&!l.w.getBlockState(q.down()).isSideSolidFullSquare(l.w,q.down(),Direction.UP))error="Проверь опору";
  if(!error.isEmpty()){l.n.putString("upgradeWait",error);return;}
  var stock=new Supplies(l,Map.of(),0,true);
  if(!l.p.isCreative()&&stock.count(block.asItem())==0){l.n.putString("upgradeWait","Нужно · "+Labels.name(block.asItem()));return;}
  var state=block.getDefaultState();if(block==OAK_LEAVES)state=state.with(LeavesBlock.PERSISTENT,true);
  if(!l.w.setBlockState(q,state,Block.NOTIFY_ALL))return;
  stock.spend(block.asItem(),1);
  l.b.swingHand(Hand.MAIN_HAND);Companion.face(l,q);
  l.w.playSound(null,q,state.getSoundGroup().getPlaceSound(),SoundCategory.BLOCKS,.6f,1);
  l.n.remove("upgradeWait");l.add("part",1);
  if(k==3){l.n.putBoolean("upgrade"+id,true);l.n.remove("annex");l.n.putString("hint21","Готово · "+projects[id]);archive("Дом · "+projects[id]);l.love(1);}
 }
 boolean handle(String a){
  String message;
  if(a.matches("dress[0-3][0-7]|undress"))message=Wardrobe.choose(l,a);
  else if(a.matches("eplot|estart|epause|eabort|elist"))message=Estate.handle(l,a);
  else if(a.equals("investigate")||a.equals("keeper")||a.equals("wanderer"))message=investigate(a);
  else if(a.matches("wear[0-4]")){
   int id=a.charAt(4)-48;
   if(!unlocked(id))message=locks[id];
   else{l.n.putInt("outfit",id);message=clothes[id];}
  }else if(a.matches("extend[0-2]"))message=start(a.charAt(6)-48);
  else if(a.equals("pauseextend")&&l.i("annex")>0){
   boolean pause=!l.yes("annexPaused");l.n.putBoolean("annexPaused",pause);
   l.n.putString("upgradeWait",pause?"На паузе":"");message=pause?"На паузе":"Продолжаю";
  }
  else if(a.equals("stopextend")){l.n.remove("annex");l.n.remove("upgradeWait");message="Работа остановлена. Блоки оставлены.";}
  else return false;
  l.p.sendMessage(net.minecraft.text.Text.literal(message),true);
  l.n.putString("hint21",message);l.n.putLong("hintUntil",l.now+140);l.page(false);return true;
 }
 void append(List<String> rows){
  rows.add(""+l.day);rows.add(""+chapter());rows.add(""+Wardrobe.look(l));
  String flags;rows.add(Wardrobe.flags(l));
  rows.add(l.n.getString("lastHabit"));rows.add(l.active("hintUntil")?l.n.getString("hint21"):"");
  rows.add(""+l.i("annex"));rows.add(l.n.getString("upgradeWait").isBlank()?l.i("part")+" / 4":l.n.getString("upgradeWait"));
  flags="";for(int j=0;j<3;j++)flags+=l.yes("upgrade"+j)?"1":"0";rows.add(flags);
  for(int j=0;j<6;j++)rows.add(l.n.getString("kept"+j));
  for(int j=0;j<8;j++){rows.add(l.n.getString("memo"+j));rows.add(l.n.getString("date"+j));}
  for(int j=0;j<6;j++)rows.add(l.n.contains("stamp"+j)?BlockPos.fromLong(l.n.getLong("stamp"+j)).toShortString():"");
 }
}
