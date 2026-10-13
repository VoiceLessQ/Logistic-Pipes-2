package logisticspipes.pipes;

import net.minecraft.world.item.Item;

import logisticspipes.gui.hud.HUDCraftingMK3;
import logisticspipes.interfaces.IBufferItems;
import logisticspipes.interfaces.IHeadUpDisplayRenderer;
import logisticspipes.interfaces.routing.IAdditionalTargetInformation;
import logisticspipes.modules.ModuleCrafterMK3;
import logisticspipes.textures.Textures;
import logisticspipes.textures.Textures.TextureType;
import logisticspipes.utils.item.ItemIdentifierStack;

public class PipeItemsCraftingLogisticsMk3 extends PipeItemsCraftingLogisticsMk2 implements IBufferItems {

	private final HUDCraftingMK3 HUD = new HUDCraftingMK3(this);

	public PipeItemsCraftingLogisticsMk3(Item item) {
		super(item, new ModuleCrafterMK3());
	}

	@Override
	public void onAllowedRemoval() {
		super.onAllowedRemoval();
		getMk3Module().onAllowedRemoval();
	}

	@Override
	public TextureType getCenterTexture() {
		return Textures.LOGISTICSPIPE_CRAFTERMK3_TEXTURE;
	}

	@Override
	public IHeadUpDisplayRenderer getRenderer() {
		return HUD;
	}

	public ModuleCrafterMK3 getMk3Module() {
		return (ModuleCrafterMK3) craftingModule;
	}

	@Override
	public int addToBuffer(ItemIdentifierStack stack, IAdditionalTargetInformation info) {
		return getMk3Module().addToBuffer(stack, info);
	}
}
