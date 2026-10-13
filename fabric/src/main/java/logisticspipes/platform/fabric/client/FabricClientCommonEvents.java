package logisticspipes.platform.fabric.client;

import javax.annotation.Nullable;

import net.minecraft.client.gui.screens.Screen;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

import logisticspipes.LogisticsEventListener;
import logisticspipes.commands.chathelper.LPChatListener;
import logisticspipes.ticks.LPTickHandler;

public final class FabricClientCommonEvents {

	private static FabricClientCommonEvents instance;

	private final LPTickHandler tickHandler;
	private final LogisticsEventListener eventListener;
	private final LPChatListener chatListener;

	private FabricClientCommonEvents(LPTickHandler tickHandler, LogisticsEventListener eventListener, LPChatListener chatListener) {
		this.tickHandler = tickHandler;
		this.eventListener = eventListener;
		this.chatListener = chatListener;
	}

	public static void register(LPTickHandler tickHandler, LogisticsEventListener eventListener, LPChatListener chatListener) {
		FabricClientCommonEvents glue = new FabricClientCommonEvents(tickHandler, eventListener, chatListener);
		instance = glue;
		ClientTickEvents.END_CLIENT_TICK.register(client -> glue.tickHandler.clientTick());
		ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> !glue.chatListener.clientChat(message));
		ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> !glue.chatListener.clientChat(message));
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> glue.eventListener.clientLoggedIn());
		ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> glue.eventListener.onItemStackToolTip(stack, lines));
	}

	public static void onScreenChange(@Nullable Screen current, @Nullable Screen next) {
		if (instance == null) return;
		if (next != null) instance.eventListener.onGuiOpen(current, next);
		if (current != null && next != current) instance.eventListener.onGuiClose();
	}
}
