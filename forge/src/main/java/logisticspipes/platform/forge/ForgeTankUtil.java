package logisticspipes.platform.forge;

import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import logisticspipes.interfaces.ITankUtil;
import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

public class ForgeTankUtil implements ITankUtil {

	private final IFluidHandler fluidhandler;

	public ForgeTankUtil(IFluidHandler fluidhandler) {
		this.fluidhandler = fluidhandler;
	}

	@Override
	public boolean containsTanks() {
		return fluidhandler.getTanks() > 0;
	}

	@Override
	public int fill(FluidIdentifierStack stack, boolean doFill) {
		return fluidhandler.fill(ForgeFluids.toStack(stack), ForgeFluids.action(doFill));
	}

	@Override
	public FluidIdentifierStack drain(FluidIdentifierStack stack, boolean doDrain) {
		return ForgeFluids.fromStack(fluidhandler.drain(ForgeFluids.toStack(stack), ForgeFluids.action(doDrain)));
	}

	@Override
	public FluidIdentifierStack drain(int amount, boolean doDrain) {
		return ForgeFluids.fromStack(fluidhandler.drain(amount, ForgeFluids.action(doDrain)));
	}

	@Override
	public Stream<FluidIdentifierStack> tanks() {
		return IntStream.range(0, fluidhandler.getTanks())
				.mapToObj(fluidhandler::getFluidInTank)
				.map(ForgeFluids::fromStack)
				.filter(Objects::nonNull);
	}

	@Override
	public boolean canDrain(FluidIdentifier fluid) {
		FluidStack probe = ForgeFluids.toStack(fluid, 1);
		return !fluidhandler.drain(probe, IFluidHandler.FluidAction.SIMULATE).isEmpty();
	}

	@Override
	public int getFreeSpaceInsideTank(FluidIdentifier type) {
		int free = 0;
		for (int i = 0; i < fluidhandler.getTanks(); i++) {
			FluidStack content = fluidhandler.getFluidInTank(i);
			if (content.isEmpty() || ForgeFluids.identify(content) == type) {
				free += fluidhandler.getTankCapacity(i) - content.getAmount();
			}
		}
		return free;
	}
}
