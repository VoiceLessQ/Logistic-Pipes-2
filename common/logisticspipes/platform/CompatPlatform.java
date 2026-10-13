package logisticspipes.platform;

public interface CompatPlatform {

	CompatPlatform INSTANCE = Services.load(CompatPlatform.class);

	void loadProxies();

	void loadInventoryHandlers();

	void loadTankHandlers();
}
