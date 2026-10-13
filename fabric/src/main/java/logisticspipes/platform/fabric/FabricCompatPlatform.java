package logisticspipes.platform.fabric;

import logisticspipes.LPConstants;
import logisticspipes.platform.CompatPlatform;
import logisticspipes.proxy.SimpleServiceLocator;
import logisticspipes.proxy.cc.CCProxy;
import logisticspipes.utils.ModStatusHelper;
import network.rs485.logisticspipes.proxy.StorageDrawersProxy;

public final class FabricCompatPlatform implements CompatPlatform {

	@Override
	public void loadProxies() {
		if (ModStatusHelper.isModLoaded(LPConstants.computerCraftModID)) {
			SimpleServiceLocator.setCCProxy(new CCProxy());
		}
	}

	@Override
	public void loadInventoryHandlers() {
		StorageDrawersProxy.INSTANCE.registerInventoryHandler();
	}

	@Override
	public void loadTankHandlers() { }
}
