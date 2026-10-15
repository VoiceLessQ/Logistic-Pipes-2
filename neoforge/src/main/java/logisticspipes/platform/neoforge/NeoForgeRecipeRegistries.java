package logisticspipes.platform.neoforge;

import com.mojang.serialization.MapCodec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import logisticspipes.LPConstants;
import logisticspipes.recipes.NBTIngredient;
import logisticspipes.recipes.condition.BetaRecipesCondition;
import logisticspipes.recipes.condition.ClassicBetaRecipesCondition;
import logisticspipes.recipes.condition.CraftingMk2Mk3Condition;

/** Registries that only exist on NeoForge (custom ingredient types, recipe conditions). */
public final class NeoForgeRecipeRegistries {

	private NeoForgeRecipeRegistries() {}

	private static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
			DeferredRegister.create(NeoForgeRegistries.INGREDIENT_TYPES, LPConstants.LP_MOD_ID);

	public static final DeferredHolder<IngredientType<?>, IngredientType<NBTIngredient>> NBT_INGREDIENT_TYPE =
			INGREDIENT_TYPES.register("nbt", () -> NBTIngredient.TYPE);

	private static final DeferredRegister<MapCodec<? extends ICondition>> RECIPE_CONDITIONS =
			DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, LPConstants.LP_MOD_ID);

	public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<BetaRecipesCondition>> BETA_RECIPES_CONDITION =
			RECIPE_CONDITIONS.register("beta_recipes", () -> BetaRecipesCondition.CODEC);

	public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<CraftingMk2Mk3Condition>> CRAFTING_MK2_MK3_CONDITION =
			RECIPE_CONDITIONS.register("crafting_mk2_mk3", () -> CraftingMk2Mk3Condition.CODEC);

	public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<ClassicBetaRecipesCondition>> CLASSIC_BETA_RECIPES_CONDITION =
			RECIPE_CONDITIONS.register("classic_beta_recipes", () -> ClassicBetaRecipesCondition.CODEC);

	static void register(IEventBus modEventBus) {
		INGREDIENT_TYPES.register(modEventBus);
		RECIPE_CONDITIONS.register(modEventBus);
	}
}
