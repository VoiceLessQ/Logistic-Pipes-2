package logisticspipes.platform.fabric;

import net.fabricmc.api.ModInitializer;

import logisticspipes.LogisticsPipes;
import logisticspipes.platform.fabric.event.FabricCommonEvents;
import logisticspipes.platform.fabric.transfer.FabricTransfer;

public final class FabricLogisticsPipes implements ModInitializer {

	@Override
	public void onInitialize() {
		FabricConfigPlatform.register();
		LogisticsPipes mod = new LogisticsPipes();
		FabricRegistryPlatform.registerAll();
		FabricTransfer.register();
		FabricNetworkPlatform.registerPayloads();
		FabricPlatformHelper.trackServer();
		FabricCommonEvents.register(mod);
	}
}
