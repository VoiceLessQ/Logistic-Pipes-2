package logisticspipes.platform.neoforge;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import logisticspipes.platform.PlatformHelper;

public class NeoForgePlatformHelper implements PlatformHelper {

	@Override
	public MinecraftServer currentServer() {
		return ServerLifecycleHooks.getCurrentServer();
	}

	@Override
	public void fireContainerOpened(ServerPlayer player, AbstractContainerMenu menu) {
		NeoForge.EVENT_BUS.post(new PlayerContainerEvent.Open(player, menu));
	}
}
