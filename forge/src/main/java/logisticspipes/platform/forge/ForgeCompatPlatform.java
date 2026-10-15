package logisticspipes.platform.forge;

import logisticspipes.platform.CompatPlatform;
import network.rs485.logisticspipes.proxy.StorageDrawersProxy;

public final class ForgeCompatPlatform implements CompatPlatform {

	@Override
	public void loadProxies() { }

	@Override
	public void loadInventoryHandlers() {
		StorageDrawersProxy.INSTANCE.registerInventoryHandler();
	}

	@Override
	public void loadTankHandlers() { }
}
