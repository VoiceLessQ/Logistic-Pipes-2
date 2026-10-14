package logisticspipes.platform.forge;

import java.util.stream.IntStream;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import logisticspipes.interfaces.ISpecialTankAccessHandler;
import logisticspipes.interfaces.ISpecialTankUtil;
import logisticspipes.interfaces.ITankUtil;
import logisticspipes.platform.FluidPlatform;
import logisticspipes.utils.FluidIdentifierStack;

public class ForgeFluidPlatform implements FluidPlatform {

	@Override
	public ITankUtil tankAt(Level level, BlockPos pos, Direction side) {
		IFluidHandler handler = ForgeBlockCapabilities.get(level, pos, ForgeCapabilities.FLUID_HANDLER, side);
		return handler == null ? null : new ForgeTankUtil(handler);
	}

	@Override
	public ISpecialTankUtil specialTankAt(BlockEntity tile, Direction side, ISpecialTankAccessHandler handler) {
		Level level = tile.getLevel();
		IFluidHandler fluidHandler = level == null ? null : ForgeBlockCapabilities.get(level, tile.getBlockPos(), ForgeCapabilities.FLUID_HANDLER, side);
		return fluidHandler == null ? null : new ForgeSpecialTankUtil(fluidHandler, tile, handler);
	}

	@Override
	public boolean isTank(BlockEntity tile, Direction side) {
		if (tile.getLevel() != null && ForgeBlockCapabilities.get(tile.getLevel(), tile.getBlockPos(), ForgeCapabilities.FLUID_HANDLER, side) != null) {
			return true;
		}
		return tile instanceof IFluidHandler;
	}

	@Override
	public FluidIdentifierStack fluidInItem(ItemStack stack) {
		IFluidHandlerItem capability = stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElse(null);
		FluidStack f = null;
		if (capability != null) {
			f = IntStream.range(0, capability.getTanks())
					.mapToObj(capability::getFluidInTank)
					.filter(s -> !s.isEmpty())
					.findFirst()
					.orElse(null);
		}
		if (f == null) {
			f = contained(stack);
		}
		return ForgeFluids.fromStack(f);
	}

	@Override
	public FluidIdentifierStack fluidContained(ItemStack stack) {
		return ForgeFluids.fromStack(contained(stack));
	}

	@Nullable
	private static FluidStack contained(ItemStack stack) {
		FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(null);
		if (fluid == null && stack.getItem() instanceof BucketItem bucket && bucket.getFluid() != Fluids.EMPTY) {
			fluid = new FluidStack(bucket.getFluid(), FluidType.BUCKET_VOLUME);
		}
		return fluid;
	}

	@Override
	public Component displayName(FluidIdentifierStack stack) {
		return ForgeFluids.toStack(stack).getDisplayName();
	}

	@Override
	public CompoundTag saveFluid(HolderLookup.Provider registries, FluidIdentifierStack stack) {
		return ForgeFluids.save(registries, stack);
	}

	@Override
	@Nullable
	public FluidIdentifierStack loadFluid(HolderLookup.Provider registries, CompoundTag tag) {
		return ForgeFluids.load(registries, tag);
	}
}
