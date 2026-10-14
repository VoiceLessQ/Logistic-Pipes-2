package logisticspipes.platform.forge;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import logisticspipes.LogisticsEventListener;
import logisticspipes.commands.chathelper.LPChatListener;
import logisticspipes.ticks.LPTickHandler;

public final class ForgeClientCommonEvents {

	private final LPTickHandler tickHandler;
	private final LogisticsEventListener eventListener;
	private final LPChatListener chatListener;

	ForgeClientCommonEvents(LPTickHandler tickHandler, LogisticsEventListener eventListener, LPChatListener chatListener) {
		this.tickHandler = tickHandler;
		this.eventListener = eventListener;
		this.chatListener = chatListener;
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent.Post event) {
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
