package logisticspipes.proxy;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;

import logisticspipes.interfaces.ILPEnergyStorage;
import logisticspipes.platform.EnergyPlatform;
import logisticspipes.proxy.interfaces.ICoFHEnergyReceiver;
import logisticspipes.proxy.interfaces.ICoFHEnergyStorage;
import logisticspipes.proxy.interfaces.IPowerProxy;

public class PowerProxy implements IPowerProxy {

	// Same math as NeoForge's EnergyStorage(capacity), which this class extended before the platform split.
	private static class MEnergyStorage {

		private int energy;
		private final int capacity;
		private final int maxReceive;
		private final int maxExtract;

		public MEnergyStorage(int capacity) {
			this.capacity = capacity;
			this.maxReceive = capacity;
			this.maxExtract = capacity;
		}

		public int receiveEnergy(int toReceive, boolean simulate) {
			if (maxReceive <= 0 || toReceive <= 0) {
				return 0;
			}
			int energyReceived = Mth.clamp(capacity - energy, 0, Math.min(maxReceive, toReceive));
			if (!simulate) {
				energy += energyReceived;
			}
			return energyReceived;
		}

		public int extractEnergy(int toExtract, boolean simulate) {
			if (maxExtract <= 0 || toExtract <= 0) {
				return 0;
			}
			int energyExtracted = Math.min(energy, Math.min(maxExtract, toExtract));
			if (!simulate) {
				energy -= energyExtracted;
			}
			return energyExtracted;
		}

		public int getEnergyStored() {
			return energy;
		}

		public int getMaxEnergyStored() {
			return capacity;
		}

		public void readFromNBT(CompoundTag nbt) {
			this.energy = nbt.getInt("Energy");

			if (energy > capacity) {
				energy = capacity;
			}
		}

		public CompoundTag writeToNBT(CompoundTag nbt) {
			if (energy < 0) {
				energy = 0;
			}
			nbt.putInt("Energy", energy);
			return nbt;
		}
	}

	@Override
	public boolean isEnergyReceiver(BlockEntity tile, Direction face) {
		if (tile != null && tile.getLevel() != null) {
			ILPEnergyStorage storage = EnergyPlatform.INSTANCE.energyAt(tile.getLevel(), tile.getBlockPos(), face);
			if (storage != null) return storage.canReceive();
		}
		return directStorage(tile) != null;
	}

	@Override
	public ICoFHEnergyReceiver getEnergyReceiver(BlockEntity tile, Direction face) {
		ILPEnergyStorage bHandler = null;
		if (tile != null && tile.getLevel() != null) {
			bHandler = EnergyPlatform.INSTANCE.energyAt(tile.getLevel(), tile.getBlockPos(), face);
		}
		if (bHandler == null) {
			bHandler = directStorage(tile);
		}
		final ILPEnergyStorage handler = bHandler;
		return new ICoFHEnergyReceiver() {

			@Override
			public int getMaxEnergyStored() {
				return handler.getMaxEnergyStored();
			}

			@Override
			public int getEnergyStored() {
				return handler.getEnergyStored();
			}

			@Override
			public int receiveEnergy(Direction opposite, int amount, boolean simulate) {
				return handler.receiveEnergy(amount, simulate);
			}
		};
	}

	@Nullable
	private static ILPEnergyStorage directStorage(@Nullable BlockEntity tile) {
		if (tile instanceof ILPEnergyStorage storage) {
			return storage;
		}
		return tile == null ? null : EnergyPlatform.INSTANCE.directEnergyOf(tile);
	}

	@Override
	public ICoFHEnergyStorage getEnergyStorage(int i) {
		final MEnergyStorage energy = new MEnergyStorage(i);
		return new ICoFHEnergyStorage() {

			@Override
			public int extractEnergy(int space, boolean b) {
				return energy.extractEnergy(space, b);
			}

			@Override
			public int receiveEnergy(int maxReceive, boolean simulate) {
				return energy.receiveEnergy(maxReceive, simulate);
			}

			@Override
			public int getEnergyStored() {
				return energy.getEnergyStored();
			}

			@Override
			public int getMaxEnergyStored() {
				return energy.getMaxEnergyStored();
			}

			@Override
			public void readFromNBT(CompoundTag nbt) {
				energy.readFromNBT(nbt);
			}

			@Override
			public void writeToNBT(CompoundTag nbt) {
				energy.writeToNBT(nbt);
			}

		};
	}

	@Override
	public boolean isAvailable() {
		return true;
	}
}
