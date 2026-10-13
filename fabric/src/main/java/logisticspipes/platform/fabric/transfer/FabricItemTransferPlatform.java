package logisticspipes.platform.fabric.transfer;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

import logisticspipes.interfaces.IInventoryUtil;
import logisticspipes.platform.ItemTransferPlatform;
import logisticspipes.utils.transactor.ITransactor;
import network.rs485.logisticspipes.inventory.ProviderMode;

public class FabricItemTransferPlatform implements ItemTransferPlatform {

	@Override
	public IInventoryUtil inventoryUtil(Level level, BlockPos pos, @Nullable Direction side, ProviderMode mode) {
		Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, side);
		return storage == null ? null : new FabricInventoryUtil(new FabricItemSlots(storage), mode);
	}

	@Override
	public ITransactor transactor(Level level, BlockPos pos, @Nullable Direction side) {
		Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, pos, side);
		return storage == null ? null : new FabricTransactor(new FabricItemSlots(storage));
	}

	@Override
	public boolean hasItemHandler(Level level, BlockPos pos, @Nullable Direction side) {
		return ItemStorage.SIDED.find(level, pos, side) != null;
	}
}
