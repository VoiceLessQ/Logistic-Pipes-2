package logisticspipes.platform.neoforge;

import java.util.stream.IntStream;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

import logisticspipes.interfaces.ISpecialTankAccessHandler;
import logisticspipes.interfaces.ISpecialTankUtil;
import logisticspipes.interfaces.ITankUtil;
import logisticspipes.platform.FluidPlatform;
import logisticspipes.utils.FluidIdentifierStack;

public class NeoForgeFluidPlatform implements FluidPlatform {

	@Override
	public ITankUtil tankAt(Level level, BlockPos pos, Direction side) {
		IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
		return handler == null ? null : new NeoForgeTankUtil(handler);
	}

	@Override
	public ISpecialTankUtil specialTankAt(BlockEntity tile, Direction side, ISpecialTankAccessHandler handler) {
		Level level = tile.getLevel();
		IFluidHandler fluidHandler = level == null ? null : level.getCapability(Capabilities.FluidHandler.BLOCK, tile.getBlockPos(), side);
		return fluidHandler == null ? null : new NeoForgeSpecialTankUtil(fluidHandler, tile, handler);
	}

	@Override
	public boolean isTank(BlockEntity tile, Direction side) {
		if (tile.getLevel() != null && tile.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, tile.getBlockPos(), side) != null) {
			return true;
		}
		return tile instanceof IFluidHandler;
	}

	@Override
	public FluidIdentifierStack fluidInItem(ItemStack stack) {
		IFluidHandlerItem capability = stack.getCapability(Capabilities.FluidHandler.ITEM);
		FluidStack f = null;
		if (capability != null) {
			f = IntStream.range(0, capability.getTanks())
					.mapToObj(capability::getFluidInTank)
					.filter(s -> !s.isEmpty())
					.findFirst()
					.orElse(null);
		}
		if (f == null) {
			f = FluidUtil.getFluidContained(stack).orElse(null);
		}
		return NeoForgeFluids.fromStack(f);
	}

	@Override
	public FluidIdentifierStack fluidContained(ItemStack stack) {
		return FluidUtil.getFluidContained(stack).map(NeoForgeFluids::fromStack).orElse(null);
	}

	@Override
	public Component displayName(FluidIdentifierStack stack) {
		return NeoForgeFluids.toStack(stack).getHoverName();
	}

	@Override
	public CompoundTag saveFluid(HolderLookup.Provider registries, FluidIdentifierStack stack) {
		return (CompoundTag) NeoForgeFluids.toStack(stack).save(registries);
	}

	@Override
	@Nullable
	public FluidIdentifierStack loadFluid(HolderLookup.Provider registries, CompoundTag tag) {
		return NeoForgeFluids.fromStack(FluidStack.parseOptional(registries, tag));
	}
}
