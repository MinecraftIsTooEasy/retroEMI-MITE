package moddedmite.emi.util;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;

public class TileEntityFurnaceHelper extends TileEntityFurnace {
    public static boolean isItemFuelS(ItemStack item_stack) {
        return item_stack.getItem().getHeatLevel(item_stack) > 0;
    }
}
