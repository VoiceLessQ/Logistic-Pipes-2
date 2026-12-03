package logisticspipes.platform.fabric.recipe;

import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;

import com.mojang.serialization.MapCodec;

import logisticspipes.config.Configs;

public class FabricClassicBetaRecipesCondition implements ResourceCondition {

	public static final MapCodec<FabricClassicBetaRecipesCondition> CODEC = MapCodec.unit(FabricClassicBetaRecipesCondition::new);

	public static final ResourceConditionType<FabricClassicBetaRecipesCondition> TYPE =
			ResourceConditionType.create(ResourceLocation.fromNamespaceAndPath("logisticspipes", "classic_beta_recipes"), CODEC);

	@Override
	public ResourceConditionType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean test(net.minecraft.resources.RegistryOps.RegistryInfoLookup registryLookup) {
		return Configs.getClassicBetaRecipes();
	}
}
