package borya;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.enums.*;
import net.minecraft.item.*;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.*;
import net.minecraft.util.Hand;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import static net.minecraft.block.Blocks.*;

final class Estate {
 static final String[] names={"Загон с коровами","Кузница","Шахта","Большой дом","Теплица","Летняя кухня","Усадьба готова"};
 static final String[] tools={"Каменный топор","Железная кирка","Алмазная кирка","Алмазный топор","Алмазная мотыга","Незеритовый топор"};
 static final Item[] gear={Items.STONE_AXE,Items.IRON_PICKAXE,Items.DIAMOND_PICKAXE,Items.DIAMOND_AXE,Items.DIAMOND_HOE,Items.NETHERITE_AXE};
 static final int[] width={7,7,7,11,7,9},length={7,6,13,11,9,7},height={3,7,6,14,5,8};
 final Journey.Life l;final int stage;final Direction in,right;final BlockPos origin;
 final LinkedHashMap<BlockPos,BlockState> plan=new LinkedHashMap<>();
 final Map<Item,Integer> cost=new LinkedHashMap<>();
 BlockPos at(int x,int y,int z){return origin.offset(right,x).offset(in,z).up(y);}
 void put(int x,int y,int z,BlockState b){plan.put(at(x,y,z),b);}
 void put(int x,int y,int z,Block b){put(x,y,z,b.getDefaultState());}
 void lamp(int x,int y,int z){put(x,y,z,OAK_FENCE);put(x,y+1,z,LANTERN);}
 Estate(Journey.Life life){
  l=life;stage=Math.clamp(l.i("estate"),0,5);
  in=Direction.fromHorizontal(l.i("plotDir"));right=in.rotateYClockwise();origin=BlockPos.fromLong(l.n.getLong("plot22"));
  switch(stage){case 0->pen();case 1->forge();case 2->mine();case 3->hall();case 4->greenhouse();case 5->kitchen();}
  cost.putAll(Supplies.remaining(plan.values(),0));
 }
 void greenhouse(){
  for(int x=-3;x<=3;x++)for(int z=0;z<=8;z++){
   boolean edge=Math.abs(x)==3||z==0||z==8;
   put(x,0,z,edge?STONE_BRICKS:x==0?SPRUCE_PLANKS:DIRT);
   if(edge)for(int y=1;y<=3;y++){
    if(x==0&&z==0&&y<3)continue;
    put(x,y,z,Math.abs(x)==3&&(z==0||z==8)?OAK_LOG:GLASS);
   }
   put(x,4,z,Math.abs(x)==3?OAK_PLANKS:GLASS);
  }
  put(0,0,0,STONE_BRICKS);
  var d=SPRUCE_DOOR.getDefaultState().with(DoorBlock.FACING,in);
  put(0,1,0,d);put(0,2,0,d.with(DoorBlock.HALF,DoubleBlockHalf.UPPER));
  for(int a:new int[]{-1,1}){
   put(2*a,1,7,COMPOSTER);put(2*a,1,1,BARREL);
   put(2*a,1,4,CAULDRON);
   for(int z:new int[]{2,6})put(a,3,z,LANTERN.getDefaultState().with(LanternBlock.HANGING,true));
  }
 }
 void kitchen(){
  for(int x=-4;x<=4;x++)for(int z=0;z<=6;z++){
   put(x,0,z,STONE_BRICKS);
   if(Math.abs(x)==4&&(z==0||z==6||z==3))for(int y=1;y<=4;y++)put(x,y,z,SPRUCE_LOG);
   else if(z==6||Math.abs(x)==4)put(x,1,z,BRICKS);
   put(x,5,z,SPRUCE_SLAB);
   if(Math.abs(x)==4||z==0||z==6)put(x,4,z,SPRUCE_PLANKS);
  }
  for(int a:new int[]{-1,1}){
   put(2*a,1,5,SMOKER.getDefaultState().with(FurnaceBlock.FACING,in.getOpposite()));
   for(int y=2;y<=7;y++)put(2*a,y,5,BRICKS);
   put(3*a,1,5,BARREL);put(1*a,1,5,CRAFTING_TABLE);
   for(int z:new int[]{1,3}){put(2*a,1,z,SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING,z==1?in.getOpposite():in));}
   for(int x=1;x<4;x++)put(a*x,1,2,OAK_PLANKS);
   put(a*2,2,2,LANTERN);
   put(3*a,3,0,LANTERN.getDefaultState().with(LanternBlock.HANGING,true));
  }
  for(int a=-1;a<=1;a++)put(a,0,0,STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING,in));
 }
 void pen(){
  for(int x=-3;x<=3;x++)for(int z=0;z<=6;z++)if(Math.abs(x)==3||z==0||z==6){
   if(x==0&&z==0)put(x,0,z,OAK_FENCE_GATE.getDefaultState().with(FenceGateBlock.FACING,in));
   else if(Math.abs(x)==3&&(z==0||z==6)){put(x,0,z,OAK_LOG);lamp(x,1,z);}
   else put(x,0,z,OAK_FENCE);
  }
  put(2,0,5,HAY_BLOCK);put(-2,0,5,HAY_BLOCK);
 }
 void forge(){
  for(int x=-3;x<=3;x++)for(int z=0;z<=5;z++){
   put(x,0,z,STONE_BRICKS);
   if(Math.abs(x)==3&&(z==0||z==5))for(int y=1;y<=3;y++)put(x,y,z,OAK_LOG);
   else if(z==5||Math.abs(x)==3)put(x,1,z,COBBLESTONE);
   put(x,4,z,STONE_BRICK_SLAB);
  }
  for(int x:new int[]{-2,2})lamp(x,1,1);
  put(0,1,4,BLAST_FURNACE.getDefaultState().with(FurnaceBlock.FACING,in.getOpposite()));
  for(int y=2;y<7;y++)put(0,y,4,STONE_BRICKS);
  put(-2,1,4,SMITHING_TABLE);put(2,1,4,ANVIL);put(-2,1,3,BARREL);
  put(0,0,0,STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING,in));
 }
 void mine(){
  for(int x=-3;x<=3;x++)for(int z=0;z<=4;z++){
   put(x,0,z,COBBLESTONE);
   if(Math.abs(x)==3&&(z==0||z==4))for(int y=1;y<=3;y++)put(x,y,z,SPRUCE_LOG);
   if(Math.abs(x)==3&&z>0&&z<4)put(x,1,z,OAK_FENCE);
   put(x,4,z,SPRUCE_PLANKS);if(Math.abs(x)<=2)put(x,5,z,SPRUCE_SLAB);
  }
  put(0,0,0,COBBLESTONE_STAIRS.getDefaultState().with(StairsBlock.FACING,in));
  for(int x:new int[]{-2,2}){lamp(x,1,1);put(x,1,3,BARREL);}
  for(int z=5;z<=12;z++){
   int y=4-z;
   for(int x=-1;x<=1;x++){
    for(int h=Math.min(-1,y+3);h>y;h--)put(x,h,z,AIR);
    put(x,y,z,COBBLESTONE_STAIRS.getDefaultState().with(StairsBlock.FACING,in.getOpposite()));
   }
   for(int x:new int[]{-2,2}){put(x,0,z,OAK_FENCE);if(z%3==0)put(x,1,z,LANTERN);}
  }
  for(int x=-1;x<=1;x++)put(x,0,12,OAK_FENCE);
 }
 void hall(){
  for(int x=-4;x<=4;x++)for(int z=1;z<=9;z++){
   boolean edge=Math.abs(x)==4||z==1||z==9;
   put(x,0,z,edge?STONE_BRICKS:OAK_PLANKS);
   for(int y=1;y<=8;y++){
    if(y==4||y==8){if(y!=4||x!=3||z!=7)put(x,y,z,SPRUCE_PLANKS);continue;}
    if(!edge)continue;
    int a=Math.abs(x)==4?z-5:x;
    if(x==0&&z==1&&y<=2)continue;
    put(x,y,z,a%4==0?SPRUCE_LOG:y==1?STONE_BRICKS:y%4!=1&&Math.abs(a)==2?GLASS:OAK_PLANKS);
   }
  }
  for(int i=0;i<5;i++){
   for(int z=0;z<=10;z++)for(int a:new int[]{-1,1})
    put(a*(5-i),8+i,z,SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING,a<0?right:right.getOpposite()));
   for(int z:new int[]{1,9})for(int x=i-4;x<=4-i;x++)put(x,8+i,z,x==0&&i>0?GLASS:SPRUCE_PLANKS);
  }
  for(int z=0;z<=10;z++)put(0,13,z,SPRUCE_SLAB);
  for(int x=-1;x<=1;x++)put(x,0,0,STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING,in));
  var door=SPRUCE_DOOR.getDefaultState().with(DoorBlock.FACING,in);
  put(0,1,1,door);put(0,2,1,door.with(DoorBlock.HALF,DoubleBlockHalf.UPPER));
  for(int y=1;y<=4;y++)put(3,y,7,LADDER.getDefaultState().with(LadderBlock.FACING,right.getOpposite()));
  for(int y:new int[]{1,5})for(int x:new int[]{-2,2})for(int z:new int[]{3,7})lamp(x,y,z);
  put(-3,1,4,CRAFTING_TABLE);put(-3,1,5,FURNACE.getDefaultState().with(FurnaceBlock.FACING,right));
  for(int x=-2;x<=2;x++){put(x,5,8,BOOKSHELF);put(x,1,8,BARREL);}
  put(0,5,5,ENCHANTING_TABLE);for(int x=-2;x<=2;x++)for(int z=3;z<=7;z++)
   if(Math.max(Math.abs(x),Math.abs(z-5))==2&&!(x==2&&z==5)){
    put(x,5,z,BOOKSHELF);if(Math.abs(x)==2&&(z==3||z==7))put(x,6,z,LANTERN);
   }
  for(int x:new int[]{-2,2}){
   put(x,0,0,STONE_BRICKS);put(x,1,0,OAK_FENCE);put(x,2,0,LANTERN);
  }
  for(int x=-3;x<=3;x++)put(x,4,0,SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING,in));
  for(int y=2;y<12;y++)put(-3,y,5,STONE_BRICKS);
  put(-3,12,5,COBBLESTONE_WALL);
  var bed=RED_BED.getDefaultState().with(BedBlock.FACING,in);
  put(-3,5,2,bed.with(BedBlock.PART,BedPart.FOOT));put(-3,5,3,bed.with(BedBlock.PART,BedPart.HEAD));
  for(int z=2;z<=6;z++)put(0,1,z,RED_CARPET);
 }
 boolean earth(BlockState s){return s.isOf(STONE)||s.isOf(DIRT)||s.isOf(GRASS_BLOCK)||s.isOf(ANDESITE)||s.isOf(DIORITE)||s.isOf(GRANITE)||s.isOf(DEEPSLATE);}
 String clear(BlockPos q){
  var w=l.w;
  if(!w.isChunkLoaded(q)||w.isOutOfHeightLimit(q)||!w.getWorldBorder().contains(q)||!w.canPlayerModifyAt(l.p,q))return "Недоступно · "+q.toShortString();
  var s=w.getBlockState(q);
  if(q.getY()<origin.getY()){
   if(!s.isAir()&&!earth(s))return "Другая порода · "+q.toShortString();
   for(Direction d:Direction.values()){
    var adj=w.getBlockState(q.offset(d));
    if(!adj.getFluidState().isEmpty()||adj.hasBlockEntity()||adj.getBlock() instanceof FallingBlock)return "Опасно · "+q.toShortString();
   }
   if(!plan.containsKey(q.down())&&!w.getBlockState(q.down()).isSideSolidFullSquare(w,q.down(),Direction.UP))return "Пустота · "+q.toShortString();
  }else if(!s.isAir())return "Освободи · "+q.toShortString();
  if(!w.getOtherEntities(null,new Box(q),e->!e.isSpectator()&&!(e instanceof net.minecraft.entity.ItemEntity)).isEmpty())return "Отойди от "+q.toShortString();
  return "";
 }
 String survey(){
  int r=width[stage]/2;
  for(int x=-r;x<=r;x++)for(int z=0;z<length[stage];z++){
   var q=at(x,0,z);
   if(!l.w.isChunkLoaded(q))return "Участок не загружен";
   var base=l.w.getBlockState(q.down());
   if(base.hasBlockEntity()||!base.isSideSolidFullSquare(l.w,q.down(),Direction.UP))return "Выровняй · "+q.down().toShortString();
   for(int y=0;y<height[stage];y++){
    String error=clear(q.up(y));if(!error.isEmpty())return error;
   }
   if(Math.abs(x)==r||z==0||z==length[stage]-1)l.w.spawnParticles(ParticleTypes.END_ROD,q.getX()+.5,q.getY()+.25,q.getZ()+.5,2,.05,.05,.05,0);
  }
  for(var q:plan.keySet())if(q.getY()<origin.getY()){String error=clear(q);if(!error.isEmpty())return error;}
  return "";
 }
 Map<Item,Integer> remaining(){return Supplies.remaining(plan.values(),l.yes("estateRun")?l.i("estateStep"):0);}
 boolean ready(){
  return Companion.allowed(l)&&l.w.getRegistryKey()==net.minecraft.world.World.OVERWORLD&&l.p.getAbilities().allowModifyWorld&&l.p.isAlive()&&!l.p.isSpectator()&&!l.yes("building")&&l.i("annex")==0&&l.i("route")==0&&new Trails(l).nearby()&&l.b.getHealth()>=6&&l.b.дрова()==null&&!l.b.свояШахта().вПоходе()&&!l.b.кровать().несёт();
 }
 String action(String a){
  if(l.i("estate")>=6)return "Усадьба завершена";

  if(l.yes("estateRun")){
   if(a.equals("epause")){boolean pause=!l.yes("estatePause");l.n.putBoolean("estatePause",pause);return pause?"Пауза":"Продолжаю";}
   if(a.equals("eabort")&&l.yes("estatePause")){l.n.remove("estateRun");l.n.remove("estatePause");l.n.remove("estateWait");return "Остановлено. Материалы не возвращены.";}
   return "Стройка уже идёт";
  }
  for(int i=0;i<3;i++)if(!l.yes("upgrade"+i))return "Сначала · "+Trails.projects[i];
  if(!ready()||!l.n.contains("cabin"))return "Нужны свободный Боря рядом и дом";
  var home=BlockPos.fromLong(l.n.getLong("cabin"));
  if(!home.isWithinDistance(origin,48)||!(l.w.getBlockState(home).getBlock() instanceof BedBlock))return "Нужна кровать дома в 48 блоках";
  if(!origin.isWithinDistance(l.p.getPos(),10))return "Вернись к разметке";
  if(a.equals("estart")&&!l.active("epreview"))return "Сначала разметь место";
  String error=survey();if(!error.isEmpty())return error;
  if(a.equals("eplot")){l.n.putLong("epreview",l.now+1200);return "Разметка на минуту · "+origin.toShortString();}
  if(!a.equals("estart"))return "Сначала разметь место";
  String missing=new Supplies(l,cost,stage+1,false).pay();
  if(!missing.isEmpty())return missing;
  l.n.remove("epreview");l.n.putBoolean("estateRun",true);l.n.putInt("estateStep",0);l.n.putInt("estateSize",plan.size());l.n.remove("estateWait");
  return "Начинаю · "+names[stage];
 }
 static String handle(Journey.Life l,String a){
  if(a.equals("eplot")&&!l.yes("estateRun")){
   l.n.remove("epreview");l.n.putLong("plot22",l.p.getBlockPos().offset(l.p.getHorizontalFacing(),3).asLong());l.n.putInt("plotDir",l.p.getHorizontalFacing().getHorizontal());
  }
  return new Estate(l).action(a);
 }
 String step(){
  if(!ready()||!origin.isWithinDistance(l.p.getPos(),24))return "Жду вас с Борей у стройки";
  int k=l.i("estateStep");
  if(k<0||k>=plan.size()||plan.size()!=l.i("estateSize"))return "Проверь чертёж";
  var q=new ArrayList<>(plan.keySet()).get(k);var state=plan.get(q);
  String error=clear(q);if(!error.isEmpty())return error;
  boolean bed=state.isOf(RED_BED),door=state.isOf(SPRUCE_DOOR)||bed;var other=bed?q.offset(in):q.up();
  if(door){error=clear(other);if(!error.isEmpty())return error;}
  if(state.isOf(OAK_FENCE)){
   for(var d:Direction.Type.HORIZONTAL)state=state.getStateForNeighborUpdate(d,l.w.getBlockState(q.offset(d)),l.w,q,q.offset(d));
  }
  if(bed&&!l.w.getBlockState(other.down()).isSideSolidFullSquare(l.w,other.down(),Direction.UP))return "Проверь опору кровати";
  if(door&&other.equals(q.up())&&!l.w.isAir(other))return "Проход занят";
  if(!state.canPlaceAt(l.w,q))return "Опора · "+q.toShortString();
  var stock=new Supplies(l,Map.of(),stage+1,true);Item item=state.getBlock().asItem();
  if(!state.isAir()&&!l.p.isCreative()&&stock.count(item)==0)return "Нужен · "+Labels.name(item);
  if(!state.isAir()||!l.w.isAir(q)){
   if(!l.w.setBlockState(q,state,door?Block.NOTIFY_LISTENERS|Block.FORCE_STATE:Block.NOTIFY_ALL))return "Помеха · "+q.toShortString();
   if(door&&!l.w.setBlockState(other,plan.get(other),Block.NOTIFY_ALL)){l.w.setBlockState(q,AIR.getDefaultState(),Block.NOTIFY_ALL);return "Проверь место";}
   if(!state.isAir())stock.spend(item,1);
   l.w.playSound(null,q,state.getSoundGroup().getPlaceSound(),SoundCategory.BLOCKS,.45f,1);
   l.b.swingHand(Hand.MAIN_HAND);Companion.face(l,q);
  }
  int next=k+(door?2:1);l.n.putInt("estateStep",next);
  if(next==plan.size()){
   if(stage==0){
    boolean closed=true;
    for(var e:plan.entrySet())if(!l.w.getBlockState(e.getKey()).isOf(e.getValue().getBlock()))closed=false;
    if(closed)for(int x:new int[]{-1,1}){
     var cow=EntityType.COW.create(l.w);var pos=at(x,0,3);
     if(cow!=null){cow.refreshPositionAndAngles(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);if(l.w.isSpaceEmpty(cow))l.w.spawnEntity(cow);}
    }
   }
   l.n.putLong("estateAt"+stage,origin.asLong());l.n.putInt("estate",stage+1);l.n.putInt("bestEstate",Math.max(stage+1,l.i("bestEstate")));
   l.n.remove("estateRun");new Trails(l).archive("Усадьба · "+names[stage]);l.love(3);l.say("Готово · "+names[stage]);
  }
  return "";
 }
 static String status(Journey.Life l){
  return names[Math.clamp(l.i("estate"),0,6)]+" · "+l.i("estateStep")+"/"+l.i("estateSize");
 }
 static void append(Journey.Life l,List<String> rows){
  rows.add(""+l.i("estate"));rows.add(l.yes("estateRun")?l.yes("estatePause")?"pause":"run":"idle");
  rows.add(l.yes("estateRun")?status(l):l.active("epreview")?"Участок · "+BlockPos.fromLong(l.n.getLong("plot22")).toShortString():"Встань в 3 блоках перед входом");
  rows.add(l.n.getString("estateWait"));
  for(int i=0;i<4;i++)rows.add(l.n.contains("estateAt"+i)?BlockPos.fromLong(l.n.getLong("estateAt"+i)).toShortString():"");
 }
}
