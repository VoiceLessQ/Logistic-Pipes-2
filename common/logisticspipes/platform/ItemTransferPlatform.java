package logisticspipes.platform;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import logisticspipes.interfaces.IInventoryUtil;
import logisticspipes.utils.transactor.ITransactor;
import network.rs485.logisticspipes.inventory.ProviderMode;

public interface ItemTransferPlatform {

	ItemTransferPlatform INSTANCE = Services.load(ItemTransferPlatform.class);

	/** The loader's item storage at pos seen from side, or null when there is none. */
	@Nullable
	IInventoryUtil inventoryUtil(Level level, BlockPos pos, @Nullable Direction side, ProviderMode mode);

	@Nullable
	ITransactor transactor(Level level, BlockPos pos, @Nullable Direction side);

	boolean hasItemHandler(Level level, BlockPos pos, @Nullable Direction side);
}
