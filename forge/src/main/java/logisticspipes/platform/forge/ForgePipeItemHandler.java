package logisticspipes.platform.forge;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.items.IItemHandler;

import logisticspipes.pipes.basic.ItemInsertionHandler;

public record ForgePipeItemHandler(ItemInsertionHandler handler) implements IItemHandler {

	@Override
	public int getSlots() {
		return 1;
	}

	@Nonnull
	@Override
	public ItemStack getStackInSlot(int slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
		return true;
	}

	@Nonnull
	@Override
	public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
		return handler.insertItem(stack, simulate);
	}

	@Nonnull
	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		return ItemStack.EMPTY;
	}

	@Override
	public int getSlotLimit(int slot) {
		return 64;
	}
}
