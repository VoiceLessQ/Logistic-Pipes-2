package logisticspipes.platform.neoforge.client;

import net.minecraft.resources.ResourceLocation;

import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import logisticspipes.platform.ClientFluidPlatform;
import logisticspipes.platform.neoforge.NeoForgeFluids;
import logisticspipes.utils.FluidIdentifier;

public class NeoForgeClientFluidPlatform implements ClientFluidPlatform {

	@Override
	public ResourceLocation stillTexture(FluidIdentifier fluid) {
		FluidStack stack = NeoForgeFluids.toStack(fluid, 1000);
		return IClientFluidTypeExtensions.of(fluid.getFluid()).getStillTexture(stack);
	}

	@Override
	public int tint(FluidIdentifier fluid) {
		return IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(NeoForgeFluids.toStack(fluid, 1000));
	}

	@Override
	public boolean glows(FluidIdentifier fluid) {
		return fluid.getFluid().getFluidType().getLightLevel(NeoForgeFluids.toStack(fluid, 1000)) > 0;
	}
}
