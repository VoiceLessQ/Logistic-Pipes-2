package logisticspipes.platform.fabric.transfer;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.InsertionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

import logisticspipes.pipes.basic.ItemInsertionHandler;
import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;

public class FabricPipeItemStorage extends SnapshotParticipant<Integer> implements InsertionOnlyStorage<ItemVariant> {

	private final LogisticsTileGenericPipe pipe;
	private final Direction side;
	private final ItemInsertionHandler handler;
	private final List<ItemStack> pending = new ArrayList<>();

	private FabricPipeItemStorage(LogisticsTileGenericPipe pipe, Direction side, ItemInsertionHandler handler) {
		this.pipe = pipe;
		this.side = side;
		this.handler = handler;
	}

	@Nullable
	public static Storage<ItemVariant> forPipe(LogisticsTileGenericPipe pipe, @Nullable Direction side) {
		if (side == null) {
			return null;
		}
		ItemInsertionHandler handler = pipe.getItemHandlerForSide(side);
		return handler == null ? null : new FabricPipeItemStorage(pipe, side, handler);
	}

	@Override
	public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction) {
		StoragePreconditions.notBlankNotNegative(resource, maxAmount);
		if (!accepts()) {
			return 0;
		}
		ItemStack stack = resource.toStack();
		int count = (int) Math.min(maxAmount, stack.getMaxStackSize());
		if (count <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		pending.add(stack.copyWithCount(count));
		return count;
	}

	private boolean accepts() {
		return pipe.getLevel() instanceof ServerLevel && !pipe.isRemoved() && LogisticsBlockGenericPipe.isValid(pipe.pipe)
				&& pipe.pipe.transport != null && pipe.isPipeConnectedCached(side);
	}

	@Override
	protected Integer createSnapshot() {
		return pending.size();
	}

	@Override
	protected void readSnapshot(Integer snapshot) {
		while (pending.size() > snapshot) {
			pending.remove(pending.size() - 1);
		}
	}

	@Override
	protected void onFinalCommit() {
		List<ItemStack> stacks = List.copyOf(pending);
		pending.clear();
		if (stacks.isEmpty() || !(pipe.getLevel() instanceof ServerLevel level)) {
			return;
		}
		MinecraftServer server = level.getServer();
		server.schedule(new TickTask(server.getTickCount(), () -> deliver(level, stacks)));
	}

	private void deliver(ServerLevel level, List<ItemStack> stacks) {
		BlockPos pos = pipe.getBlockPos();
		for (ItemStack stack : stacks) {
			ItemStack rest = pipe.isRemoved() ? stack : handler.insertItem(stack, false);
			if (!rest.isEmpty()) {
				Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, rest);
			}
		}
	}
}
