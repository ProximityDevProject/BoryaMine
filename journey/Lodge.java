package borya;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.enums.*;
import net.minecraft.item.*;
import net.minecraft.util.math.*;
import net.minecraft.util.hit.*;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.World;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.HomeGuess;
import static net.minecraft.block.Blocks.*;

final class Lodge {
 final Journey.Life l;
 final BlockPos front;
 final Direction in,right;
 final Map<BlockPos,BlockState> plan=new LinkedHashMap<>();
 final Map<Item,Integer> cost=new LinkedHashMap<>();
 BlockPos at(int x,int y,int z){return front.offset(right,x).offset(in,z).up(y);}
 void put(int x,int y,int z,BlockState s){plan.put(at(x,y,z),s);}
 void put(int x,int y,int z,Block block){put(x,y,z,block.getDefaultState());}
 Lodge(Journey.Life life, BlockPos anchor, Direction facing){
  l=life;front=anchor;in=facing;right=in.rotateYClockwise();
  var beam=OAK_LOG.getDefaultState().with(PillarBlock.AXIS,right.getAxis());
  for(int x=-3;x<=3;x++)for(int z=0;z<=6;z++){
   boolean side=Math.abs(x)==3,end=z==0||z==6;
   put(x,0,z,side||end?COBBLESTONE:OAK_PLANKS);
   if(!side&&!end)continue;
   for(int y=1;y<=4;y++){
    if(x==0&&z==0&&y<3)continue;
    boolean window=(y==2||y==3)&&(side&&(z==2||z==4)||end&&Math.abs(x)==2||z==6&&x==0);
    if(y==4)put(x,y,z,beam.with(PillarBlock.AXIS,side?in.getAxis():right.getAxis()));
    else put(x,y,z,side&&end?OAK_LOG:window?GLASS:y==1?COBBLESTONE:OAK_PLANKS);
   }
  }
  for(int z:new int[]{0,6})for(int y=5;y<=7;y++)for(int x=y-7;x<=7-y;x++)
   put(x,y,z,x==0&&y<7?GLASS:y==7?OAK_LOG:OAK_PLANKS);
  for(int z=-1;z<=7;z++){
   for(int x=1;x<=4;x++){
    put(x,8-x,z,SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING,right.getOpposite()));
    put(-x,8-x,z,SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING,right));
   }
   put(0,8,z,SPRUCE_SLAB);
  }
  for(int x=-3;x<=3;x++){
   if(Math.abs(x)<2)put(x,0,-1,COBBLESTONE_STAIRS.getDefaultState().with(StairsBlock.FACING,in));
   else put(x,0,-1,COBBLESTONE);
   put(x,4,-1,beam);
  }
  for(int x:new int[]{-3,3})for(int y=1;y<=3;y++)put(x,y,-1,OAK_FENCE.getDefaultState().with(switch(in){case NORTH->FenceBlock.NORTH;case EAST->FenceBlock.EAST;case WEST->FenceBlock.WEST;default->FenceBlock.SOUTH;},true));
  for(int x:new int[]{-2,2})put(x,3,-1,LANTERN.getDefaultState().with(LanternBlock.HANGING,true));
  for(int x=-2;x<=2;x++)put(x,4,3,beam);
  for(int x:new int[]{-1,1})put(x,3,3,LANTERN.getDefaultState().with(LanternBlock.HANGING,true));
  put(2,1,1,FURNACE.getDefaultState().with(FurnaceBlock.FACING,right.getOpposite()));
  for(int y=2;y<=6;y++)put(2,y,1,COBBLESTONE);
  put(2,7,1,COBBLESTONE_WALL);
  put(2,1,2,CRAFTING_TABLE);
  for(int z:new int[]{4,5})put(2,1,z,BARREL.getDefaultState().with(BarrelBlock.FACING,right.getOpposite()));
  for(int x=-1;x<=1;x++)for(int z=2;z<=4;z++)put(x,1,z,RED_CARPET);
  put(-2,1,1,SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING,in.getOpposite()));
  put(-2,1,2,OAK_FENCE);put(-2,2,2,SPRUCE_SLAB);
  var door=OAK_DOOR.getDefaultState().with(DoorBlock.FACING,in);
  put(0,1,0,door);put(0,2,0,door.with(DoorBlock.HALF,DoubleBlockHalf.UPPER));
  var bed=WHITE_BED.getDefaultState().with(BedBlock.FACING,in);
  put(-2,1,4,bed.with(BedBlock.PART,BedPart.FOOT));put(-2,1,5,bed.with(BedBlock.PART,BedPart.HEAD));
  var order=new ArrayList<>(plan.keySet());
  order.sort(Comparator.comparingInt(q->{
   var s=plan.get(q);
   return s.isOf(WHITE_BED)?12:s.isOf(OAK_DOOR)?11:s.isOf(LANTERN)||s.isOf(RED_CARPET)?10:q.getY()-front.getY();
  }));
  var values=new HashMap<>(plan);plan.clear();for(var q:order)plan.put(q,values.get(q));
  for(var s:plan.values()){
   if(s.isOf(WHITE_BED)&&s.get(BedBlock.PART)==BedPart.HEAD||s.isOf(OAK_DOOR)&&s.get(DoorBlock.HALF)==DoubleBlockHalf.UPPER)continue;
   cost.merge(s.getBlock().asItem(),1,Integer::sum);
  }
 }
 static Lodge saved(Journey.Life l){
  return new Lodge(l,BlockPos.fromLong(l.n.getLong("site")),Direction.fromHorizontal(l.i("orientation")));
 }
 String obstruction(){
  var w=l.w;
  for(int x=-4;x<=4;x++)for(int z=-1;z<=7;z++){
   if(!w.isChunkLoaded(at(x,0,z)))return "Участок не загружен.";
   if((Math.abs(x)<=3&&z>=-1&&z<=6)){
    var below=at(x,-1,z);var s=w.getBlockState(below);
    if(!s.isSideSolidFullSquare(w,below,Direction.UP)||!s.getFluidState().isEmpty()||s.hasBlockEntity())return "Нужна ровная опора · "+below.toShortString();
   }
   for(int y=0;y<=8;y++){
    var q=at(x,y,z);
    if(!plan.containsKey(q)&&(Math.abs(x)>3||z<0||z>6)&&!(x==0&&z==-1&&y<3))continue;
    if(!w.getWorldBorder().contains(q)||!w.isAir(q)||w.isOutOfHeightLimit(q)||!w.canPlayerModifyAt(l.p,q))return "Освободи место · "+q.toShortString();
    if(plan.containsKey(q)&&!w.getOtherEntities(null,new Box(q),e->!e.isSpectator()).isEmpty())return "Кто-то на месте стройки · "+q.toShortString();
   }
  }
  return "";
 }
 void preview(){
  for(var q:plan.keySet())if(q.getY()==front.getY()||q.getY()>=front.getY()+3||plan.get(q).isOf(OAK_LOG))
   l.w.spawnParticles(ParticleTypes.END_ROD,q.getX()+.5,q.getY()+.5,q.getZ()+.5,1,0,0,0,0);
 }
 int owned(Item it){
  return l.p.getInventory().main.stream().filter(s->s.isOf(it)&&s.getComponentChanges().isEmpty()).mapToInt(ItemStack::getCount).sum();
 }
 void construct(){
  if(!l.active("permit")||!front.isWithinDistance(l.p.getPos(),10)){l.say("Сначала разметь участок рядом с собой.");return;}
  String issue=obstruction();if(!issue.isEmpty()){l.say(issue);return;}
  if(!l.p.isCreative()){
   boolean missing=false;
   for(var e:cost.entrySet()){
    int need=e.getValue()-owned(e.getKey());
    if(need>0){l.p.sendMessage(net.minecraft.text.Text.literal("§6− "+need+" × ").append(e.getKey().getName()),false);missing=true;}
   }
   if(missing){l.say("Собери недостающие материалы в основной инвентарь.");return;}
  }
  l.n.putBoolean("building",true);l.n.putInt("built",0);l.n.putInt("total",plan.size());
  l.n.remove("permit");l.n.remove("waitBuild");l.n.putUuid("builder",l.b.getUuid());
  l.speak("Начну с фундамента. Побудь рядом и держи материалы при себе.");
 }
 static void stop(Journey.Life l){
  l.n.remove("building");l.n.remove("waitBuild");l.n.remove("builder");l.n.remove("paused");
 }
 static String progress(Journey.Life l){
  if(l.yes("paused"))return "На паузе · "+l.i("built")+"/"+l.i("total");
  String wait=l.n.getString("waitBuild");
  return wait.isBlank()?"Стройка · "+l.i("built")+"/"+l.i("total"):wait;
 }
 static void step(Journey.Life l){
  if(!l.yes("building")||l.yes("paused"))return;
  String reason;
  if(!l.w.getServer().isSingleplayer()||l.w.getRegistryKey()!=World.OVERWORLD||!l.p.getAbilities().allowModifyWorld||!BlockPos.fromLong(l.n.getLong("site")).isWithinDistance(l.p.getPos(),24))reason="Вернись на стройку";
  else if(!l.near||!l.b.getUuid().equals(l.n.getUuid("builder"))||l.active("hurt")||l.b.злится()||l.b.дрова()!=null||l.b.свояШахта().вПоходе()||l.b.getHealth()<6||l.b.кровать().несёт())reason="Ждём Борю";
  else reason=saved(l).place();
  if(!reason.equals(l.n.getString("waitBuild"))){
   l.n.putString("waitBuild",reason);
   if(!reason.isEmpty())l.p.sendMessage(net.minecraft.text.Text.literal("§6Стройка · "+reason),false);
  }
 }
 String place(){
  var w=l.w;
  var b=l.b;
  if(!front.isWithinDistance(b.getPos(),10)){
   if(w.getTime()%20<5)b.getNavigation().startMovingTo(front.getX()+.5,front.getY(),front.getZ()+.5,1);
   return "Боря идёт к дому";
  }
  var keys=new ArrayList<>(plan.keySet());int i=l.i("built");
  if(i<0||i>=keys.size()||keys.size()!=l.i("total"))return "Изменился чертёж";
  var q=keys.get(i);var state=plan.get(q);Item it=state.getBlock().asItem();
  int size=state.isOf(WHITE_BED)||state.isOf(OAK_DOOR)?2:1;
  for(int j=i;j<i+size;j++){
   var pos=keys.get(j);
   if(!w.isChunkLoaded(pos)||!w.canPlayerModifyAt(l.p,pos)||!w.isAir(pos)||!w.getWorldBorder().contains(pos))return "Освободи "+pos.toShortString();
   if(!w.getOtherEntities(null,new Box(pos),e->!e.isSpectator()&&!(e instanceof net.minecraft.entity.ItemEntity)).isEmpty()){
    if(b.getBoundingBox().intersects(new Box(pos)))b.getNavigation().startMovingTo(front.getX()+.5-in.getOffsetX()*3,front.getY(),front.getZ()+.5-in.getOffsetZ()*3,1);
    return "Отойди от "+pos.toShortString();
   }
   if((pos.getY()==front.getY()||size==2&&(j==i||state.isOf(WHITE_BED)))&&!w.getBlockState(pos.down()).isSideSolidFullSquare(w,pos.down(),Direction.UP))return "Опора · "+pos.down().toShortString();
  }
  if(!state.canPlaceAt(w,q))return "Проверь опору · "+q.toShortString();
  ItemStack pay=null;
  if(!l.p.isCreative()){
   for(var s:l.p.getInventory().main)if(s.isOf(it)&&s.getComponentChanges().isEmpty()&&!s.isEmpty()){pay=s;break;}
   if(pay==null)return "Нужен материал · "+it.getName().getString();
  }
  for(int j=i;j<i+size;j++){
   var pos=keys.get(j);
   if(!w.setBlockState(pos,plan.get(pos),Block.NOTIFY_LISTENERS|Block.FORCE_STATE)){
    if(j!=i)w.setBlockState(q,AIR.getDefaultState(),Block.NOTIFY_LISTENERS|Block.FORCE_STATE);
    return "Не поставить · "+pos.toShortString();
   }
  }
  if(pay!=null){pay.decrement(1);l.p.getInventory().markDirty();}
  l.n.putInt("built",i+size);
  b.eyes().глядетьГоловой(q.toCenterPos(),9);b.swingHand(net.minecraft.util.Hand.MAIN_HAND);
  w.playSound(null,q,state.getSoundGroup().getPlaceSound(),net.minecraft.sound.SoundCategory.BLOCKS,.55f,1);
  w.spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK,state),q.getX()+.5,q.getY()+.8,q.getZ()+.5,5,.25,.18,.25,.04);
  if(i+size<keys.size())return "";
  stop(l);
  var head=at(-2,1,5);var center=at(0,1,3);
  l.b.кровать().назначить(l.b,head);
  int x=center.getX(),z=center.getZ(),y=center.getY();
  l.b.дом().поставить(new HomeMemory.Дом(x+.5,z+.5,y,y+3,
    new float[]{x-3,x+4,x+4,x-3},new float[]{z-3,z-3,z+4,z+4},HomeGuess.Ступень.ДОМ,1,true,l.now,l.p.getUuid()));
  for(int id=0;id<3;id++)l.n.remove("upgrade"+id);
  l.n.putLong("oven",at(2,1,1).asLong());l.n.putLong("cabin",head.asLong());l.n.remove("permit");l.note("Дом Бори · "+head.toShortString());
  l.feel("В восторге",1800);l.speak("Какой уютный дом! Спасибо тебе!");
  w.spawnParticles(ParticleTypes.HAPPY_VILLAGER,center.getX()+.5,y+5,center.getZ()+.5,36,1.8,.7,1.8,.04);return "";
 }
 static void smoke(Journey.Life l){
  if(l.w.getRegistryKey()!=World.OVERWORLD||!l.n.contains("oven"))return;
  var q=BlockPos.fromLong(l.n.getLong("oven"));
  if(!q.isWithinDistance(l.p.getPos(),48)||!l.w.isChunkLoaded(q))return;
  var state=l.w.getBlockState(q);
  if(!state.isOf(FURNACE)||!state.get(FurnaceBlock.LIT)||!l.w.getBlockState(q.up(6)).isOf(COBBLESTONE_WALL))return;
  for(int h=1;h<=5;h++)if(!l.w.getBlockState(q.up(h)).isOf(COBBLESTONE))return;
  l.w.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,q.getX()+.5,q.getY()+7.1,q.getZ()+.5,4,.09,.04,.09,.015);
 }
 void supplies(){
  if(l.yes("building")){
   int i=0;
   for(var s:plan.values()){
    if(i++>=l.i("built"))break;
    if(s.isOf(WHITE_BED)&&s.get(BedBlock.PART)==BedPart.HEAD||s.isOf(OAK_DOOR)&&s.get(DoorBlock.HALF)==DoubleBlockHalf.UPPER)continue;
    cost.merge(s.getBlock().asItem(),-1,Integer::sum);
   }
   cost.values().removeIf(count->count<=0);
  }
  l.say(l.yes("building")?"Запасы · есть / осталось поставить":"Материалы · есть / нужно");
  for(var e:cost.entrySet()){
   int have=owned(e.getKey());
   l.p.sendMessage(net.minecraft.text.Text.literal((have>=e.getValue()?"§a":"§6")+have+" / "+e.getValue()+"  ").append(e.getKey().getName()),false);
  }
  l.p.sendMessage(net.minecraft.text.Text.literal("§7Весь список доступен в истории чата."),false);
 }
 static void request(Journey.Life l,boolean build){
  if(l.i("annex")!=0){l.say("Сначала заверши улучшение дома.");return;}
  if(l.yes("building")){l.say(progress(l));return;}
  if(!l.w.getServer().isSingleplayer()||l.w.getRegistryKey()!=World.OVERWORLD||!l.p.getAbilities().allowModifyWorld||l.b.distanceTo(l.p)>10){l.say("Нужен обычный мир, одиночная игра и Боря рядом.");return;}
  if(l.b.кровать().несёт()||l.b.свояШахта().вПоходе()||l.b.дрова()!=null){l.say("Дай мне закончить дело.");return;}
  if(l.n.contains("cabin")){
   var head=BlockPos.fromLong(l.n.getLong("cabin"));
   if(!l.w.isChunkLoaded(head)||l.w.getBlockState(head).getBlock() instanceof BedBlock){l.say("Моя кровать уже стоит · "+head.toShortString()+". Для переезда убери её.");return;}
  }
  if(build){saved(l).construct();return;}
  if(!(l.p.raycast(5,1,false) instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK||hit.getSide()!=Direction.UP){l.say("Посмотри на землю перед будущей ступенькой.");return;}
  Direction in=l.p.getHorizontalFacing();
  var lodge=new Lodge(l,hit.getBlockPos().up().offset(in),in);
  var issue=lodge.obstruction();
  if(!issue.isEmpty()){l.say(issue);return;}
  l.n.putLong("site",lodge.front.asLong());l.n.putInt("orientation",in.getHorizontal());l.n.putLong("permit",l.now+1200);
  lodge.preview();l.say("Вход · "+lodge.front.toShortString()+". Подтверди стройку в течение минуты.");
 }
}
