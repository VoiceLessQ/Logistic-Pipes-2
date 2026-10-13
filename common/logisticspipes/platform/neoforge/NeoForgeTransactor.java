package logisticspipes.platform.neoforge;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

import net.neoforged.neoforge.items.IItemHandler;

import logisticspipes.utils.transactor.IInvSlot;
import logisticspipes.utils.transactor.Transactor;

public class NeoForgeTransactor extends Transactor {

	protected IItemHandler inventory;

	public NeoForgeTransactor(IItemHandler inventory) {
		this.inventory = inventory;
	}

	@Override
	public int inject(@Nonnull ItemStack stack, Direction orientation, boolean doAdd) {
		List<IInvSlot> filledSlots = new ArrayList<>(inventory.getSlots());
		List<IInvSlot> emptySlots = new ArrayList<>(inventory.getSlots());
		for (IInvSlot slot : new NeoForgeInvSlots(inventory)) {
			if (slot.canPutStackInSlot(stack)) {
				if (slot.getItem().isEmpty()) {
					emptySlots.add(slot);
				} else {
					filledSlots.add(slot);
				}
			}
		}

		int injected = 0;
		injected = tryPut(stack, filledSlots, injected, doAdd);
		injected = tryPut(stack, emptySlots, injected, doAdd);

		return injected;
	}

	private int tryPut(@Nonnull ItemStack stack, List<IInvSlot> slots, int injected, boolean doAdd) {
		int realInjected = injected;

		if (realInjected >= stack.getCount()) {
			return realInjected;
		}

		for (IInvSlot slot : slots) {
			ItemStack stackInSlot = slot.getItem();
			if (stackInSlot.isEmpty() || canStacksMerge(stackInSlot, stack)) {
				int used = addToSlot(slot, stack, realInjected, doAdd);
				if (used > 0) {
					realInjected += used;
					if (realInjected >= stack.getCount()) {
						return realInjected;
					}
				}
			}
		}

		return realInjected;
	}

	/**
	 * @param slot
	 * @param stack
	 * @param injected Amount not to move?
	 * @param doAdd
	 * @return Return the number of items moved.
	 */
	protected int addToSlot(IInvSlot slot, @Nonnull ItemStack stack, int injected, boolean doAdd) {
		int available = stack.getCount() - injected;

		ItemStack newStack = stack.copy();
		newStack.setCount(available);

		ItemStack rest = slot.insertItem(newStack, !doAdd);
		return available - rest.getCount();
	}

	private boolean canStacksMerge(@Nonnull ItemStack stack1, @Nonnull ItemStack stack2) {
		if (stack1.isEmpty() || stack2.isEmpty()) {
			return false;
		}
		if (!ItemStack.isSameItem(stack1, stack2)) {
			return false;
		}
		return ItemStack.isSameItemSameComponents(stack1, stack2);
	}
}
