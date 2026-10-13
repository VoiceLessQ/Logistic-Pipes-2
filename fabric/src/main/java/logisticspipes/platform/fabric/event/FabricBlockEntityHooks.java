package logisticspipes.platform.fabric.event;

import java.util.List;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.pipes.basic.LogisticsTileGenericSubMultiBlock;
import logisticspipes.platform.LoadableBlockEntity;

public final class FabricBlockEntityHooks {

	private FabricBlockEntityHooks() {}

	public static void queueLoad(Level level, BlockEntity blockEntity) {
		if (blockEntity instanceof LoadableBlockEntity) {
			((FreshBlockEntityQueue) level).logisticspipes$addFreshBlockEntity(blockEntity);
		}
	}

	public static void runLoad(List<BlockEntity> fresh) {
		for (BlockEntity blockEntity : fresh) {
			if (!blockEntity.isRemoved() && blockEntity.hasLevel()) {
				((LoadableBlockEntity) blockEntity).onLoad();
			}
		}
	}

	public static void onChunkUnloaded(BlockEntity blockEntity) {
		if (blockEntity instanceof LogisticsTileGenericPipe pipe) {
			pipe.onChunkUnloaded();
		}
	}

	public static boolean handleUpdateTag(BlockEntity blockEntity, CompoundTag tag, HolderLookup.Provider registries) {
		if (blockEntity instanceof LogisticsTileGenericPipe pipe) {
			pipe.handleUpdateTag(tag, registries);
			return true;
		}
		if (blockEntity instanceof LogisticsTileGenericSubMultiBlock subBlock) {
			subBlock.handleUpdateTag(tag, registries);
			return true;
		}
		return false;
	}

	public static boolean onDataPacket(BlockEntity blockEntity, Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
		if (blockEntity instanceof LogisticsTileGenericPipe pipe) {
			pipe.onDataPacket(connection, packet, registries);
			return true;
		}
		if (blockEntity instanceof LogisticsTileGenericSubMultiBlock subBlock) {
			subBlock.onDataPacket(connection, packet, registries);
			return true;
		}
		return false;
	}
}
