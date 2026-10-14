package logisticspipes.platform.forge;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.Channel;

import logisticspipes.network.LPPacketPayload;
import logisticspipes.network.PacketHandler;
import logisticspipes.platform.NetworkPlatform;
import logisticspipes.proxy.MainProxy;

public class ForgeNetworkPlatform implements NetworkPlatform {

	private static final int PROTOCOL_VERSION = 1;

	private static Channel<CustomPacketPayload> channel;

	static void register() {
		channel = ChannelBuilder.named(LPPacketPayload.TYPE.id())
				.networkProtocolVersion(PROTOCOL_VERSION)
				.payloadChannel()
				.play()
				.bidirectional()
				.add(LPPacketPayload.TYPE, LPPacketPayload.STREAM_CODEC, ForgeNetworkPlatform::handle)
				.build();
	}

	private static void handle(LPPacketPayload payload, CustomPayloadEvent.Context context) {
		context.enqueueWork(() -> {
			try {
				Player player = context.isServerSide() ? context.getSender() : MainProxy.proxy.getClientPlayer();
				PacketHandler.onPacketData(payload.getData(), player);
			} finally {
				payload.release();
			}
		});
		context.setPacketHandled(true);
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		channel.send(payload, PacketDistributor.SERVER.noArg());
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		channel.send(payload, PacketDistributor.PLAYER.with(player));
	}

	@Override
	public void sendToAllPlayers(CustomPacketPayload payload) {
		channel.send(payload, PacketDistributor.ALL.noArg());
	}

	@Override
	public void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload) {
		LevelChunk chunk = level.getChunkSource().getChunkNow(pos.x, pos.z);
		if (chunk != null) {
			channel.send(payload, PacketDistributor.TRACKING_CHUNK.with(chunk));
		}
	}
}
