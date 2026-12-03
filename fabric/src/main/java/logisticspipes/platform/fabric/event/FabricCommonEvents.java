package logisticspipes.platform.fabric.event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.RepositorySource;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import logisticspipes.LogisticsPipes;
import logisticspipes.datafixer.LPDataFixer;
import logisticspipes.platform.PlatformHelper;

public final class FabricCommonEvents {

	private static FabricCommonEvents instance;

	private final LogisticsPipes mod;
	private boolean setupDone = false;

	private FabricCommonEvents(LogisticsPipes mod) {
		this.mod = mod;
	}

	public static void register(LogisticsPipes mod) {
		FabricCommonEvents glue = new FabricCommonEvents(mod);
		instance = glue;
		ServerLifecycleEvents.SERVER_STARTING.register(glue::onServerAboutToStart);
		ServerLifecycleEvents.SERVER_STOPPING.register(glue::onServerStopping);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> mod.registerCommands(dispatcher));
	}

	public static void setup() {
		if (instance != null) instance.runSetup();
	}

	private void runSetup() {
		if (setupDone) return;
		setupDone = true;
		mod.preInit();
		List<Runnable> work = new ArrayList<>();
		if (PlatformHelper.INSTANCE.isClient()) {
			work.add(() -> logisticspipes.platform.fabric.client.FabricClientEvents.registerGameBus());
		}
		mod.commonSetup(work::add);
		FabricGameEvents.register();
		work.forEach(Runnable::run);
		mod.postInit();
	}

	private void onServerAboutToStart(MinecraftServer server) {
		runSetup();
		mod.onServerAboutToStart();
	}

	private void onServerStopping(MinecraftServer server) {
		mod.onServerStopping();
	}

	public static void addServerDataPackFinders(Consumer<RepositorySource> sources) {
		sources.accept(LogisticsPipes::loadRecipePack);
	}

	public static void onChunkDataLoad(java.util.List<CompoundTag> blockEntities) {
		LPDataFixer.INSTANCE.onChunkLoad(blockEntities);
	}
}
