package logisticspipes.platform.forge;

import javax.annotation.Nullable;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import com.google.gson.JsonObject;

import logisticspipes.platform.RecipePlatform;
import logisticspipes.platform.forge.recipe.ForgeNBTIngredient;

public final class ForgeRecipePlatform implements RecipePlatform {

	@Override
	public Ingredient nbtIngredient(ItemStack... stacks) {
		return ForgeNBTIngredient.fromStacks(stacks);
	}

	@Nullable
	@Override
	public JsonObject nbtIngredientJson(Object ingredient) {
		return ingredient instanceof ForgeNBTIngredient nbtIng ? nbtIng.toJson() : null;
	}

	@Nullable
	@Override
	public DyeColor dyeColor(ItemStack stack) {
		return DyeColor.getColor(stack);
	}
}
