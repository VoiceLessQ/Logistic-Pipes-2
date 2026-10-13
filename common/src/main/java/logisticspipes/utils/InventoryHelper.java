package logisticspipes.utils;

import javax.annotation.Nullable;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;

import logisticspipes.platform.ItemTransferPlatform;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.utils.transactor.ITransactor;
import network.rs485.logisticspipes.inventory.ProviderMode;

public class InventoryHelper {

	//BC getTransactorFor using our getInventory
	public static ITransactor getTransactorFor(Object object, @Nullable Direction dir) {
		if (object instanceof BlockEntity tile) {
			ITransactor t = SimpleServiceLocator.inventoryUtilFactory.getSpecialHandlerFor(tile, dir, ProviderMode.DEFAULT);
			if (t != null) {
				return t;
			}
			if (tile.getLevel() != null) {
				return ItemTransferPlatform.INSTANCE.transactor(tile.getLevel(), tile.getBlockPos(), dir);
			}
		}
		return null;
	}
}
