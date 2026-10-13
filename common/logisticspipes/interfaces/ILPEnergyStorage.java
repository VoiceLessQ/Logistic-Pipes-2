package logisticspipes.interfaces;

/** Loader-neutral FE storage; same contract as the loader energy APIs LP adapts it to. */
public interface ILPEnergyStorage {

	int receiveEnergy(int maxReceive, boolean simulate);

	int extractEnergy(int maxExtract, boolean simulate);

	int getEnergyStored();

	int getMaxEnergyStored();

	boolean canExtract();

	boolean canReceive();
}
