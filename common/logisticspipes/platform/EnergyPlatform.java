package logisticspipes.platform;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import logisticspipes.interfaces.ILPEnergyStorage;

public interface EnergyPlatform {

	EnergyPlatform INSTANCE = Services.load(EnergyPlatform.class);

	/** The loader's energy storage at pos seen from side, or null when there is none. */
	@Nullable
	ILPEnergyStorage energyAt(Level level, BlockPos pos, @Nullable Direction side);

	/** The block entity itself when it implements the loader's energy type directly (no capability), else null. */
	@Nullable
	ILPEnergyStorage directEnergyOf(BlockEntity tile);
}
