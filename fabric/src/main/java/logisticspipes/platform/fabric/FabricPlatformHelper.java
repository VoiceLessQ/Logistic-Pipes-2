package logisticspipes.platform.fabric;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.HitResult;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.block.BlockPickInteractionAware;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

import logisticspipes.platform.PlatformHelper;
import network.rs485.logisticspipes.property.PropertyUpdaterEventListener;

public class FabricPlatformHelper implements PlatformHelper {

	@Nullable
	private static volatile MinecraftServer server;

	public static void trackServer() {
		ServerLifecycleEvents.SERVER_STARTING.register(starting -> server = starting);
		ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> {
			if (server == stopped) {
				server = null;
			}
		});
	}

	@Nullable
	@Override
	public MinecraftServer currentServer() {
		return server;
	}

	@Override
	public void fireContainerOpened(ServerPlayer player, AbstractContainerMenu menu) {
		PropertyUpdaterEventListener.INSTANCE.openContainer(player, menu);
	}

	@Override
	public boolean isClient() {
		return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
	}

	@Override
	public boolean isDevelopment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public boolean canHarvest(Player player, BlockState state, BlockGetter level, BlockPos pos) {
		return player.hasCorrectToolForDrops(state);
	}

	@Override
	public float digSpeed(Player player, BlockState state, BlockPos pos) {
		return player.getDestroySpeed(state);
	}

	@Override
	public ServerPlayer createFakePlayer(ServerLevel level) {
		return new FabricFakePlayer(level);
	}

	@Override
	public boolean isFakePlayer(Player player) {
		return player instanceof FakePlayer;
	}

	@Override
	public void markAndNotifyBlock(Level level, BlockPos pos, LevelChunk chunk, BlockState oldState, BlockState newState, int flags, int recursionLeft) {
		Block block = newState.getBlock();
		BlockState current = level.getBlockState(pos);
		if (current != newState) {
			return;
		}
		if (oldState != current) {
			level.setBlocksDirty(pos, oldState, current);
		}
		if ((flags & Block.UPDATE_CLIENTS) != 0
				&& (!level.isClientSide || (flags & Block.UPDATE_INVISIBLE) == 0)
				&& (level.isClientSide || chunk.getFullStatus() != null && chunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING))) {
			level.sendBlockUpdated(pos, oldState, newState, flags);
		}
		if ((flags & Block.UPDATE_NEIGHBORS) != 0) {
			level.blockUpdated(pos, oldState.getBlock());
			if (!level.isClientSide && newState.hasAnalogOutputSignal()) {
				level.updateNeighbourForOutputSignal(pos, block);
			}
		}
		if ((flags & Block.UPDATE_KNOWN_SHAPE) == 0 && recursionLeft > 0) {
			int neighbourFlags = flags & ~(Block.UPDATE_NEIGHBORS | Block.UPDATE_SUPPRESS_DROPS);
			oldState.updateIndirectNeighbourShapes(level, pos, neighbourFlags, recursionLeft - 1);
			newState.updateNeighbourShapes(level, pos, neighbourFlags, recursionLeft - 1);
			newState.updateIndirectNeighbourShapes(level, pos, neighbourFlags, recursionLeft - 1);
		}
		level.onBlockStateChange(pos, oldState, current);
	}

	@Override
	public BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation) {
		return state.rotate(rotation);
	}

	@Override
	public ItemStack cloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
		if (state.getBlock() instanceof BlockPickInteractionAware aware) {
			return aware.getPickedStack(state, level, pos, player, target);
		}
		return state.getBlock().getCloneItemStack(level, pos, state);
	}

	@Override
	public void invalidateCapabilities(Level level, BlockPos pos) { }
}
