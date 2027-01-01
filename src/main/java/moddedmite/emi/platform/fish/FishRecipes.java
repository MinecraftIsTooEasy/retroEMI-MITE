package moddedmite.emi.platform.fish;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.recipe.EmiBrewingRecipe;
import dev.emi.emi.recipe.EmiCookingRecipe;
import dev.emi.emi.recipe.EmiShapedRecipe;
import dev.emi.emi.runtime.EmiReloadLog;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.*;
import org.moddedmite.fishloader.builtin.highway.game.crafting.CraftingPacks;
import shims.java.net.minecraft.util.SyntheticIdentifier;

import java.util.ArrayList;
import java.util.List;

public final class FishRecipes {
    private FishRecipes() {}

    public static ResourceLocation id(Identifier key) {
        return new ResourceLocation(key.getNamespace(), key.getPath(), false);
    }

    public static ResourceLocation id(IRecipe recipe) {
        var key = CraftingPacks.recipeId(recipe);
        return key == null ? new SyntheticIdentifier(recipe) : id(key);
    }

    public static EmiRecipe matching(InventoryCrafting grid) {
        var client = Minecraft.getMinecraft();
        var input = new CraftingInput(grid, client.thePlayer);
        return RecipeManager.current().getRecipeFor(RecipeType.CRAFTING, input, client.theWorld)
                .map(holder -> EmiApi.getRecipeManager().getRecipe(id(holder.id()))).orElse(null);
    }

    private static EmiIngredient alternatives(List<ItemStack> items) {
        return EmiIngredient.of(items.stream().map(EmiStack::of).toList());
    }

    public static void addCrafting(EmiRegistry registry, RecipeHolder<CraftingRecipe> holder) {
        var recipe = holder.value();
        var output = recipe.displayResult();
        if (output == null) return;
        var slots = new ArrayList<EmiIngredient>();
        for (var display : recipe.displays()) {
            if (display.isEmpty()) {
                slots.add(EmiStack.EMPTY);
            } else {
                var ingredient = alternatives(display.get().items());
                if (ingredient.isEmpty()) return;
                slots.add(ingredient);
            }
        }
        if (slots.isEmpty() || slots.size() > 9) return;
        int width = recipe.width();
        var inputs = width == 0 ? slots : EmiShapedRecipe.padIngredients(width, slots.size() / width, slots);
        // Keep the full display alternatives. The MITE projection only supplies workbench rules.
        var projection = CraftingPacks.projection(recipe);
        float difficulty = projection == null ? 0 : projection.getUnmodifiedDifficulty();
        Material tier = projection == null ? Material.air : projection.getMaterialToCheckToolBenchHardnessAgainst();
        EmiShapedRecipe.setRemainders(inputs, projection);
        registry.addRecipe(new EmiCraftingRecipe(inputs, EmiStack.of(output), id(holder.id()), width == 0, null, difficulty) {
            @Override public Material getCraftLevel() { return tier; }
            @Override public boolean canFit(int w, int h) {
                return shapeless ? input.size() <= w * h : super.canFit(w, h);
            }
        });
    }

    public static void addSmelting(EmiRegistry registry) {
        for (var holder : registry.getFishRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) {
            try {
                var recipe = holder.value();
                var stacks = recipe.input().display().items();
                if (stacks.isEmpty()) continue;
                var sample = stacks.getFirst();
                int count = recipe.consumption(new SingleRecipeInput(sample), 0);
                var input = alternatives(stacks).setAmount(count);
                var outputs = recipe.displayResults();
                for (int i = 0; i < outputs.size(); i++) {
                    var output = outputs.get(i);
                    var key = i == 0 ? id(holder.id()) : new ResourceLocation(holder.id() + "/alternative_" + i, false);
                    int heat = MiteRules.minimumHeat(sample, recipe.heatLevel());
                    // R196 sand produces sandstone at heat 1, glass at higher heat.
                    if (outputs.size() > 1) heat = i == 0 ? Math.max(2, heat) : 1;
                    registry.addRecipe(new EmiCookingRecipe(key, input, output, VanillaEmiRecipeCategories.SMELTING, 0,
                            output.getExperienceReward(), heat));
                }
            } catch (RuntimeException ex) {
                EmiReloadLog.warn("Failed to load smelting recipe " + holder.id(), ex);
            }
        }
    }

    private static EmiIngredient potion(PotionIngredient ingredient) {
        var items = ingredient.ingredient().display().items();
        if (ingredient.potions().isEmpty()) return alternatives(items);
        var matches = new ArrayList<ItemStack>();
        for (var item : items) {
            for (var potion : BuiltInRegistries.POTION.holders()) {
                var stack = PotionContents.createItemStack(item.getItem(), potion);
                if (ingredient.test(stack)) matches.add(stack);
            }
        }
        return alternatives(matches);
    }

    public static void addBrewing(EmiRegistry registry) {
        for (var holder : registry.getFishRecipeManager().getAllRecipesFor(RecipeType.BREWING)) {
            try {
                var recipe = holder.value();
                var input = potion(recipe.getInput());
                var reagent = potion(recipe.getReagent());
                if (!input.isEmpty() && !reagent.isEmpty()) {
                    registry.addRecipe(new EmiBrewingRecipe(input, reagent, EmiStack.of(recipe.displayResult()), id(holder.id())));
                }
            } catch (RuntimeException ex) {
                EmiReloadLog.warn("Failed to load brewing recipe " + holder.id(), ex);
            }
        }
    }
}
