package logisticspipes.platform.neoforge;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import logisticspipes.config.Configs;
import logisticspipes.config.Configs.PowerSourceMode;
import logisticspipes.platform.ConfigPlatform;
import static logisticspipes.config.Configs.CATEGORY_MULTITHREAD;
import static logisticspipes.config.Configs.CATEGORY_PERFORMANCE;

//@formatter:off
//CHECKSTYLE:OFF

public class NeoForgeConfigPlatform implements ConfigPlatform {

	// ── ModConfigSpec ────────────────────────────────────────────────────────
	public static final ModConfigSpec SPEC;

	// Value holders (package-private, read in load())
	static final ModConfigSpec.IntValue     DETECTION_LENGTH_V;
	static final ModConfigSpec.IntValue     DETECTION_COUNT_V;
	static final ModConfigSpec.IntValue     DETECTION_FREQUENCY_V;
	static final ModConfigSpec.BooleanValue ORDERER_COUNT_INVERT_V;
	static final ModConfigSpec.BooleanValue ORDERER_PAGE_INVERT_V;
	static final ModConfigSpec.BooleanValue DISPLAY_POPUP_V;
	static final ModConfigSpec.IntValue     MAX_UNROUTED_CONNECTIONS_V;
	static final ModConfigSpec.IntValue     HUD_RENDER_DISTANCE_V;
	static final ModConfigSpec.DoubleValue  PIPE_DURABILITY_V;
	static final ModConfigSpec.BooleanValue POWER_USAGE_DISABLED_V;
	static final ModConfigSpec.DoubleValue  POWER_USAGE_MULTIPLIER_V;
	static final ModConfigSpec.DoubleValue  COMPILER_SPEED_V;
	static final ModConfigSpec.BooleanValue ENABLE_RESEARCH_SYSTEM_V;
	static final ModConfigSpec.IntValue     CRAFTING_TABLE_POWER_USAGE_V;
	static final ModConfigSpec.BooleanValue TOOLTIP_INFO_V;
	static final ModConfigSpec.BooleanValue ENABLE_PARTICLE_FX_V;
	static final ModConfigSpec.BooleanValue CHECK_FOR_UPDATES_V;
	static final ModConfigSpec.BooleanValue EASTER_EGGS_V;
	static final ModConfigSpec.BooleanValue OPAQUE_V;
	static final ModConfigSpec.IntValue     MAX_ROBOT_DISTANCE_V;
	static final ModConfigSpec.IntValue     MULTI_THREAD_NUMBER_V;
	static final ModConfigSpec.IntValue     MULTI_THREAD_PRIORITY_V;
	static final ModConfigSpec.BooleanValue DISABLE_ASYNC_WORK_V;
	static final ModConfigSpec.IntValue     MIN_SLOT_ACCESS_V;
	static final ModConfigSpec.IntValue     MAX_SLOT_ACCESS_V;
	static final ModConfigSpec.IntValue     MIN_JOB_TICK_LENGTH_V;
	static final ModConfigSpec.EnumValue<PowerSourceMode> POWER_SOURCE_MODE_V;
	static final ModConfigSpec.BooleanValue BETA_UPGRADE_RECIPES_V;
	static final ModConfigSpec.BooleanValue CRAFTING_PIPE_MK2_MK3_V;
	static final ModConfigSpec.BooleanValue CLASSIC_BETA_RECIPES_V;
	static final ModConfigSpec.ConfigValue<java.util.List<? extends Integer>> CHASSIS_SLOTS_V;

	static {
		ModConfigSpec.Builder b = new ModConfigSpec.Builder();

		b.comment("Pipe network detection settings").push("detection");
		DETECTION_LENGTH_V         = b.comment("Max detection length for pipe network scan").defineInRange("detectionLength", 50, 1, 1000);
		DETECTION_COUNT_V          = b.comment("Max pipes counted during detection").defineInRange("detectionCount", 100, 1, 10000);
		DETECTION_FREQUENCY_V      = b.comment("Detection frequency in ticks").defineInRange("detectionFrequency", 20 * 30, 1, Integer.MAX_VALUE);
		MAX_UNROUTED_CONNECTIONS_V = b.comment("Max unrouted connections per pipe").defineInRange("maxUnroutedConnections", 32, 1, 512);
		b.pop();

		b.comment("Orderer GUI settings").push("orderer");
		ORDERER_COUNT_INVERT_V = b.comment("Invert mouse wheel for item count in orderer").define("invertCountWheel", false);
		ORDERER_PAGE_INVERT_V  = b.comment("Invert mouse wheel for page navigation in orderer").define("invertPageWheel", false);
		DISPLAY_POPUP_V        = b.comment("Set the default configuration for the popup of the Orderer Gui. Should it be used?").define("displayPopup", true);
		b.pop();

		b.comment("HUD settings").push("hud");
		HUD_RENDER_DISTANCE_V = b.comment("HUD render distance in blocks").defineInRange("hudRenderDistance", 15, 1, 256);
		TOOLTIP_INFO_V        = b.comment("Show extra tooltip info").define("tooltipInfo", false);
		OPAQUE_V              = b.comment("Make pipes opaque").define("opaque", false);
		b.pop();

		b.comment("Power settings").push("power");
		PIPE_DURABILITY_V            = b.comment("Pipe block durability").defineInRange("pipeDurability", 0.25, 0.0, 1.0);
		POWER_USAGE_DISABLED_V       = b.comment("Disable power usage entirely").define("powerUsageDisabled", false);
		POWER_USAGE_MULTIPLIER_V     = b.comment("Power usage multiplier").defineInRange("powerUsageMultiplier", 1.0, 0.01, 100.0);
		CRAFTING_TABLE_POWER_USAGE_V = b.comment("Power used per crafting operation (RF)").defineInRange("craftingTablePowerUsage", 250, 0, Integer.MAX_VALUE);
		POWER_SOURCE_MODE_V          = b.comment("How the RF power junction acquires FE. ADJACENT: pulls from any neighbouring IEnergyStorage each tick. CABLE: passive — FE cables push into the junction.").defineEnum("powerSourceMode", PowerSourceMode.ADJACENT);
		b.pop();

		b.comment("Logistics system settings").push("logistics");
		COMPILER_SPEED_V         = b.comment("Program compiler speed multiplier").defineInRange("compilerSpeed", 1.0, 0.01, 100.0);
		ENABLE_RESEARCH_SYSTEM_V = b.comment("Enable research system").define("enableResearchSystem", false);
		BETA_UPGRADE_RECIPES_V   = b.comment("Craft module upgrades from a chip only, skipping the Logistics Programmer requirement (pre-1.8 beta style)").define("betaUpgradeRecipes", false);
		CRAFTING_PIPE_MK2_MK3_V  = b.comment("Add recipes for the Crafting Logistics Pipe Mk2 and Mk3 (removed in LP 1.12): Mk2 extracts up to 64 items per action, Mk3 up to 128 plus an ingredient buffer").define("craftingPipeMk2Mk3", false);
		CLASSIC_BETA_RECIPES_V   = b.comment("Use the LP 0.9 (1.7.10) beta recipe set: pipes, modules, chassis and upgrades crafted from components, no Logistics Programmer").define("classicBetaRecipes", false);
		ENABLE_PARTICLE_FX_V     = b.comment("Enable particle effects").define("enableParticleFx", true);
		CHECK_FOR_UPDATES_V      = b.comment("Check for mod updates on startup").define("checkForUpdates", true);
		EASTER_EGGS_V            = b.comment("Enable easter eggs").define("easterEggs", true);
		MAX_ROBOT_DISTANCE_V     = b.comment("Max robot operation distance in blocks").defineInRange("maxRobotDistance", 64, 1, 512);
		CHASSIS_SLOTS_V          = b.comment("The number of slots in a chassis pipe starting from MK1 to MK5. Because there are 5 tiers, there need to be 5 values (positive integers, zero is allowed).")
				.gameRestart().defineList("chassisSlots", java.util.List.of(1, 2, 3, 4, 8), () -> 1, o -> o instanceof Integer i && i >= 0);
		b.pop();

		b.comment("Multithreading settings").push(CATEGORY_MULTITHREAD);
		MULTI_THREAD_NUMBER_V   = b.comment("Number of routing table update threads, 0 to disable").defineInRange("threadCount", 4, 0, 32);
		MULTI_THREAD_PRIORITY_V = b.comment("Worker thread priority").defineInRange("threadPriority", Thread.NORM_PRIORITY, Thread.MIN_PRIORITY, Thread.MAX_PRIORITY);
		b.pop();

		b.comment("Performance settings").push(CATEGORY_PERFORMANCE);
		DISABLE_ASYNC_WORK_V = b.comment("Disable async work processing (use main thread only)").define("disableAsyncWork", false);
		MIN_SLOT_ACCESS_V    = b.comment("Minimum inventory slot accesses per tick").defineInRange("minSlotAccess", 10, 1, Integer.MAX_VALUE);
		MAX_SLOT_ACCESS_V    = b.comment("Maximum inventory slot accesses per tick (0 = unlimited)").defineInRange("maxSlotAccess", 0, 0, Integer.MAX_VALUE);
		MIN_JOB_TICK_LENGTH_V = b.comment("Minimum ticks between async jobs").defineInRange("minJobTickLength", 1, 1, Integer.MAX_VALUE);
		b.pop();

		SPEC = b.build();
	}

	/** Re-reads the statics when the config file changes while the game runs. */
	public static void onReload(ModConfigEvent.Reloading event) {
		if (event.getConfig().getSpec() == SPEC) {
			Configs.reload();
		}
	}

	@Override
	public void load() {
		Configs.LOGISTICS_DETECTION_LENGTH             = DETECTION_LENGTH_V.get();
		Configs.LOGISTICS_DETECTION_COUNT              = DETECTION_COUNT_V.get();
		Configs.LOGISTICS_DETECTION_FREQUENCY          = DETECTION_FREQUENCY_V.get();
		Configs.LOGISTICS_ORDERER_COUNT_INVERTWHEEL    = ORDERER_COUNT_INVERT_V.get();
		Configs.LOGISTICS_ORDERER_PAGE_INVERTWHEEL     = ORDERER_PAGE_INVERT_V.get();
		Configs.DISPLAY_POPUP                          = DISPLAY_POPUP_V.get();
		Configs.MAX_UNROUTED_CONNECTIONS               = MAX_UNROUTED_CONNECTIONS_V.get();
		Configs.LOGISTICS_HUD_RENDER_DISTANCE          = HUD_RENDER_DISTANCE_V.get();
		Configs.pipeDurability                         = PIPE_DURABILITY_V.get().floatValue();
		Configs.LOGISTICS_POWER_USAGE_DISABLED         = POWER_USAGE_DISABLED_V.get();
		Configs.POWER_USAGE_MULTIPLIER                 = POWER_USAGE_MULTIPLIER_V.get();
		Configs.POWER_SOURCE_MODE                      = POWER_SOURCE_MODE_V.get();
		Configs.COMPILER_SPEED                         = COMPILER_SPEED_V.get();
		Configs.ENABLE_RESEARCH_SYSTEM                 = ENABLE_RESEARCH_SYSTEM_V.get();
		Configs.BETA_UPGRADE_RECIPES                   = BETA_UPGRADE_RECIPES_V.get();
		Configs.LOGISTICS_CRAFTING_TABLE_POWER_USAGE   = CRAFTING_TABLE_POWER_USAGE_V.get();
		Configs.TOOLTIP_INFO                           = TOOLTIP_INFO_V.get();
		Configs.ENABLE_PARTICLE_FX                     = ENABLE_PARTICLE_FX_V.get();
		Configs.CHECK_FOR_UPDATES                      = CHECK_FOR_UPDATES_V.get();
		Configs.EASTER_EGGS                            = EASTER_EGGS_V.get();
		Configs.OPAQUE                                 = OPAQUE_V.get();
		Configs.MAX_ROBOT_DISTANCE                     = MAX_ROBOT_DISTANCE_V.get();
		Configs.MULTI_THREAD_NUMBER                    = MULTI_THREAD_NUMBER_V.get();
		Configs.MULTI_THREAD_PRIORITY                  = MULTI_THREAD_PRIORITY_V.get();
		Configs.DISABLE_ASYNC_WORK                     = DISABLE_ASYNC_WORK_V.get();
		Configs.MINIMUM_INVENTORY_SLOT_ACCESS_PER_TICK = MIN_SLOT_ACCESS_V.get();
		Configs.MAXIMUM_INVENTORY_SLOT_ACCESS_PER_TICK = MAX_SLOT_ACCESS_V.get();
		Configs.MINIMUM_JOB_TICK_LENGTH                = MIN_JOB_TICK_LENGTH_V.get();
		Configs.setChassisSlots(CHASSIS_SLOTS_V.get().stream().mapToInt(Integer::intValue).toArray());
	}

	@Override
	public PowerSourceMode powerSourceMode() {
		return POWER_SOURCE_MODE_V.get();
	}

	@Override
	public boolean betaUpgradeRecipes() {
		return BETA_UPGRADE_RECIPES_V.get();
	}

	@Override
	public boolean craftingPipeMk2Mk3() {
		return CRAFTING_PIPE_MK2_MK3_V.get();
	}

	@Override
	public boolean classicBetaRecipes() {
		return CLASSIC_BETA_RECIPES_V.get();
	}

	@Override
	public void saveDisplayPopup(boolean value) {
		DISPLAY_POPUP_V.set(value);
		DISPLAY_POPUP_V.save();
	}
}
