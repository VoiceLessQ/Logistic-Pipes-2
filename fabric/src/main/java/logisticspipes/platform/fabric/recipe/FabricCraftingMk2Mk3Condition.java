package logisticspipes.platform.fabric.recipe;

import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;

import com.mojang.serialization.MapCodec;

import logisticspipes.config.Configs;

public class FabricCraftingMk2Mk3Condition implements ResourceCondition {

	public static final MapCodec<FabricCraftingMk2Mk3Condition> CODEC = MapCodec.unit(FabricCraftingMk2Mk3Condition::new);

	public static final ResourceConditionType<FabricCraftingMk2Mk3Condition> TYPE =
			ResourceConditionType.create(ResourceLocation.fromNamespaceAndPath("logisticspipes", "crafting_mk2_mk3"), CODEC);

	@Override
	public ResourceConditionType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean test(net.minecraft.resources.RegistryOps.RegistryInfoLookup registryLookup) {
		return Configs.getCraftingPipeMk2Mk3();
	}
}
