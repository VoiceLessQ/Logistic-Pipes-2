package logisticspipes.platform.neoforge;

import net.minecraft.world.level.block.entity.BlockEntityType;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import dan200.computercraft.api.peripheral.PeripheralCapability;

import logisticspipes.LPConstants;
import logisticspipes.LPRegistries;
import logisticspipes.pipes.basic.ItemInsertionHandler;
import logisticspipes.proxy.cc.CCProxy;

public final class NeoForgeCapabilities {

	private NeoForgeCapabilities() {}

	public static void register(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LPRegistries.BE_PIPE.get(), (be, side) -> {
			ItemInsertionHandler handler = be.getItemHandlerForSide(side);
			return handler == null ? null : new NeoForgePipeItemHandler(handler);
		});
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, LPRegistries.BE_PIPE.get(),
				(be, side) -> NeoForgePipeFluidHandler.forPipe(be, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, LPRegistries.BE_POWER_PROVIDER_RF.get(),
				(be, side) -> new NeoForgeEnergyStorage(be.getEnergyInterface()));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, LPRegistries.BE_POWER_JUNCTION.get(),
				(be, side) -> new NeoForgeEnergyStorage(be.getEnergyInterface()));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LPRegistries.BE_CRAFTING_TABLE.get(),
				(be, side) -> new InvWrapper(be));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, LPRegistries.BE_CREATIVE_POWER_SOURCE.get(),
				(be, side) -> new NeoForgeEnergyStorage(be));
		if (ModList.get().isLoaded(LPConstants.computerCraftModID)) {
			for (BlockEntityType<?> type : CCProxy.peripheralTypes()) {
				event.registerBlockEntity(PeripheralCapability.get(), type, CCProxy::createPeripheral);
			}
		}
	}
}
