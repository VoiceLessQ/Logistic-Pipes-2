package logisticspipes.platform.fabric;

import javax.annotation.Nullable;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import com.google.gson.JsonObject;

import logisticspipes.platform.RecipePlatform;
import logisticspipes.platform.fabric.recipe.FabricNBTIngredient;

public final class FabricRecipePlatform implements RecipePlatform {

	@Override
	public Ingredient nbtIngredient(ItemStack... stacks) {
		return FabricNBTIngredient.fromStacks(stacks);
	}

	@Nullable
	@Override
	public JsonObject nbtIngredientJson(Object ingredient) {
		if (ingredient instanceof FabricNBTIngredient nbtIng) {
			return nbtIng.toJson();
		}
		if (ingredient instanceof Ingredient ing && ing.getCustomIngredient() instanceof FabricNBTIngredient nbtIng) {
			return nbtIng.toJson();
		}
		return null;
	}

	@Nullable
	@Override
	public DyeColor dyeColor(ItemStack stack) {
		if (stack.getItem() instanceof DyeItem dye) {
			return dye.getDyeColor();
		}
		for (int x = 0; x < DyeColor.BLACK.getId(); x++) {
			DyeColor color = DyeColor.byId(x);
			TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dyes/" + color.getName()));
			if (stack.is(tag)) {
				return color;
			}
		}
		return null;
	}
}
