package logisticspipes.platform.fabric;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.ClosedWatchServiceException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import net.fabricmc.loader.api.FabricLoader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import logisticspipes.LogisticsPipes;
import logisticspipes.config.Configs;
import logisticspipes.config.Configs.PowerSourceMode;
import logisticspipes.platform.ConfigPlatform;
import static logisticspipes.config.Configs.CATEGORY_MULTITHREAD;
import static logisticspipes.config.Configs.CATEGORY_PERFORMANCE;

public class FabricConfigPlatform implements ConfigPlatform {

	private static final String FILE_NAME = "logisticspipes-common.json";
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final List<Value<?>> VALUES = new ArrayList<>();

	static final Value<Integer>         DETECTION_LENGTH_V         = intValue("detection", "detectionLength", 50, 1, 1000);
	static final Value<Integer>         DETECTION_COUNT_V          = intValue("detection", "detectionCount", 100, 1, 10000);
	static final Value<Integer>         DETECTION_FREQUENCY_V      = intValue("detection", "detectionFrequency", 20 * 30, 1, Integer.MAX_VALUE);
	static final Value<Integer>         MAX_UNROUTED_CONNECTIONS_V = intValue("detection", "maxUnroutedConnections", 32, 1, 512);
	static final Value<Boolean>         ORDERER_COUNT_INVERT_V     = boolValue("orderer", "invertCountWheel", false);
	static final Value<Boolean>         ORDERER_PAGE_INVERT_V      = boolValue("orderer", "invertPageWheel", false);
	static final Value<Boolean>         DISPLAY_POPUP_V            = boolValue("orderer", "displayPopup", true);
	static final Value<Integer>         HUD_RENDER_DISTANCE_V      = intValue("hud", "hudRenderDistance", 15, 1, 256);
	static final Value<Boolean>         TOOLTIP_INFO_V             = boolValue("hud", "tooltipInfo", false);
	static final Value<Boolean>         OPAQUE_V                   = boolValue("hud", "opaque", false);
	static final Value<Double>          PIPE_DURABILITY_V          = doubleValue("power", "pipeDurability", 0.25, 0.0, 1.0);
	static final Value<Boolean>         POWER_USAGE_DISABLED_V     = boolValue("power", "powerUsageDisabled", false);
	static final Value<Double>          POWER_USAGE_MULTIPLIER_V   = doubleValue("power", "powerUsageMultiplier", 1.0, 0.01, 100.0);
	static final Value<Integer>         CRAFTING_TABLE_POWER_USAGE_V = intValue("power", "craftingTablePowerUsage", 250, 0, Integer.MAX_VALUE);
	static final Value<PowerSourceMode> POWER_SOURCE_MODE_V        = enumValue("power", "powerSourceMode", PowerSourceMode.ADJACENT);
	static final Value<Double>          COMPILER_SPEED_V           = doubleValue("logistics", "compilerSpeed", 1.0, 0.01, 100.0);
	static final Value<Boolean>         ENABLE_RESEARCH_SYSTEM_V   = boolValue("logistics", "enableResearchSystem", false);
	static final Value<Boolean>         BETA_UPGRADE_RECIPES_V     = boolValue("logistics", "betaUpgradeRecipes", false);
	static final Value<Boolean>         CRAFTING_PIPE_MK2_MK3_V    = boolValue("logistics", "craftingPipeMk2Mk3", false);
	static final Value<Boolean>         CLASSIC_BETA_RECIPES_V     = boolValue("logistics", "classicBetaRecipes", false);
	static final Value<Boolean>         ENABLE_PARTICLE_FX_V       = boolValue("logistics", "enableParticleFx", true);
	static final Value<Boolean>         CHECK_FOR_UPDATES_V        = boolValue("logistics", "checkForUpdates", true);
	static final Value<Boolean>         EASTER_EGGS_V              = boolValue("logistics", "easterEggs", true);
	static final Value<Integer>         MAX_ROBOT_DISTANCE_V       = intValue("logistics", "maxRobotDistance", 64, 1, 512);
	static final Value<List<Integer>>   CHASSIS_SLOTS_V            = intListValue("logistics", "chassisSlots", List.of(1, 2, 3, 4, 8));
	static final Value<Integer>         MULTI_THREAD_NUMBER_V      = intValue(CATEGORY_MULTITHREAD, "threadCount", 4, 0, 32);
	static final Value<Integer>         MULTI_THREAD_PRIORITY_V    = intValue(CATEGORY_MULTITHREAD, "threadPriority", Thread.NORM_PRIORITY, Thread.MIN_PRIORITY, Thread.MAX_PRIORITY);
	static final Value<Boolean>         DISABLE_ASYNC_WORK_V       = boolValue(CATEGORY_PERFORMANCE, "disableAsyncWork", false);
	static final Value<Integer>         MIN_SLOT_ACCESS_V          = intValue(CATEGORY_PERFORMANCE, "minSlotAccess", 10, 1, Integer.MAX_VALUE);
	static final Value<Integer>         MAX_SLOT_ACCESS_V          = intValue(CATEGORY_PERFORMANCE, "maxSlotAccess", 0, 0, Integer.MAX_VALUE);
	static final Value<Integer>         MIN_JOB_TICK_LENGTH_V      = intValue(CATEGORY_PERFORMANCE, "minJobTickLength", 1, 1, Integer.MAX_VALUE);

	public static void register() {
		readFile();
		startWatcher();
	}

	@Override
	public void load() {
		readFile();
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
		synchronized (VALUES) {
			DISPLAY_POPUP_V.set(value);
			writeFile(toJson());
		}
	}

	private static Path configFile() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	private static void readFile() {
		synchronized (VALUES) {
			Path file = configFile();
			JsonObject read = new JsonObject();
			if (Files.exists(file)) {
				try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
					JsonElement parsed = JsonParser.parseReader(reader);
					if (!parsed.isJsonObject()) {
						throw new JsonParseException("Top level is not an object");
					}
					read = parsed.getAsJsonObject();
				} catch (IOException | JsonParseException e) {
					LogisticsPipes.log.error("Could not read {}, keeping the current values and leaving the file untouched", file, e);
					return;
				}
			}
			for (Value<?> value : VALUES) {
				JsonObject category = read.has(value.category) && read.get(value.category).isJsonObject() ? read.getAsJsonObject(value.category) : null;
				value.correctFrom(category == null ? null : category.get(value.key));
			}
			JsonObject corrected = toJson();
			if (!corrected.equals(read)) {
				writeFile(corrected);
			}
		}
	}

	private static JsonObject toJson() {
		JsonObject root = new JsonObject();
		for (Value<?> value : VALUES) {
			if (!root.has(value.category)) {
				root.add(value.category, new JsonObject());
			}
			root.getAsJsonObject(value.category).add(value.key, value.toJson());
		}
		return root;
	}

	private static void writeFile(JsonObject root) {
		Path file = configFile();
		Path temp = file.resolveSibling(FILE_NAME + ".tmp");
		try {
			Files.createDirectories(file.getParent());
			try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				GSON.toJson(root, writer);
			}
			Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			LogisticsPipes.log.error("Could not write {}", file, e);
		}
	}

	private static void startWatcher() {
		Path dir = configFile().getParent();
		WatchService watcher;
		try {
			Files.createDirectories(dir);
			watcher = dir.getFileSystem().newWatchService();
			dir.register(watcher, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY);
		} catch (IOException e) {
			LogisticsPipes.log.error("Could not watch {} for config changes", dir, e);
			return;
		}
		Thread thread = new Thread(() -> {
			try {
				while (true) {
					WatchKey key = watcher.take();
					boolean changed = false;
					for (WatchEvent<?> event : key.pollEvents()) {
						if (event.context() instanceof Path path && path.toString().equals(FILE_NAME)) {
							changed = true;
						}
					}
					key.reset();
					if (changed) {
						Configs.reload();
					}
				}
			} catch (InterruptedException | ClosedWatchServiceException e) {
				Thread.currentThread().interrupt();
			}
		}, "LP config watcher");
		thread.setDaemon(true);
		thread.start();
	}

	private static Value<Integer> intValue(String category, String key, int def, int min, int max) {
		return new Value<>(category, key, def, element -> {
			BigDecimal number = integral(element);
			if (number == null) {
				return null;
			}
			if (number.compareTo(BigDecimal.valueOf(min)) < 0) {
				return min;
			}
			if (number.compareTo(BigDecimal.valueOf(max)) > 0) {
				return max;
			}
			return number.intValue();
		}, JsonPrimitive::new);
	}

	private static Value<Double> doubleValue(String category, String key, double def, double min, double max) {
		return new Value<>(category, key, def, element -> {
			if (!(element instanceof JsonPrimitive primitive) || !primitive.isNumber()) {
				return null;
			}
			double number = primitive.getAsDouble();
			return number < min ? min : number > max ? max : number;
		}, JsonPrimitive::new);
	}

	private static Value<Boolean> boolValue(String category, String key, boolean def) {
		return new Value<>(category, key, def, element -> element instanceof JsonPrimitive primitive && primitive.isBoolean() ? primitive.getAsBoolean() : null, JsonPrimitive::new);
	}

	private static <E extends Enum<E>> Value<E> enumValue(String category, String key, E def) {
		return new Value<>(category, key, def, element -> {
			if (!(element instanceof JsonPrimitive primitive) || !primitive.isString()) {
				return null;
			}
			String name = primitive.getAsString().toUpperCase(Locale.ROOT);
			for (E constant : def.getDeclaringClass().getEnumConstants()) {
				if (constant.name().toUpperCase(Locale.ROOT).equals(name)) {
					return constant;
				}
			}
			return null;
		}, constant -> new JsonPrimitive(constant.name()));
	}

	private static Value<List<Integer>> intListValue(String category, String key, List<Integer> def) {
		return new Value<>(category, key, def, element -> {
			if (!(element instanceof JsonArray array)) {
				return null;
			}
			List<Integer> list = new ArrayList<>();
			for (JsonElement entry : array) {
				BigDecimal number = integral(entry);
				if (number != null && number.signum() >= 0 && number.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) <= 0) {
					list.add(number.intValue());
				}
			}
			return list.isEmpty() ? null : List.copyOf(list);
		}, list -> {
			JsonArray array = new JsonArray();
			list.forEach(array::add);
			return array;
		});
	}

	private static BigDecimal integral(JsonElement element) {
		if (!(element instanceof JsonPrimitive primitive) || !primitive.isNumber()) {
			return null;
		}
		BigDecimal number;
		try {
			number = primitive.getAsBigDecimal();
		} catch (NumberFormatException e) {
			return null;
		}
		return number.stripTrailingZeros().scale() > 0 ? null : number;
	}

	static final class Value<T> {

		private final String category;
		private final String key;
		private final T def;
		private final Function<JsonElement, T> parser;
		private final Function<T, JsonElement> writer;
		private volatile T current;

		private Value(String category, String key, T def, Function<JsonElement, T> parser, Function<T, JsonElement> writer) {
			this.category = category;
			this.key = key;
			this.def = def;
			this.parser = parser;
			this.writer = writer;
			this.current = def;
			VALUES.add(this);
		}

		T get() {
			return current;
		}

		void set(T value) {
			current = value;
		}

		private void correctFrom(JsonElement element) {
			T parsed = element == null ? null : parser.apply(element);
			current = parsed == null ? def : parsed;
		}

		private JsonElement toJson() {
			return writer.apply(current);
		}
	}
}
