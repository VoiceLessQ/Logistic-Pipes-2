package logisticspipes.platform.forge.recipe;

import net.minecraftforge.common.crafting.conditions.ICondition;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;

import logisticspipes.config.Configs;

public class ForgeCraftingMk2Mk3Condition implements ICondition {

	public static final MapCodec<ForgeCraftingMk2Mk3Condition> CODEC = MapCodec.unit(ForgeCraftingMk2Mk3Condition::new);

	@Override
	public boolean test(IContext context, DynamicOps<?> ops) {
		return Configs.getCraftingPipeMk2Mk3();
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}
}
