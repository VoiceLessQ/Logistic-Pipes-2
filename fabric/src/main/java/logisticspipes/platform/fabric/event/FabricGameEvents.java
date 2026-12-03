package logisticspipes.platform.fabric.event;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import logisticspipes.LogisticsEventListener;
import logisticspipes.commands.chathelper.LPChatListener;
import logisticspipes.platform.PlatformHelper;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.routing.channels.ChannelManagerProvider;
import logisticspipes.routing.pathfinder.changedetection.BlockChangeListener;
import logisticspipes.ticks.LPTickHandler;
import logisticspipes.ticks.QueuedTasks;
import network.rs485.logisticspipes.property.PropertyUpdaterEventListener;

public final class FabricGameEvents {

	private static FabricGameEvents instance;
	private static PlaceCapture placeCapture;

	private final LPTickHandler tickHandler = new LPTickHandler();
	private final QueuedTasks queuedTasks = new QueuedTasks();
	private final LogisticsEventListener eventListener = new LogisticsEventListener();
	private final LPChatListener chatListener = new LPChatListener();
	private final BlockChangeListener blockChangeListener = new BlockChangeListener();

	private FabricGameEvents() {}

	public static void register() {
		FabricGameEvents glue = new FabricGameEvents();
		instance = glue;
		ServerTickEvents.END_SERVER_TICK.register(server -> glue.onServerTick());
		ServerTickEvents.END_WORLD_TICK.register(glue.tickHandler::worldTick);
		ServerWorldEvents.LOAD.register((server, level) -> glue.eventListener.WorldLoad(level));
		ServerWorldEvents.UNLOAD.register((server, level) -> glue.levelUnload(level));
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			glue.blockChangeListener.onBlockBroken(level, pos);
			return true;
		});
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			glue.eventListener.onPlayerRightClickBlock(player, hitResult.getBlockPos());
			return InteractionResult.PASS;
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> glue.eventListener.onPlayerLogin(handler.player));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> glue.eventListener.onPlayerLogout(handler.player));
		ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> !glue.chatListener.serverChat(sender, message.decoratedContent()));
		if (PlatformHelper.INSTANCE.isClient()) {
			logisticspipes.platform.fabric.client.FabricClientCommonEvents.register(glue.tickHandler, glue.eventListener, glue.chatListener);
		}
	}

	private void onServerTick() {
		tickHandler.serverTick();
		queuedTasks.tickEnd();
	}

	private void levelUnload(Level level) {
		if (SimpleServiceLocator.channelManagerProvider instanceof ChannelManagerProvider provider) {
			provider.onWorldUnload(level);
		}
		eventListener.WorldUnload(level);
	}

	public static void onLevelLoad(Level level) {
		if (instance != null) instance.eventListener.WorldLoad(level);
	}

	public static void onLevelUnload(Level level) {
		if (instance != null) instance.levelUnload(level);
	}

	public static void onChunkWatch(ServerPlayer player, ChunkPos pos) {
		if (instance != null) instance.eventListener.watchChunk(pos, player);
	}

	public static void onChunkUnWatch(ServerPlayer player, ChunkPos pos) {
		if (instance != null) instance.eventListener.unWatchChunk(pos, player);
	}

	public static boolean onEntityJoinLevel(Entity entity, Level level) {
		return instance != null && instance.eventListener.onEntitySpawn(entity, level);
	}

	public static void onNeighborNotify(Level level, BlockPos pos, @Nullable Direction skipped) {
		if (instance == null) return;
		EnumSet<Direction> sides = EnumSet.allOf(Direction.class);
		if (skipped != null) sides.remove(skipped);
		instance.eventListener.onNeighborNotify(level, pos, sides);
	}

	public static void onNeighborNotify(Level level, BlockPos pos, EnumSet<Direction> sides) {
		if (instance != null) instance.eventListener.onNeighborNotify(level, pos, sides);
	}

	public static boolean onLeftClickBlock(Player player, BlockPos pos) {
		return instance != null && instance.eventListener.onPlayerLeftClickBlock(player, pos);
	}

	public static void onItemCrafted(Player player, ItemStack crafted) {
		if (instance != null) instance.eventListener.onItemCrafting(player, crafted);
	}

	public static void onContainerOpen(ServerPlayer player, AbstractContainerMenu menu) {
		if (instance != null) PropertyUpdaterEventListener.INSTANCE.openContainer(player, menu);
	}

	public static void onContainerClose(ServerPlayer player) {
		if (instance != null) PropertyUpdaterEventListener.INSTANCE.closeContainer(player);
	}

	public static void onBlockPlaced(Level level, BlockPos pos) {
		if (instance != null) instance.blockChangeListener.onBlockPlaced(level, pos);
	}

	public static InteractionResult captureBlockPlacement(Item item, UseOnContext context, Supplier<InteractionResult> use) {
		Level level = context.getLevel();
		if (instance == null || level.isClientSide || item instanceof BucketItem) return use.get();
		PlaceCapture outer = placeCapture;
		PlaceCapture capture = new PlaceCapture(level);
		placeCapture = capture;
		InteractionResult result;
		try {
			result = use.get();
		} finally {
			placeCapture = outer;
		}
		if (result.consumesAction() && !capture.positions.isEmpty()) {
			instance.blockChangeListener.onBlockPlaced(level, capture.positions.get(0));
		}
		return result;
	}

	public static void onBlockSet(Level level, BlockPos pos) {
		PlaceCapture capture = placeCapture;
		if (capture != null && capture.level == level) capture.positions.add(pos.immutable());
	}

	private static final class PlaceCapture {

		private final Level level;
		private final List<BlockPos> positions = new ArrayList<>();

		private PlaceCapture(Level level) {
			this.level = level;
		}
	}
}
