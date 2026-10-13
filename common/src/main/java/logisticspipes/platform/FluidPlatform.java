package logisticspipes.platform;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import logisticspipes.interfaces.ISpecialTankAccessHandler;
import logisticspipes.interfaces.ISpecialTankUtil;
import logisticspipes.interfaces.ITankUtil;
import logisticspipes.utils.FluidIdentifierStack;

/** Loader fluid transfer, seen through LP's own fluid types. Amounts are mB. */
public interface FluidPlatform {

	FluidPlatform INSTANCE = Services.load(FluidPlatform.class);

	/** The fluid handler of a block on the given side, or null when it has none. */
	@Nullable
	ITankUtil tankAt(Level level, BlockPos pos, @Nullable Direction side);

	/** Same as {@link #tankAt}, tagged with the special handler for that tile. */
	@Nullable
	ISpecialTankUtil specialTankAt(BlockEntity tile, @Nullable Direction side, ISpecialTankAccessHandler handler);

	/** True when the tile exposes a fluid handler on that side or is one itself. */
	boolean isTank(BlockEntity tile, @Nullable Direction side);

	/** First non-empty tank of an item's fluid handler, else what it would drain; null when none. */
	@Nullable
	FluidIdentifierStack fluidInItem(ItemStack stack);

	/** What the item would drain in one go, ignoring LP's own container; null when nothing. */
	@Nullable
	FluidIdentifierStack fluidContained(ItemStack stack);

	/** The loader's display name for the stack, which may depend on the amount. */
	Component displayName(FluidIdentifierStack stack);

	/** Saves a non-empty stack in the loader's fluid stack NBT shape. */
	CompoundTag saveFluid(HolderLookup.Provider registries, FluidIdentifierStack stack);

	/** Parses {@link #saveFluid} output; null for an empty or invalid tag. */
	@Nullable
	FluidIdentifierStack loadFluid(HolderLookup.Provider registries, CompoundTag tag);
}
