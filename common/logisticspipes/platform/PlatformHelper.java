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

	boolean isClient();

	boolean isDevelopment();

	boolean canHarvest(Player player, BlockState state, BlockGetter level, BlockPos pos);

	float digSpeed(Player player, BlockState state, BlockPos pos);

	ServerPlayer createFakePlayer(ServerLevel level);

	boolean isFakePlayer(Player player);
}
