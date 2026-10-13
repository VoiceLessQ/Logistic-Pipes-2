package logisticspipes.platform;

import javax.annotation.Nullable;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface PlatformHelper {

	PlatformHelper INSTANCE = Services.load(PlatformHelper.class);

	/** The running server (integrated or dedicated), or null when none is running. */
	@Nullable
	MinecraftServer currentServer();

	/** Announces a menu LP opened by hand, so container-open listeners still run. */
	void fireContainerOpened(ServerPlayer player, AbstractContainerMenu menu);
}
