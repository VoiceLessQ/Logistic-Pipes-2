package logisticspipes.platform.fabric.transfer;

import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

public final class FabricFluids {

	public static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;

	private FabricFluids() {}

	@Nullable
	public static FluidIdentifier identify(@Nullable FluidVariant variant) {
		if (variant == null || variant.isBlank()) {
			return null;
		}
		DataComponentPatch components = variant.getComponents().forget(type -> type == DataComponents.CUSTOM_DATA);
		CustomData data = variant.getComponentMap().get(DataComponents.CUSTOM_DATA);
		return FluidIdentifier.get(variant.getFluid(), data == null ? null : data.copyTag(), components, null);
	}

	@Nullable
	public static FluidIdentifierStack fromVariant(@Nullable FluidVariant variant, long droplets) {
		if (droplets < DROPLETS_PER_MB) {
			return null;
		}
		FluidIdentifier fluid = identify(variant);
		return fluid == null ? null : new FluidIdentifierStack(fluid, FabricTransactions.clamp(droplets / DROPLETS_PER_MB));
	}

	public static FluidVariant toVariant(FluidIdentifier fluid) {
		if (fluid.isEmptyFluid()) {
			return FluidVariant.blank();
		}
		if (fluid.tag == null && fluid.components == null) {
			return FluidVariant.of(fluid.getFluid());
		}
		DataComponentPatch.Builder builder = DataComponentPatch.builder();
		if (fluid.components != null) {
			copyInto(builder, fluid.components);
		}
		if (fluid.tag != null && !fluid.tag.isEmpty()) {
			builder.set(DataComponents.CUSTOM_DATA, CustomData.of(fluid.tag.copy()));
		}
		return FluidVariant.of(fluid.getFluid(), builder.build());
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static void copyInto(DataComponentPatch.Builder builder, DataComponentPatch patch) {
		for (Map.Entry<DataComponentType<?>, Optional<?>> entry : patch.entrySet()) {
			if (entry.getValue().isPresent()) {
				builder.set((DataComponentType) entry.getKey(), entry.getValue().get());
			} else {
				builder.remove(entry.getKey());
			}
		}
	}

	public static int move(long milliBuckets, boolean execute, DropletAction action) {
		if (milliBuckets <= 0) {
			return 0;
		}
		long done;
		try (Transaction transaction = Transaction.openOuter()) {
			done = action.apply(milliBuckets * DROPLETS_PER_MB, transaction);
			if (done % DROPLETS_PER_MB == 0) {
				if (execute) {
					transaction.commit();
				}
				return FabricTransactions.clamp(done / DROPLETS_PER_MB);
			}
		}
		long whole = done / DROPLETS_PER_MB * DROPLETS_PER_MB;
		if (whole <= 0) {
			return 0;
		}
		return FabricTransactions.clamp(FabricTransactions.apply(execute, tx -> action.apply(whole, tx)) / DROPLETS_PER_MB);
	}

	public static CompoundTag save(HolderLookup.Provider registries, FluidIdentifierStack stack) {
		CompoundTag tag = new CompoundTag();
		tag.putString("id", BuiltInRegistries.FLUID.getKey(stack.getFluid().getFluid()).toString());
		tag.putInt("amount", stack.getAmount());
		DataComponentPatch components = toVariant(stack.getFluid()).getComponents();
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
		FluidIdentifier identifier = identify(FluidVariant.of(fluid, components));
		return identifier == null ? null : new FluidIdentifierStack(identifier, amount);
	}

	@FunctionalInterface
	public interface DropletAction {

		long apply(long droplets, TransactionContext transaction);
	}
}
