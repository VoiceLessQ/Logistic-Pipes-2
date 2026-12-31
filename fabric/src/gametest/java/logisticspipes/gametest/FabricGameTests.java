package logisticspipes.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.loader.api.FabricLoader;

import logisticspipes.LPBlocks;
import logisticspipes.LPConstants;
import logisticspipes.interfaces.ILPItemAcceptor;
import logisticspipes.pipes.basic.ItemInsertionHandler;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.platform.fabric.compat.FabricComputerCraft;
import logisticspipes.platform.fabric.transfer.FabricFluids;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

public class FabricGameTests {

	private static final String EMPTY = "logisticspipes:empty";
	private static final String STATION = "logisticspipes:station";

	@GameTest(template = EMPTY)
	public void pipeBreakTimeFollowsConfig(GameTestHelper helper) {
		SharedGameTests.pipeBreakTimeFollowsConfig(helper);
	}

	@GameTest(template = EMPTY)
	public void pipeBreakDropsPipeAndUpgrades(GameTestHelper helper) {
		SharedGameTests.pipeBreakDropsPipeAndUpgrades(helper);
	}

	@GameTest(template = EMPTY)
	public void chunkUnloadKeepsRouter(GameTestHelper helper) {
		SharedGameTests.chunkUnloadKeepsRouter(helper);
	}

	@GameTest(template = EMPTY)
	public void chestNeighbourRefreshesAdjacent(GameTestHelper helper) {
		SharedGameTests.chestNeighbourRefreshesAdjacent(helper);
	}

	@GameTest(template = EMPTY)
	public void resetRecipeReturnsOnePerItem(GameTestHelper helper) {
		SharedGameTests.resetRecipeReturnsOnePerItem(helper);
	}

	@GameTest(template = EMPTY)
	public void updateTagCarriesNoTransitState(GameTestHelper helper) {
		SharedGameTests.updateTagCarriesNoTransitState(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 100)
	public void creativeSourceFillsRFProvider(GameTestHelper helper) {
		SharedGameTests.creativeSourceFillsRFProvider(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 100)
	public void creativeSourceFillsPowerJunction(GameTestHelper helper) {
		SharedGameTests.creativeSourceFillsPowerJunction(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 200)
	public void pipeDrawsPowerFromJunction(GameTestHelper helper) {
		SharedGameTests.pipeDrawsPowerFromJunction(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 200)
	public void powerReachesPipeThroughTransport(GameTestHelper helper) {
		SharedGameTests.powerReachesPipeThroughTransport(helper);
	}

	@GameTest(template = EMPTY)
	public void turtleConnectsOnRequest(GameTestHelper helper) {
		SharedGameTests.turtleConnectsOnRequest(helper);
	}

	@GameTest(template = EMPTY)
	public void storageDrawersHandlerMovesItems(GameTestHelper helper) {
		SharedGameTests.storageDrawersHandlerMovesItems(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void craftingChainBuildsSword(GameTestHelper helper) {
		SharedGameTests.craftingChainBuildsSword(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void craftingUsesStockFirst(GameTestHelper helper) {
		SharedGameTests.craftingUsesStockFirst(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void chassisCraftsTwoRecipesInOneMachine(GameTestHelper helper) {
		SharedGameTests.chassisCraftsTwoRecipesInOneMachine(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void craftingSendsToSatellite(GameTestHelper helper) {
		SharedGameTests.craftingSendsToSatellite(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingExtractsOneItemWithoutUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "", 64, 1);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingExtractsEightWithThreeItemUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:3}", 64, 8);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingExtractsOneStackWithSevenItemUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:7}", 128, 64);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingExtractsTwoStacksWithStackUpgrade(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:7},{index:1,id:\"logisticspipes:upgrade_item_stack_extraction\",count:1}", 128, 128);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingMk2ExtractsOneStack(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "pipe_crafting_mk2", "", 64, 64);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingMk3ExtractsTwoStacks(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "pipe_crafting_mk3", "", 128, 128);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingMk3BuffersWhileMachineFull(GameTestHelper helper) {
		SharedGameTests.craftingMk3BuffersWhileMachineFull(helper);
	}

	@GameTest(template = STATION)
	public void craftingMk2Mk3RecipesOffByDefault(GameTestHelper helper) {
		SharedGameTests.craftingMk2Mk3RecipesOffByDefault(helper);
	}

	@GameTest(template = STATION)
	public void classicBetaRecipesFollowConfig(GameTestHelper helper) {
		SharedGameTests.classicBetaRecipesFollowConfig(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void craftingCleanupEmptiesMachine(GameTestHelper helper) {
		SharedGameTests.craftingCleanupEmptiesMachine(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void fluidExtractorFeedsSink(GameTestHelper helper) {
		SharedGameTests.fluidExtractorFeedsSink(helper, FabricTestTanks.INSTANCE);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void fluidRequestPipeGetsFluid(GameTestHelper helper) {
		SharedGameTests.fluidRequestPipeGetsFluid(helper, FabricTestTanks.INSTANCE);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void craftingSendsFluidToSatellite(GameTestHelper helper) {
		SharedGameTests.craftingSendsFluidToSatellite(helper, FabricTestTanks.INSTANCE);
	}

	@GameTest(template = STATION, timeoutTicks = 6000)
	public void fluidSupplierFillsTank(GameTestHelper helper) {
		SharedGameTests.fluidSupplierFillsTank(helper, FabricTestTanks.INSTANCE);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void quickSortEmptiesJunkByPriority(GameTestHelper helper) {
		SharedGameTests.quickSortEmptiesJunkByPriority(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void enchantedGearSortsTerminusFirst(GameTestHelper helper) {
		SharedGameTests.enchantedGearSortsTerminusFirst(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void firewallBlacklistStopsGold(GameTestHelper helper) {
		SharedGameTests.firewallBlacklistStopsGold(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void firewallWhitelistPassesOnlyGold(GameTestHelper helper) {
		SharedGameTests.firewallWhitelistPassesOnlyGold(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void providerExclusionKeepsGold(GameTestHelper helper) {
		SharedGameTests.providerExclusionKeepsGold(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void connectorsBridgeSeparateNetworks(GameTestHelper helper) {
		SharedGameTests.connectorsBridgeSeparateNetworks(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void programCompilerResearchesCompilesAndFlashes(GameTestHelper helper) {
		SharedGameTests.programCompilerResearchesCompilesAndFlashes(helper);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 400)
	public void routedPipeNeededEveryFiftyBlocks(GameTestHelper helper) {
		SharedGameTests.routedPipeNeededEveryFiftyBlocks(helper);
	}

	@GameTest(template = EMPTY)
	public void computerFindsPipePeripheral(GameTestHelper helper) {
		if (!FabricLoader.getInstance().isModLoaded(LPConstants.computerCraftModID)) {
			helper.succeed();
			return;
		}
		SharedGameTests.placeBasicPipe(helper);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(Computers.peripheralAt(helper, SharedGameTests.PIPE, Direction.EAST) != null, "no peripheral on the pipe");
			helper.assertTrue(Computers.peripheralAt(helper, SharedGameTests.PIPE.above(), Direction.EAST) == null, "peripheral on air");
			helper.succeed();
		});
	}

	private static final class Computers {
		static Object peripheralAt(GameTestHelper helper, BlockPos pos, Direction side) {
			return FabricComputerCraft.PERIPHERAL.find(helper.getLevel(), helper.absolutePos(pos), side);
		}
	}

	@GameTest(template = EMPTY)
	public void solidBlocksNeedPickaxe(GameTestHelper helper) {
		SharedGameTests.solidBlocksNeedPickaxe(helper);
	}

	@GameTest(template = EMPTY)
	public void ordererDyeKeepsLinkAndColour(GameTestHelper helper) {
		SharedGameTests.ordererDyeKeepsLinkAndColour(helper);
	}

	@GameTest(template = EMPTY)
	public void recipeListFromLevel(GameTestHelper helper) {
		SharedGameTests.recipeListFromLevel(helper);
	}

	@GameTest(template = EMPTY)
	public void fluidPipesCraftable(GameTestHelper helper) {
		SharedGameTests.fluidPipesCraftable(helper);
	}

	@GameTest(template = EMPTY)
	public void diskStacksToOne(GameTestHelper helper) {
		SharedGameTests.diskStacksToOne(helper);
	}

	@GameTest(template = EMPTY)
	public void powerProviderKeepsEnergyOnReload(GameTestHelper helper) {
		SharedGameTests.powerProviderKeepsEnergyOnReload(helper);
	}

	@GameTest(template = EMPTY)
	public void upgradeSaveLeavesNeighboursAlone(GameTestHelper helper) {
		SharedGameTests.upgradeSaveLeavesNeighboursAlone(helper);
	}

	@GameTest(template = EMPTY)
	public void creativeTabNameFromRegistry(GameTestHelper helper) {
		SharedGameTests.creativeTabNameFromRegistry(helper);
	}

	@GameTest(template = EMPTY)
	public void itemIdentifierKeepsComponents(GameTestHelper helper) {
		SharedGameTests.itemIdentifierKeepsComponents(helper);
	}

	@GameTest(template = EMPTY)
	public void channelsSharedAcrossDimensions(GameTestHelper helper) {
		SharedGameTests.channelsSharedAcrossDimensions(helper);
	}

	@GameTest(template = EMPTY)
	public void commandsRunFromConsole(GameTestHelper helper) {
		SharedGameTests.commandsRunFromConsole(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 3000)
	public void everyPipeSurvivesColdLoad(GameTestHelper helper) {
		SharedGameTests.everyPipeSurvivesColdLoad(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 3000)
	public void everyPipeSurvivesRestart(GameTestHelper helper) {
		SharedGameTests.everyPipeSurvivesRestart(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 300)
	public void everyTubeSurvivesColdLoad(GameTestHelper helper) {
		SharedGameTests.everyTubeSurvivesColdLoad(helper);
	}

	@GameTest(template = EMPTY, timeoutTicks = 300)
	public void tubeSubBlockBreakDropsTube(GameTestHelper helper) {
		SharedGameTests.tubeSubBlockBreakDropsTube(helper);
	}

	@GameTest(template = EMPTY)
	public void pipePlacementRespectsMobs(GameTestHelper helper) {
		SharedGameTests.pipePlacementRespectsMobs(helper);
	}

	@GameTest(template = EMPTY)
	public void craftingTableExposesItemStorage(GameTestHelper helper) {
		BlockPos table = new BlockPos(1, 2, 2);
		helper.setBlock(table, LPBlocks.crafter.get());
		Storage<ItemVariant> storage = ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(table), Direction.UP);
		helper.assertTrue(storage != null, "crafting table has no item storage");
		long inserted;
		try (Transaction tx = Transaction.openOuter()) {
			inserted = storage.insert(ItemVariant.of(Items.OAK_PLANKS), 3, tx);
			tx.commit();
		}
		helper.assertTrue(inserted == 3, "inserted " + inserted);
		Container container = (Container) helper.getBlockEntity(table);
		helper.assertTrue(container.countItem(Items.OAK_PLANKS) == 3, "table holds " + container.countItem(Items.OAK_PLANKS) + " planks");
		helper.succeed();
	}

	@GameTest(template = EMPTY, timeoutTicks = 100)
	public void storageInsertReachesPipe(GameTestHelper helper) {
		LogisticsTileGenericPipe tile = SharedGameTests.placeBasicPipe(helper);
		helper.setBlock(SharedGameTests.PIPE.above(), Blocks.CHEST);
		BlockPos abs = helper.absolutePos(SharedGameTests.PIPE);
		List<String> received = new ArrayList<>();
		ILPItemAcceptor recorder = (pipe, from, stack) -> {
			if (pipe != tile) return false;
			received.add(from + " " + stack.getCount() + " " + BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath());
			return true;
		};
		ItemInsertionHandler.ACCEPTORS.add(recorder);
		helper.startSequence()
				.thenExecuteAfter(5, () -> {
					Storage<ItemVariant> storage = ItemStorage.SIDED.find(helper.getLevel(), abs, Direction.UP);
					helper.assertTrue(storage != null, "pipe has no item storage on the chest side");
					long inserted;
					try (Transaction tx = Transaction.openOuter()) {
						inserted = storage.insert(ItemVariant.of(Items.COBBLESTONE), 16, tx);
						helper.assertTrue(received.isEmpty(), "delivered before commit: " + received);
						tx.commit();
					}
					helper.assertTrue(inserted == 16, "inserted " + inserted);
					try (Transaction tx = Transaction.openOuter()) {
						storage.insert(ItemVariant.of(Items.DIRT), 8, tx);
					}
				})
				.thenExecuteAfter(3, () -> {
					ItemInsertionHandler.ACCEPTORS.remove(recorder);
					helper.assertTrue(received.equals(List.of("up 16 cobblestone")), "pipe received " + received);
				})
				.thenSucceed();
	}

	@GameTest(template = EMPTY)
	public void fluidIdentifierKeepsComponents(GameTestHelper helper) {
		DataComponentPatch swiftness = DataComponentPatch.builder()
				.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.SWIFTNESS)).build();
		FluidVariant potion = FluidVariant.of(Fluids.WATER, swiftness);
		FluidIdentifier ident = FabricFluids.identify(potion);
		helper.assertTrue(ident != FabricFluids.identify(FluidVariant.of(Fluids.WATER)), "potion fluid identifies as plain water");
		helper.assertTrue(ident == FabricFluids.identify(FluidVariant.of(Fluids.WATER, swiftness)), "same potion fluid gets a different identifier");
		FluidVariant rebuilt = FabricFluids.toVariant(ident);
		helper.assertTrue(rebuilt.equals(potion), "rebuilt " + rebuilt.getComponents() + " != " + potion.getComponents());
		FluidIdentifierStack container = SimpleServiceLocator.logisticsFluidManager
				.getFluidFromContainer(SimpleServiceLocator.logisticsFluidManager.getFluidContainer(new FluidIdentifierStack(ident, 250)));
		helper.assertTrue(container != null && container.getFluid() == ident, "fluid container changed the identifier");
		helper.succeed();
	}

	@GameTest(template = STATION, timeoutTicks = 600)
	public void lateStartingPipeIsNoticed(GameTestHelper helper) {
		SharedGameTests.lateStartingPipeIsNoticed(helper);
	}

	@GameTest(template = STATION, timeoutTicks = 3000)
	public void ordererRequestUsesPacketDimension(GameTestHelper helper) {
		SharedGameTests.ordererRequestUsesPacketDimension(helper);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork1(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 1);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork2(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 2);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork3(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 3);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork4(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 4);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork5(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 5);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork6(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 6);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork7(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 7);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 2400)
	public void randomNetwork8(GameTestHelper helper) {
		RandomNetworkTests.itemsAreNeverLostOrDuplicated(helper, 8);
	}
}
