package logisticspipes.platform.neoforge;

import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import logisticspipes.interfaces.ITankUtil;
import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

public class NeoForgeTankUtil implements ITankUtil {

	private final IFluidHandler fluidhandler;

	public NeoForgeTankUtil(IFluidHandler fluidhandler) {
		this.fluidhandler = fluidhandler;
	}

	@Override
	public boolean containsTanks() {
		return fluidhandler.getTanks() > 0;
	}

	@Override
	public int fill(FluidIdentifierStack stack, boolean doFill) {
		return fluidhandler.fill(NeoForgeFluids.toStack(stack), NeoForgeFluids.action(doFill));
	}

	@Override
	public FluidIdentifierStack drain(FluidIdentifierStack stack, boolean doDrain) {
		return NeoForgeFluids.fromStack(fluidhandler.drain(NeoForgeFluids.toStack(stack), NeoForgeFluids.action(doDrain)));
	}

	@Override
	public FluidIdentifierStack drain(int amount, boolean doDrain) {
		return NeoForgeFluids.fromStack(fluidhandler.drain(amount, NeoForgeFluids.action(doDrain)));
	}

	@Override
	public Stream<FluidIdentifierStack> tanks() {
		return IntStream.range(0, fluidhandler.getTanks())
				.mapToObj(fluidhandler::getFluidInTank)
				.map(NeoForgeFluids::fromStack)
				.filter(Objects::nonNull);
	}

	@Override
	public boolean canDrain(FluidIdentifier fluid) {
		FluidStack probe = NeoForgeFluids.toStack(fluid, 1);
		return !fluidhandler.drain(probe, IFluidHandler.FluidAction.SIMULATE).isEmpty();
	}

	@Override
	public int getFreeSpaceInsideTank(FluidIdentifier type) {
		int free = 0;
		for (int i = 0; i < fluidhandler.getTanks(); i++) {
			FluidStack content = fluidhandler.getFluidInTank(i);
			if (content.isEmpty() || NeoForgeFluids.identify(content) == type) {
				free += fluidhandler.getTankCapacity(i) - content.getAmount();
			}
		}
		return free;
	}
}
