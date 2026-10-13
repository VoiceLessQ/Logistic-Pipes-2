package logisticspipes.platform.fabric;

import net.fabricmc.api.DedicatedServerModInitializer;

import logisticspipes.platform.fabric.event.FabricCommonEvents;

public final class FabricLogisticsPipesServer implements DedicatedServerModInitializer {

	@Override
	public void onInitializeServer() {
		FabricCommonEvents.setup();
	}
}
