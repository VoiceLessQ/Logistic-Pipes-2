package logisticspipes.platform.forge;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

import thedarkcolour.kotlinforforge.KotlinModLoadingContext;

import logisticspipes.LPConstants;
import logisticspipes.LogisticsPipes;
import logisticspipes.platform.PlatformHelper;

@Mod(LPConstants.LP_MOD_ID)
public final class ForgeLogisticsPipes {

	public ForgeLogisticsPipes() {
		IEventBus modEventBus = KotlinModLoadingContext.Companion.get().getKEventBus();
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ForgeConfigPlatform.SPEC);
		modEventBus.addListener(ForgeConfigPlatform::onReload);
		LogisticsPipes mod = new LogisticsPipes();
		ForgeRegistryPlatform.registerAll(modEventBus);
		MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.level.block.entity.BlockEntity.class, ForgeBlockCapabilities::attach);

		ForgeCommonEvents.register(modEventBus, mod);
		ForgeNetworkPlatform.register();
		if (PlatformHelper.INSTANCE.isClient()) {
			logisticspipes.platform.forge.client.ForgeClientEvents.registerModBus(modEventBus);
		}
	}
}
