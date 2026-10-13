package logisticspipes.platform.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

import logisticspipes.LPConstants;
import logisticspipes.LogisticsPipes;
import logisticspipes.platform.PlatformHelper;

@Mod(LPConstants.LP_MOD_ID)
public final class NeoForgeLogisticsPipes {

	public NeoForgeLogisticsPipes(IEventBus modEventBus, ModContainer modContainer) {
		modContainer.registerConfig(ModConfig.Type.COMMON, NeoForgeConfigPlatform.SPEC);
		modEventBus.addListener(NeoForgeConfigPlatform::onReload);
		LogisticsPipes mod = new LogisticsPipes();
		NeoForgeRegistryPlatform.registerAll(modEventBus);
		modEventBus.addListener(NeoForgeCapabilities::register);

		NeoForgeCommonEvents.register(modEventBus, mod);
		modEventBus.addListener(NeoForgeNetworkPlatform::onRegisterPayloads);
		if (PlatformHelper.INSTANCE.isClient()) {
			logisticspipes.platform.neoforge.client.NeoForgeClientEvents.registerModBus(modEventBus);
		}
	}
}
