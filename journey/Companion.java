package borya;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.*;
import net.minecraft.text.Text;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.*;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.entity.BoryaEntity;

public final class Companion {
 static NbtCompound controller(ServerPlayerEntity p,BoryaEntity b){
  var book=p.getServer().getOverworld().getPersistentStateManager().getOrCreate(Journey.Book.TYPE,"borya_journey");
  String key="companion-"+b.getUuidAsString();
  if(!book.root.contains(key))book.root.put(key,new NbtCompound());
  book.markDirty();return book.root.getCompound(key);
 }
 public static boolean free(ServerPlayerEntity p,BoryaEntity b){
  if(b==null)return false;
  var n=controller(p,b);
  if(!n.containsUuid("user")||p.getUuid().equals(n.getUuid("user"))||n.getLong("expires")<=p.getServerWorld().getTime())return true;
  var owner=p.getServer().getPlayerManager().getPlayer(n.getUuid("user"));
  return owner==null||owner.isSpectator()||!owner.isAlive()||owner.getWorld()!=b.getWorld()||owner.distanceTo(b)>128;
 }
 static boolean claim(Journey.Life l){
  if(!free(l.p,l.b))return false;
  var n=controller(l.p,l.b);n.putInt("appearance",Wardrobe.look(l));n.putUuid("user",l.p.getUuid());n.putLong("expires",l.now+1200);return true;
 }
 public static boolean wheel(ServerPlayerEntity p){
  var l=new Journey.Life(p);
  if(p.isSpectator()||l.b==null||!claim(l)||busy(l)){l.say("Сейчас я занят или далеко");return false;}return true;
 }
 static boolean busy(Journey.Life l){return l.yes("building")||l.yes("estateRun")||l.i("annex")!=0;}
 static boolean allowed(Journey.Life l){
  return l.p.getAbilities().allowModifyWorld&&!l.p.isSpectator()&&(l.w.getServer().isSingleplayer()&&!l.w.getServer().isRemote()||l.w.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING))&&free(l.p,l.b);
 }
 static void face(Journey.Life l,BlockPos q){
  var v=q.toCenterPos();var b=l.b;
  b.eyes().глядетьГоловой(v,12);
  b.getLookControl().lookAt(v.x,v.y,v.z,60,55);
  b.setBodyYaw((float)Math.toDegrees(Math.atan2(v.z-b.getZ(),v.x-b.getX()))-90);
 }
 static class Bag extends SimpleInventory {
  final Journey.Life l;
  Bag(Journey.Life life){
   super(9);l=life;
   Inventories.readNbt(l.n.getCompound("satchel"),getHeldStacks(),l.w.getRegistryManager());
  }
  public boolean canPlayerUse(PlayerEntity p){return p==l.p&&l.b!=null&&l.b.isAlive()&&p.getWorld()==l.b.getWorld()&&p.distanceTo(l.b)<9&&!p.isSpectator();}
  public void markDirty(){
   super.markDirty();
   l.n.put("satchel",Inventories.writeNbt(new NbtCompound(),getHeldStacks(),l.w.getRegistryManager()));
   l.w.getServer().getOverworld().getPersistentStateManager().getOrCreate(Journey.Book.TYPE,"borya_journey").markDirty();
  }
 }
 static Bag bag(Journey.Life l){
  if(l.p.currentScreenHandler instanceof GenericContainerScreenHandler h&&h.getInventory() instanceof Bag b)return b;
  return new Bag(l);
 }
 static String command(Journey.Life l,String a){
  if(!l.near||l.b.distanceTo(l.p)>=9)return "Подойди к Боре";
  if(a.equals("bag")){
   if(l.p.currentScreenHandler!=l.p.playerScreenHandler)return "Закрой контейнер";
   l.p.openHandledScreen(new SimpleNamedScreenHandlerFactory((id,inv,p)->new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X1,id,inv,new Bag(l),1),Text.literal("Боря · твои припасы")));
   return "";
  }
  if(a.equals("releasecat")){
   if(busy(l))return "Сначала закончи стройку";
   controller(l.p,l.b).remove("user");return "Теперь Боря свободен";
  }
  if(a.equals("feedbag")){
   if(l.b.meters().value("сытость")>=10)return "Я сыт";
   var bag=bag(l);
   for(var s:bag.getHeldStacks())if(s.isOf(Items.BREAD)||s.isOf(Items.COD)||s.isOf(Items.SALMON)||s.isOf(Items.COOKED_COD)||s.isOf(Items.COOKED_SALMON)){
    s.decrement(1);bag.markDirty();l.b.meters().set("сытость",Math.min(10,l.b.meters().value("сытость")+4));return "Перекус из сумки";
   }
   return "Положи хлеб, треску или лосося";
  }
  if(a.equals("unmark")){l.n.remove("waypoint");l.n.remove("walking");return "Метка снята";}
  if(!(l.p.raycast(6,1,false) instanceof BlockHitResult h)||h.getType()!=HitResult.Type.BLOCK)return "Посмотри на блок в шести шагах";
  var q=h.getBlockPos();var dest=q.offset(h.getSide());var w=l.w;
  if(!w.isChunkLoaded(q)||!w.canPlayerModifyAt(l.p,q)||!w.getWorldBorder().contains(q))return "Точка недоступна";
  if(a.equals("bedmark")){
   var head=Wheel.кровать(l.p,q.asLong());
   if(head==null||w.getRegistryKey()!=World.OVERWORLD||!allowed(l)||!w.canPlayerModifyAt(l.p,head)||!(w.getBlockState(head).getBlock() instanceof BedBlock)||w.getBlockState(head).get(BedBlock.OCCUPIED)||l.b.кровать().несёт())return "Нужна свободная кровать";
   l.b.кровать().назначить(l.b,head);face(l,head);l.note("Кровать · "+head.toShortString());return "Здесь буду спать";
  }
  if(a.equals("markplace")){
   if(!allowed(l)||!w.canPlayerModifyAt(l.p,dest)||!w.getWorldBorder().contains(dest)||!w.isAir(dest)||!w.getOtherEntities(null,new Box(dest)).isEmpty())return "Место занято";
   var bag=bag(l);
   for(var s:bag.getHeldStacks()){
    if(s.isEmpty()||!s.getComponentChanges().isEmpty()||!(s.getItem() instanceof BlockItem bi))continue;
    var block=bi.getBlock();
    if(!Set.of(Blocks.OAK_PLANKS,Blocks.SPRUCE_PLANKS,Blocks.COBBLESTONE,Blocks.STONE_BRICKS,Blocks.GLASS,Blocks.TORCH,Blocks.LANTERN,Blocks.OAK_LOG).contains(block))continue;
    var state=block.getDefaultState();
    if(!state.canPlaceAt(w,dest)||!w.setBlockState(dest,state,Block.NOTIFY_ALL))return "Нужна опора";
    s.decrement(1);bag.markDirty();face(l,dest);l.b.swingHand(net.minecraft.util.Hand.MAIN_HAND);return "Поставил · "+dest.toShortString();
   }
   return "Нет подходящих блоков в сумке";
  }
  if(!w.isAir(dest)||!w.isAir(dest.up())||!w.getBlockState(dest.down()).isSideSolidFullSquare(w,dest.down(),Direction.UP))return "Укажи на ровную землю";
  l.n.putLong("waypoint",dest.asLong());l.n.putString("markerWorld",w.getRegistryKey().getValue().toString());
  face(l,dest);
  if(a.equals("walkmark")){
   if(!l.b.getNavigation().startMovingTo(dest.getX()+.5,dest.getY(),dest.getZ()+.5,1))return "Нет пути к метке";
   l.n.putLong("walking",l.now+200);
  }
  return "Метка · "+dest.toShortString();
 }
 static void tick(Journey.Life l){
  if(!l.n.contains("waypoint")||!l.n.getString("markerWorld").equals(l.w.getRegistryKey().getValue().toString()))return;
  var q=BlockPos.fromLong(l.n.getLong("waypoint"));
  if(!q.isWithinDistance(l.p.getPos(),48))return;
  l.w.spawnParticles(l.p,net.minecraft.particle.ParticleTypes.END_ROD,false,q.getX()+.5,q.getY()+.6,q.getZ()+.5,5,.12,.5,.12,.01);
  if(l.active("walking")&&l.near&&!busy(l)&&free(l.p,l.b)){
   if(q.isWithinDistance(l.b.getPos(),1.7)){l.n.remove("walking");l.say("Я на месте");}
   else l.b.getNavigation().startMovingTo(q.getX()+.5,q.getY(),q.getZ()+.5,1);
  }
 }
}
