package borya;
import net.minecraft.world.World;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.item.Items;
import net.donila.friend.wheel.*;
import net.donila.friend.entity.Появление;
import java.util.*;

final class Expedition {
 static final String[] names={"","За горизонт","В гости","Горный перевал"};
 static String status(Journey.Life l){
  int id=l.i("route");
  if(id==0)return "Завершено экспедиций · "+l.i("trips");
  if(l.w.getRegistryKey()!=World.OVERWORLD)return "Вернись в обычный мир";
  if(!l.near)return "Ждём Борю · "+l.pos();
  if(l.yes("returning"))return "К старту · "+BlockPos.fromLong(l.n.getLong("trail")).toShortString();
  return names[id]+" · "+switch(id){
   case 1->"биомы "+l.i("different")+"/2 · "+l.i("far")+"/128 м";
   case 2->"деревня в 96 м от старта";
   default->"подъём "+l.i("rise")+"/32 · "+l.i("far")+"/96 м";};
 }
 static void finish(Journey.Life l,boolean cancel){
  if(l.i("route")==0)return;
  if(l.yes("escort")&&l.b!=null&&l.b.switched("ходить за мной"))
   Wheel.выбрал(l.p,new WheelPick(Wheel.НЕ_ХОДИ,Long.MIN_VALUE));
  int id=l.i("route");
  l.n.putInt("route",0);l.n.remove("escort");l.n.remove("returning");
  if(cancel){l.say("Давай отложим поход.");return;}
  if(l.i("legend")==7&&l.i("outfit")==4&&l.ready("roadBonus",24000))l.p.addExperience(12);
  l.add("trips",1);l.note(names[id]+" · "+l.clock(l.now-l.n.getLong("tripStart")));
  l.speak("Мы сделали это! Вот это приключение!");
  if(l.ready("rewardRoute"+id,24000)){
   l.love(4);l.p.addExperience(25);l.give(switch(id){case 1->Items.COMPASS;case 2->Items.EMERALD;default->Items.AMETHYST_SHARD;},id==1?1:3);
  }else l.say("Сегодня уже получали награду за этот маршрут.");
 }
 static void start(Journey.Life l,int id){
  if(l.i("route")>0){l.say("Сначала заверши текущий маршрут.");return;}
  if(l.w.getRegistryKey()!=World.OVERWORLD||l.p.isCreative()){l.say("Экспедиции проходят в обычном мире в выживании.");return;}
  if(l.b.дрова()!=null||l.b.свояШахта().вПоходе()||l.b.найдиЕды()!=null||l.b.getHealth()<10||l.b.meters().value("энергия")<3){
   l.say("Дай мне закончить дела и восстановить силы.");return;
  }
  if(!l.b.switched("ходить за мной")){
   if(Появление.первыеДни(l.w)){l.say("Давай освоимся. Начнём со второго дня, когда откроется «Иди за мной».");return;}
   if(!Wheel.выбрал(l.p,new WheelPick(Wheel.ИДИ,Long.MIN_VALUE))||!l.b.switched("ходить за мной")){l.say("Проверь «Иди за мной» в R.");return;}
   l.n.putBoolean("escort",true);
  }
  l.n.putLong("trail",l.p.getBlockPos().asLong());l.n.putLong("tripStart",l.now);
  l.n.putInt("route",id);l.n.putInt("different",0);l.n.putInt("far",0);l.n.putInt("rise",0);
  l.n.remove("biomes");l.n.remove("returning");l.n.remove("half");
  l.note("Старт · "+l.p.getBlockPos().toShortString());l.speak("Давай собираться в путь!");
 }
 static void tick(Journey.Life l){
  int id=l.i("route");if(id==0||l.w.getRegistryKey()!=World.OVERWORLD)return;
  if(!l.near){if(l.ready("behind",1200)&&!l.yes("mute"))l.say("Не спеши, я отстал!");return;}
  if(l.b.злится()||l.active("hurt")||l.p.isCreative())return;
  var start=BlockPos.fromLong(l.n.getLong("trail"));var q=l.p.getBlockPos();
  int r=(int)Math.hypot(q.getX()-start.getX(),q.getZ()-start.getZ());
  if(l.yes("returning")){
   if(start.isWithinDistance(q,8)&&start.isWithinDistance(l.b.getBlockPos(),14)){finish(l,false);return;}
   double angle=Math.toDegrees(Math.atan2(start.getZ()-q.getZ(),start.getX()-q.getX()))-90-l.p.getYaw();
   if(!l.active("distress"))l.p.sendMessage(Text.literal("§6"+"↑↗→↘↓↙←↖".charAt(Math.floorMod((int)Math.round(angle/45),8))+" В лагерь · "+r+" м · Y "+start.getY()),true);
   return;
  }
  l.n.putInt("far",Math.max(l.i("far"),r));l.n.putInt("rise",Math.max(l.i("rise"),q.getY()-start.getY()));
  if(id==1&&l.i("different")<2)l.w.getBiome(q).getKey().ifPresent(key->{
   String s="|"+key.getValue()+"|";String seen=l.n.getString("biomes");
   if(!seen.contains(s)){l.n.putString("biomes",seen+s);l.add("different",1);if(l.i("different")==2)l.say("Здесь я ещё не был.");}
  });
  boolean met=switch(id){
   case 1->l.i("different")>=2&&r>=128;
   case 2->r>=96&&l.w.isNearOccupiedPointOfInterest(q)&&!l.w.getNonSpectatingEntities(VillagerEntity.class,l.p.getBoundingBox().expand(20)).isEmpty();
   default->r>=96&&q.getY()-start.getY()>=32&&l.w.isSkyVisible(q);};
  if(met){
   l.n.putBoolean("returning",true);l.note(names[id]+" · "+q.toShortString());
   l.speak(switch(id){case 1->"Пора возвращаться к нашему лагерю.";case 2->"Слышишь? Поблизости деревня!";default->"Кажется, мы на вершине!";});
  }else if(r>=64&&!l.yes("half")){l.n.putBoolean("half",true);l.say("Мы уже на полпути.");}
 }
}
