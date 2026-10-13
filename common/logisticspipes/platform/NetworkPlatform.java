package logisticspipes.platform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public interface NetworkPlatform {

	NetworkPlatform INSTANCE = Services.load(NetworkPlatform.class);

	/** Client side only. */
	void sendToServer(CustomPacketPayload payload);

	void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

	void sendToAllPlayers(CustomPacketPayload payload);

	void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload);
}
