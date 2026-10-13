package logisticspipes.platform.neoforge;

import javax.annotation.Nullable;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

/** Converts between NeoForge's FluidStack and LP's fluid types. Both count mB. */
public final class NeoForgeFluids {

	private NeoForgeFluids() {}

	/** FluidStack is final on NeoForge 1.21; the ASM add-info cache path is gone. */
	@Nullable
	public static FluidIdentifier identify(@Nullable FluidStack stack) {
		if (stack == null) {
			return null;
		}
		DataComponentPatch components = stack.getComponentsPatch().forget(type -> type == DataComponents.CUSTOM_DATA);
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return FluidIdentifier.get(stack.getFluid(), data == null ? null : data.copyTag(), components, null);
	}

	@Nullable
	public static FluidIdentifierStack fromStack(@Nullable FluidStack stack) {
		if (stack == null || stack.isEmpty()) return null;
		FluidIdentifier fluid = identify(stack);
		if (fluid == null) return null;
		return new FluidIdentifierStack(fluid, stack.getAmount());
	}

	public static FluidStack toStack(FluidIdentifier fluid, int amount) {
		FluidStack fs = new FluidStack(fluid.getFluid(), amount);
		if (fluid.tag != null) setTag(fs, fluid.tag.copy());
		if (fluid.components != null) fs.applyComponents(fluid.components);
		return fs;
	}

	public static FluidStack toStack(@Nullable FluidIdentifierStack stack) {
		return stack == null ? FluidStack.EMPTY : toStack(stack.getFluid(), stack.getAmount());
	}

	public static IFluidHandler.FluidAction action(boolean execute) {
		return execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE;
	}

	private static void setTag(FluidStack stack, @Nullable CompoundTag tag) {
		if (tag == null || tag.isEmpty()) {
			stack.remove(DataComponents.CUSTOM_DATA);
		} else {
			stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		}
	}
}
