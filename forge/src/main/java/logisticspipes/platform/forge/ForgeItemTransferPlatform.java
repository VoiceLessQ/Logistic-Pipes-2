package logisticspipes.platform.forge;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import logisticspipes.interfaces.IInventoryUtil;
import logisticspipes.platform.ItemTransferPlatform;
import logisticspipes.utils.transactor.ITransactor;
import network.rs485.logisticspipes.inventory.ProviderMode;

public class ForgeItemTransferPlatform implements ItemTransferPlatform {

	@Override
	public IInventoryUtil inventoryUtil(Level level, BlockPos pos, @Nullable Direction side, ProviderMode mode) {
		IItemHandler handler = ForgeBlockCapabilities.get(level, pos, ForgeCapabilities.ITEM_HANDLER, side);
		return handler == null ? null : new ForgeInventoryUtil(handler, mode);
	}

	@Override
	public ITransactor transactor(Level level, BlockPos pos, @Nullable Direction side) {
		IItemHandler handler = ForgeBlockCapabilities.get(level, pos, ForgeCapabilities.ITEM_HANDLER, side);
		return handler == null ? null : new ForgeTransactor(handler);
	}

	@Override
	public boolean hasItemHandler(Level level, BlockPos pos, @Nullable Direction side) {
		return ForgeBlockCapabilities.get(level, pos, ForgeCapabilities.ITEM_HANDLER, side) != null;
	}
}
