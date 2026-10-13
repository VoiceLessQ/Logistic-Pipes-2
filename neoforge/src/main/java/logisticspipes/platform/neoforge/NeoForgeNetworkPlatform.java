package logisticspipes.platform.neoforge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import logisticspipes.network.LPPacketPayload;
import logisticspipes.network.PacketHandler;
import logisticspipes.platform.NetworkPlatform;

public class NeoForgeNetworkPlatform implements NetworkPlatform {

	private static final String PROTOCOL_VERSION = "1";

	/** Mod-bus listener; replaces the SimpleChannel registration. Handled on the main thread. */
	public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
		registrar.playBidirectional(LPPacketPayload.TYPE, LPPacketPayload.STREAM_CODEC, (payload, context) -> {
			try {
				Player player = context.player();
				PacketHandler.onPacketData(payload.getData(), player);
			} finally {
				payload.release();
			}
		});
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		PacketDistributor.sendToServer(payload);
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	@Override
	public void sendToAllPlayers(CustomPacketPayload payload) {
		PacketDistributor.sendToAllPlayers(payload);
	}

	@Override
	public void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingChunk(level, pos, payload);
	}
}
