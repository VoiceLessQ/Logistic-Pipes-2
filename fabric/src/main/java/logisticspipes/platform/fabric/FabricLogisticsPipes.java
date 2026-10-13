package logisticspipes.platform.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import logisticspipes.LPConstants;
import logisticspipes.LogisticsPipes;
import logisticspipes.platform.fabric.compat.FabricComputerCraft;
import logisticspipes.platform.fabric.event.FabricCommonEvents;
import logisticspipes.platform.fabric.transfer.FabricTransfer;

public final class FabricLogisticsPipes implements ModInitializer {

	@Override
	public void onInitialize() {
		FabricConfigPlatform.register();
		LogisticsPipes mod = new LogisticsPipes();
		FabricRegistryPlatform.registerAll();
		FabricTransfer.register();
		if (FabricLoader.getInstance().isModLoaded(LPConstants.computerCraftModID)) {
			FabricComputerCraft.register();
		}
		FabricNetworkPlatform.registerPayloads();
		FabricPlatformHelper.trackServer();
		FabricCommonEvents.register(mod);
	}
}
