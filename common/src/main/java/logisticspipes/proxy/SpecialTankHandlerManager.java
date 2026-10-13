package logisticspipes.proxy;

import logisticspipes.platform.CompatPlatform;

public class SpecialTankHandlerManager {

	public static void load() {
		// BuildCraft tank handler removed: no 1.21.1 port exists.
		CompatPlatform.INSTANCE.loadTankHandlers();
	}
}
