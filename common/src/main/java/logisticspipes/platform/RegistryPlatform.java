package logisticspipes.platform;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface RegistryPlatform {

	RegistryPlatform INSTANCE = Services.load(RegistryPlatform.class);

	// Entries go into the logisticspipes namespace.
	<R> Registrar<R> create(ResourceKey<? extends Registry<R>> registry);
}
