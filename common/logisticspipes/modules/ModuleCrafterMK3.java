package logisticspipes.modules;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import logisticspipes.interfaces.IBufferItems;
import logisticspipes.interfaces.IModuleInventoryReceive;
import logisticspipes.interfaces.IPipeServiceProvider;
import logisticspipes.interfaces.routing.IAdditionalTargetInformation;
import logisticspipes.network.PacketHandler;
import logisticspipes.network.packets.module.ModuleInventory;
import logisticspipes.proxy.MainProxy;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.routing.order.IOrderInfoProvider.ResourceType;
import logisticspipes.utils.CacheHolder.CacheTypes;
import logisticspipes.utils.ISimpleInventoryEventHandler;
import logisticspipes.utils.InventoryHelper;
import logisticspipes.utils.SinkReply;
import logisticspipes.utils.SinkReply.BufferMode;
import logisticspipes.utils.item.ItemIdentifier;
import logisticspipes.utils.item.ItemIdentifierInventory;
import logisticspipes.utils.item.ItemIdentifierStack;
import logisticspipes.utils.tuples.Triplet;
import network.rs485.logisticspipes.connection.NeighborTileEntity;

public class ModuleCrafterMK3 extends ModuleCrafter implements IBufferItems, ISimpleInventoryEventHandler, IModuleInventoryReceive {

	public final ItemIdentifierInventory inv = new ItemIdentifierInventory(16, "Buffer", 127);

	public final List<ItemIdentifierStack> bufferList = new LinkedList<>();

	public ModuleCrafterMK3() {
		inv.addListener(this);
	}

	public void onAllowedRemoval() {
		inv.dropContents(getWorld(), getBlockPos());
	}

	@Override
	public SinkReply sinksItem(@Nonnull ItemStack stack, ItemIdentifier item, int bestPriority, int bestCustomPriority,
			boolean allowDefault, boolean includeInTransit, boolean forcePassive) {
		if (bestPriority > _sinkReply.fixedPriority.ordinal() || (bestPriority == _sinkReply.fixedPriority.ordinal()
				&& bestCustomPriority >= _sinkReply.customPriority)) {
			return null;
		}
		return new SinkReply(_sinkReply, spaceFor(stack, item, includeInTransit, true),
				isForBuffer(stack, item, includeInTransit) ? BufferMode.BUFFERED
						: areAllOrderesToBuffer() ? BufferMode.DESTINATION_BUFFERED : BufferMode.NONE);
	}

	protected int spaceFor(@Nonnull ItemStack stack, ItemIdentifier item, boolean includeInTransit, boolean addBufferSpace) {
		final IPipeServiceProvider service = _service;
		if (service == null) return 0;
		Triplet<String, ItemIdentifier, Boolean> key = new Triplet<>("spaceForMK3", item, addBufferSpace);
		int invSpace = super.spaceFor(stack, item, includeInTransit);
		Object cache = service.getCacheHolder().getCacheFor(CacheTypes.Inventory, key);
		if (cache != null) {
			return invSpace + (Integer) cache;
		}
		int modify = 0;
		if (addBufferSpace) {
			for (int i = 0; i < inv.getContainerSize(); i++) {
				ItemIdentifierStack slot = inv.getIDStackInSlot(i);
				if (slot == null) {
					modify += inv.getMaxStackSize();
				} else if (slot.getItem().equals(item)) {
					modify += (inv.getMaxStackSize() - slot.getStackSize());
				}
			}
		} else {
			Map<ItemIdentifier, Integer> items = inv.getItemsAndCount();
			if (items.containsKey(item)) {
				modify -= items.get(item);
			}
		}
		service.getCacheHolder().setCache(CacheTypes.Inventory, key, modify);
		return invSpace + modify;
	}

	private boolean isForBuffer(@Nonnull ItemStack stack, ItemIdentifier item, boolean includeInTransit) {
		return spaceFor(stack, item, includeInTransit, false) <= 0;
	}

	@Override
	protected int neededEnergy() {
		return Math.max(20, super.neededEnergy());
	}

	@Override
	protected int itemsToExtract() {
		return Math.max(128, super.itemsToExtract());
	}

	@Override
	protected int stacksToExtract() {
		return Math.max(8, super.stacksToExtract());
	}

	@Override
	public void tick() {
		super.tick();
		final IPipeServiceProvider service = _service;
		if (service == null || inv.isEmpty()) {
			return;
		}
		if (!service.isNthTick(6)) {
			return;
		}
		boolean change = false;
		for (NeighborTileEntity<BlockEntity> adjacent : service.getAvailableAdjacent().inventories()) {
			for (int i = inv.getContainerSize() - 1; i >= 0; i--) {
				ItemIdentifierStack slot = inv.getIDStackInSlot(i);
				if (slot == null) {
					continue;
				}
				Direction insertion = adjacent.getDirection().getOpposite();
				if (getUpgradeManager().hasSneakyUpgrade()) {
					insertion = getUpgradeManager().getSneakyOrientation();
				}
				ItemIdentifierStack toadd = new ItemIdentifierStack(slot);
				toadd.setStackSize(Math.min(toadd.getStackSize(), toadd.getItem().getMaxStackSize()));
				if (service.getItemOrderManager().hasOrders(ResourceType.CRAFTING)) {
					BlockEntity tile = adjacent.getTileEntity();
					int limit = tile instanceof Container container ? container.getMaxStackSize() : 64;
					toadd.setStackSize(Math.min(toadd.getStackSize(), limit));
					ItemStack added = InventoryHelper.getTransactorFor(tile, adjacent.getDirection().getOpposite())
							.add(toadd.makeNormalStack(), insertion, true);
					slot.setStackSize(slot.getStackSize() - added.getCount());
					if (!added.isEmpty()) {
						change = true;
					}
				} else {
					service.queueRoutedItem(SimpleServiceLocator.routedItemHelper.createNewTravelItem(toadd), adjacent.getDirection().getOpposite());
					slot.setStackSize(slot.getStackSize() - toadd.getStackSize());
					change = true;
				}
				if (slot.getStackSize() <= 0) {
					inv.clearInventorySlotContents(i);
				} else {
					inv.setItem(i, slot);
				}
			}
		}
		if (change) {
			inv.setChanged();
			service.getCacheHolder().trigger(CacheTypes.Inventory);
		}
	}

	@Override
	public void InventoryChanged(Container inventory) {
		if (MainProxy.isServer(getWorld())) {
			MainProxy.sendToPlayerList(
					PacketHandler.getPacket(ModuleInventory.class).setIdentList(ItemIdentifierStack.getListFromInventory(inv, true)).setModulePos(this),
					localModeWatchers);
		}
	}

	@Override
	public void handleInvContent(@Nonnull Collection<ItemIdentifierStack> list) {
		bufferList.clear();
		bufferList.addAll(list);
	}

	@Override
	public void startWatching(net.minecraft.world.entity.player.Player player) {
		MainProxy.sendPacketToPlayer(
				PacketHandler.getPacket(ModuleInventory.class).setIdentList(ItemIdentifierStack.getListFromInventory(inv, true)).setModulePos(this), player);
		super.startWatching(player);
	}

	@Override
	public void writeToNBT(@Nonnull CompoundTag tag) {
		super.writeToNBT(tag);
		inv.writeToNBT(tag, "buffer");
	}

	@Override
	public void readFromNBT(@Nonnull CompoundTag tag) {
		super.readFromNBT(tag);
		inv.readFromNBT(tag, "buffer");
	}

	@Override
	public int addToBuffer(ItemIdentifierStack stack, IAdditionalTargetInformation info) {
		return inv.addCompressed(stack.makeNormalStack(), true);
	}
}
