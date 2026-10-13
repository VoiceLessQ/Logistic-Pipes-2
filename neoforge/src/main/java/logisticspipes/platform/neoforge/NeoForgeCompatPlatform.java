package logisticspipes.platform.neoforge;

import static logisticspipes.LPConstants.appliedenergisticsModID;

import logisticspipes.LPConstants;
import logisticspipes.platform.CompatPlatform;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.proxy.cc.CCProxy;
import logisticspipes.proxy.enderchest.EnderStorageProxy;
import logisticspipes.proxy.specialinventoryhandler.AEInterfaceInventoryHandler;
import logisticspipes.proxy.specialtankhandler.AETankHandler;
import logisticspipes.utils.ModStatusHelper;
import network.rs485.logisticspipes.proxy.StorageDrawersProxy;

public final class NeoForgeCompatPlatform implements CompatPlatform {

	@Override
	public void loadProxies() {
		if (ModStatusHelper.isModLoaded(LPConstants.computerCraftModID)) {
			SimpleServiceLocator.setCCProxy(new CCProxy());
		}
		if (ModStatusHelper.isModLoaded(LPConstants.enderStorageModID)) {
			SimpleServiceLocator.setEnderStorageProxy(new EnderStorageProxy());
		}
	}

	@Override
	public void loadInventoryHandlers() {
		if (ModStatusHelper.isModLoaded(appliedenergisticsModID)) {
			SimpleServiceLocator.inventoryUtilFactory.registerHandler(new AEInterfaceInventoryHandler());
		}
		StorageDrawersProxy.INSTANCE.registerInventoryHandler();
	}

	@Override
	public void loadTankHandlers() {
		if (ModStatusHelper.isModLoaded(appliedenergisticsModID)) {
			SimpleServiceLocator.specialTankHandler.registerHandler(new AETankHandler());
		}
	}
}
