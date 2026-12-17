package borya.mixin;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(DrawContext.class)
abstract class ItemCount {
 @Redirect(method="method_51432",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_51433(Lnet/minecraft/class_327;Ljava/lang/String;IIIZ)I",remap=false),remap=false)
 private int borya$count(DrawContext c,TextRenderer font,String s,int x,int y,int color,boolean shadow){
  float k=borya.ViewPrefs.count/100f;
  var m=c.getMatrices();m.push();m.translate(x+font.getWidth(s)*(1-k),y+9*(1-k),0);m.scale(k,k,1);
  int result=c.drawText(font,s,0,0,color,shadow);m.pop();return result;
 }
}
