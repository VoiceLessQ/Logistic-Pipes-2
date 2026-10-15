package logisticspipes.platform.forge;

import com.mojang.serialization.MapCodec;

import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import logisticspipes.LPConstants;
import logisticspipes.platform.forge.recipe.ForgeBetaRecipesCondition;
import logisticspipes.platform.forge.recipe.ForgeClassicBetaRecipesCondition;
import logisticspipes.platform.forge.recipe.ForgeCraftingMk2Mk3Condition;
import logisticspipes.platform.forge.recipe.ForgeNBTIngredient;

public final class ForgeRecipeRegistries {

	private ForgeRecipeRegistries() {}

	private static final DeferredRegister<IIngredientSerializer<?>> INGREDIENT_SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.Keys.INGREDIENT_SERIALIZERS, LPConstants.LP_MOD_ID);

	private static final DeferredRegister<MapCodec<? extends ICondition>> RECIPE_CONDITIONS =
			DeferredRegister.create(ForgeRegistries.Keys.CONDITION_SERIALIZERS, LPConstants.LP_MOD_ID);

	static {
		INGREDIENT_SERIALIZERS.register("nbt", () -> ForgeNBTIngredient.SERIALIZER);
		RECIPE_CONDITIONS.register("beta_recipes", () -> ForgeBetaRecipesCondition.CODEC);
		RECIPE_CONDITIONS.register("crafting_mk2_mk3", () -> ForgeCraftingMk2Mk3Condition.CODEC);
		RECIPE_CONDITIONS.register("classic_beta_recipes", () -> ForgeClassicBetaRecipesCondition.CODEC);
	}

	static void register(IEventBus modEventBus) {
		INGREDIENT_SERIALIZERS.register(modEventBus);
		RECIPE_CONDITIONS.register(modEventBus);
	}
}
