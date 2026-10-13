package logisticspipes.proxy;

import logisticspipes.platform.CompatPlatform;

public class SpecialInventoryHandlerManager {

	public static void load() {

		CompatPlatform.INSTANCE.loadInventoryHandlers();

		// BuildCraft inventory handler removed — no 1.20.1 port exists.

		// Charset has no 1.20.1 port — removed
	}

}
