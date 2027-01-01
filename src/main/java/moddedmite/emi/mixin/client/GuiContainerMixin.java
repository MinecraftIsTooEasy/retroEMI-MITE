package moddedmite.emi.mixin.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import shims.java.com.unascribed.retroemi.REMIMixinHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiContainer.class)
public class GuiContainerMixin {
    @Inject(method = "onGuiClosed", at = @At("HEAD"), cancellable = true)
    private void keepContainerOpenForEMIScreen(CallbackInfo ci) {
        if (REMIMixinHooks.consumeKeepContainerOpenForEmiScreen()) {
            ci.cancel();
        }
    }

    @Inject(method = "drawSlotInventory", at = @At(value = "RETURN"))
    private void drawSlot(Slot par1Slot, CallbackInfo ci) {
        REMIMixinHooks.drawSlot(par1Slot);
    }
}
