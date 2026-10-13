package logisticspipes.platform.fabric.transfer;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;

final class FabricItemSlots {

	private final Storage<ItemVariant> storage;
	@Nullable
	private final SlottedStorage<ItemVariant> slotted;
	private final List<Entry> entries = new ArrayList<>();

	FabricItemSlots(Storage<ItemVariant> storage) {
		this.storage = storage;
		this.slotted = storage instanceof SlottedStorage<ItemVariant> slots ? slots : null;
		if (slotted == null) {
			for (StorageView<ItemVariant> view : storage.nonEmptyViews()) {
				entries.add(new Entry(view.getResource(), view.getAmount(), view.getCapacity()));
			}
			if (entries.isEmpty() && storage.supportsInsertion()) {
				entries.add(new Entry(ItemVariant.blank(), 0, 0));
			}
		}
	}

	boolean isSlotted() {
		return slotted != null;
	}

	int getSlots() {
		return slotted != null ? slotted.getSlotCount() : entries.size();
	}

	@Nonnull
	ItemStack getStackInSlot(int slot) {
		if (slotted != null) {
			SingleSlotStorage<ItemVariant> view = slotted.getSlot(slot);
			return view.isResourceBlank() ? ItemStack.EMPTY : view.getResource().toStack(FabricTransactions.clamp(view.getAmount()));
		}
		Entry entry = entries.get(slot);
		return entry.amount() <= 0 ? ItemStack.EMPTY : entry.resource().toStack(FabricTransactions.clamp(entry.amount()));
	}

	int getSlotLimit(int slot) {
		if (slotted != null) {
			return FabricTransactions.clamp(slotted.getSlot(slot).getCapacity());
		}
		return FabricTransactions.clamp(entries.get(slot).capacity());
	}

	@Nonnull
	ItemStack extractItem(int slot, int amount, boolean simulate) {
		if (amount <= 0) {
			return ItemStack.EMPTY;
		}
		if (slotted != null) {
			SingleSlotStorage<ItemVariant> view = slotted.getSlot(slot);
			if (view.isResourceBlank()) {
				return ItemStack.EMPTY;
			}
			ItemVariant resource = view.getResource();
			long extracted = FabricTransactions.apply(!simulate, tx -> view.extract(resource, amount, tx));
			return extracted <= 0 ? ItemStack.EMPTY : resource.toStack((int) extracted);
		}
		Entry entry = entries.get(slot);
		if (entry.amount() <= 0) {
			return ItemStack.EMPTY;
		}
		long extracted = FabricTransactions.apply(!simulate, tx -> storage.extract(entry.resource(), Math.min(amount, entry.amount()), tx));
		if (extracted <= 0) {
			return ItemStack.EMPTY;
		}
		if (!simulate) {
			entries.set(slot, new Entry(entry.resource(), entry.amount() - extracted, entry.capacity()));
		}
		return entry.resource().toStack((int) extracted);
	}

	@Nonnull
	ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
		if (slotted == null) {
			return insertAny(stack, simulate);
		}
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		SingleSlotStorage<ItemVariant> view = slotted.getSlot(slot);
		ItemVariant resource = ItemVariant.of(stack);
		long inserted = FabricTransactions.apply(!simulate, tx -> view.insert(resource, stack.getCount(), tx));
		return rest(stack, inserted);
	}

	@Nonnull
	ItemStack insertAny(@Nonnull ItemStack stack, boolean simulate) {
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemVariant resource = ItemVariant.of(stack);
		long inserted = FabricTransactions.apply(!simulate, tx -> storage.insert(resource, stack.getCount(), tx));
		return rest(stack, inserted);
	}

	private static ItemStack rest(ItemStack stack, long inserted) {
		if (inserted >= stack.getCount()) {
			return ItemStack.EMPTY;
		}
		return stack.copyWithCount(stack.getCount() - (int) inserted);
	}

	private record Entry(ItemVariant resource, long amount, long capacity) {}
}
