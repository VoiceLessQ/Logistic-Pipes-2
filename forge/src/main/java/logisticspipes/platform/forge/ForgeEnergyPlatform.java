package logisticspipes.platform.forge;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

import logisticspipes.interfaces.ILPEnergyStorage;
import logisticspipes.platform.EnergyPlatform;

public class ForgeEnergyPlatform implements EnergyPlatform {

	@Override
	public ILPEnergyStorage energyAt(Level level, BlockPos pos, @Nullable Direction side) {
		IEnergyStorage storage = ForgeBlockCapabilities.get(level, pos, ForgeCapabilities.ENERGY, side);
		return storage == null ? null : new LPEnergyView(storage);
	}

	@Override
	public ILPEnergyStorage directEnergyOf(BlockEntity tile) {
		return tile instanceof IEnergyStorage storage ? new LPEnergyView(storage) : null;
	}

	private record LPEnergyView(IEnergyStorage storage) implements ILPEnergyStorage {

		@Override
		public int receiveEnergy(int maxReceive, boolean simulate) {
			return storage.receiveEnergy(maxReceive, simulate);
		}

		@Override
		public int extractEnergy(int maxExtract, boolean simulate) {
			return storage.extractEnergy(maxExtract, simulate);
		}

		@Override
		public int getEnergyStored() {
			return storage.getEnergyStored();
		}

		@Override
		public int getMaxEnergyStored() {
			return storage.getMaxEnergyStored();
		}

		@Override
		public boolean canExtract() {
			return storage.canExtract();
		}

		@Override
		public boolean canReceive() {
			return storage.canReceive();
		}
	}
}
