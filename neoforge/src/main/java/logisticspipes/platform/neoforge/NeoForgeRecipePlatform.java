package logisticspipes.platform.neoforge;

import javax.annotation.Nullable;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import com.google.gson.JsonObject;

import logisticspipes.platform.RecipePlatform;
import logisticspipes.recipes.NBTIngredient;

public final class NeoForgeRecipePlatform implements RecipePlatform {

	@Override
	public Ingredient nbtIngredient(ItemStack... stacks) {
		return NBTIngredient.fromStacks(stacks);
	}

	@Nullable
	@Override
	public JsonObject nbtIngredientJson(Object ingredient) {
		if (ingredient instanceof NBTIngredient nbtIng) {
			return nbtIng.toJson().getAsJsonObject();
		}
		if (ingredient instanceof Ingredient ing && ing.getCustomIngredient() instanceof NBTIngredient nbtIng) {
			return nbtIng.toJson().getAsJsonObject();
		}
		return null;
	}

	@Nullable
	@Override
	public DyeColor dyeColor(ItemStack stack) {
		return DyeColor.getColor(stack);
	}
}
