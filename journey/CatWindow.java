package borya;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.*;
import org.lwjgl.system.MemoryStack;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
public final class CatWindow {
 static final List<String> facts=List.of(
 "Кошки узнают голос хозяина","Усы кошки чувствуют движение воздуха","Кошки могут поворачивать уши независимо друг от друга",
 "У кошек есть третье веко","Кошки различают ультразвук","Кошки почти не ощущают сладкого вкуса",
 "Узоры на кошачьем носу индивидуальны","Кошки помогают себе хвостом держать равновесие",
 "Котята рождаются с закрытыми глазами","У кошек есть усы даже на передних лапах",
 "Шершавость кошачьему языку придают крошечные сосочки","Домашние кошки особенно активны на рассвете и в сумерках",
 "Кошки могут мурлыкать и на вдохе, и на выдохе","Зрачки домашней кошки сужаются до вертикальных щелей",
 "Медленное моргание помогает кошкам общаться с людьми","Кошки оставляют запаховые метки, когда трутся щекой");
 static final String fact=facts.get(ThreadLocalRandom.current().nextInt(facts.size()));
 public static String title(){return "BoryaCraft • Боря • 2.2.0 — "+fact;}
 static void icon(MinecraftClient client){
  if(System.getProperty("os.name","").startsWith("Mac"))return;
  try(var stack=MemoryStack.stackPush();var stream=CatWindow.class.getResourceAsStream("/assets/boryajourney/face.png")){
   if(stream==null)return;
   byte[] file=stream.readAllBytes();
   var buf=stack.malloc(file.length);buf.put(file).flip();
   var width=stack.mallocInt(1);var height=stack.mallocInt(1);
   var pixels=org.lwjgl.stb.STBImage.stbi_load_from_memory(buf,width,height,stack.mallocInt(1),4);
   if(pixels==null)return;
   try{
    var icons=GLFWImage.malloc(1,stack);icons.width(width.get(0)).height(height.get(0)).pixels(pixels);
    GLFW.glfwSetWindowIcon(client.getWindow().getHandle(),icons);
   }finally{org.lwjgl.stb.STBImage.stbi_image_free(pixels);}
  }catch(Exception e){System.err.println("Borya icon: "+e);}
 }
}
