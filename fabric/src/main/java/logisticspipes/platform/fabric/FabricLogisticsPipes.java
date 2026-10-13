package logisticspipes.platform.fabric;

import net.fabricmc.api.ModInitializer;

import logisticspipes.LogisticsPipes;

public final class FabricLogisticsPipes implements ModInitializer {

	@Override
	public void onInitialize() {
		FabricConfigPlatform.register();
		new LogisticsPipes();
		FabricRegistryPlatform.registerAll();
		FabricNetworkPlatform.registerPayloads();
		FabricPlatformHelper.trackServer();
	}
}
