package logisticspipes.pipes;

import net.minecraft.world.item.Item;

import logisticspipes.modules.ModuleCrafter;
import logisticspipes.modules.ModuleCrafterMK2;
import logisticspipes.textures.Textures;
import logisticspipes.textures.Textures.TextureType;

public class PipeItemsCraftingLogisticsMk2 extends PipeItemsCraftingLogistics {

	public PipeItemsCraftingLogisticsMk2(Item item) {
		this(item, new ModuleCrafterMK2());
	}

	protected PipeItemsCraftingLogisticsMk2(Item item, ModuleCrafter module) {
		super(item, module);
	}

	@Override
	public TextureType getCenterTexture() {
		return Textures.LOGISTICSPIPE_CRAFTERMK2_TEXTURE;
	}

	@Override
	public ItemSendMode getItemSendMode() {
		return ItemSendMode.Fast;
	}
}
