package moddedmite.emi.api;

import moddedmite.emi.platform.fish.FishRecipes;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.data.EmiData;
import dev.emi.emi.data.EmiRemoveFromIndex;
import moddedmite.emi.util.MinecraftServerHelper;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;

public final class EmiExclusions {
    private EmiExclusions() {}

    public static Block hideFromEMI(Block block) {
        for (int i = 0; i < 16; i++) hideFromEMI(block, i);
        return block;
    }

    public static Block hideFromEMI(Block block, int metadata) {
        if (!MinecraftServerHelper.isServer()) hideFromEMI(new ItemStack(block, 1, metadata));
        return block;
    }

    public static Item hideFromEMI(Item item) {
        if (!MinecraftServerHelper.isServer()) {
            for (int i = 0; i < 16; i++) hideFromEMI(new ItemStack(item, 1, i));
        }
        return item;
    }

    public static ItemStack hideFromEMI(ItemStack stack) {
        if (!MinecraftServerHelper.isServer()) EmiRemoveFromIndex.removed.add(EmiStack.of(stack));
        return stack;
    }

    public static IRecipe hideFromEMI(IRecipe recipe) {
        if (!MinecraftServerHelper.isServer()) EmiData.hideRecipe(FishRecipes.id(recipe));
        return recipe;
    }
}
