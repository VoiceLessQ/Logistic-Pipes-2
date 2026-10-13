package logisticspipes.platform.neoforge;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import logisticspipes.LogisticsEventListener;
import logisticspipes.commands.chathelper.LPChatListener;
import logisticspipes.ticks.LPTickHandler;

/** Client-only game-bus subscriptions of the common listeners; registered on Dist.CLIENT only. */
public final class NeoForgeClientCommonEvents {

	private final LPTickHandler tickHandler;
	private final LogisticsEventListener eventListener;
	private final LPChatListener chatListener;

	NeoForgeClientCommonEvents(LPTickHandler tickHandler, LogisticsEventListener eventListener, LPChatListener chatListener) {
		this.tickHandler = tickHandler;
		this.eventListener = eventListener;
		this.chatListener = chatListener;
	}

	@SubscribeEvent
	public void onClientTick(ClientTickEvent.Post event) {
		tickHandler.clientTick();
	}

	@SubscribeEvent
	public void onClientChat(ClientChatReceivedEvent event) {
		if (chatListener.clientChat(event.getMessage())) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onScreenOpening(ScreenEvent.Opening event) {
		eventListener.onGuiOpen(event.getCurrentScreen(), event.getNewScreen());
	}

	@SubscribeEvent
	public void onScreenClosing(ScreenEvent.Closing event) {
		eventListener.onGuiClose();
	}

	@SubscribeEvent
	public void onClientLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
		eventListener.clientLoggedIn();
	}

	@SubscribeEvent
	public void onItemTooltip(ItemTooltipEvent event) {
		eventListener.onItemStackToolTip(event.getItemStack(), event.getToolTip());
	}
}
