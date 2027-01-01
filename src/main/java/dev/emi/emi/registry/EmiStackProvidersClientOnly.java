package dev.emi.emi.registry;

import moddedmite.emi.platform.fish.FishRecipes;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import moddedmite.emi.api.EMISlotCrafting;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotCrafting;
import org.jetbrains.annotations.Nullable;


public class EmiStackProvidersClientOnly {
	@Nullable
	public static EmiStackInteraction getEmiStackInteraction(Slot s, ItemStack stack) {
		if (s instanceof SlotCrafting craf) {
			// Emi be making assumptions
			try {
				InventoryCrafting inv = (InventoryCrafting) ((EMISlotCrafting) craf).getCraftMatrix();
				EmiRecipe recipe = FishRecipes.matching(inv);
				if (recipe != null) return new EmiStackInteraction(EmiStack.of(stack), recipe, false);
			} catch (Exception e) {
			}
		}
		return null;
	}
}
