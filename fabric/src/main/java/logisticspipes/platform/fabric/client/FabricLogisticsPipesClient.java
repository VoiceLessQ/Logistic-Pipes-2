package logisticspipes.platform.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

import logisticspipes.platform.fabric.event.FabricCommonEvents;

public final class FabricLogisticsPipesClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		FabricClientNetworking.register();
		FabricClientEvents.registerModBus();
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> FabricCommonEvents.setup());
	}
}
