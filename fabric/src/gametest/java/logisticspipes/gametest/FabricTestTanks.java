package logisticspipes.gametest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluids;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;

public final class FabricTestTanks implements TestTanks, ModInitializer {

	public static final FabricTestTanks INSTANCE = new FabricTestTanks();

	private static final long PER_MB = FluidConstants.BUCKET / 1000;

	private static final Map<BlockPos, SingleFluidStorage> TANKS = new ConcurrentHashMap<>();

	@Override
	public void onInitialize() {
		FluidStorage.SIDED.registerForBlockEntity((be, side) -> tank(be.getBlockPos()), BlockEntityType.ENCHANTING_TABLE);
	}

	private static SingleFluidStorage tank(BlockPos pos) {
		return TANKS.computeIfAbsent(pos.immutable(), p -> SingleFluidStorage.withFixedCapacity(4 * FluidConstants.BUCKET, () -> {}));
	}

	@Override
	public void fillWater(GameTestHelper helper, BlockPos pos, int amount) {
		SingleFluidStorage tank = tank(helper.absolutePos(pos));
		tank.variant = FluidVariant.of(Fluids.WATER);
		tank.amount = amount * PER_MB;
	}

	@Override
	public int water(GameTestHelper helper, BlockPos pos) {
		SingleFluidStorage tank = tank(helper.absolutePos(pos));
		return tank.variant.isOf(Fluids.WATER) ? (int) (tank.amount / PER_MB) : 0;
	}
}
