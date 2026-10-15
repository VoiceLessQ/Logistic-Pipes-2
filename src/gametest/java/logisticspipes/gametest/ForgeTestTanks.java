package logisticspipes.gametest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;

import logisticspipes.LPConstants;

/** Test-only fluid tank on enchanting tables; registered by the test, KFF does not run @EventBusSubscriber. */
public final class ForgeTestTanks {

	private static final Map<BlockPos, FluidTank> TANKS = new ConcurrentHashMap<>();

	private static final AtomicBoolean REGISTERED = new AtomicBoolean();

	private ForgeTestTanks() {}

	public static void register() {
		if (REGISTERED.compareAndSet(false, true)) MinecraftForge.EVENT_BUS.register(ForgeTestTanks.class);
	}

	@SubscribeEvent
	public static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
		if (!(event.getObject() instanceof EnchantmentTableBlockEntity table)) return;
		event.addCapability(new ResourceLocation(LPConstants.LP_MOD_ID, "test_tank"), new ICapabilityProvider() {
			@Override
			public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
				if (cap != ForgeCapabilities.FLUID_HANDLER) return LazyOptional.empty();
				return LazyOptional.of(() -> tank(table.getBlockPos())).cast();
			}
		});
	}

	private static FluidTank tank(BlockPos pos) {
		return TANKS.computeIfAbsent(pos.immutable(), p -> new FluidTank(4000));
	}

	public static void fillWater(GameTestHelper helper, BlockPos pos, int amount) {
		tank(helper.absolutePos(pos)).setFluid(new FluidStack(Fluids.WATER, amount));
	}

	public static int water(GameTestHelper helper, BlockPos pos) {
		FluidStack stack = tank(helper.absolutePos(pos)).getFluid();
		return stack.getFluid() == Fluids.WATER ? stack.getAmount() : 0;
	}
}
