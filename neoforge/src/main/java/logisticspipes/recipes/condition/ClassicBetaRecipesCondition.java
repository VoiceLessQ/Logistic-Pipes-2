package logisticspipes.recipes.condition;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.common.conditions.ICondition;

import logisticspipes.config.Configs;

public class ClassicBetaRecipesCondition implements ICondition {

	public static final MapCodec<ClassicBetaRecipesCondition> CODEC = MapCodec.unit(ClassicBetaRecipesCondition::new);

	@Override
	public boolean test(IContext context) {
		return Configs.getClassicBetaRecipes();
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}
}
