package logisticspipes.platform.forge;

import net.minecraft.server.packs.PackType;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.level.ChunkDataEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;

import logisticspipes.LogisticsPipes;
import logisticspipes.datafixer.LPDataFixer;
import logisticspipes.platform.PlatformHelper;

public final class ForgeCommonEvents {

	private final LogisticsPipes mod;

	private ForgeCommonEvents(LogisticsPipes mod) {
		this.mod = mod;
	}

	public static void register(IEventBus modEventBus, LogisticsPipes mod) {
		ForgeCommonEvents glue = new ForgeCommonEvents(mod);
		modEventBus.addListener(glue::commonSetup);
		modEventBus.addListener(glue::postInit);
		modEventBus.addListener(glue::onAddPackFinders);
		MinecraftForge.EVENT_BUS.register(glue);
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		mod.preInit();
		if (PlatformHelper.INSTANCE.isClient()) {
			event.enqueueWork(() -> logisticspipes.platform.forge.client.ForgeClientEvents.registerGameBus());
		}
		mod.commonSetup(event::enqueueWork);
		ForgeGameEvents.register();
	}

	private void postInit(FMLLoadCompleteEvent event) {
		mod.postInit();
	}

	private void onAddPackFinders(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.SERVER_DATA) return;
		event.addRepositorySource(LogisticsPipes::loadRecipePack);
	}

	@SubscribeEvent
	public void onChunkDataLoad(ChunkDataEvent.Load event) {
		LPDataFixer.INSTANCE.onChunkLoad(event.getData().blockEntities());
	}

	@SubscribeEvent
	public void onServerAboutToStart(ServerAboutToStartEvent event) {
		mod.onServerAboutToStart();
	}

	@SubscribeEvent
	public void onServerStopping(ServerStoppingEvent event) {
		mod.onServerStopping();
	}

	@SubscribeEvent
	public void onRegisterCommands(RegisterCommandsEvent event) {
		mod.registerCommands(event.getDispatcher());
	}
}
