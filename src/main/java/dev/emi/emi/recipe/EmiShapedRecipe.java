package dev.emi.emi.recipe;

import net.minecraft.util.ResourceLocation;
import com.google.common.collect.Lists;
import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiUtil;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import shims.java.com.unascribed.retroemi.RetroEMI;
import shims.java.net.minecraft.util.SyntheticIdentifier;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.block.material.Material;
import net.minecraft.item.crafting.ShapedRecipes;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class EmiShapedRecipe extends EmiCraftingRecipe {

	private final ShapedRecipes shaped_recipe;

	public EmiShapedRecipe(ShapedRecipes recipe, int craftingDifficulty) {
		this(recipe, craftingDifficulty, new SyntheticIdentifier(recipe));
	}

	public EmiShapedRecipe(ShapedRecipes recipe, float craftingDifficulty, ResourceLocation id) {
		super(padIngredients(recipe), EmiStack.of(EmiPort.getOutput(recipe)), id, false, null, craftingDifficulty);
        setRemainders(input, recipe);
		this.shaped_recipe = recipe;
	}

	public ResourceLocation legacyId() {
		return new SyntheticIdentifier(shaped_recipe);
	}

	@Override
	public Material getCraftLevel() {
		return this.shaped_recipe.getMaterialToCheckToolBenchHardnessAgainst();
	}

	public static void setRemainders(List<EmiIngredient> input, IRecipe recipe) {
		InventoryCrafting inv = EmiUtil.getCraftingInventory();
		for (int i = 0; i < input.size(); i++) {
			if (input.get(i).isEmpty()) {
				continue;
			}
			for (int j = 0; j < input.size(); j++) {
				if (j == i) {
					continue;
				}
				if (!input.get(j).isEmpty()) {
					inv.setInventorySlotContents(j, input.get(j).getEmiStacks().get(0).getItemStack().copy());
				}
			}
			List<EmiStack> stacks = input.get(i).getEmiStacks();
			for (EmiStack stack : stacks) {
				inv.setInventorySlotContents(i, stack.getItemStack().copy());
				if (stack.getItemStack().getItem().hasContainerItem()) {
					stack.setRemainder(EmiStack.of(stack.getItemStack().getItem().getContainerItem()));
				}
			}
			Arrays.fill(inv.stackList, null);
		}
	}
	
	public static List<EmiIngredient> padIngredients(ShapedRecipes recipe) {
		return padIngredients(recipe.recipeWidth, recipe.recipeHeight,
				Arrays.stream(recipe.recipeItems).map(RetroEMI::wildcardIngredient).collect(Collectors.toList()));
	}


	public static List<EmiIngredient> padIngredients(int width, int height, List<EmiIngredient> in) {
		List<EmiIngredient> list = Lists.newArrayList();
		int i = 0;
		for (int y = 0; y < 3; y++) {
			for (int x = 0; x < 3; x++) {
				if (x >= width || y >= height || i >= in.size()) {
					list.add(EmiStack.EMPTY);
				} else {
					list.add(in.get(i++));
				}
			}
		}
		return list;
	}
}
