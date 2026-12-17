package borya;
import net.minecraft.util.Identifier;
import java.nio.file.*;
import java.util.Properties;
public final class ViewPrefs{
 public static int count=75;
 static int hud=75,letters=100,size=1,smooth=1,corner=1;
 public static Identifier font;
 static final Path path=net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("boryacraft.properties");
 static void load(){
  Properties p=new Properties();
  if(Files.isRegularFile(path))try(var in=Files.newInputStream(path)){p.load(in);}catch(Exception ignored){}
  count=get(p,"count",75,55,110);hud=get(p,"hud",75,50,125);letters=get(p,"letters",100,80,110);
  size=get(p,"font",1,0,3);smooth=get(p,"smooth",1,0,2);corner=get(p,"corner",1,0,3);
  CompassHud.mode=get(p,"mode",0,0,2);apply();
 }
 static int get(Properties p,String key,int fallback,int lo,int hi){
  try{return Math.clamp(Integer.parseInt(p.getProperty(key)),lo,hi);}catch(Exception ex){return fallback;}
 }
 static void apply(){font=size==3?null:Identifier.of("boryajourney","book"+size+smooth);}
 static void save(){
  apply();
  try{Files.writeString(path,"count="+count+"\nhud="+hud+"\nletters="+letters+"\nfont="+size+"\nsmooth="+smooth+"\ncorner="+corner+"\nmode="+CompassHud.mode+"\n");}catch(java.io.IOException ignored){}
 }
 static String[] labels(){return new String[]{
  "Шрифт · "+new String[]{"малый","обычный","крупный","игровой"}[size],
  "Сглаживание · "+(size==3?"игровое":new String[]{"1×","3×","5×"}[smooth]),
  "Цифры предметов · "+count+"%",
  "Текст книги · "+letters+"%",
  "Панель · "+hud+"%",
  new String[]{"Слева вверху","Справа вверху","Слева внизу","Справа внизу"}[corner],
  new String[]{"Полная панель","Кратко","Панель скрыта"}[CompassHud.mode],"По умолчанию"};
 }
 static void change(int i){
  switch(i){
   case 0->size=(size+1)%4;case 1->{if(size==3)size=1;smooth=(smooth+1)%3;}
   case 2->count=count>=100?55:count+5;case 3->letters=letters>=110?80:letters+5;
   case 4->hud=hud>=125?50:hud+5;case 5->corner=(corner+1)%4;case 6->CompassHud.mode=(CompassHud.mode+1)%3;
   case 7->{count=hud=75;letters=100;size=corner=smooth=1;CompassHud.mode=0;}
  }
  save();
 }
}
