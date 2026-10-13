package logisticspipes.textures.provider;

import java.util.ArrayList;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import logisticspipes.platform.PlatformHelper;
import logisticspipes.renderer.IIconProvider;

public class LPPipeIconProvider implements IIconProvider {

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	private ArrayList<TextureAtlasSprite> icons;

	public LPPipeIconProvider() {
		if (PlatformHelper.INSTANCE.isClient()) {
			icons = new ArrayList<>();
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public TextureAtlasSprite getIcon(int iconIndex) {
		return icons.get(iconIndex);
	}

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public void setIcon(int index, TextureAtlasSprite icon) {
		while (icons.size() < index + 1) {
			icons.add(null);
		}
		icons.set(index, icon);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public void registerIcons(Object iconRegister) {}
}
