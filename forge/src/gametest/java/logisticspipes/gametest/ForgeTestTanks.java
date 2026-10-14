package logisticspipes.gametest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public final class ForgeTestTanks implements TestTanks {

	public static final ForgeTestTanks INSTANCE = new ForgeTestTanks();

	private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("logisticspipes_gametest", "test_tank");

	private static final Map<BlockPos, FluidTank> TANKS = new ConcurrentHashMap<>();

	static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
		BlockEntity be = event.getObject();
		if (be.getType() != BlockEntityType.ENCHANTING_TABLE) return;
		event.addCapability(ID, new ICapabilityProvider() {
			@Override
			public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
				if (cap != ForgeCapabilities.FLUID_HANDLER) return LazyOptional.empty();
				return LazyOptional.of(() -> tank(be.getBlockPos())).cast();
			}
		});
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
		return stack.getFluid() == Fluids.WATER ? stack.getAmount() : 0;
	}
}
