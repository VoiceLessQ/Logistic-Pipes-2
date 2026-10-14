package logisticspipes.platform.forge;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.transport.PipeFluidTransportLogistics;

public class ForgePipeFluidHandler implements IFluidHandler {

	private final PipeFluidTransportLogistics transport;
	private final Direction from;

	private ForgePipeFluidHandler(PipeFluidTransportLogistics transport, Direction from) {
		this.transport = transport;
		this.from = from;
	}

	@Nullable
	public static IFluidHandler forPipe(LogisticsTileGenericPipe tile, @Nullable Direction side) {
		PipeFluidTransportLogistics transport = tile.getFluidTransportForSide(side);
		return transport == null ? null : new ForgePipeFluidHandler(transport, side);
	}

	@Override
	public int getTanks() {
		return 1;
	}

	@Override
	public FluidStack getFluidInTank(int tank) {
		return ForgeFluids.toStack(transport.sideTanks[from.ordinal()].getFluid());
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
		return transport.fill(from, ForgeFluids.fromStack(resource), action.execute());
	}

	@Override
	public FluidStack drain(int maxDrain, FluidAction action) {
		return ForgeFluids.toStack(transport.drain(from, maxDrain, action.execute()));
	}

	@Override
	public FluidStack drain(FluidStack resource, FluidAction action) {
		return ForgeFluids.toStack(transport.drain(from, ForgeFluids.fromStack(resource), action.execute()));
	}
}
