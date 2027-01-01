package moddedmite.emi.mixin.client;

import dev.emi.emi.EmiPort;
import dev.emi.emi.screen.BoMScreen;
import dev.emi.emi.screen.EmiScreenManager;
import dev.emi.emi.screen.RecipeScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import shims.java.com.unascribed.retroemi.REMIMixinHooks;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow private ReloadableResourceManager mcResourceManager;

    @Inject(method = "startGame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;loadScreen()V", shift = At.Shift.BEFORE))
    private void registerReloadListeners(CallbackInfo ci) {
        //Added with EMI
        EmiPort.registerReloadListeners(this.mcResourceManager);
    }

    @Inject(method = "displayGuiScreen", at = @At("HEAD"))
    private void keepContainerOpenForEMIScreen(GuiScreen screen, CallbackInfo ci) {
        REMIMixinHooks.setKeepContainerOpenForEmiScreen(screen instanceof RecipeScreen || screen instanceof BoMScreen);
    }

    @Inject(method = "displayGuiScreen", at = @At("TAIL"))
    private void clearKeepContainerOpenForEMIScreen(GuiScreen screen, CallbackInfo ci) {
        REMIMixinHooks.setKeepContainerOpenForEmiScreen(false);
    }

    @Redirect(method = "runTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiScreen;allowsImposedChat()Z"))
    public boolean allowsImposedChat(GuiScreen guiScreen) {
        return !EmiScreenManager.search.isFocused() && guiScreen.allowsImposedChat();
    }
}
