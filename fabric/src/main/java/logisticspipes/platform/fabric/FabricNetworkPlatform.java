package logisticspipes.platform.fabric;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import logisticspipes.network.LPPacketPayload;
import logisticspipes.network.PacketHandler;
import logisticspipes.platform.NetworkPlatform;
import logisticspipes.platform.PlatformHelper;
import logisticspipes.platform.fabric.client.FabricClientNetworking;

public class FabricNetworkPlatform implements NetworkPlatform {

	public static void registerPayloads() {
		PayloadTypeRegistry.playC2S().register(LPPacketPayload.TYPE, LPPacketPayload.STREAM_CODEC);
		PayloadTypeRegistry.playS2C().register(LPPacketPayload.TYPE, LPPacketPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(LPPacketPayload.TYPE, (payload, context) -> {
			try {
				PacketHandler.onPacketData(payload.getData(), context.player());
			} finally {
				payload.release();
			}
		});
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		FabricClientNetworking.sendToServer(payload);
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		ServerPlayNetworking.send(player, payload);
	}

	@Override
	public void sendToAllPlayers(CustomPacketPayload payload) {
		MinecraftServer server = PlatformHelper.INSTANCE.currentServer();
		if (server == null) {
			throw new IllegalStateException("Cannot send to all players without a running server");
		}
		server.getPlayerList().broadcastAll(ServerPlayNetworking.createS2CPacket(payload));
	}

	@Override
	public void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload) {
		for (ServerPlayer player : PlayerLookup.tracking(level, pos)) {
			ServerPlayNetworking.send(player, payload);
		}
	}
}
