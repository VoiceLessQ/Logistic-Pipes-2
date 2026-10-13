package logisticspipes.gui.hud;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;

import logisticspipes.interfaces.IHUDConfig;
import logisticspipes.pipes.PipeItemsCraftingLogisticsMk3;
import logisticspipes.utils.gui.LPGuiGraphics;
import logisticspipes.utils.item.ItemIdentifierStack;
import logisticspipes.utils.item.ItemStackRenderer;
import logisticspipes.utils.item.ItemStackRenderer.DisplayAmount;

public class HUDCraftingMK3 extends BasicHUDGui {

	private final PipeItemsCraftingLogisticsMk3 pipe;

	public HUDCraftingMK3(PipeItemsCraftingLogisticsMk3 pipe) {
		this.pipe = pipe;
	}

	private int bufferRows() {
		return (pipe.getMk3Module().bufferList.size() + 3) / 4;
	}

	@Override
	public void renderHeadUpDisplay(double d, boolean day, boolean shifted, Minecraft minecraft, IHUDConfig config) {
		boolean buffer = !pipe.getMk3Module().bufferList.isEmpty();
		LPGuiGraphics.setHudColor(day, 64);
		if (buffer) {
			LPGuiGraphics.drawGuiBackGround(minecraft, -50, -50, 50, bufferRows() * 20 + 10, 0, false);
		} else if (pipe.displayList.size() > 0) {
			LPGuiGraphics.drawGuiBackGround(minecraft, -50, -28, 50, 30, 0, false);
		} else {
			LPGuiGraphics.drawGuiBackGround(minecraft, -30, -22, 30, 25, 0, false);
		}
		LPGuiGraphics.setHudColor(day, 127);
		super.renderHeadUpDisplay(d, day, shifted, minecraft, config);
		net.minecraft.client.gui.GuiGraphics gg = logisticspipes.utils.gui.SimpleGraphics.guiGraphics;
		int textColor = 0xff000000;
		if (gg != null) {
			if (buffer) {
				gg.drawString(minecraft.font, "Result:", -20, -45, textColor, false);
				gg.drawString(minecraft.font, "Todo:", -20, -20, textColor, false);
			} else if (pipe.displayList.size() > 0) {
				gg.drawString(minecraft.font, "Result:", -20, -25, textColor, false);
				gg.drawString(minecraft.font, "Todo:", -20, 0, textColor, false);
			} else {
				gg.drawString(minecraft.font, "Result:", -25, -18, textColor, false);
			}
		}
		List<ItemIdentifierStack> list = new ArrayList<>();
		List<ItemIdentifierStack> craftables = pipe.getCraftedItems();
		if (craftables != null && craftables.size() > 0) {
			list.add(craftables.get(0));
		}
		if (buffer) {
			ItemStackRenderer.renderItemIdentifierStackListIntoGui(list, null, 0, 13, -37, 1, 1, 18, 18, 100.0F, DisplayAmount.ALWAYS, false, shifted);
			ItemStackRenderer.renderItemIdentifierStackListIntoGui(pipe.displayList, null, 0, 13, -17, 1, 1, 18, 18, 100.0F, DisplayAmount.ALWAYS, false, shifted);
			ItemStackRenderer.renderItemIdentifierStackListIntoGui(pipe.getMk3Module().bufferList, null, 0, -35, 0, 4, 16, 18, 18, 100.0F, DisplayAmount.ALWAYS, false, shifted);
		} else if (pipe.displayList.size() > 0) {
			ItemStackRenderer.renderItemIdentifierStackListIntoGui(list, null, 0, 11, -18, 1, 1, 18, 18, 100.0F, DisplayAmount.ALWAYS, false, shifted);
			ItemStackRenderer.renderItemIdentifierStackListIntoGui(pipe.displayList, null, 0, 13, 3, 1, 1, 18, 18, 100.0F, DisplayAmount.ALWAYS, false, shifted);
		} else {
			ItemStackRenderer.renderItemIdentifierStackListIntoGui(list, null, 0, -9, -1, 1, 1, 18, 18, 100.0F, DisplayAmount.ALWAYS, false, shifted);
		}
	}

	@Override
	public boolean display(IHUDConfig config) {
		return config.isHUDCrafting() && ((!pipe.hasCraftingSign() && pipe.getCraftedItems() != null)
				|| !pipe.getMk3Module().bufferList.isEmpty() || pipe.displayList.size() > 0);
	}

	@Override
	public boolean cursorOnWindow(int x, int y) {
		if (!pipe.getMk3Module().bufferList.isEmpty()) {
			return -50 < x && x < 50 && -50 < y && y < bufferRows() * 20 + 10;
		} else if (pipe.displayList.size() > 0) {
			return -50 < x && x < 50 && -28 < y && y < 30;
		} else {
			return -30 < x && x < 30 && -22 < y && y < 25;
		}
	}
}
