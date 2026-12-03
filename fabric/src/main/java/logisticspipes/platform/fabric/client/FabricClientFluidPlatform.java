package logisticspipes.platform.fabric.client;

import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;

import logisticspipes.platform.ClientFluidPlatform;
import logisticspipes.platform.fabric.transfer.FabricFluids;
import logisticspipes.utils.FluidIdentifier;

public class FabricClientFluidPlatform implements ClientFluidPlatform {

	@Override
	public ResourceLocation stillTexture(FluidIdentifier fluid) {
		TextureAtlasSprite sprite = FluidVariantRendering.getSprite(FabricFluids.toVariant(fluid));
		return sprite == null ? MissingTextureAtlasSprite.getLocation() : sprite.contents().name();
	}

	@Override
	public int tint(FluidIdentifier fluid) {
		return FluidVariantRendering.getColor(FabricFluids.toVariant(fluid));
	}

	@Override
	public boolean glows(FluidIdentifier fluid) {
		FluidVariant variant = FabricFluids.toVariant(fluid);
		return FluidVariantAttributes.getLuminance(variant) > 0;
	}
}
