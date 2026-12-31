package logisticspipes.gametest;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import logisticspipes.LPBlocks;
import logisticspipes.LPConstants;
import logisticspipes.LPItems;
import logisticspipes.network.packets.pipe.PipeFluidUpdate;
import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.platform.neoforge.NeoForgeFluids;
import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;
import logisticspipes.utils.LPFluidTank;
import logisticspipes.utils.item.ItemIdentifier;
import network.rs485.logisticspipes.util.LPDataIOWrapper;

/** Server-side checks for fixes that compile but had no runtime proof. Run with runGameTestServer. */
@GameTestHolder(LPConstants.LP_MOD_ID)
@PrefixGameTestTemplate(false)
public class LPGameTests {

	@GameTest(template = "empty")
	public static void pipeBreakTimeFollowsConfig(GameTestHelper helper) {
		SharedGameTests.pipeBreakTimeFollowsConfig(helper);
	}

	@GameTest(template = "empty")
	public static void pipeBreakDropsPipeAndUpgrades(GameTestHelper helper) {
		SharedGameTests.pipeBreakDropsPipeAndUpgrades(helper);
	}

	@GameTest(template = "empty")
	public static void chunkUnloadKeepsRouter(GameTestHelper helper) {
		SharedGameTests.chunkUnloadKeepsRouter(helper);
	}

	@GameTest(template = "empty")
	public static void chestNeighbourRefreshesAdjacent(GameTestHelper helper) {
		SharedGameTests.chestNeighbourRefreshesAdjacent(helper);
	}

	@GameTest(template = "empty")
	public static void resetRecipeReturnsOnePerItem(GameTestHelper helper) {
		SharedGameTests.resetRecipeReturnsOnePerItem(helper);
	}

	@GameTest(template = "empty")
	public static void updateTagCarriesNoTransitState(GameTestHelper helper) {
		SharedGameTests.updateTagCarriesNoTransitState(helper);
	}

	@GameTest(template = "empty", timeoutTicks = 100)
	public static void creativeSourceFillsRFProvider(GameTestHelper helper) {
		SharedGameTests.creativeSourceFillsRFProvider(helper);
	}

	@GameTest(template = "empty", timeoutTicks = 100)
	public static void creativeSourceFillsPowerJunction(GameTestHelper helper) {
		SharedGameTests.creativeSourceFillsPowerJunction(helper);
	}

	/** Regression (1.20.1): the crafting table exposed no item handler, so hoppers and other mods could not insert. */
	@GameTest(template = "empty")
	public static void craftingTableExposesItemHandler(GameTestHelper helper) {
		BlockPos table = new BlockPos(1, 2, 2);
		helper.setBlock(table, LPBlocks.crafter.get());
		net.neoforged.neoforge.items.IItemHandler handler = helper.getLevel().getCapability(
				net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, helper.absolutePos(table), net.minecraft.core.Direction.UP);
		helper.assertTrue(handler != null, "crafting table has no item handler");
		ItemStack left = handler.insertItem(0, new ItemStack(Items.OAK_PLANKS, 3), false);
		helper.assertTrue(left.isEmpty(), "insert left " + left);
		helper.succeed();
	}

	@GameTest(template = "empty", timeoutTicks = 200)
	public static void pipeDrawsPowerFromJunction(GameTestHelper helper) {
		SharedGameTests.pipeDrawsPowerFromJunction(helper);
	}

	@GameTest(template = "empty", timeoutTicks = 200)
	public static void powerReachesPipeThroughTransport(GameTestHelper helper) {
		SharedGameTests.powerReachesPipeThroughTransport(helper);
	}

	@GameTest(template = "empty")
	public static void solidBlocksNeedPickaxe(GameTestHelper helper) {
		SharedGameTests.solidBlocksNeedPickaxe(helper);
	}

	@GameTest(template = "empty")
	public static void ordererDyeKeepsLinkAndColour(GameTestHelper helper) {
		SharedGameTests.ordererDyeKeepsLinkAndColour(helper);
	}

	@GameTest(template = "empty")
	public static void recipeListFromLevel(GameTestHelper helper) {
		SharedGameTests.recipeListFromLevel(helper);
	}

	@GameTest(template = "empty")
	public static void fluidPipesCraftable(GameTestHelper helper) {
		SharedGameTests.fluidPipesCraftable(helper);
	}

	@GameTest(template = "empty")
	public static void diskStacksToOne(GameTestHelper helper) {
		SharedGameTests.diskStacksToOne(helper);
	}

	@GameTest(template = "empty")
	public static void powerProviderKeepsEnergyOnReload(GameTestHelper helper) {
		SharedGameTests.powerProviderKeepsEnergyOnReload(helper);
	}

	@GameTest(template = "empty")
	public static void upgradeSaveLeavesNeighboursAlone(GameTestHelper helper) {
		SharedGameTests.upgradeSaveLeavesNeighboursAlone(helper);
	}

	@GameTest(template = "empty")
	public static void creativeTabNameFromRegistry(GameTestHelper helper) {
		SharedGameTests.creativeTabNameFromRegistry(helper);
	}

	@GameTest(template = "empty")
	public static void itemIdentifierKeepsComponents(GameTestHelper helper) {
		SharedGameTests.itemIdentifierKeepsComponents(helper);
	}

	/** FluidIdentifier keeps fluid components (mod potion fluids), not just custom data. */
	@GameTest(template = "empty")
	public static void fluidIdentifierKeepsComponents(GameTestHelper helper) {
		FluidStack potion = new FluidStack(Fluids.WATER, 250);
		potion.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.SWIFTNESS));
		FluidIdentifier ident = NeoForgeFluids.identify(potion);
		helper.assertTrue(ident != NeoForgeFluids.identify(new FluidStack(Fluids.WATER, 250)), "potion fluid identifies as plain water");
		helper.assertTrue(ident == NeoForgeFluids.identify(potion.copy()), "potion fluid copy gets a different identifier");
		FluidStack rebuilt = NeoForgeFluids.toStack(ident, 250);
		helper.assertTrue(FluidStack.isSameFluidSameComponents(potion, rebuilt), "rebuilt " + rebuilt.getComponentsPatch() + " != " + potion.getComponentsPatch());
		FluidIdentifierStack container = SimpleServiceLocator.logisticsFluidManager
				.getFluidFromContainer(SimpleServiceLocator.logisticsFluidManager.getFluidContainer(new FluidIdentifierStack(ident, 250)));
		helper.assertTrue(container != null && container.getFluid() == ident, "fluid container changed the identifier");
		helper.succeed();
	}

	/** Tank NBT, container data and PipeFluidUpdate bytes match the old FluidTank/FluidStack path both ways. */
	@GameTest(template = "empty")
	public static void fluidSaveFormatUnchanged(GameTestHelper helper) {
		net.minecraft.core.HolderLookup.Provider registries = helper.getLevel().registryAccess();
		FluidStack fluid = new FluidStack(Fluids.WATER, 1234);
		fluid.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.SWIFTNESS));
		CompoundTag custom = new CompoundTag();
		custom.putString("lp", "gametest");
		fluid.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
		FluidIdentifierStack lpFluid = NeoForgeFluids.fromStack(fluid);

		FluidTank oldTank = new FluidTank(5000);
		oldTank.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
		CompoundTag oldTag = oldTank.writeToNBT(registries, new CompoundTag());
		CompoundTag rewritten = new LPFluidTank(5000).readFromNBT(registries, oldTag).writeToNBT(registries, new CompoundTag());
		helper.assertTrue(oldTag.equals(rewritten), "LP tank rewrote " + oldTag + " as " + rewritten);

		LPFluidTank lpTank = new LPFluidTank(5000);
		lpTank.fill(lpFluid, true);
		CompoundTag lpTag = lpTank.writeToNBT(registries, new CompoundTag());
		helper.assertTrue(oldTag.equals(lpTag), "LP tank wrote " + lpTag + ", FluidTank " + oldTag);
		FluidStack readBack = new FluidTank(5000).readFromNBT(registries, lpTag).getFluid();
		helper.assertTrue(FluidStack.matches(fluid, readBack), "FluidTank read " + readBack + " from " + lpTag);
		helper.assertTrue(new LPFluidTank(5000).writeToNBT(registries, new CompoundTag())
				.equals(new FluidTank(5000).writeToNBT(registries, new CompoundTag())), "empty tank NBT differs");

		CompoundTag oldContainer = (CompoundTag) fluid.save(registries, new CompoundTag());
		CompoundTag lpContainer = SimpleServiceLocator.logisticsFluidManager.getFluidContainer(lpFluid).getItem().tag;
		helper.assertTrue(oldContainer.equals(lpContainer), "container data " + lpContainer + " != " + oldContainer);
		ItemStack oldItem = new ItemStack(LPItems.fluidContainer.get());
		oldItem.set(DataComponents.CUSTOM_DATA, CustomData.of(oldContainer));
		FluidIdentifierStack fromOldItem = SimpleServiceLocator.logisticsFluidManager
				.getFluidFromContainer(logisticspipes.utils.item.ItemIdentifierStack.getFromStack(oldItem));
		helper.assertTrue(fromOldItem != null && fromOldItem.getFluid() == lpFluid.getFluid() && fromOldItem.getAmount() == 1234,
				"old container read as " + (fromOldItem == null ? null : fromOldItem.getFluid() + " x" + fromOldItem.getAmount()));

		// the removed FluidStack encoding, kept here as the reference
		// side tanks only: the reader sizes its cache to the 6 directions and never decodes slot 6
		FluidStack[] oldCache = { null, null, fluid.copy(), null, new FluidStack(Fluids.LAVA, 77), null, null };
		byte[] oldFluidBytes = LPDataIOWrapper.collectData(out -> {
			java.util.BitSet bits = new java.util.BitSet();
			for (int i = 0; i < oldCache.length; i++) {
				bits.set(i, oldCache[i] != null && !oldCache[i].isEmpty());
			}
			out.writeBitSet(bits);
			for (FluidStack fs : oldCache) {
				if (fs != null && !fs.isEmpty()) {
					out.writeUTF(net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fs.getFluid()).toString());
					out.writeInt(fs.getAmount());
					CustomData data = fs.get(DataComponents.CUSTOM_DATA);
					out.writeCompoundTag(data == null ? null : data.copyTag());
				}
			}
		});
		FluidIdentifierStack[] lpCache = new FluidIdentifierStack[7];
		lpCache[2] = lpFluid.copy();
		lpCache[4] = NeoForgeFluids.fromStack(new FluidStack(Fluids.LAVA, 77));
		PipeFluidUpdate packet = new PipeFluidUpdate(0).setRenderCache(lpCache);
		packet.setPosX(3).setPosY(4).setPosZ(5);
		PipeFluidUpdate noFluid = new PipeFluidUpdate(0);
		noFluid.setPosX(3).setPosY(4).setPosZ(5);
		byte[] headerAndEmptyBits = LPDataIOWrapper.collectData(noFluid::writeData);
		int emptyBits = LPDataIOWrapper.collectData(out -> out.writeBitSet(new java.util.BitSet())).length;
		byte[] expected = java.util.Arrays.copyOf(headerAndEmptyBits, headerAndEmptyBits.length - emptyBits + oldFluidBytes.length);
		System.arraycopy(oldFluidBytes, 0, expected, headerAndEmptyBits.length - emptyBits, oldFluidBytes.length);
		helper.assertTrue(java.util.Arrays.equals(expected, LPDataIOWrapper.collectData(packet::writeData)), "PipeFluidUpdate bytes changed");
		PipeFluidUpdate decoded = new PipeFluidUpdate(0);
		LPDataIOWrapper.provideData(expected, decoded::readData);
		byte[] rewrittenPacket = LPDataIOWrapper.collectData(decoded::writeData);
		helper.assertTrue(java.util.Arrays.equals(expected, rewrittenPacket), "PipeFluidUpdate did not read the old bytes back, first difference at "
				+ java.util.Arrays.mismatch(expected, rewrittenPacket));
		helper.succeed();
	}

	@GameTest(template = "empty")
	public static void channelsSharedAcrossDimensions(GameTestHelper helper) {
		SharedGameTests.channelsSharedAcrossDimensions(helper);
	}

	@GameTest(template = "empty")
	public static void commandsRunFromConsole(GameTestHelper helper) {
		SharedGameTests.commandsRunFromConsole(helper);
	}

	/** AE2 compat: an unconfigured ME interface exposes the network storage to LP (LP1 AEInterfaceInventoryHandler). */
	@GameTest(template = "empty", timeoutTicks = 200)
	public static void aeInterfaceExposesNetworkStorage(GameTestHelper helper) {
		if (!net.neoforged.fml.ModList.get().isLoaded(LPConstants.appliedenergisticsModID)) {
			helper.succeed();
			return;
		}
		BlockPos cell = new BlockPos(0, 2, 1), drive = new BlockPos(1, 2, 1), iface = new BlockPos(2, 2, 1);
		helper.setBlock(cell, aeBlock("creative_energy_cell"));
		helper.setBlock(drive, aeBlock("drive"));
		helper.setBlock(iface, aeBlock("interface"));
		net.neoforged.neoforge.items.IItemHandler driveInv = helper.getLevel().getCapability(
				net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, helper.absolutePos(drive), null);
		helper.assertTrue(driveInv != null, "drive has no item handler");
		ItemStack storageCell = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LPConstants.appliedenergisticsModID, "item_storage_cell_1k")));
		helper.assertTrue(driveInv.insertItem(0, storageCell, false).isEmpty(), "drive refused the 1k cell");

		ItemStack cobble = new ItemStack(Items.COBBLESTONE, 10);
		ItemIdentifier ident = ItemIdentifier.get(cobble);
		helper.startSequence()
				.thenWaitUntil(() -> {
					// until the grid boots the interface falls back to its own item handler
					logisticspipes.interfaces.IInventoryUtil util = aeUtil(helper, iface, network.rs485.logisticspipes.inventory.ProviderMode.DEFAULT);
					helper.assertTrue(util instanceof logisticspipes.proxy.specialinventoryhandler.AEInterfaceInventoryHandler, "handler " + util);
					helper.assertTrue(util.roomForItem(cobble) == 10, "network not ready");
				})
				.thenExecute(() -> {
					logisticspipes.interfaces.IInventoryUtil util = aeUtil(helper, iface, network.rs485.logisticspipes.inventory.ProviderMode.DEFAULT);
					logisticspipes.utils.transactor.ITransactor transactor = (logisticspipes.utils.transactor.ITransactor) util;
					helper.assertTrue(transactor.add(cobble, null, false).getCount() == 10, "simulated add");
					helper.assertTrue(util.itemCount(ident) == 0, "simulated add stored items");
					helper.assertTrue(transactor.add(cobble, null, true).getCount() == 10, "add");
					helper.assertTrue(util.itemCount(ident) == 10, "count after add " + util.itemCount(ident));
					helper.assertTrue(util.getItems().contains(ident), "getItems " + util.getItems());
					ItemStack taken = util.getMultipleItems(ident, 4);
					helper.assertTrue(taken.is(Items.COBBLESTONE) && taken.getCount() == 4, "extracted " + taken);
					helper.assertTrue(util.getMultipleItems(ident, 7).isEmpty(), "extracted more than stored");
					helper.assertTrue(util.itemCount(ident) == 6, "count after extract " + util.itemCount(ident));
					int hidden = aeUtil(helper, iface, network.rs485.logisticspipes.inventory.ProviderMode.LEAVE_ONE_PER_TYPE).itemCount(ident);
					helper.assertTrue(hidden == 5, "hide one per type count " + hidden);
				})
				.thenSucceed();
	}

	/** AE2 compat: fluid pipes see and drain the network's fluids through an ME interface (LP1 AETankHandler). */
	@GameTest(template = "empty", timeoutTicks = 200)
	public static void aeInterfaceExposesNetworkFluids(GameTestHelper helper) {
		if (!net.neoforged.fml.ModList.get().isLoaded(LPConstants.appliedenergisticsModID)) {
			helper.succeed();
			return;
		}
		BlockPos cell = new BlockPos(0, 2, 1), drive = new BlockPos(1, 2, 1), iface = new BlockPos(2, 2, 1);
		helper.setBlock(cell, aeBlock("creative_energy_cell"));
		helper.setBlock(drive, aeBlock("drive"));
		helper.setBlock(iface, aeBlock("interface"));
		net.neoforged.neoforge.items.IItemHandler driveInv = helper.getLevel().getCapability(
				net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, helper.absolutePos(drive), null);
		helper.assertTrue(driveInv != null, "drive has no item handler");
		ItemStack storageCell = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LPConstants.appliedenergisticsModID, "fluid_storage_cell_1k")));
		helper.assertTrue(driveInv.insertItem(0, storageCell, false).isEmpty(), "drive refused the fluid cell");

		logisticspipes.utils.FluidIdentifier water = NeoForgeFluids.identify(
				new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1));
		helper.startSequence()
				.thenWaitUntil(() -> helper.assertTrue(AE2Fluids.insertWater(helper.getBlockEntity(iface), 5000) == 5000, "network not ready"))
				.thenExecute(() -> {
					net.minecraft.world.level.block.entity.BlockEntity tile = helper.getBlockEntity(iface);
					logisticspipes.interfaces.ITankUtil util = logisticspipes.pipes.PipeFluidUtil.INSTANCE.getTankUtilForTE(tile, net.minecraft.core.Direction.WEST);
					helper.assertTrue(util instanceof logisticspipes.interfaces.ISpecialTankUtil, "tank util " + util);
					logisticspipes.interfaces.ISpecialTankAccessHandler handler = ((logisticspipes.interfaces.ISpecialTankUtil) util).getSpecialHandler();
					helper.assertTrue(Long.valueOf(5000).equals(handler.getAvailableLiquid(tile).get(water)), "available " + handler.getAvailableLiquid(tile));
					FluidIdentifierStack simulated = handler.drainFrom(tile, water, 2000, false);
					helper.assertTrue(simulated != null && simulated.getAmount() == 2000, "simulated drain " + simulated);
					helper.assertTrue(Long.valueOf(5000).equals(handler.getAvailableLiquid(tile).get(water)), "simulated drain removed fluid");
					FluidIdentifierStack drained = handler.drainFrom(tile, water, 2000, true);
					helper.assertTrue(drained != null && drained.getFluid() == water && drained.getAmount() == 2000, "drain " + drained);
					helper.assertTrue(Long.valueOf(3000).equals(handler.getAvailableLiquid(tile).get(water)), "after drain " + handler.getAvailableLiquid(tile));
					FluidIdentifierStack tooMuch = handler.drainFrom(tile, water, 4000, true);
					helper.assertTrue(tooMuch != null && tooMuch.getAmount() == 3000, "over-drain " + tooMuch);
				})
				.thenSucceed();
	}

	/** Supplier pipe slot finder opens an EnderStorage chest through its tile (LP1 EnderStorageProxy). */
	@GameTest(template = "empty")
	public static void slotFinderOpensEnderChest(GameTestHelper helper) {
		if (!net.neoforged.fml.ModList.get().isLoaded(LPConstants.enderStorageModID)) {
			helper.succeed();
			return;
		}
		SharedGameTests.placeBasicPipe(helper);
		helper.setBlock(SharedGameTests.PIPE.east(), net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LPConstants.enderStorageModID, "ender_chest")));
		// NeoForge's FakePlayer drops openMenu(provider, extraData), which CCL uses; record the menu instead
		net.minecraft.world.inventory.AbstractContainerMenu[] opened = new net.minecraft.world.inventory.AbstractContainerMenu[1];
		ServerPlayer player = new net.neoforged.neoforge.common.util.FakePlayer(helper.getLevel(),
				new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "lp_slot_finder")) {
			@Override
			public java.util.OptionalInt openMenu(net.minecraft.world.MenuProvider provider,
					java.util.function.Consumer<net.minecraft.network.RegistryFriendlyByteBuf> extraData) {
				opened[0] = provider.createMenu(0, getInventory(), this);
				return java.util.OptionalInt.of(0);
			}
		};
		BlockPos abs = helper.absolutePos(SharedGameTests.PIPE);
		helper.runAfterDelay(5, () -> {
			logisticspipes.network.packets.pipe.SlotFinderOpenGuiPacket packet = logisticspipes.network.PacketHandler
					.getPacket(logisticspipes.network.packets.pipe.SlotFinderOpenGuiPacket.class);
			packet.setSlot(0);
			packet.setPosX(abs.getX());
			packet.setPosY(abs.getY());
			packet.setPosZ(abs.getZ());
			packet.processPacket(player);
			String menu = opened[0] == null ? "nothing" : opened[0].getClass().getName();
			helper.assertTrue(menu.startsWith("codechicken.enderstorage"), "opened " + menu);
			helper.succeed();
		});
	}

	@GameTest(template = "empty")
	public static void turtleConnectsOnRequest(GameTestHelper helper) {
		SharedGameTests.turtleConnectsOnRequest(helper);
	}

	@GameTest(template = "empty")
	public static void storageDrawersHandlerMovesItems(GameTestHelper helper) {
		SharedGameTests.storageDrawersHandlerMovesItems(helper);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void craftingChainBuildsSword(GameTestHelper helper) {
		SharedGameTests.craftingChainBuildsSword(helper);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void craftingUsesStockFirst(GameTestHelper helper) {
		SharedGameTests.craftingUsesStockFirst(helper);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void chassisCraftsTwoRecipesInOneMachine(GameTestHelper helper) {
		SharedGameTests.chassisCraftsTwoRecipesInOneMachine(helper);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void craftingSendsToSatellite(GameTestHelper helper) {
		SharedGameTests.craftingSendsToSatellite(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingExtractsOneItemWithoutUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "", 64, 1);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingExtractsEightWithThreeItemUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:3}", 64, 8);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingExtractsOneStackWithSevenItemUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:7}", 128, 64);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingExtractsTwoStacksWithStackUpgrade(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:7},{index:1,id:\"logisticspipes:upgrade_item_stack_extraction\",count:1}", 128, 128);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingMk2ExtractsOneStack(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "pipe_crafting_mk2", "", 64, 64);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingMk3ExtractsTwoStacks(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "pipe_crafting_mk3", "", 128, 128);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingMk3BuffersWhileMachineFull(GameTestHelper helper) {
		SharedGameTests.craftingMk3BuffersWhileMachineFull(helper);
	}

	@GameTest(template = "station")
	public static void craftingMk2Mk3RecipesOffByDefault(GameTestHelper helper) {
		SharedGameTests.craftingMk2Mk3RecipesOffByDefault(helper);
	}

	@GameTest(template = "station")
	public static void classicBetaRecipesFollowConfig(GameTestHelper helper) {
		SharedGameTests.classicBetaRecipesFollowConfig(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void craftingCleanupEmptiesMachine(GameTestHelper helper) {
		SharedGameTests.craftingCleanupEmptiesMachine(helper);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void fluidExtractorFeedsSink(GameTestHelper helper) {
		SharedGameTests.fluidExtractorFeedsSink(helper, NeoForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void fluidRequestPipeGetsFluid(GameTestHelper helper) {
		SharedGameTests.fluidRequestPipeGetsFluid(helper, NeoForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void craftingSendsFluidToSatellite(GameTestHelper helper) {
		SharedGameTests.craftingSendsFluidToSatellite(helper, NeoForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "station", timeoutTicks = 6000)
	public static void fluidSupplierFillsTank(GameTestHelper helper) {
		SharedGameTests.fluidSupplierFillsTank(helper, NeoForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void quickSortEmptiesJunkByPriority(GameTestHelper helper) {
		SharedGameTests.quickSortEmptiesJunkByPriority(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void enchantedGearSortsTerminusFirst(GameTestHelper helper) {
		SharedGameTests.enchantedGearSortsTerminusFirst(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void firewallBlacklistStopsGold(GameTestHelper helper) {
		SharedGameTests.firewallBlacklistStopsGold(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void firewallWhitelistPassesOnlyGold(GameTestHelper helper) {
		SharedGameTests.firewallWhitelistPassesOnlyGold(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void providerExclusionKeepsGold(GameTestHelper helper) {
		SharedGameTests.providerExclusionKeepsGold(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void connectorsBridgeSeparateNetworks(GameTestHelper helper) {
		SharedGameTests.connectorsBridgeSeparateNetworks(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void programCompilerResearchesCompilesAndFlashes(GameTestHelper helper) {
		SharedGameTests.programCompilerResearchesCompilesAndFlashes(helper);
	}

	@GameTest(template = "long", timeoutTicks = 400)
	public static void routedPipeNeededEveryFiftyBlocks(GameTestHelper helper) {
		SharedGameTests.routedPipeNeededEveryFiftyBlocks(helper);
	}

	@GameTest(template = "empty")
	public static void computerFindsPipePeripheral(GameTestHelper helper) {
		if (!net.neoforged.fml.ModList.get().isLoaded(LPConstants.computerCraftModID)) {
			helper.succeed();
			return;
		}
		SharedGameTests.placeBasicPipe(helper);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(Computers.peripheralAt(helper, SharedGameTests.PIPE) != null, "no peripheral on the pipe");
			helper.assertTrue(Computers.peripheralAt(helper, SharedGameTests.PIPE.above()) == null, "peripheral on air");
			helper.succeed();
		});
	}

	private static final class Computers {
		static Object peripheralAt(GameTestHelper helper, BlockPos pos) {
			return helper.getLevel().getCapability(dan200.computercraft.api.peripheral.PeripheralCapability.get(), helper.absolutePos(pos), net.minecraft.core.Direction.EAST);
		}
	}

	// loaded only when AE2 is present
	private static final class AE2Fluids {
		static long insertWater(net.minecraft.world.level.block.entity.BlockEntity tile, long amount) {
			appeng.api.storage.MEStorage storage = tile.getLevel().getCapability(appeng.api.AECapabilities.ME_STORAGE,
					tile.getBlockPos(), tile.getBlockState(), tile, null);
			if (storage == null) return 0;
			return storage.insert(appeng.api.stacks.AEFluidKey.of(net.minecraft.world.level.material.Fluids.WATER), amount,
					appeng.api.config.Actionable.MODULATE, appeng.api.networking.security.IActionSource.empty());
		}
	}

	@GameTest(template = "empty")
	public static void theOneProbeDescribesSatellitePipe(GameTestHelper helper) {
		if (!net.neoforged.fml.ModList.get().isLoaded(LPConstants.theOneProbeModID)) {
			helper.succeed();
			return;
		}
		BlockPos abs = helper.absolutePos(SharedGameTests.PIPE);
		CoreUnroutedPipe pipe = LogisticsBlockGenericPipe.createPipe(LPItems.pipeSatellite.get());
		helper.assertTrue(pipe != null && LogisticsBlockGenericPipe.placePipe(pipe, helper.getLevel(), abs, LPBlocks.pipe.get()), "place satellite pipe");
		List<String> keys = TheOneProbeCheck.probeKeys(helper, abs);
		helper.assertTrue(keys.equals(List.of("top.logisticspipes.pipe.satellite.no_name", "top.logisticspipes.general.no_upgrades")), "probe keys " + keys);
		helper.succeed();
	}

	@GameTest(template = "empty", timeoutTicks = 3000)
	public static void everyPipeSurvivesColdLoad(GameTestHelper helper) {
		SharedGameTests.everyPipeSurvivesColdLoad(helper);
	}

	@GameTest(template = "empty", timeoutTicks = 3000)
	public static void everyPipeSurvivesRestart(GameTestHelper helper) {
		SharedGameTests.everyPipeSurvivesRestart(helper);
	}

	@GameTest(template = "empty", timeoutTicks = 300)
	public static void everyTubeSurvivesColdLoad(GameTestHelper helper) {
		SharedGameTests.everyTubeSurvivesColdLoad(helper);
	}

	@GameTest(template = "empty", timeoutTicks = 300)
	public static void tubeSubBlockBreakDropsTube(GameTestHelper helper) {
		SharedGameTests.tubeSubBlockBreakDropsTube(helper);
	}

	@GameTest(template = "empty")
	public static void pipePlacementRespectsMobs(GameTestHelper helper) {
		SharedGameTests.pipePlacementRespectsMobs(helper);
	}

	private static BlockState aeBlock(String path) {
		return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(
				net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(LPConstants.appliedenergisticsModID, path)).defaultBlockState();
	}

	private static logisticspipes.interfaces.IInventoryUtil aeUtil(GameTestHelper helper, BlockPos pos, network.rs485.logisticspipes.inventory.ProviderMode mode) {
		logisticspipes.interfaces.IInventoryUtil util = logisticspipes.proxy.SimpleServiceLocator.inventoryUtilFactory.getHidingInventoryUtil(
				helper.getLevel().getBlockEntity(helper.absolutePos(pos)), net.minecraft.core.Direction.WEST, mode);
		helper.assertTrue(util != null, "no inventory util for the interface");
		return util;
	}

	@GameTest(template = "station", timeoutTicks = 600)
	public static void lateStartingPipeIsNoticed(GameTestHelper helper) {
		SharedGameTests.lateStartingPipeIsNoticed(helper);
	}

	@GameTest(template = "station", timeoutTicks = 3000)
	public static void ordererRequestUsesPacketDimension(GameTestHelper helper) {
		SharedGameTests.ordererRequestUsesPacketDimension(helper);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork1(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 1);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork2(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 2);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork3(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 3);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork4(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 4);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork5(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 5);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork6(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 6);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork7(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 7);
	}

	@GameTest(template = "long", timeoutTicks = 2400)
	public static void randomNetwork8(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 8);
	}
}
