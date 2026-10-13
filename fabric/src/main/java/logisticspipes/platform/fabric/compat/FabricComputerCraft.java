package logisticspipes.platform.fabric.compat;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;

import dan200.computercraft.api.peripheral.IPeripheral;

import logisticspipes.LPConstants;
import logisticspipes.proxy.cc.CCProxy;

public final class FabricComputerCraft {

	public static final BlockApiLookup<IPeripheral, Direction> PERIPHERAL = BlockApiLookup.get(
			ResourceLocation.fromNamespaceAndPath(LPConstants.computerCraftModID, "peripheral"), IPeripheral.class, Direction.class);

	private FabricComputerCraft() {}

	public static void register() {
		PERIPHERAL.registerForBlockEntities(CCProxy::createPeripheral, CCProxy.peripheralTypes().toArray(BlockEntityType[]::new));
	}
}
