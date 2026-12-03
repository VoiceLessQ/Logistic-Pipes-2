package logisticspipes.platform.forge.client;

import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

import logisticspipes.platform.ClientFluidPlatform;
import logisticspipes.platform.forge.ForgeFluids;
import logisticspipes.utils.FluidIdentifier;

public class ForgeClientFluidPlatform implements ClientFluidPlatform {

	@Override
	public ResourceLocation stillTexture(FluidIdentifier fluid) {
		FluidStack stack = ForgeFluids.toStack(fluid, 1000);
		return IClientFluidTypeExtensions.of(fluid.getFluid()).getStillTexture(stack);
	}

	@Override
	public int tint(FluidIdentifier fluid) {
		return IClientFluidTypeExtensions.of(fluid.getFluid()).getTintColor(ForgeFluids.toStack(fluid, 1000));
	}

	@Override
	public boolean glows(FluidIdentifier fluid) {
		return fluid.getFluid().getFluidType().getLightLevel(ForgeFluids.toStack(fluid, 1000)) > 0;
	}
}
