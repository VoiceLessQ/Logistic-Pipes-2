package logisticspipes;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.core.registries.BuiltInRegistries;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import logisticspipes.config.Configs;
import logisticspipes.interfaces.IItemAdvancedExistance;
import logisticspipes.network.PacketHandler;
import logisticspipes.network.packets.PlayerConfigToClientPacket;
import logisticspipes.network.packets.chassis.ChestGuiClosed;
import logisticspipes.network.packets.chassis.ChestGuiOpened;
import logisticspipes.network.packets.gui.GuiReopenPacket;
import logisticspipes.platform.ItemTransferPlatform;
import logisticspipes.modules.LogisticsModule;
import logisticspipes.pipes.PipeLogisticsChassis;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.proxy.MainProxy;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.renderer.GuiOverlay;
import logisticspipes.renderer.LogisticsHUDRenderer;
import logisticspipes.routing.ItemRoutingInformation;
import logisticspipes.ticks.VersionChecker;
import logisticspipes.utils.PlayerCollectionList;
import logisticspipes.utils.PlayerIdentifier;
import logisticspipes.utils.QuickSortChestMarkerStorage;
import logisticspipes.utils.string.ChatColor;
import network.rs485.logisticspipes.config.ClientConfiguration;
import network.rs485.logisticspipes.config.PlayerConfiguration;
import network.rs485.logisticspipes.module.AsyncQuicksortModule;
import network.rs485.logisticspipes.util.TextUtil;

public class LogisticsEventListener {

	public static final WeakHashMap<Player, List<WeakReference<AsyncQuicksortModule>>> chestQuickSortConnection = new WeakHashMap<>();
	public static Map<ChunkPos, PlayerCollectionList> watcherList = new ConcurrentHashMap<>();

	/** @return true to cancel the spawn */
	public boolean onEntitySpawn(Entity entity, Level level) {
		boolean cancel = false;
		if (entity instanceof ItemEntity && !level.isClientSide) {
			ItemStack stack = ((ItemEntity) entity).getItem();
			if (!stack.isEmpty() && stack.getItem() instanceof IItemAdvancedExistance && !((IItemAdvancedExistance) stack.getItem()).canExistInWorld(stack)) {
				cancel = true;
			}
			if (logisticspipes.utils.item.StackTag.hasTag(stack)) {
				for (String key : Objects.requireNonNull(logisticspipes.utils.item.StackTag.getTag(stack), "nbt for stack must be non-null").getAllKeys()) {
					if (key.startsWith("logisticspipes:routingdata")) {
						ItemRoutingInformation info = ItemRoutingInformation.restoreFromNBT(logisticspipes.utils.item.StackTag.getTag(stack).getCompound(key));
						info.setItemTimedout();
						((ItemEntity) entity).setItem(info.getItem().getItem().makeNormalStack(stack.getCount()));
						break;
					}
				}
			}
		}
		return cancel;
	}

	/** @return true to cancel the left click */
	public boolean onPlayerLeftClickBlock(final Player player, final BlockPos clickedPos) {
		boolean cancel = false;
		if (MainProxy.isServer(player.level())) {
			final BlockEntity tile = player.level().getBlockEntity(clickedPos);
			if (tile instanceof LogisticsTileGenericPipe) {
				if (((LogisticsTileGenericPipe) tile).pipe instanceof CoreRoutedPipe) {
					if (!((CoreRoutedPipe) ((LogisticsTileGenericPipe) tile).pipe).canBeDestroyedByPlayer(player)) {
						cancel = true;
						player.displayClientMessage(Component.translatable("lp.chat.permissiondenied"), false);
						((LogisticsTileGenericPipe) tile).scheduleNeighborChange();
						Level world = player.level();
						BlockPos pos = tile.getBlockPos();
						BlockState state = world.getBlockState(pos);
						world.sendBlockUpdated(pos, state, state, 2);
						((CoreRoutedPipe) ((LogisticsTileGenericPipe) tile).pipe).delayTo = System.currentTimeMillis() + 200;
						((CoreRoutedPipe) ((LogisticsTileGenericPipe) tile).pipe).repeatFor = 10;
					} else {
						((CoreRoutedPipe) ((LogisticsTileGenericPipe) tile).pipe).setDestroyByPlayer();
					}
				}
			}
		}
		return cancel;
	}

	public void onPlayerRightClickBlock(final Player player, final BlockPos pos) {
		if (MainProxy.isClient(player.level())) return;
		Level world = player.level();
		BlockEntity te = world.getBlockEntity(pos);
		if (te == null) return;
		// Only act on blocks that expose an item handler (chests, barrels, etc.)
		if (!ItemTransferPlatform.INSTANCE.hasItemHandler(world, pos, null)) return;

		List<WeakReference<AsyncQuicksortModule>> modules = null;

		for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
			BlockPos neighborPos = pos.relative(dir);
			BlockEntity neighbor = world.getBlockEntity(neighborPos);
			if (!(neighbor instanceof LogisticsTileGenericPipe)) continue;
			LogisticsTileGenericPipe pipeTile = (LogisticsTileGenericPipe) neighbor;
			if (!(pipeTile.pipe instanceof PipeLogisticsChassis)) continue;
			PipeLogisticsChassis chassis = (PipeLogisticsChassis) pipeTile.pipe;
			// The chassis must be pointing at the clicked block
			if (chassis.getPointedOrientation() != dir.getOpposite()) continue;

			final List<WeakReference<AsyncQuicksortModule>> found = modules == null ? new ArrayList<>() : modules;
			chassis.getModules().getModules()
					.filter(m -> m instanceof AsyncQuicksortModule)
					.forEach(m -> found.add(new WeakReference<>((AsyncQuicksortModule) m)));
			if (!found.isEmpty()) modules = found;
		}

		if (modules != null && !modules.isEmpty()) {
			chestQuickSortConnection.put(player, modules);
		}
	}

	public static HashMap<ResourceKey<Level>, Long> WorldLoadTime = new HashMap<>();

	public void WorldLoad(LevelAccessor levelAccessor) {
		if (MainProxy.isServer(levelAccessor)) {
			if (levelAccessor instanceof Level level) {
				ResourceKey<Level> dim = level.dimension();
				if (!LogisticsEventListener.WorldLoadTime.containsKey(dim)) {
					LogisticsEventListener.WorldLoadTime.put(dim, System.currentTimeMillis());
				}
			}
		}
		if (MainProxy.isClient(levelAccessor)) {
			SimpleServiceLocator.routerManager.clearClientRouters();
			LogisticsHUDRenderer.instance().clear();
		}
	}

	public void WorldUnload(LevelAccessor levelAccessor) {
		if (MainProxy.isServer(levelAccessor)) {
			if (levelAccessor instanceof Level level) {
				SimpleServiceLocator.routerManager.dimensionUnloaded(level.dimension().location());
			}
		}
	}

	public void watchChunk(ChunkPos pos, ServerPlayer player) {
		if (!LogisticsEventListener.watcherList.containsKey(pos)) {
			LogisticsEventListener.watcherList.put(pos, new PlayerCollectionList());
		}
		LogisticsEventListener.watcherList.get(pos).add(player);
	}

	public void unWatchChunk(ChunkPos pos, ServerPlayer player) {
		if (LogisticsEventListener.watcherList.containsKey(pos)) {
			LogisticsEventListener.watcherList.get(pos).remove(player);
		}
	}

	public void onPlayerLogin(Player player) {
		if (MainProxy.isServer(player.level())) {
			SimpleServiceLocator.securityStationManager.sendClientAuthorizationList(player);
		}

		SimpleServiceLocator.serverBufferHandler.clear(player);
		ClientConfiguration config = LogisticsPipes.getServerConfigManager().getPlayerConfiguration(PlayerIdentifier.get(player));
		MainProxy.sendPacketToPlayer(PacketHandler.getPacket(PlayerConfigToClientPacket.class).setConfig(config), player);
	}

	public void onPlayerLogout(Player player) {
		SimpleServiceLocator.serverBufferHandler.clear(player);
	}

	@AllArgsConstructor
	private static class GuiEntry {

		@Getter
		private final int xCoord;
		@Getter
		private final int yCoord;
		@Getter
		private final int zCoord;
		@Getter
		private final int guiID;
		@Getter
		@Setter
		private boolean isActive;
	}

	@Getter(lazy = true)
	private static final Queue<GuiEntry> guiPos = new LinkedList<>();

	// Opening fires before Closing on a screen swap; Closing must not undo it
	private static boolean screenSwapPending = false;

	// Handle GuiReopen — Opening event (screen becoming visible)
	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public void onGuiOpen(Screen currentScreen, Screen newScreen) {
		// Guard: no server connection (e.g. main menu) — nothing to notify
		if (net.minecraft.client.Minecraft.getInstance().getConnection() == null) {
			return;
		}
		if (!LogisticsEventListener.getGuiPos().isEmpty()) {
			GuiEntry part = LogisticsEventListener.getGuiPos().peek();
			part.setActive(true);
		}
		screenSwapPending = currentScreen != null;
		// LP1 matched GuiChest only, not every container (player inventory included)
		if (newScreen instanceof net.minecraft.client.gui.screens.inventory.ContainerScreen) {
			MainProxy.sendPacketToServer(PacketHandler.getPacket(ChestGuiOpened.class));
		} else {
			QuickSortChestMarkerStorage.getInstance().disable();
			MainProxy.sendPacketToServer(PacketHandler.getPacket(ChestGuiClosed.class));
		}
	}

	// Handle GuiReopen — Closing event (screen being dismissed without a replacement)
	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public void onGuiClose() {
		// Guard: no server connection (e.g. main menu) — nothing to notify
		if (net.minecraft.client.Minecraft.getInstance().getConnection() == null) {
			return;
		}
		if (!LogisticsEventListener.getGuiPos().isEmpty()) {
			GuiEntry part = LogisticsEventListener.getGuiPos().peek();
			if (part.isActive()) {
				part = LogisticsEventListener.getGuiPos().poll();
				MainProxy.sendPacketToServer(PacketHandler.getPacket(GuiReopenPacket.class).setGuiID(part.getGuiID()).setPosX(part.getXCoord()).setPosY(part.getYCoord()).setPosZ(part.getZCoord()));
				GuiOverlay.getInstance().setOverlaySlotActive(false);
			}
		}
		GuiOverlay.getInstance().setOverlaySlotActive(false);
		if (screenSwapPending) {
			screenSwapPending = false;
		} else {
			// LP1 got a null-screen GuiOpenEvent here; NeoForge only fires Closing
			QuickSortChestMarkerStorage.getInstance().disable();
			MainProxy.sendPacketToServer(PacketHandler.getPacket(ChestGuiClosed.class));
		}
	}

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public static void addGuiToReopen(int xCoord, int yCoord, int zCoord, int guiID) {
		LogisticsEventListener.getGuiPos().add(new GuiEntry(xCoord, yCoord, zCoord, guiID, false));
	}

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public void clientLoggedIn() {
		SimpleServiceLocator.clientBufferHandler.clear();

		if (Configs.CHECK_FOR_UPDATES) {
			LogisticsPipes.singleThreadExecutor.execute(() -> {
				// try to get player entity ten times, once a second
				int times = 0;
				LocalPlayer playerEntity;
				do {
					try {
						Thread.sleep(1000);
					} catch (InterruptedException e) {
						return;
					}
					playerEntity = Minecraft.getInstance().player;
					++times;
				} while (playerEntity == null && times <= 10);

				if (times > 10) {
					return;
				}

				VersionChecker checker = LogisticsPipes.versionChecker;
				if (checker.isNewVersionAvailable()) {
					LocalPlayer player = playerEntity;
					Minecraft.getInstance().execute(() -> {
						player.displayClientMessage(Component.literal(checker.getVersionCheckerStatus()), false);
						player.displayClientMessage(Component.literal("Use \"/logisticspipes changelog\" to see a changelog."), false);
					});
				}
			});
		}
	}

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public void onItemStackToolTip(ItemStack itemStack, List<Component> list) {
		if (logisticspipes.utils.item.StackTag.hasTag(itemStack)) {
			for (String key : logisticspipes.utils.item.StackTag.getTag(itemStack).getAllKeys()) {
				if (key.startsWith("logisticspipes:routingdata")) {
					ItemRoutingInformation info = ItemRoutingInformation.restoreFromNBT(logisticspipes.utils.item.StackTag.getTag(itemStack).getCompound(key));
					list.set(0, Component.literal(ChatColor.RED + "!!! " + ChatColor.WHITE)
							.append(list.get(0))
							.append(Component.literal(ChatColor.RED + " !!!" + ChatColor.WHITE)));
					list.add(1, Component.translatable("itemstackinfo.lprouteditem"));
					list.add(2, Component.translatable("itemstackinfo.lproutediteminfo"));
					list.add(3, Component.literal(TextUtil.translate("itemstackinfo.lprouteditemtype") + ": " + info.getItem().toString()));
				}
			}
		}
	}

	/**
	 * Replaces the 1.12.2 ASM injection of TEControl.validate/invalidate into all TileEntity subclasses.
	 * When any block changes (placed, broken, or neighbour update), check the six adjacent positions for
	 * LP routing pipes and flag their routers for adjacency recheck.  This covers the case where a
	 * non-LP inventory (chest, machine, etc.) is placed or removed next to a provider/requester pipe.
	 */
	public void onNeighborNotify(LevelAccessor levelAccessor, BlockPos changed, EnumSet<Direction> notifiedSides) {
		if (!(levelAccessor instanceof Level)) return;
		Level level = (Level) levelAccessor;
		if (level.isClientSide()) return;
		for (net.minecraft.core.Direction dir : notifiedSides) {
			BlockEntity neighbor = level.getBlockEntity(changed.relative(dir));
			if (neighbor instanceof LogisticsTileGenericPipe pipe
					&& pipe.pipe instanceof CoreRoutedPipe routedPipe
					&& !routedPipe.stillNeedReplace()) {
				routedPipe.getRouter().update(false, routedPipe);
			}
		}
	}

	public void onItemCrafting(Player player, ItemStack crafted) {
		if (!player.level().isClientSide && !crafted.isEmpty()) {
			if (BuiltInRegistries.ITEM.getKey(crafted.getItem()).getNamespace().equals(LPConstants.LP_MOD_ID)) {
				PlayerIdentifier identifier = PlayerIdentifier.get(player);
				PlayerConfiguration config = LogisticsPipes.getServerConfigManager().getPlayerConfiguration(identifier);
				if (!config.getHasCraftedLPItem() && !LogisticsPipes.isDEBUG()) {
					ItemStack book = new ItemStack(LPItems.itemGuideBook.get(), 1);
					player.addItem(book);

					config.setHasCraftedLPItem(true);
					LogisticsPipes.getServerConfigManager().setPlayerConfiguration(identifier, config);
				}
			}
		}
	}
}
