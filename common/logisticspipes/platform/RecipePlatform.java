package logisticspipes.platform;

import javax.annotation.Nullable;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import com.google.gson.JsonObject;

public interface RecipePlatform {

	RecipePlatform INSTANCE = Services.load(RecipePlatform.class);

	Ingredient nbtIngredient(ItemStack... stacks);

	@Nullable
	JsonObject nbtIngredientJson(Object ingredient);

	@Nullable
	DyeColor dyeColor(ItemStack stack);
}
