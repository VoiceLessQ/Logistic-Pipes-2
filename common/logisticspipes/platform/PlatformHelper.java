package logisticspipes.platform;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public interface PlatformHelper {

	PlatformHelper INSTANCE = Services.load(PlatformHelper.class);

	/** The running server (integrated or dedicated), or null when none is running. */
	@Nullable
	MinecraftServer currentServer();

	/** Announces a menu LP opened by hand, so container-open listeners still run. */
	void fireContainerOpened(ServerPlayer player, AbstractContainerMenu menu);

	/** True on the client dist, including its integrated server thread. */
	boolean isClient();

	/** True when running from a dev workspace rather than a production jar. */
	boolean isDevelopment();

	/** Whether the player's tool can harvest the block, as the loader decides it. */
	boolean canHarvest(Player player, BlockState state, BlockGetter level, BlockPos pos);

	/** The player's mining speed against the block, with loader hooks applied. */
	float digSpeed(Player player, BlockState state, BlockPos pos);

	/** LP's own fake player for the level: fixed profile, never ticks. */
	ServerPlayer createFakePlayer(ServerLevel level);

	/** Whether the player is any mod's fake player. */
	boolean isFakePlayer(Player player);
}
