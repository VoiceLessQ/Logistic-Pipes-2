package logisticspipes.platform.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import logisticspipes.LogisticsEventListener;
import logisticspipes.commands.chathelper.LPChatListener;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.routing.channels.ChannelManagerProvider;
import logisticspipes.routing.pathfinder.changedetection.BlockChangeListener;
import logisticspipes.ticks.LPTickHandler;
import logisticspipes.ticks.QueuedTasks;
import network.rs485.logisticspipes.property.PropertyUpdaterEventListener;

/** NeoForge game-bus subscriptions for gameplay events; each one unpacks the event and calls common code. */
public final class NeoForgeGameEvents {

	private final LPTickHandler tickHandler = new LPTickHandler();
	private final QueuedTasks queuedTasks = new QueuedTasks();
	private final LogisticsEventListener eventListener = new LogisticsEventListener();
	private final LPChatListener chatListener = new LPChatListener();
	private final BlockChangeListener blockChangeListener = new BlockChangeListener();

	private NeoForgeGameEvents() {}

	/** Called during common setup, after the service locator is filled. */
	public static void register() {
		NeoForgeGameEvents glue = new NeoForgeGameEvents();
		NeoForge.EVENT_BUS.register(glue);
		if (FMLEnvironment.dist == Dist.CLIENT) {
			NeoForge.EVENT_BUS.register(new NeoForgeClientCommonEvents(glue.tickHandler, glue.eventListener, glue.chatListener));
		}
	}

	// ── Ticks ────────────────────────────────────────────────────────────────

	@SubscribeEvent
	public void onServerTick(ServerTickEvent.Post event) {
		tickHandler.serverTick();
		queuedTasks.tickEnd();
	}

	@SubscribeEvent
	public void onLevelTick(LevelTickEvent.Post event) {
		tickHandler.worldTick(event.getLevel());
	}

	// ── Level and chunks ─────────────────────────────────────────────────────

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

	// ── Blocks ───────────────────────────────────────────────────────────────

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

	// ── Players ──────────────────────────────────────────────────────────────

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
