package logisticspipes.platform.fabric.recipe;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

public final class FabricRecipeRegistries {

	private FabricRecipeRegistries() {}

	public static void register() {
		CustomIngredientSerializer.register(FabricNBTIngredient.SERIALIZER);
		ResourceConditions.register(FabricBetaRecipesCondition.TYPE);
		ResourceConditions.register(FabricCraftingMk2Mk3Condition.TYPE);
		ResourceConditions.register(FabricClassicBetaRecipesCondition.TYPE);
	}
}
