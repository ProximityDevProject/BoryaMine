package borya;
import net.minecraft.item.*;
import net.minecraft.block.*;
import net.minecraft.block.enums.*;
import java.util.*;

final class Supplies {
 final Journey.Life l;final Companion.Bag bag;
 final Map<Item,Integer> total=new LinkedHashMap<>(),fee=new LinkedHashMap<>();
 final int stage,food,wear;final Item[] tools;
 static final int[] meals={16,24,36,54,81,122,183};
 static final Item[] provisions={Items.BREAD,Items.COOKED_COD,Items.COOKED_SALMON,Items.COD,Items.SALMON};
 Supplies(Journey.Life life,Map<Item,Integer> blocks,int tier,boolean started){
  l=life;bag=Companion.bag(l);stage=tier;total.putAll(blocks);
  food=started?0:meals[tier];wear=started?0:8*(tier+1);
  tools=started?new Item[0]:tier==0?new Item[]{Items.WOODEN_AXE,Items.WOODEN_PICKAXE}:new Item[]{Estate.gear[tier-1]};
  if(started)return;
  if(stage==0){
   fee.put(Items.OAK_LOG,Math.max(0,64-total.getOrDefault(Items.OAK_LOG,0)));
   fee.put(Items.OAK_PLANKS,Math.max(0,128-total.getOrDefault(Items.OAK_PLANKS,0)));
  }else{
   // Reserve ten percent of bulk construction materials for cuts and scaffolding.
   for(var e:blocks.entrySet())if(e.getValue()>=10&&e.getKey() instanceof BlockItem)fee.put(e.getKey(),(e.getValue()+9)/10);
   if(stage==1)fee.put(Items.WHEAT,16);
  }
  fee.forEach((it,n)->total.merge(it,n,Integer::sum));
 }
 List<ItemStack> stacks(){var list=new ArrayList<>(bag.getHeldStacks());list.addAll(l.p.getInventory().main);return list;}
 int count(Item it){int n=0;for(var s:stacks())if(s.isOf(it)&&s.getComponentChanges().isEmpty())n+=s.getCount();return n;}
 int foodCount(){int n=count(Items.BREAD);if(stage>0)n+=count(Items.COOKED_COD)+count(Items.COOKED_SALMON)+count(Items.COD)+count(Items.SALMON);return n;}
 ItemStack find(Item it){
  for(var s:stacks())if(s.isOf(it)&&s.getMaxDamage()-s.getDamage()>wear)return s;
  return ItemStack.EMPTY;
 }
 void spend(Item it,int n){
  if(l.p.isCreative()||n==0)return;
  for(var s:stacks())if(s.isOf(it)&&s.getComponentChanges().isEmpty()){
   int take=Math.min(n,s.getCount());s.decrement(take);n-=take;if(n==0)break;
  }
  bag.markDirty();l.p.getInventory().markDirty();
 }
 String pay(){
  if(l.p.isCreative())return "";
  for(var it:tools)if(find(it).isEmpty())return Labels.name(it)+" · прочность > "+wear;
  if(foodCount()<food)return "Не хватает еды · "+(food-foodCount());
  for(var e:total.entrySet())if(count(e.getKey())<e.getValue())return "Не хватает · "+Labels.name(e.getKey());
  for(var it:tools){var s=find(it);s.setDamage(s.getDamage()+wear);}
  fee.forEach(this::spend);
  int left=food;
  for(var it:provisions){int n=Math.min(left,count(it));spend(it,n);left-=n;if(left==0)break;}
  return "";
 }
 String lines(){
  var rows=new ArrayList<String>();
  for(Item it:tools)rows.add((find(it).isEmpty()?"-":"+")+Labels.name(it)+" > "+wear);
  if(food>0)rows.add((foodCount()>=food?"+":"-")+(stage==0?"Хлеб":"Хлеб и рыба")+" "+foodCount()+"/"+food);
  for(var e:total.entrySet()){
   int n=count(e.getKey());rows.add((n>=e.getValue()?"+":"-")+Labels.name(e.getKey())+" "+n+"/"+e.getValue());
  }
  return String.join("|",rows);
 }
 static Supplies forBook(Journey.Life l,boolean estate){
  if(estate){
   var e=new Estate(l);
   return new Supplies(l,e.remaining(),e.stage+1,l.yes("estateRun"));
  }
  var lodge=Lodge.saved(l);
  return new Supplies(l,lodge.remaining(),0,l.yes("building"));
 }
 static Map<Item,Integer> remaining(Collection<BlockState> plan,int skip){
  Map<Item,Integer> cost=new LinkedHashMap<>();
  for(var s:plan){
   if(skip-->0||s.isAir()||s.getBlock() instanceof BedBlock&&s.get(BedBlock.PART)==BedPart.HEAD||s.getBlock() instanceof DoorBlock&&s.get(DoorBlock.HALF)==DoubleBlockHalf.UPPER)continue;
   cost.merge(s.getBlock().asItem(),1,Integer::sum);
  }
  return cost;
 }
}
