package logisticspipes.platform.neoforge;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.EventHooks;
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

	@Override
	public boolean isClient() {
		return FMLEnvironment.dist.isClient();
	}

	@Override
	public boolean isDevelopment() {
		return !FMLEnvironment.production;
	}

	@Override
	public boolean canHarvest(Player player, BlockState state, BlockGetter level, BlockPos pos) {
		return EventHooks.doPlayerHarvestCheck(player, state, level, pos);
	}

	@Override
	public float digSpeed(Player player, BlockState state, BlockPos pos) {
		return player.getDigSpeed(state, pos);
	}

	@Override
	public ServerPlayer createFakePlayer(ServerLevel level) {
		return new NeoForgeFakePlayer(level);
	}

	@Override
	public boolean isFakePlayer(Player player) {
		return player instanceof FakePlayer;
	}
}
