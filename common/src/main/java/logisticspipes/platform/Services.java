package logisticspipes.platform;

import java.util.ServiceLoader;

public final class Services {

	private Services() {}

	// Each loader jar ships exactly one implementation per service in META-INF/services.
	public static <T> T load(Class<T> clazz) {
		return ServiceLoader.load(clazz, Services.class.getClassLoader()).findFirst()
				.orElseThrow(() -> new IllegalStateException("No platform implementation for " + clazz.getName()));
	}
}
