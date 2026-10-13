package logisticspipes.platform.fabric.transfer;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;

import team.reborn.energy.api.EnergyStorage;

import logisticspipes.LPRegistries;

public final class FabricTransfer {

	private FabricTransfer() {}

	public static void register() {
		ItemStorage.SIDED.registerForBlockEntity(FabricPipeItemStorage::forPipe, LPRegistries.BE_PIPE.get());
		FluidStorage.SIDED.registerForBlockEntity(FabricPipeFluidStorage::forPipe, LPRegistries.BE_PIPE.get());
		EnergyStorage.SIDED.registerForBlockEntity((be, side) -> new FabricEnergyStorage(be.getEnergyInterface()),
				LPRegistries.BE_POWER_PROVIDER_RF.get());
		EnergyStorage.SIDED.registerForBlockEntity((be, side) -> new FabricEnergyStorage(be.getEnergyInterface()),
				LPRegistries.BE_POWER_JUNCTION.get());
		ItemStorage.SIDED.registerForBlockEntity((be, side) -> InventoryStorage.of(be, null), LPRegistries.BE_CRAFTING_TABLE.get());
		EnergyStorage.SIDED.registerForBlockEntity((be, side) -> new FabricEnergyStorage(be), LPRegistries.BE_CREATIVE_POWER_SOURCE.get());
	}
}
