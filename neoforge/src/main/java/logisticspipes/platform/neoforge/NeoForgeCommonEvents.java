package logisticspipes.platform.neoforge;

import java.util.function.Consumer;

import net.minecraft.server.packs.PackType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import logisticspipes.LPConstants;
import logisticspipes.LogisticsPipes;
import logisticspipes.datafixer.LPDataFixer;
import logisticspipes.platform.PlatformHelper;
import network.rs485.logisticspipes.compat.TheOneProbeIntegration;

/** NeoForge mod-bus setup and server lifecycle subscriptions; the logic lives in {@link LogisticsPipes}. */
public final class NeoForgeCommonEvents {

	private final LogisticsPipes mod;
	private Consumer<ServerStartedEvent> minecraftTestStartMethod = null;

	private NeoForgeCommonEvents(LogisticsPipes mod) {
		this.mod = mod;
	}

	/** Called from the mod constructor. */
	public static void register(IEventBus modEventBus, LogisticsPipes mod) {
		NeoForgeCommonEvents glue = new NeoForgeCommonEvents(mod);
		modEventBus.addListener(glue::preInit);
		modEventBus.addListener(glue::commonSetup);
		modEventBus.addListener(glue::postInit);
		modEventBus.addListener(glue::onAddPackFinders);
		NeoForge.EVENT_BUS.register(glue);
	}

	// ── Mod bus ──────────────────────────────────────────────────────────────

	private void preInit(FMLCommonSetupEvent event) {
		mod.preInit();
		if (ModList.get().isLoaded(LPConstants.theOneProbeModID)) {
			InterModComms.sendTo(LPConstants.theOneProbeModID, "getTheOneProbe",
					TheOneProbeIntegration::new);
		}
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		if (PlatformHelper.INSTANCE.isClient()) {
			event.enqueueWork(() -> logisticspipes.platform.neoforge.client.NeoForgeClientEvents.registerGameBus());
		}
		mod.commonSetup(event::enqueueWork);
		NeoForgeGameEvents.register();
		if (LogisticsPipes.isTesting()) {
			registerTestHarness();
		}
	}

	private void postInit(FMLLoadCompleteEvent event) {
		mod.postInit();
	}

	private void onAddPackFinders(AddPackFindersEvent event) {
		if (event.getPackType() != PackType.SERVER_DATA) return;
		event.addRepositorySource(LogisticsPipes::loadRecipePack);
	}

	// Dev-only in-game test harness (src/test/kotlin integration, not wired into the build).
	private void registerTestHarness() {
		final Class<?> testClass;
		try {
			testClass = Class.forName("network.rs485.logisticspipes.integration.MinecraftTest");
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Error loading minecraft test class", e);
		}
		try {
			final Object minecraftTestInstance = testClass.getDeclaredField("INSTANCE").get(null);
			final java.lang.reflect.Method serverStartMethod = testClass
					.getDeclaredMethod("serverStart", ServerStartedEvent.class);
			minecraftTestStartMethod = (ServerStartedEvent serverStartedEvent) -> {
				try {
					serverStartMethod.invoke(minecraftTestInstance, serverStartedEvent);
				} catch (ReflectiveOperationException e) {
					throw new RuntimeException("Could not run server started hook in " + minecraftTestInstance, e);
				}
			};
			NeoForge.EVENT_BUS.register(minecraftTestInstance);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Error accessing minecraft test instance", e);
		}
	}

	// ── Game bus ─────────────────────────────────────────────────────────────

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

	@SubscribeEvent
	public void onServerStarted(ServerStartedEvent event) {
		if (minecraftTestStartMethod != null) minecraftTestStartMethod.accept(event);
	}
}
