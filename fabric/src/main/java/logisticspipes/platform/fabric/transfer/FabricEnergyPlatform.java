package logisticspipes.platform.fabric.transfer;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import team.reborn.energy.api.EnergyStorage;

import logisticspipes.interfaces.ILPEnergyStorage;
import logisticspipes.platform.EnergyPlatform;

public class FabricEnergyPlatform implements EnergyPlatform {

	@Override
	public ILPEnergyStorage energyAt(Level level, BlockPos pos, @Nullable Direction side) {
		EnergyStorage storage = EnergyStorage.SIDED.find(level, pos, side);
		return storage == null ? null : new LPEnergyView(storage);
	}

	@Override
	public ILPEnergyStorage directEnergyOf(BlockEntity tile) {
		return tile instanceof EnergyStorage storage ? new LPEnergyView(storage) : null;
	}

	private record LPEnergyView(EnergyStorage storage) implements ILPEnergyStorage {

		@Override
		public int receiveEnergy(int maxReceive, boolean simulate) {
			if (maxReceive <= 0) {
				return 0;
			}
			return FabricTransactions.clamp(FabricTransactions.apply(!simulate, tx -> storage.insert(maxReceive, tx)));
		}

		@Override
		public int extractEnergy(int maxExtract, boolean simulate) {
			if (maxExtract <= 0) {
				return 0;
			}
			return FabricTransactions.clamp(FabricTransactions.apply(!simulate, tx -> storage.extract(maxExtract, tx)));
		}

		@Override
		public int getEnergyStored() {
			return FabricTransactions.clamp(storage.getAmount());
		}

		@Override
		public int getMaxEnergyStored() {
			return FabricTransactions.clamp(storage.getCapacity());
		}

		@Override
		public boolean canExtract() {
			return storage.supportsExtraction();
		}

		@Override
		public boolean canReceive() {
			return storage.supportsInsertion();
		}
	}
}
