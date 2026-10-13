package logisticspipes.platform;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.HitResult;

public interface PlatformHelper {

	PlatformHelper INSTANCE = Services.load(PlatformHelper.class);

	/** The running server (integrated or dedicated), or null when none is running. */
	@Nullable
	MinecraftServer currentServer();

	/** Announces a menu LP opened by hand, so container-open listeners still run. */
	void fireContainerOpened(ServerPlayer player, AbstractContainerMenu menu);

	boolean isClient();

	boolean isDevelopment();

	boolean canHarvest(Player player, BlockState state, BlockGetter level, BlockPos pos);

	float digSpeed(Player player, BlockState state, BlockPos pos);

	ServerPlayer createFakePlayer(ServerLevel level);

	boolean isFakePlayer(Player player);

	void markAndNotifyBlock(Level level, BlockPos pos, LevelChunk chunk, BlockState oldState, BlockState newState, int flags, int recursionLeft);

	BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation rotation);

	ItemStack cloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player);

	void invalidateCapabilities(Level level, BlockPos pos);
}
