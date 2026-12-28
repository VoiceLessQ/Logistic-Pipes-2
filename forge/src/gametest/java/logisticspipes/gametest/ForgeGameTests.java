package logisticspipes.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;

import logisticspipes.LPBlocks;
import logisticspipes.LPConstants;
import logisticspipes.LPItems;
import logisticspipes.network.packets.pipe.PipeFluidUpdate;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.platform.forge.ForgeFluids;
import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;
import logisticspipes.utils.LPFluidTank;
import network.rs485.logisticspipes.util.LPDataIOWrapper;
@GameTestHolder(LPConstants.LP_MOD_ID)
public class ForgeGameTests {

	@GameTest(template = "logisticspipes:empty")
	public static void pipeBreakTimeFollowsConfig(GameTestHelper helper) {
		SharedGameTests.pipeBreakTimeFollowsConfig(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void pipeBreakDropsPipeAndUpgrades(GameTestHelper helper) {
		SharedGameTests.pipeBreakDropsPipeAndUpgrades(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void chunkUnloadKeepsRouter(GameTestHelper helper) {
		SharedGameTests.chunkUnloadKeepsRouter(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void chestNeighbourRefreshesAdjacent(GameTestHelper helper) {
		SharedGameTests.chestNeighbourRefreshesAdjacent(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void resetRecipeReturnsOnePerItem(GameTestHelper helper) {
		SharedGameTests.resetRecipeReturnsOnePerItem(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void updateTagCarriesNoTransitState(GameTestHelper helper) {
		SharedGameTests.updateTagCarriesNoTransitState(helper);
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 100)
	public static void creativeSourceFillsRFProvider(GameTestHelper helper) {
		SharedGameTests.creativeSourceFillsRFProvider(helper);
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 100)
	public static void creativeSourceFillsPowerJunction(GameTestHelper helper) {
		SharedGameTests.creativeSourceFillsPowerJunction(helper);
	}
	@GameTest(template = "logisticspipes:empty")
	public static void craftingTableExposesItemHandler(GameTestHelper helper) {
		BlockPos table = new BlockPos(1, 2, 2);
		helper.setBlock(table, LPBlocks.crafter.get());
		net.minecraftforge.items.IItemHandler handler = helper.getBlockEntity(table)
				.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, net.minecraft.core.Direction.UP).orElse(null);
		helper.assertTrue(handler != null, "crafting table has no item handler");
		ItemStack left = handler.insertItem(0, new ItemStack(Items.OAK_PLANKS, 3), false);
		helper.assertTrue(left.isEmpty(), "insert left " + left);
		helper.succeed();
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 200)
	public static void pipeDrawsPowerFromJunction(GameTestHelper helper) {
		SharedGameTests.pipeDrawsPowerFromJunction(helper);
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 200)
	public static void powerReachesPipeThroughTransport(GameTestHelper helper) {
		SharedGameTests.powerReachesPipeThroughTransport(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void solidBlocksNeedPickaxe(GameTestHelper helper) {
		SharedGameTests.solidBlocksNeedPickaxe(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void ordererDyeKeepsLinkAndColour(GameTestHelper helper) {
		SharedGameTests.ordererDyeKeepsLinkAndColour(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void recipeListFromLevel(GameTestHelper helper) {
		SharedGameTests.recipeListFromLevel(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void fluidPipesCraftable(GameTestHelper helper) {
		SharedGameTests.fluidPipesCraftable(helper, false);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void diskStacksToOne(GameTestHelper helper) {
		SharedGameTests.diskStacksToOne(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void powerProviderKeepsEnergyOnReload(GameTestHelper helper) {
		SharedGameTests.powerProviderKeepsEnergyOnReload(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void upgradeSaveLeavesNeighboursAlone(GameTestHelper helper) {
		SharedGameTests.upgradeSaveLeavesNeighboursAlone(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void creativeTabNameFromRegistry(GameTestHelper helper) {
		SharedGameTests.creativeTabNameFromRegistry(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void itemIdentifierKeepsComponents(GameTestHelper helper) {
		SharedGameTests.itemIdentifierKeepsComponents(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void fluidIdentifierKeepsTag(GameTestHelper helper) {
		CompoundTag custom = new CompoundTag();
		custom.putString("lp", "gametest");
		FluidStack tagged = new FluidStack(Fluids.WATER, 250, custom);
		FluidIdentifier ident = ForgeFluids.identify(tagged);
		helper.assertTrue(ident != ForgeFluids.identify(new FluidStack(Fluids.WATER, 250)), "tagged fluid identifies as plain water");
		helper.assertTrue(ident == ForgeFluids.identify(tagged.copy()), "tagged fluid copy gets a different identifier");
		FluidStack rebuilt = ForgeFluids.toStack(ident, 250);
		helper.assertTrue(tagged.isFluidStackIdentical(rebuilt), "rebuilt " + rebuilt.getTag() + " != " + tagged.getTag());
		FluidIdentifierStack container = SimpleServiceLocator.logisticsFluidManager
				.getFluidFromContainer(SimpleServiceLocator.logisticsFluidManager.getFluidContainer(new FluidIdentifierStack(ident, 250)));
		helper.assertTrue(container != null && container.getFluid() == ident, "fluid container changed the identifier");
		helper.succeed();
	}

	@GameTest(template = "logisticspipes:empty")
	public static void fluidSaveMatchesOtherLoaders(GameTestHelper helper) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		net.minecraft.core.HolderLookup.Provider registries = helper.getLevel().registryAccess();
		CompoundTag custom = new CompoundTag();
		custom.putString("lp", "gametest");
		FluidIdentifierStack lpFluid = ForgeFluids.fromStack(new FluidStack(Fluids.WATER, 1234, custom));
		CompoundTag shared = net.minecraft.nbt.TagParser.parseTag(
				"{Fluid:{id:\"minecraft:water\",amount:1234,components:{\"minecraft:custom_data\":{lp:\"gametest\"}}}}");

		LPFluidTank lpTank = new LPFluidTank(5000);
		lpTank.fill(lpFluid, true);
		CompoundTag lpTag = lpTank.writeToNBT(registries, new CompoundTag());
		helper.assertTrue(shared.equals(lpTag), "LP tank wrote " + lpTag + ", other loaders " + shared);
		FluidIdentifierStack readBack = new LPFluidTank(5000).readFromNBT(registries, shared).getFluid();
		helper.assertTrue(readBack != null && readBack.getFluid() == lpFluid.getFluid() && readBack.getAmount() == 1234, "LP tank read " + readBack);

		CompoundTag lpContainer = SimpleServiceLocator.logisticsFluidManager.getFluidContainer(lpFluid).getItem().tag;
		helper.assertTrue(shared.getCompound("Fluid").equals(lpContainer), "container data " + lpContainer + " != " + shared.getCompound("Fluid"));
		ItemStack oldItem = new ItemStack(LPItems.fluidContainer.get());
		oldItem.set(DataComponents.CUSTOM_DATA, CustomData.of(shared.getCompound("Fluid")));
		FluidIdentifierStack fromItem = SimpleServiceLocator.logisticsFluidManager
				.getFluidFromContainer(logisticspipes.utils.item.ItemIdentifierStack.getFromStack(oldItem));
		helper.assertTrue(fromItem != null && fromItem.getFluid() == lpFluid.getFluid() && fromItem.getAmount() == 1234,
				"container read as " + (fromItem == null ? null : fromItem.getFluid() + " x" + fromItem.getAmount()));

		FluidIdentifierStack[] lpCache = new FluidIdentifierStack[7];
		lpCache[2] = lpFluid.copy();
		lpCache[4] = ForgeFluids.fromStack(new FluidStack(Fluids.LAVA, 77));
		PipeFluidUpdate packet = new PipeFluidUpdate(0).setRenderCache(lpCache);
		packet.setPosX(3).setPosY(4).setPosZ(5);
		byte[] bytes = LPDataIOWrapper.collectData(packet::writeData);
		PipeFluidUpdate decoded = new PipeFluidUpdate(0);
		LPDataIOWrapper.provideData(bytes, decoded::readData);
		byte[] rewritten = LPDataIOWrapper.collectData(decoded::writeData);
		helper.assertTrue(java.util.Arrays.equals(bytes, rewritten), "PipeFluidUpdate round trip differs at " + java.util.Arrays.mismatch(bytes, rewritten));
		helper.succeed();
	}

	@GameTest(template = "logisticspipes:empty")
	public static void channelsSharedAcrossDimensions(GameTestHelper helper) {
		SharedGameTests.channelsSharedAcrossDimensions(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void commandsRunFromConsole(GameTestHelper helper) {
		SharedGameTests.commandsRunFromConsole(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void turtleConnectsOnRequest(GameTestHelper helper) {
		SharedGameTests.turtleConnectsOnRequest(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void storageDrawersHandlerMovesItems(GameTestHelper helper) {
		SharedGameTests.storageDrawersHandlerMovesItems(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void craftingChainBuildsSword(GameTestHelper helper) {
		SharedGameTests.craftingChainBuildsSword(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void craftingUsesStockFirst(GameTestHelper helper) {
		SharedGameTests.craftingUsesStockFirst(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void chassisCraftsTwoRecipesInOneMachine(GameTestHelper helper) {
		SharedGameTests.chassisCraftsTwoRecipesInOneMachine(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void craftingSendsToSatellite(GameTestHelper helper) {
		SharedGameTests.craftingSendsToSatellite(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingExtractsOneItemWithoutUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "", 64, 1);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingExtractsEightWithThreeItemUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:3}", 64, 8);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingExtractsOneStackWithSevenItemUpgrades(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:7}", 128, 64);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingExtractsTwoStacksWithStackUpgrade(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "{index:0,id:\"logisticspipes:upgrade_item_extraction\",count:7},{index:1,id:\"logisticspipes:upgrade_item_stack_extraction\",count:1}", 128, 128);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingMk2ExtractsOneStack(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "pipe_crafting_mk2", "", 64, 64);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingMk3ExtractsTwoStacks(GameTestHelper helper) {
		SharedGameTests.craftingExtractsPerAction(helper, "pipe_crafting_mk3", "", 128, 128);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingMk3BuffersWhileMachineFull(GameTestHelper helper) {
		SharedGameTests.craftingMk3BuffersWhileMachineFull(helper);
	}

	@GameTest(template = "logisticspipes:station")
	public static void craftingMk2Mk3RecipesOffByDefault(GameTestHelper helper) {
		SharedGameTests.craftingMk2Mk3RecipesOffByDefault(helper);
	}

	@GameTest(template = "logisticspipes:station")
	public static void classicBetaRecipesFollowConfig(GameTestHelper helper) {
		SharedGameTests.classicBetaRecipesFollowConfig(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void craftingCleanupEmptiesMachine(GameTestHelper helper) {
		SharedGameTests.craftingCleanupEmptiesMachine(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void fluidExtractorFeedsSink(GameTestHelper helper) {
		SharedGameTests.fluidExtractorFeedsSink(helper, ForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void fluidRequestPipeGetsFluid(GameTestHelper helper) {
		SharedGameTests.fluidRequestPipeGetsFluid(helper, ForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void craftingSendsFluidToSatellite(GameTestHelper helper) {
		SharedGameTests.craftingSendsFluidToSatellite(helper, ForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 6000)
	public static void fluidSupplierFillsTank(GameTestHelper helper) {
		SharedGameTests.fluidSupplierFillsTank(helper, ForgeTestTanks.INSTANCE);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void quickSortEmptiesJunkByPriority(GameTestHelper helper) {
		SharedGameTests.quickSortEmptiesJunkByPriority(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void enchantedGearSortsTerminusFirst(GameTestHelper helper) {
		SharedGameTests.enchantedGearSortsTerminusFirst(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void firewallBlacklistStopsGold(GameTestHelper helper) {
		SharedGameTests.firewallBlacklistStopsGold(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void firewallWhitelistPassesOnlyGold(GameTestHelper helper) {
		SharedGameTests.firewallWhitelistPassesOnlyGold(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void providerExclusionKeepsGold(GameTestHelper helper) {
		SharedGameTests.providerExclusionKeepsGold(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void connectorsBridgeSeparateNetworks(GameTestHelper helper) {
		SharedGameTests.connectorsBridgeSeparateNetworks(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void programCompilerResearchesCompilesAndFlashes(GameTestHelper helper) {
		SharedGameTests.programCompilerResearchesCompilesAndFlashes(helper);
	}

	@GameTest(template = "logisticspipes:long", timeoutTicks = 400)
	public static void routedPipeNeededEveryFiftyBlocks(GameTestHelper helper) {
		SharedGameTests.routedPipeNeededEveryFiftyBlocks(helper);
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 3000)
	public static void everyPipeSurvivesColdLoad(GameTestHelper helper) {
		SharedGameTests.everyPipeSurvivesColdLoad(helper);
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 3000)
	public static void everyPipeSurvivesRestart(GameTestHelper helper) {
		SharedGameTests.everyPipeSurvivesRestart(helper);
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 300)
	public static void everyTubeSurvivesColdLoad(GameTestHelper helper) {
		SharedGameTests.everyTubeSurvivesColdLoad(helper);
	}

	@GameTest(template = "logisticspipes:empty", timeoutTicks = 300)
	public static void tubeSubBlockBreakDropsTube(GameTestHelper helper) {
		SharedGameTests.tubeSubBlockBreakDropsTube(helper);
	}

	@GameTest(template = "logisticspipes:empty")
	public static void pipePlacementRespectsMobs(GameTestHelper helper) {
		SharedGameTests.pipePlacementRespectsMobs(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 600)
	public static void lateStartingPipeIsNoticed(GameTestHelper helper) {
		SharedGameTests.lateStartingPipeIsNoticed(helper);
	}

	@GameTest(template = "logisticspipes:station", timeoutTicks = 3000)
	public static void ordererRequestUsesPacketDimension(GameTestHelper helper) {
		SharedGameTests.ordererRequestUsesPacketDimension(helper);
	}
}
