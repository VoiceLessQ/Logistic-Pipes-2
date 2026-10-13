package logisticspipes.renderer;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public interface IIconProvider {

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	TextureAtlasSprite getIcon(int iconIndex);

	void registerIcons(Object textureMap);
}
