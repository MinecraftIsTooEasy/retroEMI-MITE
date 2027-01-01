package moddedmite.emi.mixin.inventory;

import moddedmite.emi.api.EMISlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Slot.class)
public class SlotMixin implements EMISlot {
    @Final @Shadow private int slotIndex;
    @Shadow protected boolean locked;

    @Override
    public int getSlotIndex() {
        return this.slotIndex;
    }

    @Inject(method = "<init>(Lnet/minecraft/inventory/IInventory;IIIZ)V", at = @At("RETURN"))
    public void setUnLocked(IInventory inventory, int slot_index, int display_x, int display_y, boolean accepts_large_items, CallbackInfo ci) {
        this.locked = false;
    }

    @Inject(method = "setLocked", at = @At("HEAD"), cancellable = true)
    public void setLocked(boolean locked, CallbackInfo info) {
        if (locked) {
            info.cancel();
        }
    }
}
