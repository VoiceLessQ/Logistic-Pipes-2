package logisticspipes.proxy;

import static logisticspipes.LPConstants.appliedenergisticsModID;

import logisticspipes.proxy.specialinventoryhandler.AEInterfaceInventoryHandler;
import logisticspipes.utils.ModStatusHelper;
import network.rs485.logisticspipes.proxy.StorageDrawersProxy;

public class SpecialInventoryHandlerManager {

	public static void load() {

		if (ModStatusHelper.isModLoaded(appliedenergisticsModID)) {
			SimpleServiceLocator.inventoryUtilFactory.registerHandler(new AEInterfaceInventoryHandler());
		}

		// BuildCraft inventory handler removed — no 1.20.1 port exists.

		StorageDrawersProxy.INSTANCE.registerInventoryHandler();

		// Charset has no 1.20.1 port — removed
	}

}
