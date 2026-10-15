package logisticspipes.platform;

import logisticspipes.config.Configs;

public interface ConfigPlatform {

	ConfigPlatform INSTANCE = Services.load(ConfigPlatform.class);

	/** Copies the current config file values into the {@link Configs} statics. */
	void load();

	Configs.PowerSourceMode powerSourceMode();

	boolean betaUpgradeRecipes();

	boolean craftingPipeMk2Mk3();

	boolean classicBetaRecipes();

	/** Writes the value to the config file right away. */
	void saveDisplayPopup(boolean value);
}
