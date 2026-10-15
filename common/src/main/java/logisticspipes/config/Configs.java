package logisticspipes.config;

import logisticspipes.platform.ConfigPlatform;

//@formatter:off
//CHECKSTYLE:OFF

public class Configs {

	public static final String CATEGORY_MULTITHREAD = "multithread";
	public static final String CATEGORY_PERFORMANCE = "performance";

	// ── Public static fields (populated from spec in load()) ──────────────────
	public static int LOGISTICS_DETECTION_LENGTH = 50;
	public static int LOGISTICS_DETECTION_COUNT = 100;
	public static int LOGISTICS_DETECTION_FREQUENCY = 20 * 30;
	public static boolean LOGISTICS_ORDERER_COUNT_INVERTWHEEL = false;
	public static boolean LOGISTICS_ORDERER_PAGE_INVERTWHEEL = false;
	public static final float LOGISTICS_ROUTED_SPEED_MULTIPLIER = 20F;
	public static final float LOGISTICS_DEFAULTROUTED_SPEED_MULTIPLIER = 10F;
	public static int MAX_UNROUTED_CONNECTIONS = 32;

	public static int LOGISTICS_HUD_RENDER_DISTANCE = 15;

	public static float pipeDurability = 0.25F;

	public static boolean LOGISTICS_POWER_USAGE_DISABLED = false;
	public static double POWER_USAGE_MULTIPLIER = 1;
	public static PowerSourceMode POWER_SOURCE_MODE = PowerSourceMode.ADJACENT;
	public static double COMPILER_SPEED = 1.0;
	public static boolean ENABLE_RESEARCH_SYSTEM = false;
	public static boolean BETA_UPGRADE_RECIPES = false;

	public static int LOGISTICS_CRAFTING_TABLE_POWER_USAGE = 250;

	public static boolean TOOLTIP_INFO = false;
	public static boolean ENABLE_PARTICLE_FX = true;

	public static int[] CHASSIS_SLOTS_ARRAY = {1, 2, 3, 4, 8};

	// GuiOrderer Popup setting — persisted to config file (see savePopupState())
	public static boolean DISPLAY_POPUP = true;

	// MultiThread
	public static int MULTI_THREAD_NUMBER = 4;
	public static int MULTI_THREAD_PRIORITY = Thread.NORM_PRIORITY;

	// Performance
	public static boolean DISABLE_ASYNC_WORK = false;
	public static int MINIMUM_INVENTORY_SLOT_ACCESS_PER_TICK = 10;
	public static int MAXIMUM_INVENTORY_SLOT_ACCESS_PER_TICK = 0;
	public static int MINIMUM_JOB_TICK_LENGTH = 1;

	public static boolean CHECK_FOR_UPDATES = true;

	public static boolean EASTER_EGGS = true;

	public static boolean OPAQUE = false;

	public static int MAX_ROBOT_DISTANCE = 64;

	private static boolean loaded = false;
	private static boolean chassisSlotsLoaded = false;

	public static void load() {
		if (Configs.loaded) {
			return;
		}
		Configs.loaded = true;
		ConfigPlatform.INSTANCE.load();
	}

	/** Re-reads the statics when the config file changes while the game runs. */
	public static void reload() {
		loaded = false;
		load();
	}

	/** Called by the platform on load; live chassis inventories are sized from these values. */
	public static void setChassisSlots(int[] slots) {
		if (chassisSlotsLoaded) {
			return;
		}
		chassisSlotsLoaded = true;
		if (slots.length == 5) {
			java.util.Arrays.sort(slots);
			CHASSIS_SLOTS_ARRAY = slots;
		} else {
			logisticspipes.LogisticsPipes.log.error("chassisSlots needs 5 values (MK1 to MK5), got " + slots.length + "; using defaults");
		}
	}

	public static void savePopupState() {
		// Mirror LP1: write the current popup preference back to the config file and persist it
		// immediately so the toggle survives a restart.
		ConfigPlatform.INSTANCE.saveDisplayPopup(DISPLAY_POPUP);
	}

	/** Always reads live from the config so file edits take effect on reload. */
	public static PowerSourceMode getPowerSourceMode() {
		return ConfigPlatform.INSTANCE.powerSourceMode();
	}

	/** Always reads live from the config: recipe conditions are evaluated on every datapack reload. */
	public static boolean getBetaUpgradeRecipes() {
		return ConfigPlatform.INSTANCE.betaUpgradeRecipes();
	}

	public static boolean getCraftingPipeMk2Mk3() {
		return ConfigPlatform.INSTANCE.craftingPipeMk2Mk3();
	}

	public static boolean getClassicBetaRecipes() {
		return ConfigPlatform.INSTANCE.classicBetaRecipes();
	}

	public enum PowerSourceMode {
		/** Pull FE from any adjacent IEnergyStorage each tick (active). */
		ADJACENT,
		/** Accept FE pushed in by cables (passive, IEnergyStorage capability only). */
		CABLE
	}
}
