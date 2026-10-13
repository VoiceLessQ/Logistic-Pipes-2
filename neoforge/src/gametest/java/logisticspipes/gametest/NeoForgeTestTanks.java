package logisticspipes.gametest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluids;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import logisticspipes.LPConstants;

@EventBusSubscriber(modid = LPConstants.LP_MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class NeoForgeTestTanks implements TestTanks {

	public static final NeoForgeTestTanks INSTANCE = new NeoForgeTestTanks();

	private static final Map<BlockPos, FluidTank> TANKS = new ConcurrentHashMap<>();

	@SubscribeEvent
	public static void register(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BlockEntityType.ENCHANTING_TABLE, (be, side) -> tank(be.getBlockPos()));
	}

	private static FluidTank tank(BlockPos pos) {
		return TANKS.computeIfAbsent(pos.immutable(), p -> new FluidTank(4000));
	}

	@Override
	public void fillWater(GameTestHelper helper, BlockPos pos, int amount) {
		tank(helper.absolutePos(pos)).setFluid(new FluidStack(Fluids.WATER, amount));
	}

	@Override
	public int water(GameTestHelper helper, BlockPos pos) {
		FluidStack stack = tank(helper.absolutePos(pos)).getFluid();
		return stack.is(Fluids.WATER) ? stack.getAmount() : 0;
	}
}
