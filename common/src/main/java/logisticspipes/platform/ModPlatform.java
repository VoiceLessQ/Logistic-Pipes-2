package logisticspipes.platform;

import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;

public interface ModPlatform {

	ModPlatform INSTANCE = Services.load(ModPlatform.class);

	boolean isModLoaded(String modId);

	Optional<String> modVersion(String modId);

	Optional<String> modName(String modId);

	Map<String, String> ownClassParents();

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
