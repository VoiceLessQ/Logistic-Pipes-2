package logisticspipes.utils;

import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import logisticspipes.platform.FluidPlatform;

/** One mB tank with NeoForge FluidTank's fill, drain and NBT rules; null contents mean empty. */
public class LPFluidTank {

	private final int capacity;
	@Nullable
	private FluidIdentifierStack fluid;

	public LPFluidTank(int capacity) {
		this.capacity = capacity;
	}

	public int getCapacity() {
		return capacity;
	}

	/** The live contents, or null when empty. */
	@Nullable
	public FluidIdentifierStack getFluid() {
		return fluid;
	}

	public void setFluid(@Nullable FluidIdentifierStack stack) {
		fluid = stack == null || stack.isEmpty() ? null : stack;
	}

	public int getFluidAmount() {
		return fluid == null ? 0 : fluid.getAmount();
	}

	public int fill(@Nullable FluidIdentifierStack resource, boolean doFill) {
		if (resource == null || resource.isEmpty()) {
			return 0;
		}
		if (!doFill) {
			if (fluid == null) {
				return Math.min(capacity, resource.getAmount());
			}
			if (fluid.getFluid() != resource.getFluid()) {
				return 0;
			}
			return Math.min(capacity - fluid.getAmount(), resource.getAmount());
		}
		if (fluid == null) {
			fluid = resource.copyWithAmount(Math.min(capacity, resource.getAmount()));
			return fluid.getAmount();
		}
		if (fluid.getFluid() != resource.getFluid()) {
			return 0;
		}
		int filled = capacity - fluid.getAmount();
		if (resource.getAmount() < filled) {
			fluid.raiseAmount(resource.getAmount());
			filled = resource.getAmount();
		} else {
			fluid.setAmount(capacity);
		}
		return filled;
	}

	/** Returns what was (or would be) drained, or null when nothing. */
	@Nullable
	public FluidIdentifierStack drain(int maxDrain, boolean doDrain) {
		if (fluid == null) {
			return null;
		}
		int drained = Math.min(maxDrain, fluid.getAmount());
		if (drained <= 0) {
			return null;
		}
		FluidIdentifierStack stack = fluid.copyWithAmount(drained);
		if (doDrain) {
			fluid.lowerAmount(drained);
			if (fluid.isEmpty()) {
				fluid = null;
			}
		}
		return stack;
	}

	@Nullable
	public FluidIdentifierStack drain(@Nullable FluidIdentifierStack resource, boolean doDrain) {
		if (resource == null || resource.isEmpty() || fluid == null || fluid.getFluid() != resource.getFluid()) {
			return null;
		}
		return drain(resource.getAmount(), doDrain);
	}

	public LPFluidTank readFromNBT(HolderLookup.Provider registries, CompoundTag nbt) {
		fluid = FluidPlatform.INSTANCE.loadFluid(registries, nbt.getCompound("Fluid"));
		return this;
	}

	public CompoundTag writeToNBT(HolderLookup.Provider registries, CompoundTag nbt) {
		if (fluid != null && !fluid.isEmpty()) {
			nbt.put("Fluid", FluidPlatform.INSTANCE.saveFluid(registries, fluid));
		}
		return nbt;
	}
}
