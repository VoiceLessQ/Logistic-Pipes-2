package logisticspipes.platform.neoforge;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.transport.PipeFluidTransportLogistics;

/** Exposes one side tank of a fluid pipe as the NeoForge fluid capability. */
public class NeoForgePipeFluidHandler implements IFluidHandler {

	private final PipeFluidTransportLogistics transport;
	private final Direction from;

	private NeoForgePipeFluidHandler(PipeFluidTransportLogistics transport, Direction from) {
		this.transport = transport;
		this.from = from;
	}

	/** Capability provider for the pipe block entity. */
	@Nullable
	public static IFluidHandler forPipe(LogisticsTileGenericPipe tile, @Nullable Direction side) {
		PipeFluidTransportLogistics transport = tile.getFluidTransportForSide(side);
		return transport == null ? null : new NeoForgePipeFluidHandler(transport, side);
	}

	@Override
	public int getTanks() {
		return 1;
	}

	@Override
	public FluidStack getFluidInTank(int tank) {
		return NeoForgeFluids.toStack(transport.sideTanks[from.ordinal()].getFluid());
	}

	@Override
	public int getTankCapacity(int tank) {
		return transport.sideTanks[from.ordinal()].getCapacity();
	}

	@Override
	public boolean isFluidValid(int tank, FluidStack stack) {
		return true;
	}

	@Override
	public int fill(FluidStack resource, FluidAction action) {
		return transport.fill(from, NeoForgeFluids.fromStack(resource), action.execute());
	}

	@Override
	public FluidStack drain(int maxDrain, FluidAction action) {
		return NeoForgeFluids.toStack(transport.drain(from, maxDrain, action.execute()));
	}

	@Override
	public FluidStack drain(FluidStack resource, FluidAction action) {
		return NeoForgeFluids.toStack(transport.drain(from, NeoForgeFluids.fromStack(resource), action.execute()));
	}
}
