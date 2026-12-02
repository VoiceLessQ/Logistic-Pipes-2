package logisticspipes.platform;

import net.minecraft.resources.ResourceLocation;

import logisticspipes.utils.FluidIdentifier;

public interface ClientFluidPlatform {

	ClientFluidPlatform INSTANCE = Services.load(ClientFluidPlatform.class);

	ResourceLocation stillTexture(FluidIdentifier fluid);

	int tint(FluidIdentifier fluid);

	boolean glows(FluidIdentifier fluid);
}
