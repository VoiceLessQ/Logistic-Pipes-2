package logisticspipes.platform.forge;

import net.minecraftforge.energy.IEnergyStorage;

import logisticspipes.interfaces.ILPEnergyStorage;

public record ForgeEnergyStorage(ILPEnergyStorage storage) implements IEnergyStorage {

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
