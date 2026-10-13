package logisticspipes.platform.fabric.transfer;

import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

import team.reborn.energy.api.EnergyStorage;

import logisticspipes.interfaces.ILPEnergyStorage;

public class FabricEnergyStorage extends SnapshotParticipant<FabricEnergyStorage.Pending> implements EnergyStorage {

	private final ILPEnergyStorage storage;
	private long pendingIn;
	private long pendingOut;

	public FabricEnergyStorage(ILPEnergyStorage storage) {
		this.storage = storage;
	}

	@Override
	public boolean supportsInsertion() {
		return storage.canReceive();
	}

	@Override
	public long insert(long maxAmount, TransactionContext transaction) {
		StoragePreconditions.notNegative(maxAmount);
		if (maxAmount == 0 || !storage.canReceive()) {
			return 0;
		}
		long accepted = storage.receiveEnergy(FabricTransactions.clamp(pendingIn + maxAmount), true) - pendingIn;
		if (accepted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		pendingIn += accepted;
		return accepted;
	}

	@Override
	public boolean supportsExtraction() {
		return storage.canExtract();
	}

	@Override
	public long extract(long maxAmount, TransactionContext transaction) {
		StoragePreconditions.notNegative(maxAmount);
		if (maxAmount == 0 || !storage.canExtract()) {
			return 0;
		}
		long extracted = storage.extractEnergy(FabricTransactions.clamp(pendingOut + maxAmount), true) - pendingOut;
		if (extracted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		pendingOut += extracted;
		return extracted;
	}

	@Override
	public long getAmount() {
		return Math.max(0, (long) storage.getEnergyStored() + pendingIn - pendingOut);
	}

	@Override
	public long getCapacity() {
		return storage.getMaxEnergyStored();
	}

	@Override
	protected Pending createSnapshot() {
		return new Pending(pendingIn, pendingOut);
	}

	@Override
	protected void readSnapshot(Pending snapshot) {
		pendingIn = snapshot.in();
		pendingOut = snapshot.out();
	}

	@Override
	protected void onFinalCommit() {
		int in = FabricTransactions.clamp(pendingIn);
		int out = FabricTransactions.clamp(pendingOut);
		pendingIn = 0;
		pendingOut = 0;
		if (in > 0) {
			storage.receiveEnergy(in, false);
		}
		if (out > 0) {
			storage.extractEnergy(out, false);
		}
	}

	public record Pending(long in, long out) {}
}
