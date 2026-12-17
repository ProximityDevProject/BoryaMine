package borya.mixin;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
abstract class WindowTitle {
 @Inject(method="method_24287()Ljava/lang/String;",at=@At("RETURN"),cancellable=true,remap=false)
 private void borya$title(CallbackInfoReturnable<String> ci){
  ci.setReturnValue(borya.CatWindow.title());
 }
}
