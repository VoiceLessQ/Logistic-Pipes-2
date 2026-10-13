package logisticspipes.platform.fabric.transfer;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ResourceAmount;

import logisticspipes.interfaces.ISpecialTankAccessHandler;
import logisticspipes.interfaces.ISpecialTankUtil;
import logisticspipes.interfaces.ITankUtil;
import logisticspipes.platform.FluidPlatform;
import logisticspipes.utils.FluidIdentifierStack;

public class FabricFluidPlatform implements FluidPlatform {

	@Override
	public ITankUtil tankAt(Level level, BlockPos pos, @Nullable Direction side) {
		Storage<FluidVariant> storage = FluidStorage.SIDED.find(level, pos, side);
		return storage == null ? null : new FabricTankUtil(storage);
	}

	@Override
	public ISpecialTankUtil specialTankAt(BlockEntity tile, @Nullable Direction side, ISpecialTankAccessHandler handler) {
		Storage<FluidVariant> storage = blockStorage(tile, side);
		return storage == null ? null : new FabricSpecialTankUtil(storage, tile, handler);
	}

	@Override
	public boolean isTank(BlockEntity tile, @Nullable Direction side) {
		return blockStorage(tile, side) != null;
	}

	@Nullable
	private static Storage<FluidVariant> blockStorage(BlockEntity tile, @Nullable Direction side) {
		Level level = tile.getLevel();
		return level == null ? null : FluidStorage.SIDED.find(level, tile.getBlockPos(), null, tile, side);
	}

	@Override
	public FluidIdentifierStack fluidInItem(ItemStack stack) {
		Storage<FluidVariant> storage = itemStorage(stack);
		if (storage != null) {
			for (StorageView<FluidVariant> view : storage.nonEmptyViews()) {
				FluidIdentifierStack fluid = FabricFluids.fromVariant(view.getResource(), view.getAmount());
				if (fluid != null) {
					return fluid;
				}
			}
		}
		return fluidContained(stack);
	}

	@Override
	public FluidIdentifierStack fluidContained(ItemStack stack) {
		Storage<FluidVariant> storage = itemStorage(stack);
		if (storage == null) {
			return null;
		}
		ResourceAmount<FluidVariant> content = StorageUtil.findExtractableContent(storage, null);
		return content == null ? null : FabricFluids.fromVariant(content.resource(), content.amount());
	}

	@Nullable
	private static Storage<FluidVariant> itemStorage(ItemStack stack) {
		if (stack.isEmpty()) {
			return null;
		}
		return ContainerItemContext.withConstant(stack.copyWithCount(1)).find(FluidStorage.ITEM);
	}

	@Override
	public Component displayName(FluidIdentifierStack stack) {
		return FluidVariantAttributes.getName(FabricFluids.toVariant(stack.getFluid()));
	}

	@Override
	public CompoundTag saveFluid(HolderLookup.Provider registries, FluidIdentifierStack stack) {
		return FabricFluids.save(registries, stack);
	}

	@Override
	@Nullable
	public FluidIdentifierStack loadFluid(HolderLookup.Provider registries, CompoundTag tag) {
		return FabricFluids.load(registries, tag);
	}
}
