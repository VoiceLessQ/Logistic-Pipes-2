package logisticspipes.proxy.object3d.interfaces;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface TextureTransformation extends I3DOperation {

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	void update(TextureAtlasSprite registerIcon);

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	TextureAtlasSprite getTexture();
}
