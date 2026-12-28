package logisticspipes.platform.neoforge;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import logisticspipes.interfaces.IInventoryUtil;
import logisticspipes.platform.ItemTransferPlatform;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.utils.transactor.ITransactor;
import network.rs485.logisticspipes.inventory.ProviderMode;

public class NeoForgeItemTransferPlatform implements ItemTransferPlatform {

	@Override
	public IInventoryUtil inventoryUtil(Level level, BlockPos pos, @Nullable Direction side, ProviderMode mode) {
		IItemHandler handler = handlerAt(level, pos, side);
		return handler == null ? null : new NeoForgeInventoryUtil(handler, mode);
	}

	@Override
	public ITransactor transactor(Level level, BlockPos pos, @Nullable Direction side) {
		IItemHandler handler = handlerAt(level, pos, side);
		return handler == null ? null : new NeoForgeTransactor(handler);
	}

	@Override
	public boolean hasItemHandler(Level level, BlockPos pos, @Nullable Direction side) {
		return handlerAt(level, pos, side) != null;
	}

	@Nullable
	private static IItemHandler handlerAt(Level level, BlockPos pos, @Nullable Direction side) {
		IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
		if (handler == null && level.getBlockEntity(pos) instanceof Container container
				&& SimpleServiceLocator.ccProxy.isTurtle((BlockEntity) container)) {
			return new InvWrapper(container);
		}
		return handler;
	}
}
