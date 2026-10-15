package logisticspipes.platform.forge.recipe;

import net.minecraftforge.common.crafting.conditions.ICondition;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;

import logisticspipes.config.Configs;

public class ForgeClassicBetaRecipesCondition implements ICondition {

	public static final MapCodec<ForgeClassicBetaRecipesCondition> CODEC = MapCodec.unit(ForgeClassicBetaRecipesCondition::new);

	@Override
	public boolean test(IContext context, DynamicOps<?> ops) {
		return Configs.getClassicBetaRecipes();
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}
}
