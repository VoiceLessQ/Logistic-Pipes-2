package logisticspipes.platform;

import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;

public interface ModPlatform {

	ModPlatform INSTANCE = Services.load(ModPlatform.class);

	boolean isModLoaded(String modId);

	/** The mod's version string, empty when the mod is absent. */
	Optional<String> modVersion(String modId);

	/** The mod's display name, empty when the mod is absent. */
	Optional<String> modName(String modId);

	/** Superclass name of every class in LP's own jar, keyed by class name, read without loading them. */
	Map<String, String> ownClassParents();

	/** The loader's update check result for LP, or null when the loader has none. */
	@Nullable
	UpdateCheck updateCheck();

	record UpdateCheck(Status status, @Nullable String target, Map<String, String> changes) {

		public enum Status {
			PENDING,
			FAILED,
			OUTDATED,
			UP_TO_DATE
		}
	}
}
