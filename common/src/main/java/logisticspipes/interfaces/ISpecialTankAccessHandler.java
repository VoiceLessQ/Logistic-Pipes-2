package logisticspipes.interfaces;

import java.util.Map;

import net.minecraft.world.level.block.entity.BlockEntity;

import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

public interface ISpecialTankAccessHandler extends ISpecialTankHandler {

	Map<FluidIdentifier, Long> getAvailableLiquid(BlockEntity tile);

	FluidIdentifierStack drainFrom(BlockEntity tile, FluidIdentifier ident, Integer amount, boolean drain);
}
