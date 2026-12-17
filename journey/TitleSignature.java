package borya.mixin;
import borya.Hearth;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
abstract class TitleSignature {
 @Shadow(remap=false) private SplashTextRenderer field_2586;
 @Unique private Hearth borya$menu;
 @Inject(method="method_25426()V",at=@At("TAIL"),remap=false)
 private void borya$signature(CallbackInfo ci){
  field_2586=new SplashTextRenderer("By GG_godd");
  borya$menu=new Hearth((TitleScreen)(Object)this);
 }
 @Inject(method="method_25394",at=@At("HEAD"),cancellable=true,remap=false)
 private void borya$render(DrawContext ctx,int mouseX,int mouseY,float delta,CallbackInfo ci){
  if(borya$menu!=null){
   borya$menu.render((TitleScreen)(Object)this,ctx,mouseX,mouseY,delta,field_2586);
   ci.cancel();
  }
 }
}
