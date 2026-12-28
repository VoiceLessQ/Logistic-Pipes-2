package logisticspipes.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import logisticspipes.LPBlocks;
import logisticspipes.LPConstants;
import logisticspipes.LPItems;
import logisticspipes.config.Configs;
import logisticspipes.routing.IRouter;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.platform.PlatformHelper;
import logisticspipes.routing.channels.ChannelInformation;
import logisticspipes.routing.channels.ChannelManager;
import logisticspipes.utils.CraftingUtil;
import logisticspipes.utils.PlayerIdentifier;
import logisticspipes.utils.item.ItemIdentifier;
import network.rs485.logisticspipes.util.LPDataIOWrapper;

public final class SharedGameTests {

	public static final BlockPos PIPE = new BlockPos(2, 2, 2);

	private SharedGameTests() {}

	public static LogisticsTileGenericPipe placeBasicPipe(GameTestHelper helper) {
		BlockPos abs = helper.absolutePos(PIPE);
		CoreUnroutedPipe pipe = LogisticsBlockGenericPipe.createPipe(LPItems.pipeBasic.get());
		helper.assertTrue(pipe != null, "createPipe returned null for pipe_basic");
		helper.assertTrue(LogisticsBlockGenericPipe.placePipe(pipe, helper.getLevel(), abs, LPBlocks.pipe.get()), "placePipe failed");
		if (!(helper.getLevel().getBlockEntity(abs) instanceof LogisticsTileGenericPipe tile)) {
			throw new net.minecraft.gametest.framework.GameTestAssertException("no pipe block entity at " + abs);
		}
		return tile;
	}

	/** Worklog item 1: pipe break time follows Configs.pipeDurability (LP1 getBlockHardness). */
	public static void pipeBreakTimeFollowsConfig(GameTestHelper helper) {
		placeBasicPipe(helper);
		BlockPos abs = helper.absolutePos(PIPE);
		BlockState state = helper.getLevel().getBlockState(abs);
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		float digSpeed = PlatformHelper.INSTANCE.digSpeed(player, state, abs);
		float expected = digSpeed / Configs.pipeDurability / 30F;
		float actual = state.getDestroyProgress(player, helper.getLevel(), abs);
		helper.assertTrue(Math.abs(actual - expected) < 1e-5F,
				"destroy progress " + actual + ", expected " + expected + " (pipeDurability " + Configs.pipeDurability + ")");
		helper.succeed();
	}

	/** A survival player breaking a pipe gets the pipe item and its upgrades back. */
	public static void pipeBreakDropsPipeAndUpgrades(GameTestHelper helper) {
		LogisticsTileGenericPipe tile = placeBasicPipe(helper);
		BlockPos abs = helper.absolutePos(PIPE);
		Item speed = logisticspipes.items.ItemUpgrade.getAndCheckUpgrade(LPItems.upgrades.get(logisticspipes.pipes.upgrades.SpeedUpgrade.getName()));
		((CoreRoutedPipe) tile.pipe).getOriginalUpgradeManager().inv.setItem(0, new ItemStack(speed));
		// FakePlayer: a mock ServerPlayer logs in and LP's login packet fails on its unnegotiated connection
		ServerPlayer player = PlatformHelper.INSTANCE.createFakePlayer(helper.getLevel());
		player.setGameMode(GameType.SURVIVAL);
		helper.assertTrue(player.gameMode.destroyBlock(abs), "destroyBlock refused");
		List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(2));
		long pipes = drops.stream().filter(e -> e.getItem().is(LPItems.pipeBasic.get())).mapToInt(e -> e.getItem().getCount()).sum();
		long upgrades = drops.stream().filter(e -> e.getItem().is(speed)).mapToInt(e -> e.getItem().getCount()).sum();
		helper.assertTrue(pipes == 1 && upgrades == 1, "drops " + drops.stream().map(ItemEntity::getItem).toList());
		drops.forEach(ItemEntity::discard);
		helper.succeed();
	}

	/** Chunk unload (onChunkUnloaded, then setRemoved) keeps the router registered, like LP1; a break destroys it. */
	public static void chunkUnloadKeepsRouter(GameTestHelper helper) {
		LogisticsTileGenericPipe tile = placeBasicPipe(helper);
		CoreRoutedPipe pipe = (CoreRoutedPipe) tile.pipe;
		IRouter router = pipe.getRouter();
		int id = router.getSimpleID();
		tile.onChunkUnloaded();
		tile.setRemoved();
		boolean kept = SimpleServiceLocator.routerManager.getRouter(id) == router;
		// the unload flag sticks to this block entity; release the router as a real reload would replace it
		pipe.invalidate();
		boolean released = SimpleServiceLocator.routerManager.getRouter(id) == null;
		helper.assertTrue(kept && released, "kept after unload=" + kept + " released after invalidate=" + released);
		helper.succeed();
	}

	/** A vanilla chest placed or broken next to a pipe updates its adjacent inventories within a few ticks, not at the 30s re-scan. */
	public static void chestNeighbourRefreshesAdjacent(GameTestHelper helper) {
		CoreRoutedPipe pipe = (CoreRoutedPipe) placeBasicPipe(helper).pipe;
		BlockPos chest = PIPE.east();
		helper.startSequence()
				.thenExecuteAfter(5, () -> helper.setBlock(chest, Blocks.CHEST))
				.thenExecuteAfter(3, () -> helper.assertTrue(pipe.getAvailableAdjacent().inventories().size() == 1,
						"after place: " + pipe.getAvailableAdjacent().inventories()))
				.thenExecute(() -> helper.destroyBlock(chest))
				.thenExecuteAfter(3, () -> helper.assertTrue(pipe.getAvailableAdjacent().inventories().isEmpty(),
						"after break: " + pipe.getAvailableAdjacent().inventories()))
				.thenSucceed();
	}

	/** Worklog item 2: the reset recipe returns one clean item per matching stack (LP1). */
	public static void resetRecipeReturnsOnePerItem(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (int count : new int[] { 1, 3 }) {
			List<ItemStack> grid = new ArrayList<>();
			for (int i = 0; i < 9; i++) {
				ItemStack stack = ItemStack.EMPTY;
				if (i < count) {
					stack = new ItemStack(LPItems.remoteOrderer.get());
					CompoundTag tag = new CompoundTag();
					tag.putInt("lpgametest", i);
					stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
				}
				grid.add(stack);
			}
			CraftingInput input = CraftingInput.of(3, 3, grid);
			RecipeHolder<CraftingRecipe> holder = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
					.orElseThrow(() -> new net.minecraft.gametest.framework.GameTestAssertException("no recipe for " + count + " remote orderers"));
			ItemStack result = holder.value().assemble(input, level.registryAccess());
			helper.assertTrue(result.is(LPItems.remoteOrderer.get()), count + " orderers -> " + result + " via " + holder.id());
			helper.assertTrue(result.getCount() == count, count + " orderers -> count " + result.getCount() + " via " + holder.id());
			helper.assertTrue(!result.has(DataComponents.CUSTOM_DATA), "reset result still has custom data");
		}
		helper.succeed();
	}

	/** Regression: transit items in the update tag were loaded client-side as server items (ClassCastException). */
	public static void updateTagCarriesNoTransitState(GameTestHelper helper) {
		LogisticsTileGenericPipe tile = placeBasicPipe(helper);
		var registries = helper.getLevel().registryAccess();
		CompoundTag saved = tile.saveWithoutMetadata(registries);
		helper.assertTrue(saved.contains("travelingEntities"), "save no longer writes travelingEntities; test is stale");
		CompoundTag update = tile.getUpdateTag(registries);
		helper.assertTrue(!update.contains("travelingEntities"), "update tag carries travelingEntities");
		helper.assertTrue(!update.contains("buffercontents"), "update tag carries buffercontents");
		helper.succeed();
	}

	public static void powerProviderKeepsEnergyOnReload(GameTestHelper helper) {
		BlockPos first = new BlockPos(1, 2, 1);
		BlockPos second = new BlockPos(3, 2, 1);
		helper.setBlock(first, LPBlocks.powerProviderRF.get());
		helper.setBlock(second, LPBlocks.powerProviderRF.get());
		var registries = helper.getLevel().registryAccess();
		if (!(helper.getBlockEntity(first) instanceof logisticspipes.blocks.powertile.LogisticsRFPowerProviderTileEntity source)
				|| !(helper.getBlockEntity(second) instanceof logisticspipes.blocks.powertile.LogisticsRFPowerProviderTileEntity target)) {
			throw new net.minecraft.gametest.framework.GameTestAssertException("no power provider block entity");
		}
		source.addEnergy(5000);
		CompoundTag saved = source.saveWithoutMetadata(registries);
		helper.assertTrue(saved.getDouble("internalStorageDouble") == 5000, "saved power " + saved.getDouble("internalStorageDouble"));
		target.loadWithComponents(saved, registries);
		double reloaded = target.saveWithoutMetadata(registries).getDouble("internalStorageDouble");
		helper.assertTrue(reloaded == 5000, "power after reload " + reloaded);
		helper.succeed();
	}

	public static void upgradeSaveLeavesNeighboursAlone(GameTestHelper helper) {
		LogisticsTileGenericPipe tile = placeBasicPipe(helper);
		BlockPos wire = PIPE.east();
		BlockPos support = wire.below();
		helper.setBlock(support, Blocks.STONE);
		helper.setBlock(wire, Blocks.REDSTONE_WIRE);
		((logisticspipes.pipes.basic.CoreRoutedPipe) tile.pipe).getOriginalUpgradeManager().getInv()
				.setItem(0, new ItemStack(logisticspipes.LPRegistries.UPGRADE_DISCONNECTION.get()));
		helper.runAfterDelay(20, () -> {
			helper.getLevel().setBlock(helper.absolutePos(support), Blocks.AIR.defaultBlockState(), 18);
			helper.assertBlockPresent(Blocks.REDSTONE_WIRE, wire);
			tile.saveWithoutMetadata(helper.getLevel().registryAccess());
			helper.assertBlockPresent(Blocks.REDSTONE_WIRE, wire);
			helper.succeed();
		});
	}

	/** Phase 5 item: a creative power source fills an adjacent RF power provider. */
	public static void creativeSourceFillsRFProvider(GameTestHelper helper) {
		BlockPos provider = new BlockPos(1, 2, 2);
		helper.setBlock(provider, LPBlocks.powerProviderRF.get());
		helper.setBlock(new BlockPos(2, 2, 2), logisticspipes.LPRegistries.CREATIVE_POWER_SOURCE.get());
		helper.succeedWhen(() -> {
			if (!(helper.getBlockEntity(provider) instanceof logisticspipes.blocks.powertile.LogisticsPowerProviderTileEntity tile)) {
				throw new net.minecraft.gametest.framework.GameTestAssertException("no power provider block entity");
			}
			helper.assertTrue(tile.getPowerLevel() > 0, "provider power level " + tile.getPowerLevel());
		});
	}

	/** Regression (1.20.1): the power junction exposed no energy capability, so nothing could charge it. */
	public static void creativeSourceFillsPowerJunction(GameTestHelper helper) {
		BlockPos junction = new BlockPos(1, 2, 2);
		helper.setBlock(junction, LPBlocks.powerJunction.get());
		helper.setBlock(new BlockPos(2, 2, 2), logisticspipes.LPRegistries.CREATIVE_POWER_SOURCE.get());
		helper.succeedWhen(() -> {
			if (!(helper.getBlockEntity(junction) instanceof logisticspipes.blocks.powertile.LogisticsPowerJunctionTileEntity tile)) {
				throw new net.minecraft.gametest.framework.GameTestAssertException("no power junction block entity");
			}
			helper.assertTrue(tile.getPowerLevel() > 0, "junction power level " + tile.getPowerLevel());
		});
	}

	public static void pipeDrawsPowerFromJunction(GameTestHelper helper) {
		CoreRoutedPipe pipe = (CoreRoutedPipe) placeBasicPipe(helper).pipe;
		BlockPos junction = PIPE.west();
		helper.setBlock(junction, LPBlocks.powerJunction.get());
		helper.setBlock(junction.west(), logisticspipes.LPRegistries.CREATIVE_POWER_SOURCE.get());
		helper.succeedWhen(() -> {
			int level = helper.getBlockEntity(junction) instanceof logisticspipes.blocks.powertile.LogisticsPowerJunctionTileEntity tile ? tile.getPowerLevel() : -1;
			helper.assertTrue(pipe.canUseEnergy(1), "pipe cannot use energy, junction level " + level + ", providers " + pipe.getRoutedPowerProviders());
		});
	}

	public static void powerReachesPipeThroughTransport(GameTestHelper helper) {
		placeBasicPipe(helper);
		BlockPos transport = PIPE.east();
		BlockPos far = transport.east();
		placePipeAt(helper, transport, logisticspipes.LPRegistries.PIPE_UNROUTED.get());
		CoreRoutedPipe farPipe = (CoreRoutedPipe) placePipeAt(helper, far, LPItems.pipeBasic.get()).pipe;
		BlockPos junction = PIPE.west();
		helper.setBlock(junction, LPBlocks.powerJunction.get());
		helper.setBlock(junction.west(), logisticspipes.LPRegistries.CREATIVE_POWER_SOURCE.get());
		helper.succeedWhen(() -> helper.assertTrue(farPipe.canUseEnergy(1), "far pipe cannot use energy, providers " + farPipe.getRoutedPowerProviders()));
	}

	/** A pipe ignores a turtle until the turtle calls setTurtleConnect(true); removing the turtle clears the flag. */
	public static void turtleConnectsOnRequest(GameTestHelper helper) {
		if (!logisticspipes.platform.ModPlatform.INSTANCE.isModLoaded(LPConstants.computerCraftModID)) {
			helper.succeed();
			return;
		}
		LogisticsTileGenericPipe tile = placeBasicPipe(helper);
		BlockPos turtle = PIPE.east();
		helper.setBlock(turtle, net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LPConstants.computerCraftModID, "turtle_normal")));
		int east = net.minecraft.core.Direction.EAST.ordinal();
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(SimpleServiceLocator.ccProxy.isTurtle(helper.getBlockEntity(turtle)), "turtle not recognised");
			helper.assertFalse(tile.pipeConnectionsBuffer[east], "pipe connected to the turtle before setTurtleConnect");
			helper.assertTrue(Turtles.call(tile, "setTurtleConnect", true) == null, "setTurtleConnect failed");
		});
		helper.runAfterDelay(10, () -> {
			helper.assertTrue(tile.turtleConnect[east], "turtleConnect flag not set");
			helper.assertTrue(tile.pipeConnectionsBuffer[east], "pipe did not connect to the turtle");
			helper.assertTrue(Boolean.TRUE.equals(Turtles.call(tile, "getTurtleConnect")), "getTurtleConnect not true");
			helper.setBlock(turtle, Blocks.AIR);
		});
		helper.runAfterDelay(15, () -> {
			helper.assertFalse(tile.turtleConnect[east], "turtleConnect kept after the turtle left");
			helper.succeed();
		});
	}

	// loaded only when CC: Tweaked is present; a stub computer stands in for the turtle's Lua side
	private static final class Turtles {
		static Object call(LogisticsTileGenericPipe tile, String method, Object... args) {
			var peripheral = (dan200.computercraft.api.peripheral.IDynamicPeripheral) logisticspipes.proxy.cc.CCProxy.createPeripheral(tile, net.minecraft.core.Direction.EAST);
			var computer = new dan200.computercraft.api.peripheral.IComputerAccess() {
				public String mount(String desiredLocation, dan200.computercraft.api.filesystem.Mount mount, String driveName) { return null; }
				public String mountWritable(String desiredLocation, dan200.computercraft.api.filesystem.WritableMount mount, String driveName) { return null; }
				public void unmount(String location) {}
				public int getID() { return 1; }
				public void queueEvent(String event, Object... arguments) {}
				public String getAttachmentName() { return "east"; }
				public java.util.Map<String, dan200.computercraft.api.peripheral.IPeripheral> getAvailablePeripherals() { return java.util.Map.of(); }
				public dan200.computercraft.api.peripheral.IPeripheral getAvailablePeripheral(String name) { return null; }
				public dan200.computercraft.api.peripheral.WorkMonitor getMainThreadMonitor() { return null; }
			};
			int id = java.util.Arrays.asList(peripheral.getMethodNames()).indexOf(method);
			// computers attach and call from their own thread, where the level returns no block entities
			try {
				return java.util.concurrent.CompletableFuture.supplyAsync(() -> {
					peripheral.attach(computer);
					try {
						Object[] result = peripheral.callMethod(computer, task -> 0, id, new dan200.computercraft.api.lua.ObjectArguments(args)).getResult();
						return result == null || result.length == 0 ? null : result[0];
					} catch (dan200.computercraft.api.lua.LuaException e) {
						throw new IllegalStateException(e.getMessage());
					} finally {
						peripheral.detach(computer);
					}
				}).get(1, java.util.concurrent.TimeUnit.SECONDS);
			} catch (Exception e) {
				throw new net.minecraft.gametest.framework.GameTestAssertException(method + ": " + e);
			}
		}
	}

	public static void storageDrawersHandlerMovesItems(GameTestHelper helper) {
		if (!logisticspipes.platform.ModPlatform.INSTANCE.isModLoaded(LPConstants.storagedrawersModID)) {
			helper.succeed();
			return;
		}
		BlockPos pos = new BlockPos(1, 2, 1);
		helper.setBlock(pos, net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LPConstants.storagedrawersModID, "oak_full_drawers_2")).defaultBlockState());
		logisticspipes.interfaces.IInventoryUtil util = hidingInventoryUtil(helper, pos, network.rs485.logisticspipes.inventory.ProviderMode.DEFAULT);
		helper.assertTrue(util instanceof network.rs485.logisticspipes.proxy.StorageDrawersInventoryHandler, "handler " + util);
		ItemStack cobble = new ItemStack(Items.COBBLESTONE, 10);
		ItemIdentifier ident = ItemIdentifier.get(cobble);
		logisticspipes.utils.transactor.ITransactor transactor = (logisticspipes.utils.transactor.ITransactor) util;
		helper.assertTrue(util.getItemsAndCount().isEmpty(), "empty drawer reports " + util.getItemsAndCount());
		helper.assertTrue(transactor.add(cobble, null, false).getCount() == 10, "simulated add");
		helper.assertTrue(util.itemCount(ident) == 0, "simulated add stored items");
		helper.assertTrue(transactor.add(cobble, null, true).getCount() == 10, "add");
		helper.assertTrue(util.itemCount(ident) == 10, "count after add " + util.itemCount(ident));
		helper.assertTrue(util.getItems().contains(ident), "getItems " + util.getItems());
		helper.assertTrue(util.getContainerSize() == 2, "size " + util.getContainerSize());
		ItemStack slot0 = util.getItem(0);
		helper.assertTrue(slot0.is(Items.COBBLESTONE) && slot0.getCount() == 10, "slot 0 " + slot0);
		ItemStack fromSlot = util.removeItem(0, 3);
		helper.assertTrue(fromSlot.is(Items.COBBLESTONE) && fromSlot.getCount() == 3, "removeItem " + fromSlot);
		ItemStack taken = util.getMultipleItems(ident, 4);
		helper.assertTrue(taken.is(Items.COBBLESTONE) && taken.getCount() == 4, "extracted " + taken);
		helper.assertTrue(util.itemCount(ident) == 3, "count after extract " + util.itemCount(ident));
		logisticspipes.interfaces.IInventoryUtil hiding = hidingInventoryUtil(helper, pos, network.rs485.logisticspipes.inventory.ProviderMode.LEAVE_ONE_PER_TYPE);
		helper.assertTrue(hiding.itemCount(ident) == 2, "hide one per type count " + hiding.itemCount(ident));
		ItemStack hiddenTake = hiding.removeItem(0, 64);
		helper.assertTrue(hiddenTake.getCount() == 2 && util.itemCount(ident) == 1, "hide one removeItem " + hiddenTake);
		// drawers already holding the item fill before empty ones
		util.removeItem(0, 64);
		transactor.add(new ItemStack(Items.DIRT, 2), null, true);
		transactor.add(new ItemStack(Items.COBBLESTONE, 5), null, true);
		util.removeItem(0, 64);
		transactor.add(new ItemStack(Items.COBBLESTONE, 5), null, true);
		helper.assertTrue(util.getItem(0).isEmpty() && util.getItem(1).getCount() == 10, "fill order " + util.getItem(0) + " " + util.getItem(1));
		helper.succeed();
	}

	private static logisticspipes.interfaces.IInventoryUtil hidingInventoryUtil(GameTestHelper helper, BlockPos pos, network.rs485.logisticspipes.inventory.ProviderMode mode) {
		logisticspipes.interfaces.IInventoryUtil util = SimpleServiceLocator.inventoryUtilFactory.getHidingInventoryUtil(
				helper.getLevel().getBlockEntity(helper.absolutePos(pos)), net.minecraft.core.Direction.WEST, mode);
		helper.assertTrue(util != null, "no inventory util");
		return util;
	}

	private static LogisticsTileGenericPipe placePipeAt(GameTestHelper helper, BlockPos pos, Item item) {
		BlockPos abs = helper.absolutePos(pos);
		CoreUnroutedPipe pipe = LogisticsBlockGenericPipe.createPipe(item);
		helper.assertTrue(pipe != null && LogisticsBlockGenericPipe.placePipe(pipe, helper.getLevel(), abs, LPBlocks.pipe.get()), "placePipe failed for " + item);
		if (!(helper.getLevel().getBlockEntity(abs) instanceof LogisticsTileGenericPipe tile)) {
			throw new net.minecraft.gametest.framework.GameTestAssertException("no pipe block entity at " + abs);
		}
		return tile;
	}

	/** LP1 machine blocks: Material.IRON (metal map colour), hardness 6; any pickaxe drops them, a bare hand drops nothing. */
	public static void solidBlocksNeedPickaxe(GameTestHelper helper) {
		BlockPos pos = new BlockPos(1, 2, 2);
		BlockPos abs = helper.absolutePos(pos);
		ServerPlayer player = PlatformHelper.INSTANCE.createFakePlayer(helper.getLevel());
		player.setGameMode(GameType.SURVIVAL);
		for (String name : new String[] { "frame", "power_junction", "security_station", "crafting_table", "crafting_table_fuzzy",
				"statistics_table", "power_provider_rf", "power_provider_eu", "power_provider_mj", "program_compiler" }) {
			net.minecraft.world.level.block.Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
					net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LPConstants.LP_MOD_ID, name));
			BlockState state = block.defaultBlockState();
			helper.assertTrue(state.getDestroySpeed(helper.getLevel(), abs) == 6.0F, name + " hardness " + state.getDestroySpeed(helper.getLevel(), abs));
			helper.assertTrue(state.getMapColor(helper.getLevel(), abs) == net.minecraft.world.level.material.MapColor.METAL, name + " map colour not METAL");
			helper.assertTrue(state.requiresCorrectToolForDrops(), name + " drops without a tool");
			helper.assertTrue(new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(state), name + " not harvestable by a wooden pickaxe");
			for (boolean pickaxe : new boolean[] { true, false }) {
				helper.setBlock(pos, state);
				player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, pickaxe ? new ItemStack(Items.WOODEN_PICKAXE) : ItemStack.EMPTY);
				helper.assertTrue(player.gameMode.destroyBlock(abs), name + " destroyBlock refused");
				List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(abs).inflate(2));
				boolean dropped = drops.stream().anyMatch(e -> e.getItem().is(block.asItem()));
				drops.forEach(ItemEntity::discard);
				helper.assertTrue(dropped == pickaxe, name + (pickaxe ? " no drop with a pickaxe" : " dropped by hand"));
			}
		}
		helper.succeed();
	}

	/** Orderer + dye keeps the link and gets LP1's colour variant; reset keeps the colour. */
	public static void ordererDyeKeepsLinkAndColour(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ItemStack orderer = new ItemStack(LPItems.remoteOrderer.get());
		CompoundTag tag = new CompoundTag();
		tag.putInt("lpgametest", 7);
		orderer.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

		CraftingInput dyeInput = CraftingInput.of(2, 1, List.of(orderer, new ItemStack(Items.BLACK_DYE)));
		RecipeHolder<CraftingRecipe> dye = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, dyeInput, level)
				.orElseThrow(() -> new net.minecraft.gametest.framework.GameTestAssertException("no orderer dye recipe"));
		ItemStack black = dye.value().assemble(dyeInput, level.registryAccess());
		var model = black.get(DataComponents.CUSTOM_MODEL_DATA);
		helper.assertTrue(model != null && model.getFloat(0) == 1, "black dye -> " + model + " via " + dye.id());
		helper.assertTrue(black.has(DataComponents.CUSTOM_DATA), "dyed orderer lost its link");

		CraftingInput resetInput = CraftingInput.of(1, 1, List.of(black));
		RecipeHolder<CraftingRecipe> reset = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, resetInput, level)
				.orElseThrow(() -> new net.minecraft.gametest.framework.GameTestAssertException("no reset for a dyed orderer"));
		ItemStack clean = reset.value().assemble(resetInput, level.registryAccess());
		helper.assertTrue(!clean.has(DataComponents.CUSTOM_DATA), "reset kept the link");
		helper.assertTrue(java.util.Objects.equals(clean.get(DataComponents.CUSTOM_MODEL_DATA), model), "reset lost the colour: " + clean);

		ItemStack white = black.copy();
		white.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(List.of((float) 16), List.of(), List.of(), List.of()));
		CraftingInput mixed = CraftingInput.of(2, 1, List.of(black, white));
		helper.assertTrue(level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, mixed, level).isEmpty(), "mixed colours matched a recipe");
		helper.succeed();
	}

	/** Worklog item 5 (server half): recipe list comes from the level's recipe manager. */
	public static void recipeListFromLevel(GameTestHelper helper) {
		int size = CraftingUtil.getRecipeList(helper.getLevel()).size();
		helper.assertTrue(size > 0, "getRecipeList(level) is empty");
		for (var holder : helper.getLevel().recipeAccess().getRecipes()) {
			if (!holder.id().location().getNamespace().equals("logisticspipes") || !(holder.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped)) continue;
			boolean craftable = shaped.getIngredients().stream().flatMap(java.util.Optional::stream).allMatch(i -> i.items().findAny().isPresent());
			helper.assertTrue(craftable, holder.id().location() + " has an ingredient no item matches");
		}
		helper.succeed();
	}

	/** H3: the five chipped fluid pipes have a crafting recipe and a FLUID compiler program. */
	public static void fluidPipesCraftable(GameTestHelper helper) {
		fluidPipesCraftable(helper, true);
	}

	public static void fluidPipesCraftable(GameTestHelper helper, boolean networkCheck) {
		ServerLevel level = helper.getLevel();
		var programs = logisticspipes.blocks.LogisticsProgramCompilerTileEntity.programByCategory
				.get(logisticspipes.blocks.LogisticsProgramCompilerTileEntity.ProgrammCategories.FLUID);
		for (Item pipe : new Item[] { LPItems.pipeFluidRequest.get(), LPItems.pipeFluidProvider.get(), LPItems.pipeFluidSatellite.get(),
				LPItems.pipeFluidInsertion.get(), LPItems.pipeFluidExtractor.get() }) {
			CraftingRecipe recipe = craftingRecipes(level)
					.filter(r -> resultOf(r, level).is(pipe)).findFirst().orElse(null);
			helper.assertTrue(recipe != null, "no crafting recipe for " + pipe);
			// dedicated servers send recipes to the client (and JEI) through the serializer
			CraftingRecipe synced = networkCheck ? networkRoundTrip(recipe, level.registryAccess()) : recipe;
			helper.assertTrue(resultOf(synced, level).is(pipe)
					&& slots(synced).size() == slots(recipe).size(), "recipe for " + pipe + " changed over the network");
			helper.assertTrue(programs != null && programs.contains(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(pipe)),
					"no FLUID program for " + pipe);
		}
		helper.succeed();
	}

	@SuppressWarnings("unchecked")
	private static <T extends net.minecraft.world.item.crafting.Recipe<?>> T networkRoundTrip(T recipe, net.minecraft.core.RegistryAccess access) {
		var codec = ((net.minecraft.world.item.crafting.RecipeSerializer<T>) recipe.getSerializer()).streamCodec();
		var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), access);
		codec.encode(buf, recipe);
		return codec.decode(buf);
	}

	public static void diskStacksToOne(GameTestHelper helper) {
		int size = new ItemStack(LPItems.disk.get()).getMaxStackSize();
		helper.assertTrue(size == 1, "disk max stack size " + size);
		helper.succeed();
	}

	/** H2: the creative-tab sink compares against the item's first category tab. */
	public static void creativeTabNameFromRegistry(GameTestHelper helper) {
		String iron = ItemIdentifier.get(new ItemStack(Items.IRON_INGOT)).getCreativeTabName();
		String log = ItemIdentifier.get(new ItemStack(Items.OAK_LOG)).getCreativeTabName();
		helper.assertTrue("ingredients".equals(iron), "iron ingot tab '" + iron + "'");
		helper.assertTrue(log != null && !log.equals(iron), "oak log tab '" + log + "'");
		helper.succeed();
	}

	/** ItemIdentifier keeps every component (enchantments, names, potions), not just custom data. */
	public static void itemIdentifierKeepsComponents(GameTestHelper helper) {
		var registries = helper.getLevel().registryAccess();
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		sword.enchant(registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 3);
		sword.set(DataComponents.CUSTOM_NAME, Component.literal("lpgametest"));
		sword.setDamageValue(5);
		ItemStack potion = PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS);
		for (ItemStack stack : new ItemStack[] { sword, potion }) {
			ItemIdentifier ident = ItemIdentifier.get(stack);
			helper.assertTrue(ident != ItemIdentifier.get(new ItemStack(stack.getItem())), stack + " identifies as the plain item");
			helper.assertTrue(ident == ItemIdentifier.get(stack.copy()), stack + " copy gets a different identifier");
			ItemStack rebuilt = ident.makeNormalStack(1);
			helper.assertTrue(ItemStack.isSameItemSameComponents(stack, rebuilt), "rebuilt " + rebuilt.getComponentsPatch() + " != " + stack.getComponentsPatch());
			byte[] data = LPDataIOWrapper.collectData(out -> {
				out.writeItemIdentifier(ident);
				out.writeItemStack(stack);
			});
			LPDataIOWrapper.provideData(data, in -> {
				helper.assertTrue(in.readItemIdentifier() == ident, stack + " identifier changed over the network");
				ItemStack read = in.readItemStack();
				helper.assertTrue(ItemStack.isSameItemSameComponents(stack, read), "network stack " + read.getComponentsPatch() + " != " + stack.getComponentsPatch());
			});
		}
		helper.succeed();
	}

	/** Channels live in one store for every dimension, as in LP1's global map storage. */
	public static void channelsSharedAcrossDimensions(GameTestHelper helper) {
		ServerLevel nether = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
		helper.assertTrue(nether != null, "no nether level");
		ChannelInformation channel = new ChannelManager(nether).createNewChannel("lpgametest",
				PlayerIdentifier.get("lpgametest", java.util.UUID.randomUUID()), ChannelInformation.AccessRights.PUBLIC, null);
		ChannelManager overworld = new ChannelManager(helper.getLevel());
		boolean found = overworld.getChannels().stream().anyMatch(c -> c.getChannelIdentifier().equals(channel.getChannelIdentifier()));
		overworld.removeChannel(channel.getChannelIdentifier());
		helper.assertTrue(found, "channel made in the nether is missing from the overworld manager");
		helper.succeed();
	}

	public static List<String> remoteOrdererStation() {
		return List.of(
				"fill ~-1 ~-1 ~-1 ~3 ~2 ~4 stone hollow",
				"setblock ~ ~ ~ chest{Items:[{Slot:0b,id:\"minecraft:iron_ingot\",count:16}]}",
				"setblock ~ ~ ~1 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"provider\"}}",
				"setblock ~ ~ ~2 logisticspipes:power_junction",
				"setblock ~ ~ ~3 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~1 " + TRANSPORT,
				"setblock ~2 ~ ~1 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_remote_orderer\"}");
	}

	public static String runCommands(ServerLevel level, BlockPos at, List<String> commands) {
		CommandSourceStack source = level.getServer().createCommandSourceStack().withLevel(level).withPermission(4).withSuppressedOutput()
				.withPosition(Vec3.atLowerCornerOf(at));
		for (String command : commands) {
			try {
				if (level.getServer().getCommands().getDispatcher().execute(command, source) <= 0) return command;
			} catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
				return command + ": " + e.getMessage();
			}
		}
		return null;
	}

	public static void forceStation(ServerLevel level, BlockPos base, boolean forced) {
		net.minecraft.world.level.ChunkPos.rangeClosed(new net.minecraft.world.level.ChunkPos(base.offset(-1, 0, -1)), new net.minecraft.world.level.ChunkPos(base.offset(3, 0, 4))).forEach(chunk -> {
			level.setChunkForced(chunk.x, chunk.z, forced);
			if (forced) level.getChunk(chunk.x, chunk.z);
		});
	}

	public static void clearStation(ServerLevel level, BlockPos base) {
		runCommands(level, base, List.of("fill ~-1 ~-1 ~-1 ~3 ~2 ~4 air"));
	}

	public static int countAt(ServerLevel level, BlockPos pos, Item item) {
		if (!(level.getBlockEntity(pos) instanceof net.minecraft.world.Container container)) return -1;
		int count = 0;
		for (int i = 0; i < container.getContainerSize(); i++) {
			if (container.getItem(i).is(item)) count += container.getItem(i).getCount();
		}
		return count;
	}

	private static boolean stationRouted(ServerLevel level, BlockPos base) {
		return level.getBlockEntity(base.offset(2, 0, 1)) instanceof LogisticsTileGenericPipe orderer && orderer.pipe instanceof CoreRoutedPipe from
				&& level.getBlockEntity(base.offset(0, 0, 1)) instanceof LogisticsTileGenericPipe provider && provider.pipe instanceof CoreRoutedPipe to
				&& routes(from, to) && from.canUseEnergy(5);
	}

	private static int lateStarts = 0;

	/** A pipe whose chunk starts ticking late must be found by its neighbour without waiting for the 600 tick refresh. */
	public static void lateStartingPipeIsNoticed(GameTestHelper helper) {
		ServerLevel nether = helper.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
		helper.assertTrue(nether != null, "no nether level");
		net.minecraft.world.level.ChunkPos forced = new net.minecraft.world.level.ChunkPos(1000 + 8 * lateStarts++, 1000);
		BlockPos running = new BlockPos(forced.getMinBlockX() + 31, 100, forced.getMinBlockZ() + 8);
		BlockPos late = running.east();
		nether.setChunkForced(forced.x, forced.z, true);
		CoreRoutedPipe[] pipes = new CoreRoutedPipe[2];
		helper.startSequence()
				.thenWaitUntil(() -> helper.assertTrue(nether.shouldTickBlocksAt(running), "first chunk not running yet"))
				.thenExecute(() -> {
					for (BlockPos pos : List.of(running, late, late.above())) nether.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
					pipes[0] = placeRouted(helper, nether, running);
					pipes[1] = placeRouted(helper, nether, late);
				})
				.thenIdle(20)
				.thenExecute(() -> {
					helper.assertTrue(!pipes[0].stillNeedReplace() && pipes[1].stillNeedReplace(), "second pipe already started, the test proves nothing");
					nether.setChunkForced(forced.x + 2, forced.z, true);
				})
				.thenWaitUntil(() -> helper.assertTrue(!pipes[1].stillNeedReplace(), "second pipe has not started"))
				.thenIdle(40)
				.thenExecute(() -> {
					boolean there = routes(pipes[0], pipes[1]), back = routes(pipes[1], pipes[0]);
					for (BlockPos pos : List.of(running, late)) nether.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
					nether.setChunkForced(forced.x, forced.z, false);
					nether.setChunkForced(forced.x + 2, forced.z, false);
					helper.assertTrue(there && back, "route to the late pipe " + there + ", back " + back);
				})
				.thenSucceed();
	}

	private static CoreRoutedPipe placeRouted(GameTestHelper helper, ServerLevel level, BlockPos pos) {
		CoreUnroutedPipe pipe = LogisticsBlockGenericPipe.createPipe(LPItems.pipeBasic.get());
		helper.assertTrue(pipe != null && LogisticsBlockGenericPipe.placePipe(pipe, level, pos, LPBlocks.pipe.get()), "placePipe failed at " + pos);
		return (CoreRoutedPipe) pipe;
	}

	public static void ordererRequestUsesPacketDimension(GameTestHelper helper) {
		ServerLevel overworld = helper.getLevel();
		ServerLevel nether = overworld.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
		helper.assertTrue(nether != null, "no nether level");
		BlockPos plot = helper.absolutePos(new BlockPos(1, 1, 1));
		BlockPos base = new BlockPos(plot.getX(), 100, plot.getZ());
		forceStation(nether, base, true);
		for (ServerLevel level : List.of(overworld, nether)) {
			String failed = runCommands(level, base, remoteOrdererStation());
			helper.assertTrue(failed == null, level.dimension().location() + ": " + failed);
		}
		helper.startSequence()
				.thenWaitUntil(() -> helper.assertTrue(stationRouted(nether, base) && stationRouted(overworld, base), "orderer has no route to the provider or no power yet"))
				.thenIdle(20)
				.thenExecute(() -> {
					logisticspipes.network.packets.orderer.RequestSubmitPacket packet = logisticspipes.network.PacketHandler.getPacket(logisticspipes.network.packets.orderer.RequestSubmitPacket.class);
					packet.setStack(ItemIdentifier.get(new ItemStack(Items.IRON_INGOT)).makeStack(4));
					packet.setBlockPos(base.offset(2, 0, 1));
					packet.setDimension(nether);
					packet.processPacket(PlatformHelper.INSTANCE.createFakePlayer(overworld));
				})
				.thenWaitUntil(() -> {
					int there = countAt(nether, base, Items.IRON_INGOT);
					int here = countAt(overworld, base, Items.IRON_INGOT);
					helper.assertTrue(there == 12 && here == 16, "iron left: nether " + there + " (expected 12), overworld " + here + " (expected 16)");
				})
				.thenExecute(() -> {
					clearStation(overworld, base);
					clearStation(nether, base);
					forceStation(nether, base, false);
				})
				.thenSucceed();
	}

	/** /logisticspipes runs from non-player sources (console, RCON); OP commands need level 4 there. */
	public static void commandsRunFromConsole(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		for (int permission : new int[] { 4, 2 }) {
			List<String> output = new ArrayList<>();
			CommandSource capture = new CommandSource() {
				@Override
				public void sendSystemMessage(Component component) { output.add(component.getString()); }

				@Override
				public boolean acceptsSuccess() { return true; }

				@Override
				public boolean acceptsFailure() { return true; }

				@Override
				public boolean shouldInformAdmins() { return false; }
			};
			CommandSourceStack source = new CommandSourceStack(capture, Vec3.ZERO, Vec2.ZERO, level, permission, "Server",
					Component.literal("Server"), level.getServer(), null);
			level.getServer().getCommands().performPrefixedCommand(source, "logisticspipes rt");
			helper.assertTrue(output.stream().anyMatch(line -> line.startsWith("RoutingTableUpdateThread: Queued")),
					"level " + permission + " rt output " + output);
			output.clear();
			level.getServer().getCommands().performPrefixedCommand(source, "logisticspipes help");
			helper.assertTrue(output.stream().anyMatch(line -> line.contains("version")), "level " + permission + " help output " + output);
			boolean op = logisticspipes.commands.LogisticsPipesCommand.isOP(source);
			helper.assertTrue(op == (permission == 4), "isOP at level " + permission + " = " + op);
		}
		helper.succeed();
	}

	/** Every single-block pipe survives a chunk unload and cold reload: same type, router id, upgrades and NBT. */
	public static void everyPipeSurvivesColdLoad(GameTestHelper helper) {
		coldLoadAll(helper, false);
	}

	/** Same with the router dropped first, as after a server restart: the router UUID must come back from NBT. */
	public static void everyPipeSurvivesRestart(GameTestHelper helper) {
		coldLoadAll(helper, true);
	}

	private static void coldLoadAll(GameTestHelper helper, boolean restart) {
		List<Item> pipes = new ArrayList<>();
		List<String> skipped = new ArrayList<>();
		for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
			if (!(item instanceof logisticspipes.items.ItemLogisticsPipe)) continue;
			CoreUnroutedPipe probe = LogisticsBlockGenericPipe.createPipe(item);
			if (probe instanceof logisticspipes.pipes.basic.CoreMultiBlockPipe) skipped.add(String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item)));
			else pipes.add(item);
		}
		helper.assertTrue(pipes.size() >= 28, "only " + pipes.size() + " single-block pipes found");
		List<String> failures = new ArrayList<>();
		coldLoadStep(helper, pipes, 0, failures, skipped, restart);
	}

	private static void coldLoadStep(GameTestHelper helper, List<Item> pipes, int index, List<String> failures, List<String> skipped, boolean restart) {
		if (index >= pipes.size()) {
			org.apache.logging.log4j.LogManager.getLogger("LPGameTests").info("cold load (restart={}): {} pipes checked, multi-block skipped {}", restart, pipes.size(), skipped);
			helper.assertTrue(failures.isEmpty(), String.join("; ", failures));
			helper.succeed();
			return;
		}
		Item item = pipes.get(index);
		String name = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item));
		ServerLevel level = helper.getLevel();
		BlockPos abs = helper.absolutePos(PIPE);
		Item speed = logisticspipes.items.ItemUpgrade.getAndCheckUpgrade(LPItems.upgrades.get(logisticspipes.pipes.upgrades.SpeedUpgrade.getName()));
		CoreUnroutedPipe created = LogisticsBlockGenericPipe.createPipe(item);
		if (created == null || !LogisticsBlockGenericPipe.placePipe(created, level, abs, LPBlocks.pipe.get())) {
			failures.add(name + ": place failed");
			coldLoadStep(helper, pipes, index + 1, failures, skipped, restart);
			return;
		}
		helper.runAfterDelay(3, () -> {
			if (!(level.getBlockEntity(abs) instanceof LogisticsTileGenericPipe tile) || tile.pipe == null) {
				failures.add(name + ": no tile after place");
				level.setBlock(abs, Blocks.AIR.defaultBlockState(), 3);
				coldLoadStep(helper, pipes, index + 1, failures, skipped, restart);
				return;
			}
			if (tile.pipe instanceof CoreRoutedPipe routed) routed.getOriginalUpgradeManager().inv.setItem(0, new ItemStack(speed));
			CompoundTag before = tile.saveWithFullMetadata(level.registryAccess());
			Class<?> type = tile.pipe.getClass();
			IRouter router = tile.pipe instanceof CoreRoutedPipe routed ? routed.getRouter() : null;
			BlockState state = level.getBlockState(abs);
			tile.onChunkUnloaded();
			level.removeBlockEntity(abs);
			if (restart && router != null) router.destroy();
			// chunk load path: load() with a null level, then setBlockEntity and onLoad on the next tick
			net.minecraft.world.level.block.entity.BlockEntity reloaded = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(abs, state, before, level.registryAccess());
			if (reloaded == null) {
				failures.add(name + ": loadStatic returned null");
				level.setBlock(abs, Blocks.AIR.defaultBlockState(), 3);
				coldLoadStep(helper, pipes, index + 1, failures, skipped, restart);
				return;
			}
			level.setBlockEntity(reloaded);
			helper.runAfterDelay(3, () -> {
				if (!(level.getBlockEntity(abs) instanceof LogisticsTileGenericPipe fresh) || fresh.pipe == null) {
					failures.add(name + ": no pipe after reload");
				} else {
					if (fresh.pipe.getClass() != type) failures.add(name + ": type " + fresh.pipe.getClass().getSimpleName());
					if (!fresh.isInitialized()) failures.add(name + ": not initialized after reload");
					if (router != null) {
						CoreRoutedPipe routed = (CoreRoutedPipe) fresh.pipe;
						if (!routed.getRouter().getId().equals(router.getId())) failures.add(name + ": router uuid " + router.getId() + " -> " + routed.getRouter().getId());
						if (!restart && routed.getRouter() != router) failures.add(name + ": router replaced on chunk reload");
						if (!routed.getOriginalUpgradeManager().inv.getItem(0).is(speed)) failures.add(name + ": upgrade lost");
					}
					CompoundTag after = fresh.saveWithFullMetadata(level.registryAccess());
					if (!after.equals(before)) failures.add(name + ": NBT changed " + tagDiff(before, after));
				}
				level.setBlock(abs, Blocks.AIR.defaultBlockState(), 3);
				coldLoadStep(helper, pipes, index + 1, failures, skipped, restart);
			});
		});
	}

	/** Every high-speed tube, placed like a player would, comes back from a chunk reload with the same NBT in all its blocks. */
	public static void everyTubeSurvivesColdLoad(GameTestHelper helper) {
		List<Item> tubes = new ArrayList<>();
		for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
			if (item instanceof logisticspipes.items.ItemLogisticsPipe && LogisticsBlockGenericPipe.createPipe(item) instanceof logisticspipes.pipes.basic.CoreMultiBlockPipe) tubes.add(item);
		}
		helper.assertTrue(tubes.size() == 5, "expected 5 tubes, found " + tubes.size());
		tubeStep(helper, tubes, 0, new ArrayList<>());
	}

	private static void tubeStep(GameTestHelper helper, List<Item> tubes, int index, List<String> failures) {
		if (index >= tubes.size()) {
			helper.assertTrue(failures.isEmpty(), String.join("; ", failures));
			helper.succeed();
			return;
		}
		Item item = tubes.get(index);
		String name = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item));
		ServerLevel level = helper.getLevel();
		// above the plot: tubes span up to 7 blocks and the empty template is 5x5x5
		BlockPos floor = helper.absolutePos(new BlockPos(2, 20, 2));
		BlockPos min = floor.offset(-8, 1, -8), max = floor.offset(8, 4, 8);
		level.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
		ServerPlayer player = PlatformHelper.INSTANCE.createFakePlayer(level);
		player.moveTo(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 3.5, 180f, 30f);
		ItemStack stack = new ItemStack(item);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
		stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND,
				new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), net.minecraft.core.Direction.UP, floor, false)));
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		helper.runAfterDelay(3, () -> {
			java.util.Map<BlockPos, CompoundTag> before = new java.util.HashMap<>();
			Class<?> type = null;
			BlockPos mainPos = null;
			for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
				net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
				if (be instanceof LogisticsTileGenericPipe tile && tile.pipe instanceof logisticspipes.pipes.basic.CoreMultiBlockPipe) {
					type = tile.pipe.getClass();
					mainPos = pos.immutable();
				}
				if (be instanceof LogisticsTileGenericPipe || be instanceof logisticspipes.pipes.basic.LogisticsTileGenericSubMultiBlock) before.put(pos.immutable(), be.saveWithFullMetadata(level.registryAccess()));
			}
			if (mainPos == null) {
				failures.add(name + ": not placed (" + before.size() + " block entities)");
				clearTubeArea(level, min, max, floor);
				tubeStep(helper, tubes, index + 1, failures);
				return;
			}
			// unload everything first, then reload: neighbours must not see a half-loaded tube
			for (BlockPos pos : before.keySet()) {
				net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
				if (be instanceof LogisticsTileGenericPipe pipeTile) pipeTile.onChunkUnloaded();
				level.removeBlockEntity(pos);
			}
			for (var e : before.entrySet()) {
				net.minecraft.world.level.block.entity.BlockEntity reloaded = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(e.getKey(), level.getBlockState(e.getKey()), e.getValue(), level.registryAccess());
				if (reloaded == null) failures.add(name + ": loadStatic null at " + e.getKey());
				else level.setBlockEntity(reloaded);
			}
			Class<?> expected = type;
			BlockPos main = mainPos;
			helper.runAfterDelay(3, () -> {
				if (!(level.getBlockEntity(main) instanceof LogisticsTileGenericPipe fresh) || fresh.pipe == null || fresh.pipe.getClass() != expected) {
					failures.add(name + ": main pipe lost after reload");
				} else if (!fresh.isInitialized()) {
					failures.add(name + ": not initialized after reload");
				}
				for (var e : before.entrySet()) {
					net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(e.getKey());
					CompoundTag after = be == null ? null : be.saveWithFullMetadata(level.registryAccess());
					if (after == null) failures.add(name + ": block entity gone at " + e.getKey());
					else if (!after.equals(e.getValue())) failures.add(name + ": NBT changed at " + e.getKey() + " " + tagDiff(e.getValue(), after));
				}
				clearTubeArea(level, min, max, floor);
				tubeStep(helper, tubes, index + 1, failures);
			});
		});
	}

	private static void clearTubeArea(ServerLevel level, BlockPos min, BlockPos max, BlockPos floor) {
		for (BlockPos pos : BlockPos.betweenClosed(min, max)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
		level.setBlock(floor, Blocks.AIR.defaultBlockState(), 3);
	}

	public static void tubeSubBlockBreakDropsTube(GameTestHelper helper) {
		List<Item> tubes = new ArrayList<>();
		for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
			if (item instanceof logisticspipes.items.ItemLogisticsPipe && LogisticsBlockGenericPipe.createPipe(item) instanceof logisticspipes.pipes.basic.CoreMultiBlockPipe tube && !tube.getSubBlocks().isEmpty()) tubes.add(item);
		}
		helper.assertTrue(tubes.size() == 4, "expected 4 tubes with sub blocks, found " + tubes.size());
		subBlockBreakStep(helper, tubes, 0, new ArrayList<>());
	}

	private static void subBlockBreakStep(GameTestHelper helper, List<Item> tubes, int index, List<String> failures) {
		if (index >= tubes.size() * 2) {
			helper.assertTrue(failures.isEmpty(), String.join("; ", failures));
			helper.succeed();
			return;
		}
		Item item = tubes.get(index / 2);
		GameType mode = index % 2 == 0 ? GameType.SURVIVAL : GameType.CREATIVE;
		int expected = mode == GameType.SURVIVAL ? 1 : 0;
		String name = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item) + " " + mode.getName();
		ServerLevel level = helper.getLevel();
		BlockPos floor = helper.absolutePos(new BlockPos(2, 30, 2));
		BlockPos min = floor.offset(-8, 1, -8), max = floor.offset(8, 4, 8);
		clearTubeArea(level, min, max, floor);
		level.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
		boolean used = placeWithPlayer(level, floor, item);
		helper.runAfterDelay(3, () -> {
			BlockPos sub = null;
			for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
				if (level.getBlockEntity(pos) instanceof logisticspipes.pipes.basic.LogisticsTileGenericSubMultiBlock) sub = pos.immutable();
			}
			AABB area = new AABB(min).minmax(new AABB(max)).inflate(2);
			if (sub == null) {
				failures.add(name + ": not placed (useOn " + used + ")");
			} else {
				ServerPlayer player = PlatformHelper.INSTANCE.createFakePlayer(level);
				player.setGameMode(mode);
				if (!player.gameMode.destroyBlock(sub)) failures.add(name + ": destroyBlock refused");
				List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, area);
				int dropped = drops.stream().filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
				if (dropped != expected) failures.add(name + ": dropped " + dropped + ", expected " + expected + " " + drops.stream().map(ItemEntity::getItem).toList());
				for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
					net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(pos);
					if (be instanceof LogisticsTileGenericPipe || be instanceof logisticspipes.pipes.basic.LogisticsTileGenericSubMultiBlock) {
						failures.add(name + ": block entity left at " + pos);
						break;
					}
				}
			}
			level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
			clearTubeArea(level, min, max, floor);
			subBlockBreakStep(helper, tubes, index + 1, failures);
		});
	}

	/** LP1 mayPlace: a pipe is not placed into a mob, and is placed once the space is clear. */
	public static void pipePlacementRespectsMobs(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos floor = helper.absolutePos(new BlockPos(2, 1, 2));
		BlockPos target = floor.above();
		level.setBlock(floor, Blocks.STONE.defaultBlockState(), 3);
		net.minecraft.world.entity.Entity pig = helper.spawn(net.minecraft.world.entity.EntityType.PIG, new BlockPos(2, 2, 2));
		boolean blocked = !placeWithPlayer(level, floor) && !(level.getBlockEntity(target) instanceof LogisticsTileGenericPipe);
		pig.discard();
		boolean placed = placeWithPlayer(level, floor) && level.getBlockEntity(target) instanceof LogisticsTileGenericPipe;
		helper.assertTrue(blocked && placed, "refused with pig=" + blocked + " placed when clear=" + placed);
		helper.succeed();
	}

	private static boolean placeWithPlayer(ServerLevel level, BlockPos floor) {
		return placeWithPlayer(level, floor, LPItems.pipeBasic.get());
	}

	private static boolean placeWithPlayer(ServerLevel level, BlockPos floor, Item item) {
		ServerPlayer player = PlatformHelper.INSTANCE.createFakePlayer(level);
		player.moveTo(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 3.5, 180f, 30f);
		ItemStack stack = new ItemStack(item);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
		var result = stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND,
				new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), net.minecraft.core.Direction.UP, floor, false)));
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		return result.consumesAction();
	}

	public static final BlockPos STORAGE = new BlockPos(0, 1, 1);
	public static final BlockPos LEFTOVERS = new BlockPos(2, 1, 1);
	public static final BlockPos OUTBOX = new BlockPos(10, 1, 1);

	private static final String TRANSPORT = "logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_transport_basic\"}";

	private static List<String> storageHead(String storage) {
		return List.of(
				"setblock ~ ~ ~2 chest{Items:[" + storage + "]}",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"provider\"}}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~2 chest",
				"setblock ~2 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_basic\",defaultdestination:1b}",
				"setblock ~3 ~ ~3 " + TRANSPORT);
	}

	public static List<String> furnaceTwoRecipes() {
		List<String> commands = new ArrayList<>(storageHead("{Slot:0b,id:\"minecraft:raw_iron\",count:2},{Slot:1b,id:\"minecraft:raw_gold\",count:2}"));
		commands.addAll(List.of(
				"setblock ~4 ~1 ~3 furnace{Items:[{Slot:1b,id:\"minecraft:coal\",count:8}]}",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk2\",upgradeManager:{UpgradeInventory_items:[{index:0,id:\"logisticspipes:upgrade_sneaky\",count:1,components:{\"minecraft:custom_data\":{\"LPSNEAKY-SIDE\":\"LPSNEAKY-UP\"}}}]},\"modules.listSize\":2,"
						+ "\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"crafter\",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:\"minecraft:raw_iron\",count:1},{index:9,id:\"minecraft:iron_ingot\",count:1}]},"
						+ "\"modules.listItem.1\":{\"slotted_module.slot\":1,\"slotted_module.name\":\"crafter\",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:\"minecraft:raw_gold\",count:1},{index:9,id:\"minecraft:gold_ingot\",count:1}]}}",
				"setblock ~5 ~ ~3 " + TRANSPORT,
				"setblock ~6 ~ ~2 chest",
				"setblock ~6 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:iron_ingot\",count:1},{index:1,id:\"minecraft:gold_ingot\",count:1}]}"));
		return commands;
	}

	public static List<String> craftingChain(String storage) {
		List<String> commands = new ArrayList<>(storageHead(storage));
		commands.addAll(List.of(
				"setblock ~4 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:0,id:\"minecraft:oak_log\",count:1}]}",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_crafting\",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:\"minecraft:oak_log\",count:1},{index:9,id:\"minecraft:oak_planks\",count:4}]}",
				"setblock ~5 ~ ~3 " + TRANSPORT,
				"setblock ~6 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:1,id:\"minecraft:oak_planks\",count:1},{index:4,id:\"minecraft:oak_planks\",count:1}]}",
				"setblock ~6 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_crafting\",dummyInvitemsCount:11,dummyInvitems:[{index:1,id:\"minecraft:oak_planks\",count:1},{index:4,id:\"minecraft:oak_planks\",count:1},{index:9,id:\"minecraft:stick\",count:4}]}",
				"setblock ~7 ~ ~3 " + TRANSPORT,
				"setblock ~8 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:1,id:\"minecraft:oak_planks\",count:1},{index:4,id:\"minecraft:oak_planks\",count:1},{index:7,id:\"minecraft:stick\",count:1}]}",
				"setblock ~8 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_crafting\",dummyInvitemsCount:11,dummyInvitems:[{index:1,id:\"minecraft:oak_planks\",count:1},{index:4,id:\"minecraft:oak_planks\",count:1},{index:7,id:\"minecraft:stick\",count:1},{index:9,id:\"minecraft:wooden_sword\",count:1}]}",
				"setblock ~9 ~ ~3 " + TRANSPORT,
				"setblock ~10 ~ ~2 chest",
				"setblock ~10 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:wooden_sword\",count:1}]}"));
		return commands;
	}

	public static final String SATELLITE_ID = "6c7a3f1e-2b4d-4e8a-9c1f-5d3b7a9e0f21";

	public static List<String> satelliteCrafting(String satellite) {
		List<String> commands = new ArrayList<>(storageHead("{Slot:0b,id:\"minecraft:oak_planks\",count:2},{Slot:1b,id:\"minecraft:stick\",count:1}"));
		commands.addAll(List.of(
				"setblock ~4 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:1,id:\"minecraft:oak_planks\",count:1},{index:4,id:\"minecraft:oak_planks\",count:1},{index:7,id:\"minecraft:stick\",count:1}]}",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_crafting\",satelliteUUID:\"" + satellite + "\",dummyInvitemsCount:11,dummyInvitems:[{index:1,id:\"minecraft:oak_planks\",count:1},{index:4,id:\"minecraft:oak_planks\",count:1},{index:7,id:\"minecraft:stick\",count:1},{index:9,id:\"minecraft:wooden_sword\",count:1}]}",
				"setblock ~5 ~ ~2 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_satellite\",routerId:\"" + SATELLITE_ID + "\",satellitePipeName:\"1\"}",
				"setblock ~5 ~ ~3 " + TRANSPORT,
				"setblock ~6 ~ ~3 " + TRANSPORT,
				"setblock ~7 ~ ~3 " + TRANSPORT,
				"setblock ~8 ~ ~2 chest",
				"setblock ~8 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:wooden_sword\",count:1}]}"));
		return commands;
	}

	public static List<String> craftingCleanup(String upgrades) {
		List<String> commands = new ArrayList<>(storageHead(""));
		commands.addAll(List.of(
				"setblock ~4 ~ ~2 chest{Items:[{Slot:0b,id:\"minecraft:cobblestone\",count:5},{Slot:1b,id:\"minecraft:gravel\",count:2}]}",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_crafting\",upgradeManager:{UpgradeInventory_items:[" + upgrades + "]},dummyInvitemsCount:11,dummyInvitems:[{index:0,id:\"minecraft:oak_log\",count:1},{index:9,id:\"minecraft:oak_planks\",count:4}]}",
				"setblock ~4 ~ ~4 logisticspipes:power_junction"));
		return commands;
	}

	public static List<String> craftingExtraction(String pipe, String upgrades, int planks) {
		List<String> commands = new ArrayList<>(storageHead("{Slot:0b,id:\"minecraft:oak_log\",count:" + planks / 4 + "}"));
		commands.addAll(List.of(
				"setblock ~4 ~ ~2 chest{Items:[{Slot:0b,id:\"minecraft:oak_planks\",count:64},{Slot:1b,id:\"minecraft:oak_planks\",count:64}]}",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:" + pipe + "\",upgradeManager:{UpgradeInventory_items:[" + upgrades + "]},dummyInvitemsCount:11,dummyInvitems:[{index:0,id:\"minecraft:oak_log\",count:1},{index:9,id:\"minecraft:oak_planks\",count:4}]}",
				"setblock ~5 ~ ~3 " + TRANSPORT,
				"setblock ~6 ~ ~3 " + TRANSPORT,
				"setblock ~7 ~ ~3 " + TRANSPORT,
				"setblock ~8 ~ ~2 chest",
				"setblock ~8 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:oak_planks\",count:64}" + (planks > 64 ? ",{index:1,id:\"minecraft:oak_planks\",count:" + (planks - 64) + "}" : "") + "]}"));
		return commands;
	}

	public static List<String> fluidSupply(int amount) {
		return List.of(
				"setblock ~ ~ ~2 enchanting_table",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_provider\"}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~3 " + TRANSPORT,
				"setblock ~3 ~ ~2 enchanting_table",
				"setblock ~3 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_supplier_mk2\",amount:" + amount + ",items:[{index:0,id:\"minecraft:water_bucket\",count:1}]}");
	}

	public static List<String> fluidTransfer() {
		return List.of(
				"setblock ~ ~ ~2 enchanting_table",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_extractor\"}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~3 " + TRANSPORT,
				"setblock ~3 ~ ~2 enchanting_table",
				"setblock ~3 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_basic\",sinkInvitems:[{index:0,id:\"minecraft:water_bucket\",count:1}]}");
	}

	public static List<String> fluidRequest() {
		return List.of(
				"setblock ~ ~ ~2 enchanting_table",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_provider\"}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~3 " + TRANSPORT,
				"setblock ~3 ~ ~2 enchanting_table",
				"setblock ~3 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_request\"}");
	}

	public static final String FLUID_SATELLITE_ID = "3e5b8c2a-7d14-4f6b-a9e3-1c8d4b6f2a70";

	public static List<String> fluidCrafting() {
		List<String> commands = new ArrayList<>(storageHead("{Slot:0b,id:\"minecraft:oak_log\",count:1}"));
		commands.addAll(List.of(
				"setblock ~4 ~ ~2 chest",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_crafting\",upgradeManager:{UpgradeInventory_items:[{index:0,id:\"logisticspipes:upgrade_fluid_crafting\",count:1}]},dummyInvitemsCount:11,dummyInvitems:[{index:0,id:\"minecraft:oak_log\",count:1},{index:9,id:\"minecraft:oak_planks\",count:4}]}",
				"setblock ~5 ~ ~2 enchanting_table",
				"setblock ~5 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_satellite\",routerId:\"" + FLUID_SATELLITE_ID + "\",satellitePipeName:\"2\"}",
				"setblock ~6 ~ ~2 enchanting_table",
				"setblock ~6 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_fluid_provider\"}",
				"setblock ~7 ~ ~3 " + TRANSPORT,
				"setblock ~8 ~ ~2 chest"));
		return commands;
	}

	public static void buildStation(GameTestHelper helper, List<String> commands) {
		ServerLevel level = helper.getLevel();
		CommandSourceStack source = level.getServer().createCommandSourceStack().withLevel(level).withPermission(4).withSuppressedOutput()
				.withPosition(Vec3.atLowerCornerOf(helper.absolutePos(new BlockPos(0, 1, -1))));
		for (String command : commands) {
			int result;
			try {
				result = level.getServer().getCommands().getDispatcher().execute(command, source);
			} catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
				throw new net.minecraft.gametest.framework.GameTestAssertException(command + ": " + e.getMessage());
			}
			helper.assertTrue(result > 0, "command failed: " + command);
		}
	}

	public static int countIn(GameTestHelper helper, BlockPos pos, Item item) {
		if (!(helper.getBlockEntity(pos) instanceof net.minecraft.world.Container container)) {
			throw new net.minecraft.gametest.framework.GameTestAssertException("no container at " + pos);
		}
		int count = 0;
		for (int i = 0; i < container.getContainerSize(); i++) {
			if (container.getItem(i).is(item)) count += container.getItem(i).getCount();
		}
		return count;
	}

	private static void assertCount(GameTestHelper helper, BlockPos pos, Item item, int expected) {
		int count = countIn(helper, pos, item);
		helper.assertTrue(count == expected, item + " at " + pos + ": " + count + ", expected " + expected);
	}

	public static void craftingChainBuildsSword(GameTestHelper helper) {
		buildStation(helper, craftingChain("{Slot:0b,id:\"minecraft:oak_log\",count:2}"));
		helper.succeedWhen(() -> {
			assertCount(helper, OUTBOX, Items.WOODEN_SWORD, 1);
			assertCount(helper, STORAGE, Items.OAK_LOG, 1);
			assertCount(helper, LEFTOVERS, Items.STICK, 3);
			assertCount(helper, LEFTOVERS, Items.OAK_PLANKS, 0);
		});
	}

	public static void craftingUsesStockFirst(GameTestHelper helper) {
		buildStation(helper, craftingChain("{Slot:0b,id:\"minecraft:oak_log\",count:2},{Slot:1b,id:\"minecraft:stick\",count:1}"));
		helper.succeedWhen(() -> {
			assertCount(helper, OUTBOX, Items.WOODEN_SWORD, 1);
			assertCount(helper, STORAGE, Items.OAK_LOG, 1);
			assertCount(helper, STORAGE, Items.STICK, 0);
			assertCount(helper, LEFTOVERS, Items.OAK_PLANKS, 2);
			assertCount(helper, LEFTOVERS, Items.STICK, 0);
		});
	}

	public static void chassisCraftsTwoRecipesInOneMachine(GameTestHelper helper) {
		buildStation(helper, furnaceTwoRecipes());
		BlockPos outbox = new BlockPos(6, 1, 1);
		helper.succeedWhen(() -> {
			assertCount(helper, outbox, Items.IRON_INGOT, 1);
			assertCount(helper, outbox, Items.GOLD_INGOT, 1);
			assertCount(helper, LEFTOVERS, Items.IRON_INGOT, 0);
			assertCount(helper, LEFTOVERS, Items.GOLD_INGOT, 0);
			int rawIron = countIn(helper, STORAGE, Items.RAW_IRON) + countIn(helper, LEFTOVERS, Items.RAW_IRON);
			int rawGold = countIn(helper, STORAGE, Items.RAW_GOLD) + countIn(helper, LEFTOVERS, Items.RAW_GOLD);
			helper.assertTrue(rawIron == 1 && rawGold == 1, "raw iron left " + rawIron + ", raw gold left " + rawGold + ", expected 1 each");
		});
	}

	public static void craftingSendsToSatellite(GameTestHelper helper) {
		buildStation(helper, satelliteCrafting(SATELLITE_ID));
		BlockPos outbox = new BlockPos(8, 1, 1);
		helper.succeedWhen(() -> {
			assertCount(helper, outbox, Items.WOODEN_SWORD, 1);
			assertCount(helper, STORAGE, Items.OAK_PLANKS, 0);
			assertCount(helper, STORAGE, Items.STICK, 0);
		});
	}

	public static void craftingCleanupEmptiesMachine(GameTestHelper helper) {
		buildStation(helper, craftingCleanup("{index:0,id:\"logisticspipes:upgrade_crafting_cleanup\",count:1}"));
		BlockPos machine = new BlockPos(4, 1, 1);
		helper.succeedWhen(() -> {
			assertCount(helper, machine, Items.COBBLESTONE, 0);
			assertCount(helper, machine, Items.GRAVEL, 0);
			assertCount(helper, LEFTOVERS, Items.COBBLESTONE, 5);
			assertCount(helper, LEFTOVERS, Items.GRAVEL, 2);
		});
	}

	public static void craftingExtractsPerAction(GameTestHelper helper, String upgrades, int planks, int expected) {
		craftingExtractsPerAction(helper, "pipe_crafting", upgrades, planks, expected);
	}

	public static void craftingExtractsPerAction(GameTestHelper helper, String pipe, String upgrades, int planks, int expected) {
		buildStation(helper, craftingExtraction(pipe, upgrades, planks));
		BlockPos machine = new BlockPos(4, 1, 1);
		int[] last = {128};
		int[] firstAction = {0};
		helper.onEachTick(() -> {
			int now = countIn(helper, machine, Items.OAK_PLANKS);
			if (firstAction[0] == 0 && now < last[0]) firstAction[0] = last[0] - now;
			last[0] = now;
		});
		helper.succeedWhen(() -> {
			helper.assertTrue(firstAction[0] > 0, "crafter has not extracted yet");
			helper.assertTrue(firstAction[0] == expected, "first action took " + firstAction[0] + " planks, expected " + expected);
		});
	}

	public static List<String> craftingMk3Buffer() {
		StringBuilder full = new StringBuilder();
		for (int slot = 0; slot < 27; slot++) {
			if (slot > 0) full.append(',');
			full.append("{Slot:").append(slot).append("b,id:\"minecraft:cobblestone\",count:64}");
		}
		List<String> commands = new ArrayList<>(storageHead("{Slot:0b,id:\"minecraft:oak_log\",count:1}"));
		commands.addAll(List.of(
				"setblock ~4 ~ ~2 chest{Items:[" + full + "]}",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_crafting_mk3\",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:\"minecraft:oak_log\",count:1},{index:9,id:\"minecraft:oak_planks\",count:4}]}",
				"setblock ~5 ~ ~3 " + TRANSPORT,
				"setblock ~6 ~ ~3 " + TRANSPORT,
				"setblock ~7 ~ ~3 " + TRANSPORT,
				"setblock ~8 ~ ~2 chest",
				"setblock ~8 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:oak_planks\",count:4}]}"));
		return commands;
	}

	public static void craftingMk3BuffersWhileMachineFull(GameTestHelper helper) {
		buildStation(helper, craftingMk3Buffer());
		BlockPos machine = new BlockPos(4, 1, 1);
		BlockPos pipePos = new BlockPos(4, 1, 2);
		helper.startSequence()
				.thenWaitUntil(() -> {
					int buffered = bufferedLogs(helper, pipePos);
					helper.assertTrue(buffered == 1, "oak logs in the Mk3 buffer: " + buffered + ", expected 1");
				})
				.thenExecute(() -> {
					helper.assertTrue(countIn(helper, machine, Items.OAK_LOG) == 0, "log reached the full machine");
					((net.minecraft.world.Container) helper.getBlockEntity(machine)).setItem(0, net.minecraft.world.item.ItemStack.EMPTY);
				})
				.thenWaitUntil(() -> {
					assertCount(helper, machine, Items.OAK_LOG, 1);
					helper.assertTrue(bufferedLogs(helper, pipePos) == 0, "buffer not emptied");
				})
				.thenSucceed();
	}

	public static void craftingMk2Mk3RecipesOffByDefault(GameTestHelper helper) {
		var recipes = helper.getLevel().recipeAccess();
		for (String name : List.of("pipe/pipe_crafting_mk2", "pipe/pipe_crafting_mk3")) {
			helper.assertTrue(recipes.byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("logisticspipes", name))).isEmpty(), name + " loaded with craftingPipeMk2Mk3 off");
		}
		helper.succeed();
	}

	public static void classicBetaRecipesFollowConfig(GameTestHelper helper) {
		var recipes = helper.getLevel().recipeAccess();
		boolean on = logisticspipes.config.Configs.getClassicBetaRecipes();
		for (String name : List.of("beta/component_route_processor", "beta/pipe_basic", "beta/pipe_chassis_mk1", "beta/module_item_sink")) {
			helper.assertTrue(recipes.byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("logisticspipes", name))).isPresent() == on, name + " loaded: " + !on + ", classicBetaRecipes " + on);
		}
		for (String name : List.of("pipe_basic", "disk", "pipe_chassis_mk1", "module_item_sink")) {
			helper.assertTrue(recipes.byKey(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("logisticspipes", name))).isPresent() != on, name + " loaded: " + on + ", classicBetaRecipes " + on);
		}
		java.util.Set<Item> covered = new java.util.HashSet<>();
		recipes.getRecipes().stream().filter(h -> h.id().location().getPath().startsWith("beta/") && h.value() instanceof CraftingRecipe)
				.forEach(h -> covered.add(resultOf((CraftingRecipe) h.value(), helper.getLevel()).getItem()));
		recipes.getRecipes().stream()
				.filter(h -> h.id().location().getNamespace().equals("logisticspipes") && !h.id().location().getPath().startsWith("beta/") && !h.id().location().getPath().endsWith("_beta"))
				.filter(h -> h.value() instanceof net.minecraft.world.item.crafting.ShapedRecipe || h.value() instanceof net.minecraft.world.item.crafting.ShapelessRecipe)
				.forEach(h -> helper.assertTrue(!covered.contains(resultOf((CraftingRecipe) h.value(), helper.getLevel()).getItem()), h.id().location() + " still loaded next to its beta recipe"));
		helper.succeed();
	}

	public static List<String> sortingRoom() {
		return List.of(
				"setblock ~ ~ ~2 chest{Items:[{Slot:0b,id:\"minecraft:iron_ingot\",count:4},{Slot:1b,id:\"minecraft:diamond\",count:3},{Slot:2b,id:\"logisticspipes:pipe_basic\",count:2}]}",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk2\",\"modules.listSize\":2,"
						+ "\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"item_sink\",defaultdestination:1b},"
						+ "\"modules.listItem.1\":{\"slotted_module.slot\":1,\"slotted_module.name\":\"quick_sort\"}}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~2 chest{Items:[{Slot:0b,id:\"minecraft:iron_ingot\",count:1}]}",
				"setblock ~2 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"item_sink_polymorphic\"}}",
				"setblock ~3 ~ ~3 " + TRANSPORT,
				"setblock ~4 ~ ~2 chest",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"item_sink_mod\",listSize:1,\"listItem.0\":\""
						+ logisticspipes.platform.ModPlatform.INSTANCE.modName("minecraft").orElse("Minecraft") + "\"}}");
	}

	public static void quickSortEmptiesJunkByPriority(GameTestHelper helper) {
		buildStation(helper, sortingRoom());
		BlockPos junk = STORAGE;
		BlockPos ingots = LEFTOVERS;
		BlockPos vanilla = new BlockPos(4, 1, 1);
		helper.startSequence()
				.thenWaitUntil(() -> {
					assertCount(helper, junk, Items.IRON_INGOT, 0);
					assertCount(helper, junk, Items.DIAMOND, 0);
				})
				.thenIdle(60)
				.thenExecute(() -> {
					assertCount(helper, ingots, Items.IRON_INGOT, 5);
					assertCount(helper, vanilla, Items.IRON_INGOT, 0);
					assertCount(helper, vanilla, Items.DIAMOND, 3);
					assertCount(helper, junk, LPItems.pipeBasic.get(), 2);
					assertCount(helper, vanilla, LPItems.pipeBasic.get(), 0);
				})
				.thenSucceed();
	}

	private static final String ENCHANTED_GOLD_SWORD = "id:\"minecraft:golden_sword\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:sharpness\":2}}}";

	public static List<String> enchantRoom() {
		return List.of(
				"setblock ~ ~ ~2 chest{Items:[{Slot:0b,id:\"minecraft:diamond_sword\",count:1,components:{\"minecraft:enchantments\":{levels:{\"minecraft:sharpness\":1}}}},{Slot:1b," + ENCHANTED_GOLD_SWORD + "},"
						+ "{Slot:2b,id:\"minecraft:enchanted_book\",count:1,components:{\"minecraft:stored_enchantments\":{levels:{\"minecraft:mending\":1}}}},{Slot:3b,id:\"minecraft:cobblestone\",count:2}]}",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk2\",\"modules.listSize\":2,"
						+ "\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"item_sink\",defaultdestination:1b},"
						+ "\"modules.listItem.1\":{\"slotted_module.slot\":1,\"slotted_module.name\":\"quick_sort\"}}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~2 chest",
				"setblock ~2 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"enchantment_sink\"}}",
				"setblock ~3 ~ ~3 " + TRANSPORT,
				"setblock ~4 ~ ~2 chest",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"terminus\",filterInvitems:[{index:0," + ENCHANTED_GOLD_SWORD + "}]}}");
	}

	public static void enchantedGearSortsTerminusFirst(GameTestHelper helper) {
		buildStation(helper, enchantRoom());
		BlockPos junk = STORAGE;
		BlockPos enchanted = LEFTOVERS;
		BlockPos terminus = new BlockPos(4, 1, 1);
		helper.startSequence()
				.thenWaitUntil(() -> {
					assertCount(helper, junk, Items.DIAMOND_SWORD, 0);
					assertCount(helper, junk, Items.GOLDEN_SWORD, 0);
				})
				.thenIdle(60)
				.thenExecute(() -> {
					assertCount(helper, enchanted, Items.DIAMOND_SWORD, 1);
					assertCount(helper, enchanted, Items.GOLDEN_SWORD, 0);
					assertCount(helper, terminus, Items.GOLDEN_SWORD, 1);
					assertCount(helper, junk, Items.ENCHANTED_BOOK, 1);
					assertCount(helper, junk, Items.COBBLESTONE, 2);
				})
				.thenSucceed();
	}

	public static List<String> filteredSupply(String providerFilter, String middlePipe) {
		return List.of(
				"setblock ~ ~ ~2 chest{Items:[{Slot:0b,id:\"minecraft:iron_ingot\",count:4},{Slot:1b,id:\"minecraft:gold_ingot\",count:4}]}",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"provider\"" + providerFilter + "}}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~3 " + middlePipe,
				"setblock ~3 ~ ~3 " + TRANSPORT,
				"setblock ~4 ~ ~2 chest",
				"setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:iron_ingot\",count:2},{index:1,id:\"minecraft:gold_ingot\",count:2}]}");
	}

	public static String firewall(boolean blacklist) {
		return "logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_firewall\",isBlocking:" + (blacklist ? 1 : 0) + "b,blockPower:0b,items:[{index:0,id:\"minecraft:gold_ingot\",count:1}]}";
	}

	public static void firewallBlacklistStopsGold(GameTestHelper helper) {
		suppliesOnly(helper, filteredSupply("", firewall(true)), Items.IRON_INGOT, Items.GOLD_INGOT);
	}

	public static void firewallWhitelistPassesOnlyGold(GameTestHelper helper) {
		suppliesOnly(helper, filteredSupply("", firewall(false)), Items.GOLD_INGOT, Items.IRON_INGOT);
	}

	public static void providerExclusionKeepsGold(GameTestHelper helper) {
		suppliesOnly(helper, filteredSupply(",filterisexclude:1b,filterInvitems:[{index:0,id:\"minecraft:gold_ingot\",count:1}]", TRANSPORT), Items.IRON_INGOT, Items.GOLD_INGOT);
	}

	private static void suppliesOnly(GameTestHelper helper, List<String> station, Item passes, Item blocked) {
		buildStation(helper, station);
		BlockPos target = new BlockPos(4, 1, 1);
		helper.startSequence()
				.thenWaitUntil(() -> assertCount(helper, target, passes, 2))
				.thenIdle(100)
				.thenExecute(() -> {
					assertCount(helper, target, blocked, 0);
					assertCount(helper, STORAGE, blocked, 4);
					assertCount(helper, STORAGE, passes, 2);
				})
				.thenSucceed();
	}

	public static List<String> connectorBridge(String channel) {
		String connector = "logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_inventory_system_connector\",connectedChannel:\"" + channel + "\"}";
		return List.of(
				"setblock ~ ~ ~2 chest{Items:[{Slot:0b,id:\"minecraft:iron_ingot\",count:4}]}",
				"setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"provider\"}}",
				"setblock ~ ~ ~4 logisticspipes:power_junction",
				"setblock ~ ~ ~5 logisticspipes:creative_power_source",
				"setblock ~1 ~ ~3 " + TRANSPORT,
				"setblock ~2 ~ ~3 " + connector,
				"setblock ~3 ~ ~3 chest",
				"setblock ~4 ~ ~3 " + connector,
				"setblock ~5 ~ ~3 " + TRANSPORT,
				"setblock ~6 ~ ~2 chest",
				"setblock ~6 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:iron_ingot\",count:2}]}",
				"setblock ~6 ~ ~4 logisticspipes:power_junction",
				"setblock ~6 ~ ~5 logisticspipes:creative_power_source");
	}

	public static void connectorsBridgeSeparateNetworks(GameTestHelper helper) {
		buildStation(helper, connectorBridge(java.util.UUID.randomUUID().toString()));
		BlockPos bridge = new BlockPos(3, 1, 2);
		BlockPos target = new BlockPos(6, 1, 1);
		helper.startSequence()
				.thenWaitUntil(() -> assertCount(helper, target, Items.IRON_INGOT, 2))
				.thenIdle(60)
				.thenExecute(() -> {
					assertCount(helper, target, Items.IRON_INGOT, 2);
					assertCount(helper, STORAGE, Items.IRON_INGOT, 2);
					assertCount(helper, bridge, Items.IRON_INGOT, 0);
				})
				.thenSucceed();
	}

	public static void programCompilerResearchesCompilesAndFlashes(GameTestHelper helper) {
		buildStation(helper, List.of(
				"setblock ~ ~ ~2 logisticspipes:program_compiler",
				"setblock ~1 ~ ~2 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_basic\"}",
				"setblock ~2 ~ ~2 logisticspipes:power_junction",
				"setblock ~3 ~ ~2 logisticspipes:creative_power_source"));
		var compiler = (logisticspipes.blocks.LogisticsProgramCompilerTileEntity) helper.getBlockEntity(new BlockPos(0, 1, 1));
		var category = logisticspipes.blocks.LogisticsProgramCompilerTileEntity.ProgrammCategories.BASIC;
		var program = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(LPItems.pipeProvider.get());
		double speed = Configs.COMPILER_SPEED;
		Configs.COMPILER_SPEED = 50;
		compiler.getInventory().setItem(0, new ItemStack(LPItems.disk.get()));
		compiler.getInventory().setItem(1, new ItemStack(LPItems.logisticsProgrammer.get()));
		helper.startSequence()
				.thenExecute(() -> compiler.triggerNewTask(category, "category"))
				.thenWaitUntil(() -> compilerDone(helper, compiler, "compilerCategories", category))
				.thenExecute(() -> compiler.triggerNewTask(program, "program"))
				.thenWaitUntil(() -> compilerDone(helper, compiler, "compilerPrograms", program))
				.thenExecute(() -> compiler.triggerNewTask(program, "flash"))
				.thenWaitUntil(() -> helper.assertTrue(compiler.getCurrentTask() == null, "still flashing " + program))
				.thenExecute(() -> {
					Configs.COMPILER_SPEED = speed;
					if (!Configs.getClassicBetaRecipes()) craftWithProgrammer(helper, compiler.getInventory().getItem(1), program);
				})
				.thenSucceed();
	}

	private static void compilerDone(GameTestHelper helper, logisticspipes.blocks.LogisticsProgramCompilerTileEntity compiler, String key, net.minecraft.resources.ResourceLocation entry) {
		helper.assertTrue(compiler.getCurrentTask() == null, "still working on " + entry + " (power " + compiler.isWasAbleToConsumePower() + ")");
		helper.assertTrue(diskList(compiler, key).contains(entry.toString()), "disk " + key + " after the task: " + diskList(compiler, key));
	}

	private static List<String> diskList(logisticspipes.blocks.LogisticsProgramCompilerTileEntity compiler, String key) {
		CompoundTag tag = logisticspipes.utils.item.StackTag.getTag(compiler.getInventory().getItem(0));
		List<String> out = new ArrayList<>();
		if (tag != null) tag.getList(key, 8).forEach(t -> out.add(t.getAsString()));
		return out;
	}

	private static void craftWithProgrammer(GameTestHelper helper, ItemStack programmer, net.minecraft.resources.ResourceLocation program) {
		CompoundTag tag = logisticspipes.utils.item.StackTag.getTag(programmer);
		String target = tag == null ? "" : tag.getString(logisticspipes.items.ItemLogisticsProgrammer.RECIPE_TARGET);
		helper.assertTrue(program.toString().equals(target), "programmer flashed with '" + target + "', expected " + program);
		ServerLevel level = helper.getLevel();
		Item pipe = LPItems.pipeProvider.get();
		CraftingRecipe recipe = craftingRecipes(level)
				.filter(r -> resultOf(r, level).is(pipe)).findFirst()
				.orElseThrow(() -> new net.minecraft.gametest.framework.GameTestAssertException("no crafting recipe for " + pipe));
		CraftingInput flashed = programmerGrid(recipe, programmer);
		helper.assertTrue(recipe.matches(flashed, level), "flashed programmer does not fit the " + pipe + " recipe");
		helper.assertTrue(recipe.assemble(flashed, level.registryAccess()).is(pipe), "recipe did not make " + pipe);
		boolean kept = recipe.getRemainingItems(flashed).stream().anyMatch(s -> s.is(LPItems.logisticsProgrammer.get())
				&& program.toString().equals(java.util.Optional.ofNullable(logisticspipes.utils.item.StackTag.getTag(s))
						.map(t -> t.getString(logisticspipes.items.ItemLogisticsProgrammer.RECIPE_TARGET)).orElse("")));
		helper.assertTrue(kept, "programmer used up by the " + pipe + " recipe");
		CraftingInput blank = programmerGrid(recipe, new ItemStack(LPItems.logisticsProgrammer.get()));
		helper.assertFalse(recipe.matches(blank, level), "blank programmer fits the " + pipe + " recipe");
	}

	private static java.util.stream.Stream<CraftingRecipe> craftingRecipes(ServerLevel level) {
		return level.recipeAccess().getRecipes().stream().filter(h -> h.id().location().getNamespace().equals("logisticspipes")).map(RecipeHolder::value)
				.filter(r -> r instanceof CraftingRecipe).map(r -> (CraftingRecipe) r);
	}

	private static ItemStack resultOf(CraftingRecipe recipe, ServerLevel level) {
		if (!(recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe) && !(recipe instanceof net.minecraft.world.item.crafting.ShapelessRecipe)) return ItemStack.EMPTY;
		return recipe.assemble(CraftingInput.EMPTY, level.registryAccess());
	}

	private static List<java.util.Optional<net.minecraft.world.item.crafting.Ingredient>> slots(CraftingRecipe recipe) {
		if (recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped) return shaped.getIngredients();
		return recipe.placementInfo().ingredients().stream().map(java.util.Optional::of).toList();
	}

	private static CraftingInput programmerGrid(CraftingRecipe recipe, ItemStack programmer) {
		int width = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped ? shaped.getWidth() : 3;
		int height = recipe instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped ? shaped.getHeight() : 3;
		List<ItemStack> grid = new ArrayList<>();
		for (var slot : slots(recipe)) {
			Item first = slot.flatMap(ingredient -> ingredient.items().findFirst()).map(net.minecraft.core.Holder::value).orElse(null);
			if (first == null) grid.add(ItemStack.EMPTY);
			else if (first == LPItems.logisticsProgrammer.get()) grid.add(programmer.copyWithCount(1));
			else grid.add(new ItemStack(first));
		}
		while (grid.size() < width * height) grid.add(ItemStack.EMPTY);
		return CraftingInput.of(width, height, grid);
	}

	private static int bufferedLogs(GameTestHelper helper, BlockPos pos) {
		if (!(helper.getBlockEntity(pos) instanceof logisticspipes.pipes.basic.LogisticsTileGenericPipe tile)
				|| !(tile.pipe instanceof logisticspipes.pipes.PipeItemsCraftingLogisticsMk3 mk3)) {
			throw new net.minecraft.gametest.framework.GameTestAssertException("no Mk3 crafting pipe at " + pos);
		}
		return mk3.getMk3Module().inv.getItemsAndCount().getOrDefault(logisticspipes.utils.item.ItemIdentifier.get(new net.minecraft.world.item.ItemStack(Items.OAK_LOG)), 0);
	}

	public static void fluidSupplierFillsTank(GameTestHelper helper, TestTanks tanks) {
		buildStation(helper, fluidSupply(1000));
		BlockPos source = new BlockPos(0, 1, 1);
		BlockPos target = new BlockPos(3, 1, 1);
		tanks.fillWater(helper, source, 1500);
		helper.succeedWhen(() -> {
			int left = tanks.water(helper, source);
			int stocked = tanks.water(helper, target);
			helper.assertTrue(stocked == 1000 && left == 500, "target has " + stocked + " mB, source has " + left + " mB, expected 1000 and 500");
		});
	}

	public static void fluidExtractorFeedsSink(GameTestHelper helper, TestTanks tanks) {
		buildStation(helper, fluidTransfer());
		BlockPos source = new BlockPos(0, 1, 1);
		BlockPos target = new BlockPos(3, 1, 1);
		tanks.fillWater(helper, target, 0);
		tanks.fillWater(helper, source, 1500);
		helper.succeedWhen(() -> {
			int left = tanks.water(helper, source);
			int moved = tanks.water(helper, target);
			helper.assertTrue(moved == 1500 && left == 0, "target has " + moved + " mB, source has " + left + " mB, expected 1500 and 0");
		});
	}

	public static void fluidRequestPipeGetsFluid(GameTestHelper helper, TestTanks tanks) {
		buildStation(helper, fluidRequest());
		BlockPos source = new BlockPos(0, 1, 1);
		BlockPos target = new BlockPos(3, 1, 1);
		tanks.fillWater(helper, target, 0);
		tanks.fillWater(helper, source, 1500);
		logisticspipes.utils.FluidIdentifier water = logisticspipes.utils.FluidIdentifier.get(new net.minecraft.world.item.ItemStack(Items.WATER_BUCKET));
		helper.startSequence()
				.thenWaitUntil(() -> {
					CoreRoutedPipe requester = routedAt(helper, new BlockPos(3, 1, 2));
					helper.assertTrue(logisticspipes.request.RequestTree.requestFluid(water, 1000, (logisticspipes.interfaces.routing.IRequestFluid) requester, null), "request for 1000 mB water not accepted");
				})
				.thenWaitUntil(() -> {
					int left = tanks.water(helper, source);
					int got = tanks.water(helper, target);
					helper.assertTrue(got == 1000 && left == 500, "target has " + got + " mB, source has " + left + " mB, expected 1000 and 500");
				})
				.thenSucceed();
	}

	public static void craftingSendsFluidToSatellite(GameTestHelper helper, TestTanks tanks) {
		buildStation(helper, fluidCrafting());
		BlockPos machine = new BlockPos(4, 1, 1);
		BlockPos satelliteTank = new BlockPos(5, 1, 1);
		BlockPos source = new BlockPos(6, 1, 1);
		tanks.fillWater(helper, satelliteTank, 0);
		tanks.fillWater(helper, source, 1500);
		logisticspipes.modules.ModuleCrafter crafter = ((logisticspipes.pipes.PipeItemsCraftingLogistics) routedAt(helper, new BlockPos(4, 1, 2))).getLogisticsModule();
		crafter.liquidInventory.setItem(0, new net.minecraft.world.item.ItemStack(Items.WATER_BUCKET));
		crafter.liquidAmounts.set(0, 1000);
		crafter.liquidSatelliteUUID.setValue(java.util.UUID.fromString(FLUID_SATELLITE_ID));
		buildStation(helper, List.of(
				"setblock ~8 ~ ~3 logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\"minecraft:oak_planks\",count:4}]}"));
		helper.succeedWhen(() -> {
			int got = tanks.water(helper, satelliteTank);
			int left = tanks.water(helper, source);
			helper.assertTrue(got == 1000 && left == 500, "satellite tank has " + got + " mB, source has " + left + " mB, expected 1000 and 500");
			assertCount(helper, machine, Items.OAK_LOG, 1);
		});
	}

	public static void routedPipeNeededEveryFiftyBlocks(GameTestHelper helper) {
		CoreRoutedPipe shortStart = pipeLine(helper, 0, 41, -1);
		CoreRoutedPipe shortEnd = routedAt(helper, new BlockPos(41, 1, 0));
		CoreRoutedPipe longStart = pipeLine(helper, 2, 59, -1);
		CoreRoutedPipe longEnd = routedAt(helper, new BlockPos(59, 1, 2));
		CoreRoutedPipe relayStart = pipeLine(helper, 4, 59, 30);
		CoreRoutedPipe relayEnd = routedAt(helper, new BlockPos(59, 1, 4));
		helper.startSequence()
				.thenWaitUntil(() -> {
					helper.assertTrue(routes(shortStart, shortEnd), "41 blocks apart: no route");
					helper.assertTrue(routes(relayStart, relayEnd), "59 blocks apart with a relay: no route");
				})
				.thenIdle(40)
				.thenExecute(() -> helper.assertFalse(routes(longStart, longEnd), "59 blocks apart without a relay: routed"))
				.thenSucceed();
	}

	private static CoreRoutedPipe pipeLine(GameTestHelper helper, int z, int end, int relay) {
		for (int x = 1; x < end; x++) {
			placePipeAt(helper, new BlockPos(x, 1, z), x == relay ? LPItems.pipeBasic.get() : logisticspipes.LPRegistries.PIPE_UNROUTED.get());
		}
		placePipeAt(helper, new BlockPos(end, 1, z), LPItems.pipeBasic.get());
		return (CoreRoutedPipe) placePipeAt(helper, new BlockPos(0, 1, z), LPItems.pipeBasic.get()).pipe;
	}

	private static CoreRoutedPipe routedAt(GameTestHelper helper, BlockPos pos) {
		return (CoreRoutedPipe) ((LogisticsTileGenericPipe) helper.getBlockEntity(pos)).pipe;
	}

	private static boolean routes(CoreRoutedPipe from, CoreRoutedPipe to) {
		List<List<logisticspipes.routing.ExitRoute>> table = from.getRouter().getRouteTable();
		int id = to.getRouter().getSimpleID();
		return id < table.size() && table.get(id) != null && !table.get(id).isEmpty();
	}

	private static String tagDiff(CompoundTag a, CompoundTag b) {
		List<String> keys = new ArrayList<>();
		for (String k : a.getAllKeys()) if (!java.util.Objects.equals(a.get(k), b.get(k))) keys.add(k + "=" + a.get(k) + "->" + b.get(k));
		for (String k : b.getAllKeys()) if (!a.contains(k)) keys.add("+" + k);
		return keys.toString();
	}
}
