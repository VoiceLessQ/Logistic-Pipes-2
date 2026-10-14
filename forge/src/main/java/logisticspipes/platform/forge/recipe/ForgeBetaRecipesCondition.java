package logisticspipes.platform.forge.recipe;

import net.minecraftforge.common.crafting.conditions.ICondition;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;

import logisticspipes.config.Configs;

public class ForgeBetaRecipesCondition implements ICondition {

	public static final MapCodec<ForgeBetaRecipesCondition> CODEC = MapCodec.unit(ForgeBetaRecipesCondition::new);

	@Override
	public boolean test(IContext context, DynamicOps<?> ops) {
		return Configs.getBetaUpgradeRecipes();
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}
}
