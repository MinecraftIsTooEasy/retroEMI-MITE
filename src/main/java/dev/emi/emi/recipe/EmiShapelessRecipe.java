package dev.emi.emi.recipe;

import net.minecraft.util.ResourceLocation;
import dev.emi.emi.EmiPort;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.stack.EmiStack;
import shims.java.com.unascribed.retroemi.RetroEMI;
import shims.java.net.minecraft.util.SyntheticIdentifier;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.item.crafting.ShapelessRecipes;

import java.util.List;
import java.util.stream.Collectors;

public class EmiShapelessRecipe extends EmiCraftingRecipe {

	private final ShapelessRecipes shapeless_recipe;

	public EmiShapelessRecipe(ShapelessRecipes recipe, float craftingDifficulty) {
		this(recipe, craftingDifficulty, new SyntheticIdentifier(recipe));
	}

	public EmiShapelessRecipe(ShapelessRecipes recipe, float craftingDifficulty, ResourceLocation id) {
		super(((List<ItemStack>) recipe.recipeItems).stream().map(RetroEMI::wildcardIngredient).collect(Collectors.toList()),
				EmiStack.of(EmiPort.getOutput(recipe)), id, null, craftingDifficulty);
        EmiShapedRecipe.setRemainders(input, recipe);
		this.shapeless_recipe = recipe;
	}


	public ResourceLocation legacyId() {
		return new SyntheticIdentifier(shapeless_recipe);
	}

	@Override
	public Material getCraftLevel() {
		return this.shapeless_recipe.getMaterialToCheckToolBenchHardnessAgainst();
	}

	@Override
	public boolean canFit(int width, int height) {
		return input.size() <= width * height;
	}
}
