package logisticspipes.platform.forge;

import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

public final class ForgeFluids {

	private ForgeFluids() {}

	@Nullable
	public static FluidIdentifier identify(@Nullable FluidStack stack) {
		if (stack == null) {
			return null;
		}
		return FluidIdentifier.get(stack.getFluid(), stack.hasTag() ? stack.getTag().copy() : null, null, null);
	}

	@Nullable
	public static FluidIdentifierStack fromStack(@Nullable FluidStack stack) {
		if (stack == null || stack.isEmpty()) return null;
		FluidIdentifier fluid = identify(stack);
		if (fluid == null) return null;
		return new FluidIdentifierStack(fluid, stack.getAmount());
	}

	public static FluidStack toStack(FluidIdentifier fluid, int amount) {
		CompoundTag tag = fluid.tag == null || fluid.tag.isEmpty() ? null : fluid.tag.copy();
		return new FluidStack(fluid.getFluid(), amount, tag);
	}

	public static FluidStack toStack(@Nullable FluidIdentifierStack stack) {
		return stack == null ? FluidStack.EMPTY : toStack(stack.getFluid(), stack.getAmount());
	}

	public static IFluidHandler.FluidAction action(boolean execute) {
		return execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE;
	}

	public static CompoundTag save(HolderLookup.Provider registries, FluidIdentifierStack stack) {
		FluidIdentifier fluid = stack.getFluid();
		CompoundTag tag = new CompoundTag();
		tag.putString("id", BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString());
		tag.putInt("amount", stack.getAmount());
		DataComponentPatch.Builder builder = DataComponentPatch.builder();
		if (fluid.components != null) {
			fluid.components.entrySet().forEach(entry -> entry.getValue().ifPresentOrElse(
					value -> setUnchecked(builder, entry.getKey(), value),
					() -> builder.remove(entry.getKey())));
		}
		if (fluid.tag != null && !fluid.tag.isEmpty()) {
			builder.set(DataComponents.CUSTOM_DATA, CustomData.of(fluid.tag));
		}
		DataComponentPatch components = builder.build();
		if (!components.isEmpty()) {
			tag.put("components", DataComponentPatch.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), components).getOrThrow());
		}
		return tag;
	}

	@Nullable
	public static FluidIdentifierStack load(HolderLookup.Provider registries, CompoundTag tag) {
		if (!tag.contains("id", Tag.TAG_STRING)) {
			return null;
		}
		ResourceLocation id = ResourceLocation.tryParse(tag.getString("id"));
		int amount = tag.getInt("amount");
		if (id == null || amount <= 0) {
			return null;
		}
		Fluid fluid = BuiltInRegistries.FLUID.getValue(id);
		if (fluid == Fluids.EMPTY) {
			return null;
		}
		DataComponentPatch components = DataComponentPatch.EMPTY;
		if (tag.contains("components")) {
			components = DataComponentPatch.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("components"))
					.result().orElse(DataComponentPatch.EMPTY);
		}
		var customData = components.get(DataComponents.CUSTOM_DATA);
		CompoundTag customTag = customData == null ? null : customData.map(CustomData::copyTag).orElse(null);
		DataComponentPatch rest = components.forget(type -> type == DataComponents.CUSTOM_DATA);
		FluidIdentifier identifier = FluidIdentifier.get(fluid, customTag, rest.isEmpty() ? null : rest, null);
		return identifier == null ? null : new FluidIdentifierStack(identifier, amount);
	}

	@SuppressWarnings("unchecked")
	private static <T> void setUnchecked(DataComponentPatch.Builder builder, net.minecraft.core.component.DataComponentType<T> type, Object value) {
		builder.set(type, (T) value);
	}
}
