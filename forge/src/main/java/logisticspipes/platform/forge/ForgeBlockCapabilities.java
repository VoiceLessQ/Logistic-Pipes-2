package logisticspipes.platform.forge;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.items.wrapper.InvWrapper;

import logisticspipes.LPConstants;
import logisticspipes.LPRegistries;
import logisticspipes.blocks.crafting.LogisticsCraftingTableTileEntity;
import logisticspipes.blocks.powertile.CreativePowerSourceTileEntity;
import logisticspipes.blocks.powertile.LogisticsPowerJunctionTileEntity;
import logisticspipes.blocks.powertile.LogisticsRFPowerProviderTileEntity;
import logisticspipes.pipes.basic.ItemInsertionHandler;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;

public final class ForgeBlockCapabilities {

	private static final ResourceLocation KEY = ResourceLocation.fromNamespaceAndPath(LPConstants.LP_MOD_ID, "handlers");
	private static final Map<BlockEntity, Provider> PROVIDERS = Collections.synchronizedMap(new WeakHashMap<>());

	private ForgeBlockCapabilities() {}

	static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
		BlockEntity be = event.getObject();
		if (!isLPType(be.getType())) return;
		Provider provider = new Provider(be);
		event.addCapability(KEY, provider);
		event.addListener(provider::invalidate);
		PROVIDERS.put(be, provider);
	}

	static void invalidate(Level level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		Provider provider = be == null ? null : PROVIDERS.get(be);
		if (provider != null) provider.invalidate();
	}

	@Nullable
	static <T> T get(Level level, BlockPos pos, Capability<T> cap, @Nullable Direction side) {
		BlockEntity be = level.getBlockEntity(pos);
		return be == null ? null : be.getCapability(cap, side).orElse(null);
	}

	private static boolean isLPType(BlockEntityType<?> type) {
		return type == LPRegistries.BE_PIPE.get()
				|| type == LPRegistries.BE_POWER_PROVIDER_RF.get()
				|| type == LPRegistries.BE_POWER_JUNCTION.get()
				|| type == LPRegistries.BE_CRAFTING_TABLE.get()
				|| type == LPRegistries.BE_CREATIVE_POWER_SOURCE.get();
	}

	@Nullable
	private static Object create(BlockEntity be, Capability<?> cap, @Nullable Direction side) {
		if (be instanceof LogisticsTileGenericPipe pipe) {
			if (cap == ForgeCapabilities.ITEM_HANDLER) {
				ItemInsertionHandler handler = pipe.getItemHandlerForSide(side);
				return handler == null ? null : new ForgePipeItemHandler(handler);
			}
			if (cap == ForgeCapabilities.FLUID_HANDLER) {
				return ForgePipeFluidHandler.forPipe(pipe, side);
			}
			return null;
		}
		if (cap == ForgeCapabilities.ENERGY) {
			if (be instanceof LogisticsRFPowerProviderTileEntity provider) return new ForgeEnergyStorage(provider.getEnergyInterface());
			if (be instanceof LogisticsPowerJunctionTileEntity junction) return new ForgeEnergyStorage(junction.getEnergyInterface());
			if (be instanceof CreativePowerSourceTileEntity creative) return new ForgeEnergyStorage(creative);
		}
		if (cap == ForgeCapabilities.ITEM_HANDLER && be instanceof LogisticsCraftingTableTileEntity table) {
			return new InvWrapper(table);
		}
		return null;
	}

	private static final class Provider implements ICapabilityProvider {

		private static final int NO_SIDE = Direction.values().length;

		private final BlockEntity be;
		private final Map<Capability<?>, LazyOptional<?>[]> cache = new ConcurrentHashMap<>();

		Provider(BlockEntity be) {
			this.be = be;
		}

		@Nonnull
		@Override
		public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
			LazyOptional<?>[] sides = cache.computeIfAbsent(cap, c -> new LazyOptional<?>[NO_SIDE + 1]);
			int index = side == null ? NO_SIDE : side.ordinal();
			LazyOptional<?> optional = sides[index];
			if (optional == null) {
				Object handler = create(be, cap, side);
				optional = handler == null ? LazyOptional.empty() : LazyOptional.of(() -> handler);
				sides[index] = optional;
			}
			return optional.cast();
		}

		void invalidate() {
			cache.values().forEach(sides -> {
				for (LazyOptional<?> optional : sides) {
					if (optional != null) optional.invalidate();
				}
			});
			cache.clear();
		}
	}
}
