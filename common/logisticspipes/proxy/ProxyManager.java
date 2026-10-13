package logisticspipes.proxy;

import logisticspipes.LPConstants;
import logisticspipes.proxy.cc.CCProxy;
import logisticspipes.proxy.ccl.CCLProxy;
import logisticspipes.proxy.enderchest.EnderStorageProxy;
import logisticspipes.utils.ModStatusHelper;

public class ProxyManager {

	public static void load() {
		// TODO(1.20.1): CCL is now LP's own built-in impl — bypass legacy ASM wrapper so
		// callers receive real LPRenderStateImpl/LPModel3DImpl instances instead of proxy wrappers.
		SimpleServiceLocator.setCCLProxy(new CCLProxy());

		SimpleServiceLocator.setConfigToolHandler(new ConfigToolHandler());
		SimpleServiceLocator.configToolHandler.registerWrapper();

		SimpleServiceLocator.setPowerProxy(new PowerProxy());

		if (ModStatusHelper.isModLoaded(LPConstants.computerCraftModID)) {
			SimpleServiceLocator.setCCProxy(new CCProxy());
		}
		if (ModStatusHelper.isModLoaded(LPConstants.enderStorageModID)) {
			SimpleServiceLocator.setEnderStorageProxy(new EnderStorageProxy());
		}
	}
}
