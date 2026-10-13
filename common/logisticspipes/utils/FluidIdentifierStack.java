package logisticspipes.utils;

import logisticspipes.utils.item.ItemIdentifierStack;

public class FluidIdentifierStack implements Comparable<FluidIdentifierStack> {

	private Object ccType;
	private final FluidIdentifier _fluid;
	private int milliBuckets;

	public FluidIdentifierStack(FluidIdentifier fluid, int milliBuckets) {
		_fluid = fluid;
		setAmount(milliBuckets);
	}

	public static FluidIdentifierStack getFromStack(ItemIdentifierStack stack) {
		FluidIdentifier fluid = FluidIdentifier.get(stack);
		if (fluid == null) return null;
		return new FluidIdentifierStack(fluid, stack.getStackSize());
	}

	public FluidIdentifier getFluid() {
		return _fluid;
	}

	/**
	 * @return the stackSize
	 */
	public int getAmount() {
		return milliBuckets;
	}

	public void setAmount(int milliBuckets) {
		this.milliBuckets = milliBuckets;
	}

	public void lowerAmount(int milliBuckets) {
		this.milliBuckets -= milliBuckets;
	}

	public void raiseAmount(int milliBuckets) {
		this.milliBuckets += milliBuckets;
	}

	/** Same rule as a loader fluid stack: no amount or the empty fluid. */
	public boolean isEmpty() {
		return milliBuckets <= 0 || _fluid.isEmptyFluid();
	}

	public FluidIdentifierStack copy() {
		return new FluidIdentifierStack(_fluid, milliBuckets);
	}

	public FluidIdentifierStack copyWithAmount(int milliBuckets) {
		return new FluidIdentifierStack(_fluid, milliBuckets);
	}

	@Override
	public int compareTo(FluidIdentifierStack o) {
		int c = _fluid.compareTo(o._fluid);
		if (c == 0) {
			return Integer.compare(getAmount(), o.getAmount());
		}
		return c;
	}
}
