package logisticspipes.platform.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.TickEvent;

import logisticspipes.LogisticsEventListener;
import logisticspipes.commands.chathelper.LPChatListener;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.routing.channels.ChannelManagerProvider;
import logisticspipes.routing.pathfinder.changedetection.BlockChangeListener;
import logisticspipes.ticks.LPTickHandler;
import logisticspipes.ticks.QueuedTasks;
import network.rs485.logisticspipes.property.PropertyUpdaterEventListener;

public final class ForgeGameEvents {

	private final LPTickHandler tickHandler = new LPTickHandler();
	private final QueuedTasks queuedTasks = new QueuedTasks();
	private final LogisticsEventListener eventListener = new LogisticsEventListener();
	private final LPChatListener chatListener = new LPChatListener();
	private final BlockChangeListener blockChangeListener = new BlockChangeListener();

	private ForgeGameEvents() {}

	public static void register() {
		ForgeGameEvents glue = new ForgeGameEvents();
		MinecraftForge.EVENT_BUS.register(glue);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			MinecraftForge.EVENT_BUS.register(new ForgeClientCommonEvents(glue.tickHandler, glue.eventListener, glue.chatListener));
		}
	}


	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent.Post event) {
		tickHandler.serverTick();
		queuedTasks.tickEnd();
	}

	@SubscribeEvent
	public void onLevelTick(TickEvent.LevelTickEvent.Post event) {
		tickHandler.worldTick(event.level);
	}


	@SubscribeEvent
	public void onLevelLoad(LevelEvent.Load event) {
		eventListener.WorldLoad(event.getLevel());
	}

	@SubscribeEvent
	public void onLevelUnload(LevelEvent.Unload event) {
		if (SimpleServiceLocator.channelManagerProvider instanceof ChannelManagerProvider provider) {
			provider.onWorldUnload(event.getLevel());
		}
		eventListener.WorldUnload(event.getLevel());
	}

	@SubscribeEvent
	public void onChunkWatch(ChunkWatchEvent.Watch event) {
		eventListener.watchChunk(event.getPos(), event.getPlayer());
	}

	@SubscribeEvent
	public void onChunkUnWatch(ChunkWatchEvent.UnWatch event) {
		eventListener.unWatchChunk(event.getPos(), event.getPlayer());
	}

	@SubscribeEvent
	public void onEntityJoinLevel(EntityJoinLevelEvent event) {
		if (eventListener.onEntitySpawn(event.getEntity(), event.getLevel())) {
			event.setCanceled(true);
		}
	}


	@SubscribeEvent
	public void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
		eventListener.onNeighborNotify(event.getLevel(), event.getPos(), event.getNotifiedSides());
	}

	@SubscribeEvent
	public void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
		blockChangeListener.onBlockPlaced(event.getLevel(), event.getPos());
	}

	@SubscribeEvent
	public void onBlockBroken(BlockEvent.BreakEvent event) {
		blockChangeListener.onBlockBroken(event.getLevel(), event.getPos());
	}


	@SubscribeEvent
	public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
		if (eventListener.onPlayerLeftClickBlock(event.getEntity(), event.getPos())) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		eventListener.onPlayerRightClickBlock(event.getEntity(), event.getPos());
	}

	@SubscribeEvent
	public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		eventListener.onPlayerLogin(event.getEntity());
	}

	@SubscribeEvent
	public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
		eventListener.onPlayerLogout(event.getEntity());
	}

	@SubscribeEvent
	public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
		eventListener.onItemCrafting(event.getEntity(), event.getCrafting());
	}

	@SubscribeEvent
	public void onServerChat(ServerChatEvent event) {
		if (chatListener.serverChat(event.getPlayer(), event.getMessage())) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onContainerOpen(PlayerContainerEvent.Open event) {
		PropertyUpdaterEventListener.INSTANCE.openContainer(event.getEntity(), event.getContainer());
	}

	@SubscribeEvent
	public void onContainerClose(PlayerContainerEvent.Close event) {
		PropertyUpdaterEventListener.INSTANCE.closeContainer(event.getEntity());
	}
}
