package logisticspipes.platform.fabric.client;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import logisticspipes.network.LPPacketPayload;
import logisticspipes.network.PacketHandler;

public final class FabricClientNetworking {

	private FabricClientNetworking() {}

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(LPPacketPayload.TYPE, (payload, context) -> {
			try {
				PacketHandler.onPacketData(payload.getData(), context.player());
			} finally {
				payload.release();
			}
		});
	}

	public static void sendToServer(CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload);
	}
}
