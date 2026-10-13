package logisticspipes.recipes.condition;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.common.conditions.ICondition;

import logisticspipes.config.Configs;

public class CraftingMk2Mk3Condition implements ICondition {

	public static final MapCodec<CraftingMk2Mk3Condition> CODEC = MapCodec.unit(CraftingMk2Mk3Condition::new);

	@Override
	public boolean test(IContext context) {
		return Configs.getCraftingPipeMk2Mk3();
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}
}
