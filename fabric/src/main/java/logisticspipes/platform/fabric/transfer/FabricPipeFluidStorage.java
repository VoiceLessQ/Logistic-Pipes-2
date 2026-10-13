package logisticspipes.platform.fabric.transfer;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.transport.PipeFluidTransportLogistics;
import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;
import logisticspipes.utils.LPFluidTank;

public class FabricPipeFluidStorage extends SnapshotParticipant<FabricPipeFluidStorage.Contents> implements SingleSlotStorage<FluidVariant> {

	private final PipeFluidTransportLogistics transport;
	private final Direction from;

	private FabricPipeFluidStorage(PipeFluidTransportLogistics transport, Direction from) {
		this.transport = transport;
		this.from = from;
	}

	@Nullable
	public static Storage<FluidVariant> forPipe(LogisticsTileGenericPipe tile, @Nullable Direction side) {
		PipeFluidTransportLogistics transport = tile.getFluidTransportForSide(side);
		return transport == null ? null : new FabricPipeFluidStorage(transport, side);
	}

	private LPFluidTank tank() {
		return transport.sideTanks[from.ordinal()];
	}

	@Override
	public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
		StoragePreconditions.notBlankNotNegative(resource, maxAmount);
		FluidIdentifier fluid = FabricFluids.identify(resource);
		int milliBuckets = FabricTransactions.clamp(maxAmount / FabricFluids.DROPLETS_PER_MB);
		if (fluid == null || milliBuckets <= 0) {
			return 0;
		}
		FluidIdentifierStack stack = new FluidIdentifierStack(fluid, milliBuckets);
		if (transport.fill(from, stack, false) <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		return transport.fill(from, stack, true) * FabricFluids.DROPLETS_PER_MB;
	}

	@Override
	public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
		StoragePreconditions.notBlankNotNegative(resource, maxAmount);
		FluidIdentifier fluid = FabricFluids.identify(resource);
		int milliBuckets = FabricTransactions.clamp(maxAmount / FabricFluids.DROPLETS_PER_MB);
		if (fluid == null || milliBuckets <= 0) {
			return 0;
		}
		FluidIdentifierStack stack = new FluidIdentifierStack(fluid, milliBuckets);
		FluidIdentifierStack simulated = transport.drain(from, stack, false);
		if (simulated == null || simulated.getAmount() <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		FluidIdentifierStack drained = transport.drain(from, stack, true);
		return drained == null ? 0 : drained.getAmount() * FabricFluids.DROPLETS_PER_MB;
	}

	@Override
	public boolean isResourceBlank() {
		return tank().getFluid() == null;
	}

	@Override
	public FluidVariant getResource() {
		FluidIdentifierStack fluid = tank().getFluid();
		return fluid == null ? FluidVariant.blank() : FabricFluids.toVariant(fluid.getFluid());
	}

	@Override
	public long getAmount() {
		return tank().getFluidAmount() * FabricFluids.DROPLETS_PER_MB;
	}

	@Override
	public long getCapacity() {
		return tank().getCapacity() * FabricFluids.DROPLETS_PER_MB;
	}

	@Override
	protected Contents createSnapshot() {
		FluidIdentifierStack fluid = tank().getFluid();
		return new Contents(fluid == null ? null : fluid.copy());
	}

	@Override
	protected void readSnapshot(Contents snapshot) {
		tank().setFluid(snapshot.fluid());
	}

	public record Contents(@Nullable FluidIdentifierStack fluid) {}
}
