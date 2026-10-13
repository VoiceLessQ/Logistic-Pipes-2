package logisticspipes.platform.fabric.transfer;

import net.minecraft.world.level.block.entity.BlockEntity;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

import logisticspipes.interfaces.ISpecialTankAccessHandler;
import logisticspipes.interfaces.ISpecialTankUtil;

public class FabricSpecialTankUtil extends FabricTankUtil implements ISpecialTankUtil {

	private final BlockEntity tile;
	private final ISpecialTankAccessHandler handler;

	public FabricSpecialTankUtil(Storage<FluidVariant> storage, BlockEntity tile, ISpecialTankAccessHandler handler) {
		super(storage);
		this.tile = tile;
		this.handler = handler;
	}

	@Override
	public BlockEntity getTileEntity() {
		return tile;
	}

	@Override
	public ISpecialTankAccessHandler getSpecialHandler() {
		return handler;
	}
}
