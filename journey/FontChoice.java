package borya.mixin;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Style.class)
abstract class FontChoice {
 @Inject(method="method_27708",at=@At("RETURN"),cancellable=true,remap=false)
 private void borya$font(CallbackInfoReturnable<Identifier> ci){
  if(Style.DEFAULT_FONT_ID.equals(ci.getReturnValue())&&borya.ViewPrefs.font!=null)ci.setReturnValue(borya.ViewPrefs.font);
 }
}
